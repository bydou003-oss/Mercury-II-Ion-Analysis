package com.example.nitriteanalyzer;

import android.content.Context;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.appcompat.widget.AppCompatImageView;

public class TouchImageView extends AppCompatImageView {

    private float touchX = -1;
    private float touchY = -1;

    public TouchImageView(Context context) {
        super(context);
        setScaleType(ScaleType.FIT_CENTER);
    }

    public TouchImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setScaleType(ScaleType.FIT_CENTER);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {

            float[] values = new float[9];
            getImageMatrix().getValues(values);

            float scaleX = values[Matrix.MSCALE_X];
            float scaleY = values[Matrix.MSCALE_Y];

            float dx = values[Matrix.MTRANS_X];
            float dy = values[Matrix.MTRANS_Y];

            touchX = (event.getX() - dx) / scaleX;
            touchY = (event.getY() - dy) / scaleY;
        }
        return true;
    }

    public float getTouchX() {
        return touchX;
    }

    public float getTouchY() {
        return touchY;
    }
}
