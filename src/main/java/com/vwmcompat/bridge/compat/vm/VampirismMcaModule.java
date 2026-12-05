package com.vwmcompat.bridge.compat.vm;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.neoforged.neoforge.common.NeoForge;

public final class VampirismMcaModule {
    private VampirismMcaModule() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new VmVillagerHandler());
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered Vampirism x MCA handlers.");
        }
    }
}
