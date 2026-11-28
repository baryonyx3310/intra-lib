package com.intra.lib.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import com.intra.lib.IntraLib;

import com.intra.lib.fx.DissolvePalette;

import java.util.HashMap;
import java.util.Map;

/**
 * World render types for the custom shaders. All are depth-tested but do not write depth, so glows layer
 * over geometry behind them without punching holes. Per-instance parameters travel in the vertex colour.
 */
public final class IntraRenderTypes {
    private IntraRenderTypes() {}

    /** Plain white texture bound by the shader render types, so the vanilla fallback shader never samples
     *  whatever texture happens to be bound (font, block atlas) if one of our programs fails to compile. */
    public static final net.minecraft.resources.ResourceLocation WHITE =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(IntraLib.MOD_ID, "textures/misc/white.png");

    private static RenderStateShard.TextureStateShard white() {
        return new RenderStateShard.TextureStateShard(WHITE, false, false);
    }

    /** Plasma core sphere billboards (translucent). */
    public static final RenderType ORB = RenderType.create("intralib_orb", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 1024, false, true, RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(IntraShaders::orb))
                    .setTextureState(white())
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    /** Energy ribbons, rings and columns (additive). */
    public static final RenderType FIELD = RenderType.create("intralib_field", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 8192, false, true, RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(IntraShaders::field))
                    .setTextureState(white())
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    /** Flat emissive surfaces (LEDs, lenses, filaments): additive vertex colour, unaffected by light. */
    public static final RenderType EMISSIVE = RenderType.create("intralib_emissive", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 2048, false, false, RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    /** Spatial rift billboards (translucent, darkens its centre). */
    public static final RenderType RIFT = RenderType.create("intralib_rift", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 512, false, true, RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(IntraShaders::rift))
                    .setTextureState(white())
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    /** Quantum fluctuation fragments: crossed planes, additive, shapes drawn by the shader. */
    public static final RenderType FRAGMENT = RenderType.create("intralib_fragment", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 16384, false, false, RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(IntraShaders::fragment))
                    .setTextureState(white())
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    private static final Map<ResourceLocation, RenderType> DISSOLVE = new HashMap<>();

    /**
     * A body texture redrawn by the matter dissolve shader: cutout, lit and depth-writing like the vanilla
     * entity types, with the dissolve parameters in the vertex colour. One cached type per texture.
     */
    public static RenderType matterDissolve(ResourceLocation texture) {
        return DISSOLVE.computeIfAbsent(texture, t -> RenderType.create("intralib_matter_dissolve",
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(IntraShaders::dissolve))
                        .setTextureState(new RenderStateShard.TextureStateShard(t, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .createCompositeState(true)));
    }

    private static final Map<String, RenderType> DISSOLVE_PALETTE = new HashMap<>();

    /**
     * {@link #matterDissolve(ResourceLocation)} with its own energy colours. Each (texture, palette) pair is a
     * separate render type that uploads the palette when its batch is drawn and restores the default after, so
     * several mods can dissolve bodies in different colours in the same frame.
     */
    public static RenderType matterDissolve(ResourceLocation texture, DissolvePalette palette) {
        if (palette == null || palette == DissolvePalette.DEFAULT) return matterDissolve(texture);
        return DISSOLVE_PALETTE.computeIfAbsent(texture + "#" + palette.id(), k -> {
            RenderType base = matterDissolve(texture);
            return new RenderType("intralib_matter_dissolve_" + palette.id(), base.format(), base.mode(), base.bufferSize(),
                    true, false, () -> { base.setupRenderState(); palette.apply(); },
                    () -> { DissolvePalette.DEFAULT.apply(); base.clearRenderState(); }) {};
        });
    }
}
