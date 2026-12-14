package dev.quietguard;

import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

/** Writes the launcher and notification icons as Android vector drawables, from the mascot's own outlines. */
public final class IconGen {
    static String argb(int c) { return String.format("#%08X", c); }

    static String vector(int size, List<Mascot.Shape> shapes, float scale, float cx, float cy, String note) {
        StringBuilder x = new StringBuilder();
        x.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<!-- " + note + " -->\n");
        x.append(String.format(Locale.US, "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n    android:width=\"%ddp\" android:height=\"%ddp\" android:viewportWidth=\"%d\" android:viewportHeight=\"%d\">\n", size, size, size, size));
        x.append(String.format(Locale.US, "    <group android:scaleX=\"%.4f\" android:scaleY=\"%.4f\" android:translateX=\"%.3f\" android:translateY=\"%.3f\">\n", scale, scale, size / 2f - cx * scale, size / 2f - cy * scale));
        for (Mascot.Shape s : shapes) {
            if (s.fill != 0) x.append("        <path android:pathData=\"" + s.d + "\" android:fillColor=\"" + argb(s.fill) + "\"/>\n");
            else x.append(String.format(Locale.US, "        <path android:pathData=\"%s\" android:strokeColor=\"%s\" android:strokeWidth=\"%.1f\" android:strokeLineCap=\"round\" android:strokeLineJoin=\"round\"/>\n", s.d, argb(s.stroke), s.width));
        }
        x.append("    </group>\n</vector>\n");
        return x.toString();
    }

    public static void main(String[] args) throws Exception {
        String res = args[0];
        Mascot.Tones t = Mascot.tones(Mascot.HOLDING, false);
        // The figure spans about x 90..298, y -14..206 in scene units; its centre goes to the icon's centre.
        float cx = 194, cy = 96;
        String note = "Generated from Mascot.java (the squirrel under its tail). Edit the outlines there, not here.";
        write(res + "/drawable/ic_launcher_foreground.xml", vector(108, Mascot.emblem(t), 0.285f, cx, cy, note));
        write(res + "/drawable/ic_launcher_monochrome.xml", vector(108, Mascot.silhouette(0xFFFFFFFF), 0.285f, cx, cy, note));
        write(res + "/drawable/ic_stat.xml", vector(24, Mascot.silhouette(0xFFFFFFFF), 0.104f, cx, cy, note));
    }

    static void write(String file, String text) throws Exception {
        try (PrintWriter w = new PrintWriter(file)) { w.print(text); }
    }
}
