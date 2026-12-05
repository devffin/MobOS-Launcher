package com.mobos.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends Activity {

    private static final String KEY_PAGE = "settings_page";
    private static final int PAGE_HOME = 0;
    private static final int PAGE_APPEARANCE = 1;
    private static final int PAGE_LAUNCHER = 2;
    private static final int PAGE_ADVANCED = 3;
    private static final int PAGE_WALLPAPERS = 4;
    private static final int PAGE_ICONS = 5;
    private static final int PAGE_CLOCK = 6;
    private static final int[] PAGES = {
            R.id.pageHome, R.id.pageAppearance, R.id.pageLauncher, R.id.pageAdvanced,
            R.id.pageWallpapers, R.id.pageIcons, R.id.pageClock
    };
    private static final String[] WALLPAPER_NAMES = {"Aurore", "Nuit", "Aube"};
    private static final String[] ICON_NAMES = {
            "Aurore", "Nuit", "Aube", "Menthe", "Blanc monochrome", "Dégradé Ciel", "Dégradé Flamme"
    };
    private static final int[] PREVIEW_ROWS = {
            R.id.previewAurore, R.id.previewNuit, R.id.previewAube, R.id.previewMenthe,
            R.id.previewBlanc, R.id.previewCiel, R.id.previewFlamme
    };
    private static final int[] WALL_ROWS = {
            R.id.wallAurora, R.id.wallNight, R.id.wallDawn
    };
    private static final int[] ICON_ROWS = {
            R.id.iconAurore, R.id.iconNuit, R.id.iconAube, R.id.iconMenthe,
            R.id.iconBlanc, R.id.iconCiel, R.id.iconFlamme
    };
    private static final int[] PREVIEW_ICONS = {
            R.drawable.ic_phone, R.drawable.ic_messages, R.drawable.ic_camera, R.drawable.ic_gallery
    };
    private static final int[] TIME_STYLE_ROWS = {
            R.id.timeStyle0, R.id.timeStyle1, R.id.timeStyle2, R.id.timeStyle3
    };
    private static final int[] TIME_PREVIEWS = {
            R.id.timePreview0, R.id.timePreview1, R.id.timePreview2, R.id.timePreview3
    };
    private static final int[] DATE_STYLE_ROWS = {
            R.id.dateStyle0, R.id.dateStyle1, R.id.dateStyle2
    };
    private static final int[] DATE_PREVIEWS = {
            R.id.datePreview0, R.id.datePreview1, R.id.datePreview2
    };
    private static final int[] BUTTONS = {
            R.id.catAppearance, R.id.catLauncher, R.id.catAdvanced, R.id.backHome,
            R.id.subWallpaper, R.id.subIcons, R.id.subClock,
            R.id.backWallpapers, R.id.backIcons, R.id.backClock,
            R.id.backAppearance, R.id.backLauncher, R.id.backAdvanced,
            R.id.crumbAppearance, R.id.crumbWallpapers, R.id.crumbIcons,
            R.id.crumbClock, R.id.crumbLauncher, R.id.crumbAdvanced,
            R.id.timeStyle0, R.id.timeStyle1, R.id.timeStyle2, R.id.timeStyle3,
            R.id.dateStyle0, R.id.dateStyle1, R.id.dateStyle2,
            R.id.wallAurora, R.id.wallNight, R.id.wallDawn,
            R.id.iconAurore, R.id.iconNuit, R.id.iconAube, R.id.iconMenthe,
            R.id.iconBlanc, R.id.iconCiel, R.id.iconFlamme,
            R.id.setDefault, R.id.replayIntro, R.id.resetDock, R.id.clearFavorites, R.id.about
    };

    private int currentPage = PAGE_HOME;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(ThemeStore.iconTheme(ThemeStore.iconStyle(this)));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        findViewById(R.id.settingsRoot)
                .setBackgroundResource(ThemeStore.wallpaperDrawable(ThemeStore.wallpaper(this)));
        applyCurrentLabels();
        renderPalettePreviews();
        renderClockPreviews();
        for (int id : BUTTONS) MotionEffects.press(findViewById(id));
        setupSearch();
        setupBreadcrumbs();

        findViewById(R.id.catAppearance).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.subWallpaper).setOnClickListener(view -> showPage(PAGE_WALLPAPERS));
        findViewById(R.id.subIcons).setOnClickListener(view -> showPage(PAGE_ICONS));
        findViewById(R.id.subClock).setOnClickListener(view -> showPage(PAGE_CLOCK));
        findViewById(R.id.backWallpapers).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.backIcons).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.backClock).setOnClickListener(view -> showPage(PAGE_APPEARANCE));

        Switch timeToggle = findViewById(R.id.timeToggle);
        Switch dateToggle = findViewById(R.id.dateToggle);
        timeToggle.setChecked(ThemeStore.timeEnabled(this));
        dateToggle.setChecked(ThemeStore.dateEnabled(this));
        timeToggle.setOnCheckedChangeListener((view, checked) -> {
            ThemeStore.setTimeEnabled(this, checked);
            applyCurrentLabels();
        });
        dateToggle.setOnCheckedChangeListener((view, checked) -> {
            ThemeStore.setDateEnabled(this, checked);
            applyCurrentLabels();
        });
        for (int i = 0; i < TIME_STYLE_ROWS.length; i++) {
            final int style = i;
            findViewById(TIME_STYLE_ROWS[i]).setOnClickListener(view -> chooseTimeStyle(style));
        }
        for (int i = 0; i < DATE_STYLE_ROWS.length; i++) {
            final int style = i;
            findViewById(DATE_STYLE_ROWS[i]).setOnClickListener(view -> chooseDateStyle(style));
        }
        findViewById(R.id.catLauncher).setOnClickListener(view -> showPage(PAGE_LAUNCHER));
        findViewById(R.id.catAdvanced).setOnClickListener(view -> showPage(PAGE_ADVANCED));
        findViewById(R.id.backAppearance).setOnClickListener(view -> showPage(PAGE_HOME));
        findViewById(R.id.backLauncher).setOnClickListener(view -> showPage(PAGE_HOME));
        findViewById(R.id.backAdvanced).setOnClickListener(view -> showPage(PAGE_HOME));
        findViewById(R.id.backHome).setOnClickListener(view -> closeWithTransition());

        findViewById(R.id.wallAurora).setOnClickListener(view -> chooseWallpaper(0));
        findViewById(R.id.wallNight).setOnClickListener(view -> chooseWallpaper(1));
        findViewById(R.id.wallDawn).setOnClickListener(view -> chooseWallpaper(2));

        findViewById(R.id.iconAurore).setOnClickListener(view -> chooseIconStyle(0));
        findViewById(R.id.iconNuit).setOnClickListener(view -> chooseIconStyle(1));
        findViewById(R.id.iconAube).setOnClickListener(view -> chooseIconStyle(2));
        findViewById(R.id.iconMenthe).setOnClickListener(view -> chooseIconStyle(3));
        findViewById(R.id.iconBlanc).setOnClickListener(view -> chooseIconStyle(4));
        findViewById(R.id.iconCiel).setOnClickListener(view -> chooseIconStyle(5));
        findViewById(R.id.iconFlamme).setOnClickListener(view -> chooseIconStyle(6));

        findViewById(R.id.setDefault).setOnClickListener(view -> openDefaultLauncherSettings());
        findViewById(R.id.replayIntro).setOnClickListener(view -> confirm(
                "Rejouer l’animation ?",
                "L’animation de démarrage va être rejouée immédiatement.",
                "Rejouer",
                () -> {
                    startActivity(new Intent(this, SplashActivity.class));
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    finish();
                }));
        findViewById(R.id.resetDock).setOnClickListener(view -> confirm(
                "Réinitialiser le dock ?",
                "Les quatre emplacements reviendront à Téléphone, Messages, Appareil photo et Réglages MobOS.",
                "Réinitialiser",
                () -> {
                    LauncherStore.resetDock(this);
                    Toast.makeText(this, "Dock réinitialisé", Toast.LENGTH_SHORT).show();
                }));
        findViewById(R.id.clearFavorites).setOnClickListener(view -> confirm(
                "Effacer les favoris ?",
                "Toutes les applications épinglées dans le tiroir seront retirées.",
                "Effacer",
                () -> {
                    LauncherStore.clearFavorites(this);
                    Toast.makeText(this, "Favoris effacés", Toast.LENGTH_SHORT).show();
                }));
        findViewById(R.id.about).setOnClickListener(view -> showAbout());

        if (savedInstanceState != null) {
            showPage(savedInstanceState.getInt(KEY_PAGE, PAGE_HOME));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(KEY_PAGE, currentPage);
        super.onSaveInstanceState(outState);
    }

    private void showPage(int page) {
        if (page < 0 || page >= PAGES.length) page = PAGE_HOME;
        View incoming = findViewById(PAGES[page]);
        if (page == currentPage && incoming.getVisibility() == View.VISIBLE) return;
        for (int i = 0; i < PAGES.length; i++) {
            View view = findViewById(PAGES[i]);
            view.animate().cancel();
            view.setVisibility(i == page ? View.VISIBLE : View.GONE);
            view.setAlpha(i == page ? 0f : 1f);
            view.setTranslationX(i == page ? 24f : 0f);
        }
        // Une page rouverte ne doit pas conserver le défilement de la visite
        // précédente : le fil d’Ariane et le bouton Retour restent visibles.
        if (incoming instanceof ScrollView) ((ScrollView) incoming).scrollTo(0, 0);
        currentPage = page;
        incoming.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(180)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void setupSearch() {
        EditText search = findViewById(R.id.settingsSearch);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable value) {
                renderSearchResults(value == null ? "" : value.toString());
            }
        });
        search.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard(view);
                return true;
            }
            return false;
        });
    }

    private void setupBreadcrumbs() {
        findViewById(R.id.crumbAppearance).setOnClickListener(view -> showPage(PAGE_HOME));
        findViewById(R.id.crumbWallpapers).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.crumbIcons).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.crumbClock).setOnClickListener(view -> showPage(PAGE_APPEARANCE));
        findViewById(R.id.crumbLauncher).setOnClickListener(view -> showPage(PAGE_HOME));
        findViewById(R.id.crumbAdvanced).setOnClickListener(view -> showPage(PAGE_HOME));
    }

    /** La recherche ramène à la page qui contient le réglage, puis le met en évidence. */
    private void renderSearchResults(String query) {
        LinearLayout results = findViewById(R.id.searchResults);
        results.removeAllViews();
        String needle = fold(query);
        if (needle.isEmpty()) {
            results.setVisibility(View.GONE);
            findViewById(R.id.categoryList).setVisibility(View.VISIBLE);
            return;
        }

        List<SettingEntry> matches = new ArrayList<>();
        for (SettingEntry entry : settings()) {
            if (score(entry, needle) > 0) matches.add(entry);
        }
        // Les réglages dont le titre correspond passent avant ceux qui ne
        // correspondent que par leur chemin ou leurs mots-clés.
        matches.sort((left, right) -> Integer.compare(
                score(right, needle), score(left, needle)));
        findViewById(R.id.categoryList).setVisibility(View.GONE);

        int limit = Math.min(matches.size(), 10);
        if (limit == 0) {
            TextView empty = new TextView(this);
            empty.setText("Aucun réglage pour « " + query.trim() + " »");
            empty.setTextColor(getColor(R.color.muted));
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(dp(12), dp(12), dp(12), dp(12));
            results.addView(empty);
            results.setVisibility(View.VISIBLE);
            return;
        }

        for (int i = 0; i < limit; i++) {
            LinearLayout row = makeResultRow(matches.get(i), i == limit - 1);
            results.addView(row);
        }
        results.setVisibility(View.VISIBLE);
    }

    private LinearLayout makeResultRow(SettingEntry entry, boolean last) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackgroundResource(R.drawable.row_bg);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(entry.title + ", " + entry.path);
        int padding = dp(12);
        row.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText(entry.title);
        title.setTextColor(getColor(R.color.accent));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        row.addView(title);

        TextView path = new TextView(this);
        path.setText(entry.path);
        path.setTextColor(getColor(R.color.muted));
        path.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        row.addView(path);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = last ? 0 : dp(6);
        row.setLayoutParams(params);
        row.setOnClickListener(view -> openSearchResult(entry));
        MotionEffects.press(row);
        return row;
    }

    private void openSearchResult(SettingEntry entry) {
        EditText search = findViewById(R.id.settingsSearch);
        search.setText("");
        search.clearFocus();
        hideKeyboard(search);
        showPage(entry.page);
        if (entry.targetId != 0) revealTarget(entry.page, entry.targetId);
    }

    /** Fait défiler la page jusqu’au réglage trouvé et l’entoure brièvement. */
    private void revealTarget(int page, int targetId) {
        ScrollView scroll = findViewById(PAGES[page]);
        scroll.post(() -> {
            View target = findViewById(targetId);
            if (target == null) return;
            int y = 0;
            View node = target;
            while (node != null && node != scroll) {
                y += node.getTop();
                Object parent = node.getParent();
                if (!(parent instanceof View)) break;
                node = (View) parent;
            }
            scroll.smoothScrollTo(0, Math.max(0, y - dp(96)));
            if (target instanceof Switch) return;
            Drawable original = target.getBackground();
            target.setBackgroundResource(R.drawable.row_search_bg);
            handler.postDelayed(() -> {
                if (target.isAttachedToWindow()) target.setBackground(original);
            }, 2200);
        });
    }

    private void hideKeyboard(View view) {
        InputMethodManager input = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (input != null) input.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    /** « palettes » trouve aussi « palette », sans se soucier des accents ni de la casse. */
    private static String fold(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    private static int score(SettingEntry entry, String needle) {
        String title = fold(entry.title);
        String path = fold(entry.path);
        String terms = fold(entry.terms);
        int value = 0;
        if (title.equals(needle)) {
            value += 100;
        } else if (title.startsWith(needle)) {
            value += 60;
        } else if (title.contains(needle)) {
            value += 40;
        }
        if (path.contains(needle)) value += 12;
        if (terms.contains(needle)) value += 6;
        return value;
    }

    private List<SettingEntry> settings() {
        String appearance = "Réglages › Apparence";
        String wallpapers = appearance + " › Fond d’écran";
        String icons = appearance + " › Icônes";
        String clock = appearance + " › Heure et date";
        String launcher = "Réglages › Lanceur";
        String advanced = "Réglages › Avancé";
        List<SettingEntry> entries = new ArrayList<>();
        entries.add(new SettingEntry("Apparence", appearance,
                "fond icônes palette heure date couleur", PAGE_APPEARANCE, R.id.subWallpaper));
        entries.add(new SettingEntry("Fond d’écran", wallpapers,
                "wallpaper fond écran", PAGE_WALLPAPERS, R.id.wallAurora));
        entries.add(new SettingEntry("Fond Aurore", wallpapers,
                "fond aurore", PAGE_WALLPAPERS, R.id.wallAurora));
        entries.add(new SettingEntry("Fond Nuit", wallpapers,
                "fond nuit sombre", PAGE_WALLPAPERS, R.id.wallNight));
        entries.add(new SettingEntry("Fond Aube", wallpapers,
                "fond aube", PAGE_WALLPAPERS, R.id.wallDawn));
        entries.add(new SettingEntry("Icônes", icons,
                "palette icônes couleur", PAGE_ICONS, R.id.iconAurore));
        entries.add(new SettingEntry("Palette Aurore", icons,
                "icônes aurore", PAGE_ICONS, R.id.iconAurore));
        entries.add(new SettingEntry("Palette Nuit", icons,
                "icônes nuit", PAGE_ICONS, R.id.iconNuit));
        entries.add(new SettingEntry("Palette Aube", icons,
                "icônes aube", PAGE_ICONS, R.id.iconAube));
        entries.add(new SettingEntry("Palette Menthe", icons,
                "icônes menthe", PAGE_ICONS, R.id.iconMenthe));
        entries.add(new SettingEntry("Blanc monochrome", icons,
                "icônes blanc mono", PAGE_ICONS, R.id.iconBlanc));
        entries.add(new SettingEntry("Dégradé Ciel", icons,
                "icônes dégradé ciel bleu", PAGE_ICONS, R.id.iconCiel));
        entries.add(new SettingEntry("Dégradé Flamme", icons,
                "icônes dégradé flamme orange", PAGE_ICONS, R.id.iconFlamme));
        entries.add(new SettingEntry("Heure et date", clock,
                "horloge date accueil", PAGE_CLOCK, R.id.timeToggle));
        entries.add(new SettingEntry("Afficher l’heure", clock,
                "heure on off horloge", PAGE_CLOCK, R.id.timeToggle));
        entries.add(new SettingEntry("Style de l’heure", clock,
                "heure grand fin gras compact", PAGE_CLOCK, R.id.timeStyle0));
        entries.add(new SettingEntry("Afficher la date", clock,
                "date on off", PAGE_CLOCK, R.id.dateToggle));
        entries.add(new SettingEntry("Style de la date", clock,
                "date longue courte accent 28/11", PAGE_CLOCK, R.id.dateStyle0));
        entries.add(new SettingEntry("Lanceur", launcher,
                "démarrage par défaut", PAGE_LAUNCHER, R.id.setDefault));
        entries.add(new SettingEntry("Application par défaut", launcher,
                "launcher default par défaut accueil", PAGE_LAUNCHER, R.id.setDefault));
        entries.add(new SettingEntry("Rejouer l’animation", launcher,
                "splash démarrage animation", PAGE_LAUNCHER, R.id.replayIntro));
        entries.add(new SettingEntry("Avancé", advanced,
                "reset dock favoris informations", PAGE_ADVANCED, R.id.resetDock));
        entries.add(new SettingEntry("Réinitialiser le dock", advanced,
                "dock reset réinitialiser", PAGE_ADVANCED, R.id.resetDock));
        entries.add(new SettingEntry("Effacer les favoris", advanced,
                "favoris effacer nettoyer", PAGE_ADVANCED, R.id.clearFavorites));
        entries.add(new SettingEntry("À propos", advanced,
                "version info mobos", PAGE_ADVANCED, R.id.about));
        return entries;
    }

    private static final class SettingEntry {
        final String title;
        final String path;
        final String terms;
        final int page;
        final int targetId;

        SettingEntry(String title, String path, String terms, int page, int targetId) {
            this.title = title;
            this.path = path;
            this.terms = terms;
            this.page = page;
            this.targetId = targetId;
        }
    }

    /** Aperçu fidèle : les vectoriels sont gonflés avec le thème de chaque palette. */
    private void renderPalettePreviews() {
        int size = dp(26);
        int gap = dp(8);
        for (int style = 0; style < ICON_NAMES.length; style++) {
            LinearLayout strip = findViewById(PREVIEW_ROWS[style]);
            strip.removeAllViews();
            ContextThemeWrapper themed = new ContextThemeWrapper(this, ThemeStore.iconTheme(style));
            boolean gradient = ThemeStore.isGradient(style);
            for (int i = 0; i < PREVIEW_ICONS.length; i++) {
                ImageView image = new ImageView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                if (i < PREVIEW_ICONS.length - 1) params.setMargins(0, 0, gap, 0);
                Drawable source = themed.getDrawable(PREVIEW_ICONS[i]);
                if (gradient) {
                    image.setImageDrawable(new GradientIconDrawable(
                            source, ThemeStore.iconGradient(this, style)));
                } else {
                    image.setImageDrawable(source);
                }
                strip.addView(image, params);
            }
        }
    }

    /** Aperçus à taille réelle : ils utilisent le même ClockStyle que l’accueil. */
    private void renderClockPreviews() {
        Date now = new Date();
        for (int i = 0; i < TIME_PREVIEWS.length; i++) {
            TextView preview = findViewById(TIME_PREVIEWS[i]);
            preview.setText("09:41");
            ClockStyle.applyTime(preview, i);
        }
        for (int i = 0; i < DATE_PREVIEWS.length; i++) {
            TextView preview = findViewById(DATE_PREVIEWS[i]);
            preview.setText(ClockStyle.formatDate(i, now));
            ClockStyle.applyDate(preview, i);
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void applyCurrentLabels() {
        int wallpaper = ClockStyle.clamp(ThemeStore.wallpaper(this), WALLPAPER_NAMES.length);
        int icons = ClockStyle.clamp(ThemeStore.iconStyle(this), ICON_NAMES.length);
        String wallpaperName = WALLPAPER_NAMES[wallpaper];
        String iconName = ICON_NAMES[icons];
        ((TextView) findViewById(R.id.wallpaperCurrent)).setText("Fond actuel : " + wallpaperName);
        ((TextView) findViewById(R.id.iconsCurrent)).setText("Palette actuelle : " + iconName);
        ((TextView) findViewById(R.id.catAppearanceSub)).setText(wallpaperName + " · " + iconName);
        ((TextView) findViewById(R.id.subWallpaperCurrent)).setText("Actuel : " + wallpaperName);
        ((TextView) findViewById(R.id.subIconsCurrent)).setText("Actuel : " + iconName);
        int time = ClockStyle.clamp(ThemeStore.timeStyle(this), ClockStyle.TIME_NAMES.length);
        int date = ClockStyle.clamp(ThemeStore.dateStyle(this), ClockStyle.DATE_NAMES.length);
        String timeLabel = ThemeStore.timeEnabled(this) ? ClockStyle.TIME_NAMES[time] : "Heure off";
        String dateLabel = ThemeStore.dateEnabled(this) ? ClockStyle.DATE_NAMES[date] : "Date off";
        ((TextView) findViewById(R.id.subClockCurrent)).setText(timeLabel + " · " + dateLabel);

        markSelected(WALL_ROWS, wallpaper);
        markSelected(ICON_ROWS, icons);
        markSelected(TIME_STYLE_ROWS, time);
        markSelected(DATE_STYLE_ROWS, date);
    }

    /** Entoure la valeur active pour éviter de deviner l’option choisie. */
    private void markSelected(int[] rows, int selected) {
        for (int i = 0; i < rows.length; i++) {
            findViewById(rows[i]).setBackgroundResource(
                    i == selected ? R.drawable.row_selected_bg : R.drawable.row_bg);
        }
    }

    private void confirm(String title, String message, String action, Runnable task) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Annuler", null)
                .setPositiveButton(action, (unused, which) -> task.run())
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getColor(R.color.danger));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getColor(R.color.muted));
    }

    private void chooseWallpaper(int value) {
        ThemeStore.setWallpaper(this, value);
        findViewById(R.id.settingsRoot)
                .setBackgroundResource(ThemeStore.wallpaperDrawable(value));
        applyCurrentLabels();
        Toast.makeText(this, "Fond d’écran appliqué", Toast.LENGTH_SHORT).show();
    }

    private void chooseIconStyle(int value) {
        ThemeStore.setIconStyle(this, value);
        applyCurrentLabels();
        Toast.makeText(this, "Icônes · " + ICON_NAMES[Math.max(0, Math.min(value, 6))],
                Toast.LENGTH_SHORT).show();
        recreate();
    }

    private void chooseTimeStyle(int style) {
        ThemeStore.setTimeStyle(this, style);
        applyCurrentLabels();
        Toast.makeText(this, "Heure · " + ClockStyle.TIME_NAMES[ClockStyle.clamp(style, 4)],
                Toast.LENGTH_SHORT).show();
    }

    private void chooseDateStyle(int style) {
        ThemeStore.setDateStyle(this, style);
        applyCurrentLabels();
        Toast.makeText(this, "Date · " + ClockStyle.DATE_NAMES[ClockStyle.clamp(style, 3)],
                Toast.LENGTH_SHORT).show();
    }

    private void closeWithTransition() {
        finish();
        overridePendingTransition(R.anim.fade_in, R.anim.slide_out_down);
    }

    @Override
    public void onBackPressed() {
        if (currentPage == PAGE_WALLPAPERS || currentPage == PAGE_ICONS || currentPage == PAGE_CLOCK) {
            showPage(PAGE_APPEARANCE);
        } else if (currentPage != PAGE_HOME) {
            showPage(PAGE_HOME);
        } else {
            closeWithTransition();
        }
    }

    private void openDefaultLauncherSettings() {
        Intent intent = new Intent(Settings.ACTION_HOME_SETTINGS);
        if (intent.resolveActivity(getPackageManager()) == null) {
            intent = new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
        }
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Ouvre les paramètres système pour choisir MobOS", Toast.LENGTH_LONG).show();
        }
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle("MobOS 1.0-alpha.3")
                .setMessage("MobOS est un lanceur Android : écran d’accueil simple avec un dock. Glisse vers le haut pour afficher toutes les applications.\n\n"
                        + "Sans root ni ROM, il ne peut pas modifier l’écran verrouillé, la barre d’état ni l’animation de démarrage du téléphone.")
                .setPositiveButton("Compris", null)
                .show();
    }
}
