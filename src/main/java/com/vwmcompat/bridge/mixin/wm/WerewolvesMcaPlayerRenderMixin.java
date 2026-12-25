package com.vwmcompat.bridge.mixin.wm;

import com.vwmcompat.bridge.compat.werewolves.WerewolvesMcaRendering;
import net.conczin.mca.MCAClient;
import net.conczin.mca.entity.VillagerLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.UUID;

@Mixin(value = MCAClient.class, remap = false)
public abstract class WerewolvesMcaPlayerRenderMixin {
    @Inject(method = "getRenderedGeneticsPlayerData(Ljava/util/UUID;)Ljava/util/Optional;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void vwm$skipGeneticsModelForTransformedWerewolf(
            UUID playerId, CallbackInfoReturnable<Optional<VillagerLike<?>>> callback) {
        if (WerewolvesMcaRendering.shouldUseVanillaRenderer(playerId)) {
            callback.setReturnValue(Optional.empty());
        }
    }

    @Inject(method = "getRenderedVillagerPlayerData(Ljava/util/UUID;)Ljava/util/Optional;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void vwm$skipVillagerModelForTransformedWerewolf(
            UUID playerId, CallbackInfoReturnable<Optional<VillagerLike<?>>> callback) {
        if (WerewolvesMcaRendering.shouldUseVanillaRenderer(playerId)) {
            callback.setReturnValue(Optional.empty());
        }
    }
}
