package com.intra.lib.math;

/** Easing and windowing curves shared by every Intra effect. Pure Java, no Minecraft types. */
public final class Ease {
    private Ease() {}

    /** Clamps to 0..1. */
    public static float clamp01(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }

    /** Linear 0..1 between e0 and e1 (clamped). */
    public static float ramp(float e0, float e1, float x) {
        return clamp01((x - e0) / (e1 - e0));
    }

    /** Smoothstep between e0 and e1. */
    public static float smooth(float e0, float e1, float x) {
        float t = ramp(e0, e1, x);
        return t * t * (3f - 2f * t);
    }

    /** Fast start, soft landing; input clamped to 0..1. */
    public static float easeOutCubic(float t) {
        t = clamp01(t);
        float u = 1f - t;
        return 1f - u * u * u;
    }

    /** Overshoots slightly past 1 before settling (no clamping, like the classic Penner curve). */
    public static float easeOutBack(float t) {
        float c1 = 1.70158f, c3 = c1 + 1f;
        float u = t - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }

    /** Posterises 0..1 into {@code n} flat levels (0, 1/(n-1), ... 1), for pixel-art shading. */
    public static float levels(float t, int n) {
        float c = t < 0f ? 0f : Math.min(t, 0.9999f);
        return clamp01((float) Math.floor(c * n) / (n - 1));
    }
}
