package com.example.gestionu;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;

/**
 * Conteneur crème (#F7F5F0) dont le bord supérieur dessine une douce courbe convexe.
 */
public class CurvedCardLayout extends LinearLayout {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path cardPath = new Path();
    private final Path topEdgePath = new Path();
    private float curveHeightPx;

    public CurvedCardLayout(Context context) {
        super(context);
        init(context);
    }

    public CurvedCardLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CurvedCardLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setWillNotDraw(false);
        float density = context.getResources().getDisplayMetrics().density;
        curveHeightPx = 38f * density;

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(ContextCompat.getColor(context, R.color.surface_card));

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.2f * density);
        borderPaint.setColor(ContextCompat.getColor(context, R.color.border_color));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            super.onDraw(canvas);
            return;
        }

        float arc = Math.min(curveHeightPx, h * 0.15f);
        cardPath.reset();
        cardPath.moveTo(0f, arc);
        cardPath.quadTo(w * 0.5f, -arc * 0.35f, w, arc);
        cardPath.lineTo(w, h);
        cardPath.lineTo(0f, h);
        cardPath.close();

        canvas.drawPath(cardPath, fillPaint);

        topEdgePath.reset();
        topEdgePath.moveTo(0f, arc);
        topEdgePath.quadTo(w * 0.5f, -arc * 0.35f, w, arc);
        canvas.drawPath(topEdgePath, borderPaint);

        super.onDraw(canvas);
    }
}
