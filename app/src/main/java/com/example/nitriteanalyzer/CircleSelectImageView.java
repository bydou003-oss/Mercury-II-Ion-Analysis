package com.example.nitriteanalyzer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.appcompat.widget.AppCompatImageView;

public class CircleSelectImageView extends AppCompatImageView {

    private float cx = -1, cy = -1;
    private float radius = 50;   // 圆半径（可微调）
    private Paint paint;

    public CircleSelectImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint = new Paint();
        paint.setColor(Color.argb(100, 0, 0, 0)); // 黑色
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN ||
                event.getAction() == MotionEvent.ACTION_MOVE) {
            cx = event.getX();
            cy = event.getY();
            invalidate();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (cx > 0 && cy > 0) {
            canvas.drawCircle(cx, cy, radius, paint);
        }
    }

    public boolean hasSelection() {
        return cx > 0 && cy > 0;
    }

    public float getCenterX() { return cx; }
    public float getCenterY() { return cy; }
    public float getRadius() { return radius; }
}
