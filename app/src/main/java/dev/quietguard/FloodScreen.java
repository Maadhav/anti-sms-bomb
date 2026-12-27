package dev.quietguard;

import android.text.format.DateUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** One flood: when it happened, how big it was, and who sent the OTPs it held. */
final class FloodScreen extends Screen {
    private final long requested;

    FloodScreen(MainActivity host, long floodId) {
        super(host);
        requested = floodId;
    }

    private Store.Flood flood() {
        long id = requested == MainActivity.FLOOD_CURRENT ? guard.currentFloodId() : requested;
        if (id != 0) return guard.store.flood(id);
        // "The current flood" was asked for but it has ended: show the most recent one.
        List<Store.Flood> latest = guard.store.floods(1);
        return latest.isEmpty() ? null : latest.get(0);
    }

    @Override String signature() {
        Store.Flood flood = flood();
        return flood == null ? "none" : flood.id + "|" + flood.held + "|" + flood.senders + "|" + flood.ended
                + "|" + guard.settings.trusted().size() + "|" + guard.smsObserved() + "|" + (System.currentTimeMillis() / 60_000);
    }

    @Override View build(boolean entering) {
        Store.Flood flood = flood();
        if (flood == null) {
            LinearLayout page = page(host.getString(R.string.flood_gone_title));
            empty(page, Mascot.QUIET, host.getString(R.string.flood_gone));
            return page;
        }
        long now = System.currentTimeMillis();
        String heading = DateUtils.isToday(flood.started) ? host.getString(R.string.flood_title_today)
                : DateUtils.isToday(flood.started + DateUtils.DAY_IN_MILLIS) ? host.getString(R.string.flood_title_yesterday)
                : host.getString(R.string.flood_title_date, Words.day(host, flood.started));
        LinearLayout page = page(heading);
        String from = Words.time(host, flood.started), to = Words.time(host, flood.ended);
        String when = flood.ongoing() ? host.getString(R.string.flood_ongoing, from)
                : from.equals(to) ? host.getString(R.string.flood_time_single, from)
                : host.getString(R.string.flood_time_range, from, to);
        ui.add(page, ui.body(when, p.soft), 0);
        ui.add(page, summary(flood, now, entering), 18);

        List<Store.HeldSender> senders = guard.store.heldSenders(flood.id);
        boolean anyHidden = false;
        section(page, R.string.held_senders);
        LinearLayout list = ui.panel();
        for (Store.HeldSender sender : senders) {
            boolean hidden = sender.name.isEmpty();
            anyHidden |= hidden;
            String name = hidden ? host.getString(R.string.hidden_sender) : sender.name;
            String sub = host.getString(sender.count == 1 ? R.string.held_sender_one : R.string.held_sender_sub,
                    Words.channel(host, sender.channel), Words.time(host, sender.first));
            if (guard.settings.isTrusted(sender.key)) sub = sub + " " + host.getString(R.string.trusted_now);
            ui.rows(list, ui.navRow(ui.initial(hidden ? "" : name, sender.key), name, sub, Words.otps(host, sender.count),
                    () -> senderActions(sender, name, hidden)));
        }
        if (!senders.isEmpty()) ui.add(page, list, 10);
        if (anyHidden && !guard.smsObserved()) {
            TextView hint = ui.caption(host.getString(R.string.hidden_sender_hint));
            hint.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
            ui.add(page, hint, 14);
            if (Guard.smsReadingBuiltIn(host))
                ui.addStart(page, ui.secondaryButton(host.getString(R.string.step_names_action), host::requestSms), 10);
        }
        TextView note = ui.caption(host.getString(R.string.held_note));
        note.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        ui.add(page, note, 18);
        if (!flood.ongoing()) after(page, flood);
        return page;
    }

    /**
     * Once a flood is over: the three things worth asking of someone it has just happened to.
     * Everyone is offered all three, whether or not the app did well.
     */
    private void after(LinearLayout page, Store.Flood flood) {
        LinearLayout next = ui.panel();
        ui.rows(next, ui.navRow(host.getString(R.string.protect_row), host.getString(R.string.protect_row_sub), null,
                () -> host.open(MainActivity.PROTECT, 0)));
        ui.add(page, next, 22);
        section(page, R.string.after_title);
        TextView why = ui.body(host.getString(R.string.after_body), p.soft);
        why.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        ui.add(page, why, 2);
        LinearLayout panel = ui.panel();
        boolean play = host.getResources().getBoolean(R.bool.play_build);
        ui.rows(panel, ui.navRow(host.getString(play ? R.string.rate_play : R.string.star_github), null, null,
                play ? host::rateOnPlay : host::openSource));
        ui.rows(panel, ui.navRow(host.getString(R.string.share_app), null, null, host::shareApp));
        ui.rows(panel, ui.navRow(host.getString(R.string.report_send), host.getString(R.string.report_sub), null,
                () -> host.sendReport(flood)));
        ui.add(page, panel, 12);
    }

    /** The flood at a glance, on the colour the app wears while it holds one: how many, how long, and when each arrived. */
    private View summary(Store.Flood flood, long now, boolean entering) {
        Ui.Field f = ui.field(Mascot.HOLDING);
        LinearLayout block = ui.column();
        block.setBackground(ui.rounded(f.sky, 28));
        block.setPadding(ui.dp(22), ui.dp(16), ui.dp(22), ui.dp(16));
        block.addView(ui.figure(Words.otpsFromSenders(host, flood.held, flood.senders), f.ink));
        long end = flood.ongoing() ? now : flood.ended;
        long length = Math.max(0, end - flood.started);
        ui.add(block, ui.body(flood.ongoing() ? host.getString(R.string.held_so_far, Words.span(host, length))
                : Words.heldSpan(host, length), f.ink), 0);

        // One bead for each OTP across the flood, with a little room either side.
        long pad = Math.max(5_000L, length / 14);
        long window = length + pad * 2;
        List<Store.Mark> marks = new ArrayList<>();
        for (Store.Mark mark : guard.store.marks(flood.started - pad)) if (mark.at <= end + pad) marks.add(mark);
        TapeView tape = new TapeView(host);
        tape.show(marks, end + pad, window, f.passed, f.held, f.track, entering);
        String from = Words.time(host, flood.started), to = Words.time(host, end);
        tape.setContentDescription(host.getString(R.string.flood_tape_description, Words.otps(host, flood.held), from, to));
        ui.add(block, tape, 14);
        LinearLayout ends = ui.row();
        TextView began = ui.caption(from, f.soft);
        began.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        ends.addView(began, Ui.stretch());
        // A flood that began and ended in the same minute needs its time only once.
        if (flood.ongoing() || !from.equals(to))
            ends.addView(ui.caption(flood.ongoing() ? host.getString(R.string.tape_to) : to, f.soft), Ui.wrap());
        ends.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        ui.add(block, ends, 2);
        return block;
    }

    private void senderActions(Store.HeldSender sender, String shownName, boolean hidden) {
        List<Ui.Choice> choices = new ArrayList<>();
        String pkg = Guard.WHATSAPP.equals(sender.channel) ? host.whatsAppPackage() : guard.smsApp();
        if (Guard.installed(host, pkg)) {
            choices.add(new Ui.Choice(host.getString(R.string.open_app, host.appLabel(pkg)), () -> host.launch(pkg)));
        }
        if (!hidden && !sender.key.startsWith("unnamed:")) {
            boolean trusted = guard.settings.isTrusted(sender.key);
            choices.add(new Ui.Choice(host.getString(trusted ? R.string.untrust : R.string.trust, shownName), () -> {
                guard.settings.trust(sender.key, sender.name, !trusted);
                Toast.makeText(host, host.getString(trusted ? R.string.untrusted_done : R.string.trusted_done, shownName),
                        Toast.LENGTH_LONG).show();
                host.refresh();
            }));
        }
        if (choices.isEmpty()) return;
        ui.sheet(shownName, hidden ? host.getString(R.string.hidden_sender_hint) : null, choices);
    }
}
