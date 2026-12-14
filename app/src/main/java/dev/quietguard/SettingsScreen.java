package dev.quietguard;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import dev.quietguard.core.BurstEngine;

/** Every choice the person has: when to step in, what to do, what to watch, whom to trust. */
final class SettingsScreen extends Screen {
    SettingsScreen(MainActivity host) { super(host); }

    @Override String signature() {
        Settings s = guard.settings;
        return s.enabled() + "|" + s.sensitivity() + "|" + s.clearAlerts() + "|" + s.watchSms() + "|" + s.watchWhatsApp()
                + "|" + Guard.smsPermission(host) + "|" + s.trusted().size() + "|" + guard.smsApp()
                + "|" + s.onAlert(System.currentTimeMillis()) + "|" + host.notificationsAllowed()
                + "|" + guard.approximate() + "|" + Migration.leftoverTexts(host) + "|" + s.theme();
    }

    /** Running text that sits directly on the page, lined up with the words inside the panels. */
    private TextView aside(TextView text) {
        text.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        return text;
    }

    @Override View build(boolean entering) {
        Settings s = guard.settings;
        LinearLayout page = page(host.getString(R.string.settings));

        LinearLayout master = ui.panel();
        ui.rows(master, ui.toggleRow(host.getString(R.string.protection), host.getString(R.string.protection_sub),
                s.enabled(), true, guard::setEnabled));
        ui.add(page, master, 16);

        section(page, R.string.when_title);
        LinearLayout choices = ui.panel();
        int[] levels = {Settings.EARLY, Settings.BALANCED, Settings.HEAVY};
        int[] details = {R.string.level_early_sub, R.string.level_balanced_sub, R.string.level_heavy_sub};
        for (int i = 0; i < levels.length; i++) {
            int level = levels[i];
            boolean chosen = s.sensitivity() == level;
            // One small bubble for each OTP the level waits for, so the three can be compared at a glance.
            View picture = ui.bubbles(Settings.rule(level, Settings.QUIET_MS).count, chosen ? p.good : p.passed);
            // No dividers here: the chosen level is marked by its own band of colour.
            choices.addView(ui.choiceRow(Words.level(host, level), host.getString(details[i]), picture, chosen, () -> {
                s.sensitivity(level);
                guard.ruleChanged();
            }), Ui.fill());
        }
        ui.add(page, choices, 10);
        ui.add(page, aside(ui.caption(host.getString(R.string.when_note))), 12);
        if (guard.approximate()) {
            // Android is hiding message content here, so the numbers above do not apply as written.
            BurstEngine.Rule blind = Settings.blindRule(s.sensitivity(), Settings.QUIET_MS);
            LinearLayout note = ui.column();
            note.setBackground(ui.rounded(Mascot.field(Mascot.CONNECTING, p.night), 22));
            note.setPadding(ui.dp(18), ui.dp(12), ui.dp(18), ui.dp(16));
            note.addView(ui.body(host.getString(R.string.approximate_note, blind.count, blind.senders)));
            if (Guard.smsReadingBuiltIn(host) && !Guard.smsPermission(host))
                ui.addStart(note, ui.secondaryButton(host.getString(R.string.step_names_action), p.action, p.onAction, host::requestSms), 12);
            ui.add(page, note, 14);
        }
        if (s.onAlert(System.currentTimeMillis()))
            ui.add(page, aside(ui.caption(host.getString(R.string.on_alert,
                    Words.dayAndTime(host, s.lastFloodEnded() + Settings.ALERT_MS)), p.ink)), 10);

        section(page, R.string.during_title);
        ui.add(page, aside(ui.body(host.getString(R.string.silence_note))), 4);
        LinearLayout during = ui.panel();
        ui.rows(during, ui.toggleRow(host.getString(R.string.clear_alerts), host.getString(R.string.clear_alerts_sub),
                s.clearAlerts(), true, on -> { s.clearAlerts(on); host.refresh(); }));
        ui.add(page, during, 12);

        section(page, R.string.watch_title);
        LinearLayout watch = ui.panel();
        String smsApp = guard.smsApp();
        boolean hasSms = !smsApp.isEmpty();
        ui.rows(watch, ui.toggleRow(host.getString(R.string.watch_sms),
                hasSms ? host.getString(R.string.watch_sms_sub, host.appLabel(smsApp)) : host.getString(R.string.watch_sms_none),
                hasSms && s.watchSms(), hasSms, on -> { s.watchSms(on); guard.ruleChanged(); }));
        boolean hasWhatsApp = Guard.whatsAppInstalled(host);
        ui.rows(watch, ui.toggleRow(host.getString(R.string.whatsapp),
                host.getString(hasWhatsApp ? R.string.watch_whatsapp_sub : R.string.not_installed),
                hasWhatsApp && s.watchWhatsApp(), hasWhatsApp, on -> { s.watchWhatsApp(on); guard.ruleChanged(); }));
        if (Guard.smsReadingBuiltIn(host)) {
            boolean granted = Guard.smsPermission(host);
            ui.rows(watch, ui.navRow(host.getString(R.string.names_row), host.getString(R.string.names_row_sub),
                    host.getString(granted ? R.string.value_on : R.string.value_off),
                    granted ? host::openAppInfo : host::requestSms));
        }
        if (!host.notificationsAllowed()) {
            ui.rows(watch, ui.navRow(host.getString(R.string.step_reports_title), host.getString(R.string.step_reports_body),
                    host.getString(R.string.value_off), host::requestNotifications));
        }
        ui.add(page, watch, 10);

        section(page, R.string.trusted_title);
        java.util.List<Settings.Trusted> trusted = s.trusted();
        if (trusted.isEmpty()) {
            ui.add(page, aside(ui.body(host.getString(R.string.trusted_empty), p.soft)), 4);
        } else {
            LinearLayout list = ui.panel();
            for (Settings.Trusted sender : trusted) {
                ui.rows(list, ui.actionRow(ui.initial(sender.name, sender.key), sender.name, host.getString(R.string.trusted_remove), () -> {
                    s.trust(sender.key, sender.name, false);
                    host.refresh();
                }));
            }
            ui.add(page, list, 10);
        }

        section(page, R.string.theme_title);
        LinearLayout themes = ui.row();
        int[] modes = {Settings.THEME_SYSTEM, Settings.THEME_LIGHT, Settings.THEME_DARK};
        int[] names = {R.string.theme_system, R.string.theme_light, R.string.theme_dark};
        for (int i = 0; i < modes.length; i++) {
            int mode = modes[i];
            boolean chosen = s.theme() == mode;
            android.widget.TextView pill = chosen
                    ? ui.secondaryButton(host.getString(names[i]), p.action, p.onAction, () -> { })
                    : ui.secondaryButton(host.getString(names[i]), () -> host.chooseTheme(mode));
            pill.setPadding(ui.dp(8), ui.dp(11), ui.dp(8), ui.dp(11));
            pill.setSelected(chosen);
            LinearLayout.LayoutParams slot = Ui.stretch();
            if (i > 0) slot.setMarginStart(ui.dp(8));
            themes.addView(pill, slot);
        }
        ui.add(page, themes, 10);

        section(page, R.string.record_title);
        ui.add(page, aside(ui.body(host.getString(R.string.record_note))), 4);
        ui.addStart(page, ui.secondaryButton(host.getString(R.string.clear_history), () ->
                ui.sheet(host.getString(R.string.clear_history_title), host.getString(R.string.clear_history_confirm),
                        java.util.Collections.singletonList(new Ui.Choice(host.getString(R.string.clear_history_yes), guard::clearHistory, true)))), 12);

        int leftover = Migration.leftoverTexts(host);
        if (leftover > 0) {
            ui.add(page, aside(ui.body(host.getResources().getQuantityString(R.plurals.leftover_texts, leftover, leftover))), 24);
            ui.addStart(page, ui.secondaryButton(host.getString(R.string.leftover_delete), () ->
                    ui.sheet(host.getString(R.string.leftover_title), host.getString(R.string.leftover_confirm),
                            java.util.Collections.singletonList(new Ui.Choice(host.getString(R.string.clear_history_yes), () -> {
                                Migration.deleteLeftoverTexts(host);
                                host.refresh();
                            }, true)))), 12);
        }

        ui.add(page, aside(ui.caption(host.getString(R.string.version, host.versionName()))), 30);
        return page;
    }
}
