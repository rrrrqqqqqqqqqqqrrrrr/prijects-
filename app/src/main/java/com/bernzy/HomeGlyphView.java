package com.bernzy;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class HomeGlyphView extends View {
    private final Paint homePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    HomeGlyphView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setContentDescription("Início");
        homePaint.setStyle(Paint.Style.FILL);
        homePaint.setColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight()) * 0.78f;
        if (size <= 0f) return;

        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(size / 24f, size / 24f);

        Path home = new Path();
        home.moveTo(12f, 3f);
        home.lineTo(2f, 12f);
        home.lineTo(5f, 12f);
        home.lineTo(5f, 21f);
        home.lineTo(10f, 21f);
        home.lineTo(10f, 15f);
        home.lineTo(14f, 15f);
        home.lineTo(14f, 21f);
        home.lineTo(19f, 21f);
        home.lineTo(19f, 12f);
        home.lineTo(22f, 12f);
        home.close();
        canvas.drawPath(home, homePaint);
        canvas.restore();
    }
}
