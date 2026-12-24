package dev.quietguard.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DetourTest {
    @Test public void nothingIsFoundAtTheStart() {
        assertEquals(0, Detour.found(0));
        assertEquals(0f, Detour.progress(0), 0f);
        assertFalse(Detour.over(0));
        assertEquals(7_000, Detour.untilNextChange(0));
    }

    @Test public void findingsArriveOneAtATimeAndInOrder() {
        int before = 0;
        for (long t = 0; t < Detour.LENGTH_MS; t += 250) {
            int now = Detour.found(t);
            assertTrue("a finding went away at " + t, now >= before);
            assertTrue("two findings at once at " + t, now - before <= 1);
            before = now;
        }
        assertEquals(Detour.FINDINGS, before);
    }

    @Test public void theNextChangeIsExactlyWhenSomethingChanges() {
        long t = 0;
        int changes = 0;
        while (!Detour.over(t)) {
            long wait = Detour.untilNextChange(t);
            assertTrue(wait > 0);
            int found = Detour.found(t);
            assertEquals("changed early", found, Detour.found(t + wait - 1));
            t += wait;
            assertTrue("nothing changed", Detour.over(t) || Detour.found(t) == found + 1);
            changes++;
        }
        assertEquals(Detour.FINDINGS + 1, changes);
        assertEquals(Detour.LENGTH_MS, t);
    }

    @Test public void itEndsAfterAMinuteAndStaysEnded() {
        assertFalse(Detour.over(Detour.LENGTH_MS - 1));
        assertTrue(Detour.over(Detour.LENGTH_MS));
        assertTrue(Detour.over(Detour.LENGTH_MS * 50));
        assertEquals(-1, Detour.untilNextChange(Detour.LENGTH_MS));
        assertEquals(1f, Detour.progress(Detour.LENGTH_MS * 50), 0f);
        assertEquals(Detour.FINDINGS, Detour.found(Detour.LENGTH_MS * 50));
    }

    @Test public void aClockThatWentBackwardsStartsTheSearchAgain() {
        assertEquals(0, Detour.found(-5_000));
        assertEquals(0f, Detour.progress(-5_000), 0f);
        assertEquals(7_000, Detour.untilNextChange(-5_000));
    }
}
