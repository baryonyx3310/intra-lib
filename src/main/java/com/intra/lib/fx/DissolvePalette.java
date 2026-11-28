package com.intra.lib.fx;

import com.intra.lib.render.IntraShaders;
import net.minecraft.client.renderer.ShaderInstance;

/**
 * Energy colours of the matter dissolve shader for one render type ({@code IntraRenderTypes.matterDissolve(texture,
 * palette)}): A = main energy, B = hot fronts, C = rare accent flicker. {@link #DEFAULT} is the original
 * cyan/white/violet, so existing users are unaffected.
 */
public record DissolvePalette(String id, int a, int b, int c) {
    public static final DissolvePalette DEFAULT = new DissolvePalette("default", 0x33F0FF, 0xCFFBFF, 0x9E6BFF);

    /** Uploads the palette to the dissolve program (no-op on the vanilla fallback). */
    public void apply() {
        ShaderInstance s = IntraShaders.dissolveOrNull();
        if (s == null) return;
        set(s, "EnergyA", a);
        set(s, "EnergyB", b);
        set(s, "EnergyC", c);
    }

    private static void set(ShaderInstance s, String name, int rgb) {
        s.safeGetUniform(name).set(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f);
    }
}
