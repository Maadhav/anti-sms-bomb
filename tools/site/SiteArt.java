package dev.quietguard;

import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Writes the mascot's scenes for the website as SVG, from the same outlines the app draws
 * (Mascot.java), split into the parts that move: tail, body, arms, head, each ear, the eye, plants,
 * clouds and bubbles. The website's stylesheet animates those parts. Run by tools/site/build.sh.
 *
 * Colours that change between light and dark are written as CSS variables (--hill, --leaf,
 * --leaf-shade, --sky, --detail) and listed for both themes in tones.css.
 */
public final class SiteArt {
    private static final int OPEN = 0, HAPPY = 1, MASKED = 2, UP = 3;
    private static final float G = Mascot.GROUND;
    private static final Class<?> SCENE;
    static {
        try { SCENE = Class.forName("dev.quietguard.Mascot$Scene"); }
        catch (ClassNotFoundException e) { throw new IllegalStateException(e); }
    }

    /** The shapes one of Mascot's private drawing methods produces. */
    @SuppressWarnings("unchecked")
    static List<Mascot.Shape> part(String name, Mascot.Tones t, Object... more) {
        try {
            Constructor<?> make = SCENE.getDeclaredConstructor();
            make.setAccessible(true);
            Object scene = make.newInstance();
            for (Method m : Mascot.class.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (!m.getName().equals(name) || p.length != more.length + 2 || p[0] != SCENE) continue;
                m.setAccessible(true);
                Object[] args = new Object[p.length];
                args[0] = scene; args[1] = t;
                System.arraycopy(more, 0, args, 2, more.length);
                m.invoke(null, args);
                Field shapes = SCENE.getDeclaredField("shapes");
                shapes.setAccessible(true);
                return (List<Mascot.Shape>) shapes.get(scene);
            }
            throw new IllegalStateException("Mascot has no part called " + name);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String rgb(int c) {
        int a = (c >>> 24) & 0xFF;
        if (a == 255) return String.format("#%06x", c & 0xFFFFFF);
        return String.format(Locale.US, "rgba(%d,%d,%d,%.2f)", (c >> 16) & 0xFF, (c >> 8) & 0xFF, c & 0xFF, a / 255f);
    }

    private static String paint(int c, Mascot.Tones t, boolean themed) {
        if (themed) {
            if (c == t.hill) return "var(--hill)";
            if (c == t.leaf) return "var(--leaf)";
            if (c == t.leafShade) return "var(--leaf-shade)";
            if (c == t.sky) return "var(--sky)";
            if (c == t.detail) return "var(--detail)";
        }
        return rgb(c);
    }

    private final StringBuilder x = new StringBuilder();
    private final Mascot.Tones t;

    private SiteArt(Mascot.Tones t) { this.t = t; }

    private SiteArt shapes(List<Mascot.Shape> list, boolean themed) {
        for (Mascot.Shape s : list) {
            if (s.fill != 0) x.append("<path d=\"").append(s.d).append("\" fill=\"").append(paint(s.fill, t, themed)).append("\"/>");
            else x.append(String.format(Locale.US, "<path d=\"%s\" fill=\"none\" stroke=\"%s\" stroke-width=\"%.1f\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>",
                    s.d, paint(s.stroke, t, themed), s.width));
        }
        return this;
    }

    private SiteArt shapes(List<Mascot.Shape> list) { return shapes(list, true); }

    /** Opens a group that turns and scales about the given point. */
    private SiteArt open(String cls, float ox, float oy) {
        x.append(String.format(Locale.US, "<g class=\"%s\" style=\"transform-origin:%.1fpx %.1fpx\">", cls, ox, oy));
        return this;
    }

    private SiteArt open(String cls) { x.append("<g class=\"").append(cls).append("\">"); return this; }

    private SiteArt close() { x.append("</g>\n"); return this; }

    private SiteArt raw(String s) { x.append(s); return this; }

    private SiteArt hill() {
        List<Mascot.Shape> one = new ArrayList<>();
        one.add(Mascot.hill(t, -1700, 2060));
        return shapes(one);
    }

    private SiteArt sprig(String cls, float px, float py, float size, boolean flip) {
        return open("sprig " + cls, px, py + 4 * size).shapes(part("sprig", t, px, py, size, flip)).close();
    }

    /** The head, with each ear, the cheek, the nose and the eye as parts of their own. */
    private SiteArt head(int eye, float nod) {
        List<Mascot.Shape> f = part("face", t, eye, nod);
        open("head", 204, 112);
        open("ear ear-far", 221, 60).shapes(f.subList(0, 1)).close();
        shapes(f.subList(1, 2));
        open("ear ear-near", 201, 64).shapes(f.subList(2, 4)).close();
        shapes(f.subList(4, 5));
        open("cheek", 241, 105).shapes(f.subList(5, 6)).close();
        open("nose", 260.5f, 91.5f).shapes(f.subList(6, 7)).close();
        shapes(f.subList(7, 8));
        open("eye", 232.5f, 85).shapes(f.subList(8, f.size())).close();
        return close();
    }

    private String svg(String cls, String label) { return svg(cls, label, 0, Mascot.TOP, Mascot.W); }

    /** {@code left}, {@code top} and {@code width} frame the picture; the ground is always its bottom edge. */
    private String svg(String cls, String label, float left, float top, float width) {
        return String.format(Locale.US, "<svg class=\"art %s\" xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"%.0f %.0f %.0f %.0f\" role=\"img\" aria-label=\"%s\">\n%s</svg>\n",
                cls, left, top, width, Mascot.H - top, label, x);
    }

    // ------------------------------------------------------------------ the scenes

    static String quiet() {
        SiteArt a = new SiteArt(Mascot.tones(Mascot.QUIET, false));
        a.hill();
        a.open("cloud cloud-1").shapes(part("cloud", a.t, 296f, 46f, 1f)).close();
        a.open("cloud cloud-2").shapes(part("cloud", a.t, 52f, 84f, 0.6f)).close();
        a.sprig("sprig-1", 60, G - 6, 1f, false).sprig("sprig-2", 306, G - 10, 0.8f, true);
        a.open("squirrel", 190, G);
        a.open("tail", 158, 198).shapes(part("tailCurled", a.t)).close();
        a.open("body", 190, G).shapes(part("sitting", a.t)).close();
        a.open("arms", 201, 137).shapes(part("pawsTucked", a.t)).close();
        a.head(HAPPY, 0f).close();
        return a.svg("art-quiet", "A palm squirrel sitting calmly on a green rise");
    }

    static String holding() {
        SiteArt a = new SiteArt(Mascot.tones(Mascot.HOLDING, false));
        Mascot.Tones t = a.t;
        List<Mascot.Shape> near = Mascot.spriteShapes(Mascot.HOLDING, t);
        // The same bubble in the paler colour, for the ones further off.
        Mascot.Tones farTones = Mascot.tones(Mascot.HOLDING, false);
        farTones.bubble = t.bubbleFar;
        List<Mascot.Shape> far = Mascot.spriteShapes(Mascot.HOLDING, farTones);
        a.raw("<defs><g id=\"drop\">").shapes(near, false).raw("</g><g id=\"drop-far\">").shapes(far, false).raw("</g></defs>\n");
        a.hill();
        // Further-off bubbles fall behind the squirrel.
        a.open("rain rain-far");
        float[] farX = {-640, -560, -470, -395, -330, -262, -205, -150, -95, -40, 15, 68, 120, 250, 345, 400, 455, 510, 565, 628, 690, 755, 820, 885, 950};
        for (int i = 0; i < farX.length; i++) a.drop(i + 40, farX[i], G - 16, true, farX[i] < -40 || farX[i] > 400);
        a.close();
        // The heap that has already landed: each bubble is its own part, so it can be nudged.
        List<Mascot.Shape> heap = part("settled", t);
        float[][] at = {{42, G - 15}, {80, G - 13}, {60, G - 36}, {320, G - 20}, {300, G - 43}};
        for (int i = 0; i < at.length; i++) a.open("settled settled-" + (i + 1), at[i][0], at[i][1] + 10).shapes(heap.subList(i * 5, i * 5 + 5), false).close();
        a.open("squirrel", 190, G);
        a.open("tail", 158, 198).shapes(part("tailOverhead", t)).close();
        a.open("body", 190, G).shapes(part("sitting", t)).close();
        a.open("arms", 201, 137).shapes(part("pawsTucked", t)).close();
        a.head(OPEN, 0f).close();
        a.open("rain rain-near");
        float[] column = {26, 62, 100, 136, 170, 204, 238, 270, 300, 334, 84};
        for (int i = 0; i < column.length; i++) a.drop(i, column[i], landing(column[i]), false, false);
        // A second wave between the app's columns: on a page there is room for a heavier flood.
        float[] between = {44, 118, 152, 188, 222, 254, 318, 352};
        for (int i = 0; i < between.length; i++) a.drop(i + 70, between[i], landing(between[i]), false, false);
        // Only to the right of the squirrel: on a wide screen the words are to its left.
        float[] outside = {392, 450, 515, 580, 650, 715, 790, 860, 930};
        for (int i = 0; i < outside.length; i++) a.drop(i + 11, outside[i], G - 16, false, true);
        a.close();
        return a.svg("art-holding", "A palm squirrel sitting under its own tail while message bubbles fall around it");
    }

    /** Where a bubble falling in this column comes to rest: on the tail if it is over it, else on the ground. */
    private static float landing(float px) {
        return px > 96 && px < 292 ? -22 + (px < 208 ? 0.0118f : 0.0086f) * (px - 208) * (px - 208) : G - 16;
    }

    /** One falling bubble. Its path, pace, size and tilt are fixed by its number, as in the app. */
    private SiteArt drop(int i, float px, float land, boolean far, boolean wideOnly) {
        boolean onTail = !far && land < G - 30;
        float size = far ? 0.5f + ((i * 53) % 5) * 0.04f : 0.78f + ((i * 53) % 5) * 0.05f;
        float turn = ((i * 37) % 17) - 8;
        float strength = far ? 0.24f + ((i * 29) % 5) * 0.045f : 0.6f + ((i * 29) % 5) * 0.1f;
        float seconds = far ? 7.2f + (i % 5) * 0.7f : 4.3f + (i % 4) * 0.55f;
        float start = ((i * 61) % 100) / 100f * seconds;
        // A bubble that lands on the tail slides off the side it landed on.
        float slideX = px < 208 ? -34 - (i % 3) * 8 : 30 + (i % 3) * 8, slideY = 40 + (i % 4) * 9;
        // Where it sits when nothing moves (for people who have asked for no motion).
        float rest = Mascot.TOP + 30 + ((i * 47) % 100) / 100f * (land - Mascot.TOP - 40);
        String cls = "drop" + (onTail ? " on-tail" : "") + (wideOnly ? " wide-only" : "") + (i == 5 || i == 3 ? " bonk bonk-" + (i == 5 ? "a" : "b") : "");
        x.append(String.format(Locale.US,
                "<g class=\"%s\" style=\"--x:%.0fpx;--y:%.1fpx;--rest:%.0fpx;--s:%.2f;--r:%.0fdeg;--o:%.2f;--t:%.2fs;--d:-%.2fs;--bx:%.0fpx;--by:%.0fpx;--spin:%.0fdeg\"><use href=\"#%s\"/></g>",
                cls, px, land, rest, size, turn, strength, seconds, start, slideX, slideY, turn + slideX * 1.6f, far ? "drop-far" : "drop"));
        return this;
    }

    static String paused() {
        SiteArt a = new SiteArt(Mascot.tones(Mascot.PAUSED, false));
        a.hill();
        a.sprig("sprig-1", 306, G - 10, 0.9f, true);
        a.open("squirrel", 190, G);
        a.open("tail", 160, 196).shapes(part("tailResting", a.t)).close();
        a.open("body", 190, G).shapes(part("sitting", a.t)).close();
        // Steam off the glass. Not in the app, where the picture holds still.
        a.open("tea", 204, 138);
        a.raw("<path class=\"steam steam-1\" d=\"M 241 120 q -4 -6 0 -12 q 4 -6 0 -12\" fill=\"none\" stroke=\"var(--detail)\" stroke-width=\"2.4\" stroke-linecap=\"round\"/>");
        a.raw("<path class=\"steam steam-2\" d=\"M 251 121 q 4 -6 0 -12 q -4 -6 0 -12\" fill=\"none\" stroke=\"var(--detail)\" stroke-width=\"2.4\" stroke-linecap=\"round\"/>");
        a.shapes(part("tea", a.t), false).close();
        a.head(HAPPY, 0f).close();
        return a.svg("art-paused", "A palm squirrel holding a glass of tea", 46, -24, 292);
    }

    static String asleep() {
        SiteArt a = new SiteArt(Mascot.tones(Mascot.OFF, false));
        a.hill();
        List<Mascot.Shape> sky = part("moon", a.t);
        a.open("moon", 76, 48).shapes(sky.subList(0, 1)).close();
        for (int i = 1; i < sky.size(); i++) a.open("star star-" + i).shapes(sky.subList(i, i + 1)).close();
        // More sky than the app has room for: stars above the picture's own frame, and one that falls.
        float[][] more = {{96, -58, 2.2f}, {188, -34, 1.6f}, {262, -92, 2.6f}, {146, -128, 1.8f}, {302, -170, 2f}, {70, -196, 2.4f},
                {214, -214, 1.5f}, {118, -262, 2f}, {284, -286, 1.7f}, {176, -318, 2.3f}};
        for (int i = 0; i < more.length; i++)
            a.raw(String.format(Locale.US, "<circle class=\"star star-%d wide-only\" cx=\"%.0f\" cy=\"%.0f\" r=\"%.1f\" fill=\"var(--sky)\"/>", i % 3 + 1, more[i][0], more[i][1], more[i][2]));
        a.raw("<path class=\"shooting wide-only\" d=\"M 96 -236 l 30 11\" fill=\"none\" stroke=\"var(--sky)\" stroke-width=\"2.2\" stroke-linecap=\"round\"/>");
        List<Mascot.Shape> s = part("asleep", a.t);
        a.open("squirrel", 180, G);
        a.open("back", 180, G).shapes(s.subList(0, 4)).close();
        a.open("head", 236, 190);
        a.shapes(s.subList(4, 5));
        a.open("ear ear-near", 218, 164).shapes(s.subList(5, 7)).close();
        a.shapes(s.subList(7, 11)).close();
        a.open("blanket", 180, G).shapes(s.subList(11, 13)).close();
        a.close();
        a.open("zed zed-1", 268, 129).shapes(s.subList(13, 14)).close();
        a.open("zed zed-2", 288, 101).shapes(s.subList(14, 15)).close();
        return a.svg("art-asleep", "A palm squirrel asleep under its tail, beneath a crescent moon", 40, -12, 272);
    }

    static String looking() {
        SiteArt a = new SiteArt(Mascot.tones(Mascot.CONNECTING, false));
        a.hill();
        a.open("squirrel", 190, G);
        a.open("tail", 158, 198).shapes(part("tailCurled", a.t)).close();
        a.open("body", 190, G).shapes(part("sitting", a.t)).close();
        a.open("arms", 201, 137).shapes(part("pawsTucked", a.t)).close();
        a.head(UP, -9f).close();
        Mascot.Sprite sp = new Mascot.Sprite();
        for (int i = 0; i < 3; i++) {
            Mascot.sprite(Mascot.CONNECTING, i, 0, sp);
            a.raw(String.format(Locale.US, "<circle class=\"dot dot-%d\" cx=\"%.0f\" cy=\"%.0f\" r=\"5\" fill=\"var(--detail)\"/>", i + 1, sp.x, sp.y));
        }
        return a.svg("art-looking", "A palm squirrel looking up at three dots", 20, -30, 330);
    }

    /** One message bubble on its own, for rows of them. Its colour comes from the text colour around it. */
    static String bubble() {
        Mascot.Tones t = Mascot.tones(Mascot.HOLDING, false);
        StringBuilder b = new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"0\" height=\"0\" style=\"position:absolute\" aria-hidden=\"true\"><defs><g id=\"bubble\">");
        for (Mascot.Shape s : Mascot.spriteShapes(Mascot.HOLDING, t))
            b.append("<path d=\"").append(s.d).append("\" fill=\"").append(s.fill == t.bubble ? "currentColor" : "var(--dots, transparent)").append("\"/>");
        return b.append("</g></defs></svg>\n").toString();
    }

    /** The colours of each scene's setting, by day and by night. */
    static String tones() {
        String[] names = {"quiet", "holding", "paused", "asleep", "looking"};
        int[] states = {Mascot.QUIET, Mascot.HOLDING, Mascot.PAUSED, Mascot.OFF, Mascot.CONNECTING};
        StringBuilder css = new StringBuilder("/* Written by tools/site/SiteArt.java from Mascot.java. Do not edit. */\n");
        for (int night = 0; night < 2; night++) {
            if (night == 1) css.append("@media (prefers-color-scheme: dark) {\n");
            for (int i = 0; i < names.length; i++) {
                Mascot.Tones t = Mascot.tones(states[i], night == 1);
                css.append(String.format("%s.field-%s { --field: %s; --hill: %s; --leaf: %s; --leaf-shade: %s; --sky: %s; --detail: %s; }\n",
                        night == 1 ? "  " : "", names[i], rgb(Mascot.field(states[i], night == 1)), rgb(t.hill), rgb(t.leaf), rgb(t.leafShade), rgb(t.sky), rgb(t.detail)));
            }
            if (night == 1) css.append("}\n");
        }
        return css.toString();
    }

    public static void main(String[] args) throws Exception {
        String out = args[0];
        write(out + "/quiet.svg", quiet());
        write(out + "/holding.svg", holding());
        write(out + "/paused.svg", paused());
        write(out + "/asleep.svg", asleep());
        write(out + "/looking.svg", looking());
        write(out + "/bubble.svg", bubble());
        write(out + "/tones.css", tones());
    }

    private static void write(String file, String text) throws Exception {
        try (PrintWriter w = new PrintWriter(file, "UTF-8")) { w.print(text); }
    }
}
