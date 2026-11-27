package com.intra.lib.fx;

import com.intra.lib.IntraLib;
import com.intra.lib.render.IntraShaders;
import com.intra.lib.render.SceneCopy;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.joml.Matrix4f;

/**
 * Full-screen technological interference: horizontal tearing, block glitches, chromatic split and scanlines over
 * the finished frame (shader {@code intralib:interference}, sampling a {@link SceneCopy}). Any mod triggers it with
 * {@link #pulse}; the library ticks it and draws it as its own GUI layer above everything, so consumers register
 * nothing. Costs nothing while inactive. Without the shader (driver refusal) it degrades to faint tear bars.
 */
public final class ScreenInterference {
    public static final ResourceLocation LAYER_ID = ResourceLocation.fromNamespaceAndPath(IntraLib.MOD_ID, "interference");

    private static final InterferenceEnvelope ENVELOPE = new InterferenceEnvelope();
    private static float seed;

    private ScreenInterference() {}

    /** Triggers (or strengthens) an interference of {@code intensity} (0..1) that fades out over {@code ticks}. */
    public static void pulse(float intensity, int ticks) {
        ENVELOPE.pulse(intensity, ticks);
        seed = (seed + 0.618034f) % 1f;
    }

    public static void reset() {
        ENVELOPE.reset();
    }

    public static boolean active() {
        return ENVELOPE.active();
    }

    // ------------------------------------------------------------------ library hooks

    public static void onClientTick(ClientTickEvent.Post event) {
        ENVELOPE.tick();
    }

    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER_ID, ScreenInterference::render);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        float level = ENVELOPE.level(delta.getGameTimeDeltaPartialTick(false));
        if (level < 0.01f) return;
        g.flush();
        ShaderInstance shader = IntraShaders.interference();
        if (shader == null || !SceneCopy.capture()) {
            fallback(g, level);
            return;
        }
        IntraShaders.set(shader, "Intensity", level);
        IntraShaders.set(shader, "Seed", seed);
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, SceneCopy.textureId());
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        Matrix4f m = g.pose().last().pose();
        float w = g.guiWidth(), h = g.guiHeight();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        // The copy is a framebuffer texture: v = 0 is the bottom of the screen.
        b.addVertex(m, 0, h, 0).setUv(0, 0).setColor(-1);
        b.addVertex(m, w, h, 0).setUv(1, 0).setColor(-1);
        b.addVertex(m, w, 0, 0).setUv(1, 1).setColor(-1);
        b.addVertex(m, 0, 0, 0).setUv(0, 1).setColor(-1);
        MeshData mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /** Shader-less degradation: a few translucent offset bars. */
    private static void fallback(GuiGraphics g, float level) {
        int w = g.guiWidth(), h = g.guiHeight();
        int bars = 2 + (int) (level * 5);
        long frame = System.currentTimeMillis() / 50;
        for (int i = 0; i < bars; i++) {
            long hsh = (frame * 31 + i * 0x9E3779B97F4A7C15L) * 0x632BE59BD9B4E019L;
            int y = (int) ((hsh >>> 33) % Math.max(1, h));
            int bh = 1 + (int) ((hsh >>> 20) & 3);
            int a = (int) (level * 70);
            g.fill(0, y, w, y + bh, (a << 24) | ((hsh & 1) == 0 ? 0xFF3030 : 0x30E0FF));
        }
    }
}
