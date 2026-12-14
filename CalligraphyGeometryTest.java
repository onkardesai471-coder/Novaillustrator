package com.nova.vector;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class CalligraphyGeometryTest {
    @Test public void pressureZeroUsesMinimumWidth() {
        assertEquals(2f, CalligraphyGeometry.widthForPressure(0f, 2f, 18f), 0.001f);
    }

    @Test public void pressureOneUsesMaximumWidth() {
        assertEquals(18f, CalligraphyGeometry.widthForPressure(1f, 2f, 18f), 0.001f);
    }

    @Test public void pressureIsClamped() {
        assertEquals(18f, CalligraphyGeometry.widthForPressure(2f, 2f, 18f), 0.001f);
        assertEquals(2f, CalligraphyGeometry.widthForPressure(-1f, 2f, 18f), 0.001f);
    }
}
