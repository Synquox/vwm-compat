package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.werewolves.common.config.ModConfig;
import net.conczin.mca.Config;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MCA replaces the vanilla player model with its own model, while Werewolves hides the model of
 * transformed players, leaving transformed werewolves invisible. The actual per-player fix lives in
 * {@code com.vwmcompat.bridge.mixin.wm.WerewolvesMcaPlayerRenderMixin}; this client listener removes
 * the broad {@code playerRendererBlacklist} workaround that earlier builds wrote and silences
 * Werewolves' outdated one-time MCA warning.
 */
public final class WerewolvesMcaRendererFix {
    private static final String BLOCK_PLAYER = "block_player";

    private WerewolvesMcaRendererFix() {
    }

    public static void registerModBus(IEventBus modEventBus) {
        if (FMLEnvironment.getDist() != Dist.CLIENT) {
            return;
        }
        modEventBus.addListener(WerewolvesMcaRendererFix::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(WerewolvesMcaRendererFix::apply);
    }

    private static void apply() {
        if (!VwmCompatConfig.FIX_WEREWOLVES_MCA_PLAYER_RENDERER.get()) {
            return;
        }

        removeGlobalBlacklist();
        suppressStaleWarning();
    }

    private static void removeGlobalBlacklist() {
        Config config = Config.getInstance();
        if (config.playerRendererBlacklist == null) {
            return;
        }

        Map<String, String> updated = new LinkedHashMap<>(config.playerRendererBlacklist);
        if (!BLOCK_PLAYER.equals(updated.get(ModPresence.WEREWOLVES_ID))) {
            return;
        }

        updated.remove(ModPresence.WEREWOLVES_ID);
        config.playerRendererBlacklist = updated;
        try {
            config.save();
        } catch (RuntimeException e) {
            VwmCompatMod.LOGGER.warn("Could not save MCA's config after removing the broad Werewolves renderer block.", e);
            return;
        }
        if (VwmCompatConfig.ENABLE_BRIDGE_LOGS.get()) {
            VwmCompatMod.LOGGER.info("Removed the broad {}=block_player entry from MCA's playerRendererBlacklist; only transformed werewolves skip MCA's player model now.",
                    ModPresence.WEREWOLVES_ID);
        }
    }

    private static void suppressStaleWarning() {
        try {
            ModConfig.client().mcaMessage.set(true);
        } catch (RuntimeException e) {
            VwmCompatMod.LOGGER.debug("Could not suppress Werewolves' one-time MCA warning.", e);
        }
    }
}
