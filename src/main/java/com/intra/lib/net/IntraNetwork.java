package com.intra.lib.net;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** The library's own packets. Registered by {@code IntraLib}; dependent mods register nothing. */
public final class IntraNetwork {
    private IntraNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1").optional();
        // the handler class is client-only; the lambda loads it only when a packet arrives on the client
        r.playToClient(ScreenFxPayload.TYPE, ScreenFxPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.intra.lib.client.ScreenFxClient.handle(p)));
    }
}
