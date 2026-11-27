package com.intra.lib.math;

import com.intra.lib.fx.DissolveState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EaseColorsTest {
    @Test
    void smoothAndRampStayInRange() {
        assertEquals(0f, Ease.smooth(0.2f, 0.8f, 0f));
        assertEquals(1f, Ease.smooth(0.2f, 0.8f, 1f));
        assertEquals(0.5f, Ease.smooth(0f, 1f, 0.5f), 1e-6);
        assertEquals(0.25f, Ease.ramp(0f, 4f, 1f), 1e-6);
        assertEquals(1f, Ease.easeOutCubic(2f));
        assertEquals(1f, Ease.easeOutBack(1f), 1e-6);
    }

    @Test
    void levelsPosterise() {
        assertEquals(0f, Ease.levels(0.1f, 4));
        assertEquals(1f / 3f, Ease.levels(0.3f, 4), 1e-6);
        assertEquals(1f, Ease.levels(1f, 4));
    }

    @Test
    void colourPacking() {
        assertEquals(0xFF33F0FF, Colors.argb(1f, 0x33F0FF));
        assertEquals(0x0033F0FF, Colors.argb(-1f, 0xFF33F0FF));
        assertEquals(0x8011_2233, Colors.fade(0xFF112233, 0.5f + 1f / 510f));
        assertEquals(0xFF000000 | 0x7F7F7F, Colors.lerpColor(0xFF000000, 0xFFFFFFFF, 0.5f));
        assertEquals(0x7F7F7F, Colors.lerpRgb(0x000000, 0xFFFFFF, 0.5f));
    }

    @Test
    void dissolveEncodingSplitsInstabilityAndConversion() {
        assertEquals(0, DissolveState.encode(0f, 0f));
        assertEquals(DissolveState.CONVERSION_BASE - 1, DissolveState.encode(1f, 0f));
        assertTrue(DissolveState.encode(1f, 0.001f) >= DissolveState.CONVERSION_BASE);
        assertEquals(255, DissolveState.encode(0f, 1f));
        assertFalse(DissolveState.NONE.active());
        assertTrue(new DissolveState(0f, 0.2f).active());
    }
}
