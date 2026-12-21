package com.example.gestionu;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    private static final String STATE_REVEALED = "state_revealed";
    private static final String STATE_REGISTER_MODE = "state_register_mode";
    private static final String STATE_NAME = "state_name";
    private static final String STATE_EMAIL = "state_email";

    private static final long SPLASH_TOTAL_MS = 2500L;
    private static final long LOGO_ANIM_MS = 600L;
    private static final long TITLE_DELAY_MS = 480L;
    private static final long TITLE_ANIM_MS = 400L;
    private static final long FLOAT_DELAY_MS = 950L;
    private static final long FLOAT_ANIM_MS = 550L;
    private static final long WAVE_REVEAL_MS = 700L;
    private static final long CARD_ENTER_MS = 500L;
    private static final long MODE_SWITCH_MS = 800L;
    private static final long STAGGER_MS = 60L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private WaveBackgroundView waveBackground;
    private LinearLayout brandContainer;
    private ImageView logoView;
    private TextView titleView;
    private ImageButton btnBack;
    private View progressView;

    private ScrollView authScroll;
    private ViewGroup authContentRoot;
    private LinearLayout authHeader;
    private TextView tvAuthTitle;
    private TextView tvAuthSubtitle;
    private CurvedCardLayout authCard;
    private View nameContainer;
    private View emailContainer;
    private View passwordContainer;
    private View confirmContainer;
    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirm;
    private ImageButton btnTogglePassword;
    private ImageButton btnToggleConfirm;
    private TextView tvAuthError;
    private MaterialButton btnSubmit;
    private TextView btnToggleMode;

    private boolean passwordVisible = false;
    private boolean confirmVisible = false;
    private boolean revealed = false;
    private boolean registerMode = false;

    private final Runnable revealRunnable = this::startWaveReveal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        bindViews();
        wireUiListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (revealed && registerMode) {
                    setAuthMode(false, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        boolean restored = savedInstanceState != null;
        if (restored) {
            revealed = savedInstanceState.getBoolean(STATE_REVEALED, false);
            registerMode = savedInstanceState.getBoolean(STATE_REGISTER_MODE, false);
            etName.setText(savedInstanceState.getString(STATE_NAME, ""));
            etEmail.setText(savedInstanceState.getString(STATE_EMAIL, ""));
        }

        if (!ValueAnimator.areAnimatorsEnabled() || (restored && revealed)) {
            showAuthFinalStateImmediate(registerMode);
            return;
        }

        playSplashSequence();
        handler.postDelayed(revealRunnable, SPLASH_TOTAL_MS);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_REVEALED, revealed);
        outState.putBoolean(STATE_REGISTER_MODE, registerMode);
        if (etName != null) {
            outState.putString(STATE_NAME, etName.getText().toString());
        }
        if (etEmail != null) {
            outState.putString(STATE_EMAIL, etEmail.getText().toString());
        }
    }

    private void bindViews() {
        waveBackground = findViewById(R.id.waveBackground);
        brandContainer = findViewById(R.id.splashBrandContainer);
        logoView = findViewById(R.id.ivSplashLogo);
        titleView = findViewById(R.id.tvSplashTitle);
        btnBack = findViewById(R.id.btnAuthBack);
        progressView = findViewById(R.id.splashProgress);

        authScroll = findViewById(R.id.authScroll);
        authContentRoot = findViewById(R.id.authContentRoot);
        authHeader = findViewById(R.id.authHeaderContainer);
        tvAuthTitle = findViewById(R.id.tvAuthTitle);
        tvAuthSubtitle = findViewById(R.id.tvAuthSubtitle);
        authCard = findViewById(R.id.authCard);
        nameContainer = findViewById(R.id.nameFieldContainer);
        emailContainer = findViewById(R.id.emailFieldContainer);
        passwordContainer = findViewById(R.id.passwordFieldContainer);
        confirmContainer = findViewById(R.id.confirmFieldContainer);
        etName = findViewById(R.id.etAuthName);
        etEmail = findViewById(R.id.etAuthEmail);
        etPassword = findViewById(R.id.etAuthPassword);
        etConfirm = findViewById(R.id.etAuthConfirm);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirm = findViewById(R.id.btnToggleConfirm);
        tvAuthError = findViewById(R.id.tvAuthError);
        btnSubmit = findViewById(R.id.btnAuthSubmit);
        btnToggleMode = findViewById(R.id.btnToggleMode);
    }

    private void wireUiListeners() {
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility(false));
        btnToggleConfirm.setOnClickListener(v -> togglePasswordVisibility(true));
        btnToggleMode.setOnClickListener(v -> setAuthMode(!registerMode, true));
        btnBack.setOnClickListener(v -> setAuthMode(false, true));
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

    private void showAuthFinalStateImmediate(boolean isRegister) {
        revealed = true;
        registerMode = isRegister;
        progressView.setAlpha(0f);
        waveBackground.setRevealImmediate(true);
        waveBackground.setModeImmediate(isRegister);

        moveBrandToTopLeft(false);
        brandContainer.setAlpha(isRegister ? 0f : 1f);
        brandContainer.setVisibility(isRegister ? View.GONE : View.VISIBLE);

        btnBack.setVisibility(isRegister ? View.VISIBLE : View.GONE);
        btnBack.setAlpha(isRegister ? 1f : 0f);
        btnBack.setTranslationX(0f);

        authScroll.setVisibility(View.VISIBLE);
        authHeader.setAlpha(1f);
        authHeader.setTranslationY(0f);
        tvAuthTitle.setText(isRegister ? R.string.auth_register_title : R.string.auth_login_title);
        tvAuthSubtitle.setText(isRegister ? R.string.auth_register_subtitle : R.string.auth_login_subtitle);
        tvAuthTitle.setAlpha(1f);
        tvAuthTitle.setTranslationY(0f);
        tvAuthSubtitle.setAlpha(1f);
        tvAuthSubtitle.setTranslationY(0f);

        nameContainer.setVisibility(isRegister ? View.VISIBLE : View.GONE);
        confirmContainer.setVisibility(isRegister ? View.VISIBLE : View.GONE);
        etPassword.setImeOptions(isRegister ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);

        authCard.setTranslationY(0f);
        authCard.setAlpha(1f);
        btnSubmit.setText(isRegister ? R.string.auth_btn_register : R.string.auth_btn_login);
        btnToggleMode.setText(isRegister ? R.string.auth_link_to_login : R.string.auth_link_to_register);
        btnSubmit.setAlpha(1f);
        btnToggleMode.setAlpha(1f);

        View[] items = { nameContainer, emailContainer, passwordContainer, confirmContainer, btnSubmit, btnToggleMode };
        for (View item : items) {
            item.setAlpha(1f);
            item.setTranslationY(0f);
        }
    }

    private void animateLoginCardEntrance() {
        float density = getResources().getDisplayMetrics().density;
        FastOutSlowInInterpolator fastOutSlowIn = new FastOutSlowInInterpolator();

        authScroll.setVisibility(View.VISIBLE);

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

    private void setAuthMode(boolean toRegister, boolean animate) {
        if (registerMode == toRegister && animate) {
            return;
        }
        registerMode = toRegister;
        tvAuthError.setVisibility(View.GONE);
        etPassword.setImeOptions(toRegister ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);

        if (!animate || !ValueAnimator.areAnimatorsEnabled()) {
            showAuthFinalStateImmediate(toRegister);
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        FastOutSlowInInterpolator fastOutSlowIn = new FastOutSlowInInterpolator();

        // 1. Les vagues glissent (~800 ms)
        waveBackground.animateMode(toRegister, MODE_SWITCH_MS);

        // 2. Logo disparaît / réapparaît en fondu + scale ; flèche Retour inverse
        if (toRegister) {
            brandContainer.animate().cancel();
            brandContainer.animate()
                    .alpha(0f)
                    .setDuration(240L)
                    .withEndAction(() -> {
                        if (registerMode) {
                            brandContainer.setVisibility(View.GONE);
                        }
                    })
                    .start();

            btnBack.animate().cancel();
            btnBack.setVisibility(View.VISIBLE);
            btnBack.setAlpha(0f);
            btnBack.setTranslationX(-14f * density);
            btnBack.animate()
                    .alpha(1f)
                    .translationX(0f)
                    .setStartDelay(180L)
                    .setDuration(320L)
                    .setInterpolator(fastOutSlowIn)
                    .start();
        } else {
            btnBack.animate().cancel();
            btnBack.animate()
                    .alpha(0f)
                    .translationX(-14f * density)
                    .setDuration(200L)
                    .withEndAction(() -> {
                        if (!registerMode) {
                            btnBack.setVisibility(View.GONE);
                        }
                    })
                    .start();

            brandContainer.animate().cancel();
            brandContainer.setVisibility(View.VISIBLE);
            brandContainer.setAlpha(0f);
            brandContainer.animate()
                    .alpha(1f)
                    .setStartDelay(160L)
                    .setDuration(340L)
                    .setInterpolator(fastOutSlowIn)
                    .start();
        }

        // 3. Fondu croisé + glissement du titre et du sous-titre
        crossFadeText(tvAuthTitle, toRegister ? R.string.auth_register_title : R.string.auth_login_title, toRegister);
        crossFadeText(tvAuthSubtitle, toRegister ? R.string.auth_register_subtitle : R.string.auth_login_subtitle, toRegister);

        // 4. La carte s'agrandit/rétrécit doucement via androidx.transition (sans animer width/height à la main)
        AutoTransition transition = new AutoTransition();
        transition.setDuration(420L);
        transition.setInterpolator(fastOutSlowIn);
        TransitionManager.beginDelayedTransition(authContentRoot, transition);

        nameContainer.setVisibility(toRegister ? View.VISIBLE : View.GONE);
        confirmContainer.setVisibility(toRegister ? View.VISIBLE : View.GONE);

        if (toRegister) {
            View[] entering = { nameContainer, confirmContainer };
            for (int i = 0; i < entering.length; i++) {
                View view = entering[i];
                view.animate().cancel();
                view.setAlpha(0f);
                view.setTranslationY(18f * density);
                view.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setStartDelay(160L + i * 110L)
                        .setDuration(360L)
                        .setInterpolator(fastOutSlowIn)
                        .start();
            }
        }

        // 5. Fondu du texte du bouton et du lien
        crossFadeButtonLabel(btnSubmit, toRegister ? R.string.auth_btn_register : R.string.auth_btn_login);
        crossFadeText(btnToggleMode, toRegister ? R.string.auth_link_to_login : R.string.auth_link_to_register, toRegister);

        authScroll.post(() -> authScroll.smoothScrollTo(0, 0));
    }

    private void crossFadeText(TextView view, int newTextRes, boolean slideUp) {
        float density = getResources().getDisplayMetrics().density;
        float outY = slideUp ? -12f * density : 12f * density;
        float inY = -outY;
        view.animate().cancel();
        view.animate()
                .alpha(0f)
                .translationY(outY)
                .setDuration(180L)
                .withEndAction(() -> {
                    view.setText(newTextRes);
                    view.setTranslationY(inY);
                    view.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(280L)
                            .setInterpolator(new FastOutSlowInInterpolator())
                            .start();
                })
                .start();
    }

    private void crossFadeButtonLabel(MaterialButton button, int newTextRes) {
        button.animate().cancel();
        button.animate()
                .alpha(0.35f)
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(150L)
                .withEndAction(() -> {
                    button.setText(newTextRes);
                    button.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(240L)
                            .setInterpolator(new FastOutSlowInInterpolator())
                            .start();
                })
                .start();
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

    private void togglePasswordVisibility(boolean isConfirm) {
        EditText target = isConfirm ? etConfirm : etPassword;
        ImageButton toggle = isConfirm ? btnToggleConfirm : btnTogglePassword;
        boolean nowVisible = isConfirm ? !confirmVisible : !passwordVisible;
        if (isConfirm) {
            confirmVisible = nowVisible;
        } else {
            passwordVisible = nowVisible;
        }
        int selection = target.getSelectionEnd();
        if (nowVisible) {
            target.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            toggle.setImageResource(R.drawable.ic_eye_off);
        } else {
            target.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            toggle.setImageResource(R.drawable.ic_eye_open);
        }
        target.setSelection(Math.max(0, selection));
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
                brandContainer, logoView, titleView, btnBack, progressView,
                tvAuthTitle, tvAuthSubtitle, authCard,
                nameContainer, emailContainer, passwordContainer, confirmContainer,
                btnSubmit, btnToggleMode
        };
        for (View view : animatedViews) {
            if (view != null) {
                view.animate().cancel();
            }
        }
        super.onDestroy();
    }
}
