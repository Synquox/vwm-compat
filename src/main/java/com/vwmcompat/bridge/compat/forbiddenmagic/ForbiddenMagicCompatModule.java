package com.vwmcompat.bridge.compat.forbiddenmagic;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.neoforged.neoforge.common.NeoForge;

public final class ForbiddenMagicCompatModule {
    private ForbiddenMagicCompatModule() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new ForbiddenMagicHandler());
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered JAWR Forbidden Magic addon compatibility handlers.");
        }
    }
}
