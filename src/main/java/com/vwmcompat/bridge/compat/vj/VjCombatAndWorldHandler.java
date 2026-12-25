package com.vwmcompat.bridge.compat.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.faction.api.factions.IFactionHelper;
import de.teamlapen.faction.api.factions.lord.ILordPlayer;
import de.teamlapen.faction.api.world.entities.minion.IMinionEntity;
import de.teamlapen.vampirism.common.world.entity.hunter.HunterBaseEntity;
import dev.sterner.witchery.content.entity.HunterEntity;
import dev.sterner.witchery.content.entity.VampireEntity;
import dev.sterner.witchery.content.entity.WerewolfEntity;
import dev.sterner.witchery.feature.infusion.InfusionPlayerAttachment;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.UUID;

public final class VjCombatAndWorldHandler {

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof HunterBaseEntity hunter && VwmCompatConfig.HUNTERS_HUNT_WEREWOLVES.get()) {
            if (!hasTargetGoal(hunter, WerewolfTargetGoal.class)) {
                hunter.targetSelector.addGoal(4, new WerewolfTargetGoal(hunter));
            }
            if (!hasTargetGoal(hunter, WerewolfPlayerTargetGoal.class)) {
                hunter.targetSelector.addGoal(4, new WerewolfPlayerTargetGoal(hunter));
            }
        }
    }

    private static boolean hasTargetGoal(Mob mob, Class<? extends Goal> goalType) {
        return mob.targetSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> goalType.isInstance(wrapped.getGoal()));
    }

    private static final class WerewolfTargetGoal extends NearestAttackableTargetGoal<WerewolfEntity> {
        private WerewolfTargetGoal(HunterBaseEntity hunter) {
            super(hunter, WerewolfEntity.class, true,
                    (target, level) -> VwmCompatConfig.HUNTERS_HUNT_WEREWOLVES.get()
                            && target != null
                            && target.isAlive());
        }
    }

    private static final class WerewolfPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
        private WerewolfPlayerTargetGoal(HunterBaseEntity hunter) {
            super(hunter, Player.class, true,
                    (target, level) -> VwmCompatConfig.HUNTERS_HUNT_WEREWOLVES.get()
                            && target instanceof Player p
                            && BridgeAdapters.jawr().isWerewolfPlayer(p)
                            && !BridgeAdapters.vampirism().isHunterPlayer(p));
        }
    }

    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity attacker = event.getEntity();
        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (newTarget == null) {
            return;
        }

        if (VwmCompatConfig.PROTECT_FAMILIARS_FROM_MINIONS.get()
                && attacker instanceof IMinionEntity minion
                && BridgeAdapters.jawr().isBoundFamiliar(newTarget)) {
            if (isOwnedByMinionLord(minion, newTarget)) {
                event.setCanceled(true);
                return;
            }
        }

        if (attacker instanceof HunterBaseEntity) {
            if (newTarget instanceof WerewolfEntity && !VwmCompatConfig.HUNTERS_HUNT_WEREWOLVES.get()) {
                event.setCanceled(true);
                return;
            }
            if (newTarget instanceof Player targetPlayer) {
                boolean isWerewolf = BridgeAdapters.jawr().isWerewolfPlayer(targetPlayer);
                if (isWerewolf && !VwmCompatConfig.HUNTERS_HUNT_WEREWOLVES.get()) {
                    event.setCanceled(true);
                    return;
                }
                if (!VwmCompatConfig.HUNTERS_HUNT_WITCHES.get()
                        && !BridgeAdapters.vampirism().isVampirePlayer(targetPlayer)
                        && !isWerewolf
                        && hasWitcheryInfusion(targetPlayer)) {
                    event.setCanceled(true);
                    return;
                }
            }
        }

        if (attacker instanceof HunterEntity && newTarget instanceof Player targetPlayer) {
            if (BridgeAdapters.vampirism().isHunterPlayer(targetPlayer)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!VwmCompatConfig.HOLY_WATER_AFFECTS_JAWR_VAMPIRES.get()) {
            return;
        }
        if (!(event.getEntity() instanceof VampireEntity)) {
            return;
        }
        DamageSource source = event.getSource();
        String dmgId = source.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if ("vampirism:holy_water".equals(dmgId) || "vampirism:stake".equals(dmgId)) {
            event.setAmount(event.getAmount() * 1.75F);
        }
    }

    private static boolean isOwnedByMinionLord(IMinionEntity minion, LivingEntity familiar) {
        if (!(familiar instanceof TamableAnimal tamable)) {
            return false;
        }
        UUID familiarOwner = tamable.getOwnerReference() != null ? tamable.getOwnerReference().getUUID() : null;
        if (familiarOwner == null) {
            return false;
        }
        return minion.getLordOpt()
                .map(ILordPlayer::asEntity)
                .map(p -> p.getUUID().equals(familiarOwner))
                .orElse(false);
    }

    private static boolean hasWitcheryInfusion(Player player) {
        var data = InfusionPlayerAttachment.getData(player);
        return data != null && data.getType() != null && !"none".equalsIgnoreCase(data.getType().getId());
    }
}
