package dev.quietguard;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import java.io.File;

/** One-time tidy-up when updating from the 0.x prototypes. */
final class Migration {
    private Migration() {}

    static void run(Context context) {
        SharedPreferences state = context.getSharedPreferences("guard", Context.MODE_PRIVATE);
        if (state.getInt("migrated", 0) >= 1) return;
        context.deleteSharedPreferences("quietguard");
        context.deleteSharedPreferences("sms_window");
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null)
            for (String channel : new String[] {"summary", "relay", "sms"}) manager.deleteNotificationChannel(channel);
        // 0.4.0 could set texts aside in held.db. Only remove it when it holds nothing; otherwise
        // Settings offers to delete it, so message text never lingers unseen.
        if (leftoverTexts(context) == 0) deleteLeftoverTexts(context);
        state.edit().putInt("migrated", 1).apply();
    }

    /** How many texts the 0.4.0 prototype left set aside on this phone. 0 when there is no such file. */
    static int leftoverTexts(Context context) {
        File old = context.getDatabasePath("held.db");
        if (!old.exists()) return 0;
        int count = heldCount(old);
        return count < 0 ? 1 : count;
    }

    static void deleteLeftoverTexts(Context context) {
        context.deleteDatabase("held.db");
    }

    /** Number of texts 0.4.0 set aside, or -1 if the file could not be read. */
    static int heldCount(File database) {
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY);
             Cursor c = db.rawQuery("SELECT COUNT(*) FROM held", null)) {
            return c.moveToNext() ? c.getInt(0) : 0;
        } catch (SQLiteException e) {
            Guard.warn("could not read the old held-messages file", e);
            return -1;
        }
    }
}
