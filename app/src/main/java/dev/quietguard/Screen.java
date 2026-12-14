package dev.quietguard;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One screen of the app. Screens are rebuilt whenever what they show changes. */
abstract class Screen {
    final MainActivity host;
    final Ui ui;
    final Ui.Palette p;
    final Guard guard;

    Screen(MainActivity host) {
        this.host = host;
        ui = host.ui();
        p = ui.p;
        guard = Guard.of(host);
    }

    /** Builds the screen. {@code entering} is true the first time, false for a refresh in place. */
    abstract View build(boolean entering);

    /** Changes exactly when the screen would look different, so refreshes happen only then. */
    abstract String signature();

    void leave() {}

    /** The colour at the very top of the screen, which the status bar area takes on. */
    int topColor() { return p.ground; }

    /** A padded column with a back control and the screen's name at the top, for every screen but Home. */
    LinearLayout page(CharSequence title) {
        LinearLayout page = ui.column();
        page.setPadding(ui.dp(20), ui.dp(8), ui.dp(20), ui.dp(40));
        page.addView(ui.backButton(host::back));
        TextView heading = Ui.heading(ui.title(title));
        ui.add(page, heading, 10);
        return page;
    }

    /** Starts a named group of things. */
    void section(LinearLayout page, int title) {
        TextView heading = Ui.heading(ui.head(host.getString(title)));
        LinearLayout.LayoutParams params = Ui.fill();
        params.setMarginStart(ui.dp(4));
        heading.setLayoutParams(params);
        ui.add(page, heading, 30);
    }

    /** A small picture of the mascot with a line of text under it, for a screen with nothing to list. */
    void empty(LinearLayout page, int pose, CharSequence words) {
        LinearLayout block = ui.column();
        block.setBackground(ui.rounded(Mascot.field(pose, p.night), 28));
        block.setClipToOutline(true);
        block.addView(new MascotView(host, pose, p.night, 150, Mascot.CROWN).still());
        ui.add(page, block, 22);
        ui.add(page, ui.body(words, p.soft), 16);
    }
}
