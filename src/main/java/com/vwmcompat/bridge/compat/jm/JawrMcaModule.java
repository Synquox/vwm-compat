package com.vwmcompat.bridge.compat.jm;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.neoforged.neoforge.common.NeoForge;

public final class JawrMcaModule {
    private JawrMcaModule() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new JmVillagerHandler());
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered JAWR x MCA handlers.");
        }
    }
}
