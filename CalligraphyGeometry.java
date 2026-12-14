package com.nova.vector;

import android.graphics.Path;
import java.util.ArrayList;
import java.util.List;

/** Pure geometry helpers for pressure-responsive calligraphy strokes. */
public final class CalligraphyGeometry {
    private CalligraphyGeometry() {}

    public static float widthForPressure(float pressure, float minimum, float maximum) {
        float p = Math.max(0f, Math.min(1f, pressure));
        return minimum + (maximum - minimum) * p;
    }

    public static Path buildOutline(List<Float> xs, List<Float> ys, List<Float> pressures,
                                    float minimumWidth, float maximumWidth) {
        Path outline = new Path();
        int count = Math.min(xs.size(), Math.min(ys.size(), pressures.size()));
        if (count == 0) return outline;

        List<Float> leftX = new ArrayList<>(), leftY = new ArrayList<>();
        List<Float> rightX = new ArrayList<>(), rightY = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            int before = Math.max(0, i - 1);
            int after = Math.min(count - 1, i + 1);
            float dx = xs.get(after) - xs.get(before);
            float dy = ys.get(after) - ys.get(before);
            float length = (float) Math.hypot(dx, dy);
            if (length < 0.001f) length = 1f;

            float half = widthForPressure(pressures.get(i), minimumWidth, maximumWidth) / 2f;
            float nx = -dy / length * half;
            float ny = dx / length * half;
            leftX.add(xs.get(i) + nx); leftY.add(ys.get(i) + ny);
            rightX.add(xs.get(i) - nx); rightY.add(ys.get(i) - ny);
        }

        outline.moveTo(leftX.get(0), leftY.get(0));
        for (int i = 1; i < count; i++) outline.lineTo(leftX.get(i), leftY.get(i));
        for (int i = count - 1; i >= 0; i--) outline.lineTo(rightX.get(i), rightY.get(i));
        outline.close();
        return outline;
    }
}
