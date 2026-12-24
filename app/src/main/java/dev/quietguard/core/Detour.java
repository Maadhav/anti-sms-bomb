package dev.quietguard.core;

/**
 * The timing of the slow search shown to someone who opens the app hoping to send a flood rather
 * than stop one: a minute of looking for a send button that does not exist, one finding at a time.
 * Everything follows from how long ago the search began, so the screen can be rebuilt at any moment.
 */
public final class Detour {
    /** How long the search runs before it says there is nothing to find. */
    public static final long LENGTH_MS = 60_000;
    /** When each finding appears, counted from the start. */
    private static final long[] FINDINGS_AT = {7_000, 16_000, 27_000, 39_000, 52_000};
    public static final int FINDINGS = FINDINGS_AT.length;

    private Detour() {}

    public static boolean over(long elapsed) { return elapsed >= LENGTH_MS; }

    /** How many findings are on show. */
    public static int found(long elapsed) {
        int count = 0;
        for (long at : FINDINGS_AT) if (elapsed >= at) count++;
        return count;
    }

    /** How full the bar is, from 0 to 1. */
    public static float progress(long elapsed) {
        if (elapsed <= 0) return 0f;
        return elapsed >= LENGTH_MS ? 1f : (float) elapsed / LENGTH_MS;
    }

    /** Milliseconds until the screen next changes, or -1 once the search is over. */
    public static long untilNextChange(long elapsed) {
        if (over(elapsed)) return -1;
        long now = Math.max(0, elapsed);
        for (long at : FINDINGS_AT) if (now < at) return at - now;
        return LENGTH_MS - now;
    }
}
