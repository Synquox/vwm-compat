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
    // MCA calls this overload as isGuardEnemy(candidate, guard).
    @Inject(
            method = "isGuardEnemy(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void vwmCompat$filterGuardEnemy(
            LivingEntity candidate,
            LivingEntity guard,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Boolean override = GuardTargetHook.evaluate(guard, candidate);
        if (override != null) {
            cir.setReturnValue(override);
        }
    }

    // The guard sensor itself uses the three-argument overload as isGuardEnemy(candidate, guard, other).
    @Inject(
            method = "isGuardEnemy(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void vwmCompat$filterGuardEnemyWithOther(
            LivingEntity candidate,
            LivingEntity guard,
            LivingEntity other,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Boolean override = GuardTargetHook.evaluate(guard, candidate);
        if (override != null) {
            cir.setReturnValue(override);
        }
    }
}
