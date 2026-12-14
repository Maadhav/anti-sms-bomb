package dev.quietguard.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.quietguard.core.BurstEngine.Outcome;
import dev.quietguard.core.BurstEngine.Rule;
import dev.quietguard.core.BurstEngine.Verdict;
import org.junit.Test;

public class BurstEngineTest {
    // 4 OTPs from 3 senders in 2 minutes, or 6 from anyone. Ends after 2 quiet minutes.
    private static final Rule RULE = new Rule(4, 3, 6, 120_000, 120_000);
    private static final long T0 = 1_800_000_000_000L;

    private static Outcome otp(BurstEngine e, long at, String sender) { return e.onOtp(T0 + at, sender, false, RULE); }

    @Test public void oneRequestedCodePasses() {
        BurstEngine e = new BurstEngine();
        assertEquals(Verdict.PASS, otp(e, 0, "bank").verdict);
        assertFalse(e.active());
    }

    @Test public void floodStartsOnTheMessageThatMeetsTheRule() {
        BurstEngine e = new BurstEngine();
        assertEquals(Verdict.PASS, otp(e, 0, "a").verdict);
        assertEquals(Verdict.PASS, otp(e, 1000, "b").verdict);
        assertEquals(Verdict.PASS, otp(e, 2000, "c").verdict);
        Outcome fourth = otp(e, 3000, "d");
        assertEquals(Verdict.HOLD, fourth.verdict);
        assertTrue(fourth.started);
        assertTrue(e.active());
        assertEquals(1, e.held());
    }

    @Test public void everythingAfterTheStartIsHeldAndCounted() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 4; i++) otp(e, i * 1000, "s" + i);
        for (int i = 4; i < 40; i++) {
            Outcome o = otp(e, i * 1000, "s" + (i % 12));
            assertEquals(Verdict.HOLD, o.verdict);
            assertFalse(o.started);
        }
        assertEquals(37, e.held());
        assertEquals(12, e.heldSenders());
    }

    @Test public void oneServiceResendingThreeTimesIsNotAFlood() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 3; i++) assertEquals(Verdict.PASS, otp(e, i * 20_000, "bank").verdict);
        assertFalse(e.active());
    }

    @Test public void twoServicesBackToBackAreNotAFlood() {
        BurstEngine e = new BurstEngine();
        assertEquals(Verdict.PASS, otp(e, 0, "bank").verdict);
        assertEquals(Verdict.PASS, otp(e, 10_000, "bank").verdict);
        assertEquals(Verdict.PASS, otp(e, 30_000, "shop").verdict);
        assertEquals(Verdict.PASS, otp(e, 45_000, "shop").verdict);
        assertEquals(Verdict.PASS, otp(e, 60_000, "bank").verdict);
        assertFalse(e.active());
    }

    @Test public void oneSenderHammeringEventuallyCounts() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 5; i++) assertEquals(Verdict.PASS, otp(e, i * 2000, "same").verdict);
        assertTrue(otp(e, 10_000, "same").started);
    }

    @Test public void slowCodesNeverAccumulate() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 200; i++) assertEquals(Verdict.PASS, otp(e, i * 41_000L, "s" + i).verdict);
    }

    @Test public void messageExactlyAtTheWindowEdgeHasExpired() {
        BurstEngine e = new BurstEngine();
        otp(e, 0, "a"); otp(e, 1000, "b"); otp(e, 2000, "c");
        // "a" is exactly 2 minutes old and no longer counts, so this is the third, not the fourth.
        assertEquals(Verdict.PASS, otp(e, 120_000, "d").verdict);
        assertTrue(otp(e, 120_500, "e").started);
    }

    @Test public void floodEndsAfterTheQuietPeriod() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 6; i++) otp(e, i * 1000, "s" + i);
        assertTrue(e.active());
        assertFalse(e.expire(T0 + 5000 + 119_999, RULE));
        assertTrue(e.expire(T0 + 5000 + 120_000, RULE));
        assertFalse(e.active());
        assertEquals(T0 + 5000 + 120_000, e.endsAt(RULE));
    }

    @Test public void eachHeldMessageExtendsTheFlood() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 4; i++) otp(e, i * 1000, "s" + i);
        assertEquals(Verdict.HOLD, otp(e, 100_000, "late").verdict);
        assertFalse(e.expire(T0 + 200_000, RULE));
        assertTrue(e.expire(T0 + 220_000, RULE));
    }

    @Test public void afterAFloodTheCountStartsFromNothing() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 10; i++) otp(e, i * 1000, "s" + i);
        Outcome after = otp(e, 9000 + 120_000, "bank");
        assertEquals(Verdict.PASS, after.verdict);
        assertFalse(e.active());
    }

    @Test public void aSecondWaveIsCaughtAgain() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 10; i++) otp(e, i * 1000, "s" + i);
        long wave = 9000 + 200_000;
        for (int i = 0; i < 3; i++) assertEquals(Verdict.PASS, otp(e, wave + i * 500, "w" + i).verdict);
        assertTrue(otp(e, wave + 1500, "w3").started);
        assertEquals(1, e.held());
    }

    @Test public void trustedSenderIsNeverHeldAndNeverCounts() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 20; i++)
            assertEquals(Verdict.TRUSTED, e.onOtp(T0 + i * 1000, "mybank", true, RULE).verdict);
        assertFalse(e.active());
        for (int i = 0; i < 4; i++) otp(e, 30_000 + i * 1000, "s" + i);
        assertEquals(Verdict.TRUSTED, e.onOtp(T0 + 40_000, "mybank", true, RULE).verdict);
        assertEquals(1, e.held());
    }

    @Test public void stoppingByHandEndsTheFloodAtOnce() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 4; i++) otp(e, i * 1000, "s" + i);
        e.end();
        assertFalse(e.active());
        assertEquals(Verdict.PASS, otp(e, 5000, "bank").verdict);
    }

    @Test public void clockSetBackDoesNotStartAFlood() {
        BurstEngine e = new BurstEngine();
        otp(e, 600_000, "a"); otp(e, 601_000, "b"); otp(e, 602_000, "c");
        // The clock is set back ten minutes: the three earlier stamps are now in the future.
        assertEquals(Verdict.PASS, otp(e, 0, "d").verdict);
        assertFalse(e.active());
    }

    @Test public void clockSetBackMidFloodDoesNotStretchIt() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 4; i++) otp(e, 3_600_000 + i * 1000, "s" + i);
        assertTrue(e.active());
        // An hour is taken off the clock. The flood must end two quiet minutes from now, not in an hour.
        assertFalse(e.expire(T0 + 10_000, RULE));
        assertFalse(e.expire(T0 + 10_000 + 119_000, RULE));
        assertTrue(e.expire(T0 + 10_000 + 120_000, RULE));
    }



    @Test public void aFloodSurvivesARestart() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 9; i++) otp(e, i * 1000, "s" + i);
        BurstEngine restored = new BurstEngine();
        restored.restore(e.save());
        assertTrue(restored.active());
        assertEquals(e.held(), restored.held());
        assertEquals(e.heldSenders(), restored.heldSenders());
        assertEquals(e.startedAt(), restored.startedAt());
        assertEquals(Verdict.HOLD, otp(restored, 9000, "next").verdict);
        assertTrue(restored.expire(T0 + 9000 + 120_000, RULE));
    }

    // Weak evidence: 8 from 6 senders, or 12 from anyone, in the same two minutes.
    private static final Rule WEAK = new Rule(8, 6, 12, 120_000, 120_000);

    private static Outcome weak(BurstEngine e, long at, String sender) { return e.onOtp(T0 + at, sender, false, RULE, true, WEAK); }
    private static Outcome strong(BurstEngine e, long at, String sender) { return e.onOtp(T0 + at, sender, false, RULE, false, WEAK); }

    @Test public void unreadableMessagesNeedTheStricterRule() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 7; i++) assertEquals(Verdict.PASS, weak(e, i * 1000, "w" + i).verdict);
        assertTrue(weak(e, 7000, "w7").started);
    }

    @Test public void aFewUnreadableMessagesCannotTipTheOrdinaryRule() {
        BurstEngine e = new BurstEngine();
        // A busy chat app (four unreadable alerts) and then one real code: five messages from five
        // senders, which would be a flood if they were all known OTPs.
        for (int i = 0; i < 4; i++) weak(e, i * 1000, "chat" + i);
        assertEquals(Verdict.PASS, strong(e, 5000, "bank").verdict);
        assertFalse(e.active());
    }

    @Test public void knownOtpsAloneStillMeetTheOrdinaryRule() {
        BurstEngine e = new BurstEngine();
        weak(e, 0, "chat0"); weak(e, 500, "chat1");
        for (int i = 0; i < 3; i++) assertEquals(Verdict.PASS, strong(e, 1000 + i * 1000, "s" + i).verdict);
        assertTrue(strong(e, 4000, "s3").started);
    }

    @Test public void knownAndUnreadableTogetherMeetTheStricterRule() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 3; i++) strong(e, i * 1000, "s" + i);
        for (int i = 0; i < 4; i++) assertEquals(Verdict.PASS, weak(e, 3000 + i * 1000, "w" + i).verdict);
        assertTrue(weak(e, 7000, "w4").started);
    }

    @Test public void strayUnreadableMessagesDoNotKeepAFloodAlive() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 6; i++) strong(e, i * 1000, "s" + i);
        assertTrue(e.active());
        int heldBefore = e.held();
        // The flood has stopped. A chat message Android hides arrives every 100 seconds.
        for (int i = 1; i <= 3; i++) {
            long at = 5000 + i * 100_000;
            if (at - 5000 >= 120_000) break;
            assertEquals(Verdict.PASS, weak(e, at, "chat").verdict);
        }
        assertEquals(heldBefore, e.held());
        assertTrue("the flood still ends two quiet minutes after its last real OTP", e.expire(T0 + 5000 + 120_000, RULE));
    }

    @Test public void unreadableMessagesRightAfterARealFloodAreNotPulledIn() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 6; i++) strong(e, i * 1000, "s" + i);
        // Three chats, seconds after the flood's last OTP: with the flood's own messages they would
        // make eight from eight senders, but by themselves they are just three chat messages.
        for (int i = 0; i < 3; i++) assertEquals(Verdict.PASS, weak(e, 8000 + i * 4000, "chat" + i).verdict);
        assertEquals("only the flood's own three held messages", 3, e.held());
    }

    @Test public void unreadableMessagesAtFloodRateKeepTheirFloodGoing() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 8; i++) weak(e, i * 1000, "w" + i);
        assertTrue(e.active());
        for (int i = 8; i < 40; i++) assertEquals(Verdict.HOLD, weak(e, i * 1000, "w" + (i % 14)).verdict);
        assertFalse(e.expire(T0 + 39_000 + 119_000, WEAK));
        // Once they slow to a trickle they stop counting.
        assertEquals(Verdict.PASS, weak(e, 39_000 + 118_000, "w1").verdict);
    }

    @Test public void aKnownOtpDuringAFloodIsAlwaysHeld() {
        BurstEngine e = new BurstEngine();
        for (int i = 0; i < 8; i++) weak(e, i * 1000, "w" + i);
        assertEquals(Verdict.HOLD, strong(e, 100_000, "bank").verdict);
    }

    @Test public void calmStateSavesAsNothingAndGarbageIsIgnored() {
        BurstEngine e = new BurstEngine();
        assertEquals("", e.save());
        for (String junk : new String[] {null, "", "x", "1,2,3", "a,b,c,d", "0,0,0,0", "5,4,1,1", "9,9,0,1"}) {
            e.restore(junk);
            assertFalse(e.active());
        }
    }

    @Test(expected = IllegalArgumentException.class) public void ruleNeedingMoreSendersThanMessagesIsRejected() {
        new Rule(3, 4, 6, 120_000, 120_000);
    }
}
