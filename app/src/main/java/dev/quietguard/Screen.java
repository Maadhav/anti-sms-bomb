package dev.quietguard;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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

    /** The colour at the very bottom of the screen, which the area behind the navigation bar takes on. */
    int bottomColor() { return p.ground; }

    /**
     * The mascot in the pose of the moment, on the colour of that state. {@code corner} is laid over
     * the top corner at the start edge: the app's name on Home, a back control elsewhere.
     */
    FrameLayout sky(int pose, View corner) { return sky(pose, corner, 230); }

    FrameLayout sky(int pose, View corner, float heightDp) {
        FrameLayout sky = new FrameLayout(host);
        sky.setBackgroundColor(Mascot.field(pose, p.night));
        corner.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        float density = host.getResources().getDisplayMetrics().density;
        sky.addView(new MascotView(host, pose, p.night, heightDp, Mascot.TOP)
                .keepClear(corner.getMeasuredWidth() / density, corner.getMeasuredHeight() / density + 14),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sky.addView(corner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        return sky;
    }

    /**
     * A poster: one state's colours over the whole screen. The mascot sits in its sky at the top,
     * and the rise it sits on runs to the bottom of the screen carrying {@code land}.
     */
    View poster(int pose, View corner, LinearLayout land) {
        LinearLayout page = ui.column();
        // A little shorter than on Home, so that everything below fits on a small phone.
        page.addView(sky(pose, corner, 196));
        land.setBackgroundColor(ui.field(pose).land);
        land.setPadding(ui.dp(24), 0, ui.dp(24), ui.dp(32));
        page.addView(land, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return page;
    }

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
