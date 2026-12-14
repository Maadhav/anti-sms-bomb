package dev.quietguard;

import android.view.View;
import android.widget.LinearLayout;
import java.util.List;

/** Every flood on record, newest first. */
final class HistoryScreen extends Screen {
    HistoryScreen(MainActivity host) { super(host); }

    @Override String signature() {
        List<Store.Flood> floods = guard.store.floods(1);
        return guard.store.floodCount() + "|" + (floods.isEmpty() ? "" : floods.get(0).held + ":" + floods.get(0).ended);
    }

    @Override View build(boolean entering) {
        LinearLayout page = page(host.getString(R.string.history_title));
        List<Store.Flood> floods = guard.store.floods(200);
        if (floods.isEmpty()) {
            empty(page, Mascot.QUIET, host.getString(R.string.history_empty));
            return page;
        }
        ui.add(page, ui.body(host.getString(R.string.history_note), p.soft), 0);
        long now = System.currentTimeMillis();
        LinearLayout list = ui.panel();
        for (Store.Flood flood : floods) {
            ui.rows(list, ui.navRow(ui.badge(R.drawable.ic_flood, p.night ? 0xFF1F5653 : 0xFFCDEBE6, p.ink, 44),
                    Words.dayAndTime(host, flood.started), Words.floodLine(host, flood, now), null,
                    () -> host.open(MainActivity.FLOOD, flood.id)));
        }
        ui.add(page, list, 18);
        return page;
    }
}
