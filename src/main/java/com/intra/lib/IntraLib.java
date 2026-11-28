package com.intra.lib;

import com.intra.lib.particle.IntraParticles;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Intra Lib: shared graphics/VFX engine for Intra mods. It owns the shaders, render types, glow particles and
 * client hooks; dependent mods only call its API (see the packages {@code render}, {@code fx}, {@code particle},
 * {@code gui}, {@code math}, {@code sound} and {@code net}).
 */
@Mod(IntraLib.MOD_ID)
public final class IntraLib {
    public static final String MOD_ID = "intralib";
    public static final Logger LOGGER = LogUtils.getLogger();

    public IntraLib(IEventBus modBus) {
        // Particle types are a synced registry, so they are registered on both sides.
        IntraParticles.REGISTER.register(modBus);
        modBus.addListener(com.intra.lib.net.IntraNetwork::register);
        if (FMLEnvironment.dist.isClient()) {
            com.intra.lib.client.IntraLibClient.init(modBus);
        }
    }
}
