package com.intra.lib.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

/**
 * Wraps the buffer of a {@code matterDissolve} render type so any model (not only the player) can be dissolved:
 * every vertex colour becomes the dissolve parameters — rgb = the vertex position inside the body box (so the
 * surface patterns stay glued to the body as it moves), alpha = {@link DissolveState#encode} state.
 * Positions are taken in the same camera-relative space the vertices are emitted in; give the body origin
 * (feet centre) in that space, plus the body half-width and height in blocks.
 */
public final class BodyDissolveEncoder implements VertexConsumer {
    private final VertexConsumer delegate;
    private final float ox, oy, oz, halfWidth, height;
    private final int state;
    private float lx, ly, lz;

    public BodyDissolveEncoder(VertexConsumer delegate, float originX, float originY, float originZ,
                               float halfWidth, float height, int state) {
        this.delegate = delegate;
        this.ox = originX;
        this.oy = originY;
        this.oz = originZ;
        this.halfWidth = Math.max(0.05f, halfWidth);
        this.height = Math.max(0.05f, height);
        this.state = Mth.clamp(state, 0, 255);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        lx = x;
        ly = y;
        lz = z;
        delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        delegate.setColor(channel((lx - ox) / (2 * halfWidth) + 0.5f), channel((ly - oy) / height),
                channel((lz - oz) / (2 * halfWidth) + 0.5f), state);
        return this;
    }

    private static int channel(float v) {
        return Mth.clamp(Math.round(v * 255f), 0, 255);
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        delegate.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        delegate.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        delegate.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        delegate.setNormal(x, y, z);
        return this;
    }
}
