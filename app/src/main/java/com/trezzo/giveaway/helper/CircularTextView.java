package com.trezzo.giveaway.helper;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class CircularTextView extends View {

    private Paint paint;
    private String text = "Send Exclusive Offer ✦ Send Exclusive Offer ✦";

    private float angle = 0; // 🔄 rotation angle

    public CircularTextView(Context context) {
        super(context);
        init();
    }

    public CircularTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.LEFT);

        paint.setTextSize(11);
        paint.setLetterSpacing(0.12f);
        paint.setFakeBoldText(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        float margin = dpToPx(8);
        float radius = (Math.min(width, height) / 2) - margin;

        Path path = new Path();
        path.addCircle(width / 2, height / 2, radius, Path.Direction.CW);

        // ✅ Get perfectly fitted text (no overlap)
        String fullText = getFittedText(radius);

        float textWidth = paint.measureText(fullText);
        float circumference = (float) (2 * Math.PI * radius);

        // ✅ Center text perfectly
        float hOffset = (circumference - textWidth) / 2f;

        canvas.save();

        // 🔄 Auto rotation
        canvas.rotate(angle, width / 2, height / 2);

        // 🔝 Start from top
        canvas.rotate(-90, width / 2, height / 2);

        canvas.drawTextOnPath(fullText, path, hOffset, 0, paint);

        canvas.restore();

        // 🔄 Animate
        angle += 0.6f; // speed
        if (angle >= 360) angle = 0;

        postInvalidateOnAnimation();
    }

    /**
     * 🔥 Generates text that fits perfectly around circle without overlap
     */
    private String getFittedText(float radius) {
        float circumference = (float) (2 * Math.PI * radius);

        String base = text + "   "; // spacing
        float baseWidth = paint.measureText(base);

        int repeatCount = Math.max(1, (int) (circumference / baseWidth));

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < repeatCount; i++) {
            builder.append(base);
        }

        return builder.toString();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = dpToPx(73);
        setMeasuredDimension(size, size);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}