package com.intra.lib.net;

import com.intra.lib.IntraLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server → one player: play a library screen effect ({@link #SHAKE} or {@link #INTERFERENCE}). */
public record ScreenFxPayload(int kind, float intensity, int ticks) implements CustomPacketPayload {
    public static final int SHAKE = 0, INTERFERENCE = 1;

    public static final Type<ScreenFxPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(IntraLib.MOD_ID, "screen_fx"));
    public static final StreamCodec<ByteBuf, ScreenFxPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ScreenFxPayload::kind,
            ByteBufCodecs.FLOAT, ScreenFxPayload::intensity,
            ByteBufCodecs.VAR_INT, ScreenFxPayload::ticks,
            ScreenFxPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
