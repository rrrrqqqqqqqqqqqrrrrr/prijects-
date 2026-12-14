package com.bernzy;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Small vector glyphs used by the floating menu navigation and panel headers. */
public final class MenuGlyph extends View {
    private final String type;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int color;

    public MenuGlyph(Context context, String type, boolean active) {
        super(context);
        this.type = type == null ? "folder" : type;
        setActive(active);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setActive(boolean active) {
        color = 0xFFFFFFFF;
        invalidate();
    }

    public void setTintColor(int tint) {
        color = 0xFFFFFFFF;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        canvas.save();
        canvas.scale(getWidth() / 24f, getHeight() / 24f);
        paint.setColor(color);
        paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.FILL);

        switch (type) {
            case "folder": drawFolder(canvas); break;
            case "chip": drawChip(canvas); break;
            case "skull": drawSkull(canvas); break;
            case "user": drawUser(canvas); break;
            case "telegram": drawTelegram(canvas); break;
            case "eyeoff": drawEyeOff(canvas); break;
            case "gear": drawGear(canvas); break;
            case "aim": drawAim(canvas); break;
            case "sliders": drawSliders(canvas); break;
            case "exit": drawExit(canvas); break;
            default: drawFolder(canvas); break;
        }
        canvas.restore();
    }

    private void drawFolder(Canvas c) {
        Path p = new Path();
        p.moveTo(2.2f, 6.3f);
        p.quadTo(2.2f, 4.8f, 3.8f, 4.8f);
        p.lineTo(9.1f, 4.8f);
        p.lineTo(11.2f, 7.0f);
        p.lineTo(20.2f, 7.0f);
        p.quadTo(21.8f, 7.0f, 21.8f, 8.6f);
        p.lineTo(21.8f, 18.9f);
        p.quadTo(21.8f, 20.4f, 20.2f, 20.4f);
        p.lineTo(3.8f, 20.4f);
        p.quadTo(2.2f, 20.4f, 2.2f, 18.9f);
        p.close();
        c.drawPath(p, paint);
        paint.setColor(0xFF171820);
        c.drawRoundRect(new RectF(2.4f, 8.2f, 21.6f, 19.8f), 1.7f, 1.7f, paint);
        paint.setColor(color);
        c.drawRoundRect(new RectF(3.2f, 9.0f, 20.8f, 19.6f), 1.8f, 1.8f, paint);
    }

    private void drawSkull(Canvas c) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.7f);
        Path skull = new Path();
        skull.moveTo(12.0f, 3.0f);
        skull.cubicTo(7.5f, 3.0f, 4.2f, 6.1f, 4.2f, 10.9f);
        skull.cubicTo(4.2f, 13.6f, 5.6f, 15.5f, 7.4f, 16.8f);
        skull.lineTo(7.4f, 19.2f);
        skull.quadTo(7.4f, 20.1f, 8.3f, 20.1f);
        skull.lineTo(15.7f, 20.1f);
        skull.quadTo(16.6f, 20.1f, 16.6f, 19.2f);
        skull.lineTo(16.6f, 16.8f);
        skull.cubicTo(18.4f, 15.5f, 19.8f, 13.6f, 19.8f, 10.9f);
        skull.cubicTo(19.8f, 6.1f, 16.5f, 3.0f, 12.0f, 3.0f);
        skull.close();
        c.drawPath(skull, paint);
        c.drawRoundRect(new RectF(6.9f, 8.2f, 10.4f, 12.1f), 1.5f, 1.5f, paint);
        c.drawRoundRect(new RectF(13.6f, 8.2f, 17.1f, 12.1f), 1.5f, 1.5f, paint);
        Path nose = new Path();
        nose.moveTo(12.0f, 12.1f);
        nose.lineTo(10.9f, 14.3f);
        nose.lineTo(13.1f, 14.3f);
        nose.close();
        c.drawPath(nose, paint);
        c.drawLine(8.5f, 16.4f, 15.5f, 16.4f, paint);
        c.drawLine(10.0f, 16.4f, 10.0f, 18.8f, paint);
        c.drawLine(12.0f, 16.4f, 12.0f, 19.0f, paint);
        c.drawLine(14.0f, 16.4f, 14.0f, 18.8f, paint);
    }

    private void drawChip(Canvas c) {
        paint.setStrokeWidth(1.7f);
        paint.setStyle(Paint.Style.STROKE);
        c.drawRoundRect(new RectF(6.0f, 6.0f, 18.0f, 18.0f), 1.8f, 1.8f, paint);
        for (int i = 0; i < 3; i++) {
            float offset = 8.0f + i * 4.0f;
            c.drawLine(offset, 2.8f, offset, 6.0f, paint);
            c.drawLine(offset, 18.0f, offset, 21.2f, paint);
            c.drawLine(2.8f, offset, 6.0f, offset, paint);
            c.drawLine(18.0f, offset, 21.2f, offset, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(9.0f, 9.0f, 15.0f, 15.0f), 1.0f, 1.0f, paint);
    }

    private void drawUser(Canvas c) {
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(12.0f, 7.5f, 3.2f, paint);
        c.drawRoundRect(new RectF(5.0f, 12.0f, 19.0f, 21.2f), 5.0f, 5.0f, paint);
    }

    private void drawTelegram(Canvas c) {
        Path p = new Path();
        p.moveTo(2.2f, 11.1f);
        p.lineTo(21.1f, 3.4f);
        p.quadTo(22.2f, 2.9f, 21.8f, 4.3f);
        p.lineTo(18.4f, 20.0f);
        p.quadTo(18.1f, 21.1f, 17.1f, 20.3f);
        p.lineTo(11.9f, 16.2f);
        p.lineTo(9.0f, 19.1f);
        p.lineTo(8.7f, 13.7f);
        p.close();
        c.drawPath(p, paint);
        paint.setColor(0xFF171820);
        Path detail = new Path();
        detail.moveTo(8.8f, 13.7f); detail.lineTo(18.4f, 6.4f); detail.lineTo(11.9f, 16.2f); detail.close();
        c.drawPath(detail, paint);
    }

    private void drawEyeOff(Canvas c) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.0f);
        Path eye = new Path();
        eye.moveTo(2.2f, 12.0f);
        eye.cubicTo(4.5f, 7.2f, 8.0f, 5.0f, 12.0f, 5.0f);
        eye.cubicTo(16.0f, 5.0f, 19.5f, 7.2f, 21.8f, 12.0f);
        eye.cubicTo(19.5f, 16.8f, 16.0f, 19.0f, 12.0f, 19.0f);
        eye.cubicTo(8.0f, 19.0f, 4.5f, 16.8f, 2.2f, 12.0f);
        c.drawPath(eye, paint);
        c.drawCircle(12.0f, 12.0f, 3.0f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawGear(Canvas c) {
        Path gear = new Path();
        gear.setFillType(Path.FillType.EVEN_ODD);
        boolean firstPoint = true;
        for (int i = 0; i < 8; i++) {
            double center = -Math.PI / 2.0 + i * Math.PI / 4.0;
            double[] angles = {center - 0.34, center - 0.23, center + 0.23, center + 0.34};
            float[] radii = {7.8f, 10.0f, 10.0f, 7.8f};
            for (int j = 0; j < angles.length; j++) {
                float x = (float) (12.0 + Math.cos(angles[j]) * radii[j]);
                float y = (float) (12.0 + Math.sin(angles[j]) * radii[j]);
                if (firstPoint) {
                    gear.moveTo(x, y);
                    firstPoint = false;
                } else {
                    gear.lineTo(x, y);
                }
            }
        }
        gear.close();
        gear.addCircle(12.0f, 12.0f, 3.2f, Path.Direction.CW);
        paint.setStyle(Paint.Style.FILL);
        c.drawPath(gear, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawAim(Canvas c) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.9f);
        c.drawCircle(12.0f, 12.0f, 7.4f, paint);
        c.drawCircle(12.0f, 12.0f, 2.4f, paint);
        c.drawLine(12.0f, 1.3f, 12.0f, 5.0f, paint);
        c.drawLine(12.0f, 19.0f, 12.0f, 22.7f, paint);
        c.drawLine(1.3f, 12.0f, 5.0f, 12.0f, paint);
        c.drawLine(19.0f, 12.0f, 22.7f, 12.0f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSliders(Canvas c) {
        paint.setStrokeWidth(1.8f);
        paint.setStyle(Paint.Style.STROKE);
        c.drawLine(3.0f, 6.0f, 21.0f, 6.0f, paint);
        c.drawLine(3.0f, 12.0f, 21.0f, 12.0f, paint);
        c.drawLine(3.0f, 18.0f, 21.0f, 18.0f, paint);
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(9.0f, 6.0f, 2.1f, paint);
        c.drawCircle(15.0f, 12.0f, 2.1f, paint);
        c.drawCircle(7.0f, 18.0f, 2.1f, paint);
    }

    private void drawExit(Canvas c) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f);
        RectF frame = new RectF(4.5f, 4.0f, 19.5f, 20.0f);
        c.drawRoundRect(frame, 1.0f, 1.0f, paint);
        paint.setStyle(Paint.Style.FILL);
        Path arrow = new Path();
        arrow.moveTo(13.0f, 7.2f); arrow.lineTo(18.0f, 12.0f); arrow.lineTo(13.0f, 16.8f);
        arrow.lineTo(13.0f, 13.8f); arrow.lineTo(6.5f, 13.8f); arrow.lineTo(6.5f, 10.2f);
        arrow.lineTo(13.0f, 10.2f); arrow.close();
        c.drawPath(arrow, paint);
    }
}
