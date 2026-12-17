package com.vwmcompat.bridge.mixin.fm;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import dev.sterner.witchery_forbidden_magic.feature.affliction.lich.LichdomLeveling;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LichdomLeveling.class)
public abstract class LichdomLevelingMixin {
    @Inject(method = "setLevel", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$blockLichdomForFactions(ServerPlayer player, int level, CallbackInfo ci) {
        if (level <= 0 || VwmCompatConfig.ALLOW_LICH_FACTION_HYBRID.get()) {
            return;
        }
        if (BridgeAdapters.vampirism().isInAnyFaction(player)
                || BridgeAdapters.werewolves().isWerewolfPlayer(player)) {
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.lich_blocked_faction")
                            .withStyle(ChatFormatting.DARK_RED)
            );
            ci.cancel();
        }
    }
}
