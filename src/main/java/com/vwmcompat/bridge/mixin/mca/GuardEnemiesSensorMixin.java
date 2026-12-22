package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.adapter.GuardTargetHook;
import net.conczin.mca.entity.ai.brain.sensor.GuardEnemiesSensor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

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

    // MCA 8.1.x used this three-argument overload; keep optional for backward compatibility.
    @Inject(
            method = "isGuardEnemy(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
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

    // MCA 8.2.1+ routes selectBestGuardEnemy directly through getPriority(candidate, guard, followedPlayer, configuredPriority).
    @Inject(
            method = "getPriority(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/Optional;Ljava/util/Optional;)I",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void vwmCompat$filterGuardPriority(
            LivingEntity candidate,
            LivingEntity guard,
            Optional<Player> followedPlayer,
            Optional<Integer> configuredPriority,
            CallbackInfoReturnable<Integer> cir
    ) {
        Boolean override = GuardTargetHook.evaluate(guard, candidate);
        if (override != null) {
            cir.setReturnValue(override ? 10 : -1);
        }
    }
}
