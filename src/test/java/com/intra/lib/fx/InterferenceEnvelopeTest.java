package com.intra.lib.fx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterferenceEnvelopeTest {
    @Test
    void decaysToZeroOverItsDuration() {
        InterferenceEnvelope e = new InterferenceEnvelope();
        assertEquals(0f, e.level(0f));
        e.pulse(0.8f, 10);
        assertEquals(0.8f, e.level(0f), 1e-6);
        for (int i = 0; i < 5; i++) e.tick();
        assertEquals(0.8f * 0.25f, e.level(0f), 1e-6);
        for (int i = 0; i < 5; i++) e.tick();
        assertEquals(0f, e.level(0f), 1e-6);
        assertFalse(e.active());
    }

    @Test
    void weakerPulseDoesNotCutAStrongerOne() {
        InterferenceEnvelope e = new InterferenceEnvelope();
        e.pulse(1f, 20);
        e.tick();
        float before = e.level(0f);
        e.pulse(0.2f, 40);
        assertEquals(before, e.level(0f), 1e-6);
        e.pulse(1f, 5); // stronger than what is left: restarts
        assertEquals(1f, e.level(0f), 1e-6);
        assertTrue(e.active());
    }

    @Test
    void ignoresEmptyPulsesAndClamps() {
        InterferenceEnvelope e = new InterferenceEnvelope();
        e.pulse(0f, 10);
        e.pulse(0.5f, 0);
        assertFalse(e.active());
        e.pulse(3f, 4);
        assertEquals(1f, e.level(0f), 1e-6);
        e.reset();
        assertEquals(0f, e.level(0f));
    }
}
