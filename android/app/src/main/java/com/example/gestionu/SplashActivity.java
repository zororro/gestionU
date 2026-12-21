package com.example.gestionu;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_TOTAL_MS = 2500L;
    private static final long LOGO_ANIM_MS = 600L;
    private static final long TITLE_DELAY_MS = 480L;
    private static final long TITLE_ANIM_MS = 400L;
    private static final long FLOAT_DELAY_MS = 950L;
    private static final long FLOAT_ANIM_MS = 550L;
    private static final long WAVE_REVEAL_MS = 700L;
    private static final long CARD_ENTER_MS = 500L;
    private static final long STAGGER_MS = 60L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private WaveBackgroundView waveBackground;
    private LinearLayout brandContainer;
    private ImageView logoView;
    private TextView titleView;
    private View progressView;

    private ScrollView authScroll;
    private LinearLayout authHeader;
    private TextView tvAuthTitle;
    private TextView tvAuthSubtitle;
    private CurvedCardLayout authCard;
    private View emailContainer;
    private View passwordContainer;
    private EditText etEmail;
    private EditText etPassword;
    private ImageButton btnTogglePassword;
    private MaterialButton btnSubmit;
    private TextView btnToggleMode;

    private boolean passwordVisible = false;
    private boolean revealed = false;

    private final Runnable revealRunnable = this::startWaveReveal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        bindViews();
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        if (!ValueAnimator.areAnimatorsEnabled()) {
            showLoginFinalStateImmediate();
            return;
        }

        playSplashSequence();
        handler.postDelayed(revealRunnable, SPLASH_TOTAL_MS);
    }

    private void bindViews() {
        waveBackground = findViewById(R.id.waveBackground);
        brandContainer = findViewById(R.id.splashBrandContainer);
        logoView = findViewById(R.id.ivSplashLogo);
        titleView = findViewById(R.id.tvSplashTitle);
        progressView = findViewById(R.id.splashProgress);

        authScroll = findViewById(R.id.authScroll);
        authHeader = findViewById(R.id.authHeaderContainer);
        tvAuthTitle = findViewById(R.id.tvAuthTitle);
        tvAuthSubtitle = findViewById(R.id.tvAuthSubtitle);
        authCard = findViewById(R.id.authCard);
        emailContainer = findViewById(R.id.emailFieldContainer);
        passwordContainer = findViewById(R.id.passwordFieldContainer);
        etEmail = findViewById(R.id.etAuthEmail);
        etPassword = findViewById(R.id.etAuthPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnSubmit = findViewById(R.id.btnAuthSubmit);
        btnToggleMode = findViewById(R.id.btnToggleMode);
    }

    private void playSplashSequence() {
        float density = getResources().getDisplayMetrics().density;

        // 1. Logo apparaît petit, tournant légèrement, avec Overshoot (~600 ms)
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
        if (revealed) {
            return;
        }
        revealed = true;
        progressView.animate().alpha(0f).setDuration(180L).start();
        waveBackground.animateReveal(WAVE_REVEAL_MS, null);
        moveBrandToTopLeft(true);
        animateLoginCardEntrance();
    }

    private void showLoginFinalStateImmediate() {
        revealed = true;
        progressView.setAlpha(0f);
        waveBackground.setRevealImmediate(true);
        moveBrandToTopLeft(false);
        authScroll.setVisibility(View.VISIBLE);
        authHeader.setAlpha(1f);
        authHeader.setTranslationY(0f);
        authCard.setTranslationY(0f);
        View[] items = { emailContainer, passwordContainer, btnSubmit, btnToggleMode };
        for (View item : items) {
            item.setAlpha(1f);
            item.setTranslationY(0f);
        }
    }

    private void animateLoginCardEntrance() {
        float density = getResources().getDisplayMetrics().density;
        FastOutSlowInInterpolator fastOutSlowIn = new FastOutSlowInInterpolator();

        authScroll.setVisibility(View.VISIBLE);

        // Titre & sous-titre en fondu + glissement vers le haut
        tvAuthTitle.setAlpha(0f);
        tvAuthTitle.setTranslationY(22f * density);
        tvAuthTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(220L)
                .setDuration(420L)
                .setInterpolator(fastOutSlowIn)
                .start();

        tvAuthSubtitle.setAlpha(0f);
        tvAuthSubtitle.setTranslationY(22f * density);
        tvAuthSubtitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(280L)
                .setDuration(420L)
                .setInterpolator(fastOutSlowIn)
                .start();

        // Carte crème monte du bas (~500 ms, décélération)
        float cardOffset = 420f * density;
        authCard.setTranslationY(cardOffset);
        authCard.setAlpha(0.95f);
        authCard.animate()
                .translationY(0f)
                .alpha(1f)
                .setStartDelay(180L)
                .setDuration(CARD_ENTER_MS)
                .setInterpolator(fastOutSlowIn)
                .start();

        // Éléments de la carte en décalé (60 ms)
        View[] items = { emailContainer, passwordContainer, btnSubmit, btnToggleMode };
        for (int i = 0; i < items.length; i++) {
            View item = items[i];
            item.setAlpha(0f);
            item.setTranslationY(20f * density);
            item.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(320L + i * STAGGER_MS)
                    .setDuration(360L)
                    .setInterpolator(fastOutSlowIn)
                    .start();
        }
    }

    private void moveBrandToTopLeft(boolean animate) {
        brandContainer.post(() -> {
            float density = getResources().getDisplayMetrics().density;
            float targetScale = 0.62f;
            float marginLeft = 20f * density;
            float marginTop = 28f * density;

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

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        int selection = etPassword.getSelectionEnd();
        if (passwordVisible) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_eye_open);
        }
        etPassword.setSelection(Math.max(0, selection));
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
        View[] animatedViews = {
                brandContainer, logoView, titleView, progressView,
                tvAuthTitle, tvAuthSubtitle, authCard,
                emailContainer, passwordContainer, btnSubmit, btnToggleMode
        };
        for (View view : animatedViews) {
            if (view != null) {
                view.animate().cancel();
            }
        }
        super.onDestroy();
    }
}
