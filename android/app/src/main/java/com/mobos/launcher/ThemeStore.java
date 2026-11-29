package com.mobos.launcher;

import android.content.Context;
import android.content.SharedPreferences;

final class ThemeStore {
    private static final String PREFS = "mobos_prefs";
    private static final String KEY_WALLPAPER = "wallpaper";
    private static final String KEY_ICON_STYLE = "icon_style";
    private static final String KEY_TIME_ENABLED = "time_enabled";
    private static final String KEY_DATE_ENABLED = "date_enabled";
    private static final String KEY_TIME_STYLE = "time_style";
    private static final String KEY_DATE_STYLE = "date_style";

    private ThemeStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int wallpaper(Context context) {
        return prefs(context).getInt(KEY_WALLPAPER, 0);
    }

    static void setWallpaper(Context context, int value) {
        prefs(context).edit().putInt(KEY_WALLPAPER, value).apply();
    }

    static int wallpaperDrawable(int index) {
        switch (index) {
            case 1:
                return R.drawable.bg_night;
            case 2:
                return R.drawable.bg_dawn;
            default:
                return R.drawable.bg_aurora;
        }
    }

    static int iconStyle(Context context) {
        return prefs(context).getInt(KEY_ICON_STYLE, 0);
    }

    static void setIconStyle(Context context, int value) {
        prefs(context).edit().putInt(KEY_ICON_STYLE, value).apply();
    }

    /** Thème à appliquer avant setContentView pour colorer les icônes vectorielles. */
    static int iconTheme(int style) {
        switch (style) {
            case 1:
                return R.style.MobOSTheme_Nuit;
            case 2:
                return R.style.MobOSTheme_Aube;
            case 3:
                return R.style.MobOSTheme_Menthe;
            case 4:
                return R.style.MobOSTheme_Blanc;
            case 5:
                return R.style.MobOSTheme_Ciel;
            case 6:
                return R.style.MobOSTheme_Flamme;
            default:
                return R.style.MobOSTheme;
        }
    }

    /** Le dégradé est appliqué aux traits de l’icône, pas à une tuile derrière elle. */
    static boolean isGradient(int style) {
        return style == 5 || style == 6;
    }

    static int[] iconGradient(Context context, int style) {
        if (style == 6) {
            return new int[]{context.getColor(R.color.flamme_start), context.getColor(R.color.flamme_end)};
        }
        return new int[]{context.getColor(R.color.ciel_start), context.getColor(R.color.ciel_end)};
    }

    static boolean timeEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TIME_ENABLED, true);
    }

    static void setTimeEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_TIME_ENABLED, value).apply();
    }

    static boolean dateEnabled(Context context) {
        return prefs(context).getBoolean(KEY_DATE_ENABLED, true);
    }

    static void setDateEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_DATE_ENABLED, value).apply();
    }

    static int timeStyle(Context context) {
        return prefs(context).getInt(KEY_TIME_STYLE, 0);
    }

    static void setTimeStyle(Context context, int value) {
        prefs(context).edit().putInt(KEY_TIME_STYLE, value).apply();
    }

    static int dateStyle(Context context) {
        return prefs(context).getInt(KEY_DATE_STYLE, 0);
    }

    static void setDateStyle(Context context, int value) {
        prefs(context).edit().putInt(KEY_DATE_STYLE, value).apply();
    }
}
