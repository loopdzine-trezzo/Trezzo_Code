package com.trezzo.giveaway.helper;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import androidx.cardview.widget.CardView;

public class CutoutCardView extends CardView {

    private static final float CUT_RADIUS = 15f; // 30px diameter

    private final Paint cutPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int parentBgColor = Color.WHITE; // must match your screen/parent background

    public CutoutCardView(Context context) {
        super(context);
        init();
    }

    public CutoutCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CutoutCardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        cutPaint.setStyle(Paint.Style.FILL);
        cutPaint.setColor(parentBgColor);
        // IMPORTANT: disable hardware acceleration for this view
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    /** Call this if your parent/screen background is not white */
    public void setParentBackgroundColor(int color) {
        parentBgColor = color;
        cutPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;

        // Top center semicircle (bottom half of circle = paints over top edge)
        canvas.drawCircle(cx, 0, CUT_RADIUS, cutPaint);

        // Bottom center semicircle (top half of circle = paints over bottom edge)
        canvas.drawCircle(cx, getHeight(), CUT_RADIUS, cutPaint);
    }
}