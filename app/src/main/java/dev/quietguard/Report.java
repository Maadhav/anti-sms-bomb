package dev.quietguard;

import android.os.Build;
import dev.quietguard.core.FloodShape;
import java.util.List;

/**
 * The numbers of one flood, as text a person can choose to email to the developer. It is how the
 * app learns whether it works on phones it was never tested on, without ever going online itself:
 * the person sees every line first and sends it with their own email app.
 *
 * It says how big and how fast the flood was and how the phone is set up. It never includes
 * message text, codes, sender names or phone numbers.
 */
final class Report {
    /** Minutes of a flood that are listed one by one before the rest is summed up. */
    private static final int MINUTES_LISTED = 30;
    /** How far before a flood's first held OTP to look for the ones that rang before the app stepped in. */
    private static final long LEAD_MS = 5 * 60_000L;

    private Report() {}

    static String body(MainActivity host, Guard guard, Store.Flood flood) {
        long end = flood.ended;
        List<Store.Mark> marks = guard.store.marks(flood.started - LEAD_MS);
        int rang = 0, count = 0;
        long[] times = new long[marks.size()];
        for (Store.Mark mark : marks) {
            if (mark.at > end) continue;
            times[count++] = mark.at;
            // Only the ones before the flood was recognised: later ones were let through on purpose.
            if (!mark.held && mark.at < flood.started) rang++;
        }
        long[] within = java.util.Arrays.copyOf(times, count);
        boolean play = host.getResources().getBoolean(R.bool.play_build);
        String yes = host.getString(R.string.report_yes), no = host.getString(R.string.report_no);
        return host.getString(R.string.report_body,
                host.versionName() + (play ? " (Google Play)" : " (GitHub)"),
                Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                Build.MANUFACTURER + " " + Build.MODEL,
                guard.smsApp().isEmpty() ? "-" : guard.smsApp(),
                Words.level(host, guard.settings.sensitivity()),
                guard.smsObserved() ? yes : no,
                guard.settings.contentHidden(System.currentTimeMillis()) ? yes : no,
                guard.settings.clearAlerts() ? yes : no,
                Words.span(host, Math.max(0, end - flood.started)),
                // As text, so the figures stay in the same digits as the rest of the report in every language.
                String.valueOf(flood.held), String.valueOf(flood.senders), String.valueOf(rang),
                FloodShape.perMinute(within, flood.started - LEAD_MS, end, MINUTES_LISTED));
    }
}
