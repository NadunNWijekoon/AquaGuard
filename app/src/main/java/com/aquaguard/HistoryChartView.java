package com.aquaguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public final class HistoryChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<Integer> values = new ArrayList<>();

    public HistoryChartView(Context context) {
        super(context);
    }

    public HistoryChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setValues(List<Integer> values) {
        this.values = new ArrayList<>(values);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.size() < 2) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float left = 32 * density;
        float right = getWidth() - 10 * density;
        float top = 14 * density;
        float bottom = getHeight() - 25 * density;
        float chartHeight = bottom - top;

        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFE8EEF2);
        for (int i = 0; i < 4; i++) {
            float y = top + chartHeight * i / 3f;
            canvas.drawLine(left, y, right, y, paint);
        }

        paint.setTextSize(10 * density);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF8A9AA5);
        canvas.drawText("100%", 0, top + 4 * density, paint);
        canvas.drawText("50%", 5 * density, top + chartHeight / 2f + 4 * density, paint);
        canvas.drawText("0%", 10 * density, bottom + 4 * density, paint);

        Path line = new Path();
        for (int i = 0; i < values.size(); i++) {
            float x = left + (right - left) * i / (values.size() - 1f);
            float y = bottom - chartHeight * Math.max(0, Math.min(100, values.get(i))) / 100f;
            if (i == 0) {
                line.moveTo(x, y);
            } else {
                line.lineTo(x, y);
            }
        }
        paint.setColor(0xFF087E8B);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3 * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(line, paint);

        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < values.size(); i++) {
            float x = left + (right - left) * i / (values.size() - 1f);
            float y = bottom - chartHeight * Math.max(0, Math.min(100, values.get(i))) / 100f;
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(x, y, 5 * density, paint);
            paint.setColor(0xFF087E8B);
            canvas.drawCircle(x, y, 3 * density, paint);
        }

        paint.setTextSize(10 * density);
        paint.setColor(0xFF8A9AA5);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
        String[] labels = {"6d ago", "4d ago", "2d ago", "Today"};
        for (int i = 0; i < labels.length; i++) {
            int index = Math.round((values.size() - 1) * i / (labels.length - 1f));
            float x = left + (right - left) * index / (values.size() - 1f);
            float labelWidth = paint.measureText(labels[i]);
            canvas.drawText(labels[i], Math.max(left, Math.min(right - labelWidth, x - labelWidth / 2f)),
                    getHeight() - 5 * density, paint);
        }
    }
}
