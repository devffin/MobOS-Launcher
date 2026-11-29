package com.mobos.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends Activity {

    private static final int[] DOCK_VIEWS = {R.id.dock1, R.id.dock2, R.id.dock3, R.id.dock4};
    private static final String[][] DOCK_PACKAGES = {
            {"com.samsung.android.dialer", "com.sec.android.app.dialertel", "com.google.android.dialer", "com.android.dialer"},
            {"com.samsung.android.messaging", "com.google.android.apps.messaging", "com.android.mms"},
            {"com.sec.android.app.camera", "com.android.camera2"}
    };
    private static final Intent[] DOCK_FALLBACKS = {
            new Intent(Intent.ACTION_DIAL),
            new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    };
    private static final String[] WALLPAPER_NAMES = {"Aurore", "Nuit", "Aube"};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<AppInfo> allApps = new ArrayList<>();
    private final List<AppInfo> apps = new ArrayList<>();
    private PackageManager pm;
    private TextView heroTime;
    private TextView dateText;
    private Runnable clockTick;
    private GestureDetector swipeDetector;
    private GestureDetector drawerDetector;
    private GestureDetector contentDetector;
    private AppsAdapter adapter;
    private View homeScreen;
    private View appDrawer;
    private GridView appGrid;
    private EditText appSearch;
    private HorizontalScrollView favoritesBar;
    private LinearLayout favoritesStrip;
    private Runnable gridEntrance;
    private long lastHomeTap;
    private long lastHeaderTap;
    private boolean drawerOpen;
    private View wallpaperBase;
    private View wallpaperNext;
    private int appliedWallpaper = -1;
    private int pendingWallpaper = -1;
    private boolean wallpaperAnimating;
    private int currentIconStyle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        currentIconStyle = ThemeStore.iconStyle(this);
        setTheme(ThemeStore.iconTheme(currentIconStyle));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        pm = getPackageManager();
        heroTime = findViewById(R.id.homeTime);
        dateText = findViewById(R.id.homeDate);
        homeScreen = findViewById(R.id.homeScreen);
        wallpaperBase = findViewById(R.id.homeWallpaper);
        wallpaperNext = findViewById(R.id.homeWallpaperNext);
        appDrawer = findViewById(R.id.appDrawer);
        appSearch = findViewById(R.id.appSearch);
        favoritesBar = findViewById(R.id.favoritesBar);
        favoritesStrip = findViewById(R.id.favoritesStrip);

        adapter = new AppsAdapter(this, apps);
        appGrid = findViewById(R.id.appGrid);
        appGrid.setAdapter(adapter);
        appGrid.setOnItemClickListener((parent, view, position, id) ->
                launch(adapter.getItem(position)));
        appGrid.setOnItemLongClickListener((parent, view, position, id) -> {
            showAppMenu(adapter.getItem(position));
            return true;
        });

        appSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        setupSwipeGestures();
        setupDock();
        applyClockSettings();
        startClock();
    }

    /** Détecte le glissement d’ouverture sur tout l’écran sans bloquer les clics. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (!drawerOpen && swipeDetector != null) swipeDetector.onTouchEvent(event);
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ThemeStore.iconStyle(this) != currentIconStyle) {
            recreate();
            return;
        }
        applyWallpaper();
        applyClockSettings();
        updateClock();
        setupDock();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockTick);
        if (wallpaperNext != null) wallpaperNext.animate().cancel();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (drawerOpen) closeDrawer();
        // Sinon, un lanceur reste sur l’écran d’accueil.
    }

    /**
     * Le fond est porté par deux calques distincts du contenu : ainsi un
     * changement de fond (ou un simple retour sur l’accueil) ne fait pas
     * clignoter l’horloge, le dock ni le tiroir.
     */
    private void applyWallpaper() {
        int index = ThemeStore.wallpaper(this);
        if (wallpaperAnimating) {
            // On enchaîne proprement après le fondu en cours, sans saut opaque.
            pendingWallpaper = index;
            return;
        }
        if (appliedWallpaper == index) return;
        startWallpaper(index);
    }

    private void startWallpaper(int index) {
        boolean firstApply = appliedWallpaper == -1;
        int background = ThemeStore.wallpaperDrawable(index);
        appliedWallpaper = index;

        if (firstApply) {
            wallpaperBase.setBackgroundResource(background);
            return;
        }

        wallpaperAnimating = true;
        wallpaperNext.setBackgroundResource(background);
        wallpaperNext.setAlpha(0f);
        wallpaperNext.setVisibility(View.VISIBLE);
        wallpaperNext.animate()
                .alpha(1f)
                .setDuration(240)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    wallpaperBase.setBackgroundResource(background);
                    wallpaperNext.setVisibility(View.GONE);
                    wallpaperNext.setAlpha(0f);
                    wallpaperAnimating = false;
                    if (pendingWallpaper != -1) {
                        int next = pendingWallpaper;
                        pendingWallpaper = -1;
                        if (next != appliedWallpaper) startWallpaper(next);
                    }
                })
                .start();
    }

    private void setupSwipeGestures() {
        swipeDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float dy = e1.getY() - e2.getY();
                float dx = e2.getX() - e1.getX();
                if (dy > 110f && Math.abs(dy) > Math.abs(dx) * 1.4f && velocityY < -240f) {
                    openDrawer();
                    return true;
                }
                return false;
            }
        });

        GestureDetector.SimpleOnGestureListener drawerListener = new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float dy = e2.getY() - e1.getY();
                float dx = e2.getX() - e1.getX();
                if (dy > 90f && Math.abs(dy) > Math.abs(dx) * 1.4f && velocityY > 220f) {
                    closeDrawer();
                    return true;
                }
                return false;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                closeDrawer();
                return true;
            }
        };
        drawerDetector = new GestureDetector(this, drawerListener);
        drawerDetector.setOnDoubleTapListener(drawerListener);

        GestureDetector.SimpleOnGestureListener contentListener = new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (!drawerOpen) openDrawer();
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dx) > 130f && Math.abs(dx) > Math.abs(dy) * 1.4f && Math.abs(velocityX) > 280f) {
                    cycleWallpaper(velocityX < 0 ? 1 : -1);
                    return true;
                }
                return false;
            }
        };
        contentDetector = new GestureDetector(this, contentListener);
        contentDetector.setOnDoubleTapListener(contentListener);

        View.OnTouchListener drawerTouch = (v, event) -> {
            drawerDetector.onTouchEvent(event);
            if (event.getAction() == MotionEvent.ACTION_UP && drawerOpen) {
                long now = SystemClock.uptimeMillis();
                if (now - lastHeaderTap < 350L) {
                    closeDrawer();
                    lastHeaderTap = 0L;
                } else {
                    lastHeaderTap = now;
                }
            }
            return true;
        };
        findViewById(R.id.appsHeader).setOnTouchListener(drawerTouch);
        findViewById(R.id.homeContent).setOnTouchListener((v, event) -> {
            contentDetector.onTouchEvent(event);
            if (event.getAction() == MotionEvent.ACTION_UP && !drawerOpen) {
                long now = SystemClock.uptimeMillis();
                if (now - lastHomeTap < 350L) {
                    openDrawer();
                    lastHomeTap = 0L;
                } else {
                    lastHomeTap = now;
                }
            }
            return true;
        });
        View handle = findViewById(R.id.drawerHandle);
        MotionEffects.press(handle);
        handle.setOnClickListener(view -> closeDrawer());
    }

    private void cycleWallpaper(int step) {
        int current = ThemeStore.wallpaper(this);
        int next = (current + step + WALLPAPER_NAMES.length) % WALLPAPER_NAMES.length;
        ThemeStore.setWallpaper(this, next);
        applyWallpaper();
        Toast.makeText(this, "Fond · " + WALLPAPER_NAMES[next], Toast.LENGTH_SHORT).show();
    }

    private int drawerDistance() {
        int height = appDrawer.getHeight();
        return height > 0 ? height : getResources().getDisplayMetrics().heightPixels;
    }

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        lastHomeTap = 0L;
        loadApps();
        appSearch.setText("");
        animateGridEntrance();

        appDrawer.animate().cancel();
        homeScreen.animate().cancel();

        appDrawer.setVisibility(View.VISIBLE);
        appDrawer.setAlpha(0f);
        appDrawer.setTranslationY(drawerDistance());

        appDrawer.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(340)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();

        homeScreen.setPivotX(homeScreen.getWidth() / 2f);
        homeScreen.setPivotY(homeScreen.getHeight() / 2f);
        homeScreen.animate()
                .scaleX(0.93f)
                .scaleY(0.93f)
                .alpha(0.5f)
                .setDuration(340)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        lastHeaderTap = 0L;
        if (gridEntrance != null) appGrid.removeCallbacks(gridEntrance);
        hideKeyboard();

        appDrawer.animate().cancel();
        homeScreen.animate().cancel();

        homeScreen.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(280)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        appDrawer.animate()
                .translationY(drawerDistance())
                .alpha(0f)
                .setDuration(260)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> {
                    if (drawerOpen) return;
                    appDrawer.setVisibility(View.GONE);
                    appDrawer.setAlpha(1f);
                    appDrawer.setTranslationY(0f);
                })
                .start();
    }

    private void hideKeyboard() {
        appSearch.clearFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(appSearch.getWindowToken(), 0);
    }

    /** Fait apparaître les applications en cascade après l’ouverture du tiroir. */
    private void animateGridEntrance() {
        if (gridEntrance != null) appGrid.removeCallbacks(gridEntrance);
        gridEntrance = () -> {
            if (!drawerOpen) return;
            int count = appGrid.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = appGrid.getChildAt(i);
                child.setAlpha(0f);
                child.setTranslationY(16f);
                child.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setStartDelay(90L + Math.min(i, 15) * 24L)
                        .setDuration(260)
                        .setInterpolator(new DecelerateInterpolator(1.3f))
                        .start();
            }
        };
        appGrid.post(() -> appGrid.post(gridEntrance));
    }

    private void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = pm.queryIntentActivities(intent, 0);

        allApps.clear();
        for (ResolveInfo info : resolved) {
            ActivityInfo activity = info.activityInfo;
            String label = info.loadLabel(pm).toString().trim();
            if (label.isEmpty() || activity == null) continue;
            allApps.add(new AppInfo(label, activity.packageName, info.loadIcon(pm)));
        }

        Collator collator = Collator.getInstance(Locale.FRENCH);
        allApps.sort((a, b) -> collator.compare(a.label, b.label));
        applyFilter(appSearch.getText().toString());
        renderFavorites();
    }

    private void applyFilter(String query) {
        String needle = fold(query);
        apps.clear();
        for (AppInfo app : allApps) {
            if (needle.isEmpty()
                    || fold(app.label).contains(needle)
                    || fold(app.packageName).contains(needle)) {
                apps.add(app);
            }
        }
        adapter.notifyDataSetChanged();
    }

    /** « telephone » trouve aussi « Téléphone » : la recherche ignore les accents. */
    private static String fold(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    private AppInfo findApp(String packageName) {
        for (AppInfo app : allApps) {
            if (app.packageName.equals(packageName)) return app;
        }
        return null;
    }

    private void renderFavorites() {
        favoritesStrip.removeAllViews();
        for (String packageName : LauncherStore.favorites(this)) {
            AppInfo app = findApp(packageName);
            if (app == null) continue;
            ImageButton button = new ImageButton(this);
            int customIcon = IconPack.forPackage(packageName);
            if (customIcon != 0) {
                button.setImageResource(customIcon);
            } else {
                button.setImageDrawable(app.systemIcon);
            }
            IconStyle.applyDock(button, customIcon != 0);
            button.setBackgroundResource(R.drawable.card_bg);
            int size = dp(56);
            button.setPadding(dp(10), dp(10), dp(10), dp(10));
            button.setContentDescription(app.label);
            MotionEffects.press(button);
            button.setOnClickListener(view -> launch(packageName));
            button.setOnLongClickListener(view -> {
                LauncherStore.toggleFavorite(this, packageName);
                renderFavorites();
                Toast.makeText(this, "Favori retiré", Toast.LENGTH_SHORT).show();
                return true;
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(0, 0, dp(10), 0);
            favoritesStrip.addView(button, params);
        }
        favoritesBar.setVisibility(favoritesStrip.getChildCount() == 0 ? View.GONE : View.VISIBLE);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void setupDock() {
        for (int i = 0; i < DOCK_VIEWS.length; i++) {
            final int slot = i;
            ImageButton button = findViewById(DOCK_VIEWS[i]);
            MotionEffects.press(button);

            String packageName = resolveDockPackage(slot);
            applyDockVisual(button, slot, packageName);

            if (packageName != null) {
                button.setOnClickListener(view -> openDockApp(packageName));
            } else if (slot < DOCK_FALLBACKS.length && DOCK_FALLBACKS[slot].resolveActivity(pm) != null) {
                button.setOnClickListener(view -> {
                    Intent intent = new Intent(DOCK_FALLBACKS[slot]);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    safeStart(intent);
                });
            } else {
                button.setClickable(false);
            }
            button.setOnLongClickListener(view -> {
                showDockPicker(slot);
                return true;
            });
        }
    }

    private String defaultDockPackage(int slot) {
        if (slot >= DOCK_PACKAGES.length) return LauncherStore.SETTINGS_SLOT;
        for (String pkg : DOCK_PACKAGES[slot]) {
            if (pm.getLaunchIntentForPackage(pkg) != null) return pkg;
        }
        return null;
    }

    private String resolveDockPackage(int slot) {
        String saved = LauncherStore.dockApp(this, slot);
        if (saved != null
                && (LauncherStore.SETTINGS_SLOT.equals(saved) || pm.getLaunchIntentForPackage(saved) != null)) {
            return saved;
        }
        return defaultDockPackage(slot);
    }

    private void applyDockVisual(ImageButton button, int slot, String packageName) {
        boolean customIcon = true;
        if (LauncherStore.SETTINGS_SLOT.equals(packageName)) {
            button.setImageResource(IconPack.dockIcon(3));
            button.setContentDescription(getString(R.string.settings));
        } else if (packageName == null) {
            button.setImageResource(IconPack.dockIcon(slot));
            button.setContentDescription(getString(IconPack.dockLabel(slot)));
        } else {
            int icon = IconPack.forPackage(packageName);
            customIcon = icon != 0;
            if (customIcon) {
                button.setImageResource(icon);
            } else {
                button.setImageDrawable(appIcon(packageName));
            }
            button.setContentDescription(appLabel(packageName));
        }
        IconStyle.applyDock(button, customIcon);
    }

    private Drawable appIcon(String packageName) {
        try {
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            return info.loadIcon(pm);
        } catch (PackageManager.NameNotFoundException e) {
            return getDrawable(IconPack.dockIcon(0));
        }
    }

    private String appLabel(String packageName) {
        try {
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            return info.loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    private void openDockApp(String packageName) {
        if (LauncherStore.SETTINGS_SLOT.equals(packageName)) {
            startActivity(new Intent(this, SettingsActivity.class));
            overridePendingTransition(R.anim.slide_in_up, R.anim.fade_out);
            return;
        }
        launch(packageName);
    }

    private void showDockPicker(int slot) {
        if (allApps.isEmpty()) loadApps();
        List<String> labels = new ArrayList<>();
        List<String> values = new ArrayList<>();
        labels.add(getString(R.string.dock_default));
        values.add(null);
        labels.add(getString(R.string.settings));
        values.add(LauncherStore.SETTINGS_SLOT);
        for (AppInfo app : allApps) {
            labels.add(app.label);
            values.add(app.packageName);
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dock_picker))
                .setItems(labels.toArray(new CharSequence[0]), (dialog, which) -> {
                    String chosen = values.get(which);
                    if (chosen == null) {
                        LauncherStore.clearDockApp(this, slot);
                    } else {
                        LauncherStore.setDockApp(this, slot, chosen);
                    }
                    setupDock();
                    Toast.makeText(this, "Dock mis à jour", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showAppMenu(AppInfo app) {
        if (app == null) return;
        boolean canUninstall = !isSystemApp(app.packageName);
        boolean favorite = LauncherStore.isFavorite(this, app.packageName);
        List<String> labels = new ArrayList<>();
        labels.add("Ouvrir");
        labels.add("Infos");
        int uninstallIndex = -1;
        if (canUninstall) {
            uninstallIndex = labels.size();
            labels.add("Désinstaller");
        }
        int favoriteIndex = labels.size();
        labels.add(favorite ? "Retirer des favoris" : "Ajouter aux favoris");
        int storeIndex = labels.size();
        labels.add("Play Store");
        final int ui = uninstallIndex;
        final int fi = favoriteIndex;
        final int si = storeIndex;

        new AlertDialog.Builder(this)
                .setTitle(app.label)
                .setItems(labels.toArray(new CharSequence[0]), (dialog, which) -> {
                    if (which == 0) {
                        launch(app.packageName);
                    } else if (which == 1) {
                        safeStart(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + app.packageName)));
                    } else if (which == ui && ui >= 0) {
                        safeStart(new Intent(Intent.ACTION_UNINSTALL_PACKAGE,
                                Uri.parse("package:" + app.packageName)));
                    } else if (which == fi) {
                        LauncherStore.toggleFavorite(this, app.packageName);
                        renderFavorites();
                        Toast.makeText(this, favorite ? "Favori retiré" : "Favori ajouté",
                                Toast.LENGTH_SHORT).show();
                    } else if (which == si) {
                        openStore(app.packageName);
                    }
                })
                .show();
    }

    private boolean isSystemApp(String packageName) {
        try {
            return (pm.getApplicationInfo(packageName, 0).flags & ApplicationInfo.FLAG_SYSTEM) != 0;
        } catch (PackageManager.NameNotFoundException e) {
            return true;
        }
    }

    private void openStore(String packageName) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        } catch (ActivityNotFoundException e) {
            safeStart(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
        }
    }

    private void safeStart(Intent intent) {
        try {
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Action non disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void launch(String packageName) {
        Intent intent = pm.getLaunchIntentForPackage(packageName);
        if (intent == null) return;
        closeDrawer();
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    private void launch(AppInfo app) {
        if (app == null) return;
        launch(app.packageName);
    }

    private void startClock() {
        clockTick = new Runnable() {
            @Override
            public void run() {
                updateClock();
                // On se réveille juste après la minute suivante, pas à intervalles fixes.
                long delay = 60_000L - (System.currentTimeMillis() % 60_000L) + 100L;
                handler.postDelayed(this, delay);
            }
        };
        handler.post(clockTick);
    }

    private void applyClockSettings() {
        heroTime.setVisibility(ThemeStore.timeEnabled(this) ? View.VISIBLE : View.GONE);
        dateText.setVisibility(ThemeStore.dateEnabled(this) ? View.VISIBLE : View.GONE);
        ClockStyle.applyTime(heroTime, ThemeStore.timeStyle(this));
        ClockStyle.applyDate(dateText, ThemeStore.dateStyle(this));
    }

    private void updateClock() {
        Date now = new Date();
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now);
        String date = ClockStyle.formatDate(ThemeStore.dateStyle(this), now);
        if (!time.equals(heroTime.getText().toString())) {
            heroTime.setText(time);
            MotionEffects.fadeText(heroTime);
        }
        if (!date.equals(dateText.getText().toString())) {
            dateText.setText(date);
            MotionEffects.fadeText(dateText);
        }
    }
}
