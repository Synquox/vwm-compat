package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.neoforged.neoforge.common.NeoForge;

public final class WerewolvesCompatModule {
    private WerewolvesCompatModule() {
    }

    public static void init() {
        if (ModPresence.hasJawr()) {
            NeoForge.EVENT_BUS.register(new WerewolvesJawrHandler());
        }
        if (ModPresence.hasMca()) {
            NeoForge.EVENT_BUS.register(new WerewolvesMcaHandler());
        }
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered Werewolves addon compatibility handlers.");
        }
    }
}
