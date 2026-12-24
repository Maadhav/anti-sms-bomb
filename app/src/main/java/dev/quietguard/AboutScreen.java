package dev.quietguard;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** What the app does, what it cannot do, and what it reads, keeps and shares. */
final class AboutScreen extends Screen {
    AboutScreen(MainActivity host) { super(host); }

    @Override String signature() { return "about"; }

    @Override View build(boolean entering) {
        LinearLayout page = page(host.getString(R.string.about_title));
        // The picture of the app doing its one job, above the words that explain it.
        LinearLayout picture = ui.column();
        picture.setBackground(ui.rounded(Mascot.field(Mascot.HOLDING, p.night), 28));
        picture.setClipToOutline(true);
        picture.addView(new MascotView(host, Mascot.HOLDING, p.night, 156, Mascot.CROWN).still());
        ui.add(page, picture, 16);

        int[][] parts = {
            {R.string.about_does_h, R.string.about_does},
            {R.string.about_cannot_h, R.string.about_cannot},
            {R.string.about_inbox_h, R.string.about_inbox},
            {R.string.about_wrong_h, R.string.about_wrong},
            {R.string.about_reads_h, R.string.about_reads},
            {R.string.about_keeps_h, R.string.about_keeps},
            {R.string.about_shares_h, R.string.about_shares},
        };
        for (int[] part : parts) {
            section(page, part[0]);
            TextView text = ui.body(host.getString(part[1]));
            text.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
            ui.add(page, text, 2);
        }
        // Google Play asks for the privacy policy to be reachable from inside the app as well.
        ui.addStart(page, ui.secondaryButton(host.getString(R.string.privacy_policy), host::openPrivacyPolicy), 20);

        section(page, R.string.pass_on_h);
        LinearLayout panel = ui.panel();
        if (host.getResources().getBoolean(R.bool.play_build))
            ui.rows(panel, ui.navRow(host.getString(R.string.rate_play), null, null, host::rateOnPlay));
        ui.rows(panel, ui.navRow(host.getString(R.string.share_app), null, null, host::shareApp));
        ui.rows(panel, ui.navRow(host.getString(R.string.source_code), host.getString(R.string.source_code_sub), null, host::openSource));
        ui.add(page, panel, 10);
        TextView credits = ui.caption(host.getString(R.string.about_credits));
        credits.setPaddingRelative(ui.dp(4), 0, ui.dp(4), 0);
        ui.add(page, credits, 30);
        return page;
    }
}
