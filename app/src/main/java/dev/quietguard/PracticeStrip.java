package dev.quietguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * Ten message bubbles for the ten practice alerts. A bubble is an outline until its alert is sent,
 * fills in when the alert rings as normal, and fills in the "held" colour with its code dotted out
 * when the app holds it.
 */
final class PracticeStrip extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Path tail = new Path();
    private final float density;
    private final int[] slots = new int[Practice.TOTAL];
    private int waitingColor, alertedColor, heldColor, dotColor;

    PracticeStrip(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
    }

    void show(Practice practice, int waitingColor, int alertedColor, int heldColor, int dotColor) {
        for (int i = 0; i < slots.length; i++) slots[i] = practice.slot(i);
        this.waitingColor = waitingColor; this.alertedColor = alertedColor;
        this.heldColor = heldColor; this.dotColor = dotColor;
        invalidate();
    }

    private static final int PER_ROW = 5;

    private float cell(int width) { return Math.min(width / (float) PER_ROW, 76 * density); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float rows = (float) Math.ceil(slots.length / (double) PER_ROW);
        setMeasuredDimension(width, Math.round(rows * cell(width) * 0.74f));
    }

    @Override protected void onDraw(Canvas canvas) {
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        float cell = cell(getWidth()), rowHeight = cell * 0.74f;
        float w = cell * 0.78f, h = w * 0.62f, r = h * 0.38f;
        for (int i = 0; i < slots.length; i++) {
            int column = i % PER_ROW, row = i / PER_ROW;
            float left = rtl ? getWidth() - (column + 1) * cell + (cell - w) / 2f : column * cell + (cell - w) / 2f;
            float top = row * rowHeight + density;
            box.set(left, top, left + w, top + h);
            // The little tail that makes it a message, on the side the message "comes from".
            tail.rewind();
            float tx = rtl ? box.right - w * 0.24f : box.left + w * 0.24f, dir = rtl ? -1f : 1f;
            tail.moveTo(tx - dir * w * 0.06f, box.bottom - density);
            tail.lineTo(tx - dir * w * 0.12f, box.bottom + h * 0.26f);
            tail.lineTo(tx + dir * w * 0.16f, box.bottom - density);
            tail.close();

            int state = slots[i];
            if (state == Practice.WAITING || state == Practice.SENT) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2f * density);
                paint.setColor(waitingColor);
                paint.setAlpha(state == Practice.SENT ? 255 : 120);
                float inset = density;
                box.inset(inset, inset);
                canvas.drawRoundRect(box, r, r, paint);
                continue;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(state == Practice.HELD ? heldColor : alertedColor);
            canvas.drawRoundRect(box, r, r, paint);
            canvas.drawPath(tail, paint);
            if (state == Practice.HELD) {
                paint.setColor(dotColor);
                float cy = box.centerY(), gap = w * 0.2f, dot = h * 0.1f;
                for (int d = -1; d <= 1; d++) canvas.drawCircle(box.centerX() + d * gap, cy, dot, paint);
            }
        }
    }
}
