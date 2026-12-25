package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public final class WitchStationActivityBehavior extends Behavior<VillagerEntityMCA> {
    private static final String WITCH_BREWS_TAG = "vwm_compat_witch_brews";
    private BlockPos stationPos;

    public WitchStationActivityBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 60, 120);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (!VwmCompatConfig.ENABLE_WITCH_VILLAGERS.get() || !VwmCompatConfig.WITCH_VILLAGER_BREWING.get()) {
            return false;
        }
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        if (!witch.isWitch()) {
            return false;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (sup.isVampire() && !VwmCompatConfig.ALLOW_VAMPIRE_WITCHCRAFT.get()) {
            return false;
        }
        if (level.getGameTime() - witch.lastBrewGameTime() < 600L) {
            return false;
        }
        if (sup.isVampire() && level.isBrightOutside() && level.canSeeSky(mca.blockPosition())) {
            return false;
        }
        stationPos = findNearbyWitchStation(level, mca.blockPosition(), 10);
        return stationPos != null;
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        if (stationPos != null) {
            mca.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(stationPos, 0.58F, 2));
        }
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        if (stationPos == null) {
            return;
        }
        if (mca.blockPosition().distSqr(stationPos) <= 9.0) {
            level.sendParticles(ParticleTypes.WITCH,
                    stationPos.getX() + 0.5, stationPos.getY() + 1.0, stationPos.getZ() + 0.5,
                    8, 0.3, 0.35, 0.3, 0.03);
            if (mca.getHealth() < mca.getMaxHealth()) {
                mca.heal(2.0F);
            }
            mca.getVillagerBrain().modifyMoodValue(2);
            VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get())
                    .withLastBrewGameTime(level.getGameTime());
            int brews = mca.getPersistentData().getIntOr(WITCH_BREWS_TAG, 0) + 1;
            if (brews >= 4 && witch.witchLevel() < VillagerBrainRules.DEFAULT_MAX_FACTION_LEVEL) {
                mca.getPersistentData().putInt(WITCH_BREWS_TAG, 0);
                witch = witch.awakened(witch.witchLevel() + 1, witch.infusionId());
            } else {
                mca.getPersistentData().putInt(WITCH_BREWS_TAG, brews);
            }
            mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch);
            stationPos = null;
        }
    }

    @Override
    protected void stop(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        stationPos = null;
    }

    private static BlockPos findNearbyWitchStation(ServerLevel level, BlockPos origin, int radius) {
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz += 2) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    var key = level.getBlockState(pos).typeHolder().unwrapKey()
                            .map(k -> k.identifier().toString())
                            .orElse("");
                    if (key.startsWith("witchery:") && (key.contains("cauldron") || key.endsWith("altar"))) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }
}
