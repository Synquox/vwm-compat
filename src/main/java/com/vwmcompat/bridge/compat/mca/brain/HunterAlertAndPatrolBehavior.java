package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.MemoryModuleTypeMCA;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class HunterAlertAndPatrolBehavior extends Behavior<VillagerEntityMCA> {
    private long nextCheckTick = 0L;

    public HunterAlertAndPatrolBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 20, 40);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (!VwmCompatConfig.ENABLE_HUNTER_VILLAGERS.get() || level.getGameTime() < nextCheckTick) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        return data.isHunter() && !data.isCuring();
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        nextCheckTick = gameTime + 40L;
        AABB box = mca.getBoundingBox().inflate(14.0);
        Optional<LivingEntity> threatOpt = level.getEntitiesOfClass(LivingEntity.class, box, entity -> {
            if (entity == mca || !entity.isAlive()) {
                return false;
            }
            if (entity instanceof Player) {
                return false;
            }
            if (entity instanceof VillagerEntityMCA other) {
                return other.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire();
            }
            return BridgeAdapters.vampirism().isVampireEntity(entity)
                    || BridgeAdapters.jawr().isVampireMob(entity);
        }).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(mca)));

        if (threatOpt.isEmpty()) {
            return;
        }
        LivingEntity threat = threatOpt.get();
        List<VillagerEntityMCA> nearbyGuards = level.getEntitiesOfClass(
                VillagerEntityMCA.class,
                mca.getBoundingBox().inflate(18.0),
                v -> v.isAlive() && v.isGuard()
                        && !v.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire()
        );
        for (VillagerEntityMCA guard : nearbyGuards) {
            guard.getBrain().setMemory(MemoryModuleTypeMCA.NEAREST_GUARD_ENEMY, threat);
        }
    }
}
