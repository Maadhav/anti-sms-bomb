package dev.quietguard.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FloodShapeTest {
    private static final long M = 60_000;

    @Test public void countsEachMinute() {
        long start = 1_000_000;
        long[] times = {start, start + 10, start + M, start + M + 1, start + M + 2, start + 3 * M};
        assertEquals("2 3 0 1", FloodShape.perMinute(times, start, start + 3 * M, 30));
    }

    @Test public void aFloodWithinOneMinuteIsOneNumber() {
        long start = 5 * M;
        assertEquals("3", FloodShape.perMinute(new long[] {start, start + 5, start + 59_999}, start, start + 59_999, 30));
    }

    @Test public void timesOutsideTheFloodAreLeftOut() {
        long start = 10 * M;
        assertEquals("1 1", FloodShape.perMinute(new long[] {start - 1, start, start + M, start + M + 1}, start, start + M, 30));
    }

    @Test public void aLongFloodIsCutShortAndSaysSo() {
        long start = 0;
        long[] times = {0, M, 2 * M, 9 * M};
        assertEquals("1 1 1 +7", FloodShape.perMinute(times, start, 9 * M, 3));
    }

    @Test public void nothingToCountGivesNothing() {
        assertEquals("0", FloodShape.perMinute(new long[0], 0, 0, 30));
        assertEquals("", FloodShape.perMinute(new long[] {1}, 10, 5, 30));
        assertEquals("", FloodShape.perMinute(new long[] {1}, 0, 5, 0));
    }
}
