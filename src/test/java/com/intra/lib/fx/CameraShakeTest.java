package com.intra.lib.fx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CameraShakeTest {
    @Test
    void offsetIsBoundedAndScalesWithLevel() {
        float max = 0;
        for (int i = 0; i < 2000; i++) {
            for (int axis = 0; axis < 3; axis++) {
                float o = CameraShake.offset(1f, i * 0.37f, axis);
                assertTrue(Math.abs(o) <= CameraShake.MAX_DEGREES + 1e-4f);
                max = Math.max(max, Math.abs(o));
            }
        }
        assertTrue(max > CameraShake.MAX_DEGREES * 0.6f, "a full shake actually moves the view");
        assertEquals(0f, CameraShake.offset(0f, 12.3f, 1), 1e-6f);
        assertEquals(CameraShake.offset(1f, 4f, 2) * 0.5f, CameraShake.offset(0.5f, 4f, 2), 1e-5f);
    }

    @Test
    void axesAreNotInLockstep() {
        int differ = 0;
        for (int i = 0; i < 50; i++) if (Math.abs(CameraShake.offset(1f, i, 0) - CameraShake.offset(1f, i, 1)) > 0.2f) differ++;
        assertTrue(differ > 25);
    }
}
