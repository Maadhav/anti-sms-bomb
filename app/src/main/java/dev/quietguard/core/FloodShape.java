package dev.quietguard.core;

/**
 * A flood as numbers only: how many OTPs arrived in each minute. This is what a person can choose
 * to send to the developer, because it says how fast a flood built up without saying anything
 * about who sent it or what the messages said.
 */
public final class FloodShape {
    private FloodShape() {}

    /**
     * Counts of the given arrival times in each minute from {@code start} to {@code end}, as
     * "3 9 12 5". At most {@code cap} minutes are listed; a longer flood ends in "+" and the
     * number of minutes left out. Times outside the span are ignored.
     */
    public static String perMinute(long[] times, long start, long end, int cap) {
        if (end < start || cap <= 0) return "";
        int minutes = (int) Math.min(Integer.MAX_VALUE / 2, (end - start) / 60_000 + 1);
        int listed = Math.min(minutes, cap);
        int[] counts = new int[listed];
        for (long at : times) {
            if (at < start || at > end) continue;
            long slot = (at - start) / 60_000;
            if (slot < listed) counts[(int) slot]++;
        }
        StringBuilder out = new StringBuilder();
        for (int count : counts) {
            if (out.length() > 0) out.append(' ');
            out.append(count);
        }
        if (minutes > listed) out.append(" +").append(minutes - listed);
        return out.toString();
    }
}
