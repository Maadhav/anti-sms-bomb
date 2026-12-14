package dev.quietguard;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;

/** The app's own notifications: one quiet status line per flood, and the practice alerts. */
final class Notifier {
    static final String STATUS = "status", PRACTICE = "practice";
    static final int PRACTICE_BASE = 100;
    private static final int STATUS_ID = 1;

    private final Context app;
    private final NotificationManager manager;

    Notifier(Context app) {
        this.app = app;
        manager = app.getSystemService(NotificationManager.class);
        NotificationChannel status = new NotificationChannel(STATUS, app.getString(R.string.channel_status),
                NotificationManager.IMPORTANCE_LOW);
        status.setDescription(app.getString(R.string.channel_status_desc));
        status.setShowBadge(false);
        NotificationChannel practice = new NotificationChannel(PRACTICE, app.getString(R.string.channel_practice),
                NotificationManager.IMPORTANCE_DEFAULT);
        practice.setDescription(app.getString(R.string.channel_practice_desc));
        practice.setShowBadge(false);
        manager.createNotificationChannel(status);
        manager.createNotificationChannel(practice);
    }

    boolean allowed() { return manager.areNotificationsEnabled(); }

    /** The ongoing line shown while a flood is held. */
    void holding(int held, boolean canAct) {
        String text = canAct ? app.getResources().getQuantityString(R.plurals.n_holding_text, held, held)
                : app.getString(R.string.n_holding_no_access);
        PendingIntent stop = PendingIntent.getBroadcast(app, 2, new Intent(app, Signals.class).setAction(Signals.STOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = base(STATUS, app.getString(R.string.n_holding_title), text)
                .setOngoing(true).setOnlyAlertOnce(true).setContentIntent(open(MainActivity.FLOOD_CURRENT))
                .addAction(new Notification.Action.Builder((Icon) null, app.getString(R.string.n_stop), stop).build());
        post(STATUS_ID, builder);
    }

    /** Replaces the ongoing line with a summary the person can swipe away. */
    void floodOver(Store.Flood flood) {
        String text = app.getString(R.string.n_over_text,
                Words.otpsFromSenders(app, flood.held, flood.senders),
                Words.heldSpan(app, Math.max(0, flood.ended - flood.started)));
        post(STATUS_ID, base(STATUS, app.getString(R.string.n_over_title), text)
                .setAutoCancel(true).setOnlyAlertOnce(true).setContentIntent(open(flood.id)));
    }

    void clearStatus() { manager.cancel(STATUS_ID); }

    void practice(int index, String sender, String text) {
        post(PRACTICE_BASE + index, base(PRACTICE, sender, text).setAutoCancel(true)
                .setCategory(Notification.CATEGORY_MESSAGE).setContentIntent(open(MainActivity.PRACTICE_SCREEN)));
    }

    void clearPractice() {
        for (int i = 0; i < Practice.TOTAL; i++) manager.cancel(PRACTICE_BASE + i);
    }

    private Notification.Builder base(String channel, String title, String text) {
        return new Notification.Builder(app, channel).setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text))
                .setColor(app.getColor(R.color.launcher_ground)).setVisibility(Notification.VISIBILITY_PUBLIC).setShowWhen(true);
    }

    private PendingIntent open(long target) {
        Intent intent = new Intent(app, MainActivity.class).putExtra(MainActivity.EXTRA_OPEN, target)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        // Each destination needs its own request code, or Android reuses one intent for all of them.
        return PendingIntent.getActivity(app, (int) (target % 100_000) + 10, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void post(int id, Notification.Builder builder) {
        if (!manager.areNotificationsEnabled()) return;
        try { manager.notify(id, builder.build()); }
        catch (RuntimeException e) { Guard.warn("could not post a notification", e); }
    }
}
