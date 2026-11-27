package com.intra.lib.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * World-space energy geometry in POSITION_TEX_COLOR quads, for {@link IntraRenderTypes#FIELD} (rings, columns,
 * beams: u runs along the ribbon, v across) and {@link IntraRenderTypes#RIFT} / {@link IntraRenderTypes#ORB}
 * (billboards with UV 0..1). Coordinates are world positions; pass the matrix already translated by -camera.
 */
public final class RibbonGeometry {
    private RibbonGeometry() {}

    /** Moves a lens centre toward the camera so it sits in front of the body it bends. */
    public static Vec3 towardCamera(Vec3 p, Vec3 cam, double by) {
        Vec3 d = cam.subtract(p);
        double len = d.length();
        return len < 1e-3 ? p : p.add(d.scale(Math.min(by, len * 0.5) / len));
    }

    /** Horizontal ribbon arc (u along, v across). */
    public static void arc(VertexConsumer vc, Matrix4f m, Vec3 c, float r, float w, float a0, float a1, int argb, int seg) {
        // Straight segments, eight per full turn: octagonal rings built like blocks.
        seg = Math.max(1, Math.round(8f * (a1 - a0) / Mth.TWO_PI));
        float r0 = r - w * 0.5f, r1 = r + w * 0.5f;
        float len = (a1 - a0) * r * 2f;
        for (int i = 0; i < seg; i++) {
            float t0 = a0 + (a1 - a0) * i / seg, t1 = a0 + (a1 - a0) * (i + 1) / seg;
            float u0 = len * i / seg, u1 = len * (i + 1) / seg;
            float c0 = Mth.cos(t0), s0 = Mth.sin(t0), c1 = Mth.cos(t1), s1 = Mth.sin(t1);
            vc.addVertex(m, (float) c.x + c0 * r0, (float) c.y, (float) c.z + s0 * r0).setUv(u0, 0).setColor(argb);
            vc.addVertex(m, (float) c.x + c0 * r1, (float) c.y, (float) c.z + s0 * r1).setUv(u0, 1).setColor(argb);
            vc.addVertex(m, (float) c.x + c1 * r1, (float) c.y, (float) c.z + s1 * r1).setUv(u1, 1).setColor(argb);
            vc.addVertex(m, (float) c.x + c1 * r0, (float) c.y, (float) c.z + s1 * r0).setUv(u1, 0).setColor(argb);
        }
    }

    public static void flatRing(VertexConsumer vc, Matrix4f m, Vec3 c, float r, float w, int argb, float spin, int seg) {
        arc(vc, m, c, r, w, spin, spin + Mth.TWO_PI, argb, seg);
    }

    /** Tall square column whose colour fades from the base to the top (the orbital beam). */
    public static void columnFade(VertexConsumer vc, Matrix4f m, Vec3 base, float r, float h, int bottom, int top) {
        if (h <= 0.01f) return;
        for (int i = 0; i < 4; i++) {
            float t0 = Mth.TWO_PI * (i + 0.5f) / 4, t1 = Mth.TWO_PI * (i + 1.5f) / 4;
            float x0 = (float) base.x + Mth.cos(t0) * r, z0 = (float) base.z + Mth.sin(t0) * r;
            float x1 = (float) base.x + Mth.cos(t1) * r, z1 = (float) base.z + Mth.sin(t1) * r;
            float y0 = (float) base.y, y1 = y0 + h;
            // u runs up the column (one unit per block), so the shader's flow rises toward the sky.
            vc.addVertex(m, x0, y0, z0).setUv(0, 0).setColor(bottom);
            vc.addVertex(m, x1, y0, z1).setUv(0, 1).setColor(bottom);
            vc.addVertex(m, x1, y1, z1).setUv(h, 1).setColor(top);
            vc.addVertex(m, x0, y1, z0).setUv(h, 0).setColor(top);
        }
    }

    /** Camera-facing ribbon between two points with a slight live wobble. */
    public static void beam(VertexConsumer vc, Matrix4f m, Vec3 cam, Vec3 a, Vec3 b, float width, int argb, float seconds) {
        int seg = 10;
        Vec3 dir = b.subtract(a);
        double len = dir.length();
        if (len < 1.0e-3) return;
        Vec3 n = dir.normalize();
        Vec3 prev = a;
        Vec3 prevSide = side(cam, a, n, width);
        for (int i = 1; i <= seg; i++) {
            float t = (float) i / seg;
            float wob = Mth.sin(seconds * 9f + t * 7f) * 0.06f * Mth.sin(t * Mth.PI);
            wob = Math.round(wob * 16f) / 16f; // wobble in whole block-pixels
            Vec3 p = a.add(dir.scale(t)).add(0, wob, 0);
            Vec3 s = side(cam, p, n, width);
            float u0 = (float) (len * (i - 1) / seg) * 2f, u1 = (float) (len * i / seg) * 2f;
            vc.addVertex(m, (float) (prev.x - prevSide.x), (float) (prev.y - prevSide.y), (float) (prev.z - prevSide.z)).setUv(u0, 0).setColor(argb);
            vc.addVertex(m, (float) (prev.x + prevSide.x), (float) (prev.y + prevSide.y), (float) (prev.z + prevSide.z)).setUv(u0, 1).setColor(argb);
            vc.addVertex(m, (float) (p.x + s.x), (float) (p.y + s.y), (float) (p.z + s.z)).setUv(u1, 1).setColor(argb);
            vc.addVertex(m, (float) (p.x - s.x), (float) (p.y - s.y), (float) (p.z - s.z)).setUv(u1, 0).setColor(argb);
            prev = p;
            prevSide = s;
        }
    }

    public static Vec3 side(Vec3 cam, Vec3 p, Vec3 n, float width) {
        Vec3 toCam = cam.subtract(p);
        Vec3 s = n.cross(toCam);
        double l = s.length();
        return l < 1.0e-5 ? new Vec3(width * 0.5, 0, 0) : s.scale(width * 0.5 / l);
    }

    public static void billboard(VertexConsumer vc, Matrix4f m, Vec3 c, Vector3f right, Vector3f up, float size, int argb) {
        float x = (float) c.x, y = (float) c.y, z = (float) c.z;
        float rx = right.x * size, ry = right.y * size, rz = right.z * size;
        float ux = up.x * size, uy = up.y * size, uz = up.z * size;
        vc.addVertex(m, x - rx - ux, y - ry - uy, z - rz - uz).setUv(0, 1).setColor(argb);
        vc.addVertex(m, x + rx - ux, y + ry - uy, z + rz - uz).setUv(1, 1).setColor(argb);
        vc.addVertex(m, x + rx + ux, y + ry + uy, z + rz + uz).setUv(1, 0).setColor(argb);
        vc.addVertex(m, x - rx + ux, y - ry + uy, z - rz + uz).setUv(0, 0).setColor(argb);
    }
}