package dev.quietguard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * The on-device record: which OTP messages arrived when, from whom, and which floods held them.
 * It never stores message text or codes. Rows older than 30 days are deleted.
 */
final class Store extends SQLiteOpenHelper {
    static final long KEEP_MS = 30L * 24 * 60 * 60_000;

    static final class Flood {
        long id, started, ended;
        int held, senders;
        boolean ongoing() { return ended == 0; }
    }

    /** One sender's part in a flood. */
    static final class HeldSender {
        String name, key, channel;
        int count;
        long first;
    }

    /** One OTP on the last-hour tape. */
    static final class Mark {
        final long at; final boolean held;
        Mark(long at, boolean held) { this.at = at; this.held = held; }
    }

    /** How long an alert is remembered, so that its app posting it again is recognised. */
    static final long KNOWN_MS = 7L * 24 * 60 * 60_000;

    Store(Context context) {
        super(context.getApplicationContext(), "guard.db", null, 3);
        setWriteAheadLoggingEnabled(true);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE flood (id INTEGER PRIMARY KEY, started INTEGER NOT NULL, ended INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE otp (id INTEGER PRIMARY KEY AUTOINCREMENT, at INTEGER NOT NULL, channel TEXT NOT NULL,"
                + " sender TEXT NOT NULL, sender_key TEXT NOT NULL, flood_id INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX otp_at ON otp(at)");
        db.execSQL("CREATE INDEX otp_flood ON otp(flood_id)");
        createKnownAlerts(db);
    }

    @Override public void onUpgrade(SQLiteDatabase db, int from, int to) {
        if (from < 2) createKnownAlerts(db);
        // Version 2 kept alert keys as Android gave them; from 3 only a hash of each is kept.
        if (from == 2) db.execSQL("DELETE FROM known_alert");
    }

    /**
     * Message alerts already dealt with: a hash of the alert's key and the message time it carried.
     * No text, no sender. SMS apps re-post old alerts constantly; this is how they are told from new ones.
     */
    private static void createKnownAlerts(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS known_alert (alert_key TEXT PRIMARY KEY, stamp INTEGER NOT NULL,"
                + " held INTEGER NOT NULL, at INTEGER NOT NULL)");
    }

    void rememberAlert(String key, long stamp, boolean held, long at) {
        ContentValues row = new ContentValues();
        row.put("alert_key", key); row.put("stamp", stamp); row.put("held", held ? 1 : 0); row.put("at", at);
        getWritableDatabase().insertWithOnConflict("known_alert", null, row, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Fills {@code into} with the most recent known alerts, oldest first. Value: time seen, held (1/0), message time. */
    void knownAlerts(java.util.LinkedHashMap<String, long[]> into, int limit) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT alert_key, at, held, stamp FROM (SELECT * FROM known_alert ORDER BY at DESC LIMIT " + limit
                + ") ORDER BY at ASC", null)) {
            while (c.moveToNext()) into.put(c.getString(0), new long[] {c.getLong(1), c.getLong(2), c.getLong(3)});
        }
    }

    void openFlood(long id, long started) {
        ContentValues row = new ContentValues();
        row.put("id", id); row.put("started", started);
        getWritableDatabase().insertWithOnConflict("flood", null, row, SQLiteDatabase.CONFLICT_IGNORE);
    }

    void closeFlood(long id, long ended) {
        ContentValues row = new ContentValues();
        row.put("ended", ended);
        getWritableDatabase().update("flood", row, "id=?", new String[] {Long.toString(id)});
    }

    /** Closes floods left open by a crash or reboot, using their last held message as the end. */
    void closeStaleFloods(long exceptId) {
        getWritableDatabase().execSQL(
                "UPDATE flood SET ended = COALESCE((SELECT MAX(at) FROM otp WHERE flood_id = flood.id), started)"
                + " WHERE ended = 0 AND id <> ?", new Object[] {exceptId});
    }

    /** Records an OTP message. {@code floodId} is 0 when it was let through. */
    void addOtp(long at, String channel, String sender, String senderKey, long floodId) {
        ContentValues row = new ContentValues();
        row.put("at", at); row.put("channel", channel); row.put("sender", sender);
        row.put("sender_key", senderKey); row.put("flood_id", floodId);
        getWritableDatabase().insert("otp", null, row);
    }

    private static final String FLOOD_COLUMNS = "SELECT f.id, f.started, f.ended,"
            + " (SELECT COUNT(*) FROM otp o WHERE o.flood_id = f.id),"
            + " (SELECT COUNT(DISTINCT o.sender_key) FROM otp o WHERE o.flood_id = f.id) FROM flood f ";

    List<Flood> floods(int limit) {
        List<Flood> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(FLOOD_COLUMNS + "ORDER BY f.started DESC LIMIT " + limit, null)) {
            while (c.moveToNext()) list.add(flood(c));
        }
        return list;
    }

    Flood flood(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(FLOOD_COLUMNS + "WHERE f.id = ?", new String[] {Long.toString(id)})) {
            return c.moveToNext() ? flood(c) : null;
        }
    }

    int floodCount() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM flood", null)) {
            return c.moveToNext() ? c.getInt(0) : 0;
        }
    }

    private static Flood flood(Cursor c) {
        Flood f = new Flood();
        f.id = c.getLong(0); f.started = c.getLong(1); f.ended = c.getLong(2);
        f.held = c.getInt(3); f.senders = c.getInt(4);
        return f;
    }

    /** Who was held in a flood, most messages first. */
    List<HeldSender> heldSenders(long floodId) {
        List<HeldSender> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT sender, sender_key, channel, COUNT(*), MIN(at) FROM otp WHERE flood_id = ?"
                + " GROUP BY sender_key, channel ORDER BY COUNT(*) DESC, MIN(at) ASC", new String[] {Long.toString(floodId)})) {
            while (c.moveToNext()) {
                HeldSender s = new HeldSender();
                s.name = c.getString(0); s.key = c.getString(1); s.channel = c.getString(2);
                s.count = c.getInt(3); s.first = c.getLong(4);
                list.add(s);
            }
        }
        return list;
    }

    /** Every OTP since {@code since}, oldest first, for the tape. */
    List<Mark> marks(long since) {
        List<Mark> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT at, flood_id FROM otp WHERE at >= ? ORDER BY at ASC LIMIT 2000", new String[] {Long.toString(since)})) {
            while (c.moveToNext()) list.add(new Mark(c.getLong(0), c.getLong(1) != 0));
        }
        return list;
    }

    void prune(long now) {
        SQLiteDatabase db = getWritableDatabase();
        String cutoff = Long.toString(now - KEEP_MS);
        db.delete("otp", "at < ?", new String[] {cutoff});
        db.delete("flood", "ended <> 0 AND ended < ?", new String[] {cutoff});
        db.delete("known_alert", "at < ?", new String[] {Long.toString(now - KNOWN_MS)});
    }

    /** Deletes the whole record except a flood still in progress. */
    void clear(long keepFloodId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("otp", "flood_id <> ? OR flood_id = 0", new String[] {Long.toString(keepFloodId)});
        db.delete("flood", "id <> ?", new String[] {Long.toString(keepFloodId)});
        db.delete("known_alert", null, null);
    }
}
