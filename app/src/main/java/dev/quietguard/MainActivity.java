package dev.quietguard;

import android.Manifest;
import android.app.Activity;
import android.content.res.Configuration;
import android.content.Context;
import android.app.UiModeManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** The single window. It shows one {@link Screen} at a time and rebuilds it when its content changes. */
public final class MainActivity extends Activity implements Guard.Listener {
    static final String EXTRA_OPEN = "open";
    /** Values for {@link #EXTRA_OPEN}; any positive value is the id of a flood to show. */
    static final long FLOOD_CURRENT = -1, PRACTICE_SCREEN = -2;
    static final int HOME = 0, FLOOD = 1, HISTORY = 2, SETTINGS = 3, ABOUT = 4, PRACTICE = 5, WELCOME = 6, DETOUR = 7, PROTECT = 8;

    private static final int ASK_NOTIFICATIONS = 31, ASK_SMS = 32;
    private static final long REFRESH_MS = 5000;
    /** How long after opening the app a missing listener connection is not yet worth mentioning. */
    private static final long SETTLE_MS = 2500;
    private long openedAt;

    /** True for the first moments after the app is opened, while Android is still connecting the listener. */
    boolean settling() { return android.os.SystemClock.elapsedRealtime() - openedAt < SETTLE_MS; }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<long[]> stack = new ArrayList<>();
    private Guard guard;
    private Ui ui;
    private ScrollView scroller;
    private LinearLayout root;
    private View topStrip;
    private int topColor, bottomColor;
    private Screen screen;
    private String shown = "";
    private boolean resumed;
    /** An OnBackInvokedCallback, kept as Object so the class loads on Android versions that lack the type. */
    private Object backHandler;
    private boolean backRegistered;

    private final Runnable refreshNow = this::refresh;
    private final Runnable heartbeat = new Runnable() {
        @Override public void run() {
            guard.tick(System.currentTimeMillis());
            refresh();
            main.postDelayed(this, REFRESH_MS);
        }
    };

    Ui ui() { return ui; }

    /**
     * Applies the person's choice of light or dark on Android 11 and earlier, where an app has to
     * do this for itself. From Android 12 the system does it (see {@link #chooseTheme}).
     */
    @Override protected void attachBaseContext(Context base) {
        int theme = new dev.quietguard.Settings(base).theme();
        if (Build.VERSION.SDK_INT < 31 && theme != dev.quietguard.Settings.THEME_SYSTEM) {
            Configuration look = new Configuration(base.getResources().getConfiguration());
            look.uiMode = (look.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                    | (theme == dev.quietguard.Settings.THEME_DARK ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
            base = base.createConfigurationContext(look);
        }
        super.attachBaseContext(base);
    }

    /** Switches between following the phone, always light and always dark, and redraws at once. */
    void chooseTheme(int theme) {
        if (theme == guard.settings.theme()) return;
        guard.settings.theme(theme);
        if (Build.VERSION.SDK_INT >= 31) {
            // Android remembers this for the app and re-creates the screen with the new look,
            // including the launch screen next time.
            UiModeManager modes = getSystemService(UiModeManager.class);
            if (modes != null) {
                modes.setApplicationNightMode(theme == dev.quietguard.Settings.THEME_DARK ? UiModeManager.MODE_NIGHT_YES
                        : theme == dev.quietguard.Settings.THEME_LIGHT ? UiModeManager.MODE_NIGHT_NO : UiModeManager.MODE_NIGHT_AUTO);
                return;
            }
        }
        recreate();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        guard = Guard.of(this);
        ui = new Ui(this);
        // The window draws behind the system bars. The strip at the top stands in for the status bar
        // and takes the colour of whatever the screen has at its top; the sides and bottom are padded.
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ui.p.ground);
        topStrip = new View(this);
        topStrip.setBackgroundColor(ui.p.ground);
        root.addView(topStrip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0));
        scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        scroller.setVerticalScrollBarEnabled(false);
        root.addView(scroller, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left, top, right, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                // System bars and any camera cutout, so nothing sits under either in any rotation.
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = bars.left; top = bars.top; right = bars.right; bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft(); top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight(); bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, 0, right, bottom);
            ViewGroup.LayoutParams strip = topStrip.getLayoutParams();
            if (strip.height != top) {
                strip.height = top;
                topStrip.setLayoutParams(strip);
            }
            return insets;
        });
        setContentView(root);

        long[] restored = saved == null ? null : saved.getLongArray("stack");
        if (restored != null) for (int i = 0; i + 1 < restored.length; i += 2) stack.add(new long[] {restored[i], restored[i + 1]});
        if (stack.isEmpty()) stack.add(new long[] {firstScreen(), 0});
        if (saved == null) follow(getIntent());
        render(true);
        if (saved != null) {
            // Re-created in place (a theme switch, a rotation): come back to where the person was.
            int offset = saved.getInt("scrollY", 0);
            scroller.post(() -> scroller.scrollTo(0, offset));
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (follow(intent)) render(true);
    }

    /** Opens the screen a notification asked for. Returns true if the stack changed. */
    private boolean follow(Intent intent) {
        long target = intent == null ? 0 : intent.getLongExtra(EXTRA_OPEN, 0);
        if (target == 0) return false;
        intent.removeExtra(EXTRA_OPEN);
        if (screen != null) screen.leave();
        stack.clear();
        stack.add(new long[] {HOME, 0});
        stack.add(target == PRACTICE_SCREEN ? new long[] {PRACTICE, 0} : new long[] {FLOOD, target});
        return true;
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        long[] flat = new long[stack.size() * 2];
        for (int i = 0; i < stack.size(); i++) { flat[i * 2] = stack.get(i)[0]; flat[i * 2 + 1] = stack.get(i)[1]; }
        out.putLongArray("stack", flat);
        out.putInt("scrollY", scroller.getScrollY());
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        openedAt = android.os.SystemClock.elapsedRealtime();
        guard.addListener(this);
        // Returning from Android's settings is how a new permission is noticed.
        if (GuardService.accessGranted(this) && !GuardService.connected()) GuardService.nudge(this);
        // Android connects the listener a moment after the app starts; look again once it has had time.
        main.postDelayed(refreshNow, SETTLE_MS + 100);
        main.removeCallbacks(heartbeat);
        main.post(heartbeat);
    }

    @Override protected void onPause() {
        resumed = false;
        guard.removeListener(this);
        main.removeCallbacks(heartbeat);
        main.removeCallbacks(refreshNow);
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (isFinishing() && screen != null) screen.leave();
        super.onDestroy();
    }

    @Override public void onGuardChanged() {
        if (!resumed) return;
        main.removeCallbacks(refreshNow);
        main.postDelayed(refreshNow, 60);
    }

    // ------------------------------------------------------------------ navigation

    /** Home, or on the very first opening the question of what the person wants the app for. */
    private int firstScreen() {
        if (guard.settings.welcomed()) return HOME;
        // Someone who already set the app up, or had it before it asked, is not asked now.
        if (GuardService.accessGranted(this) || updated()) {
            guard.settings.welcomed(true);
            return HOME;
        }
        return WELCOME;
    }

    /** True when this copy of the app replaced an earlier one, rather than being a first install. */
    private boolean updated() {
        try {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.lastUpdateTime > info.firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** The person has said what they want the app for. From now on it opens on Home. */
    void begin() {
        guard.settings.welcomed(true);
        if (screen != null) screen.leave();
        stack.clear();
        stack.add(new long[] {HOME, 0});
        render(true);
    }

    void open(int target, long argument) {
        if (screen != null) screen.leave();
        stack.add(new long[] {target, argument});
        render(true);
    }

    void back() {
        if (stack.size() <= 1) { finish(); return; }
        if (screen != null) screen.leave();
        stack.remove(stack.size() - 1);
        render(true);
    }

    /** Android 12 and earlier deliver the back button here. */
    @Override public void onBackPressed() {
        if (stack.size() > 1) back(); else super.onBackPressed();
    }

    /**
     * Android 13 and later ask apps to say in advance whether they will handle "back". The app
     * handles it only while a screen other than Home is showing; from Home the system leaves the app.
     */
    private void syncBackHandling() {
        if (Build.VERSION.SDK_INT < 33) return;
        boolean wanted = stack.size() > 1;
        if (wanted == backRegistered) return;
        if (backHandler == null) backHandler = (android.window.OnBackInvokedCallback) this::back;
        android.window.OnBackInvokedCallback handler = (android.window.OnBackInvokedCallback) backHandler;
        if (wanted) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, handler);
        else getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(handler);
        backRegistered = wanted;
    }

    /** Rebuilds the current screen if what it shows has changed. */
    void refresh() {
        if (screen == null || isFinishing() || isDestroyed()) return;
        if (!screen.signature().equals(shown)) render(false);
    }

    private void render(boolean entering) {
        long[] top = stack.get(stack.size() - 1);
        syncBackHandling();
        if (entering || screen == null) screen = make((int) top[0], top[1]);
        int offset = entering ? 0 : scroller.getScrollY();
        shown = screen.signature();
        View content = screen.build(entering);
        scroller.removeAllViews();
        scroller.addView(content);
        tint(screen.topColor(), screen.bottomColor());
        if (entering) {
            scroller.scrollTo(0, 0);
            if (Ui.motion()) {
                content.setAlpha(0f);
                content.animate().alpha(1f).setDuration(160).start();
            }
        } else {
            scroller.post(() -> scroller.scrollTo(0, offset));
        }
    }

    /**
     * Colours the status bar area to match the top of the screen and the navigation bar area to
     * match its bottom, and picks dark or light system icons to suit each.
     *
     * Only Android 15 and later put this window behind the system bars. Before that the bars sit on
     * the page colour whatever the screen shows, so their icons follow the theme.
     */
    private void tint(int top, int bottom) {
        if (top == topColor && bottom == bottomColor && topStrip.getTag() != null) return;
        topColor = top;
        bottomColor = bottom;
        topStrip.setTag(Boolean.TRUE);
        topStrip.setBackgroundColor(top);
        root.setBackgroundColor(bottom);
        boolean behindBars = Build.VERSION.SDK_INT >= 35;
        boolean darkIcons = behindBars ? lightness(top) > 0.6 : !ui.p.night;
        boolean darkNavIcons = behindBars ? lightness(bottom) > 0.6 : !ui.p.night;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = getWindow().getInsetsController();
            if (bars != null) {
                bars.setSystemBarsAppearance((darkIcons ? WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS : 0)
                        | (darkNavIcons ? WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS : 0),
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility()
                    & ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            if (darkIcons) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (darkNavIcons) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags);
        }
    }

    private static double lightness(int color) {
        return (0.299 * ((color >> 16) & 0xFF) + 0.587 * ((color >> 8) & 0xFF) + 0.114 * (color & 0xFF)) / 255.0;
    }

    private Screen make(int which, long argument) {
        switch (which) {
            case WELCOME: return new WelcomeScreen(this);
            case DETOUR: return new DetourScreen(this, argument);
            case FLOOD: return new FloodScreen(this, argument);
            case HISTORY: return new HistoryScreen(this);
            case SETTINGS: return new SettingsScreen(this);
            case ABOUT: return new AboutScreen(this);
            case PRACTICE: return new PracticeScreen(this);
            case PROTECT: return new ProtectScreen(this);
            default: return new HomeScreen(this);
        }
    }

    // ------------------------------------------------------------------ permissions

    boolean notificationsAllowed() { return guard.notifier.allowed(); }

    /** True when the app did not come from an app store, which is when Android restricts some settings. */
    boolean sideloaded() {
        if (Build.VERSION.SDK_INT < 33) return false;
        try {
            String installer = getPackageManager().getInstallSourceInfo(getPackageName()).getInstallingPackageName();
            return installer == null || !installer.equals("com.android.vending");
        } catch (PackageManager.NameNotFoundException e) {
            return true;
        }
    }

    void openAccess() {
        guard.settings.accessAttempted(true);
        Intent detail = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        if (Build.VERSION.SDK_INT >= 30) {
            detail = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                    Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    new ComponentName(this, GuardService.class).flattenToString());
        }
        if (!start(detail)) start(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
    }

    void openAppInfo() {
        start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
    }

    void requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && canAsk(Manifest.permission.POST_NOTIFICATIONS, "askedNotifications")) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, ASK_NOTIFICATIONS);
            return;
        }
        start(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }

    void requestSms() {
        if (canAsk(Manifest.permission.RECEIVE_SMS, "askedSms")) {
            requestPermissions(new String[] {Manifest.permission.RECEIVE_SMS}, ASK_SMS);
            return;
        }
        // Android stops showing the prompt after two refusals; the switch then lives in App info.
        Toast.makeText(this, R.string.sms_in_app_info, Toast.LENGTH_LONG).show();
        openAppInfo();
    }

    /** Android shows a permission prompt the first time, and again only while it says a rationale is due. */
    private boolean canAsk(String permission, String askedKey) {
        boolean askedBefore = getPreferences(MODE_PRIVATE).getBoolean(askedKey, false);
        getPreferences(MODE_PRIVATE).edit().putBoolean(askedKey, true).apply();
        return !askedBefore || shouldShowRequestPermissionRationale(permission);
    }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        refresh();
    }

    // ------------------------------------------------------------------ other apps

    String appLabel(String pkg) {
        try {
            return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return getString(R.string.sms_app_fallback);
        }
    }

    String whatsAppPackage() {
        return Guard.installed(this, "com.whatsapp") ? "com.whatsapp" : "com.whatsapp.w4b";
    }

    /** Opens the published privacy policy in the browser. The app itself still has no internet access. */
    void openPrivacyPolicy() {
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.privacy_policy_url)));
        if (!start(view)) Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show();
    }

    /** Opens the app's page on Google Play, in the Play app if the phone has it. */
    void rateOnPlay() {
        Intent store = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())).setPackage("com.android.vending");
        if (!start(store) && !start(new Intent(Intent.ACTION_VIEW, Uri.parse(playLink("rate")))))
            Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show();
    }

    /**
     * Opens the website's page of "protect my number" forms. The browser draws it over the app
     * (a custom tab) where it can, so closing it lands back here; a browser that cannot simply opens
     * the page. Either way the request is the browser's: the app has no internet access.
     */
    void openProtectLists() {
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.protect_lists_url)));
        // The extras of the custom-tabs protocol, given by name because the app carries no libraries.
        Bundle tab = new Bundle();
        tab.putBinder("android.support.customtabs.extra.SESSION", null);
        view.putExtras(tab);
        view.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", ui().p.ground);
        view.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1);
        if (!start(view)) Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show();
    }

    void openSource() {
        if (!start(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.source_url)))))
            Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show();
    }

    /** Hands a line about the app and its link to whichever app the person picks to send it with. */
    void shareApp() {
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, playLink("share")));
        if (!start(Intent.createChooser(send, null))) Toast.makeText(this, R.string.cannot_open, Toast.LENGTH_SHORT).show();
    }

    /** The app's Play page, marked as reached from inside the app for any report that shows where installs came from. */
    private String playLink(String from) {
        return "https://play.google.com/store/apps/details?id=" + getPackageName()
                + "&referrer=utm_source%3Dapp%26utm_medium%3D" + from;
    }

    /**
     * Opens the person's email app with one flood's numbers addressed to the developer. They can
     * read and change it before sending; the app itself sends nothing.
     */
    void sendReport(Store.Flood flood) {
        String to = getString(R.string.report_address), subject = getString(R.string.report_subject);
        String body = Report.body(this, guard, flood);
        // Email apps differ in where they look for the draft, so it is given both ways.
        Intent mail = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:" + to + "?subject=" + Uri.encode(subject) + "&body=" + Uri.encode(body)))
                .putExtra(Intent.EXTRA_EMAIL, new String[] {to})
                .putExtra(Intent.EXTRA_SUBJECT, subject)
                .putExtra(Intent.EXTRA_TEXT, body);
        if (!start(mail)) Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_LONG).show();
    }

    void launch(String pkg) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch == null || !start(launch)) Toast.makeText(this, R.string.cannot_open, Toast.LENGTH_SHORT).show();
    }

    String versionName() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { return ""; }
    }

    private boolean start(Intent intent) {
        try { startActivity(intent); return true; }
        catch (ActivityNotFoundException | SecurityException e) { Guard.warn("could not open a settings screen", e); return false; }
    }
}
