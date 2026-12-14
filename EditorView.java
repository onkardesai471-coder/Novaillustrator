package com.nova.vector;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class EditorView extends View {
    enum Mode { TEXT, CALLIGRAPHY }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<TextItem> textItems = new ArrayList<>();
    private final List<Path> completedStrokes = new ArrayList<>();
    private Mode mode = Mode.TEXT;
    private Typeface activeTypeface = Typeface.DEFAULT;
    private StrokeData currentStroke;
    private float textSize = 58f;

    private static final class TextItem {
        final String value;
        final float x, baseline;
        final Typeface typeface;
        TextItem(String value, float x, float baseline, Typeface typeface) {
            this.value = value; this.x = x; this.baseline = baseline; this.typeface = typeface;
        }
    }

    private static final class StrokeData {
        final List<Float> xs = new ArrayList<>();
        final List<Float> ys = new ArrayList<>();
        final List<Float> pressures = new ArrayList<>();
        void add(float x, float y, float pressure) {
            xs.add(x); ys.add(y); pressures.add(Math.max(0.1f, Math.min(1f, pressure)));
        }
        Path toPath() {
            return CalligraphyGeometry.buildOutline(xs, ys, pressures, 2.5f, 19f);
        }
    }

    public EditorView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    void setMode(Mode newMode) { mode = newMode; invalidate(); }
    void setTypeface(Typeface typeface) { activeTypeface = typeface; invalidate(); }

    void addText(String value, Typeface typeface) {
        if (value == null || value.trim().isEmpty()) return;
        textItems.add(new TextItem(value, 32, 100 + textItems.size() * 76,
                typeface == null ? activeTypeface : typeface));
        invalidate();
    }

    void clear() {
        textItems.clear();
        completedStrokes.clear();
        currentStroke = null;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xFFFFFCF5);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        paint.setColor(0xFFE5DCCB);
        canvas.drawRect(16, 16, getWidth() - 16, getHeight() - 16, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF242424);
        for (TextItem item : textItems) {
            paint.setTextSize(textSize);
            paint.setTypeface(item.typeface);
            canvas.drawText(item.value, item.x, item.baseline, paint);
        }

        paint.setColor(0xFF242424);
        for (Path path : completedStrokes) canvas.drawPath(path, paint);
        if (currentStroke != null) canvas.drawPath(currentStroke.toPath(), paint);

        paint.setColor(0xFFB58A35);
        paint.setTextSize(12);
        paint.setTypeface(Typeface.DEFAULT);
        String hint = mode == Mode.CALLIGRAPHY
                ? "CALLIGRAPHY MODE • draw with finger or supported stylus"
                : "TEXT MODE • import a font and add lettering";
        canvas.drawText(hint, 26, getHeight() - 28, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (mode != Mode.CALLIGRAPHY) return false;

        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            currentStroke = new StrokeData();
            currentStroke.add(event.getX(), event.getY(), pressure(event, 0));
            invalidate();
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE && currentStroke != null) {
            for (int i = 0; i < event.getHistorySize(); i++) {
                currentStroke.add(event.getHistoricalX(i), event.getHistoricalY(i),
                        event.getHistoricalPressure(i));
            }
            currentStroke.add(event.getX(), event.getY(), pressure(event, 0));
            invalidate();
            return true;
        }

        if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                && currentStroke != null) {
            currentStroke.add(event.getX(), event.getY(), pressure(event, 0));
            completedStrokes.add(currentStroke.toPath());
            currentStroke = null;
            invalidate();
            return true;
        }
        return true;
    }

    private float pressure(MotionEvent event, int pointerIndex) {
        float pressure = event.getPressure(pointerIndex);
        return pressure <= 0f ? 0.5f : pressure;
    }
}
