package com.intra.lib.client;

import com.intra.lib.fx.CameraShake;
import com.intra.lib.fx.ScreenInterference;
import com.intra.lib.net.ScreenFxPayload;

/** Client side of {@link ScreenFxPayload}. */
public final class ScreenFxClient {
    private ScreenFxClient() {}

    public static void handle(ScreenFxPayload p) {
        switch (p.kind()) {
            case ScreenFxPayload.SHAKE -> CameraShake.shake(p.intensity(), p.ticks());
            case ScreenFxPayload.INTERFERENCE -> ScreenInterference.pulse(p.intensity(), p.ticks());
            default -> {}
        }
    }
}
