package com.example.gestionu;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SplashActivity extends AppCompatActivity {

    public static final String EXTRA_SKIP_SPLASH = "extra_skip_splash";

    private static final String PREFS_NAME = "gestionu_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";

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
    private static final int AUTH_TIMEOUT_MS = 15000;

    private static final int TOKEN_CHECK_PENDING = 0;
    private static final int TOKEN_CHECK_VALID = 1;
    private static final int TOKEN_CHECK_INVALID = 2;
    private static final int TOKEN_CHECK_NETWORK_ERROR = 3;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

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
    private boolean isSubmitting = false;

    private boolean splashTimerDone = false;
    private int tokenCheckState = TOKEN_CHECK_PENDING;

    private final Runnable splashDoneRunnable = () -> {
        splashTimerDone = true;
        proceedAfterSplashIfReady();
    };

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

        boolean skipSplash = getIntent().getBooleanExtra(EXTRA_SKIP_SPLASH, false);
        boolean restored = savedInstanceState != null;
        if (restored) {
            revealed = savedInstanceState.getBoolean(STATE_REVEALED, false);
            registerMode = savedInstanceState.getBoolean(STATE_REGISTER_MODE, false);
            etName.setText(savedInstanceState.getString(STATE_NAME, ""));
            etEmail.setText(savedInstanceState.getString(STATE_EMAIL, ""));
        }

        if (skipSplash) {
            showAuthFinalStateImmediate(false);
            return;
        }

        if (restored && revealed) {
            showAuthFinalStateImmediate(registerMode);
            return;
        }

        // Vérifie le jeton Sanctum en arrière-plan pendant le splash
        String savedToken = getSavedToken();
        if (savedToken == null) {
            tokenCheckState = TOKEN_CHECK_INVALID;
        } else {
            validateTokenInBackground(savedToken);
        }

        if (!ValueAnimator.areAnimatorsEnabled()) {
            splashTimerDone = true;
            proceedAfterSplashIfReady();
            return;
        }

        playSplashSequence();
        handler.postDelayed(splashDoneRunnable, SPLASH_TOTAL_MS);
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
        btnToggleMode.setOnClickListener(v -> {
            if (!isSubmitting) {
                setAuthMode(!registerMode, true);
            }
        });
        btnBack.setOnClickListener(v -> {
            if (!isSubmitting) {
                setAuthMode(false, true);
            }
        });
        btnSubmit.setOnClickListener(v -> submitAuth());

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (!registerMode && actionId == EditorInfo.IME_ACTION_DONE) {
                submitAuth();
                return true;
            }
            return false;
        });
        etConfirm.setOnEditorActionListener((v, actionId, event) -> {
            if (registerMode && actionId == EditorInfo.IME_ACTION_DONE) {
                submitAuth();
                return true;
            }
            return false;
        });
    }

    private void validateTokenInBackground(String token) {
        executor.execute(() -> {
            int result;
            try {
                MainActivity.ApiResponse response = MainActivity.request(
                        "GET",
                        MainActivity.API_BASE + "/etudiants?per_page=1",
                        token,
                        null,
                        AUTH_TIMEOUT_MS
                );
                if (response.code >= 200 && response.code < 300) {
                    result = TOKEN_CHECK_VALID;
                } else if (response.code == 401) {
                    clearSession();
                    result = TOKEN_CHECK_INVALID;
                } else {
                    result = TOKEN_CHECK_NETWORK_ERROR;
                }
            } catch (Exception ignored) {
                result = TOKEN_CHECK_NETWORK_ERROR;
            }
            final int finalResult = result;
            handler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                tokenCheckState = finalResult;
                proceedAfterSplashIfReady();
            });
        });
    }

    private void proceedAfterSplashIfReady() {
        if (!splashTimerDone || tokenCheckState == TOKEN_CHECK_PENDING || revealed) {
            return;
        }
        if (tokenCheckState == TOKEN_CHECK_VALID) {
            navigateToHome();
            return;
        }

        if (!ValueAnimator.areAnimatorsEnabled()) {
            showAuthFinalStateImmediate(false);
        } else {
            startWaveReveal();
        }
        if (tokenCheckState == TOKEN_CHECK_NETWORK_ERROR) {
            showError("Serveur injoignable. Vérifiez que le serveur Laravel est lancé.");
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void playSplashSequence() {
        float density = getResources().getDisplayMetrics().density;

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

        titleView.setAlpha(0f);
        titleView.setTranslationX(-24f * density);
        titleView.animate()
                .alpha(1f)
                .translationX(0f)
                .setStartDelay(TITLE_DELAY_MS)
                .setDuration(TITLE_ANIM_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();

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
        hideError();
        etPassword.setImeOptions(toRegister ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);

        if (!animate || !ValueAnimator.areAnimatorsEnabled()) {
            showAuthFinalStateImmediate(toRegister);
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        FastOutSlowInInterpolator fastOutSlowIn = new FastOutSlowInInterpolator();

        waveBackground.animateMode(toRegister, MODE_SWITCH_MS);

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

        crossFadeText(tvAuthTitle, toRegister ? R.string.auth_register_title : R.string.auth_login_title, toRegister);
        crossFadeText(tvAuthSubtitle, toRegister ? R.string.auth_register_subtitle : R.string.auth_login_subtitle, toRegister);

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

        crossFadeButtonLabel(btnSubmit, toRegister ? R.string.auth_btn_register : R.string.auth_btn_login);
        crossFadeText(btnToggleMode, toRegister ? R.string.auth_link_to_login : R.string.auth_link_to_register, toRegister);

        authScroll.post(() -> authScroll.smoothScrollTo(0, 0));
    }

    private void submitAuth() {
        if (isSubmitting) {
            return;
        }
        hideKeyboard();
        hideError();

        final boolean creatingAccount = registerMode;
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (creatingAccount && name.isEmpty()) {
            showError("Le nom est obligatoire.");
            shakeView(nameContainer);
            return;
        }
        if (email.isEmpty()) {
            showError("L'adresse e-mail est obligatoire.");
            shakeView(emailContainer);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("L'adresse e-mail doit être valide.");
            shakeView(emailContainer);
            return;
        }
        if (password.isEmpty()) {
            showError("Le mot de passe est obligatoire.");
            shakeView(passwordContainer);
            return;
        }
        if (creatingAccount && password.length() < 6) {
            showError("Le mot de passe doit contenir au moins 6 caractères.");
            shakeView(passwordContainer);
            return;
        }
        if (creatingAccount && confirm.isEmpty()) {
            showError("Veuillez confirmer le mot de passe.");
            shakeView(confirmContainer);
            return;
        }
        if (creatingAccount && !password.equals(confirm)) {
            showError("La confirmation du mot de passe ne correspond pas.");
            shakeView(confirmContainer);
            return;
        }

        setSubmitting(true, creatingAccount);

        executor.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);
                if (creatingAccount) {
                    body.put("name", name);
                    body.put("password_confirmation", confirm);
                }
                String endpoint = creatingAccount ? "/register" : "/login";
                MainActivity.ApiResponse response = MainActivity.request(
                        "POST",
                        MainActivity.API_BASE + endpoint,
                        null,
                        body.toString(),
                        AUTH_TIMEOUT_MS
                );
                JSONObject json = new JSONObject(response.body);
                handler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setSubmitting(false, creatingAccount);
                    if (response.code >= 200 && response.code < 300 && json.has("token")) {
                        saveSession(json);
                        Toast.makeText(
                                this,
                                creatingAccount ? "Compte créé avec succès." : "Connexion réussie.",
                                Toast.LENGTH_SHORT
                        ).show();
                        navigateToHome();
                    } else if (response.code == 401) {
                        showError(json.optString("message", "Adresse e-mail ou mot de passe incorrect."));
                        shakeView(emailContainer);
                        shakeView(passwordContainer);
                    } else if (response.code == 422) {
                        handleValidationErrors(json);
                    } else {
                        showError(json.optString("message", "Impossible de vous connecter pour le moment."));
                    }
                });
            } catch (Exception exception) {
                handler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setSubmitting(false, creatingAccount);
                    showError("Réseau indisponible. Vérifiez que le serveur Laravel est lancé.");
                });
            }
        });
    }

    private void handleValidationErrors(JSONObject json) {
        JSONObject errors = json.optJSONObject("errors");
        if (errors == null) {
            showError(json.optString("message", "Données invalides."));
            shakeView(authCard);
            return;
        }
        StringBuilder message = new StringBuilder();
        Iterator<String> keys = errors.keys();
        while (keys.hasNext()) {
            String field = keys.next();
            JSONArray list = errors.optJSONArray(field);
            if (list != null && list.length() > 0) {
                if (message.length() > 0) {
                    message.append('\n');
                }
                message.append(list.optString(0));
            }
            if ("name".equals(field)) {
                shakeView(nameContainer);
            } else if ("email".equals(field)) {
                shakeView(emailContainer);
            } else if ("password".equals(field)) {
                shakeView(passwordContainer);
                if (registerMode) {
                    shakeView(confirmContainer);
                }
            }
        }
        showError(message.length() > 0 ? message.toString() : "Données invalides.");
    }

    private void setSubmitting(boolean submitting, boolean creatingAccount) {
        isSubmitting = submitting;
        btnSubmit.setEnabled(!submitting);
        btnToggleMode.setEnabled(!submitting);
        btnBack.setEnabled(!submitting);
        if (submitting) {
            btnSubmit.setText(creatingAccount ? "Création..." : "Connexion...");
        } else {
            btnSubmit.setText(registerMode ? R.string.auth_btn_register : R.string.auth_btn_login);
        }
    }

    private void showError(String message) {
        tvAuthError.setText(message);
        if (tvAuthError.getVisibility() != View.VISIBLE) {
            tvAuthError.setVisibility(View.VISIBLE);
            if (ValueAnimator.areAnimatorsEnabled()) {
                tvAuthError.setAlpha(0f);
                tvAuthError.animate().alpha(1f).setDuration(200L).start();
            } else {
                tvAuthError.setAlpha(1f);
            }
        }
    }

    private void hideError() {
        tvAuthError.setVisibility(View.GONE);
    }

    private void shakeView(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE || !ValueAnimator.areAnimatorsEnabled()) {
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                view,
                View.TRANSLATION_X,
                0f, -10f * d, 10f * d, -8f * d, 8f * d, -4f * d, 4f * d, 0f
        );
        animator.setDuration(380L);
        animator.start();
    }

    private void hideKeyboard() {
        View current = getCurrentFocus();
        if (current != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(current.getWindowToken(), 0);
            }
        }
    }

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private String getSavedToken() {
        String token = getPrefs().getString(KEY_TOKEN, null);
        return token == null || token.isEmpty() ? null : token;
    }

    private void saveSession(JSONObject response) {
        JSONObject user = response.optJSONObject("user");
        getPrefs().edit()
                .putString(KEY_TOKEN, response.optString("token"))
                .putString(KEY_NAME, user == null ? "" : user.optString("name", ""))
                .putString(KEY_EMAIL, user == null ? "" : user.optString("email", ""))
                .apply();
    }

    private void clearSession() {
        getPrefs().edit().remove(KEY_TOKEN).remove(KEY_NAME).remove(KEY_EMAIL).apply();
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
        // Si le splash a été mis en pause avant la fin, garantit l'affichage de l'état final
        if (!revealed && !splashTimerDone && ValueAnimator.areAnimatorsEnabled()) {
            handler.removeCallbacks(splashDoneRunnable);
            handler.postDelayed(splashDoneRunnable, SPLASH_TOTAL_MS);
        }
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(splashDoneRunnable);
        if (waveBackground != null) {
            waveBackground.pauseAnimations();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        executor.shutdownNow();
        if (waveBackground != null) {
            waveBackground.cancelAllAnimations();
        }
        View[] animatedViews = {
                brandContainer, logoView, titleView, btnBack, progressView,
                tvAuthTitle, tvAuthSubtitle, authCard,
                nameContainer, emailContainer, passwordContainer, confirmContainer,
                tvAuthError, btnSubmit, btnToggleMode
        };
        for (View view : animatedViews) {
            if (view != null) {
                view.animate().cancel();
            }
        }
        super.onDestroy();
    }
}
