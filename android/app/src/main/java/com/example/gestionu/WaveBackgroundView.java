package com.example.gestionu;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.core.content.ContextCompat;

/**
 * Fond animé avec 5 vagues diagonales superposées dessinées en courbes de Bézier.
 * Utilise uniquement la palette crème / sauge / olive / beige doré du projet.
 */
public class WaveBackgroundView extends View {

    private static final int LAYER_COUNT = 5;

    private final Paint[] paints = new Paint[LAYER_COUNT];
    private final Path[] paths = new Path[LAYER_COUNT];

    // Fractions de la hauteur d'écran (côté gauche, côté droit) à l'état "Connexion"
    // Ordre croissant : chaque couche inférieure se dessine par-dessus la précédente pour révéler les 5 bandes
    private final float[] loginLeftY = { 0.14f, 0.22f, 0.30f, 0.37f, 0.44f };
    private final float[] loginRightY = { 0.06f, 0.13f, 0.20f, 0.27f, 0.34f };

    // Fractions à l'état "Inscription" (les vagues glissent vers le haut pour dégager de la place à la carte)
    private final float[] registerLeftY = { 0.09f, 0.14f, 0.19f, 0.24f, 0.29f };
    private final float[] registerRightY = { 0.03f, 0.07f, 0.12f, 0.16f, 0.21f };

    // 0f = splash uni olive foncé, 1f = vagues révélées en diagonale
    private float revealProgress = 0f;
    // 0f = mode Connexion, 1f = mode Inscription
    private float modeProgress = 0f;
    // Phase d'oscillation continue (0..2*PI)
    private float wavePhase = 0f;

    private ValueAnimator revealAnimator;
    private ValueAnimator modeAnimator;
    private ValueAnimator idleAnimator;
    private boolean idleAllowed = false;
    private float density;

    public WaveBackgroundView(Context context) {
        super(context);
        init(context);
    }

    public WaveBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public WaveBackgroundView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        // Du haut (olive plus foncé) vers le bas (crème) : 5 vagues visibles en cascade diagonale
        int[] colorIds = {
                R.color.olive_darker,   // #3A4334
                R.color.sage,           // #7C8B70
                R.color.beige_gold,     // #B3A580
                R.color.sage_soft,      // #E2E6DC
                R.color.bg_page         // #EDEAE3
        };
        for (int i = 0; i < LAYER_COUNT; i++) {
            paints[i] = new Paint(Paint.ANTI_ALIAS_FLAG);
            paints[i].setStyle(Paint.Style.FILL);
            paints[i].setColor(ContextCompat.getColor(context, colorIds[i]));
            paths[i] = new Path();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        // Base unie vert olive foncé (visible pendant le splash et tout en haut)
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.olive_dark));

        if (revealProgress <= 0.001f) {
            return;
        }

        // Chaque couche balaie l'écran en diagonale avec un léger décalage pour un effet de profondeur
        for (int i = 0; i < LAYER_COUNT; i++) {
            float stagger = i * 0.07f;
            float layerProgress = clamp((revealProgress - stagger) / (1f - stagger));
            if (layerProgress <= 0.001f) {
                continue;
            }

            float targetLeft = lerp(loginLeftY[i], registerLeftY[i], modeProgress);
            float targetRight = lerp(loginRightY[i], registerRightY[i], modeProgress);

            // Au départ (layerProgress=0), la vague est cachée hors de l'écran en bas-droite
            float startLeft = 1.25f;
            float startRight = 1.05f;
            float yLeft = h * lerp(startLeft, targetLeft, layerProgress);
            float yRight = h * lerp(startRight, targetRight, layerProgress);

            // Oscillation vivante douce (quelques dp)
            float amp = (4f + i * 1.4f) * density * layerProgress;
            float phaseOffset = i * 1.15f;
            float osc1 = (float) Math.sin(wavePhase + phaseOffset) * amp;
            float osc2 = (float) Math.cos(wavePhase + phaseOffset * 0.8f) * amp;

            float cp1X = w * 0.32f;
            float cp1Y = lerp(yLeft, yRight, 0.25f) + (28f + i * 6f) * density + osc1;
            float cp2X = w * 0.68f;
            float cp2Y = lerp(yLeft, yRight, 0.72f) - (22f + i * 5f) * density + osc2;

            Path path = paths[i];
            path.reset();
            path.moveTo(0f, yLeft + osc1 * 0.45f);
            path.cubicTo(cp1X, cp1Y, cp2X, cp2Y, w, yRight + osc2 * 0.45f);
            path.lineTo(w, h);
            path.lineTo(0f, h);
            path.close();

            canvas.drawPath(path, paints[i]);
        }
    }

    public void setRevealImmediate(boolean revealed) {
        cancelReveal();
        revealProgress = revealed ? 1f : 0f;
        idleAllowed = revealed;
        invalidate();
        if (revealed) {
            startIdleOscillation();
        }
    }

    public void animateReveal(long durationMs, Runnable onEnd) {
        cancelReveal();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setRevealImmediate(true);
            if (onEnd != null) {
                onEnd.run();
            }
            return;
        }
        revealAnimator = ValueAnimator.ofFloat(revealProgress, 1f);
        revealAnimator.setDuration(durationMs);
        revealAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        revealAnimator.addUpdateListener(anim -> {
            revealProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        revealAnimator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                revealAnimator = null;
                if (!cancelled) {
                    idleAllowed = true;
                    startIdleOscillation();
                    if (onEnd != null) {
                        onEnd.run();
                    }
                }
            }
        });
        revealAnimator.start();
    }

    public void setModeImmediate(boolean registerMode) {
        cancelMode();
        modeProgress = registerMode ? 1f : 0f;
        invalidate();
    }

    public void animateMode(boolean registerMode, long durationMs) {
        cancelMode();
        float target = registerMode ? 1f : 0f;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setModeImmediate(registerMode);
            return;
        }
        modeAnimator = ValueAnimator.ofFloat(modeProgress, target);
        modeAnimator.setDuration(durationMs);
        modeAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        modeAnimator.addUpdateListener(anim -> {
            modeProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        modeAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                modeAnimator = null;
            }
        });
        modeAnimator.start();
    }

    public void startIdleOscillation() {
        if (!idleAllowed || !ValueAnimator.areAnimatorsEnabled()) {
            return;
        }
        if (idleAnimator != null && idleAnimator.isRunning()) {
            return;
        }
        idleAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        idleAnimator.setDuration(6800L);
        idleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        idleAnimator.setRepeatMode(ValueAnimator.RESTART);
        idleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        idleAnimator.addUpdateListener(anim -> {
            wavePhase = (float) anim.getAnimatedValue();
            invalidate();
        });
        idleAnimator.start();
    }

    public void pauseAnimations() {
        if (idleAnimator != null) {
            idleAnimator.cancel();
            idleAnimator = null;
        }
    }

    public void resumeAnimations() {
        if (idleAllowed) {
            startIdleOscillation();
        }
    }

    public void cancelAllAnimations() {
        cancelReveal();
        cancelMode();
        pauseAnimations();
    }

    private void cancelReveal() {
        if (revealAnimator != null) {
            revealAnimator.cancel();
            revealAnimator = null;
        }
    }

    private void cancelMode() {
        if (modeAnimator != null) {
            modeAnimator.cancel();
            modeAnimator = null;
        }
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
