package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.Optional;

public final class VillagerFleeThreatBehavior extends Behavior<VillagerEntityMCA> {
    private long nextCheckTick = 0L;

    public VillagerFleeThreatBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 30, 60);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (level.getGameTime() < nextCheckTick) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!VillagerBrainRules.shouldNonGuardFlee(data.alignment(), mca.isGuard(), data.isCuring())) {
            return false;
        }
        return findThreat(level, mca, data).isPresent();
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        nextCheckTick = gameTime + 40L;
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        findThreat(level, mca, data).ifPresent(threat -> {
            double dx = mca.getX() - threat.getX();
            double dz = mca.getZ() - threat.getZ();
            double len = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            BlockPos away = BlockPos.containing(
                    mca.getX() + (dx / len) * 8.0,
                    mca.getY(),
                    mca.getZ() + (dz / len) * 8.0
            );
            mca.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(away, 0.82F, 1));
        });
    }

    private static Optional<LivingEntity> findThreat(
            ServerLevel level,
            VillagerEntityMCA mca,
            VillagerSupernaturalData selfData
    ) {
        AABB box = mca.getBoundingBox().inflate(7.5);
        return level.getEntitiesOfClass(LivingEntity.class, box, entity -> {
            if (entity == mca || !entity.isAlive()) {
                return false;
            }
            if (selfData.isVampire()) {
                if (entity instanceof VillagerEntityMCA other) {
                    return other.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isHunter();
                }
                return !(entity instanceof Player) && BridgeAdapters.vampirism().isHunterEntity(entity);
            }
            if (entity instanceof VillagerEntityMCA other) {
                var od = other.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
                return od.isVampire() && (other.getTarget() != null || od.bloodLevel() <= VillagerBrainRules.VAMPIRE_HUNT_BLOOD_THRESHOLD);
            }
            return false;
        }).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(mca)));
    }
}
