package com.intra.lib.fx;

/**
 * How a body drawn by {@link DissolveRenderer} looks this frame: {@code instability} (surface flicker, body
 * intact) and {@code conversion} (collapse toward the focal point and matter conversion). Both 0..1.
 */
public record DissolveState(float instability, float conversion) {
    public static final DissolveState NONE = new DissolveState(0f, 0f);

    /** Alpha values below this byte mean "instability only"; above it, conversion. */
    public static final int CONVERSION_BASE = 38;

    /** True when the body must be drawn through the dissolve pipeline. */
    public boolean active() {
        return instability > 0f || conversion > 0f;
    }

    /** This state packed into the vertex alpha read by the {@code matter_dissolve} shader. */
    public int encoded() {
        return encode(instability, conversion);
    }

    /**
     * Packs a body state into the vertex alpha read by the matter dissolve shader:
     * 0..37 = instability (body intact), 38..255 = conversion 0..1.
     */
    public static int encode(float instability, float conversion) {
        if (conversion > 0f) return CONVERSION_BASE + Math.round(clamp01(conversion) * (255 - CONVERSION_BASE));
        return Math.round(clamp01(instability) * (CONVERSION_BASE - 1));
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }
}
