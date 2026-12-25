package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.adapter.VillagerSocialHook;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerEntityMCA.class)
public abstract class VillagerEntityMCACombatMixin {
    @Inject(method = "doHurtTarget", at = @At("RETURN"))
    private void vwmCompat$applySupernaturalMeleeEffects(
            ServerLevel level,
            Entity target,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            VillagerSocialHook.onMeleeHit((VillagerEntityMCA) (Object) this, target, level);
        }
    }
}
