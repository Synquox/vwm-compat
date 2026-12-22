package com.vwmcompat.bridge;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.command.VwmCompatCommands;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(VwmCompatMod.MOD_ID)
public final class VwmCompatMod {
    public static final String MOD_ID = "vwm_compat";
    public static final Logger LOGGER = LoggerFactory.getLogger("VWM Compat");

    public VwmCompatMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, VwmCompatConfig.SPEC);
        VwmCompatAttachments.register(modEventBus);
        BridgeAdapters.registerEarlyModBus(modEventBus);

        modEventBus.addListener(this::onCommonSetup);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(VwmCompatCommands::onRegisterCommands);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        BridgeAdapters.initAll();
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            LOGGER.info("VWM Compat initialized [{}]", ModPresence.summary());
            logModuleStatus("Vampirism x JAWR", ModPresence.hasVampirismAndJawr());
            logModuleStatus("Vampirism x MCA", ModPresence.hasVampirismAndMca());
            logModuleStatus("JAWR x MCA", ModPresence.hasJawrAndMca());
            logModuleStatus("Three-Way", ModPresence.hasAllThree());
            logModuleStatus("Addon: Werewolves", ModPresence.hasWerewolves());
            logModuleStatus("Addon: JAWR Forbidden Magic", ModPresence.hasForbiddenMagic());

            if (ModPresence.hasCompanionMcaVamp() || ModPresence.hasCompanionVampIntegrations()) {
                LOGGER.info("Found another MCA/vampire compat mod, deferring overlapping rules.");
            }
        }
    }

    private static void logModuleStatus(String name, boolean active) {
        if (active) {
            LOGGER.info("Module ACTIVE: {}", name);
        } else {
            LOGGER.info("Module SKIPPED (missing target mod): {}", name);
        }
    }

    private void onServerStarted(ServerStartedEvent event) {
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            LOGGER.info("VWM Compat server ready [{}]", ModPresence.summary());
        }
    }
}
