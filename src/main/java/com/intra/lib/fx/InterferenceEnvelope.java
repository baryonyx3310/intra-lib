package com.intra.lib.fx;

/**
 * Intensity over time of a screen interference: pulses stack by maximum (a weaker pulse never cuts a stronger
 * one short) and decay quadratically to zero over their duration. Pure state, unit tested.
 */
public final class InterferenceEnvelope {
    private float peak;
    private int life;
    private int age;

    /** Starts a pulse of the given intensity (0..1) lasting {@code ticks}. */
    public void pulse(float intensity, int ticks) {
        intensity = Math.max(0f, Math.min(1f, intensity));
        if (ticks <= 0 || intensity <= 0f) return;
        // Keep the current pulse if it is still stronger than the new one will ever be.
        if (level(0f) >= intensity) return;
        peak = intensity;
        life = ticks;
        age = 0;
    }

    public void tick() {
        if (age < life) age++;
    }

    public void reset() {
        peak = 0f;
        life = 0;
        age = 0;
    }

    /** Current intensity, interpolated inside the tick. */
    public float level(float partialTick) {
        if (life <= 0) return 0f;
        float t = Math.min(1f, (age + partialTick) / life);
        float k = 1f - t;
        return peak * k * k;
    }

    public boolean active() {
        return life > 0 && age < life;
    }
}
