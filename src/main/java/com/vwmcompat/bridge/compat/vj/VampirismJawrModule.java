package com.vwmcompat.bridge.compat.vj;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

public final class VampirismJawrModule {
    private VampirismJawrModule() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new VjOwnershipAndBloodHandler());
        NeoForge.EVENT_BUS.register(new VjProtectionAndCurseHandler());
        NeoForge.EVENT_BUS.register(new VjCombatAndWorldHandler());

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(new VjClientHandler());
        }

        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered Vampirism x JAWR handlers.");
        }
    }
}
