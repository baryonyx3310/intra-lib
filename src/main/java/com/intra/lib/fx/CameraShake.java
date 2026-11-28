package com.intra.lib.fx;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Camera shake: a short, decaying jolt of the view (yaw, pitch and roll), for impacts and scares. Any mod triggers
 * it with {@link #shake} (client) or {@link ScreenFx#shake} (from the server); the library ticks and applies it.
 * Pulses stack by maximum like {@link InterferenceEnvelope}. Costs nothing while inactive.
 */
public final class CameraShake {
    /** Peak angle (degrees) of a full-intensity shake. */
    public static final float MAX_DEGREES = 3.2f;

    private static final InterferenceEnvelope ENVELOPE = new InterferenceEnvelope();
    private static int clock;

    private CameraShake() {}

    /** Shakes the view with {@code intensity} (0..1), fading out over {@code ticks}. */
    public static void shake(float intensity, int ticks) {
        ENVELOPE.pulse(intensity, ticks);
    }

    public static void reset() {
        ENVELOPE.reset();
    }

    /**
     * Angular offset (degrees) of one axis at {@code time} ticks for a shake of the given level: a mix of three
     * incommensurate sines, so it never looks periodic, bounded by {@code level * MAX_DEGREES}. Pure.
     */
    public static float offset(float level, float time, int axis) {
        float p = axis * 2.17f;
        float n = (float) (Math.sin(time * 2.9 + p) * 0.5 + Math.sin(time * 5.3 + p * 1.7) * 0.3 + Math.sin(time * 9.1 + p * 0.6) * 0.2);
        return level * MAX_DEGREES * n;
    }

    // ------------------------------------------------------------------ library hooks

    public static void onClientTick(ClientTickEvent.Post event) {
        ENVELOPE.tick();
        clock++;
    }

    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!ENVELOPE.active()) return;
        float pt = (float) event.getPartialTick();
        float level = ENVELOPE.level(pt);
        if (level <= 0f) return;
        float t = clock + pt;
        event.setYaw(event.getYaw() + offset(level, t, 0));
        event.setPitch(event.getPitch() + offset(level, t, 1));
        event.setRoll(event.getRoll() + offset(level, t, 2) * 0.6f);
    }
}
