package com.vwmcompat.bridge.compat.vjm;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import dev.sterner.witchery.core.api.event.PoppetEvent;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ThreeWayModule {
    private ThreeWayModule() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new ThreeWayEvents());
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Registered three-way handlers.");
        }
    }

    public static final class ThreeWayEvents {
        @SubscribeEvent
        public void onMcaVillagerDeathPoppet(PoppetEvent.DeathProtection event) {
            if (event.getOwner() instanceof VillagerEntityMCA
                    && !VwmCompatConfig.INTEGRATE_POPPETS_AND_GRAVES_FOR_MCA.get()) {
                event.setCanceled(true);
            }
        }
    }
}
