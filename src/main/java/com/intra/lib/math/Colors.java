package com.intra.lib.math;

/** Packed-colour helpers (0xAARRGGBB / 0xRRGGBB). Pure Java, no Minecraft types. */
public final class Colors {
    private Colors() {}

    /** Combines an alpha 0..1 (clamped) with an RGB colour. */
    public static int argb(float a, int rgb) {
        return (Math.round(Ease.clamp01(a) * 255f) << 24) | (rgb & 0xFFFFFF);
    }

    /** Multiplies the alpha of an ARGB colour by {@code k} (0..1). */
    public static int fade(int argb, float k) {
        int a = (argb >>> 24) & 255;
        return (Math.round(a * Ease.clamp01(k)) << 24) | (argb & 0xFFFFFF);
    }

    /** Linear blend of two ARGB colours, alpha included. */
    public static int lerpColor(int c0, int c1, float t) {
        t = Ease.clamp01(t);
        int a = (int) lerp(t, (c0 >>> 24) & 255, (c1 >>> 24) & 255);
        int r = (int) lerp(t, (c0 >> 16) & 255, (c1 >> 16) & 255);
        int g = (int) lerp(t, (c0 >> 8) & 255, (c1 >> 8) & 255);
        int b = (int) lerp(t, c0 & 255, c1 & 255);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Linear blend of two RGB colours; the result has no alpha. */
    public static int lerpRgb(int c0, int c1, float t) {
        t = Ease.clamp01(t);
        int r = (int) lerp(t, (c0 >> 16) & 255, (c1 >> 16) & 255);
        int g = (int) lerp(t, (c0 >> 8) & 255, (c1 >> 8) & 255);
        int b = (int) lerp(t, c0 & 255, c1 & 255);
        return (r << 16) | (g << 8) | b;
    }

    private static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }
}
