package com.intra.lib.client;

import com.intra.lib.fx.DissolveRenderer;
import com.intra.lib.fx.ScreenInterference;
import com.intra.lib.particle.IntraParticleSpawns;
import com.intra.lib.render.IntraShaders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only hooks of the library. Dependent mods do not need to register any of these themselves. */
public final class IntraLibClient {
    private IntraLibClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(IntraShaders::register);
        modBus.addListener(IntraParticleSpawns::register);
        modBus.addListener(ScreenInterference::registerLayer);
        NeoForge.EVENT_BUS.addListener(DissolveRenderer::onRenderPlayer);
        NeoForge.EVENT_BUS.addListener(ScreenInterference::onClientTick);
        NeoForge.EVENT_BUS.addListener(com.intra.lib.fx.CameraShake::onClientTick);
        NeoForge.EVENT_BUS.addListener(com.intra.lib.fx.CameraShake::onCameraAngles);
    }
}
