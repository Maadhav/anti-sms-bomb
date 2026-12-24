package dev.quietguard;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import dev.quietguard.core.Detour;

/**
 * The long way round, for someone who said they came to send a flood. The app spends a minute
 * looking for a send button, reporting where it is not, and then says plainly that there is none
 * and what the app is for. Nothing is asked of the person and nothing is kept.
 */
final class DetourScreen extends Screen {
    private final long startedAt;
    private final Handler clock = new Handler(Looper.getMainLooper());
    private final Runnable look;
    /** How many findings have been drawn before, so that only a new one fades in. */
    private int drawn;

    DetourScreen(MainActivity host, long startedAt) {
        super(host);
        this.startedAt = startedAt;
        look = host::refresh;
    }

    private long elapsed() { return Math.max(0, SystemClock.elapsedRealtime() - startedAt); }

    private int pose() { return Detour.over(elapsed()) ? Mascot.HOLDING : Mascot.PAUSED; }

    @Override int topColor() { return Mascot.field(pose(), p.night); }

    @Override int bottomColor() { return ui.field(pose()).land; }

    @Override String signature() {
        long elapsed = elapsed();
        return Detour.found(elapsed) + "|" + Detour.over(elapsed);
    }

    @Override void leave() { clock.removeCallbacks(look); }

    @Override View build(boolean entering) {
        long elapsed = elapsed();
        boolean over = Detour.over(elapsed);
        int pose = over ? Mascot.HOLDING : Mascot.PAUSED;
        Ui.Field f = ui.field(pose);
        LinearLayout land = ui.column();
        if (over) admit(land, f); else search(land, f, elapsed);

        // Come back exactly when the next finding, or the end, is due.
        clock.removeCallbacks(look);
        long wait = Detour.untilNextChange(elapsed);
        if (wait >= 0) clock.postDelayed(look, wait + 20);

        FrameLayout corner = new FrameLayout(host);
        corner.setPaddingRelative(ui.dp(16), ui.dp(8), ui.dp(16), 0);
        corner.addView(ui.backButton(host::back, f.tonal, f.ink), new FrameLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        return poster(pose, corner, land);
    }

    private void search(LinearLayout land, Ui.Field f, long elapsed) {
        land.addView(Ui.heading(ui.display(host.getString(R.string.detour_title), f.ink)));
        ui.add(land, ui.body(host.getString(R.string.detour_body), f.ink), 4);
        ui.add(land, new Bar(f), 20);
        String[] findings = host.getResources().getStringArray(R.array.detour_findings);
        int found = Math.min(Detour.found(elapsed), findings.length);
        for (int i = 0; i < found; i++) {
            View line = ui.add(land, finding(findings[i], f), i == 0 ? 20 : 10);
            if (i >= drawn && Ui.motion()) {
                line.setAlpha(0f);
                line.animate().alpha(1f).setDuration(260).start();
            }
        }
        drawn = found;
    }

    /** One place the button was not: a small mark and the words. */
    private View finding(String words, Ui.Field f) {
        LinearLayout line = ui.row();
        line.setGravity(Gravity.TOP);
        View dot = new View(host);
        dot.setBackground(ui.rounded(f.ink, 4));
        LinearLayout.LayoutParams mark = new LinearLayout.LayoutParams(ui.dp(8), ui.dp(8));
        mark.topMargin = ui.dp(8);
        mark.setMarginEnd(ui.dp(12));
        line.addView(dot, mark);
        line.addView(ui.body(words, f.ink), Ui.stretch());
        return line;
    }

    private void admit(LinearLayout land, Ui.Field f) {
        land.addView(Ui.heading(ui.display(host.getString(R.string.detour_over_title), f.ink)));
        ui.add(land, ui.body(host.getString(R.string.detour_over_body), f.ink), 4);
        TextView more = ui.body(host.getString(R.string.detour_over_more), f.ink);
        ui.add(land, more, 10);
        ui.add(land, ui.primaryButton(host.getString(R.string.detour_protect), f.action, f.onAction, host::begin), 22);
        ui.add(land, ui.secondaryButton(host.getString(R.string.detour_close), f.tonal, f.ink, host::finish), 10);
    }

    /** How far through its minute the search is. It fills by the clock, not by anything being done. */
    private final class Bar extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();
        private final int track, fill;

        Bar(Ui.Field f) {
            super(host);
            track = f.track;
            fill = f.ink;
            setContentDescription(host.getString(R.string.detour_bar));
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), widthSpec), ui.dp(10));
        }

        @Override protected void onDraw(Canvas canvas) {
            float width = getWidth(), height = getHeight(), radius = height / 2;
            float part = Detour.progress(elapsed());
            paint.setColor(track);
            shape.set(0, 0, width, height);
            canvas.drawRoundRect(shape, radius, radius, paint);
            // Never narrower than a dot, so the start of the bar is visible from the first moment.
            float filled = Math.max(height, width * part);
            boolean fromRight = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            shape.set(fromRight ? width - filled : 0, 0, fromRight ? width : filled, height);
            paint.setColor(fill);
            canvas.drawRoundRect(shape, radius, radius, paint);
            if (part < 1f) {
                if (Ui.motion()) postInvalidateOnAnimation(); else postInvalidateDelayed(1000);
            }
        }
    }
}
