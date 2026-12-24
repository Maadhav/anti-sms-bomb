package dev.quietguard;

import android.content.Context;
import android.content.SharedPreferences;
import dev.quietguard.core.BurstEngine;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Everything the person can choose, plus the little state that must survive a restart. */
final class Settings {
    static final int EARLY = 0, BALANCED = 1, HEAVY = 2;
    static final long PAUSE_MS = 10 * 60_000L;
    /** A flood ends after this long with no new OTP. Floods often come in waves a minute or two apart. */
    static final long QUIET_MS = 5 * 60_000L;
    /** After a flood, the earliest rule applies for this long: attacks tend to return the same day. */
    static final long ALERT_MS = 24 * 60 * 60_000L;

    private static final char SEP = '\u001f';
    private final SharedPreferences p;

    Settings(Context context) {
        // The application context can be missing while an activity is still being attached.
        Context app = context.getApplicationContext();
        p = (app != null ? app : context).getSharedPreferences("guard", Context.MODE_PRIVATE);
    }

    static final int THEME_SYSTEM = 0, THEME_LIGHT = 1, THEME_DARK = 2;

    /** How the app should look: following the phone, or always light or always dark. */
    int theme() {
        int value = p.getInt("theme", THEME_SYSTEM);
        return value < THEME_SYSTEM || value > THEME_DARK ? THEME_SYSTEM : value;
    }
    void theme(int value) { p.edit().putInt("theme", value).apply(); }

    boolean enabled() { return p.getBoolean("enabled", true); }
    void enabled(boolean on) { p.edit().putBoolean("enabled", on).apply(); }

    long pausedUntil() { return p.getLong("pausedUntil", 0); }
    boolean paused(long now) { return pausedUntil() > now; }
    void pauseUntil(long time) { p.edit().putLong("pausedUntil", time).apply(); }

    int sensitivity() {
        int level = p.getInt("sensitivity", BALANCED);
        return level < EARLY || level > HEAVY ? BALANCED : level;
    }
    void sensitivity(int level) { p.edit().putInt("sensitivity", level).apply(); }

    /**
     * The thresholds for each level. A real flood brings dozens of OTPs from dozens of brands, so
     * the number of different senders matters more than the raw count: two or three sign-ins in a
     * row never reach four senders.
     */
    static BurstEngine.Rule rule(int level, long quietMs) {
        switch (level) {
            case EARLY: return new BurstEngine.Rule(3, 3, 5, 5 * 60_000L, quietMs);
            case HEAVY: return new BurstEngine.Rule(8, 6, 12, 60_000L, quietMs);
            default: return new BurstEngine.Rule(5, 4, 8, 2 * 60_000L, quietMs);
        }
    }

    /**
     * The thresholds for an alert whose content Android hid and no text confirmed. Android hides far
     * more than OTPs (in testing, most messages with a number in them), so such alerts are weaker
     * evidence and the bar is higher. A real flood still clears it within seconds.
     */
    static BurstEngine.Rule blindRule(int level, long quietMs) {
        // No "this many from anyone" shortcut here: one lively chat must never look like a flood.
        switch (level) {
            case EARLY: return new BurstEngine.Rule(5, 4, NEVER, 5 * 60_000L, quietMs);
            case HEAVY: return new BurstEngine.Rule(12, 8, NEVER, 60_000L, quietMs);
            default: return new BurstEngine.Rule(8, 6, NEVER, 2 * 60_000L, quietMs);
        }
    }

    private static final int NEVER = 100_000;

    /**
     * Alerts held before this moment are no longer cleared again when their app brings them back.
     * Set when the person stops a flood by hand or starts trusting a sender: both mean "show me".
     */
    long reclearAfter() { return p.getLong("reclearAfter", 0); }
    void reclearAfter(long time) { p.edit().putLong("reclearAfter", time).apply(); }

    /** When Android last hid an alert's content from this app. 0 if it never has. */
    long contentHiddenAt() { return p.getLong("contentHiddenAt", 0); }
    void contentHiddenAt(long time) { p.edit().putLong("contentHiddenAt", time).apply(); }

    /** True on phones where Android has recently been hiding message content from this app. */
    boolean contentHidden(long now) {
        long at = contentHiddenAt();
        return at > 0 && now - at < 30L * 24 * 60 * 60_000 && now >= at;
    }

    long lastFloodEnded() { return p.getLong("lastFloodEnded", 0); }
    void lastFloodEnded(long time) { p.edit().putLong("lastFloodEnded", time).apply(); }

    /** True while the earliest rule is in force because a flood ended recently. */
    boolean onAlert(long now) {
        long ended = lastFloodEnded();
        return ended > 0 && now >= ended && now - ended < ALERT_MS && sensitivity() != EARLY;
    }

    int effectiveSensitivity(long now) { return onAlert(now) ? EARLY : sensitivity(); }

    /** Remove held alerts from the notification shade, not just silence them. */
    boolean clearAlerts() { return p.getBoolean("clearAlerts", true); }
    void clearAlerts(boolean on) { p.edit().putBoolean("clearAlerts", on).apply(); }

    boolean watchSms() { return p.getBoolean("watchSms", true); }
    void watchSms(boolean on) { p.edit().putBoolean("watchSms", on).apply(); }

    boolean watchWhatsApp() { return p.getBoolean("watchWhatsApp", true); }
    void watchWhatsApp(boolean on) { p.edit().putBoolean("watchWhatsApp", on).apply(); }

    /** The person has been shown the optional setup steps and chose to move on. */
    boolean setupDismissed() { return p.getBoolean("setupDismissed", false); }
    void setupDismissed(boolean done) { p.edit().putBoolean("setupDismissed", done).apply(); }

    /** They were sent to the notification-access screen at least once. */
    boolean accessAttempted() { return p.getBoolean("accessAttempted", false); }

    /** True once the person has said what they want the app for, or was using it before it asked. */
    boolean welcomed() { return p.getBoolean("welcomed", false); }
    void welcomed(boolean done) { p.edit().putBoolean("welcomed", done).apply(); }
    void accessAttempted(boolean tried) { p.edit().putBoolean("accessAttempted", tried).apply(); }

    // ---- senders that are always let through ----

    static final class Trusted {
        final String key, name;
        Trusted(String key, String name) { this.key = key; this.name = name; }
    }

    List<Trusted> trusted() {
        List<Trusted> list = new ArrayList<>();
        for (String entry : p.getStringSet("trusted", Collections.<String>emptySet())) {
            int cut = entry.indexOf(SEP);
            if (cut > 0) list.add(new Trusted(entry.substring(0, cut), entry.substring(cut + 1)));
        }
        Collections.sort(list, (a, b) -> a.name.compareToIgnoreCase(b.name));
        return list;
    }

    boolean isTrusted(String key) {
        if (key == null || key.isEmpty()) return false;
        String prefix = key + SEP;
        for (String entry : p.getStringSet("trusted", Collections.<String>emptySet()))
            if (entry.startsWith(prefix)) return true;
        return false;
    }

    void trust(String key, String name, boolean on) {
        if (key == null || key.isEmpty()) return;
        Set<String> next = new HashSet<>();
        String prefix = key + SEP;
        for (String entry : p.getStringSet("trusted", Collections.<String>emptySet()))
            if (!entry.startsWith(prefix)) next.add(entry);
        if (on) next.add(prefix + (name == null || name.isEmpty() ? key : name));
        SharedPreferences.Editor editor = p.edit().putStringSet("trusted", next);
        if (on) editor.putLong("reclearAfter", System.currentTimeMillis());
        editor.apply();
    }

    // ---- flood in progress, kept so a restart mid-flood carries on ----

    String floodState() { return p.getString("floodState", ""); }
    long floodId() { return p.getLong("floodId", 0); }
    void flood(String state, long id) { p.edit().putString("floodState", state).putLong("floodId", id).apply(); }
}
