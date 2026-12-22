package com.vwmcompat.bridge.mixin.vm;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.conczin.mca.entity.PlayerDimensions;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PlayerDimensions.class)
public abstract class PlayerDimensionsMixin {
    @Inject(method = "getScale", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$preserveBatFormScale(
            Player player,
            CallbackInfoReturnable<Optional<PlayerDimensions.Scale>> cir
    ) {
        if (VwmCompatConfig.RESPECT_BAT_FORM_DIMENSIONS.get()
                && player != null
                && BridgeAdapters.vampirism().isInBatForm(player)) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
