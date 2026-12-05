package com.vwmcompat.bridge.mixin.vm;

import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import de.teamlapen.vampirism.api.world.entity.convertible.IConvertedCreature;
import de.teamlapen.vampirism.api.world.entity.vampire.IVampire;
import de.teamlapen.vampirism.common.core.ModEffects;
import de.teamlapen.vampirism.common.world.entity.ExtendedCreature;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExtendedCreature.class)
public abstract class ExtendedCreatureMixin {
    @Shadow @Final private PathfinderMob entity;

    @Inject(method = "canBecomeVampire", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$allowMcaVampireConversion(CallbackInfoReturnable<Boolean> cir) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get() || !(this.entity instanceof VillagerEntityMCA mca)) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (data.isVampire()) {
            cir.setReturnValue(false);
            return;
        }
        boolean blockedByOther = !VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() && data.isSupernatural();
        cir.setReturnValue(!blockedByOther);
    }

    @Inject(method = "canBeInfected", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$checkMcaInfectionExclusivity(IVampire vampire, CallbackInfoReturnable<Boolean> cir) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get() || !(this.entity instanceof VillagerEntityMCA mca)) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (data.isVampire() || (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() && data.isSupernatural())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "makeVampire", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$convertMcaInPlace(CallbackInfoReturnable<IConvertedCreature<?>> cir) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get() || !(this.entity instanceof VillagerEntityMCA mca)) {
            return;
        }
        VillagerSupernaturalData current = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (current.isVampire() || (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() && current.isSupernatural())) {
            cir.setReturnValue(null);
            return;
        }
        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), current.withAlignment(SupernaturalAlignment.VAMPIRE, 1));
        mca.removeEffect(ModEffects.SANGUINARE);
        mca.setHealth(mca.getMaxHealth());
        cir.setReturnValue(null);
    }
}
