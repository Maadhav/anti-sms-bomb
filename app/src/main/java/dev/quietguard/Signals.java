package dev.quietguard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Internal wake-ups: the flood-end alarm and the "Stop" button on the status notification. */
public final class Signals extends BroadcastReceiver {
    static final String TICK = "dev.quietguard.TICK";
    static final String STOP = "dev.quietguard.STOP";

    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        Guard guard = Guard.of(context);
        if (TICK.equals(intent.getAction())) guard.tick(System.currentTimeMillis());
        else if (STOP.equals(intent.getAction())) guard.pause();
    }
}
