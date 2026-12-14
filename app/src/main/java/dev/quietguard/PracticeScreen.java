package dev.quietguard;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** A rehearsal the person can run to hear and see the app step in, without any real messages. */
final class PracticeScreen extends Screen {
    PracticeScreen(MainActivity host) { super(host); }

    @Override String signature() {
        Practice practice = guard.practice;
        StringBuilder slots = new StringBuilder();
        for (int i = 0; i < Practice.TOTAL; i++) slots.append(practice.slot(i));
        return practice.running() + "|" + practice.finished() + "|" + slots + "|" + GuardService.connected()
                + "|" + host.notificationsAllowed() + "|" + guard.holding() + "|" + guard.settings.sensitivity();
    }

    @Override void leave() { guard.practice.cancel(); }

    private TextView aside(TextView text) {
        text.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        return text;
    }

    @Override View build(boolean entering) {
        Practice practice = guard.practice;
        LinearLayout page = page(host.getString(R.string.practice_title));
        ui.add(page, aside(ui.body(host.getString(R.string.practice_intro))), 4);

        int level = guard.settings.sensitivity();
        // The message that tips the rule has already sounded by the time it is recognised.
        int alerting = Settings.rule(level, Practice.QUIET_MS).count;
        ui.add(page, aside(ui.body(host.getString(R.string.practice_expect, Words.level(host, level), alerting), p.soft)), 8);

        // The ten alerts, their tally, and what the two kinds of bubble mean.
        int alerted = practice.count(Practice.ALERTED), held = practice.count(Practice.HELD);
        LinearLayout board = ui.column();
        board.setBackground(ui.rounded(p.raised, 28));
        board.setPadding(ui.dp(16), ui.dp(20), ui.dp(16), ui.dp(16));
        PracticeStrip strip = new PracticeStrip(host);
        strip.show(practice, p.passed, p.night ? 0xFFD9CCDB : 0xFF6B5A6C, p.held, p.night ? 0xFF2A1A2B : 0xFFFFFFFF);
        strip.setContentDescription(host.getString(R.string.practice_result, alerted, held));
        board.addView(strip);

        String status;
        if (practice.running()) status = host.getString(R.string.practice_running, practice.sent(), Practice.TOTAL);
        else if (practice.finished()) status = alerted + held == 0 ? host.getString(R.string.practice_result_none)
                : host.getString(R.string.practice_result, alerted, held);
        else status = host.getString(R.string.practice_idle);
        TextView tally = ui.figure(status, p.ink);
        tally.setPaddingRelative(ui.dp(6), 0, ui.dp(6), 0);
        ui.add(board, tally, 10);
        LinearLayout legend = ui.row();
        legend.setPaddingRelative(ui.dp(6), 0, ui.dp(6), 0);
        key(legend, p.night ? 0xFFD9CCDB : 0xFF6B5A6C, R.string.practice_legend_alerted);
        key(legend, p.held, R.string.practice_legend_held);
        legend.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        ui.add(board, legend, 4);
        ui.add(page, board, 20);

        if (practice.finished() && alerted + held > 0)
            ui.add(page, aside(ui.body(host.getString(R.string.practice_after), p.soft)), 14);

        String blocker = blocker();
        if (blocker != null) {
            ui.add(page, aside(ui.body(blocker)), 20);
            if (!GuardService.accessGranted(host))
                ui.add(page, ui.primaryButton(host.getString(R.string.step_access_action), host::openAccess), 14);
            else if (!host.notificationsAllowed())
                ui.add(page, ui.primaryButton(host.getString(R.string.step_reports_action), host::requestNotifications), 14);
        } else if (!practice.running()) {
            ui.add(page, ui.primaryButton(host.getString(practice.finished() ? R.string.practice_again : R.string.practice_start),
                    practice::start), 22);
        }
        ui.add(page, aside(ui.caption(host.getString(R.string.practice_note))), 18);
        return page;
    }

    /** One entry of the legend: a dot of the colour and what it stands for. */
    private void key(LinearLayout legend, int color, int words) {
        View dot = new View(host);
        dot.setBackground(ui.rounded(color, 6));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ui.dp(12), ui.dp(12));
        params.setMarginEnd(ui.dp(7));
        legend.addView(dot, params);
        TextView text = ui.caption(host.getString(words));
        LinearLayout.LayoutParams wide = Ui.wrap();
        wide.setMarginEnd(ui.dp(18));
        wide.gravity = Gravity.CENTER_VERTICAL;
        legend.addView(text, wide);
    }

    /** Why a practice flood cannot run right now, or null if it can. */
    private String blocker() {
        if (!GuardService.accessGranted(host)) return host.getString(R.string.practice_need_access);
        if (!host.notificationsAllowed()) return host.getString(R.string.practice_need_notifications);
        if (!GuardService.connected()) return host.getString(R.string.connecting_detail);
        if (guard.holding()) return host.getString(R.string.practice_real_flood);
        return null;
    }
}
