package com.example.gestionu;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_TOTAL_MS = 2500L;
    private static final long LOGO_ANIM_MS = 600L;
    private static final long TITLE_DELAY_MS = 480L;
    private static final long TITLE_ANIM_MS = 400L;
    private static final long FLOAT_DELAY_MS = 950L;
    private static final long FLOAT_ANIM_MS = 550L;
    private static final long WAVE_REVEAL_MS = 700L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private WaveBackgroundView waveBackground;
    private LinearLayout brandContainer;
    private ImageView logoView;
    private TextView titleView;
    private View progressView;

    private final Runnable revealRunnable = this::startWaveReveal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        waveBackground = findViewById(R.id.waveBackground);
        brandContainer = findViewById(R.id.splashBrandContainer);
        logoView = findViewById(R.id.ivSplashLogo);
        titleView = findViewById(R.id.tvSplashTitle);
        progressView = findViewById(R.id.splashProgress);

        if (!ValueAnimator.areAnimatorsEnabled()) {
            waveBackground.setRevealImmediate(true);
            moveBrandToTopLeft(false);
            return;
        }

        playSplashSequence();
        handler.postDelayed(revealRunnable, SPLASH_TOTAL_MS);
    }

    private void playSplashSequence() {
        float density = getResources().getDisplayMetrics().density;

        // 1. Logo apparaît petit, légèrement tourné, puis grandit avec Overshoot
        logoView.setAlpha(0f);
        logoView.setScaleX(0.28f);
        logoView.setScaleY(0.28f);
        logoView.setRotation(-18f);
        logoView.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotation(0f)
                .setDuration(LOGO_ANIM_MS)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();

        // 2. Texte "gestionU" glisse et apparaît à droite du logo (~400 ms)
        titleView.setAlpha(0f);
        titleView.setTranslationX(-24f * density);
        titleView.animate()
                .alpha(1f)
                .translationX(0f)
                .setStartDelay(TITLE_DELAY_MS)
                .setDuration(TITLE_ANIM_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();

        // 3. Le groupe logo+texte monte doucement
        brandContainer.setTranslationY(14f * density);
        brandContainer.animate()
                .translationY(-32f * density)
                .setStartDelay(FLOAT_DELAY_MS)
                .setDuration(FLOAT_ANIM_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();

        progressView.animate()
                .alpha(0.75f)
                .setStartDelay(700L)
                .setDuration(300L)
                .start();
    }

    private void startWaveReveal() {
        progressView.animate().alpha(0f).setDuration(200L).start();
        waveBackground.animateReveal(WAVE_REVEAL_MS, null);
        moveBrandToTopLeft(true);
    }

    private void moveBrandToTopLeft(boolean animate) {
        brandContainer.post(() -> {
            float density = getResources().getDisplayMetrics().density;
            float targetScale = 0.62f;
            float marginLeft = 20f * density;
            float marginTop = 28f * density;

            // Position actuelle (sans translation) au centre du conteneur
            float centerX = brandContainer.getLeft();
            float centerY = brandContainer.getTop();
            float scaledOffsetX = brandContainer.getWidth() * (1f - targetScale) / 2f;
            float scaledOffsetY = brandContainer.getHeight() * (1f - targetScale) / 2f;

            float tx = marginLeft - centerX - scaledOffsetX;
            float ty = marginTop - centerY - scaledOffsetY;

            if (!animate) {
                brandContainer.setScaleX(targetScale);
                brandContainer.setScaleY(targetScale);
                brandContainer.setTranslationX(tx);
                brandContainer.setTranslationY(ty);
                return;
            }
            brandContainer.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .translationX(tx)
                    .translationY(ty)
                    .setDuration(WAVE_REVEAL_MS)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waveBackground != null) {
            waveBackground.resumeAnimations();
        }
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(revealRunnable);
        if (waveBackground != null) {
            waveBackground.pauseAnimations();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (waveBackground != null) {
            waveBackground.cancelAllAnimations();
        }
        brandContainer.animate().cancel();
        logoView.animate().cancel();
        titleView.animate().cancel();
        progressView.animate().cancel();
        super.onDestroy();
    }
}
