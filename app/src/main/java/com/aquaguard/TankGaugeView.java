package com.aquaguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public final class TankGaugeView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int level = 68;
    private int waterColor = 0xFF087E8B;

    public TankGaugeView(Context context) {
        super(context);
    }

    public TankGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setLevel(int level, int waterColor) {
        this.level = Math.max(0, Math.min(100, level));
        this.waterColor = waterColor;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float tankWidth = Math.min(getWidth() * 0.56f, 170 * density);
        float tankHeight = Math.min(getHeight() * 0.88f, 205 * density);
        float left = (getWidth() - tankWidth) / 2f;
        float top = (getHeight() - tankHeight) / 2f;
        float right = left + tankWidth;
        float bottom = top + tankHeight;
        float radius = 24 * density;

        paint.setColor(0xFFEAF2F6);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(left - 9 * density, top - 8 * density,
                right + 9 * density, bottom + 7 * density, radius + 8 * density, radius + 8 * density, paint);

        RectF tank = new RectF(left, top, right, bottom);
        Path tankClip = new Path();
        tankClip.addRoundRect(tank, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(tankClip);

        paint.setColor(0xFFF4FAFC);
        canvas.drawRect(tank, paint);
        float waterTop = bottom - (tankHeight * level / 100f);
        paint.setColor(waterColor);
        canvas.drawRect(left, waterTop, right, bottom, paint);

        paint.setColor(0x267DE5E8);
        canvas.drawOval(left - tankWidth * 0.1f, waterTop - 8 * density,
                right + tankWidth * 0.1f, waterTop + 8 * density, paint);
        canvas.restore();

        paint.setColor(0xFFB7C8D2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * density);
        canvas.drawRoundRect(tank, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(0xFF94A8B5);
        canvas.drawRoundRect(getWidth() / 2f - 19 * density, top - 13 * density,
                getWidth() / 2f + 19 * density, top - 7 * density, 4 * density, 4 * density, paint);
    }
}
