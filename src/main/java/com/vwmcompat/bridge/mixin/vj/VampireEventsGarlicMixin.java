package com.vwmcompat.bridge.mixin.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import dev.sterner.witchery.feature.affliction.vampire.VampireEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VampireEvents.class)
public abstract class VampireEventsGarlicMixin {
    @Inject(method = "tickGarlicExposure", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$suppressDuplicateGarlicExposure(LivingEntity entity, CallbackInfo ci) {
        if (!VwmCompatConfig.UNIFY_GARLIC_DEBUFFS.get()) {
            return;
        }
        if (entity instanceof Player player && BridgeAdapters.vampirism().isVampirePlayer(player)) {
            ci.cancel();
        } else if (BridgeAdapters.vampirism().isVampireEntity(entity)) {
            ci.cancel();
        }
    }
}
