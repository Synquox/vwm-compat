package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableMap;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class VampireNightHuntBehavior extends Behavior<VillagerEntityMCA> {
    private static final String VAMPIRE_FEEDS_TAG = "vwm_compat_vampire_feeds";
    private static final long BITE_COOLDOWN_TICKS = 200L;
    private static final int SANGUINARE_CONVERT_TICKS = 2400;
    private LivingEntity target;

    public VampireNightHuntBehavior() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), 60, 140);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA mca) {
        if (!VwmCompatConfig.ENABLE_VAMPIRE_VILLAGER_HUNTING.get()) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!VillagerBrainRules.canHuntNow(
                data.alignment(),
                true,
                data.bloodLevel(),
                level.isDarkOutside(),
                level.canSeeSky(mca.blockPosition()),
                data.isCuring(),
                level.getGameTime(),
                data.lastBiteGameTime(),
                BITE_COOLDOWN_TICKS
        )) {
            return false;
        }
        Optional<LivingEntity> found = findVictim(level, mca);
        if (found.isPresent()) {
            this.target = found.get();
            return true;
        }
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        if (target == null || !target.isAlive() || target.distanceToSqr(mca) > 144.0) {
            return false;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        return data.isVampire() && data.bloodLevel() <= VillagerBrainRules.VAMPIRE_HUNT_BLOOD_THRESHOLD
                && (level.isDarkOutside() || !level.canSeeSky(mca.blockPosition()));
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        if (target == null || !target.isAlive()) {
            return;
        }
        double distSqr = mca.distanceToSqr(target);
        if (distSqr > 6.25) {
            mca.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 0.78F, 1));
            return;
        }

        performBite(level, mca, target);
        target = null;
    }

    @Override
    protected void stop(ServerLevel level, VillagerEntityMCA mca, long gameTime) {
        target = null;
    }

    private static Optional<LivingEntity> findVictim(ServerLevel level, VillagerEntityMCA vampire) {
        int heartThreshold = VwmCompatConfig.VAMPIRE_HUNT_PLAYER_HEART_THRESHOLD.get();
        AABB search = vampire.getBoundingBox().inflate(10.0);
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, search, entity -> {
            if (entity == vampire || !entity.isAlive()) {
                return false;
            }
            if (entity instanceof Player p) {
                return VillagerBrainRules.shouldHuntPlayer(
                        p.isCreative() || p.isSpectator(),
                        BridgeAdapters.vampirism().isVampirePlayer(p),
                        BridgeAdapters.vampirism().isDisguisedAsVampire(p),
                        vampire.getVillagerBrain().getMemoriesForPlayer(p).getHearts(),
                        heartThreshold
                );
            }
            if (entity instanceof VillagerEntityMCA other) {
                VillagerSupernaturalData od = other.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
                return !od.isVampire() && !other.isBaby();
            }
            if (entity instanceof Animal) {
                if (BridgeAdapters.jawr().isBoundFamiliar(entity)) {
                    return false;
                }
                if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
                    return false;
                }
                return true;
            }
            return false;
        });
        return candidates.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(vampire)));
    }

    private static void performBite(ServerLevel level, VillagerEntityMCA vampire, LivingEntity victim) {
        VillagerSupernaturalData data = vampire.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        victim.hurtServer(level, level.damageSources().mobAttack(vampire), 2.0F);
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                victim.getX(), victim.getY() + 1.0, victim.getZ(), 5, 0.2, 0.3, 0.2, 0.05);
        vampire.playSound(SoundEvents.GENERIC_DRINK.value(), 0.7F, 0.9F);

        VillagerSupernaturalData updated = data
                .withBloodLevel(data.bloodLevel() + 4)
                .withLastBiteGameTime(level.getGameTime());
        int feeds = vampire.getPersistentData().getIntOr(VAMPIRE_FEEDS_TAG, 0) + 1;
        if (feeds >= 5 && updated.factionLevel() < VillagerBrainRules.DEFAULT_MAX_FACTION_LEVEL) {
            vampire.getPersistentData().putInt(VAMPIRE_FEEDS_TAG, 0);
            updated = updated.withFactionLevel(updated.factionLevel() + 1);
        } else {
            vampire.getPersistentData().putInt(VAMPIRE_FEEDS_TAG, feeds);
        }
        vampire.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), updated);

        if (victim instanceof VillagerEntityMCA victimMca) {
            VillagerSupernaturalData victimData = victimMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (victimData.isHunter() && VwmCompatConfig.HUNTER_VILLAGER_BITE_RETALIATION.get()) {
                BridgeAdapters.vampirism().applyGarlicRetaliation(
                        vampire, 140, Math.min(2, Math.max(0, victimData.factionLevel() - 1)));
            } else if (!victimData.isSupernatural()
                    && !victimMca.hasEffect(de.teamlapen.vampirism.common.core.ModEffects.SANGUINARE)
                    && vampire.getRandom().nextDouble() < VwmCompatConfig.VAMPIRE_VILLAGER_BITE_INFECTION_CHANCE.get()) {
                victimMca.addEffect(new MobEffectInstance(
                        de.teamlapen.vampirism.common.core.ModEffects.SANGUINARE, SANGUINARE_CONVERT_TICKS, 0));
            }
        }
    }
}
