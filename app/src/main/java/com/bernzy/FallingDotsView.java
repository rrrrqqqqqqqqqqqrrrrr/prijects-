package com.bernzy;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.Random;

final class FallingDotsView extends View {
    private static final int DOT_COUNT = 34;
    private static final int[] COLORS = {
            Color.rgb(183, 28, 28),
            Color.rgb(229, 57, 53),
            Color.rgb(255, 82, 82),
            Color.rgb(255, 112, 104)
    };

    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(7319L);
    private final float density;
    private final float[] startX = new float[DOT_COUNT];
    private final float[] startY = new float[DOT_COUNT];
    private final float[] radius = new float[DOT_COUNT];
    private final float[] speed = new float[DOT_COUNT];
    private final float[] phase = new float[DOT_COUNT];
    private final float[] trailLength = new float[DOT_COUNT];
    private final int[] particleColor = new int[DOT_COUNT];

    private long animationStart;
    private boolean attached;

    FallingDotsView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setClickable(false);
        dotPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
        trailPaint.setStyle(Paint.Style.STROKE);
        trailPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (width <= 0 || height <= 0) return;
        for (int i = 0; i < DOT_COUNT; i++) {
            startX[i] = random.nextFloat() * width;
            startY[i] = random.nextFloat() * height;
            radius[i] = (0.8f + random.nextFloat() * 1.8f) * density;
            speed[i] = (24f + random.nextFloat() * 48f) * density;
            phase[i] = random.nextFloat() * 6.28318f;
            trailLength[i] = (4f + random.nextFloat() * 8f) * density;
            particleColor[i] = COLORS[random.nextInt(COLORS.length)];
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        animationStart = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        float elapsed = (SystemClock.uptimeMillis() - animationStart) / 1000f;
        float margin = 24f * density;
        float fallRange = height + margin * 2f;
        for (int i = 0; i < DOT_COUNT; i++) {
            float y = (startY[i] + elapsed * speed[i]) % fallRange - margin;
            float sway = (float) Math.sin(elapsed * 0.42f + phase[i]) * 11f * density;
            float x = startX[i] + sway;
            if (x < -margin) x += width + margin * 2f;
            else if (x > width + margin) x -= width + margin * 2f;

            float twinkle = 0.5f + 0.5f * (float) Math.sin(elapsed * 1.25f + phase[i]);
            int alpha = 95 + (int) (95f * twinkle);
            int color = particleColor[i];

            trailPaint.setColor(color);
            trailPaint.setAlpha(22 + (int) (18f * twinkle));
            trailPaint.setStrokeWidth(Math.max(0.7f * density, radius[i] * 0.65f));
            canvas.drawLine(x, y - trailLength[i], x, y - radius[i], trailPaint);

            glowPaint.setColor(color);
            glowPaint.setAlpha(12 + (int) (10f * twinkle));
            canvas.drawCircle(x, y, radius[i] * 3.1f, glowPaint);

            dotPaint.setColor(color);
            dotPaint.setAlpha(alpha);
            canvas.drawCircle(x, y, radius[i], dotPaint);
        }

        if (attached) postInvalidateDelayed(24L);
    }
}
