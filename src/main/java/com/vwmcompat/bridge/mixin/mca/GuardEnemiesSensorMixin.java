package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.adapter.GuardTargetHook;
import net.conczin.mca.entity.ai.brain.sensor.GuardEnemiesSensor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuardEnemiesSensor.class)
public abstract class GuardEnemiesSensorMixin {
    @Inject(method = "isGuardEnemy", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$filterGuardEnemy(LivingEntity guard, LivingEntity candidate, CallbackInfoReturnable<Boolean> cir) {
        Boolean override = GuardTargetHook.evaluate(guard, candidate);
        if (override != null) {
            cir.setReturnValue(override);
        }
    }
}
