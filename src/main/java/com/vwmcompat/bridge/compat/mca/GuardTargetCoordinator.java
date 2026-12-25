package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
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

        if (VwmCompatConfig.PROTECT_OWNED_FAMILIARS_FROM_GUARDS.get()
                && BridgeAdapters.jawr().isBoundFamiliar(candidate)) {
            return Boolean.FALSE;
        }

        if (VwmCompatConfig.PROTECT_SUMMONED_UNDEAD_FROM_GUARDS.get()
                && BridgeAdapters.forbiddenMagic().isOwnedEtherealUndead(candidate)) {
            boolean attackingVillager = candidate instanceof Mob mob && mob.getTarget() instanceof VillagerEntityMCA;
            if (!attackingVillager) {
                return Boolean.FALSE;
            }
        }

        VillagerSupernaturalData guardData = guard instanceof VillagerEntityMCA gmca
                ? gmca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get())
                : VillagerSupernaturalData.EMPTY;
        boolean vampireVillage = VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && (guardData.isVampire() || BridgeAdapters.vampirism().isInVampireVillage(guard));
        boolean hunterVillage = !vampireVillage
                && VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && (guardData.isHunter() || BridgeAdapters.vampirism().isInHunterVillage(guard));

        VillagerSupernaturalData candidateData = candidate instanceof VillagerEntityMCA candMca
                ? candMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get())
                : VillagerSupernaturalData.EMPTY;
        VillagerWitchData candidateWitch = candidate instanceof VillagerEntityMCA candMca
                ? candMca.getData(VwmCompatAttachments.VILLAGER_WITCH.get())
                : VillagerWitchData.EMPTY;

        boolean candidateAttackingVillager = candidate instanceof Mob mob
                && mob.getTarget() instanceof VillagerEntityMCA;

        if (VwmCompatConfig.GUARDS_IGNORE_NEUTRAL_WITCHES.get()
                && BridgeAdapters.jawr().isCovenWitch(candidate)
                && !candidateAttackingVillager) {
            return Boolean.FALSE;
        }

        if (candidateWitch.covenMember()
                && !candidateData.isVampire()
                && !candidateAttackingVillager
                && !(hunterVillage && VwmCompatConfig.HUNTERS_HUNT_WITCHES.get())) {
            return Boolean.FALSE;
        }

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

        if (vampireVillage) {
            if (candidateIsVampire) {
                return Boolean.FALSE;
            }
            if (candidateIsAggressiveWerewolf || candidateIsHunter || candidateIsWerewolvesAddonMob) {
                return Boolean.TRUE;
            }
            if (candidate instanceof VillagerEntityMCA candMca) {
                return candMca.isHostile() ? null : Boolean.FALSE;
            }
        }

        if (hunterVillage && candidate instanceof VillagerEntityMCA candMca) {
            if (candidateData.isVampire() || candidateIsAggressiveWerewolf) {
                return Boolean.TRUE;
            }
            if (VwmCompatConfig.HUNTERS_HUNT_WITCHES.get()
                    && candidateWitch.isWitch()
                    && !candidateWitch.covenMember()) {
                return Boolean.TRUE;
            }
            return candMca.isHostile() ? null : Boolean.FALSE;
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
            return candMca.isHostile() ? null : Boolean.FALSE;
        }

        if (!vampireVillage
                && VwmCompatConfig.GUARDS_TARGET_HOSTILE_VAMPIRES.get()
                && candidateIsVampire
                && !(candidate instanceof Player)) {
            return Boolean.TRUE;
        }

        if (hunterVillage
                && VwmCompatConfig.HUNTERS_HUNT_WITCHES.get()
                && BridgeAdapters.jawr().isCovenWitch(candidate)) {
            return Boolean.TRUE;
        }

        if (VwmCompatConfig.COORDINATE_VILLAGE_FACTION_HOSTILITY.get()
                && (BridgeAdapters.jawr().isWerewolfEntity(candidate) || candidateIsWerewolvesAddonMob)) {
            return Boolean.TRUE;
        }

        return null;
    }
}
