package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.compat.mca.brain.VillagerBrainInstaller;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.brain.VillagerTasksMCA;
import net.minecraft.world.entity.ai.Brain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerTasksMCA.class)
public abstract class VillagerTasksMCAMixin {
    @Inject(method = "initializeTasks", at = @At("RETURN"))
    private static void vwmCompat$attachSupernaturalBrainTasks(
            VillagerEntityMCA villager,
            Brain<VillagerEntityMCA> brain,
            CallbackInfoReturnable<Brain<VillagerEntityMCA>> cir
    ) {
        VillagerBrainInstaller.install(villager, cir.getReturnValue());
    }
}
