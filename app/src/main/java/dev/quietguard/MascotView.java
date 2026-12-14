package dev.quietguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * Paints one pose of {@link Mascot}. The picture keeps its proportions and is centred; the rise it
 * sits on runs to both edges, so the view can be any width. While a flood is held the bubbles keep
 * falling, and while connecting the dots pulse; nothing moves if animations are switched off.
 */
final class MascotView extends View {
    private static final class Piece {
        final Path path; final int color; final float width;
        Piece(Path path, int color, float width) { this.path = path; this.color = color; this.width = width; }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int pose;
    private final Mascot.Tones tones;
    private final List<Piece> pieces, moving;
    /**
     * Outlines already worked out, by pose and theme. Home is rebuilt every time a number on it
     * changes, and the picture should not be worked out again each time.
     */
    private static final SparseArray<List<Piece>> SCENES = new SparseArray<>(), MOVING = new SparseArray<>();
    private final Mascot.Sprite sprite = new Mascot.Sprite();
    private final int sprites;
    private final float heightPx, top;
    private Piece hill;
    private float hillFor = -1;
    private boolean still;
    private float clearWidth, clearHeight;

    /**
     * {@code heightDp} is how tall the picture is drawn; the width comes from the layout. {@code top}
     * is where the picture starts, in the mascot's own units: {@link Mascot#TOP} for all of the sky,
     * {@link Mascot#CROWN} for just the figure.
     */
    MascotView(Context context, int pose, boolean night, float heightDp, float top) {
        super(context);
        this.pose = pose;
        this.top = top;
        tones = Mascot.tones(pose, night);
        heightPx = heightDp * context.getResources().getDisplayMetrics().density;
        int key = pose * 2 + (night ? 1 : 0);
        if (SCENES.get(key) == null) {
            SCENES.put(key, pieces(Mascot.scene(pose, tones)));
            MOVING.put(key, pieces(Mascot.spriteShapes(pose, tones)));
        }
        pieces = SCENES.get(key);
        moving = MOVING.get(key);
        sprites = Mascot.sprites(pose);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** The calm pose at a modest size, for layout tools that build views by themselves. */
    MascotView(Context context) { this(context, Mascot.QUIET, false, 160, Mascot.CROWN); }

    /**
     * Keeps falling bubbles out of the top corner at the start edge, where Home prints the app's
     * name over the sky: there they only appear once they are below it.
     */
    MascotView keepClear(float widthDp, float heightDp) {
        float density = getResources().getDisplayMetrics().density;
        clearWidth = widthDp * density; clearHeight = heightDp * density;
        return this;
    }

    /** Holds the moving parts where they are, for a small or decorative use of the picture. */
    MascotView still() { still = true; return this; }

    private static List<Piece> pieces(List<Mascot.Shape> shapes) {
        List<Piece> list = new ArrayList<>(shapes.size());
        for (Mascot.Shape shape : shapes) list.add(piece(shape));
        return list;
    }

    private static Piece piece(Mascot.Shape shape) {
        return shape.fill != 0 ? new Piece(parse(shape.d), shape.fill, 0) : new Piece(parse(shape.d), shape.stroke, shape.width);
    }

    /** Reads the small path language {@link Mascot} writes: M, L, Q, C and Z with absolute coordinates. */
    static Path parse(String d) {
        Path path = new Path();
        String[] parts = d.split("[ ,]+");
        int i = 0;
        while (i < parts.length) {
            char command = parts[i++].charAt(0);
            switch (command) {
                case 'M': path.moveTo(f(parts[i]), f(parts[i + 1])); i += 2; break;
                case 'L': path.lineTo(f(parts[i]), f(parts[i + 1])); i += 2; break;
                case 'Q': path.quadTo(f(parts[i]), f(parts[i + 1]), f(parts[i + 2]), f(parts[i + 3])); i += 4; break;
                case 'C': path.cubicTo(f(parts[i]), f(parts[i + 1]), f(parts[i + 2]), f(parts[i + 3]), f(parts[i + 4]), f(parts[i + 5])); i += 6; break;
                default: path.close();
            }
        }
        return path;
    }

    private static float f(String number) { return Float.parseFloat(number); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(heightPx));
    }

    private void draw(Canvas canvas, Piece piece, float strength) {
        paint.setColor(piece.color);
        if (strength < 1f) paint.setAlpha(Math.round(paint.getAlpha() * strength));
        if (piece.width > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(piece.width);
        } else {
            paint.setStyle(Paint.Style.FILL);
        }
        canvas.drawPath(piece.path, paint);
    }

    @Override protected void onDraw(Canvas canvas) {
        float scale = getHeight() / (Mascot.H - top);
        float side = (getWidth() / scale - Mascot.W) / 2f;
        if (hill == null || hillFor != side) {
            hill = piece(Mascot.hill(tones, -side - 2, Mascot.W + side + 2));
            hillFor = side;
        }
        canvas.save();
        canvas.scale(scale, scale);
        canvas.translate(side, -top);
        draw(canvas, hill, 1f);
        boolean animate = sprites > 0 && !still && Ui.motion();
        // Bubbles fall behind the squirrel; the connecting dots sit in open sky, so order does not matter there.
        if (pose == Mascot.HOLDING) sprites(canvas, animate, scale, side);
        for (Piece piece : pieces) draw(canvas, piece, 1f);
        if (pose != Mascot.HOLDING) sprites(canvas, animate, scale, side);
        canvas.restore();
        if (animate) postInvalidateOnAnimation();
    }

    private void sprites(Canvas canvas, boolean animate, float scale, float side) {
        // Time comes from the clock, not from this view, so a screen rebuilt mid-flood carries on without a jump.
        float seconds = animate ? (SystemClock.uptimeMillis() % 600_000L) / 1000f : 1.9f;
        float density = getResources().getDisplayMetrics().density;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        for (int i = 0; i < sprites; i++) {
            Mascot.sprite(pose, i, seconds, sprite);
            if (pose == Mascot.HOLDING) {
                // Falling bubbles appear gradually below the top edge instead of being cut by it.
                float x = (sprite.x + side) * scale, y = (sprite.y - top) * scale;
                boolean nearName = clearWidth > 0 && (rtl ? x > getWidth() - clearWidth : x < clearWidth);
                float from = nearName ? clearHeight : 6 * density;
                sprite.strength *= Math.max(0f, Math.min(1f, (y - from) / (30 * density)));
            }
            if (sprite.strength <= 0.01f) continue;
            canvas.save();
            canvas.translate(sprite.x, sprite.y);
            canvas.rotate(sprite.turn);
            canvas.scale(sprite.size, sprite.size);
            for (Piece piece : moving) draw(canvas, piece, sprite.strength);
            canvas.restore();
        }
    }
}
