package com.intra.lib.fx;

import com.intra.lib.math.Colors;
import com.intra.lib.math.Ease;
import com.intra.lib.render.IntraShaders;
import com.intra.lib.render.ShaderQuads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;

/**
 * Screen-space "dive into an energy core" building blocks (GUI/HUD): the {@code core_orb} sphere that splits into
 * petals, and the full-screen {@code wormhole} tunnel behind it. The owner drives {@code dive} 0..1 and any
 * state machine around it (tunnel hold, exit, abort).
 */
public final class TunnelFx {
    /** Sphere radius inside the orb quad (must match R in core_orb.fsh). */
    public static final float ORB_R = 0.62f;

    private TunnelFx() {}

    /** Petal opening for a dive amount. */
    public static float openFor(float dive) {
        return Ease.smooth(0.0f, 0.55f, dive);
    }

    /** Exponential zoom into the core: 1x .. 60x. */
    public static float zoomFor(float dive) {
        return (float) Math.exp(dive * dive * Math.log(60.0));
    }

    /**
     * Draws the core at (cx,cy) with sphere radius {@code orbPx}, opened and zoomed by {@code dive}.
     * The tunnel is drawn full-screen and masked to the opened aperture, so once the aperture covers the
     * screen it simply becomes the full-screen tunnel (no pop).
     *
     * @return true once the tunnel covers the whole screen
     */
    public static boolean drawCore(GuiGraphics g, int w, int h, float cx, float cy, float orbPx, float dive,
                                   float intensity, int tint) {
        float open = openFor(dive);
        float zoom = zoomFor(dive);
        float focus = Ease.smooth(0.15f, 0.9f, dive);
        float x = Mth.lerp(focus, cx, w * 0.5f);
        float y = Mth.lerp(focus, cy, h * 0.5f);
        float r = orbPx * zoom;
        float hole = r * (0.15f + 0.85f * open) * open;
        float halfDiag = Mth.sqrt(w * w + h * h) * 0.5f + Math.abs(x - w * 0.5f) + Math.abs(y - h * 0.5f);
        boolean covered = hole >= halfDiag;

        if (open > 0.001f) {
            tunnel(g, w, h, x, y, covered ? 0f : hole, 0.3f + 0.7f * dive, 0f, tint, 1f);
        }
        if (!covered && open < 0.995f) {
            ShaderInstance orb = IntraShaders.orb();
            IntraShaders.set(orb, "Open", open);
            ShaderQuads.square(g, orb, ShaderQuads.Blend.ALPHA, x, y, r / ORB_R, Colors.argb(intensity, tint));
            IntraShaders.set(orb, "Open", 0f);
        }
        if (dive > 0.6f) {
            // Speed flash right before crossing in.
            float k = Ease.smooth(0.6f, 1f, dive);
            g.fill(0, 0, w, h, Colors.argb(k * 0.25f, 0xE8FFFF));
        }
        return covered;
    }

    /** Full-screen wormhole. {@code maskPx} 0 = no mask; {@code exit} opens the far side. */
    public static void tunnel(GuiGraphics g, int w, int h, float cx, float cy, float maskPx, float depth, float exit,
                              int tint, float alpha) {
        ShaderInstance s = IntraShaders.wormhole();
        float half = h * 0.5f;
        IntraShaders.set(s, "Aspect", (float) w / h);
        IntraShaders.set(s, "Radius", maskPx <= 0 ? 0f : maskPx / half);
        IntraShaders.set(s, "CenterX", (cx - w * 0.5f) / half);
        IntraShaders.set(s, "CenterY", (cy - h * 0.5f) / half);
        IntraShaders.set(s, "Depth", depth);
        IntraShaders.set(s, "Exit", exit);
        ShaderQuads.quad(g, s, ShaderQuads.Blend.ALPHA, 0, 0, w, h, Colors.argb(alpha, tint));
        ShaderQuads.resetUniforms();
    }
}
