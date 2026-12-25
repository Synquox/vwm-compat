package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;

public final class VampireNocturnalScheduleBehavior extends Behavior<VillagerEntityMCA> {
    public VampireNocturnalScheduleBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 40, 80);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (!VwmCompatConfig.VAMPIRE_VILLAGER_SUN_SHELTER.get()) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        return data.isVampire() && !data.isCuring();
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        boolean hasHelmet = !mca.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        boolean hasSunProtection = mca.getActiveEffectsMap().keySet().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(k -> "vampirism:sunscreen".equals(k.identifier().toString()))
                        .orElse(false))
                || mca.hasEffect(MobEffects.FIRE_RESISTANCE);
        boolean preferRest = VillagerBrainRules.shouldPreferIndoorRest(
                data.alignment(), data.factionLevel(), level.isBrightOutside(), hasSunProtection, hasHelmet);
        var active = mca.getBrain().getActiveNonCoreActivity().orElse(null);

        if (preferRest && !level.canSeeSky(mca.blockPosition()) && active != Activity.REST && active != Activity.FIGHT) {
            mca.getBrain().setActiveActivityIfPossible(Activity.REST);
        } else if (level.isDarkOutside() && active == Activity.REST) {
            mca.stopSleeping();
            mca.getBrain().setActiveActivityIfPossible(Activity.IDLE);
        }
    }
}
