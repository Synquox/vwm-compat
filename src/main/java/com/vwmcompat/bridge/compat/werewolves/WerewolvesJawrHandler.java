package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.werewolves.api.items.ISilverItem;
import de.teamlapen.werewolves.common.core.ModEffects;
import de.teamlapen.werewolves.common.world.effects.SilverEffect;
import dev.sterner.witchery.core.api.event.AfflictionEvent;
import dev.sterner.witchery.core.api.event.WerewolfAfflictionEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

public final class WerewolvesJawrHandler {
    private static final TagKey<Item> JAWR_SILVER_WEAPONS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witchery", "silver_weapons"));
    private static final TagKey<Item> WEREWOLVES_SILVER_TOOLS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("werewolves", "tools/silver"));

    @SubscribeEvent
    public void onCheckAfflictionLevelUp(AfflictionEvent.CheckAfflictionLevelUp event) {
        if (VwmCompatConfig.ALLOW_DUAL_WEREWOLF.get()) {
            return;
        }
        if ("werewolf".equals(event.getAfflictionType())
                && BridgeAdapters.werewolves().isWerewolfPlayer(event.getPlayer())) {
            event.preventLevelUp();
            event.getPlayer().sendOverlayMessage(
                    Component.translatable("vwm_compat.message.jawr_werewolf_blocked_werewolves")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onJawrWerewolfForceTransform(WerewolfAfflictionEvent.ForceTransform event) {
        if (VwmCompatConfig.ALLOW_DUAL_WEREWOLF.get()) {
            return;
        }
        Player player = event.getPlayer();
        if (BridgeAdapters.werewolves().isWerewolfPlayer(player)) {
            event.setCanceled(true);
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.jawr_werewolf_blocked_werewolves")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onLupusSanguinemApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEffectInstance().is(ModEffects.LUPUS_SANGUINEM)
                || !(event.getEntity() instanceof Player player)) {
            return;
        }
        boolean blockedJawrWerewolf = !VwmCompatConfig.ALLOW_DUAL_WEREWOLF.get()
                && BridgeAdapters.jawr().getWerewolfLevel(player) > 0;
        boolean blockedJawrVampire = !VwmCompatConfig.ALLOW_VAMPIRE_WEREWOLF_HYBRID.get()
                && BridgeAdapters.jawr().getJawrVampireLevel(player) > 0;
        if (blockedJawrWerewolf || blockedJawrVampire) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    @SuppressWarnings("removal")
    public void onSilverWeaponDamage(LivingIncomingDamageEvent event) {
        if (!VwmCompatConfig.UNIFY_SILVER_AND_WEREWOLF_WEAKNESS.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            if (!event.getSource().isDirect()) {
                return;
            }
            weapon = attacker.getMainHandItem();
        }
        if (weapon.isEmpty()) {
            return;
        }
        LivingEntity target = event.getEntity();

        boolean targetIsWerewolvesAddon = BridgeAdapters.werewolves().isWerewolfEntity(target)
                || (target instanceof Player tp && BridgeAdapters.werewolves().isWerewolfPlayer(tp));
        if (targetIsWerewolvesAddon && isJawrSilverWeapon(weapon) && !(weapon.getItem() instanceof ISilverItem)) {
            event.setAmount(event.getAmount() * 1.35F);
            if (!target.level().isClientSide()) {
                target.addEffect(SilverEffect.createSilverEffect(target, 100, 1));
            }
            return;
        }

        boolean targetIsJawrWerewolf = BridgeAdapters.jawr().isWerewolfEntity(target)
                || (target instanceof Player tp && BridgeAdapters.jawr().getWerewolfLevel(tp) > 0);
        if (targetIsJawrWerewolf && isWerewolvesSilverWeapon(weapon)) {
            event.setAmount(event.getAmount() * 1.35F);
        }
    }

    private static boolean isJawrSilverWeapon(ItemStack stack) {
        if (stack.is(JAWR_SILVER_WEAPONS)) {
            return true;
        }
        String id = stack.typeHolder().unwrapKey().map(k -> k.identifier().toString()).orElse("");
        return "witchery:silver_sword".equals(id);
    }

    @SuppressWarnings("removal")
    private static boolean isWerewolvesSilverWeapon(ItemStack stack) {
        if (stack.getItem() instanceof ISilverItem || stack.is(WEREWOLVES_SILVER_TOOLS)) {
            return true;
        }
        String id = stack.typeHolder().unwrapKey().map(k -> k.identifier().toString()).orElse("");
        return "werewolves:silver_sword".equals(id)
                || "werewolves:silver_axe".equals(id)
                || "werewolves:quarrel_silver".equals(id);
    }
}
