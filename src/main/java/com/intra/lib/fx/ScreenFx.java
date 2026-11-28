package com.intra.lib.fx;

import com.intra.lib.net.ScreenFxPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Server-side entry point to the library's screen effects: sends one player a camera shake or a screen interference
 * (see {@link CameraShake}, {@link ScreenInterference}). Client code can call those classes directly instead.
 */
public final class ScreenFx {
    private ScreenFx() {}

    /** Shakes this player's view: {@code intensity} 0..1, fading over {@code ticks}. */
    public static void shake(ServerPlayer player, float intensity, int ticks) {
        PacketDistributor.sendToPlayer(player, new ScreenFxPayload(ScreenFxPayload.SHAKE, intensity, ticks));
    }

    /** Full-screen technological interference on this player's screen: {@code intensity} 0..1 over {@code ticks}. */
    public static void interference(ServerPlayer player, float intensity, int ticks) {
        PacketDistributor.sendToPlayer(player, new ScreenFxPayload(ScreenFxPayload.INTERFERENCE, intensity, ticks));
    }
}
