package dev.quietguard;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/**
 * The status page. The top is a stage: the mascot in the pose of the moment, sitting on a rise that
 * carries the state in words and the one or two things to do about it. Below it, a short shelf:
 * optional extras, the last flood, and three shortcuts.
 */
final class HomeScreen extends Screen {
    private enum State { SETUP, OFF, PAUSED, HOLDING, CONNECTING, QUIET }

    HomeScreen(MainActivity host) { super(host); }

    private State state(long now) {
        if (!GuardService.accessGranted(host)) return State.SETUP;
        if (!guard.settings.enabled()) return State.OFF;
        if (guard.settings.paused(now)) return State.PAUSED;
        if (guard.holding()) return State.HOLDING;
        if (!GuardService.connected() && !host.settling()) return State.CONNECTING;
        return State.QUIET;
    }

    private static int pose(State state) {
        switch (state) {
            case SETUP: return Mascot.SETUP;
            case OFF: return Mascot.OFF;
            case PAUSED: return Mascot.PAUSED;
            case HOLDING: return Mascot.HOLDING;
            case CONNECTING: return Mascot.CONNECTING;
            default: return Mascot.QUIET;
        }
    }

    @Override int topColor() { return Mascot.field(pose(state(System.currentTimeMillis())), p.night); }

    @Override String signature() {
        long now = System.currentTimeMillis();
        List<Store.Flood> floods = guard.store.floods(1);
        Store.Flood last = floods.isEmpty() ? null : floods.get(0);
        return state(now) + "|" + guard.heldNow() + "|" + guard.silencing() + "|" + (now / 60_000)
                + "|" + guard.store.marks(now - TapeView.WINDOW_MS).size()
                + "|" + (last == null ? "" : last.id + ":" + last.held + ":" + last.ended)
                + "|" + guard.store.floodCount() + "|" + host.notificationsAllowed() + "|" + guard.smsObserved()
                + "|" + guard.settings.setupDismissed() + "|" + guard.settings.accessAttempted()
                + "|" + guard.settings.onAlert(now) + "|" + guard.settings.watchSms() + guard.settings.watchWhatsApp()
                + "|" + guard.settings.pausedUntil() + "|" + GuardService.connected() + "|" + guard.approximate();
    }

    @Override View build(boolean entering) {
        long now = System.currentTimeMillis();
        State state = state(now);
        int pose = pose(state);
        Ui.Field f = ui.field(pose);
        LinearLayout page = ui.column();
        page.setPadding(0, 0, 0, ui.dp(28));

        // The sky: the mascot, with the app's name over the top of it.
        FrameLayout sky = new FrameLayout(host);
        sky.setBackgroundColor(f.sky);
        TextView name = ui.wordmark(host.getString(R.string.app_name), f.ink);
        name.setPaddingRelative(ui.dp(24), ui.dp(12), ui.dp(24), 0);
        name.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        float density = host.getResources().getDisplayMetrics().density;
        sky.addView(new MascotView(host, pose, p.night, 230, Mascot.TOP)
                .keepClear(name.getMeasuredWidth() / density, name.getMeasuredHeight() / density + 14),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sky.addView(name, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        page.addView(sky);

        // The rise the mascot sits on, which carries the words.
        LinearLayout land = ui.column();
        land.setBackground(ui.roundedBelow(f.land, 34));
        land.setPadding(ui.dp(24), 0, ui.dp(24), ui.dp(26));
        words(land, state, f, now, entering);
        page.addView(land);

        LinearLayout shelf = ui.column();
        shelf.setPadding(ui.dp(24), 0, ui.dp(24), 0);
        page.addView(shelf);
        if (state != State.SETUP) remainingSetup(shelf);
        lastFlood(shelf, now);
        shortcuts(shelf);
        return page;
    }

    // ------------------------------------------------------------------ the state, in words

    private void words(LinearLayout land, State state, Ui.Field f, long now, boolean entering) {
        switch (state) {
            case SETUP: {
                said(land, R.string.state_setup, f);
                ui.add(land, ui.body(host.getString(R.string.setup_detail), f.ink), 4);
                ui.add(land, ui.primaryButton(host.getString(R.string.step_access_action), f.action, f.onAction, host::openAccess), 20);
                ui.add(land, ui.caption(host.getString(R.string.step_access_body), f.soft), 10);
                if (guard.settings.accessAttempted() && host.sideloaded()) {
                    // Help for the one snag people hit: Android greys the switch out on apps not from a store.
                    LinearLayout help = ui.column();
                    help.setBackground(ui.rounded(f.tonal, 22));
                    help.setPadding(ui.dp(18), ui.dp(12), ui.dp(18), ui.dp(16));
                    help.addView(ui.body(host.getString(R.string.step_access_blocked), f.ink));
                    ui.addStart(help, ui.secondaryButton(host.getString(R.string.open_app_info), f.tonal, f.ink, host::openAppInfo), 12);
                    ui.add(land, help, 18);
                }
                break;
            }
            case OFF: {
                said(land, R.string.state_off, f);
                ui.add(land, ui.body(host.getString(R.string.off_detail), f.ink), 4);
                ui.add(land, ui.primaryButton(host.getString(R.string.turn_on), f.action, f.onAction, () -> guard.setEnabled(true)), 20);
                break;
            }
            case PAUSED: {
                said(land, R.string.state_paused, f);
                ui.add(land, ui.body(host.getString(R.string.paused_until, Words.time(host, guard.settings.pausedUntil())), f.ink), 4);
                ui.add(land, ui.primaryButton(host.getString(R.string.resume), f.action, f.onAction, guard::resume), 20);
                break;
            }
            case CONNECTING: {
                said(land, R.string.state_connecting, f);
                ui.add(land, ui.body(host.getString(R.string.connecting_detail), f.ink), 4);
                ui.addStart(land, ui.secondaryButton(host.getString(R.string.reconnect), f.tonal, f.ink, () -> GuardService.reconnect(host)), 20);
                break;
            }
            case HOLDING: {
                said(land, R.string.state_holding, f);
                Store.Flood flood = guard.store.flood(guard.currentFloodId());
                int held = flood == null ? guard.heldNow() : flood.held;
                int senders = flood == null ? 1 : Math.max(1, flood.senders);
                ui.add(land, ui.strong(host.getString(R.string.holding_detail, Words.otpsFromSenders(host, held, senders)), f.ink), 4);
                ui.add(land, ui.body(host.getString(guard.silencing() ? R.string.holding_sound_off : R.string.holding_sound_on), f.ink), 4);
                // Zoom in: a flood lasts minutes, and on an hour-long string it would be a single bead.
                long since = now - guard.floodStartedAt();
                long window = Math.min(TapeView.WINDOW_MS, Math.max(2, since / 60_000 + 2) * 60_000L);
                tape(land, now, window, f, entering);
                ui.add(land, ui.primaryButton(host.getString(R.string.see_held), f.action, f.onAction,
                        () -> host.open(MainActivity.FLOOD, guard.currentFloodId())), 20);
                ui.add(land, ui.secondaryButton(host.getString(R.string.stop_holding), f.tonal, f.ink, guard::pause), 10);
                break;
            }
            default: {
                said(land, R.string.state_quiet, f);
                int recent = guard.store.marks(now - TapeView.WINDOW_MS).size();
                String seen = recent == 0 ? host.getString(R.string.quiet_none)
                        : host.getResources().getQuantityString(R.plurals.quiet_some, recent, recent);
                ui.add(land, ui.body(seen + " " + watching(), f.ink), 4);
                if (guard.approximate()) ui.add(land, ui.caption(host.getString(R.string.approximate_home), f.soft), 8);
                if (guard.settings.onAlert(now)) {
                    long until = guard.settings.lastFloodEnded() + Settings.ALERT_MS;
                    ui.add(land, ui.caption(host.getString(R.string.on_alert, Words.dayAndTime(host, until)), f.soft), 8);
                }
                tape(land, now, TapeView.WINDOW_MS, f, entering);
                ui.addStart(land, ui.secondaryButton(host.getString(R.string.pause), f.tonal, f.ink, guard::pause), 18);
            }
        }
    }

    private void said(LinearLayout land, int words, Ui.Field f) {
        land.addView(Ui.heading(ui.display(host.getString(words), f.ink)));
    }

    /** "Watching Messages and WhatsApp." */
    private String watching() {
        String sms = guard.settings.watchSms() && !guard.smsApp().isEmpty() ? host.appLabel(guard.smsApp()) : null;
        boolean whatsApp = guard.settings.watchWhatsApp() && Guard.whatsAppInstalled(host);
        if (sms != null && whatsApp) return host.getString(R.string.watching_two, sms, host.getString(R.string.whatsapp));
        if (sms != null) return host.getString(R.string.watching_one, sms);
        if (whatsApp) return host.getString(R.string.watching_one, host.getString(R.string.whatsapp));
        return host.getString(R.string.watching_none);
    }

    private void tape(LinearLayout land, long now, long window, Ui.Field f, boolean entering) {
        List<Store.Mark> marks = guard.store.marks(now - window);
        TapeView tape = new TapeView(host);
        tape.show(marks, now, window, f.passed, f.held, f.track, entering);
        int heldCount = 0;
        for (Store.Mark mark : marks) if (mark.held) heldCount++;
        String span = Words.span(host, window);
        tape.setContentDescription(host.getString(R.string.tape_description, span, marks.size(), heldCount));
        ui.add(land, tape, 18);
        LinearLayout ends = ui.row();
        TextView from = ui.caption(host.getString(R.string.tape_from, span), f.soft);
        TextView to = ui.caption(host.getString(R.string.tape_to), f.soft);
        // Each label hugs its own end of the string, whichever way the words themselves run.
        from.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        ends.addView(from, Ui.stretch());
        ends.addView(to, Ui.wrap());
        ends.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        ui.add(land, ends, 2);
    }

    /** The name of a group on the shelf, in line with the words and buttons of the stage above. */
    private void named(LinearLayout shelf, int title) {
        ui.add(shelf, Ui.heading(ui.head(host.getString(title))), 28);
    }

    // ------------------------------------------------------------------ setup

    /** One optional thing left to switch on: what it is, why, and the button that does it. */
    private void option(LinearLayout panel, int icon, int title, int body, int action, Runnable run) {
        LinearLayout item = ui.row();
        item.setGravity(Gravity.TOP);
        item.setPaddingRelative(ui.dp(16), ui.dp(16), ui.dp(18), ui.dp(18));
        LinearLayout.LayoutParams badge = new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42));
        badge.setMarginEnd(ui.dp(14));
        item.addView(ui.badge(icon, p.night ? 0xFF3B2E42 : 0xFFFFFFFF, p.ink, 42), badge);
        LinearLayout words = ui.column();
        words.addView(ui.strong(host.getString(title)));
        ui.add(words, ui.caption(host.getString(body)), 2);
        ui.addStart(words, ui.secondaryButton(host.getString(action), p.night ? 0xFF3B2E42 : 0xFFFFFFFF, p.ink, run), 12);
        item.addView(words, Ui.stretch());
        ui.rows(panel, item);
    }

    /** Optional extras once the app is protecting: flood reports, and reading texts. */
    private void remainingSetup(LinearLayout shelf) {
        if (guard.settings.setupDismissed()) return;
        boolean reports = !host.notificationsAllowed();
        boolean names = Guard.smsReadingBuiltIn(host) && !Guard.smsPermission(host);
        if (!reports && !names) return;
        named(shelf, R.string.finish_setup);
        LinearLayout panel = ui.panel();
        if (reports) option(panel, R.drawable.ic_bell, R.string.step_reports_title, R.string.step_reports_body, R.string.step_reports_action, host::requestNotifications);
        if (names) option(panel, R.drawable.ic_text, R.string.step_names_title, R.string.step_names_body, R.string.step_names_action, host::requestSms);
        ui.add(shelf, panel, 10);
        ui.addStart(shelf, ui.quietButton(host.getString(R.string.step_skip), p.soft, () -> {
            guard.settings.setupDismissed(true);
            host.refresh();
        }), 2);
    }

    // ------------------------------------------------------------------ what happened last

    private void lastFlood(LinearLayout shelf, long now) {
        List<Store.Flood> floods = guard.store.floods(2);
        // A flood in progress is already the whole top of the screen.
        if (!floods.isEmpty() && floods.get(0).ongoing()) floods.remove(0);
        if (floods.isEmpty()) {
            // While the first-ever flood is in progress there is nothing earlier to show.
            if (guard.holding()) return;
            named(shelf, R.string.last_flood);
            ui.add(shelf, ui.body(host.getString(R.string.no_floods), p.soft), 4);
            return;
        }
        named(shelf, guard.holding() ? R.string.earlier_flood : R.string.last_flood);
        Store.Flood last = floods.get(0);
        LinearLayout panel = ui.panel();
        ui.rows(panel, ui.navRow(ui.badge(R.drawable.ic_flood, p.night ? 0xFF1F5653 : 0xFFCDEBE6, p.ink, 44),
                Words.dayAndTime(host, last.started), Words.floodLine(host, last, now), null,
                () -> host.open(MainActivity.FLOOD, last.id)));
        int count = guard.store.floodCount();
        if (count > 1) {
            ui.rows(panel, ui.navRow(host.getString(R.string.all_floods), null, String.valueOf(count),
                    () -> host.open(MainActivity.HISTORY, 0)));
        }
        ui.add(shelf, panel, 10);
    }

    // ------------------------------------------------------------------ where else to go

    private void shortcuts(LinearLayout shelf) {
        LinearLayout row = ui.row();
        row.setGravity(Gravity.TOP);
        row.addView(shortcut(R.drawable.ic_practice, R.string.shortcut_practice,
                host.getString(R.string.practice_row) + ". " + host.getString(R.string.practice_row_sub),
                () -> host.open(MainActivity.PRACTICE, 0)), Ui.stretch());
        row.addView(shortcut(R.drawable.ic_settings, R.string.settings, host.getString(R.string.settings),
                () -> host.open(MainActivity.SETTINGS, 0)), Ui.stretch());
        row.addView(shortcut(R.drawable.ic_about, R.string.shortcut_about, host.getString(R.string.about_row),
                () -> host.open(MainActivity.ABOUT, 0)), Ui.stretch());
        ui.add(shelf, row, 26);
    }

    /** A round button with its name beneath. {@code spoken} is the fuller name a screen reader says. */
    private View shortcut(int icon, int label, String spoken, Runnable action) {
        LinearLayout tile = ui.column();
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(ui.dp(4), ui.dp(6), ui.dp(4), ui.dp(8));
        View badge = ui.badge(icon, p.raised, p.ink, 60);
        badge.setDuplicateParentStateEnabled(true);
        tile.addView(badge);
        TextView name = ui.strong(host.getString(label));
        name.setGravity(Gravity.CENTER_HORIZONTAL);
        ui.add(tile, name, 6);
        tile.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf((p.ink & 0x00FFFFFF) | 0x1F000000), null, ui.rounded(0xFFFFFFFF, 22)));
        ui.clickable(tile, action);
        tile.setContentDescription(spoken);
        tile.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View view, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        return tile;
    }
}
