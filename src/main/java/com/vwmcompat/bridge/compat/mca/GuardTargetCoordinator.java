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

        // Never target player-owned Forbidden Magic necromancy summons unless they attack a villager.
        if (VwmCompatConfig.PROTECT_SUMMONED_UNDEAD_FROM_GUARDS.get()
                && BridgeAdapters.forbiddenMagic().isOwnedEtherealUndead(candidate)) {
            boolean attackingVillager = candidate instanceof Mob mob && mob.getTarget() instanceof VillagerEntityMCA;
            if (!attackingVillager) {
                return Boolean.FALSE;
            }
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

        VillagerSupernaturalData candidateData = candidate instanceof VillagerEntityMCA candMca
                ? candMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get())
                : VillagerSupernaturalData.EMPTY;
        boolean candidateIsVampire = candidateData.isVampire()
                || BridgeAdapters.vampirism().isVampireEntity(candidate)
                || BridgeAdapters.jawr().isVampireMob(candidate);
        boolean candidateIsAggressiveWerewolf = candidateData.isWerewolf()
                && candidateData.transformed()
                && candidate instanceof Mob werewolfMob
                && werewolfMob.getTarget() != null;
        boolean candidateIsHunter = candidateData.isHunter()
                || (!(candidate instanceof Player) && BridgeAdapters.vampirism().isHunterEntity(candidate));
        boolean candidateIsWerewolvesAddonMob = !(candidate instanceof Player)
                && BridgeAdapters.werewolves().isWerewolfEntity(candidate);

        // Vampire villages protect vampires and fight hostile hunters or werewolves.
        if (vampireVillage) {
            if (candidateIsVampire) {
                return Boolean.FALSE;
            }
            if (candidateIsAggressiveWerewolf || candidateIsHunter || candidateIsWerewolvesAddonMob) {
                return Boolean.TRUE;
            }
            if (candidate instanceof VillagerEntityMCA candMca) {
                // Keep MCA's own hostile-villager rules (outlaws, bandits, ...).
                return candMca.isHostile() ? null : Boolean.FALSE;
            }
        }

        if (candidate instanceof VillagerEntityMCA candMca) {
            if (candidateIsAggressiveWerewolf) {
                return Boolean.TRUE;
            }
            if (!vampireVillage
                    && VwmCompatConfig.GUARDS_TARGET_HOSTILE_VAMPIRES.get()
                    && candidateData.isVampire()) {
                return Boolean.TRUE;
            }
            // Non-hostile villagers stay safe; hostile ones remain MCA's decision.
            return candMca.isHostile() ? null : Boolean.FALSE;
        }

        // Human-aligned guards attack hostile vampires.
        if (!vampireVillage
                && VwmCompatConfig.GUARDS_TARGET_HOSTILE_VAMPIRES.get()
                && candidateIsVampire
                && !(candidate instanceof Player)) {
            return Boolean.TRUE;
        }

        // Guards also fight wild werewolves (both JAWR and Werewolves addon).
        if (VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && (BridgeAdapters.jawr().isWerewolfEntity(candidate) || candidateIsWerewolvesAddonMob)) {
            return Boolean.TRUE;
        }

        return null;
    }
}
