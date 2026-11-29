package com.mobos.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Préférences fonctionnelles du launcher : dock et favoris. */
final class LauncherStore {

    static final String SETTINGS_SLOT = "mobos.settings";

    private static final String PREFS = "mobos_prefs";
    private static final String KEY_DOCK = "dock_slot_";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_FAVORITES_ORDER = "favorites_order";
    private static final String SEPARATOR = "|";

    private LauncherStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String dockApp(Context context, int slot) {
        return prefs(context).getString(KEY_DOCK + slot, null);
    }

    static void setDockApp(Context context, int slot, String packageName) {
        prefs(context).edit().putString(KEY_DOCK + slot, packageName).apply();
    }

    static void clearDockApp(Context context, int slot) {
        prefs(context).edit().remove(KEY_DOCK + slot).apply();
    }

    static void resetDock(Context context) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (int i = 0; i < 4; i++) {
            editor.remove(KEY_DOCK + i);
        }
        editor.apply();
    }

    static boolean isFavorite(Context context, String packageName) {
        return favorites(context).contains(packageName);
    }

    static void toggleFavorite(Context context, String packageName) {
        List<String> current = favorites(context);
        if (current.contains(packageName)) {
            current.remove(packageName);
        } else {
            current.add(packageName);
        }
        prefs(context).edit()
                .putString(KEY_FAVORITES_ORDER, join(current))
                .remove(KEY_FAVORITES)
                .apply();
    }

    static void clearFavorites(Context context) {
        prefs(context).edit()
                .remove(KEY_FAVORITES)
                .remove(KEY_FAVORITES_ORDER)
                .apply();
    }

    /** Ordre d’épinglage conservé : un Set n’offre aucune garantie d’affichage. */
    static List<String> favorites(Context context) {
        SharedPreferences prefs = prefs(context);
        String ordered = prefs.getString(KEY_FAVORITES_ORDER, null);
        if (ordered != null) return parse(ordered);

        Set<String> legacy = prefs.getStringSet(KEY_FAVORITES, Collections.emptySet());
        List<String> migrated = new ArrayList<>(legacy);
        Collections.sort(migrated);
        prefs.edit()
                .putString(KEY_FAVORITES_ORDER, join(migrated))
                .remove(KEY_FAVORITES)
                .apply();
        return migrated;
    }

    private static List<String> parse(String value) {
        List<String> result = new ArrayList<>();
        if (value == null || value.isEmpty()) return result;
        for (String part : value.split("\\" + SEPARATOR, -1)) {
            if (!part.isEmpty()) result.add(part);
        }
        return result;
    }

    private static String join(List<String> values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (builder.length() > 0) builder.append(SEPARATOR);
            builder.append(value);
        }
        return builder.toString();
    }
}
