package dev.quietguard;

import android.app.Notification;
import android.app.Person;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.StatusBarNotification;
import dev.quietguard.core.OtpClassifier;
import dev.quietguard.core.Sender;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * What one message alert tells us: who it is from, whether it is an OTP, and a fingerprint that
 * stays the same when the app merely re-posts it. The text is read in memory and never kept.
 */
final class Alert {
    /** Display name of the sender, or "" when Android hid it. */
    String name = "";
    /** Key for counting distinct senders. Never empty. */
    String senderKey = "";
    String text = "";
    /** Android replaced the text because its own classifier found a one-time code in it. */
    boolean redacted;
    boolean otp;
    String fingerprint = "";
    /** The time the alert says its message is from. The same before and after Android hides the text. */
    long when;

    private static String placeholder;
    private static String placeholderLanguage;

    static Alert read(StatusBarNotification sbn) {
        Alert alert = new Alert();
        Notification n = sbn.getNotification();
        Bundle extras = n.extras == null ? Bundle.EMPTY : n.extras;
        CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence body = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (body == null || body.length() == 0) body = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence who = null;
        // Only a message's own timestamp says "this is a new message"; an alert's time changes on any repost.
        long stamp = 0;

        // A conversation alert carries its messages as bundles. They are read by key here because
        // the framework's own reader is not available to apps before Android 11.
        Parcelable[] bundled = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (bundled != null) {
            for (int i = bundled.length - 1; i >= 0; i--) {
                if (!(bundled[i] instanceof Bundle)) continue;
                Bundle latest = (Bundle) bundled[i];
                CharSequence said = latest.getCharSequence("text");
                if (said != null) body = said;
                long time = latest.getLong("time", 0);
                if (time > 0) stamp = time;
                if (Build.VERSION.SDK_INT >= 28) {
                    Parcelable person = latest.getParcelable("sender_person");
                    if (person instanceof Person) who = ((Person) person).getName();
                }
                if (who == null) who = latest.getCharSequence("sender");
                break;
            }
        }
        // In a group chat the title is the group; the person who wrote is not who "sent the OTP".
        boolean group = extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false);
        CharSequence sender = !group && who != null && who.length() > 0 ? who : title;

        alert.when = n.when;
        alert.text = body == null ? "" : body.toString();
        alert.redacted = !alert.text.isEmpty() && alert.text.equals(redactionPlaceholder());
        String conversation = sbn.getPackageName() + '|' + (n.getShortcutId() != null ? n.getShortcutId() : sbn.getKey());
        if (alert.redacted) {
            // Android also swaps the title for the app's name. The conversation still tells senders apart.
            alert.name = "";
            alert.senderKey = "hidden:" + Integer.toHexString(conversation.hashCode());
            alert.fingerprint = sbn.getKey() + "|r|" + n.when;
        } else {
            alert.name = Sender.name(sender == null ? "" : sender.toString());
            String key = Sender.key(alert.name);
            alert.senderKey = key.isEmpty() ? "unnamed:" + Integer.toHexString(conversation.hashCode()) : key;
            alert.fingerprint = sbn.getKey() + '|' + stamp + '|' + alert.text.hashCode();
        }
        alert.otp = alert.redacted || looksLikeOtp(alert.text);
        return alert;
    }

    /**
     * SMS apps post the same alert again and again (Google Messages re-posts every unread
     * conversation whenever a text arrives), so the answer for a given text is kept for a while.
     * The key is a hash of the text; the text itself is not kept.
     */
    private static final LinkedHashMap<Long, Boolean> VERDICTS = new LinkedHashMap<Long, Boolean>(256, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, Boolean> eldest) { return size() > 512; }
    };

    private static boolean looksLikeOtp(String text) {
        if (text.isEmpty()) return false;
        long key = ((long) text.hashCode() << 32) ^ (text.length() * 2654435761L) ^ text.charAt(text.length() / 2);
        Boolean known = VERDICTS.get(key);
        if (known != null) return known;
        boolean otp = OtpClassifier.isOtp(text);
        VERDICTS.put(key, otp);
        return otp;
    }

    /** The text Android 15 and later put in place of an OTP alert's content, in the phone's language. */
    private static String redactionPlaceholder() {
        // The placeholder is in the phone's language, so it is looked up again when that changes.
        String language = Locale.getDefault().toLanguageTag();
        if (placeholder == null || !language.equals(placeholderLanguage)) {
            placeholderLanguage = language;
            String found = "";
            try {
                Resources system = Resources.getSystem();
                int id = system.getIdentifier("redacted_notification_message", "string", "android");
                if (id != 0) found = system.getString(id);
            } catch (RuntimeException e) {
                Guard.warn("could not read the redaction placeholder", e);
            }
            placeholder = found.isEmpty() ? "\u0000none" : found;
        }
        return placeholder;
    }
}
