package dev.quietguard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Test hooks for driving the app from adb without sending a single real message. Exists only in
 * debug builds.
 *
 *   adb shell am broadcast -n dev.quietguard/.DebugReceiver -a dev.quietguard.debug.SMS --es sender VM-TEST --es body "Your OTP is 123456"
 *   ... -a dev.quietguard.debug.SHELL --es mode counted|smsapp|off   (how alerts posted with "cmd notification post" are treated)
 *   ... -a dev.quietguard.debug.SMSMODE --es mode on|off|auto        (pretend the SMS permission is or is not granted)
 *   ... -a dev.quietguard.debug.QUIET --el ms 8000                   (shorten the flood-end wait; 0 restores it)
 *   ... -a dev.quietguard.debug.STATE                                (prints one line to logcat, tag AsbState)
 *   ... -a dev.quietguard.debug.RECONNECT                            (same as the Reconnect button)
 *   ... -a dev.quietguard.debug.PAUSE                                (same as tapping Stop on the notification)
 *   ... -a dev.quietguard.debug.TRUST --es sender VM-MYBANK [--es mode off]
 *   ... -a dev.quietguard.debug.LEVEL --ei level 0|1|2
 *   ... -a dev.quietguard.debug.CLEAR_SHELL                          (removes the test alerts adb posted)
 *   ... -a dev.quietguard.debug.RESET
 */
public final class DebugReceiver extends BroadcastReceiver {
    private static final String PREFIX = "dev.quietguard.debug.";

    @Override public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (action == null || !action.startsWith(PREFIX)) return;
        Guard guard = Guard.of(context);
        switch (action.substring(PREFIX.length())) {
            case "SMS":
                guard.onSms(intent.getStringExtra("sender"), intent.getStringExtra("body"), System.currentTimeMillis());
                break;
            case "SHELL": {
                String mode = intent.getStringExtra("mode");
                Guard.debugShellAs = "counted".equals(mode) || "smsapp".equals(mode) ? mode : null;
                break;
            }
            case "SMSMODE": {
                String mode = intent.getStringExtra("mode");
                Guard.debugSmsObserved = "on".equals(mode) ? Boolean.TRUE : "off".equals(mode) ? Boolean.FALSE : null;
                break;
            }
            case "QUIET":
                Guard.debugQuietMs = intent.getLongExtra("ms", 0);
                guard.ruleChanged();
                break;
            case "RESET":
                guard.debugReset();
                for (Settings.Trusted trusted : guard.settings.trusted()) guard.settings.trust(trusted.key, trusted.name, false);
                break;
            case "CLEAR_SHELL": {
                GuardService service = GuardService.live();
                if (service != null)
                    for (android.service.notification.StatusBarNotification sbn : service.active())
                        if ("com.android.shell".equals(sbn.getPackageName())) service.clear(sbn.getKey());
                break;
            }
            case "RECONNECT":
                GuardService.reconnect(context);
                break;
            case "PAUSE":
                guard.pause();
                break;
            case "TRUST":
                guard.settings.trust(dev.quietguard.core.Sender.key(intent.getStringExtra("sender")),
                        dev.quietguard.core.Sender.name(intent.getStringExtra("sender")), !"off".equals(intent.getStringExtra("mode")));
                break;
            case "LEVEL":
                guard.settings.sensitivity(intent.getIntExtra("level", Settings.BALANCED));
                guard.ruleChanged();
                break;
            case "STATE":
                break;
            default:
                return;
        }
        Log.i("AsbState", guard.describe() + " shell=" + Guard.debugShellAs + " quiet=" + Guard.debugQuietMs
                + " token=" + intent.getStringExtra("token"));
    }
}
