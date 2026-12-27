package dev.quietguard;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * "Protect lists": some websites that offer SMS bombing tools keep a list of numbers their own tool
 * refuses. This screen says what joining one covers and costs, asks the person to confirm they
 * understand where their number goes, and then opens the page that lists the forms.
 *
 * The forms themselves are on the app's website, not in the app: the list changes, and the app
 * cannot go online to fetch it. The page opens in the person's browser, drawn over the app, so the
 * app still needs no internet permission and never learns the number.
 */
final class ProtectScreen extends Screen {
    /** Whether the person has said they understand. Asked again each time the screen is opened. */
    private boolean understood;

    ProtectScreen(MainActivity host) { super(host); }

    @Override String signature() { return "protect:" + understood; }

    @Override View build(boolean entering) {
        LinearLayout page = page(host.getString(R.string.protect_title));
        TextView intro = ui.body(host.getString(R.string.protect_intro));
        intro.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        ui.add(page, intro, 14);

        int[][] parts = {
            {R.string.protect_covers_h, R.string.protect_covers},
            {R.string.protect_costs_h, R.string.protect_costs},
            {R.string.protect_care_h, R.string.protect_care},
        };
        for (int[] part : parts) {
            section(page, part[0]);
            TextView text = ui.body(host.getString(part[1]));
            text.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
            ui.add(page, text, 2);
        }

        LinearLayout panel = ui.panel();
        ui.rows(panel, ui.toggleRow(host.getString(R.string.protect_agree), host.getString(R.string.protect_agree_sub),
                understood, true, on -> { understood = on; host.refresh(); }));
        ui.add(page, panel, 26);

        // The way in stays visible but out of reach until the person has said they understand.
        TextView open = ui.primaryButton(host.getString(R.string.protect_open), host::openProtectLists);
        open.setEnabled(understood);
        open.setAlpha(understood ? 1f : 0.45f);
        ui.add(page, open, 16);

        TextView offline = ui.caption(host.getString(R.string.protect_offline));
        offline.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        ui.add(page, offline, 14);
        return page;
    }
}
