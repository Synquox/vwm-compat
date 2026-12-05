package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class GuardTargetCoordinator {
    private GuardTargetCoordinator() {
    }

    public static Boolean evaluate(LivingEntity guard, LivingEntity candidate) {
        if (guard == null || candidate == null || guard == candidate) {
            return null;
        }

        // Never target a player-owned familiar.
        if (VwmCompatConfig.PROTECT_OWNED_FAMILIARS_FROM_GUARDS.get()
                && BridgeAdapters.jawr().isBoundFamiliar(candidate)) {
            return Boolean.FALSE;
        }

        // Leave neutral coven witches alone unless they are attacking.
        if (VwmCompatConfig.GUARDS_IGNORE_NEUTRAL_WITCHES.get()
                && BridgeAdapters.jawr().isCovenWitch(candidate)) {
            boolean hostileNow = candidate instanceof Mob mob && mob.getTarget() instanceof VillagerEntityMCA;
            if (!hostileNow) {
                return Boolean.FALSE;
            }
        }

        boolean guardIsVampire = guard instanceof VillagerEntityMCA gmca
                && gmca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire();
        boolean vampireVillage = VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && (guardIsVampire || BridgeAdapters.vampirism().isInVampireVillage(guard));

        boolean candidateIsVampire = isAnyVampire(candidate);

        // Vampire villages protect vampires and fight hostile hunters.
        if (vampireVillage) {
            if (candidateIsVampire) {
                return Boolean.FALSE;
            }
            if (candidate instanceof VillagerEntityMCA) {
                return Boolean.FALSE;
            }
            if (!(candidate instanceof Player) && BridgeAdapters.vampirism().isHunterEntity(candidate)) {
                return Boolean.TRUE;
            }
        }

        // Guards do not attack non-aggressive villagers.
        if (candidate instanceof VillagerEntityMCA candMca) {
            boolean aggressiveWolf = candMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isWerewolf()
                    && candMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).transformed()
                    && candMca.getTarget() != null;
            return aggressiveWolf ? Boolean.TRUE : Boolean.FALSE;
        }

        // Human-aligned guards attack hostile vampires.
        if (!vampireVillage
                && VwmCompatConfig.GUARDS_TARGET_HOSTILE_VAMPIRES.get()
                && candidateIsVampire
                && !(candidate instanceof Player)) {
            return Boolean.TRUE;
        }

        // Guards also fight wild werewolves.
        if (VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && BridgeAdapters.jawr().isWerewolfEntity(candidate)) {
            return Boolean.TRUE;
        }

        return null;
    }

    private static boolean isAnyVampire(LivingEntity entity) {
        if (entity instanceof VillagerEntityMCA mca) {
            if (mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire()) {
                return true;
            }
        }
        return BridgeAdapters.vampirism().isVampireEntity(entity)
                || BridgeAdapters.jawr().isVampireMob(entity);
    }
}
