package dev.quietguard;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.LineHeightSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;

/**
 * The interface kit. Soft shapes with one job each: a rounded panel groups related rows, a pill is
 * something to press, a circle is a shortcut or a sender. Two type families from Ek Type: Baloo 2
 * speaks (the state, titles, figures, buttons) and Mukta is for reading. Colour comes from the
 * state: every pose of the mascot has its own field (see {@link Mascot#field}), and the rest of
 * the app stays on a quiet warm ground with aubergine ink. Views are built in code.
 */
final class Ui {
    /** Colours for one theme. */
    static final class Palette {
        final boolean night;
        /** Page, grouped panel, divider inside a panel. */
        final int ground, raised, line;
        final int ink, soft;
        /** The main button and its label; the fill of a secondary button. */
        final int action, onAction, tonal;
        /** "On" and "chosen". */
        final int good;
        /** A held OTP, wherever one is drawn or counted; the darker one is for small text. */
        final int held, heldInk;
        /** An OTP that was let through. */
        final int passed;

        Palette(boolean night) {
            this.night = night;
            if (night) {
                ground = 0xFF1A1220; raised = 0xFF271C2D; line = 0xFF3B2E42;
                ink = 0xFFF6EFF3; soft = 0xFFBDADBF;
                action = 0xFFF6EFF3; onAction = 0xFF2A1A2B; tonal = 0x24FFFFFF;
                good = 0xFF8ED6A0; held = 0xFFFF86A0; heldInk = 0xFFFF9DB2; passed = 0xFF8F7F92;
            } else {
                ground = 0xFFFDFAF8; raised = 0xFFF5EEF1; line = 0xFFE6DCE1;
                ink = 0xFF2A1A2B; soft = 0xFF6B5A6C;
                action = 0xFF2A1A2B; onAction = 0xFFFFFFFF; tonal = 0x162A1A2B;
                good = 0xFF2F7D4F; held = 0xFFD9365E; heldInk = 0xFFB8234A; passed = 0xFF9A8A9B;
            }
        }
    }

    /** Colours for whatever sits on the coloured field of one state. */
    static final class Field {
        /** Behind the mascot, and the rise it sits on (which carries the words). */
        final int sky, land;
        final int ink, soft, action, onAction, tonal, held, passed, track;

        Field(int pose, boolean night) {
            sky = Mascot.field(pose, night);
            land = Mascot.tones(pose, night).hill;
            boolean dark = night || pose == Mascot.HOLDING;
            if (dark) {
                ink = night ? 0xFFF6EFF3 : 0xFFFFFFFF; soft = night ? 0xD9F6EFF3 : 0xE0FFFFFF;
                action = night ? 0xFFF6EFF3 : 0xFFFFFFFF; onAction = pose == Mascot.HOLDING ? 0xFF0B3F41 : 0xFF2A1A2B;
                tonal = 0x29FFFFFF; held = 0xFFFFA3B7; passed = 0x99FFFFFF; track = 0x47FFFFFF;
            } else {
                ink = 0xFF2A1A2B; soft = 0xD12A1A2B;
                action = 0xFF2A1A2B; onAction = 0xFFFFFFFF;
                tonal = 0x1F2A1A2B; held = 0xFFC22B54; passed = 0x8C2A1A2B; track = 0x382A1A2B;
            }
        }
    }

    final Activity activity;
    final Palette p;
    private final float density;
    private static final Map<String, Typeface> FACES = new HashMap<>();

    Ui(Activity activity) {
        this.activity = activity;
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        p = new Palette(mode == Configuration.UI_MODE_NIGHT_YES);
        density = activity.getResources().getDisplayMetrics().density;
    }

    int dp(float value) { return Math.round(value * density); }

    Field field(int pose) { return new Field(pose, p.night); }

    /** False when the person has switched animations off in Android's settings. */
    static boolean motion() { return ValueAnimator.areAnimatorsEnabled(); }

    // ------------------------------------------------------------------ type

    /** Baloo 2, the rounded face that speaks: weights 400 to 800. */
    Typeface voice(int weight) {
        String key = "baloo/" + weight;
        Typeface face = FACES.get(key);
        if (face == null) {
            try {
                face = new Typeface.Builder(activity.getAssets(), "fonts/Baloo2.ttf")
                        .setFontVariationSettings("'wght' " + weight).build();
            } catch (RuntimeException e) {
                Guard.warn("typeface failed to load", e);
            }
            if (face == null) face = Typeface.create("sans-serif", weight >= 600 ? Typeface.BOLD : Typeface.NORMAL);
            FACES.put(key, face);
        }
        return face;
    }

    /** Mukta, the face for reading: regular, or semibold for names and row titles. */
    Typeface reading(boolean strong) {
        String key = strong ? "mukta/600" : "mukta/400";
        Typeface face = FACES.get(key);
        if (face == null) {
            try {
                face = Typeface.createFromAsset(activity.getAssets(), strong ? "fonts/Mukta-SemiBold.ttf" : "fonts/Mukta-Regular.ttf");
            } catch (RuntimeException e) {
                Guard.warn("typeface failed to load", e);
            }
            if (face == null) face = Typeface.create("sans-serif", strong ? Typeface.BOLD : Typeface.NORMAL);
            FACES.put(key, face);
        }
        return face;
    }

    /**
     * Both families are drawn with deep room above and below for Indian scripts, which sets Latin
     * lines too far apart. This gives each line a box sized for the letters actually in it.
     */
    private static final class Leading implements LineHeightSpan {
        private final int ascent, descent;
        Leading(float size, float ascentEm, float descentEm) {
            ascent = Math.round(size * ascentEm);
            descent = Math.round(size * descentEm);
        }
        @Override public void chooseHeight(CharSequence text, int start, int end, int spanstartv, int lineHeight,
                Paint.FontMetricsInt fm) {
            fm.ascent = fm.top = -ascent;
            fm.descent = fm.bottom = descent;
        }
    }

    /** True for text in the Latin alphabet with ordinary punctuation, which the tighter line box suits. */
    private static boolean latin(CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c > 0x024F && (c < 0x2000 || c > 0x20CF)) return false;
        }
        return true;
    }

    private TextView text(CharSequence content, float sp, Typeface face, int color, float ascentEm, float descentEm) {
        TextView view = new TextView(activity);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTypeface(face);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        if (content != null && content.length() > 0 && latin(content)) {
            SpannableString spaced = new SpannableString(content);
            spaced.setSpan(new Leading(view.getTextSize(), ascentEm, descentEm), 0, spaced.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
            view.setText(spaced);
        } else {
            // Other scripts keep the room their marks need.
            view.setText(content);
            view.setLineSpacing(0, 0.92f);
        }
        return view;
    }

    private TextView voice(CharSequence content, float sp, int weight, int color) {
        return text(content, sp, voice(weight), color, 0.86f, 0.28f);
    }

    private TextView reading(CharSequence content, float sp, boolean strong, int color) {
        return text(content, sp, reading(strong), color, 1.0f, 0.40f);
    }

    /** The state, said once and large. */
    TextView display(CharSequence content, int color) {
        TextView view = voice(content, 36, 700, color);
        view.setLetterSpacing(-0.01f);
        return view;
    }

    TextView title(CharSequence content) {
        TextView view = voice(content, 31, 700, p.ink);
        view.setLetterSpacing(-0.008f);
        return view;
    }

    TextView wordmark(CharSequence content, int color) { return voice(content, 19, 700, color); }

    /** The app's name as it stands in the top corner of Home and of the first screen. */
    TextView appName(int color) {
        TextView name = wordmark(activity.getString(R.string.app_name), color);
        name.setPaddingRelative(dp(24), dp(12), dp(24), 0);
        return name;
    }

    /** The name of a group of things. */
    TextView head(CharSequence content) { return head(content, p.ink); }

    TextView head(CharSequence content, int color) { return voice(content, 20, 600, color); }

    /** Figures and short results. */
    TextView figure(CharSequence content, int color) { return voice(content, 26, 700, color); }

    TextView body(CharSequence content, int color) { return reading(content, 16.5f, false, color); }

    TextView body(CharSequence content) { return body(content, p.ink); }

    TextView strong(CharSequence content, int color) { return reading(content, 16.5f, true, color); }

    TextView strong(CharSequence content) { return strong(content, p.ink); }

    TextView caption(CharSequence content, int color) { return reading(content, 14.5f, false, color); }

    TextView caption(CharSequence content) { return caption(content, p.soft); }

    /** Marks a text as a heading, so a screen reader can jump between sections. */
    static TextView heading(TextView view) {
        if (android.os.Build.VERSION.SDK_INT >= 28) view.setAccessibilityHeading(true);
        return view;
    }

    /** The words on a button. */
    private TextView label(CharSequence content, int color) { return text(content, 17, voice(600), color, 0.92f, 0.36f); }

    // ------------------------------------------------------------------ layout

    LinearLayout column() {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    LinearLayout row() {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    static LinearLayout.LayoutParams fill() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams stretch() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
    }

    /** Adds a child with a top margin, the usual way things are stacked here. */
    <T extends View> T add(LinearLayout parent, T child, float topDp) {
        // A child that already knows its size keeps it.
        LinearLayout.LayoutParams params = child.getLayoutParams() instanceof LinearLayout.LayoutParams
                ? (LinearLayout.LayoutParams) child.getLayoutParams() : fill();
        params.topMargin = dp(topDp);
        parent.addView(child, params);
        return child;
    }

    /** Adds a child at its natural width, against the leading edge. */
    <T extends View> T addStart(LinearLayout parent, T child, float topDp) {
        LinearLayout.LayoutParams params = wrap();
        params.topMargin = dp(topDp);
        parent.addView(child, params);
        return child;
    }

    Drawable rounded(int color, float radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    /** A filled shape with only its bottom corners rounded: the foot of the stage on Home. */
    Drawable roundedBelow(int color, float radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        float r = dp(radiusDp);
        shape.setCornerRadii(new float[] {0, 0, 0, 0, r, r, r, r});
        return shape;
    }

    /** A group of rows that belong together, on a soft raised block. */
    LinearLayout panel() {
        LinearLayout panel = column();
        panel.setBackground(rounded(p.raised, 24));
        panel.setClipToOutline(true);
        return panel;
    }

    /** The line between two rows of a panel, inset so the block keeps its shape. */
    View divider() {
        View view = new View(activity);
        view.setBackgroundColor(p.line);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        params.setMarginStart(dp(18));
        params.setMarginEnd(dp(18));
        view.setLayoutParams(params);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    /** Adds rows to a panel with dividers between them. */
    void rows(LinearLayout panel, View row) {
        if (panel.getChildCount() > 0) panel.addView(divider());
        panel.addView(row, fill());
    }

    // ------------------------------------------------------------------ touch

    Drawable ripple(Drawable content, int inkColor, float radiusDp) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(radiusDp));
        int tint = (inkColor & 0x00FFFFFF) | 0x2E000000;
        return new RippleDrawable(ColorStateList.valueOf(tint), content, mask);
    }

    void clickable(View view, Runnable action) {
        view.setClickable(true);
        view.setFocusable(true);
        view.setOnClickListener(v -> action.run());
    }

    /** Makes a row inside a panel pressable; the panel clips the ripple to its own shape. */
    private void pressable(View row, Runnable action) {
        row.setBackground(new RippleDrawable(ColorStateList.valueOf((p.ink & 0x00FFFFFF) | 0x24000000), null, new ColorDrawable(0xFFFFFFFF)));
        clickable(row, action);
    }

    private TextView button(CharSequence label, int fill, int textColor, float heightDp, Runnable action) {
        TextView view = label(label, textColor);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(heightDp));
        view.setPadding(dp(24), dp(11), dp(24), dp(11));
        view.setBackground(ripple(rounded(fill, heightDp / 2), textColor, heightDp / 2));
        clickable(view, action);
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        return view;
    }

    /** A filled pill: the main thing to do on a screen. */
    TextView primaryButton(CharSequence label, int fill, int textColor, Runnable action) {
        return button(label, fill, textColor, 54, action);
    }

    TextView primaryButton(CharSequence label, Runnable action) { return primaryButton(label, p.action, p.onAction, action); }

    /** A tinted pill: something worth offering, but not the main thing. */
    TextView secondaryButton(CharSequence label, int fill, int textColor, Runnable action) {
        return button(label, fill, textColor, 50, action);
    }

    TextView secondaryButton(CharSequence label, Runnable action) { return secondaryButton(label, p.tonal, p.ink, action); }

    /** A bare text action, for the least important choice. */
    TextView quietButton(CharSequence label, int color, Runnable action) {
        TextView view = label(label, color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setMinHeight(dp(48));
        view.setPaddingRelative(dp(4), dp(8), dp(16), dp(8));
        view.setBackground(ripple(new ColorDrawable(0), color, 24));
        clickable(view, action);
        return view;
    }

    // ------------------------------------------------------------------ small pictures

    /** One of the app's own line icons, tinted. */
    ImageView icon(int drawable, int color) {
        ImageView view = new ImageView(activity);
        view.setImageResource(drawable);
        view.setImageTintList(ColorStateList.valueOf(color));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    /** An icon on a round ground. */
    FrameLayout badge(int drawable, int fill, int color, float sizeDp) {
        FrameLayout badge = new FrameLayout(activity);
        badge.setBackground(rounded(fill, sizeDp / 2));
        int inner = dp(sizeDp * 0.5f);
        badge.addView(icon(drawable, color), new FrameLayout.LayoutParams(inner, inner, Gravity.CENTER));
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return badge;
    }

    // Grounds for sender initials: the state fields again, so a list of senders looks like this app.
    private static final int[] SENDER_DAY = {0xFFCDE8C3, 0xFFF6E2B8, 0xFFF8D7DC, 0xFFD4E6F3, 0xFFE3DAF0, 0xFFCDEBE6};
    private static final int[] SENDER_NIGHT = {0xFF2F5238, 0xFF5A4728, 0xFF5C2F3D, 0xFF294359, 0xFF43355C, 0xFF1F5653};

    /** A round mark for a sender: its first letter on a colour that stays the same for that sender. */
    TextView initial(String name, String key) {
        // A sender Android would not name gets a question mark.
        String letter = "?";
        for (int i = 0; i < name.length(); i++) {
            if (Character.isLetterOrDigit(name.charAt(i))) { letter = name.substring(i, i + 1).toUpperCase(java.util.Locale.ROOT); break; }
        }
        TextView view = voice(letter, 19, 700, p.ink);
        view.setGravity(Gravity.CENTER);
        int[] grounds = p.night ? SENDER_NIGHT : SENDER_DAY;
        view.setBackground(rounded(grounds[Math.floorMod(key.hashCode(), grounds.length)], 22));
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    /** A small rounded tag holding a count or a short value. */
    TextView tag(CharSequence content, int fill, int color) {
        TextView view = reading(content, 14f, true, color);
        view.setPadding(dp(10), dp(2), dp(10), dp(2));
        view.setBackground(rounded(fill, 14));
        return view;
    }

    // ------------------------------------------------------------------ rows

    private LinearLayout rowBase(View leading, CharSequence title, int titleColor, CharSequence sub) {
        LinearLayout row = row();
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(18), dp(13), dp(16), dp(13));
        if (leading != null) {
            LinearLayout.LayoutParams params = leading.getLayoutParams() instanceof LinearLayout.LayoutParams
                    ? (LinearLayout.LayoutParams) leading.getLayoutParams() : wrap();
            params.setMarginEnd(dp(14));
            row.addView(leading, params);
        }
        LinearLayout words = column();
        words.addView(strong(title, titleColor));
        if (sub != null && sub.length() > 0) add(words, caption(sub), 1);
        row.addView(words, stretch());
        return row;
    }

    private void trailing(LinearLayout row, View view, float widthDp, float heightDp) {
        LinearLayout.LayoutParams params = widthDp > 0 ? new LinearLayout.LayoutParams(dp(widthDp), dp(heightDp)) : wrap();
        params.setMarginStart(dp(12));
        row.addView(view, params);
    }

    /** A row that leads somewhere: optional picture, title, optional line beneath, optional value, and a chevron. */
    LinearLayout navRow(View leading, CharSequence title, CharSequence sub, CharSequence value, Runnable action) {
        LinearLayout row = rowBase(leading, title, p.ink, sub);
        if (value != null && value.length() > 0) {
            TextView shown = tag(value, p.tonal, p.ink);
            shown.setMaxWidth(dp(150));
            trailing(row, shown, 0, 0);
        }
        if (action != null) {
            trailing(row, new Chevron(false), 8, 14);
            pressable(row, action);
        }
        return row;
    }

    LinearLayout navRow(CharSequence title, CharSequence sub, CharSequence value, Runnable action) {
        return navRow(null, title, sub, value, action);
    }

    /** A setting that is either on or off. The whole row is the switch. */
    LinearLayout toggleRow(CharSequence title, CharSequence sub, boolean on, boolean enabled, Listener<Boolean> change) {
        LinearLayout row = rowBase(null, title, enabled ? p.ink : p.soft, sub);
        SwitchMark toggle = new SwitchMark(on, enabled);
        trailing(row, toggle, 52, 32);
        if (enabled) pressable(row, () -> { toggle.flip(); change.on(toggle.on); });
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(toggle.on);
                info.setEnabled(enabled);
            }
        });
        return row;
    }

    /** One of several exclusive choices. {@code picture} sits under the words and shows what the choice means. */
    LinearLayout choiceRow(CharSequence title, CharSequence sub, View picture, boolean chosen, Runnable action) {
        LinearLayout row = row();
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(18), dp(14), dp(16), dp(14));
        row.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(24), dp(24));
        markParams.setMarginEnd(dp(14));
        markParams.topMargin = dp(3);
        row.addView(new RadioMark(chosen), markParams);
        LinearLayout words = column();
        words.addView(strong(title));
        if (sub != null && sub.length() > 0) add(words, caption(sub), 1);
        if (picture != null) add(words, picture, 8);
        row.addView(words, stretch());
        // The chosen one wears the calm field's green, the colour of "protecting".
        if (chosen) row.setBackgroundColor(blend(p.raised, Mascot.field(Mascot.QUIET, p.night), p.night ? 0.75f : 0.8f));
        row.setForeground(new RippleDrawable(ColorStateList.valueOf((p.ink & 0x00FFFFFF) | 0x24000000), null, new ColorDrawable(0xFFFFFFFF)));
        clickable(row, action);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.RadioButton.class.getName());
                info.setCheckable(true);
                info.setChecked(chosen);
            }
        });
        return row;
    }

    /** A row whose trailing words are the action: "SWIGGY ... Remove". */
    LinearLayout actionRow(View leading, CharSequence title, CharSequence action, Runnable run) {
        LinearLayout row = rowBase(leading, title, p.ink, null);
        row.setPaddingRelative(dp(18), dp(8), dp(8), dp(8));
        TextView button = secondaryButton(action, 0, p.heldInk, run);
        button.setMinHeight(dp(48));
        button.setPadding(dp(16), dp(8), dp(16), dp(8));
        trailing(row, button, 0, 0);
        return row;
    }

    interface Listener<T> { void on(T value); }

    // ------------------------------------------------------------------ sheets

    /** One thing a sheet offers. */
    static final class Choice {
        final CharSequence label; final Runnable run; final boolean grave;
        Choice(CharSequence label, Runnable run) { this(label, run, false); }
        /** {@code grave} marks a choice that cannot be undone. */
        Choice(CharSequence label, Runnable run, boolean grave) { this.label = label; this.run = run; this.grave = grave; }
    }

    /**
     * A panel that rises from the bottom edge with a heading, an optional explanation and a short
     * list of choices. Used in place of Android's stock dialogs so questions look like the app.
     */
    void sheet(CharSequence title, CharSequence message, java.util.List<Choice> choices) {
        android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout panel = column();
        panel.setPadding(dp(22), dp(22), dp(22), dp(14));
        panel.setBackground(rounded(p.night ? p.raised : 0xFFFFFFFF, 30));
        panel.addView(voice(title, 25, 700, p.ink));
        if (message != null && message.length() > 0) add(panel, body(message), 6);
        boolean first = true;
        for (Choice choice : choices) {
            TextView item = choice.grave ? button(choice.label, p.night ? 0xFF7A2640 : 0xFFD9365E, 0xFFFFFFFF, 54, () -> { dialog.dismiss(); choice.run.run(); })
                    : first ? button(choice.label, p.action, p.onAction, 54, () -> { dialog.dismiss(); choice.run.run(); })
                    : button(choice.label, p.tonal, p.ink, 54, () -> { dialog.dismiss(); choice.run.run(); });
            add(panel, item, first ? 20 : 10);
            first = false;
        }
        TextView cancel = label(activity.getString(R.string.cancel), p.soft);
        cancel.setGravity(Gravity.CENTER);
        cancel.setMinHeight(dp(52));
        cancel.setBackground(ripple(new ColorDrawable(0), p.ink, 26));
        clickable(cancel, dialog::dismiss);
        add(panel, cancel, 6);

        android.widget.ScrollView scroller = new android.widget.ScrollView(activity);
        scroller.addView(panel);
        FrameLayout frame = new FrameLayout(activity);
        frame.setPadding(dp(10), dp(10), dp(10), dp(14));
        frame.addView(scroller);
        dialog.setContentView(frame);
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(p.night ? 0.62f : 0.42f);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
        }
        dialog.show();
    }

    // ------------------------------------------------------------------ drawn marks

    /** A small drawn chevron: forward-pointing for "goes somewhere", backward-pointing for "back". */
    final class Chevron extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean back;
        private int color = p.soft;

        Chevron(boolean back) {
            super(activity);
            this.back = back;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        Chevron color(int value) { color = value; return this; }

        @Override protected void onDraw(Canvas canvas) {
            paint.setColor(color);
            paint.setStrokeWidth(dp(2.2f));
            float inset = dp(1.5f), w = getWidth() - inset * 2, h = getHeight() - inset * 2;
            // In right-to-left languages "forward" points left and "back" points right.
            boolean pointLeft = back != (getLayoutDirection() == LAYOUT_DIRECTION_RTL);
            float tip = pointLeft ? inset : inset + w, tail = pointLeft ? inset + w : inset;
            canvas.drawLine(tail, inset, tip, inset + h / 2, paint);
            canvas.drawLine(tip, inset + h / 2, tail, inset + h, paint);
        }
    }

    /** The round "back" control at the top of every screen but Home. */
    View backButton(Runnable action) { return backButton(action, p.tonal, p.ink); }

    /** The same control in other colours, for a screen that is one coloured field. */
    View backButton(Runnable action, int fill, int ink) {
        FrameLayout hit = new FrameLayout(activity);
        FrameLayout disc = new FrameLayout(activity);
        disc.setBackground(ripple(rounded(fill, 22), ink, 22));
        disc.addView(new Chevron(true).color(ink), new FrameLayout.LayoutParams(dp(9), dp(16), Gravity.CENTER));
        // The disc shows the press; the touch target is the full 48dp square around it.
        disc.setDuplicateParentStateEnabled(true);
        disc.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hit.addView(disc, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER_VERTICAL | Gravity.START));
        hit.setContentDescription(activity.getString(R.string.back));
        clickable(hit, action);
        hit.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        hit.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        return hit;
    }

    /** An on/off switch drawn to match: a pill track and a round thumb. */
    private final class SwitchMark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF track = new RectF();
        private final boolean enabled;
        boolean on;
        private float at;

        SwitchMark(boolean on, boolean enabled) {
            super(activity);
            this.on = on; this.enabled = enabled;
            at = on ? 1f : 0f;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void flip() {
            on = !on;
            if (!motion()) { at = on ? 1f : 0f; invalidate(); return; }
            ValueAnimator slide = ValueAnimator.ofFloat(at, on ? 1f : 0f);
            slide.setDuration(140);
            slide.addUpdateListener(a -> { at = (float) a.getAnimatedValue(); invalidate(); });
            slide.start();
        }

        @Override protected void onDraw(Canvas canvas) {
            float h = getHeight(), w = getWidth(), r = h / 2f;
            int off = p.night ? 0xFF54465A : 0xFFCBBFC8;
            paint.setColor(blend(off, p.good, at));
            paint.setAlpha(enabled ? 255 : 110);
            track.set(0, 0, w, h);
            canvas.drawRoundRect(track, r, r, paint);
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float travel = w - h, x = r + travel * (rtl ? 1f - at : at);
            paint.setColor(p.night && at > 0.5f ? 0xFF16301F : 0xFFFFFFFF);
            paint.setAlpha(enabled ? 255 : 200);
            canvas.drawCircle(x, r, r - dp(4), paint);
        }
    }

    static int blend(int from, int to, float amount) {
        int a = Math.round(((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * amount);
        int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * amount);
        int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * amount);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private final class RadioMark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean chosen;

        RadioMark(boolean chosen) {
            super(activity);
            this.chosen = chosen;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy) - dp(1.5f);
            if (chosen) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(p.good);
                canvas.drawCircle(cx, cy, r + dp(1), paint);
                // a tick
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2.4f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(p.night ? 0xFF16301F : 0xFFFFFFFF);
                canvas.drawLine(cx - r * 0.42f, cy + r * 0.02f, cx - r * 0.1f, cy + r * 0.34f, paint);
                canvas.drawLine(cx - r * 0.1f, cy + r * 0.34f, cx + r * 0.46f, cy - r * 0.3f, paint);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(p.soft);
                canvas.drawCircle(cx, cy, r, paint);
            }
        }
    }

    /** A row of small message bubbles, one per message: how many OTPs a level waits for. */
    View bubbles(int count, int color) {
        return new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF box = new RectF();
            { setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }

            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                setMeasuredDimension(MeasureSpec.getSize(widthSpec), dp(16));
            }

            @Override protected void onDraw(Canvas canvas) {
                paint.setColor(color);
                boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
                float w = dp(20), h = dp(14), gap = dp(5), r = dp(5);
                for (int i = 0; i < count; i++) {
                    float x = rtl ? getWidth() - (i + 1) * w - i * gap : i * (w + gap);
                    box.set(x, 0, x + w, h);
                    canvas.drawRoundRect(box, r, r, paint);
                }
            }
        };
    }
}
