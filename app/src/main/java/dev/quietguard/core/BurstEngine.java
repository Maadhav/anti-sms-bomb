package dev.quietguard.core;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Decides when a run of OTP messages is a flood.
 *
 * Callers feed it one event per OTP message, already classified and de-duplicated. It knows nothing
 * about Android. Time is wall-clock milliseconds supplied by the caller, so tests can drive it.
 *
 * A flood starts when the recent window holds enough OTPs from enough different senders, or so many
 * OTPs that the sender mix no longer matters. Messages the caller could not read count as weaker
 * evidence against a stricter rule, both to start a flood and to keep one going. A flood ends
 * after a quiet period in which nothing extended it.
 * The messages that arrived before the threshold are never held: they have already alerted.
 */
public final class BurstEngine {

    /** Thresholds. Immutable. */
    public static final class Rule {
        /** OTPs within the window needed to start a flood, when they come from enough senders. */
        public final int count;
        /** Different senders those OTPs must come from. */
        public final int senders;
        /** OTPs within the window that start a flood whatever the sender mix. */
        public final int anyCount;
        public final long windowMs;
        /** A flood ends once this long passes without another OTP. */
        public final long quietMs;

        public Rule(int count, int senders, int anyCount, long windowMs, long quietMs) {
            if (count < 2 || senders < 1 || senders > count || anyCount < count || windowMs < 1000 || quietMs < 1000)
                throw new IllegalArgumentException("bad rule");
            this.count = count; this.senders = senders; this.anyCount = anyCount;
            this.windowMs = windowMs; this.quietMs = quietMs;
        }
    }

    public enum Verdict {
        /** Not part of a flood. Let it alert normally. */
        PASS,
        /** Part of a flood. Silence and hold it. */
        HOLD,
        /** From a sender the person trusts. Never held, and not counted. */
        TRUSTED
    }

    public static final class Outcome {
        public final Verdict verdict;
        /** True only for the event that tipped the engine into a flood. */
        public final boolean started;
        Outcome(Verdict verdict, boolean started) { this.verdict = verdict; this.started = started; }
    }

    private static final int MAX_TRACKED = 64;

    private static final class Seen {
        final long at; final String sender; final boolean weak;
        Seen(long at, String sender, boolean weak) { this.at = at; this.sender = sender; this.weak = weak; }
    }

    private final ArrayDeque<Seen> recent = new ArrayDeque<>();
    private boolean active;
    private long startedAt;
    private long lastOtpAt;
    private int held;
    private final Set<String> heldSenders = new HashSet<>();

    public boolean active() { return active; }
    public long startedAt() { return startedAt; }
    public long lastOtpAt() { return lastOtpAt; }
    public int held() { return held; }
    public int heldSenders() { return heldSenders.size(); }

    /** When the current flood will end if nothing else arrives. Meaningless while calm. */
    public long endsAt(Rule rule) { return lastOtpAt + rule.quietMs; }

    /**
     * Records one message known to be an OTP and says what to do with it.
     * Call {@link #expire} first if the caller needs to know that an earlier flood just ended.
     */
    public Outcome onOtp(long now, String sender, boolean trusted, Rule rule) {
        return onOtp(now, sender, trusted, rule, false, null);
    }

    /**
     * Records one message and says what to do with it.
     *
     * Evidence comes in two strengths. A message the caller read and found to be an OTP is strong.
     * One it could not read, and only suspects, is {@code weak}. A flood starts when the strong
     * messages alone meet {@code rule}, or when all messages together meet the stricter
     * {@code weakRule}. So a few unreadable messages can never tip the ordinary rule, yet a wall of
     * them is still caught. {@code weakRule} may be null when there is no weak evidence.
     */
    public Outcome onOtp(long now, String sender, boolean trusted, Rule rule, boolean weak, Rule weakRule) {
        if (sender == null) sender = "";
        expire(now, rule);
        if (trusted) return new Outcome(Verdict.TRUSTED, false);
        boolean isWeak = weak && weakRule != null;
        prune(now, weakRule == null ? rule.windowMs : Math.max(rule.windowMs, weakRule.windowMs));
        recent.addLast(new Seen(now, sender, isWeak));
        while (recent.size() > MAX_TRACKED) recent.removeFirst();
        if (active) {
            // A known OTP always belongs to the flood. An unreadable message does only while such
            // messages are, by themselves, arriving at flood rate; otherwise a stray chat message
            // every few minutes would keep the flood, and the silence, going for ever.
            if (isWeak && !met(now, weakRule, WEAK_ONLY)) return new Outcome(Verdict.PASS, false);
            lastOtpAt = now;
            held++; heldSenders.add(sender);
            return new Outcome(Verdict.HOLD, false);
        }
        boolean flood = met(now, rule, STRONG_ONLY) || (weakRule != null && met(now, weakRule, ALL));
        if (!flood) return new Outcome(Verdict.PASS, false);
        active = true; startedAt = now; lastOtpAt = now;
        held = 1; heldSenders.clear(); heldSenders.add(sender);
        return new Outcome(Verdict.HOLD, true);
    }

    /** Ends the flood if the quiet period has passed. Returns true when it ended on this call. */
    public boolean expire(long now, Rule rule) {
        if (!active) return false;
        // If the clock was set back, measure the quiet period from the new time, so the flood
        // cannot outlast it by the size of the jump.
        if (now < lastOtpAt) lastOtpAt = now;
        if (now - lastOtpAt < rule.quietMs) return false;
        end();
        return true;
    }


    /** Ends the flood now, for example because the person asked to stop holding. */
    public void end() {
        active = false; recent.clear();
    }

    /** Forgets everything, including a flood in progress. */
    public void reset() {
        active = false; startedAt = 0; lastOtpAt = 0; held = 0;
        heldSenders.clear(); recent.clear();
    }

    private void prune(long now, long windowMs) {
        for (Iterator<Seen> it = recent.iterator(); it.hasNext();) {
            Seen seen = it.next();
            // Drop what fell out of the window, and anything stamped in the future by a clock change.
            if (now - seen.at >= windowMs || seen.at > now) it.remove();
        }
    }

    private static final int STRONG_ONLY = 0, ALL = 1, WEAK_ONLY = 2;

    /** True when the recent messages of the chosen kind, inside the rule's window, meet the rule. */
    private boolean met(long now, Rule rule, int which) {
        int total = 0;
        Set<String> distinct = new HashSet<>();
        for (Seen seen : recent) {
            if (now - seen.at >= rule.windowMs) continue;
            if ((which == STRONG_ONLY && seen.weak) || (which == WEAK_ONLY && !seen.weak)) continue;
            total++;
            distinct.add(seen.sender);
        }
        return total >= rule.anyCount || (total >= rule.count && distinct.size() >= rule.senders);
    }

    // ---- persistence: lets a flood survive the process being restarted ----

    /** Compact single-line form of the flood in progress. Empty when calm. */
    public String save() {
        if (!active) return "";
        return startedAt + "," + lastOtpAt + "," + held + "," + heldSenders.size();
    }

    /** Restores a flood saved by {@link #save}. Ignores anything malformed. */
    public void restore(String saved) {
        if (saved == null || saved.isEmpty()) return;
        String[] parts = saved.split(",");
        if (parts.length != 4) return;
        try {
            long started = Long.parseLong(parts[0]), last = Long.parseLong(parts[1]);
            int heldCount = Integer.parseInt(parts[2]), senderCount = Integer.parseInt(parts[3]);
            if (started <= 0 || last < started || heldCount < 1 || senderCount < 1) return;
            active = true; startedAt = started; lastOtpAt = last; held = heldCount;
            heldSenders.clear();
            // Sender names are not persisted here; placeholders keep the count right.
            for (int i = 0; i < senderCount; i++) heldSenders.add("\u0000restored-" + i);
            recent.clear();
        } catch (NumberFormatException ignored) {
            // Corrupt state is the same as no state.
        }
    }
}
