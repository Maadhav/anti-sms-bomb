package dev.quietguard;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Android's window onto message alerts, and the only way this app can act on them.
 * The class keeps its original name so an existing "notification access" grant carries over.
 */
public final class GuardService extends NotificationListenerService {
    private static volatile GuardService live;
    private boolean muted;

    static GuardService live() { return live; }
    static boolean connected() { return live != null; }

    static boolean accessGranted(Context context) {
        ComponentName self = new ComponentName(context, GuardService.class);
        if (Build.VERSION.SDK_INT >= 27) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            return manager != null && manager.isNotificationListenerAccessGranted(self);
        }
        // Android 8.0 has no direct question to ask; the list of enabled listeners is the record.
        String enabled = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
        if (enabled != null)
            for (String entry : enabled.split(":"))
                if (self.equals(ComponentName.unflattenFromString(entry))) return true;
        return false;
    }

    /**
     * {@link #reconnect} switches the listener off and on. If the app died between the two steps it
     * would stay off, and Android would stop offering it. Called at start-up to put that right.
     */
    static void heal(Context context) {
        try {
            ComponentName self = new ComponentName(context, GuardService.class);
            PackageManager packages = context.getPackageManager();
            if (packages.getComponentEnabledSetting(self) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
                packages.setComponentEnabledSetting(self, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
        } catch (RuntimeException e) {
            Guard.warn("could not check the listener's state", e);
        }
    }

    /** Asks Android to connect the listener if it had let go of it. Harmless when already connected. */
    static void nudge(Context context) {
        try { requestRebind(new ComponentName(context, GuardService.class)); }
        catch (RuntimeException e) { Guard.warn("rebind request failed", e); }
    }

    /**
     * Forces Android to connect the listener afresh when access is granted but it has not done so,
     * which happens after some updates and on phones with aggressive battery managers. Switching
     * the component off and on again is what makes the system bind it anew. Only done when the
     * person asks, because it briefly disconnects a listener that was working.
     */
    static void reconnect(Context context) {
        ComponentName self = new ComponentName(context, GuardService.class);
        try {
            PackageManager packages = context.getPackageManager();
            packages.setComponentEnabledSetting(self, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            packages.setComponentEnabledSetting(self, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            requestRebind(self);
        } catch (RuntimeException e) {
            Guard.warn("reconnect failed", e);
        }
    }

    @Override public void onListenerConnected() {
        live = this;
        muted = false;
        Guard.of(this).onListenerConnected();
    }

    @Override public void onListenerDisconnected() {
        // Android drops our silencing request when it disconnects us; nothing to undo.
        live = null;
        Guard.of(this).onListenerLost();
        nudge(this);
    }

    @Override public void onDestroy() {
        live = null;
        super.onDestroy();
    }

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        try {
            Guard.of(this).onPosted(this, sbn);
        } catch (RuntimeException | LinkageError e) {
            // A malformed alert from another app, or a platform method missing on some Android
            // version, must never take the listener down.
            Guard.warn("could not process an alert", e);
        }
    }

    /** Asks Android to keep notification sounds and vibration off. Calls and alarms are unaffected. */
    void mute(boolean on) {
        if (on == muted) return;
        try {
            requestListenerHints(on ? HINT_HOST_DISABLE_NOTIFICATION_EFFECTS : 0);
            muted = on;
            Guard.log(on ? "sounds off" : "sounds back");
        } catch (RuntimeException e) {
            Guard.warn("could not change notification sounds", e);
        }
    }

    void clear(String key) {
        try { cancelNotification(key); }
        catch (RuntimeException e) { Guard.warn("could not clear an alert", e); }
    }

    StatusBarNotification[] active() {
        try {
            StatusBarNotification[] list = getActiveNotifications();
            return list == null ? new StatusBarNotification[0] : list;
        } catch (RuntimeException e) {
            Guard.warn("could not list alerts", e);
            return new StatusBarNotification[0];
        }
    }
}
