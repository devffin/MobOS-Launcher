package com.mobos.launcher;

import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/** Petites animations partagées par les vues du launcher. */
final class MotionEffects {

    private MotionEffects() {
    }

    /** Retour tactile sur une vue cliquable, sans absorber le clic. */
    static void press(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().cancel();
                    v.animate().scaleX(0.88f).scaleY(0.88f)
                            .setDuration(90)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().cancel();
                    v.animate().scaleX(1f).scaleY(1f)
                            .setDuration(260)
                            .setInterpolator(new OvershootInterpolator(1.6f))
                            .start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /** Apparition décalée vers le haut, utilisée pour le splash et la grille. */
    static void reveal(View view, long delay, float offsetY) {
        view.setAlpha(0f);
        view.setTranslationY(offsetY);
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(delay)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator(1.2f))
                .start();
    }

    /** Fondu bref lors d’un changement de texte, par exemple l’horloge. */
    static void fadeText(View view) {
        view.animate().cancel();
        view.setAlpha(0.45f);
        view.animate().alpha(1f).setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}
