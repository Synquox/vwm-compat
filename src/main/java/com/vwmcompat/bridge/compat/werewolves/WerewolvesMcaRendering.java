package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class WerewolvesMcaRendering {
    private WerewolvesMcaRendering() {
    }

    public static boolean shouldUseVanillaRenderer(UUID playerId) {
        if (!VwmCompatConfig.FIX_WEREWOLVES_MCA_PLAYER_RENDERER.get()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return false;
        }
        Player player = minecraft.level.getPlayerByUUID(playerId);
        return player != null && BridgeAdapters.werewolves().isTransformedWerewolf(player);
    }
}
