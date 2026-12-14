package dev.quietguard;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Telephony;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import dev.quietguard.core.BurstEngine;
import dev.quietguard.core.BurstEngine.Outcome;
import dev.quietguard.core.BurstEngine.Verdict;
import dev.quietguard.core.OtpClassifier;
import dev.quietguard.core.Sender;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The one place where inputs meet the rule and the rule meets actions.
 *
 * Inputs: alerts posted by the SMS app and WhatsApp (from {@link GuardService}) and, when the person
 * allowed it, incoming texts (from {@link SmsReceiver}).
 *
 * A text and its alert are two views of one message. When texts are being read they decide: the text
 * is counted, with its real sender, and its alert simply follows the verdict. An alert whose text
 * never arrives (newer Android versions withhold some) is counted by itself after a short wait.
 * When texts are not being read, alerts are counted as they come.
 *
 * On Android 15 and later the system hides the content of alerts it thinks are sensitive. It hides
 * far more than OTPs, so a hidden alert that no text confirmed is weaker evidence: readable OTPs
 * alone are judged by the chosen rule, and everything together by a stricter one.
 *
 * Actions, taken only through the notification listener: keep notification sounds off while a flood
 * is arriving, and clear the flood's alerts from the shade. Messages are never deleted or blocked.
 *
 * Everything here runs on the main thread: listener callbacks, broadcasts and the UI all arrive there.
 */
final class Guard {
    static final String SMS = "sms", WHATSAPP = "whatsapp", PRACTICE = "practice", SHELL = "shell";
    private static final String WHATSAPP_PKG = "com.whatsapp", WHATSAPP_BUSINESS_PKG = "com.whatsapp.w4b";
    private static final String TAG = "AsbGuard";

    /** How long an alert waits for its text. Android may deliver the text up to 5 seconds late. */
    static final long ALERT_WAIT_MS = 5500;
    /** How long a text is remembered so that its alert can find it. A busy SMS app can post alerts late. */
    static final long TEXT_KEEP_MS = 90_000;
    /**
     * Android hands each text to the SMS app first, which stamps it (the time its alert carries),
     * and only then to this app, before it moves on to the next text. So a text belongs to the alert
     * with the latest stamp not after the text's arrival, and an alert to the first text that
     * arrived after its stamp. The slack before covers clock rounding; the limit after covers the
     * few seconds Android may hold a text back.
     */
    private static final long TEXT_BEFORE_STAMP_MS = 300, TEXT_AFTER_STAMP_MS = 6500;
    /**
     * Held alerts are cleared this long after they were posted. Sound is already off by then, and
     * Android treats a listener that dismisses alerts within 5 seconds as suspicious.
     */
    static final long CLEAR_DELAY_MS = 6000;
    /** Sounds stay off this long after the latest flood OTP, then return even if the flood is still open. */
    static final long MUTE_TAIL_MS = 45_000;
    /** After this many alerts in a row with no text, stop waiting for texts: they are not coming. */
    private static final int UNANSWERED_LIMIT = 3;
    /** That conclusion is forgotten after this long without another unanswered alert. */
    private static final long UNANSWERED_MEMORY_MS = 10 * 60_000L;
    private static final long JUDGED_TTL_MS = 10 * 60_000L;
    /**
     * While calm, an alert never seen before whose message is this old is an old unread message that
     * its app has posted again, not news. A new message's alert follows its message within seconds.
     */
    private static final long OLD_NEWS_MS = 2 * 60_000L;
    /** A flood's alerts are cleared again for this long if their app brings them back. */
    private static final long RECLEAR_MS = 24 * 60 * 60_000L;
    private static final int JUDGED_MAX = 512;
    private static final int KNOWN_ALERTS_MAX = 1024;
    private static final long DAY_MS = 24 * 60 * 60_000L;

    interface Listener { void onGuardChanged(); }

    // Test hooks. Only the debug build contains code that sets them.
    static boolean debugLog;
    /** Treat alerts posted from adb as coming from WhatsApp ("counted") or from the SMS app ("smsapp"). */
    static String debugShellAs;
    static long debugQuietMs;
    static Boolean debugSmsObserved;

    private static Guard instance;

    static Guard of(Context context) {
        if (instance == null) instance = new Guard(context.getApplicationContext());
        return instance;
    }

    final Context app;
    final Settings settings;
    final Store store;
    final Notifier notifier;
    final Practice practice;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Set<Listener> listeners = new HashSet<>();
    private final BurstEngine engine = new BurstEngine();
    private long floodId;
    private final BurstEngine practiceEngine = new BurstEngine();

    /** Alerts already judged, so a repost or silent update is not counted twice. Value: time, held. */
    private final LinkedHashMap<String, long[]> judged = new LinkedHashMap<>();
    /**
     * The last message alert seen under each alert key (hashed). Value: time seen, held (1/0), the
     * alert's own message time. This is how a re-posted alert is told from a new message.
     */
    private final LinkedHashMap<String, long[]> lastOtpAlert = new LinkedHashMap<>();

    /** What is kept of an alert: enough to count and clear it later. Never the notification itself. */
    private static final class AlertRef {
        /** {@code key} is Android's own key, needed to clear the alert; {@code id} is its hash, used to remember it. */
        final String key, id, group, fingerprint, name, senderKey;
        /** {@code stamp} is the message time exactly as the alert gave it; {@code when} is that, or failing that the arrival time. */
        final long postTime, at, when, stamp;
        final boolean hidden, practice;
        AlertRef(StatusBarNotification sbn, Alert alert, long at, boolean practice) {
            key = sbn.getKey(); id = id(key); group = group(sbn);
            fingerprint = alert.fingerprint; name = alert.name; senderKey = alert.senderKey;
            postTime = sbn.getPostTime(); this.at = at; hidden = alert.redacted;
            stamp = alert.when; this.practice = practice;
            // An alert without a believable message time is treated as stamped when it was posted.
            when = alert.when > 0 && Math.abs(at - alert.when) < 10 * 60_000L ? alert.when : at;
        }

        /** True when a text that arrived at {@code textAt} can be this alert's message, judging by time alone. */
        boolean fits(long textAt) {
            return textAt >= when - TEXT_BEFORE_STAMP_MS && textAt <= when + TEXT_AFTER_STAMP_MS;
        }

        /** True when a text from {@code sender} at {@code textAt} is this readable alert's message: same sender, close in time. */
        boolean sameMessage(String sender, long textAt) {
            return !hidden && senderKey.equals(sender) && Math.abs(textAt - when) <= TEXT_AFTER_STAMP_MS;
        }
    }

    /** A text that arrived, kept briefly so its alert can find it. */
    private static final class TextRef {
        final long at; final String senderKey;
        /** Null for a text that was not an OTP. */
        final Verdict verdict;
        TextRef(long at, String senderKey, Verdict verdict) { this.at = at; this.senderKey = senderKey; this.verdict = verdict; }
    }

    /** SMS-app alerts waiting for their text. Not counted yet. */
    private final ArrayDeque<AlertRef> waitingAlerts = new ArrayDeque<>();
    /** Texts whose alert has not turned up yet. */
    private final ArrayDeque<TextRef> unmatchedTexts = new ArrayDeque<>();
    /** Alerts counted by themselves because no text came in time. If the text turns up after all, it is not counted again. */
    private final ArrayDeque<AlertRef> countedAlone = new ArrayDeque<>();
    private int unansweredAlerts;
    private long unansweredAt;

    /** Alert key to the time it should be cleared. */
    private final LinkedHashMap<String, Long> pendingClears = new LinkedHashMap<>();
    private final Map<String, String> pendingClearGroups = new LinkedHashMap<>();
    /** Alert groups we cleared children from, whose leftover summary may need clearing too. */
    private final Set<String> clearedGroups = new HashSet<>();

    private String smsApp;
    private long smsAppCheckedAt;
    private long lastStatusPostAt;
    private long lastPruneAt;
    private PowerManager.WakeLock tailLock;
    /** The flood OTP time the wake lock was last taken for, so it is not taken again for every alert. */
    private long awakeFor;
    private boolean muteWanted;

    private final Runnable endCheck = () -> tick(System.currentTimeMillis());
    private final Runnable muteCheck = this::syncMute;
    private final Runnable waitCheck = () -> {
        long now = System.currentTimeMillis();
        tick(now);
        settleOverdueAlerts(now);
    };
    private final Runnable statusLater = () -> { if (engine.active()) postStatus(System.currentTimeMillis(), true); };
    private final Runnable clearDue = this::runPendingClears;
    private final Runnable tidySummaries = this::clearEmptySummaries;
    private final Runnable notifyListeners = () -> {
        for (Listener listener : new HashSet<>(listeners)) listener.onGuardChanged();
    };

    private Guard(Context app) {
        this.app = app;
        settings = new Settings(app);
        store = new Store(app);
        notifier = new Notifier(app);
        practice = new Practice(this);
        Migration.run(app);
        GuardService.heal(app);
        // Sender names appear in the log only in a build made for testing.
        debugLog = (app.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        long now = System.currentTimeMillis();
        engine.restore(settings.floodState());
        floodId = settings.floodId();
        if (engine.active() && floodId == 0) engine.reset();
        store.closeStaleFloods(engine.active() ? floodId : 0);
        store.prune(now);
        lastPruneAt = now;
        store.knownAlerts(lastOtpAlert, KNOWN_ALERTS_MAX);
        if (engine.active()) { tick(now); if (engine.active()) scheduleEnd(now); }
    }

    // ------------------------------------------------------------------ state for the UI

    void addListener(Listener listener) { listeners.add(listener); }
    void removeListener(Listener listener) { listeners.remove(listener); }

    boolean holding() { return engine.active(); }
    long currentFloodId() { return engine.active() ? floodId : 0; }
    int heldNow() { return engine.held(); }
    long floodStartedAt() { return engine.startedAt(); }

    /** True while notification sounds are being kept off. */
    boolean silencing() {
        long since = System.currentTimeMillis() - engine.lastOtpAt();
        return engine.active() && since < MUTE_TAIL_MS;
    }

    /** True when texts are read as they arrive: they then decide what counts. */
    boolean smsObserved() {
        if (debugSmsObserved != null) return debugSmsObserved;
        return settings.watchSms() && smsPermission(app);
    }

    /**
     * True when the app is counting alerts it cannot read: Android hides their content here and
     * texts are not being read. Detection still works but waits for more evidence.
     */
    boolean approximate() {
        return !smsObserved() && settings.contentHidden(System.currentTimeMillis());
    }

    static boolean smsPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    /** False in builds made without SMS reading, such as one prepared for a store that forbids it. */
    static boolean smsReadingBuiltIn(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS);
            if (info.requestedPermissions != null)
                for (String permission : info.requestedPermissions)
                    if (Manifest.permission.RECEIVE_SMS.equals(permission)) return true;
        } catch (PackageManager.NameNotFoundException e) {
            warn("own package not found", e);
        }
        return false;
    }

    /** The rule for an OTP the app read itself, or for one whose content Android hid. */
    BurstEngine.Rule rule(boolean hidden) {
        long quiet = debugQuietMs > 0 ? debugQuietMs : Settings.QUIET_MS;
        // Being on alert after a flood lowers the bar for OTPs the app has read. It does not lower
        // it for alerts it cannot read: those are too easily ordinary messages.
        return hidden ? Settings.blindRule(settings.sensitivity(), quiet)
                : Settings.rule(settings.effectiveSensitivity(System.currentTimeMillis()), quiet);
    }

    private BurstEngine.Rule practiceRule() { return Settings.rule(settings.sensitivity(), Practice.QUIET_MS); }

    /** The package of the phone's SMS app, or "" if there is none. */
    String smsApp() {
        long now = System.currentTimeMillis();
        if (smsApp == null || now - smsAppCheckedAt > 30_000 || now < smsAppCheckedAt) {
            String found = null;
            try { found = Telephony.Sms.getDefaultSmsPackage(app); }
            catch (RuntimeException e) { warn("default SMS app lookup failed", e); }
            smsApp = found == null ? "" : found;
            smsAppCheckedAt = now;
        }
        return smsApp;
    }

    // ------------------------------------------------------------------ controls

    void setEnabled(boolean on) {
        settings.enabled(on);
        if (on) settings.pauseUntil(0); else endFloodNow();
        changed();
    }

    /** Stand down for ten minutes. Also the answer to "this is not a flood, let my codes through". */
    void pause() {
        settings.pauseUntil(System.currentTimeMillis() + Settings.PAUSE_MS);
        endFloodNow();
        changed();
    }

    void resume() {
        settings.pauseUntil(0);
        changed();
    }

    void ruleChanged() {
        long now = System.currentTimeMillis();
        tick(now);
        if (engine.active()) scheduleEnd(now);
        changed();
    }

    void clearHistory() {
        store.clear(currentFloodId());
        settings.lastFloodEnded(0);
        // What is in the shade right now is noted afresh, so clearing the record cannot make an
        // old alert look new the next time its app posts it.
        lastOtpAlert.clear();
        seed();
        changed();
    }

    private boolean standingDown(long now) { return !settings.enabled() || settings.paused(now); }

    /** The person ended the flood by hand. That is not evidence of an attack, so nothing is armed. */
    private void endFloodNow() {
        pendingClears.clear();
        pendingClearGroups.clear();
        waitingAlerts.clear();
        unmatchedTexts.clear();
        countedAlone.clear();
        // "Let everything through" covers what was already held: if its app shows it again, leave it.
        settings.reclearAfter(System.currentTimeMillis());
        if (!engine.active()) return;
        engine.end();
        finishFlood(System.currentTimeMillis(), false);
    }

    // ------------------------------------------------------------------ input: texts

    /** A text arrived. Called for every SMS once the person has allowed reading them. */
    void onSms(String rawSender, String body, long now) {
        tick(now);
        if (standingDown(now) || !settings.watchSms()) return;
        forgetStale(now);
        unansweredAlerts = 0; // texts are arriving, so alerts are worth making wait for them
        String name = Sender.name(rawSender), key = Sender.key(rawSender);

        if (!OtpClassifier.isOtp(body)) {
            // Our own reading says this is not a code. If Android hid its alert all the same, that
            // alert is not part of any flood; and if the alert is still to come, it will find this.
            AlertRef waiting = takeAlert(waitingAlerts, now, null, false);
            if (waiting != null) settle(waiting, null, now);
            else if (takeAlert(countedAlone, now, null, false) == null) remember(new TextRef(now, key, null));
            return;
        }
        boolean trusted = settings.isTrusted(key);
        AlertRef waiting = takeAlert(waitingAlerts, now, key, trusted);
        if (waiting == null) {
            AlertRef counted = takeAlert(countedAlone, now, key, trusted);
            if (counted != null) {
                // Its alert gave up waiting and was counted a moment ago. Do not count the message twice.
                if (trusted) settle(counted, Verdict.TRUSTED, now);
                log("text for an alert already counted");
                return;
            }
        }
        Outcome outcome = onOtp(SMS, name, key, trusted, false, now);
        if (waiting != null) settle(waiting, outcome.verdict, now);
        else remember(new TextRef(now, key, outcome.verdict));
    }

    private void remember(TextRef text) {
        unmatchedTexts.addLast(text);
        while (unmatchedTexts.size() > 256) unmatchedTexts.removeFirst();
    }

    // ------------------------------------------------------------------ input: alerts

    void onPosted(GuardService service, StatusBarNotification sbn) {
        long now = System.currentTimeMillis();
        tick(now);
        String channel = channelOf(sbn);
        if (channel == null) return;
        Notification n = sbn.getNotification();
        if (n == null || ignorable(sbn, n)) return;
        // The alert changed, so a decision to clear its earlier form is void unless renewed below.
        boolean wasDueToClear = pendingClears.remove(sbn.getKey()) != null;
        pendingClearGroups.remove(sbn.getKey());

        boolean isPractice = PRACTICE.equals(channel);
        if (isPractice && !practice.running()) return;
        boolean standingDown = !isPractice && standingDown(now);

        Alert alert = Alert.read(sbn);
        if (debugLog) log("alert " + channel + " " + shortKey(sbn.getKey()) + (alert.redacted ? " hidden" : alert.otp ? " otp" : " other")
                + " when=" + (alert.when % 1_000_000) + " id=" + sbn.getId());
        String id = id(sbn.getKey());
        long[] known = lastOtpAlert.get(id);
        // The same conversation alert carrying the same message time is a message already judged,
        // posted again. Google Messages re-posts every unread conversation whenever a new text
        // arrives, and Android re-posts an alert when it hides its text.
        boolean sameMessage = known != null && alert.when > 0 && known[2] == alert.when;
        if (!alert.otp) {
            // Readable and not an OTP. Remembered (in memory only) so that if Android hides this same
            // alert a moment later, the hidden copy is not mistaken for something new.
            if (alert.when > 0 && !sameMessage && !isPractice) noteAlert(id, alert.when, false, now, false);
            return;
        }
        if (alert.redacted && !isPractice && Math.abs(now - settings.contentHiddenAt()) > DAY_MS) settings.contentHiddenAt(now);
        BurstEngine relevant = isPractice ? practiceEngine : engine;

        long[] prior = judged.get(alert.fingerprint);
        boolean sameContent = prior != null && now - prior[0] < JUDGED_TTL_MS && now >= prior[0];
        if (sameMessage || sameContent) {
            // Never counted twice. If it was held as part of a flood, it is cleared again, unless the
            // person has since said to let things through.
            boolean heldBefore = known != null && known[1] == 1 && now >= known[0] && now - known[0] < RECLEAR_MS
                    && known[0] > settings.reclearAfter();
            if (!standingDown && (wasDueToClear || heldBefore)) scheduleClear(sbn.getKey(), group(sbn), sbn.getPostTime(), now);
            log("  seen before" + (heldBefore ? ", clearing again" : ""));
            return;
        }
        if (!relevant.active() && alert.when > 0 && now - alert.when > OLD_NEWS_MS) {
            // Never seen, yet minutes old: an unread message from a time this app was not watching.
            noteAlert(id, alert.when, false, now, !isPractice);
            log("  old news");
            return;
        }
        if (standingDown) {
            // Paused or switched off: nothing is counted or held. The alert is still remembered, so
            // that when its app posts it again after the pause it is not taken for a new message.
            judged.put(alert.fingerprint, new long[] {now});
            trim(judged, JUDGED_MAX);
            noteAlert(id, alert.when, false, now, true);
            return;
        }

        AlertRef ref = new AlertRef(sbn, alert, now, isPractice);
        if (isPractice) {
            Outcome outcome = practiceEngine.onOtp(now, alert.senderKey, false, practiceRule());
            practice.judged(sbn.getId(), outcome.verdict == Verdict.HOLD);
            if (outcome.started) syncMute();
            settle(ref, outcome.verdict, now);
            return;
        }

        boolean fromSmsApp = SMS.equals(channel) || (SHELL.equals(channel) && "smsapp".equals(debugShellAs));
        if (fromSmsApp && smsObserved()) {
            onSmsAppAlert(ref, now);
            return;
        }
        // Texts are not being read, or this is WhatsApp: the alert is all there is.
        count(ref, fromSmsApp ? SMS : channel, now);
    }

    /** An OTP-looking alert from the SMS app while texts are being read. */
    private void onSmsAppAlert(AlertRef alert, long now) {
        forgetStale(now);
        noteAlert(alert.id, alert.stamp, false, now, true);
        if (!alert.hidden && settings.isTrusted(alert.senderKey)) {
            // A sender the person trusts, named on the alert itself: it is let through whatever else
            // is going on, and must never borrow another message's verdict.
            for (Iterator<TextRef> it = unmatchedTexts.iterator(); it.hasNext();) {
                TextRef text = it.next();
                if (alert.sameMessage(text.senderKey, text.at)) { it.remove(); break; }
            }
            settle(alert, Verdict.TRUSTED, now);
            return;
        }
        TextRef text = takeUnmatchedText(alert);
        if (text != null) {
            // Its text already arrived and was judged.
            settle(alert, text.verdict, now);
            return;
        }
        if (unansweredAlerts >= UNANSWERED_LIMIT && now - unansweredAt < UNANSWERED_MEMORY_MS && now >= unansweredAt) {
            // Texts have stopped coming (Android can withhold them). Do not make every alert wait.
            countAlone(alert, now);
            return;
        }
        waitingAlerts.addLast(alert);
        main.removeCallbacks(waitCheck);
        main.postDelayed(waitCheck, Math.max(50, waitingAlerts.peekFirst().at + ALERT_WAIT_MS - now + 50));
        // During a flood it almost certainly belongs to it. Clearing is delayed anyway, so if its
        // text says otherwise in the next few seconds this is simply undone.
        if (engine.active()) scheduleClear(alert.key, alert.group, alert.postTime, now);
    }

    /** Counts an SMS-app alert whose text has not come, and keeps it briefly in case the text still does. */
    private void countAlone(AlertRef alert, long now) {
        count(alert, SMS, now);
        countedAlone.addLast(alert);
        while (countedAlone.size() > 64 || (!countedAlone.isEmpty() && now - countedAlone.peekFirst().at > TEXT_KEEP_MS))
            countedAlone.removeFirst();
    }

    /** Counts an alert as a message in its own right. */
    private void count(AlertRef alert, String channel, long now) {
        Outcome outcome = onOtp(channel, alert.name, alert.senderKey,
                !alert.hidden && settings.isTrusted(alert.senderKey), alert.hidden, now);
        settle(alert, outcome.verdict, now);
    }

    /** Applies a verdict to an alert: hold it, or leave it be. A null verdict means "not an OTP". */
    private void settle(AlertRef alert, Verdict verdict, long now) {
        boolean held = verdict == Verdict.HOLD;
        judged.put(alert.fingerprint, new long[] {now});
        trim(judged, JUDGED_MAX);
        long[] known = lastOtpAlert.get(alert.id);
        if (known != null && alert.stamp > 0 && known[2] > alert.stamp) {
            // The conversation has moved on: its alert now shows a newer message, which is judged
            // in its own right. This verdict no longer has anything to act on.
            return;
        }
        noteAlert(alert.id, alert.stamp, held, now, !alert.practice);
        if (held) {
            scheduleClear(alert.key, alert.group, alert.postTime, now);
        } else {
            pendingClears.remove(alert.key);
            pendingClearGroups.remove(alert.key);
        }
    }

    /** Records that the alert with this id, carrying this message time, has been dealt with. */
    private void noteAlert(String id, long stamp, boolean held, long now, boolean keep) {
        lastOtpAlert.remove(id);
        lastOtpAlert.put(id, new long[] {now, held ? 1 : 0, stamp});
        trim(lastOtpAlert, KNOWN_ALERTS_MAX);
        // Kept on disk too: after a restart the SMS app will post its old alerts again.
        if (keep && stamp > 0) store.rememberAlert(id, stamp, held, now);
    }

    /** A short, stable stand-in for an alert key. Keys can embed whatever their app chose, so only this is kept. */
    static String id(String key) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < key.length(); i++) { hash ^= key.charAt(i); hash *= 0x100000001b3L; }
        return Long.toHexString(hash);
    }

    /**
     * Finds, in a queue of alerts, the one a text belongs to. A readable alert from the same sender
     * is the surest match; otherwise the alert stamped most recently before the text arrived.
     * A text that is not an OTP ({@code otpSender} null) can only belong to a hidden alert, because
     * a readable alert is only here if its own words made it an OTP. A trusted sender's text never
     * takes a readable alert that names someone else.
     */
    private AlertRef takeAlert(ArrayDeque<AlertRef> queue, long textAt, String otpSender, boolean trustedText) {
        AlertRef best = null;
        for (AlertRef alert : queue) {
            if (otpSender != null && alert.sameMessage(otpSender, textAt)) { best = alert; break; }
            if (!alert.fits(textAt)) continue;
            if (!alert.hidden && (otpSender == null || trustedText)) continue;
            if (best == null || alert.when > best.when) best = alert;
        }
        if (best != null) queue.remove(best);
        return best;
    }

    /** Finds the text an alert belongs to, among those that have already arrived: the first after its stamp. */
    private TextRef takeUnmatchedText(AlertRef alert) {
        TextRef best = null;
        for (TextRef text : unmatchedTexts) {
            if (alert.sameMessage(text.senderKey, text.at)) { best = text; break; }
            if (!alert.fits(text.at)) continue;
            // A readable alert is an OTP by its own words and names its sender: it cannot belong to
            // a text that was not an OTP, nor to a trusted sender's text under another name.
            if (!alert.hidden && (text.verdict == null || text.verdict == Verdict.TRUSTED)) continue;
            if (best == null || text.at < best.at) best = text;
        }
        if (best != null) unmatchedTexts.remove(best);
        return best;
    }

    private void forgetStale(long now) {
        while (!unmatchedTexts.isEmpty()
                && (now - unmatchedTexts.peekFirst().at > TEXT_KEEP_MS || now < unmatchedTexts.peekFirst().at))
            unmatchedTexts.removeFirst();
        settleOverdueAlerts(now);
    }

    /** Alerts whose text never came are counted on their own evidence. */
    private void settleOverdueAlerts(long now) {
        while (!waitingAlerts.isEmpty()) {
            AlertRef oldest = waitingAlerts.peekFirst();
            if (now - oldest.at < ALERT_WAIT_MS && now >= oldest.at) break;
            waitingAlerts.removeFirst();
            unansweredAlerts++;
            unansweredAt = now;
            if (!standingDown(now)) countAlone(oldest, now);
        }
        main.removeCallbacks(waitCheck);
        if (!waitingAlerts.isEmpty())
            main.postDelayed(waitCheck, Math.max(50, waitingAlerts.peekFirst().at + ALERT_WAIT_MS - now + 50));
    }

    // ------------------------------------------------------------------ the rule

    private Outcome onOtp(String channel, String name, String key, boolean trusted, boolean hidden, long now) {
        Outcome outcome = engine.onOtp(now, key, trusted, rule(false), hidden, rule(true));
        if (outcome.started) {
            floodId = now;
            store.openFlood(floodId, now);
        }
        boolean held = outcome.verdict == Verdict.HOLD;
        store.addOtp(now, channel, name, key, held ? floodId : 0);
        if (debugLog) log(channel + " OTP from '" + name + "'" + (hidden ? " (hidden)" : "") + " -> " + outcome.verdict
                + (outcome.started ? " (flood starts)" : ""));
        if (engine.active()) {
            settings.flood(engine.save(), floodId);
            scheduleEnd(now);
            if (held) syncMute();
            postStatus(now, outcome.started);
        }
        changed();
        return outcome;
    }

    /** Housekeeping that depends only on the clock. Safe to call at any time, and called often. */
    void tick(long now) {
        if (engine.active() && engine.expire(now, rule(false))) finishFlood(engine.lastOtpAt(), true);
        if (practiceEngine.active() && practiceEngine.expire(now, practiceRule())) syncMute();
        if (muteWanted != muteWantedAt(now)) syncMute();
        if (now - lastPruneAt > DAY_MS || now < lastPruneAt) {
            lastPruneAt = now;
            store.prune(now);
        }
    }

    /**
     * Closes the flood's record and lifts the silence.
     * @param ranItsCourse true when it ended because the OTPs stopped, false when the person ended it
     */
    private void finishFlood(long endedAt, boolean ranItsCourse) {
        long id = floodId;
        floodId = 0;
        settings.flood("", 0);
        long ended = Math.max(endedAt, id);
        store.closeFlood(id, ended);
        Store.Flood flood = store.flood(id);
        // Floods tend to return the same day, so stay on alert. Not after one the person dismissed
        // as a mistake, and not after a small one: under the earlier rule three sign-ins can make a
        // "flood", and that must not keep the phone on alert day after day.
        int sizeable = Settings.rule(settings.sensitivity(), Settings.QUIET_MS).count;
        if (ranItsCourse && flood != null && flood.held >= sizeable) settings.lastFloodEnded(ended);
        main.removeCallbacks(endCheck);
        main.removeCallbacks(statusLater);
        cancelAlarm();
        syncMute();
        if (flood != null && flood.held > 0) notifier.floodOver(flood); else notifier.clearStatus();
        log("flood over");
        changed();
    }

    private void scheduleEnd(long now) {
        long endsAt = engine.endsAt(rule(false));
        main.removeCallbacks(endCheck);
        main.postDelayed(endCheck, Math.max(200, endsAt - now + 100));
        // The handler clock stops while the phone sleeps; this alarm is the backstop.
        AlarmManager alarms = app.getSystemService(AlarmManager.class);
        if (alarms != null) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endsAt + 1000, alarmIntent());
    }

    private void cancelAlarm() {
        AlarmManager alarms = app.getSystemService(AlarmManager.class);
        if (alarms != null) alarms.cancel(alarmIntent());
    }

    private PendingIntent alarmIntent() {
        return PendingIntent.getBroadcast(app, 1, new Intent(app, Signals.class).setAction(Signals.TICK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void postStatus(long now, boolean force) {
        main.removeCallbacks(statusLater);
        // A flood can bring several messages a second; once a second is plenty for a status line.
        if (!force && now - lastStatusPostAt < 1000 && now >= lastStatusPostAt) {
            // Still make sure the line ends on the true count once the burst of messages pauses.
            main.postDelayed(statusLater, 1100);
            return;
        }
        lastStatusPostAt = now;
        notifier.holding(engine.held(), GuardService.connected());
    }

    // ------------------------------------------------------------------ actions

    /** Keeps notification sounds off exactly while a flood, real or practice, is arriving. */
    void syncMute() {
        main.removeCallbacks(muteCheck);
        long now = System.currentTimeMillis();
        long since = now - engine.lastOtpAt();
        boolean arriving = engine.active() && since < MUTE_TAIL_MS && since >= 0;
        if (arriving) {
            main.postDelayed(muteCheck, Math.max(200, MUTE_TAIL_MS - since + 100));
            // Keep the processor awake until then: a sleeping phone would not run that timer, and
            // every app's notifications would stay silent until something else woke it.
            if (awakeFor != engine.lastOtpAt()) {
                awakeFor = engine.lastOtpAt();
                stayAwake(MUTE_TAIL_MS - since + 3000);
            }
        } else {
            awakeFor = 0;
            releaseAwake();
        }
        muteWanted = arriving || practiceEngine.active();
        GuardService service = GuardService.live();
        if (service != null) service.mute(muteWanted);
    }

    private boolean muteWantedAt(long now) {
        long since = now - engine.lastOtpAt();
        return (engine.active() && since < MUTE_TAIL_MS && since >= 0) || practiceEngine.active();
    }

    private void stayAwake(long ms) {
        try {
            if (tailLock == null) {
                PowerManager power = app.getSystemService(PowerManager.class);
                if (power == null) return;
                tailLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AntiSmsBomb:silence");
                tailLock.setReferenceCounted(false);
            }
            tailLock.acquire(ms);
        } catch (RuntimeException e) {
            warn("could not hold a wake lock", e);
        }
    }

    private void releaseAwake() {
        try { if (tailLock != null && tailLock.isHeld()) tailLock.release(); }
        catch (RuntimeException e) { warn("could not release the wake lock", e); }
    }

    /** The tail of an alert key, enough to tell alerts apart in a test log. */
    private static String shortKey(String key) { return key.length() > 26 ? key.substring(key.length() - 26) : key; }

    private static String group(StatusBarNotification sbn) { return sbn.getPackageName() + '|' + sbn.getGroupKey(); }

    /** Schedules a held alert to be cleared from the shade. */
    private void scheduleClear(String key, String group, long postTime, long now) {
        if (!settings.clearAlerts()) return;
        pendingClears.put(key, Math.max(now, postTime) + CLEAR_DELAY_MS);
        pendingClearGroups.put(key, group);
        if (pendingClears.size() > 600) {
            String oldest = pendingClears.keySet().iterator().next();
            pendingClears.remove(oldest);
            pendingClearGroups.remove(oldest);
        }
        main.removeCallbacks(clearDue);
        main.postDelayed(clearDue, soonestClear(now));
    }

    private long soonestClear(long now) {
        long soonest = Long.MAX_VALUE;
        for (long due : pendingClears.values()) soonest = Math.min(soonest, due);
        return Math.max(50, soonest - now);
    }

    private void runPendingClears() {
        long now = System.currentTimeMillis();
        GuardService service = GuardService.live();
        main.removeCallbacks(clearDue);
        // Without the listener nothing can be cleared. Keep what is due; it is retried on reconnect.
        if (service == null) return;
        boolean cleared = false;
        for (Iterator<Map.Entry<String, Long>> it = pendingClears.entrySet().iterator(); it.hasNext();) {
            Map.Entry<String, Long> entry = it.next();
            if (entry.getValue() > now) continue;
            it.remove();
            String group = pendingClearGroups.remove(entry.getKey());
            if (!settings.clearAlerts()) continue;
            service.clear(entry.getKey());
            if (debugLog) log("cleared " + shortKey(entry.getKey()));
            if (group != null) clearedGroups.add(group);
            cleared = true;
        }
        if (cleared) {
            main.removeCallbacks(tidySummaries);
            main.postDelayed(tidySummaries, 500);
        }
        main.removeCallbacks(clearDue);
        if (!pendingClears.isEmpty()) main.postDelayed(clearDue, soonestClear(now));
    }

    /** After clearing a group's alerts, a bare "5 new messages" summary would be left behind. */
    private void clearEmptySummaries() {
        GuardService service = GuardService.live();
        if (service == null || clearedGroups.isEmpty()) return;
        Map<String, String> summaries = new LinkedHashMap<>();
        Set<String> withChildren = new HashSet<>();
        for (StatusBarNotification sbn : service.active()) {
            String group = group(sbn);
            if (!clearedGroups.contains(group)) continue;
            Notification n = sbn.getNotification();
            if (n != null && (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) summaries.put(group, sbn.getKey());
            else withChildren.add(group);
        }
        for (Map.Entry<String, String> summary : summaries.entrySet())
            if (!withChildren.contains(summary.getKey())) service.clear(summary.getValue());
        // Once nothing more is due to be cleared, these groups need no further watching.
        if (pendingClears.isEmpty()) clearedGroups.clear();
    }

    /**
     * Takes stock of the message alerts already in the shade, so that when their app posts them
     * again they are recognised as old news and not counted as new messages.
     */
    void seed() {
        GuardService service = GuardService.live();
        if (service == null) return;
        long now = System.currentTimeMillis();
        for (StatusBarNotification sbn : service.active()) {
            try {
                String channel = channelOf(sbn);
                Notification n = sbn.getNotification();
                if (channel == null || PRACTICE.equals(channel) || n == null || ignorable(sbn, n)) continue;
                Alert alert = Alert.read(sbn);
                String id = id(sbn.getKey());
                long[] known = lastOtpAlert.get(id);
                boolean sameMessage = known != null && known[2] == alert.when;
                if (!sameMessage) noteAlert(id, alert.when, false, now, alert.otp);
                if (!alert.otp) continue;
                if (!judged.containsKey(alert.fingerprint)) judged.put(alert.fingerprint, new long[] {now});
                // An alert held before a restart is still part of the flood: carry on clearing it.
                boolean held = sameMessage && known[1] == 1 && known[0] > settings.reclearAfter();
                if (held && engine.active() && !standingDown(now)) scheduleClear(sbn.getKey(), group(sbn), sbn.getPostTime(), now);
            } catch (RuntimeException | LinkageError e) {
                warn("could not read an existing alert", e);
            }
        }
        trim(judged, JUDGED_MAX);
    }

    void onListenerConnected() {
        tick(System.currentTimeMillis());
        seed();
        syncMute();
        if (!pendingClears.isEmpty()) main.post(clearDue);
        if (engine.active()) notifier.holding(engine.held(), true);
        changed();
    }

    void onListenerLost() { changed(); }

    // ------------------------------------------------------------------ practice flood

    void practiceBegin() {
        practiceEngine.reset();
        changed();
    }

    void practiceEnd() {
        practiceEngine.reset();
        syncMute();
        changed();
    }

    void practiceChanged() { changed(); }

    // ------------------------------------------------------------------ helpers

    private String channelOf(StatusBarNotification sbn) {
        String pkg = sbn.getPackageName();
        if (pkg == null) return null;
        if (pkg.equals(app.getPackageName())) {
            Notification n = sbn.getNotification();
            return n != null && Notifier.PRACTICE.equals(n.getChannelId()) ? PRACTICE : null;
        }
        if (debugShellAs != null && pkg.equals("com.android.shell")) return SHELL;
        if (pkg.equals(WHATSAPP_PKG) || pkg.equals(WHATSAPP_BUSINESS_PKG)) return settings.watchWhatsApp() ? WHATSAPP : null;
        if (settings.watchSms() && pkg.equals(smsApp())) return SMS;
        return null;
    }

    /** Alerts that are never messages: summaries, calls, ongoing work and the like. */
    private static boolean ignorable(StatusBarNotification sbn, Notification n) {
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return true;
        if (sbn.isOngoing() || !sbn.isClearable()) return true;
        String c = n.category;
        return Notification.CATEGORY_CALL.equals(c) || Notification.CATEGORY_ALARM.equals(c)
                || Notification.CATEGORY_TRANSPORT.equals(c) || Notification.CATEGORY_SERVICE.equals(c)
                || Notification.CATEGORY_PROGRESS.equals(c) || Notification.CATEGORY_NAVIGATION.equals(c)
                || Notification.CATEGORY_SYSTEM.equals(c) || Notification.CATEGORY_ERROR.equals(c);
    }

    private static void trim(LinkedHashMap<String, ?> map, int max) {
        Iterator<String> oldest = map.keySet().iterator();
        while (map.size() > max && oldest.hasNext()) { oldest.next(); oldest.remove(); }
    }

    private void changed() {
        main.removeCallbacks(notifyListeners);
        main.post(notifyListeners);
    }

    static boolean whatsAppInstalled(Context context) {
        return installed(context, WHATSAPP_PKG) || installed(context, WHATSAPP_BUSINESS_PKG);
    }

    static boolean installed(Context context, String pkg) {
        if (pkg == null || pkg.isEmpty()) return false;
        try { context.getPackageManager().getApplicationInfo(pkg, 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }

    /** For tests: a one-line summary of what the guard is doing. */
    String describe() {
        long now = System.currentTimeMillis();
        return "holding=" + engine.active() + " held=" + engine.held() + " senders=" + engine.heldSenders()
                + " silencing=" + silencing() + " practiceHolding=" + practiceEngine.active()
                + " listener=" + GuardService.connected() + " smsObserved=" + smsObserved()
                + " pendingClears=" + pendingClears.size() + " level=" + settings.effectiveSensitivity(now)
                + " paused=" + settings.paused(now) + " floods=" + store.floodCount()
                + " recorded=" + store.marks(0).size() + " lastFlood=" + lastFloodSummary()
                + " waiting=" + waitingAlerts.size() + " approximate=" + approximate();
    }

    private String lastFloodSummary() {
        java.util.List<Store.Flood> floods = store.floods(1);
        if (floods.isEmpty()) return "none";
        Store.Flood f = floods.get(0);
        return f.held + "/" + f.senders + (f.ongoing() ? "/open" : "/closed");
    }

    /** For tests: forget everything, as on a fresh install. */
    void debugReset() {
        pendingClears.clear(); pendingClearGroups.clear(); clearedGroups.clear();
        // What is known about alerts already in the shade is kept: forgetting it would make the
        // SMS app's next re-post of an old alert look like a new message.
        judged.clear(); waitingAlerts.clear(); unmatchedTexts.clear(); countedAlone.clear();
        unansweredAlerts = 0;
        settings.reclearAfter(0);
        if (engine.active()) { engine.end(); finishFlood(System.currentTimeMillis(), false); }
        engine.reset(); practiceEngine.reset();
        store.clear(0);
        settings.lastFloodEnded(0);
        settings.contentHiddenAt(0);
        settings.pauseUntil(0);
        notifier.clearStatus();
        seed();
        syncMute();
        changed();
    }

    static void log(String message) { if (debugLog) Log.d(TAG, message); }

    static void warn(String message, Throwable error) { Log.w(TAG, message, error); }
}
