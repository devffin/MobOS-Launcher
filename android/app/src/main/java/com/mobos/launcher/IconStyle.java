package com.mobos.launcher;

import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/** Applique la palette d’icônes choisie aux vues du launcher. */
final class IconStyle {

    private IconStyle() {
    }

    static void applyGrid(ImageView view, boolean customIcon) {
        view.setBackgroundResource(R.drawable.card_bg);
        applyIcon(view, customIcon);
    }

    /** Le dock et les favoris n’ont pas de fond de carte : seule l’icône est traitée. */
    static void applyDock(ImageView view, boolean customIcon) {
        applyIcon(view, customIcon);
    }

    /**
     * Seules les icônes du pack MobOS suivent la palette. Une icône système
     * conservée (F-Droid, YT Studio, etc.) ne doit jamais être teintée ni
     * recouverte d’un dégradé.
     */
    private static void applyIcon(ImageView view, boolean customIcon) {
        view.setImageTintList(null);
        if (!customIcon) return;
        int style = ThemeStore.iconStyle(view.getContext());
        if (!ThemeStore.isGradient(style)) return;
        Drawable source = view.getDrawable();
        if (source == null) return;
        view.setImageDrawable(new GradientIconDrawable(
                source, ThemeStore.iconGradient(view.getContext(), style)));
    }
}
