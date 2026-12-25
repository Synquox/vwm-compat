package com.vwmcompat.bridge.mixin.jm;

import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import dev.sterner.witchery.content.entity.WerewolfEntity;
import dev.sterner.witchery.feature.affliction.werewolf.VillagerWerewolfHandler;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerWerewolfHandler.class)
public abstract class VillagerWerewolfHandlerMixin {
    @Inject(method = "rollNaturalInfection", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$guardNaturalInfection(Villager villager, CallbackInfo ci) {
        if (!(villager instanceof VillagerEntityMCA mca) || !VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get()
                && data.isSupernatural()
                && !data.isWerewolf()) {
            ci.cancel();
        }
    }

    @Inject(method = "infectVillager", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$guardAndMirrorInfect(Villager villager, Player attacker, CallbackInfo ci) {
        if (!(villager instanceof VillagerEntityMCA mca) || !VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get()
                && data.isSupernatural()
                && !data.isWerewolf()) {
            ci.cancel();
            return;
        }
        if (!data.isWerewolf()) {
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                    data.withAlignment(SupernaturalAlignment.WEREWOLF, 1));
        }
    }

    @Inject(method = "transformToWerewolf", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$inPlaceWerewolfTransform(Villager villager, CallbackInfoReturnable<WerewolfEntity> cir) {
        if (!(villager instanceof VillagerEntityMCA mca) || !VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() || !data.isSupernatural() || data.isWerewolf()) {
            VillagerSupernaturalData updated = data.isWerewolf()
                    ? data.withTransformed(true)
                    : data.withAlignment(SupernaturalAlignment.WEREWOLF, 1).withTransformed(true);
            if (updated.factionLevel() < 1) {
                updated = updated.withFactionLevel(1);
            }
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), updated);
        }
        cir.setReturnValue(null);
    }
}
