package dev.quietguard;

import android.os.Handler;
import android.os.Looper;

/**
 * A harmless rehearsal. The app posts ten OTP-style alerts of its own, one a second, and they go
 * through the same listener, rule, silencing and clearing as a real flood. Nothing is recorded.
 */
final class Practice {
    static final int TOTAL = 10;
    static final long GAP_MS = 1000;
    /** A practice flood needs no waiting-for-waves tail. */
    static final long QUIET_MS = 60_000;

    static final int WAITING = 0, SENT = 1, ALERTED = 2, HELD = 3;

    private static final int[] SENDERS = {
        R.string.practice_sender_1, R.string.practice_sender_2, R.string.practice_sender_3, R.string.practice_sender_4,
        R.string.practice_sender_5, R.string.practice_sender_6, R.string.practice_sender_7, R.string.practice_sender_8,
        R.string.practice_sender_9, R.string.practice_sender_10};

    private final Guard guard;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final int[] slots = new int[TOTAL];
    private boolean running, finished;
    private int sent;

    private final Runnable next = this::postNext;
    private final Runnable finish = this::finish;

    Practice(Guard guard) { this.guard = guard; }

    boolean running() { return running; }
    boolean finished() { return finished; }
    int sent() { return sent; }
    int slot(int index) { return slots[index]; }

    int count(int state) {
        int n = 0;
        for (int slot : slots) if (slot == state) n++;
        return n;
    }

    void start() {
        if (running) return;
        for (int i = 0; i < TOTAL; i++) slots[i] = WAITING;
        sent = 0; running = true; finished = false;
        guard.notifier.clearPractice();
        guard.practiceBegin();
        main.post(next);
    }

    private void postNext() {
        if (!running) return;
        if (sent >= TOTAL) {
            // Give the last held alert time to be cleared before tidying up.
            main.postDelayed(finish, Guard.CLEAR_DELAY_MS + 1500);
            return;
        }
        int index = sent++;
        if (slots[index] == WAITING) slots[index] = SENT;
        String code = String.valueOf(100000 + (int) ((System.nanoTime() / 7919 + index * 104729L) % 900000));
        guard.notifier.practice(index, guard.app.getString(SENDERS[index]),
                guard.app.getString(R.string.practice_notification_text, code));
        guard.practiceChanged();
        main.postDelayed(next, GAP_MS);
    }

    /** The listener saw practice alert number {@code notificationId - PRACTICE_BASE} and judged it. */
    void judged(int notificationId, boolean held) {
        int index = notificationId - Notifier.PRACTICE_BASE;
        if (index < 0 || index >= TOTAL) return;
        slots[index] = held ? HELD : ALERTED;
        guard.practiceChanged();
    }

    private void finish() {
        running = false; finished = true;
        guard.notifier.clearPractice();
        guard.practiceEnd();
    }

    /** Stops a practice in progress, for example when the screen is left. */
    void cancel() {
        if (!running) return;
        main.removeCallbacks(next);
        main.removeCallbacks(finish);
        finish();
    }
}
