package com.mobos.launcher;

import java.util.Locale;

/**
 * Pack d’icônes local à MobOS. Il n’est pas enregistré comme pack système :
 * seules les vues du launcher l’utilisent. Les couleurs sont centralisées dans
 * colors.xml pour permettre une refonte rapide.
 */
final class IconPack {

    private static final int[] DOCK_ICONS = {
            R.drawable.ic_phone,
            R.drawable.ic_messages,
            R.drawable.ic_camera,
            R.drawable.ic_settings
    };

    private static final int[] DOCK_LABELS = {
            R.string.dock_phone,
            R.string.dock_messages,
            R.string.dock_camera,
            R.string.settings
    };

    /**
     * Correspondances par morceau de nom de paquet, dans l’ordre de priorité.
     * Une application non reconnue garde son icône système.
     */
    private static final String[] PACKAGE_TOKENS = {
            "mobos",
            "dialer", "phone",
            "messag", "mms",
            "camera",
            "gallery",
            "photos",
            "calculator",
            "calendar",
            "clock",
            "contacts",
            "notes",
            "myfiles",
            "voicenote", "recorder",
            "chrome", "browser",
            "youtube",
            "vending",
            "settings"
    };

    private static final int[] PACKAGE_ICONS = {
            R.drawable.ic_mobos,
            R.drawable.ic_phone, R.drawable.ic_phone,
            R.drawable.ic_messages, R.drawable.ic_messages,
            R.drawable.ic_camera,
            R.drawable.ic_gallery,
            R.drawable.ic_photos,
            R.drawable.ic_calculator,
            R.drawable.ic_calendar,
            R.drawable.ic_clock,
            R.drawable.ic_contacts,
            R.drawable.ic_notes,
            R.drawable.ic_files,
            R.drawable.ic_voice, R.drawable.ic_voice,
            R.drawable.ic_browser, R.drawable.ic_browser,
            R.drawable.ic_youtube,
            R.drawable.ic_play,
            R.drawable.ic_settings
    };

    private IconPack() {
    }

    static int dockIcon(int slot) {
        if (slot < 0 || slot >= DOCK_ICONS.length) return R.drawable.ic_mobos;
        return DOCK_ICONS[slot];
    }

    static int dockLabel(int slot) {
        if (slot < 0 || slot >= DOCK_LABELS.length) return R.string.app_name;
        return DOCK_LABELS[slot];
    }

    /** Renvoie 0 quand l’application n’a pas d’icône dans le pack MobOS. */
    static int forPackage(String packageName) {
        if (packageName == null) return 0;
        String pkg = packageName.toLowerCase(Locale.ROOT);
        // YT Studio garde son icône système : le token générique "youtube" ne doit pas la capter.
        if (pkg.contains("youtube.creator")) return 0;
        // F-Droid garde aussi son icône système.
        if (pkg.contains("fdroid")) return 0;
        for (int i = 0; i < PACKAGE_TOKENS.length; i++) {
            if (pkg.contains(PACKAGE_TOKENS[i])) return PACKAGE_ICONS[i];
        }
        return 0;
    }
}
