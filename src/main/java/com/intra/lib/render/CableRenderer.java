package com.intra.lib.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Procedural cables between two moving points: a square-section tube swept along a quadratic Bezier whose middle
 * sags with gravity and slack, and sways with a small travelling oscillation. Tension pulls the curve straight
 * (tension 1 = taut, 0 = full sag). Drawn into any entity-format buffer (e.g. {@code RenderType.entitySolid} with
 * {@link IntraRenderTypes#WHITE}); an optional emissive core can be added with {@link #drawGlow}.
 *
 * <p>Points are in the space of the given pose (normally camera-relative world space).
 */
public final class CableRenderer {
    private CableRenderer() {}

    /** Visual style of a cable. */
    public record Style(float thickness, int argb, int segments, float maxSag) {
        public static final Style DEFAULT = new Style(0.05f, 0xFF16171A, 10, 0.35f);
    }

    /**
     * Draws one cable.
     *
     * @param tension 0..1 (0 = loose, sags by {@code style.maxSag * length}; 1 = straight)
     * @param time    seconds, drives the sway
     * @param seed    per-cable phase so neighbouring cables do not move in unison
     */
    public static void draw(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Style style, float tension,
                            float time, float seed, int packedLight) {
        int n = Math.max(2, style.segments());
        double len = a.distanceTo(b);
        if (len < 1e-4) return;
        Vec3 mid = a.add(b).scale(0.5);
        float slack = 1f - Mth.clamp(tension, 0f, 1f);
        double sag = style.maxSag() * len * slack;
        Vec3 dir = b.subtract(a).normalize();
        Vec3 side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-6) side = new Vec3(1, 0, 0);
        side = side.normalize();
        double sway = (0.04 + 0.12 * slack) * len * Mth.sin(time * 2.3f + seed);
        Vec3 ctrl = mid.add(0, -sag * 2, 0).add(side.scale(sway));

        Vec3[] pts = new Vec3[n + 1];
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            double u = 1 - t;
            // travelling ripple along the cable, fading at the attached ends
            double ripple = Math.sin(t * Math.PI) * 0.02 * len * slack * Math.sin(time * 6f - t * 9 + seed);
            pts[i] = a.scale(u * u).add(ctrl.scale(2 * u * t)).add(b.scale(t * t)).add(side.scale(ripple));
        }
        float r = style.thickness() * 0.5f;
        for (int i = 0; i < n; i++) tubeSegment(vc, pose, pts[i], pts[i + 1], r, style.argb(), packedLight);
    }

    /** Thin additive core along the same curve (draw into an additive/emissive buffer after {@link #draw}). */
    public static void drawGlow(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, float width, int argb,
                                Vec3 cameraRight, Vec3 cameraUp) {
        Vec3 d = b.subtract(a);
        Vec3 n = d.cross(cameraRight.cross(cameraUp)).normalize().scale(width * 0.5);
        if (!Double.isFinite(n.x)) return;
        quad(vc, pose, a.add(n), a.subtract(n), b.subtract(n), b.add(n), argb);
    }

    private static void tubeSegment(VertexConsumer vc, PoseStack.Pose pose, Vec3 p, Vec3 q, float r, int argb, int light) {
        Vec3 d = q.subtract(p);
        if (d.lengthSqr() < 1e-10) return;
        Vec3 f = d.normalize();
        Vec3 up = Math.abs(f.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 s = f.cross(up).normalize().scale(r);
        Vec3 u = s.cross(f).normalize().scale(r);
        Vec3[] ring = {s.add(u), s.subtract(u), s.scale(-1).subtract(u), s.scale(-1).add(u)};
        for (int k = 0; k < 4; k++) {
            Vec3 c0 = ring[k], c1 = ring[(k + 1) % 4];
            Vec3 normal = c0.add(c1).normalize();
            face(vc, pose, p.add(c0), p.add(c1), q.add(c1), q.add(c0), normal, argb, light);
        }
    }

    private static void face(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 n, int argb, int light) {
        Vector3f nn = pose.transformNormal((float) n.x, (float) n.y, (float) n.z, new Vector3f());
        vertex(vc, pose, a, 0, 0, argb, light, nn);
        vertex(vc, pose, b, 1, 0, argb, light, nn);
        vertex(vc, pose, c, 1, 1, argb, light, nn);
        vertex(vc, pose, d, 0, 1, argb, light, nn);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, Vec3 p, float u, float v, int argb, int light, Vector3f n) {
        vc.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(argb).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int argb) {
        for (Vec3 p : new Vec3[]{a, b, c, d}) vc.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(argb);
    }
}
