package dev.quietguard;

import android.os.SystemClock;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

/**
 * The first thing a new person sees: one question, what they want the app for. Most people come
 * because their phone is being flooded or might be. Some come hoping to do the flooding; they are
 * sent the long way round (see {@link DetourScreen}). The answer stays on the phone.
 */
final class WelcomeScreen extends Screen {
    private static final int POSE = Mascot.CONNECTING;

    WelcomeScreen(MainActivity host) { super(host); }

    @Override int topColor() { return Mascot.field(POSE, p.night); }

    @Override int bottomColor() { return ui.field(POSE).land; }

    @Override String signature() { return "welcome"; }

    @Override View build(boolean entering) {
        Ui.Field f = ui.field(POSE);
        LinearLayout land = ui.column();
        land.addView(Ui.heading(ui.display(host.getString(R.string.welcome_title), f.ink)));
        ui.add(land, ui.body(host.getString(R.string.welcome_body), f.ink), 4);
        ui.add(land, answer(f, true, R.string.welcome_flooded, R.string.welcome_flooded_sub, host::begin), 22);
        ui.add(land, answer(f, false, R.string.welcome_ready, R.string.welcome_ready_sub, host::begin), 10);
        ui.add(land, answer(f, false, R.string.welcome_send, R.string.welcome_send_sub,
                () -> host.open(MainActivity.DETOUR, SystemClock.elapsedRealtime())), 10);
        return poster(POSE, ui.appName(f.ink), land);
    }

    /** One answer: a wide tile with what it means underneath. The likeliest is filled. */
    private View answer(Ui.Field f, boolean filled, int title, int sub, Runnable action) {
        int fill = filled ? f.action : f.tonal, ink = filled ? f.onAction : f.ink;
        LinearLayout tile = ui.row();
        tile.setPaddingRelative(ui.dp(22), ui.dp(15), ui.dp(20), ui.dp(17));
        tile.setMinimumHeight(ui.dp(76));
        LinearLayout words = ui.column();
        words.addView(ui.head(host.getString(title), ink));
        ui.add(words, ui.caption(host.getString(sub), filled ? (ink & 0x00FFFFFF) | 0xD9000000 : f.soft), 0);
        tile.addView(words, Ui.stretch());
        LinearLayout.LayoutParams arrow = new LinearLayout.LayoutParams(ui.dp(8), ui.dp(14));
        arrow.setMarginStart(ui.dp(14));
        tile.addView(ui.new Chevron(false).color(ink), arrow);
        tile.setBackground(ui.ripple(ui.rounded(fill, 26), ink, 26));
        ui.clickable(tile, action);
        tile.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        return tile;
    }
}
