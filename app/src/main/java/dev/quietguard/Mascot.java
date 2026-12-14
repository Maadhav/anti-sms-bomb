package dev.quietguard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The app's character: a three-striped palm squirrel, the kind that lives on every terrace wall.
 * Squirrels hold their tails over their heads in rain, which is what this one does with a flood
 * of OTPs. One pose per state of the app.
 *
 * This class is geometry only (no Android types), so the same shapes can be previewed off-device.
 * A scene is a list of filled or stroked paths in a {@link #W} by {@link #H} box with the ground
 * at {@link #GROUND}; {@link MascotView} scales and paints them.
 */
final class Mascot {
    static final int QUIET = 0, HOLDING = 1, PAUSED = 2, OFF = 3, SETUP = 4, CONNECTING = 5;
    /**
     * The box is {@link #W} wide and runs from {@link #TOP} to {@link #H}. The figure itself starts
     * near {@link #CROWN}; the sky above that is room for falling bubbles, and for the app's name on Home.
     */
    static final float W = 360, H = 236, TOP = -80, CROWN = -28, GROUND = 206;

    /** One painted path. Coordinates are absolute; commands are M, L, C, Q and Z only. */
    static final class Shape {
        final String d;
        final int fill, stroke;
        final float width;
        Shape(String d, int fill, int stroke, float width) { this.d = d; this.fill = fill; this.stroke = stroke; this.width = width; }
    }

    /** The colours a scene is painted in. The fur stays the same in both themes; the setting changes. */
    static final class Tones {
        int fur = 0xFFA9836D, furShade = 0xFF8F6A56, furLight = 0xFFC7A791, cream = 0xFFFAEEDD;
        int pink = 0xFFF29BAE, dark = 0xFF33222B, white = 0xFFFFFFFF;
        /** The hill the squirrel sits on, plants, clouds and moon, and small marks such as the sleeper's "z". */
        int hill, leaf, leafShade, sky, detail;
        /** A message bubble, the same bubble further off, and the dots that stand for its hidden code. */
        int bubble, bubbleFar, bubbleInk;
        /** Tea in a glass, for the paused pose; the sleep mask of the not-set-up pose. */
        int tea = 0xFFB9713F, glass = 0xFFFFFFFF, mask = 0xFFD9365E;
    }

    private Mascot() {}

    /** The colour of the field behind each pose: the app's state, readable from across a room. */
    static int field(int state, boolean night) {
        switch (state) {
            case HOLDING: return night ? 0xFF11686A : 0xFF0F5A5C;
            case PAUSED: return night ? 0xFF4B3B22 : 0xFFF6E2B8;
            case OFF: return night ? 0xFF2C2631 : 0xFFE6E0E4;
            case SETUP: return night ? 0xFF4D2733 : 0xFFF8D7DC;
            case CONNECTING: return night ? 0xFF213649 : 0xFFD4E6F3;
            default: return night ? 0xFF27432F : 0xFFCDE8C3;
        }
    }

    static Tones tones(int state, boolean night) {
        Tones t = new Tones();
        switch (state) {
            case HOLDING:
                t.hill = night ? 0xFF0C5557 : 0xFF0B4A4D; t.leaf = 0xFF2E8A82; t.leafShade = 0xFF1F746E;
                break;
            case PAUSED:
                t.hill = night ? 0xFF3E301B : 0xFFEBD09A; t.leaf = night ? 0xFF8A7434 : 0xFFC4A650; t.leafShade = night ? 0xFF6E5C28 : 0xFFA58A3C;
                break;
            case OFF:
                t.hill = night ? 0xFF241F29 : 0xFFD6CED4; t.leaf = night ? 0xFF4A4250 : 0xFFBDB3BB; t.leafShade = night ? 0xFF3D3643 : 0xFFA89DA6;
                break;
            case SETUP:
                t.hill = night ? 0xFF40202B : 0xFFF0BFC8; t.leaf = night ? 0xFF8A4A5A : 0xFFE08FA0; t.leafShade = night ? 0xFF6E3948 : 0xFFCB7388;
                break;
            case CONNECTING:
                t.hill = night ? 0xFF1B2D3E : 0xFFBBD6EA; t.leaf = night ? 0xFF3F6A8C : 0xFF86B4D6; t.leafShade = night ? 0xFF33587A : 0xFF6598BF;
                break;
            default:
                t.hill = night ? 0xFF1F3827 : 0xFFB5DBA9; t.leaf = night ? 0xFF5E9A62 : 0xFF63AB6B; t.leafShade = night ? 0xFF3E7A4B : 0xFF3F8A52;
        }
        t.sky = night ? 0x33FFFFFF : 0x99FFFFFF;
        t.detail = night ? 0xB3FFFFFF : 0x9933222B;
        t.bubble = 0xFFE3F6F2; t.bubbleFar = 0xFF86B3B1; t.bubbleInk = 0xFF0F5A5C;
        return t;
    }

    // ------------------------------------------------------------------ path building

    /** Builds a path string, optionally moving, turning and scaling everything drawn through it. */
    static final class Pen {
        private final StringBuilder out = new StringBuilder();
        private float a = 1, b = 0, c = 0, d = 1, e = 0, f = 0;

        Pen shift(float dx, float dy) { e += a * dx + c * dy; f += b * dx + d * dy; return this; }

        Pen turn(float degrees, float px, float py) {
            shift(px, py);
            double r = Math.toRadians(degrees);
            float cos = (float) Math.cos(r), sin = (float) Math.sin(r);
            float na = a * cos + c * sin, nb = b * cos + d * sin, nc = c * cos - a * sin, nd = d * cos - b * sin;
            a = na; b = nb; c = nc; d = nd;
            return shift(-px, -py);
        }

        Pen scale(float sx, float sy, float px, float py) {
            shift(px, py);
            a *= sx; b *= sx; c *= sy; d *= sy;
            return shift(-px, -py);
        }

        private void point(float x, float y) {
            out.append(String.format(Locale.US, "%.2f,%.2f ", a * x + c * y + e, b * x + d * y + f));
        }

        Pen M(float x, float y) { out.append("M "); point(x, y); return this; }
        Pen L(float x, float y) { out.append("L "); point(x, y); return this; }
        Pen Q(float x1, float y1, float x, float y) { out.append("Q "); point(x1, y1); point(x, y); return this; }
        Pen C(float x1, float y1, float x2, float y2, float x, float y) {
            out.append("C "); point(x1, y1); point(x2, y2); point(x, y); return this;
        }
        Pen Z() { out.append("Z "); return this; }

        Pen oval(float cx, float cy, float rx, float ry) {
            float kx = rx * 0.5523f, ky = ry * 0.5523f;
            return M(cx - rx, cy).C(cx - rx, cy - ky, cx - kx, cy - ry, cx, cy - ry).C(cx + kx, cy - ry, cx + rx, cy - ky, cx + rx, cy)
                    .C(cx + rx, cy + ky, cx + kx, cy + ry, cx, cy + ry).C(cx - kx, cy + ry, cx - rx, cy + ky, cx - rx, cy).Z();
        }

        Pen box(float x, float y, float w, float h, float r) {
            float k = r * 0.4477f;
            return M(x + r, y).L(x + w - r, y).C(x + w - k, y, x + w, y + k, x + w, y + r).L(x + w, y + h - r)
                    .C(x + w, y + h - k, x + w - k, y + h, x + w - r, y + h).L(x + r, y + h)
                    .C(x + k, y + h, x, y + h - k, x, y + h - r).L(x, y + r).C(x, y + k, x + k, y, x + r, y).Z();
        }

        String done() { return out.toString().trim(); }
    }

    private static final class Scene {
        final List<Shape> shapes = new ArrayList<>();
        void fill(Pen pen, int color) { shapes.add(new Shape(pen.done(), color, 0, 0)); }
        void line(Pen pen, int color, float width) { shapes.add(new Shape(pen.done(), 0, color, width)); }
    }

    private static int alpha(int color, float amount) {
        return (color & 0x00FFFFFF) | (Math.round(((color >>> 24) & 0xFF) * amount) << 24);
    }

    // ------------------------------------------------------------------ scenes

    /**
     * The ground: one soft rise from {@code left} to {@code right}, which may lie outside the box
     * when the picture is shown on something wider than itself.
     */
    static Shape hill(Tones t, float left, float right) {
        float span = right - left;
        return new Shape(new Pen().M(left, H + 1).L(left, GROUND + 4).C(left + span * 0.18f, GROUND - 13, left + span * 0.36f, GROUND - 5, 190, GROUND - 2)
                .C(W - (right - W) * 0.2f - 100, GROUND + 2, right - span * 0.16f, GROUND - 15, right, GROUND - 5).L(right, H + 1).Z().done(), t.hill, 0, 0);
    }

    static List<Shape> scene(int state, Tones t) {
        Scene s = new Scene();
        switch (state) {
            case HOLDING:
                settled(s, t);
                tailOverhead(s, t);
                sitting(s, t);
                pawsTucked(s, t);
                face(s, t, EYE_OPEN, 0);
                break;
            case PAUSED:
                sprig(s, t, 306, GROUND - 10, 0.9f, true);
                tailResting(s, t);
                sitting(s, t);
                tea(s, t);
                face(s, t, EYE_HAPPY, 0);
                break;
            case OFF:
                moon(s, t);
                asleep(s, t);
                break;
            case SETUP:
                sprig(s, t, 58, GROUND - 6, 0.85f, false);
                tailCurled(s, t);
                sitting(s, t);
                pawsTucked(s, t);
                face(s, t, EYE_MASKED, 0);
                break;
            case CONNECTING:
                tailCurled(s, t);
                sitting(s, t);
                pawsTucked(s, t);
                face(s, t, EYE_UP, -9);
                break;
            default:
                cloud(s, t, 296, 46, 1f);
                cloud(s, t, 52, 84, 0.6f);
                sprig(s, t, 60, GROUND - 6, 1f, false);
                sprig(s, t, 306, GROUND - 10, 0.8f, true);
                tailCurled(s, t);
                sitting(s, t);
                pawsTucked(s, t);
                face(s, t, EYE_HAPPY, 0);
        }
        return s.shapes;
    }

    /** The squirrel under its tail with nothing around it: the picture on the app's icon. */
    static List<Shape> emblem(Tones t) {
        Scene s = new Scene();
        tailOverhead(s, t);
        sitting(s, t);
        pawsTucked(s, t);
        face(s, t, EYE_OPEN, 0);
        return s.shapes;
    }

    /** The same figure as one flat colour with the eye left open, for places that allow a single colour. */
    static List<Shape> silhouette(int color) {
        Scene s = new Scene();
        s.fill(new Pen().M(160, GROUND).C(122, GROUND + 2, 90, 176, 90, 132).C(90, 70, 142, 2, 214, -10)
                .C(254, -16, 290, 8, 296, 42).C(298, 56, 288, 66, 278, 60).C(268, 38, 244, 22, 214, 24)
                .C(170, 27, 130, 80, 126, 130).C(124, 164, 140, 186, 162, 190).Z(), color);
        s.fill(new Pen().M(150, GROUND).C(127, 190, 128, 148, 150, 124).C(163, 109, 188, 105, 203, 114)
                .C(222, 126, 230, 154, 224, 178).C(220, 195, 210, GROUND, 194, GROUND).Z(), color);
        s.fill(new Pen().box(186, GROUND - 14, 44, 15, 7.5f), color);
        s.fill(new Pen().M(188, 68).C(182, 49, 188, 31, 199, 31).C(210, 31, 217, 46, 214, 62).Z(), color);
        s.fill(new Pen().M(211, 60).C(209, 45, 215, 35, 223, 36).C(231, 38, 233, 49, 229, 60).Z(), color);
        // head, with the eye as a hole (the two outlines run in opposite directions)
        Pen head = new Pen().M(176, 90).C(176, 67, 194, 52, 216, 52).C(234, 52, 247, 63, 253, 77).C(262, 81, 266, 91, 262, 98)
                .C(257, 112, 243, 125, 222, 127).C(197, 129, 176, 113, 176, 90).Z();
        float cx = 233, cy = 86, r = 8.5f, k = r * 0.5523f;
        head.M(cx - r, cy).C(cx - r, cy + k, cx - k, cy + r, cx, cy + r).C(cx + k, cy + r, cx + r, cy + k, cx + r, cy)
                .C(cx + r, cy - k, cx + k, cy - r, cx, cy - r).C(cx - k, cy - r, cx - r, cy - k, cx - r, cy).Z();
        s.fill(head, color);
        return s.shapes;
    }

    // ------------------------------------------------------------------ the squirrel, sitting

    private static final int EYE_OPEN = 0, EYE_HAPPY = 1, EYE_MASKED = 2, EYE_UP = 3;

    /** Body, stripes, belly and foot of a squirrel sitting upright in profile, facing right. */
    private static void sitting(Scene s, Tones t) {
        // body: a pear with its base on the ground
        s.fill(new Pen().M(150, GROUND).C(127, 190, 128, 148, 150, 124).C(163, 109, 188, 105, 203, 114)
                .C(222, 126, 230, 154, 224, 178).C(220, 195, 210, GROUND, 194, GROUND).Z(), t.fur);
        // belly
        s.fill(new Pen().M(207, 118).C(223, 130, 230, 155, 225, 176).C(221, 193, 212, GROUND - 1, 198, GROUND)
                .L(187, GROUND).C(200, 193, 208, 174, 208, 154).C(208, 139, 203, 127, 207, 118).Z(), t.cream);
        // three stripes down the back
        s.line(new Pen().M(157, 128).C(141, 149, 139, 176, 149, 197), t.cream, 4.4f);
        s.line(new Pen().M(167, 123).C(151, 146, 149, 176, 159, 199), t.cream, 4.4f);
        s.line(new Pen().M(177, 120).C(162, 144, 159, 176, 169, 200), t.cream, 4.4f);
        // hind foot
        s.fill(new Pen().box(186, GROUND - 14, 44, 15, 7.5f), t.furShade);
    }

    private static void pawsTucked(Scene s, Tones t) {
        s.line(new Pen().M(204, 138).Q(217, 139, 228, 151), t.furShade, 11.5f);
        s.fill(new Pen().oval(229, 152, 7, 6.5f), t.fur);
        s.line(new Pen().M(198, 135).Q(210, 141, 220, 148), t.furShade, 11.5f);
        s.fill(new Pen().oval(221, 149, 7.2f, 6.8f), t.furLight);
    }

    /** Head in profile with the snout to the right, drawn over the body. {@code nod} tips it, in degrees. */
    private static void face(Scene s, Tones t, int eye, float nod) {
        // far ear, behind the head
        s.fill(head(nod).M(211, 60).C(209, 45, 215, 35, 223, 36).C(231, 38, 233, 49, 229, 60).Z(), t.furShade);
        s.fill(head(nod).M(176, 90).C(176, 67, 194, 52, 216, 52).C(234, 52, 247, 63, 253, 77).C(262, 81, 266, 91, 262, 98)
                .C(257, 112, 243, 125, 222, 127).C(197, 129, 176, 113, 176, 90).Z(), t.fur);
        // near ear and its pink inside
        s.fill(head(nod).M(188, 68).C(182, 49, 188, 31, 199, 31).C(210, 31, 217, 46, 214, 62).Z(), t.fur);
        s.fill(head(nod).M(193, 62).C(190, 50, 194, 40, 199, 40).C(205, 40, 209, 50, 208, 59).Z(), t.pink);
        // pale ring round the eye, the way the real animal has it
        s.fill(head(nod).oval(232, 85, 10.5f, 11), t.cream);
        s.fill(head(nod).oval(241, 105, 7.5f, 4.6f), alpha(t.pink, 0.75f));
        s.fill(head(nod).oval(260.5f, 91.5f, 4.3f, 3.6f), t.dark);
        s.line(head(nod).M(248, 108).Q(253, 112, 257.5f, 105), t.dark, 2.3f);
        switch (eye) {
            case EYE_HAPPY:
                s.line(head(nod).M(226, 87.5f).Q(232, 80, 238, 87.5f), t.dark, 2.8f);
                break;
            case EYE_MASKED:
                // a sleep mask: it cannot see anything yet
                s.line(head(nod).M(178, 82).Q(200, 74, 222, 82), t.mask, 4.2f);
                s.line(head(nod).M(243, 82).L(254, 79), t.mask, 4.2f);
                s.fill(head(nod).M(219, 80).C(219, 72, 228, 70, 234, 71).C(242, 72, 248, 76, 247, 85).C(246, 95, 238, 99, 231, 98)
                        .C(223, 97, 219, 90, 219, 80).Z(), t.mask);
                s.line(head(nod).M(227, 84).Q(233, 90, 239, 84), alpha(t.white, 0.9f), 2.4f);
                break;
            case EYE_UP:
                s.fill(head(nod).oval(233.5f, 83.5f, 5.6f, 5.8f), t.dark);
                s.fill(head(nod).oval(235.6f, 81.2f, 1.9f, 1.9f), t.white);
                break;
            default:
                s.fill(head(nod).oval(232.5f, 85, 5.6f, 5.8f), t.dark);
                s.fill(head(nod).oval(234.4f, 83, 1.9f, 1.9f), t.white);
        }
    }

    private static Pen head(float nod) { return new Pen().turn(nod, 204, 112); }

    // ------------------------------------------------------------------ tails

    /** At rest: up behind the back with the tip curling away. */
    private static void tailCurled(Scene s, Tones t) {
        s.fill(new Pen().M(160, GROUND).C(128, GROUND + 3, 97, 190, 94, 160).C(91, 134, 111, 118, 114, 96)
                .C(116, 82, 106, 72, 97, 76).C(89, 80, 88, 89, 93, 95).C(75, 93, 66, 67, 82, 50)
                .C(100, 32, 133, 42, 139, 72).C(144, 100, 125, 118, 125, 144).C(125, 168, 141, 186, 162, 190).Z(), t.furShade);
        s.line(new Pen().M(146, 194).C(119, 190, 106, 166, 110, 142).C(114, 120, 129, 106, 127, 80)
                .C(125, 62, 106, 54, 94, 62), t.furLight, 9f);
    }

    /** Held over the head like an umbrella, the way squirrels sit out rain. */
    private static void tailOverhead(Scene s, Tones t) {
        s.fill(new Pen().M(160, GROUND).C(122, GROUND + 2, 90, 176, 90, 132).C(90, 70, 142, 2, 214, -10)
                .C(254, -16, 290, 8, 296, 42).C(298, 56, 288, 66, 278, 60).C(268, 38, 244, 22, 214, 24)
                .C(170, 27, 130, 80, 126, 130).C(124, 164, 140, 186, 162, 190).Z(), t.furShade);
        s.line(new Pen().M(146, 194).C(118, 188, 104, 164, 106, 132).C(110, 84, 158, 14, 214, 7)
                .C(246, 4, 272, 20, 282, 44), t.furLight, 9f);
    }

    /** Laid along the ground behind, the tip turned up: off duty for a few minutes. */
    private static void tailResting(Scene s, Tones t) {
        s.fill(new Pen().M(164, GROUND).C(146, GROUND + 5, 116, GROUND + 5, 100, GROUND - 2).C(78, 195, 70, 168, 86, 152)
                .C(98, 141, 118, 147, 118, 162).C(113, 157, 105, 160, 106, 169).C(108, 181, 124, 177, 138, 175)
                .C(150, 174, 158, 181, 164, 190).Z(), t.furShade);
        s.line(new Pen().M(152, 196).C(132, 198, 110, 196, 98, 184).C(89, 174, 92, 162, 101, 158), t.furLight, 8.5f);
    }

    // ------------------------------------------------------------------ props

    /** A small plant: three leaves on a stem. */
    private static void sprig(Scene s, Tones t, float x, float y, float size, boolean flip) {
        float sx = flip ? -size : size;
        s.line(new Pen().shift(x, y).scale(sx, size, 0, 0).M(0, 4).Q(-1, -14, 2, -30), t.leafShade, 2.6f);
        s.fill(new Pen().shift(x, y).scale(sx, size, 0, 0).M(1, -12).C(-12, -14, -20, -24, -19, -34).C(-8, -33, 1, -24, 1, -12).Z(), t.leaf);
        s.fill(new Pen().shift(x, y).scale(sx, size, 0, 0).M(2, -20).C(14, -20, 22, -30, 22, -41).C(11, -41, 2, -32, 2, -20).Z(), t.leafShade);
        s.fill(new Pen().shift(x, y).scale(sx, size, 0, 0).M(2, -30).C(-5, -36, -6, -46, -2, -54).C(6, -48, 8, -38, 2, -30).Z(), t.leaf);
    }

    /** A glass of tea held in both paws. */
    private static void tea(Scene s, Tones t) {
        s.line(new Pen().M(204, 138).Q(222, 140, 240, 150), t.furShade, 11.5f);
        s.fill(new Pen().M(232, 126).L(260, 126).L(256, 162).C(256, 165, 254, 167, 251, 167).L(241, 167).C(238, 167, 236, 165, 236, 162).Z(), alpha(t.glass, 0.6f));
        s.fill(new Pen().M(233.3f, 138).L(258.7f, 138).L(256, 162).C(256, 165, 254, 167, 251, 167).L(241, 167).C(238, 167, 236, 165, 236, 162).Z(), t.tea);
        s.line(new Pen().M(198, 135).Q(214, 146, 232, 154), t.furShade, 11.5f);
        s.fill(new Pen().oval(234, 155, 7.6f, 7.2f), t.furLight);
    }

    private static void cloud(Scene s, Tones t, float x, float y, float size) {
        s.fill(new Pen().shift(x, y).scale(size, size, 0, 0).M(-34, 12).C(-46, 12, -48, -4, -36, -6).C(-36, -20, -16, -24, -8, -13)
                .C(0, -24, 22, -20, 22, -6).C(36, -8, 40, 12, 26, 12).Z(), t.sky);
    }

    private static void moon(Scene s, Tones t) {
        s.fill(new Pen().M(78, 22).C(62, 26, 54, 44, 62, 58).C(69, 71, 86, 75, 98, 67).C(84, 68, 72, 58, 71, 44).C(70, 35, 73, 27, 78, 22).Z(), t.sky);
        s.fill(new Pen().oval(300, 40, 2.6f, 2.6f), t.sky);
        s.fill(new Pen().oval(274, 84, 2, 2), t.sky);
        s.fill(new Pen().oval(120, 6, 2, 2), t.sky);
    }

    /** A message bubble with its code dotted out, centred on the origin. */
    private static void bubble(Scene s, Pen place, Pen tail, Pen dots, int fill, int ink) {
        s.fill(place.box(-18, -12, 36, 23, 8.5f), fill);
        s.fill(tail.M(-10, 9).L(-13, 17).L(-2, 10).Z(), fill);
        s.fill(dots.oval(-8, -0.5f, 2.5f, 2.5f), ink);
        s.fill(dots.oval(0, -0.5f, 2.5f, 2.5f), ink);
        s.fill(dots.oval(8, -0.5f, 2.5f, 2.5f), ink);
    }

    private static void bubbleAt(Scene s, Tones t, float x, float y, float turn, float size, boolean far) {
        bubble(s, new Pen().shift(x, y).turn(turn, 0, 0).scale(size, size, 0, 0), new Pen().shift(x, y).turn(turn, 0, 0).scale(size, size, 0, 0),
                new Pen().shift(x, y).turn(turn, 0, 0).scale(size, size, 0, 0), far ? t.bubbleFar : t.bubble, t.bubbleInk);
    }

    /** Bubbles that have already come to rest: a small heap on either side. */
    private static void settled(Scene s, Tones t) {
        bubbleAt(s, t, 42, GROUND - 15, -7, 1f, true);
        bubbleAt(s, t, 80, GROUND - 13, 5, 1f, true);
        bubbleAt(s, t, 60, GROUND - 36, 8, 0.95f, false);
        bubbleAt(s, t, 320, GROUND - 20, 6, 1f, true);
        bubbleAt(s, t, 300, GROUND - 43, -8, 0.9f, false);
    }

    // ------------------------------------------------------------------ the squirrel, asleep

    /** Curled up with its tail for a blanket. */
    private static void asleep(Scene s, Tones t) {
        // back
        s.fill(new Pen().M(112, GROUND).C(96, 176, 124, 140, 172, 138).C(214, 136, 246, 158, 250, 186).C(252, 198, 246, GROUND, 236, GROUND).Z(), t.fur);
        s.line(new Pen().M(128, 176).C(142, 156, 176, 148, 206, 156), t.cream, 4.4f);
        s.line(new Pen().M(124, 187).C(140, 166, 176, 158, 208, 166), t.cream, 4.4f);
        s.line(new Pen().M(122, 198).C(140, 177, 176, 168, 208, 176), t.cream, 4.4f);
        // head, resting low
        s.fill(new Pen().M(204, 184).C(204, 164, 220, 152, 238, 152).C(254, 152, 266, 162, 270, 174).C(278, 178, 281, 187, 277, 193)
                .C(272, 202, 258, GROUND + 2, 238, GROUND + 2).C(218, GROUND + 2, 204, 198, 204, 184).Z(), t.fur);
        s.fill(new Pen().M(212, 166).C(205, 150, 209, 136, 218, 135).C(228, 134, 234, 146, 233, 158).Z(), t.fur);
        s.fill(new Pen().M(216, 161).C(212, 151, 215, 143, 219, 143).C(225, 143, 228, 151, 228, 157).Z(), t.pink);
        s.fill(new Pen().oval(249, 178, 9.5f, 9.5f), t.cream);
        s.line(new Pen().M(243.5f, 177).Q(249, 183, 254.5f, 177), t.dark, 2.7f);
        s.fill(new Pen().oval(257, 193, 6.5f, 4), alpha(t.pink, 0.7f));
        s.fill(new Pen().oval(275.5f, 187, 4.2f, 3.5f), t.dark);
        // tail, wrapped round the front
        s.fill(new Pen().M(112, GROUND - 1).C(94, GROUND - 10, 94, 178, 110, 173).C(128, 168, 150, 186, 186, 189)
                .C(212, 191, 226, 183, 242, 184).C(264, 185, 272, 202, 258, GROUND + 6).C(244, GROUND + 14, 150, GROUND + 14, 112, GROUND - 1).Z(), t.furShade);
        s.line(new Pen().M(114, 188).C(140, 198, 200, 206, 246, 198), t.furLight, 8.5f);
        // z z
        s.line(new Pen().M(262, 122).L(274, 122).L(262, 136).L(274, 136), t.detail, 3f);
        s.line(new Pen().M(284, 96).L(293, 96).L(284, 107).L(293, 107), t.detail, 2.6f);
    }

    // ------------------------------------------------------------------ moving parts

    /** Where one moving part is at a given moment. */
    static final class Sprite { float x, y, turn, size, strength; }

    /** How many parts move in a pose: falling bubbles while holding, three dots while connecting. */
    static int sprites(int state) { return state == HOLDING ? 11 : state == CONNECTING ? 3 : 0; }

    /** The outline of one moving part, centred on the origin. */
    static List<Shape> spriteShapes(int state, Tones t) {
        Scene s = new Scene();
        if (state == HOLDING) bubble(s, new Pen(), new Pen(), new Pen(), t.bubble, t.bubbleInk);
        else if (state == CONNECTING) s.fill(new Pen().oval(0, 0, 5, 5), t.detail);
        return s.shapes;
    }

    // Columns the bubbles fall in, and how far apart in time they start. Fixed, so the rain looks the same every time.
    private static final float[] COLUMN = {26, 62, 100, 136, 170, 204, 238, 270, 300, 334, 84};
    private static final float[] START = {0.05f, 0.62f, 0.31f, 0.84f, 0.18f, 0.55f, 0.02f, 0.73f, 0.40f, 0.90f, 0.47f};

    /** Places moving part {@code index} for the moment {@code seconds} into {@code out}. */
    static void sprite(int state, int index, float seconds, Sprite out) {
        if (state == CONNECTING) {
            float beat = (seconds / 1.5f + (2 - index) * 0.22f) % 1f;
            out.x = 280 + index * 19; out.y = 46 - index * 9; out.turn = 0; out.size = 1f;
            out.strength = 0.25f + 0.75f * (beat < 0.35f ? beat / 0.35f : Math.max(0f, 1f - (beat - 0.35f) / 0.5f));
            return;
        }
        float x = COLUMN[index % COLUMN.length];
        float period = 2.6f + (index % 4) * 0.35f;
        float life = (seconds / period + START[index % START.length]) % 1f;
        // A bubble over the tail stops on it; one to either side falls to the ground.
        float lands = x > 96 && x < 292 ? -22 + (x < 208 ? 0.0118f : 0.0086f) * (x - 208) * (x - 208) : GROUND - 16;
        float from = TOP - 14;
        float fall = Math.min(1f, life / 0.9f);
        out.x = x;
        out.y = from + (lands - from) * (0.45f * fall + 0.55f * fall * fall);
        out.turn = ((index * 37) % 17) - 8;
        out.size = 0.78f + ((index * 53) % 5) * 0.05f;
        // The view fades each bubble in as it comes down from the top edge; here it only fades out where it lands.
        float fadeIn = 1f, fadeOut = life < 0.9f ? 1f : Math.max(0f, 1f - (life - 0.9f) / 0.1f);
        out.strength = fadeIn * fadeOut * (0.6f + ((index * 29) % 5) * 0.1f);
    }
}
