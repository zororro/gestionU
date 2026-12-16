package com.example.gestionu;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = () -> {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.ivSplashLogo);
        TextView title = findViewById(R.id.tvSplashTitle);
        TextView tagline = findViewById(R.id.tvSplashTagline);
        TextView academicYear = findViewById(R.id.tvSplashAcademicYear);

        academicYear.setText(getString(R.string.academic_year_label, MainActivity.getAcademicYear()));

        playIntroAnimation(logo, title, tagline, academicYear);
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void playIntroAnimation(View logo, View title, View tagline, View academicYear) {
        DecelerateInterpolator interpolator = new DecelerateInterpolator();

        logo.setAlpha(0f);
        logo.setScaleX(0.82f);
        logo.setScaleY(0.82f);
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(460L)
                .setInterpolator(interpolator)
                .start();

        View[] texts = { title, tagline, academicYear };
        float offset = 24f * getResources().getDisplayMetrics().density;
        for (int i = 0; i < texts.length; i++) {
            View view = texts[i];
            view.setAlpha(0f);
            view.setTranslationY(offset);
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(120L + i * 90L)
                    .setDuration(420L)
                    .setInterpolator(interpolator)
                    .start();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
    }
}
