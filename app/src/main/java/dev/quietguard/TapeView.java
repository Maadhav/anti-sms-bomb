package dev.quietguard;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import java.util.Collections;
import java.util.List;

/**
 * Recent time as a string of beads: the last hour when calm, the last few minutes during a flood.
 * Each OTP is one bead at the moment it arrived: a short one if it alerted as normal, a tall one if
 * it was held. A calm hour is a bare thread; a flood is a thicket.
 */
final class TapeView extends View {
    static final long WINDOW_MS = 60 * 60_000L;
    private long windowMs = WINDOW_MS;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private List<Store.Mark> marks = Collections.emptyList();
    private long now;
    private int passedColor, heldColor, lineColor;
    private float grown = 1f;

    TapeView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void show(List<Store.Mark> marks, long now, long windowMs, int passedColor, int heldColor, int lineColor, boolean animate) {
        this.marks = marks; this.now = now; this.windowMs = Math.max(60_000L, windowMs);
        requestLayout();
        this.passedColor = passedColor; this.heldColor = heldColor; this.lineColor = lineColor;
        if (animate && !marks.isEmpty() && Ui.motion()) {
            // The beads rise into place once, when the screen is opened.
            ValueAnimator grow = ValueAnimator.ofFloat(0f, 1f);
            grow.setDuration(520);
            grow.setInterpolator(new DecelerateInterpolator(1.6f));
            grow.addUpdateListener(a -> { grown = (float) a.getAnimatedValue(); invalidate(); });
            grow.start();
        } else {
            grown = 1f;
            invalidate();
        }
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        // Only as tall as its tallest bead, so a calm hour does not leave a hole in the page.
        boolean anyHeld = false;
        for (Store.Mark mark : marks) if (mark.held) { anyHeld = true; break; }
        float height = marks.isEmpty() ? 12 : anyHeld ? 50 : 26;
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(height * density));
    }

    @Override protected void onDraw(Canvas canvas) {
        float bead = 4f * density, half = bead / 2f;
        float width = getWidth(), base = getHeight() - 3f * density;
        float held = 40 * density, passed = 13 * density;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;

        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(lineColor);
        paint.setStrokeWidth(2f * density);
        canvas.drawLine(density, base, width - density, base, paint);
        // A knot at each quarter gives the eye a scale without any labels.
        paint.setStyle(Paint.Style.FILL);
        for (int quarter = 1; quarter < 4; quarter++) canvas.drawCircle(width * quarter / 4f, base, 3f * density, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(bead);
        for (Store.Mark mark : marks) {
            float age = (now - mark.at) / (float) windowMs;
            if (age < 0f || age > 1f) continue;
            // "Now" is at the trailing edge: the right in most languages, the left in right-to-left ones.
            float along = rtl ? age : 1f - age;
            float x = half + (width - bead) * along;
            float height = Math.max(bead, (mark.held ? held : passed) * grown);
            paint.setColor(mark.held ? heldColor : passedColor);
            canvas.drawLine(x, base, x, base - (height - bead), paint);
        }
    }
}
