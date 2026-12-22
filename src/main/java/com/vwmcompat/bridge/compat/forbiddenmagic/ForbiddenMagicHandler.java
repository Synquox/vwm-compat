package com.vwmcompat.bridge.compat.forbiddenmagic;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.faction.api.event.PlayerFactionEvent;
import de.teamlapen.faction.common.core.FactionAttachments;
import de.teamlapen.vampirism.api.VampirismFactions;
import de.teamlapen.vampirism.common.world.entity.player.vampire.actions.VampireActions;
import dev.sterner.witchery.core.api.event.AfflictionEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ForbiddenMagicHandler {

    @SubscribeEvent
    public void onCheckAfflictionLevelUp(AfflictionEvent.CheckAfflictionLevelUp event) {
        if (VwmCompatConfig.ALLOW_LICH_FACTION_HYBRID.get()) {
            return;
        }
        if (!"lichdom".equals(event.getAfflictionType())) {
            return;
        }
        Player player = event.getPlayer();
        if (hasAnyFaction(player)) {
            event.preventLevelUp();
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.lich_blocked_faction")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onCanJoinFaction(PlayerFactionEvent.CanJoinFaction event) {
        if (VwmCompatConfig.ALLOW_LICH_FACTION_HYBRID.get()) {
            return;
        }
        Player player = event.getPlayerHandler().asEntity();
        if (BridgeAdapters.forbiddenMagic().isLich(player)) {
            event.setBehavior(PlayerFactionEvent.CanJoinFaction.Behavior.DENY);
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.faction_blocked_lich")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!VwmCompatConfig.SYNC_VAMPIRISM_WITH_SOUL_FORM_AND_POSSESSION.get()
                || !ModPresence.hasVampirism()) {
            return;
        }
        Player player = event.getEntity();
        if (player.level().isClientSide() || (player.tickCount & 3) != 0) {
            return;
        }
        if (BridgeAdapters.forbiddenMagic().isSoulFormOrPossessing(player)
                && BridgeAdapters.vampirism().isInBatForm(player)) {
            deactivateBatForm(player);
        }
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        String dmgId = source.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");

        if (VwmCompatConfig.SYNC_VAMPIRISM_WITH_SOUL_FORM_AND_POSSESSION.get()
                && "vampirism:sun_damage".equals(dmgId)) {
            if (BridgeAdapters.forbiddenMagic().isPetrified(target)
                    || (target instanceof Player player && BridgeAdapters.forbiddenMagic().isSoulFormOrPossessing(player))) {
                event.setCanceled(true);
                return;
            }
        }

        if (VwmCompatConfig.HOLY_WATER_AFFECTS_ETHEREAL_UNDEAD.get()
                && ("vampirism:holy_water".equals(dmgId) || "vampirism:stake".equals(dmgId))
                && !(target instanceof Player)
                && BridgeAdapters.forbiddenMagic().isEthereal(target)
                && !BridgeAdapters.forbiddenMagic().isOwnedEtherealUndead(target)) {
            event.setAmount(event.getAmount() * 1.5F);
        }
    }

    private static boolean hasAnyFaction(Player player) {
        return BridgeAdapters.vampirism().isInAnyFaction(player)
                || BridgeAdapters.werewolves().isWerewolfPlayer(player);
    }

    private static void deactivateBatForm(Player player) {
        player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .ifPresent(vp -> {
                    if (vp.getActionHandler().isActionActive(VampireActions.BAT_FORM)) {
                        vp.getActionHandler().deactivateAction(VampireActions.BAT_FORM);
                    }
                });
    }
}
