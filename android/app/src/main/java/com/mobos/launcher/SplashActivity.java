package com.mobos.launcher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

public class SplashActivity extends Activity {

    private ValueAnimator introAnimator;

    private static final String[] STEPS = {
            "Démarrage en cours…",
            "Noyau · initialisé",
            "Sécurité · vérifiée",
            "Réseau · connecté",
            "Interface · prête"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View mark = findViewById(R.id.splashMark);
        View brand = findViewById(R.id.splashBrand);
        View version = findViewById(R.id.splashVersion);
        View footer = findViewById(R.id.splashFooter);
        ProgressBar progress = findViewById(R.id.splashProgress);
        TextView status = findViewById(R.id.splashStatus);

        MotionEffects.reveal(mark, 0L, 14f);
        MotionEffects.reveal(brand, 180L, 10f);
        MotionEffects.reveal(version, 280L, 8f);
        MotionEffects.reveal(footer, 420L, 22f);

        int[] lastStep = {-1};
        introAnimator = ValueAnimator.ofInt(0, 100);
        introAnimator.setDuration(2400);
        introAnimator.addUpdateListener(animation -> {
            int value = (Integer) animation.getAnimatedValue();
            progress.setProgress(value);
            int step = Math.min(STEPS.length - 1, value / 20);
            if (step != lastStep[0]) {
                lastStep[0] = step;
                status.setText(STEPS[step]);
                MotionEffects.fadeText(status);
            }
        });
        introAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (isFinishing() || isDestroyed()) return;
                View root = findViewById(R.id.splashRoot);
                root.animate().alpha(0f).setDuration(280).withEndAction(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Intent home = new Intent(SplashActivity.this, HomeActivity.class);
                    home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(home);
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    finish();
                }).start();
            }
        });
        introAnimator.start();
    }

    @Override
    protected void onDestroy() {
        if (introAnimator != null) {
            introAnimator.removeAllListeners();
            introAnimator.cancel();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // L’écran de démarrage n’est pas interruptible.
    }
}
