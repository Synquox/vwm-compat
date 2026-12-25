package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.IndoorRoomCache;
import net.conczin.mca.server.world.data.VillageManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.effect.MobEffects;

import java.util.Optional;

public final class VampireSeekShadeBehavior extends Behavior<VillagerEntityMCA> {
    private static final float SHADE_SPEED = 0.78F;

    public VampireSeekShadeBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 80, 140);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (!VwmCompatConfig.VAMPIRE_VILLAGER_SUN_SHELTER.get()) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        return VillagerBrainRules.needsShade(
                data.alignment(),
                level.isBrightOutside(),
                level.isRaining(),
                level.canSeeSky(mca.blockPosition()),
                hasSunProtection(mca),
                !mca.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),
                true
        );
    }

    @Override
    protected boolean canStillUse(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        return checkExtraStartConditions(level, mca);
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        navigateToShade(level, mca);
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        if (gameTime % 20L == 0L && !mca.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            navigateToShade(level, mca);
        }
    }

    private static void navigateToShade(ServerLevel level, VillagerEntityMCA mca) {
        BlockPos target = findIndoorShelter(level, mca);
        if (target == null) {
            target = findNearbyShade(level, mca.blockPosition(), 12);
        }
        if (target != null) {
            mca.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SHADE_SPEED, 1));
        }
    }

    private static BlockPos findIndoorShelter(ServerLevel level, VillagerEntityMCA mca) {
        var homeOpt = mca.getResidency().getHome()
                .filter(pos -> pos.dimension() == level.dimension());
        if (homeOpt.isPresent()) {
            BlockPos homePos = homeOpt.get().pos();
            IndoorRoomCache cache = VillageManager.get(level).getIndoorRooms();
            Optional<IndoorRoomCache.House> houseOpt = cache.resolveHouse(homePos);
            if (houseOpt.isPresent()) {
                BlockPos anchor = houseOpt.get().anchorFor(mca.blockPosition());
                if (anchor != null && !level.canSeeSky(anchor)) {
                    return anchor;
                }
            }
            if (!level.canSeeSky(homePos)) {
                return homePos;
            }
        }
        return null;
    }

    public static BlockPos findNearbyShade(ServerLevel level, BlockPos origin, int radius) {
        BlockPos best = null;
        double bestDistSqr = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz += 2) {
                    BlockPos candidate = origin.offset(dx, dy, dz);
                    if (!level.canSeeSky(candidate)
                            && level.getBlockState(candidate).isAir()
                            && level.getBlockState(candidate.above()).isAir()
                            && !level.getBlockState(candidate.below()).isAir()) {
                        double d = origin.distSqr(candidate);
                        if (d < bestDistSqr) {
                            bestDistSqr = d;
                            best = candidate;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static boolean hasSunProtection(VillagerEntityMCA mca) {
        return mca.getActiveEffectsMap().keySet().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(k -> "vampirism:sunscreen".equals(k.identifier().toString()))
                        .orElse(false))
                || mca.hasEffect(MobEffects.FIRE_RESISTANCE);
    }
}
