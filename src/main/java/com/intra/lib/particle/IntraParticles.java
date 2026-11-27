package com.intra.lib.particle;

import com.intra.lib.IntraLib;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Intra Lib glow particle family (textures in assets/intralib/textures/particle). */
public final class IntraParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(Registries.PARTICLE_TYPE, IntraLib.MOD_ID);

    /** Velocity-stretched energy streak. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SPARK = REGISTER.register("spark", () -> new SimpleParticleType(false));
    /** Soft glowing mote that drifts and fades. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MOTE = REGISTER.register("mote", () -> new SimpleParticleType(false));
    /** Spinning hexagonal fragment used for (de)materialisation. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHARD = REGISTER.register("shard", () -> new SimpleParticleType(true));
    /** Flat expanding ground ring. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHOCK_RING = REGISTER.register("shock_ring", () -> new SimpleParticleType(true));

    private IntraParticles() {}
}
