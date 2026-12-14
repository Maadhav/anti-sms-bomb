package dev.quietguard;

import android.content.Context;
import android.content.res.Resources;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import java.util.Date;

/** Turns counts, times and durations into the phrases the interface uses. */
final class Words {
    private Words() {}

    static String otps(Context c, int count) {
        return c.getResources().getQuantityString(R.plurals.otps, count, count);
    }

    static String senders(Context c, int count) {
        return c.getResources().getQuantityString(R.plurals.senders, count, count);
    }

    /** "43 OTPs from 31 senders". */
    static String otpsFromSenders(Context c, int otps, int senders) {
        return c.getString(R.string.otps_from_senders, otps(c, otps), senders(c, senders));
    }

    /** "under a minute", "1 minute", "6 minutes", "2 hours". */
    static String span(Context c, long ms) {
        Resources r = c.getResources();
        long minutes = Math.round(ms / 60_000.0);
        if (ms < 50_000) return c.getString(R.string.span_under_minute);
        if (minutes < 1) minutes = 1;
        if (minutes < 60) return r.getQuantityString(R.plurals.minutes, (int) minutes, (int) minutes);
        int hours = (int) Math.round(minutes / 60.0);
        return r.getQuantityString(R.plurals.hours, hours, hours);
    }

    static String time(Context c, long at) {
        return DateFormat.getTimeFormat(c).format(new Date(at));
    }

    /** "Today", "Yesterday" or "Sun 13 Dec". */
    static String day(Context c, long at) {
        if (DateUtils.isToday(at)) return c.getString(R.string.today);
        if (DateUtils.isToday(at + DateUtils.DAY_IN_MILLIS)) return c.getString(R.string.yesterday);
        return DateUtils.formatDateTime(c, at, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_WEEKDAY
                | DateUtils.FORMAT_ABBREV_WEEKDAY | DateUtils.FORMAT_ABBREV_MONTH | DateUtils.FORMAT_NO_YEAR);
    }

    /** "Today, 9:41 pm". */
    static String dayAndTime(Context c, long at) {
        return c.getString(R.string.day_and_time, day(c, at), time(c, at));
    }

    /** "held over 6 minutes", or "held in under a minute" for a short one. */
    static String heldSpan(Context c, long ms) {
        return ms < 50_000 ? c.getString(R.string.held_under_minute) : c.getString(R.string.held_over, span(c, ms));
    }

    /** A flood in one line: "43 OTPs from 31 senders, held over 6 minutes". */
    static String floodLine(Context c, Store.Flood flood, long now) {
        long end = flood.ongoing() ? now : flood.ended;
        return c.getString(R.string.flood_line, otpsFromSenders(c, flood.held, flood.senders),
                heldSpan(c, Math.max(0, end - flood.started)));
    }

    static String channel(Context c, String channel) {
        if (Guard.WHATSAPP.equals(channel)) return c.getString(R.string.channel_whatsapp);
        if (Guard.SHELL.equals(channel)) return c.getString(R.string.channel_test);
        return c.getString(R.string.channel_sms);
    }

    static String level(Context c, int level) {
        return c.getString(level == Settings.EARLY ? R.string.level_early
                : level == Settings.HEAVY ? R.string.level_heavy : R.string.level_balanced);
    }
}
