package com.vwmcompat.bridge.compat.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.faction.api.event.PlayerFactionEvent;
import de.teamlapen.faction.api.factions.IFactionPlayerHandler;
import de.teamlapen.faction.common.core.FactionAttachments;
import de.teamlapen.vampirism.api.VReference;
import de.teamlapen.vampirism.api.VampirismFactions;
import dev.sterner.witchery.content.block.crucible.BloodCrucibleBlockEntity;
import dev.sterner.witchery.content.entity.LilithEntity;
import dev.sterner.witchery.content.item.BottleOfBloodItem;
import dev.sterner.witchery.content.item.wine_glass.WineGlassItem;
import dev.sterner.witchery.core.api.event.AfflictionEvent;
import dev.sterner.witchery.core.api.event.BloodEvent;
import dev.sterner.witchery.core.api.event.RitualGlyphEvent;
import dev.sterner.witchery.core.api.event.VampireAfflictionEvent;
import dev.sterner.witchery.core.api.event.WerewolfAfflictionEvent;
import dev.sterner.witchery.core.reload_listener.CrucibleChargeReloadListener;
import dev.sterner.witchery.core.registry.WitcheryDataComponents;
import dev.sterner.witchery.feature.ability.AbilityPlayerAttachment;
import dev.sterner.witchery.feature.affliction.vampire.VampirePlayerAttachment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class VjOwnershipAndBloodHandler {
    private static final TagKey<Item> GARLIC_CROPS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "crops/garlic"));

    // prevent event loops
    private static final ThreadLocal<Boolean> ROUTING_BLOOD = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // 1 blood unit = 100 mB in vampirism, crucible gives 2
    private static final int CRUCIBLE_EXCHANGE_BLOOD_UNITS = 2;
    private static final int CRUCIBLE_EXCHANGE_MB = CRUCIBLE_EXCHANGE_BLOOD_UNITS * VReference.FOOD_TO_FLUID_BLOOD;

    private static boolean isVampireOrHunter(Player player) {
        return BridgeAdapters.vampirism().isVampirePlayer(player)
                || BridgeAdapters.vampirism().isHunterPlayer(player);
    }

    @SubscribeEvent
    public void onCheckAfflictionLevelUp(AfflictionEvent.CheckAfflictionLevelUp event) {
        String type = event.getAfflictionType();
        Player player = event.getPlayer();

        if ("vampire".equals(type) && VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            event.preventLevelUp();
            return;
        }

        if ("werewolf".equals(type)
                && !VwmCompatConfig.ALLOW_VAMPIRE_WEREWOLF_HYBRID.get()
                && isVampireOrHunter(player)) {
            event.preventLevelUp();
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.werewolf_blocked_vampire")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onWerewolfForceTransform(WerewolfAfflictionEvent.ForceTransform event) {
        if (!VwmCompatConfig.ALLOW_VAMPIRE_WEREWOLF_HYBRID.get()
                && isVampireOrHunter(event.getPlayer())) {
            event.setCanceled(true);
            event.getPlayer().sendOverlayMessage(
                    Component.translatable("vwm_compat.message.werewolf_blocked_vampire")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onCanJoinFaction(PlayerFactionEvent.CanJoinFaction event) {
        Player player = event.getPlayerHandler().asEntity();
        if (BridgeAdapters.jawr().getWerewolfLevel(player) <= 0) {
            return;
        }
        Identifier factionId = event.getFactionToJoin() != null
                ? event.getFactionToJoin().unwrapKey().map(k -> k.identifier()).orElse(null)
                : null;
        boolean joiningWerewolvesAddon = factionId != null && "werewolves".equals(factionId.getNamespace());
        if (joiningWerewolvesAddon) {
            if (!VwmCompatConfig.ALLOW_DUAL_WEREWOLF.get()) {
                event.setBehavior(PlayerFactionEvent.CanJoinFaction.Behavior.DENY);
                player.sendOverlayMessage(
                        Component.translatable("vwm_compat.message.werewolves_blocked_jawr_werewolf")
                                .withStyle(ChatFormatting.DARK_RED)
                );
            }
            return;
        }
        if (!VwmCompatConfig.ALLOW_VAMPIRE_WEREWOLF_HYBRID.get()) {
            event.setBehavior(PlayerFactionEvent.CanJoinFaction.Behavior.DENY);
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.vampire_blocked_werewolf")
                            .withStyle(ChatFormatting.DARK_RED)
            );
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        clearLegacyJawrVampireData(event.getEntity());
    }

    @SubscribeEvent
    public void onFactionLevelChanged(PlayerFactionEvent.FactionLevelChanged event) {
        clearLegacyJawrVampireData(event.getPlayerHandler().asEntity());
    }

    private static void clearLegacyJawrVampireData(Player player) {
        if (VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()
                && BridgeAdapters.vampirism().isVampirePlayer(player)) {
            var data = VampirePlayerAttachment.getData(player);
            if (data.isVampire() && data.getLevel() > 0) {
                VampirePlayerAttachment.setData(player, new VampirePlayerAttachment.Data());
            }
        }
    }

    @SubscribeEvent
    public void onSunDamageApplied(VampireAfflictionEvent.SunDamageApplied event) {
        if (VwmCompatConfig.PREVENT_DOUBLE_SUN_DAMAGE.get()
                && BridgeAdapters.vampirism().isVampirePlayer(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBloodHealing(VampireAfflictionEvent.BloodHealing event) {
        if (VwmCompatConfig.SUPPRESS_JAWR_BLOOD_HEALING.get()
                && BridgeAdapters.vampirism().isVampirePlayer(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onJawrDrinkBlood(VampireAfflictionEvent.DrinkBlood event) {
        if (VwmCompatConfig.UNIFY_BLOOD_ECONOMY.get()
                && BridgeAdapters.vampirism().isVampirePlayer(event.getVampire())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBloodGain(BloodEvent.Gain event) {
        if (ROUTING_BLOOD.get() || !VwmCompatConfig.UNIFY_BLOOD_ECONOMY.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || !BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        int jawrAmount = event.getAmount();
        if (jawrAmount > 0) {
            int scaledBlood = Math.max(1, Math.round(jawrAmount / 15.0F));
            ROUTING_BLOOD.set(Boolean.TRUE);
            try {
                BridgeAdapters.vampirism().modifyPlayerBlood(player, scaledBlood, 0.5F);
            } finally {
                ROUTING_BLOOD.set(Boolean.FALSE);
            }
        }
        if (VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBloodLoss(BloodEvent.Loss event) {
        if (ROUTING_BLOOD.get() || !VwmCompatConfig.UNIFY_BLOOD_ECONOMY.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || !BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        int jawrAmount = event.getAmount();
        if (jawrAmount > 0) {
            int scaledDrain = -Math.max(1, Math.round(jawrAmount / 15.0F));
            ROUTING_BLOOD.set(Boolean.TRUE);
            try {
                BridgeAdapters.vampirism().modifyPlayerBlood(player, scaledDrain, 0.0F);
            } finally {
                ROUTING_BLOOD.set(Boolean.FALSE);
            }
        }
        if (VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRitualStart(RitualGlyphEvent.Start event) {
        if (!VwmCompatConfig.ALLOW_VAMPIRE_WITCHCRAFT.get() && event.getPlayer() != null) {
            if (isVampireOrHunter(event.getPlayer())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onCureAfflictions(AfflictionEvent.CureAfflictions event) {
        Player player = event.getPlayer();
        if (!BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        if (VwmCompatConfig.ALLOW_JAWR_CURE_VAMPIRISM.get()) {
            if (player.level().isClientSide()) {
                return;
            }
            IFactionPlayerHandler handler = player.getData(FactionAttachments.FACTION_PLAYER_HANDLER);
            if (handler.canLeaveFaction()) {
                handler.leaveFaction(false);
                event.markCured("vampirism:vampire");
            }
        } else if (event.getCuredTypes().isEmpty()) {
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.jawr_cure_blocked")
                            .withStyle(ChatFormatting.GOLD)
            );
        }
    }

    @SubscribeEvent
    public void onLilithGarlicInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof LilithEntity)) {
            return;
        }
        Player player = event.getEntity();
        if (!BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        if (event.getItemStack().is(GARLIC_CROPS) && VwmCompatConfig.ALLOW_JAWR_CURE_VAMPIRISM.get()) {
            IFactionPlayerHandler handler = player.getData(FactionAttachments.FACTION_PLAYER_HANDLER);
            if (handler.isInFaction(VampirismFactions.VAMPIRE) && handler.canLeaveFaction() && !player.level().isClientSide()) {
                handler.leaveFaction(false);
                event.getItemStack().consume(1, player);
            }
        }
    }

    @SubscribeEvent
    public void onDrinkJawrBloodItem(LivingEntityUseItemEvent.Finish event) {
        if (!VwmCompatConfig.UNIFY_BLOOD_ECONOMY.get() || !VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)
                || player.level().isClientSide()
                || !BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof BottleOfBloodItem) {
            BridgeAdapters.vampirism().modifyPlayerBlood(player, 4, 0.6F);
        } else if (stack.getItem() instanceof WineGlassItem
                && stack.has(WitcheryDataComponents.INSTANCE.getBLOOD().get())) {
            boolean chicken = Boolean.TRUE.equals(stack.get(WitcheryDataComponents.INSTANCE.getCHICKEN_BLOOD().get()));
            BridgeAdapters.vampirism().modifyPlayerBlood(player, chicken ? 2 : 6, 0.6F);
            ItemStack result = event.getResultStack().copy();
            result.remove(WitcheryDataComponents.INSTANCE.getBLOOD().get());
            result.remove(WitcheryDataComponents.INSTANCE.getCHICKEN_BLOOD().get());
            result.remove(WitcheryDataComponents.INSTANCE.getVAMPIRE_BLOOD().get());
            event.setResultStack(result);
        }
    }

    @SubscribeEvent
    public void onBloodCrucibleInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!VwmCompatConfig.UNIFY_BLOOD_ECONOMY.get() || !VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            return;
        }
        Player player = event.getEntity();
        if (!BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof BloodCrucibleBlockEntity crucible)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof WineGlassItem && !(stack.getItem() instanceof BottleOfBloodItem)) {
            if (!event.getLevel().isClientSide()) {
                crucible.handleWineGlass(player, stack);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (!stack.isEmpty() && VwmCompatConfig.ALLOW_VAMPIRISM_CRUCIBLE_ABILITIES.get()) {
            var chargeData = CrucibleChargeReloadListener.INSTANCE.get(stack);
            if (chargeData != null
                    && crucible.bloodPercent() >= 1.0
                    && BridgeAdapters.vampirism().getFactionLevel(player) >= 10) {
                if (!event.getLevel().isClientSide() && player instanceof ServerPlayer serverPlayer) {
                    crucible.removeBlood(crucible.getBloodAmount());
                    AbilityPlayerAttachment.INSTANCE.grantTemporaryAbility(
                            serverPlayer, chargeData.getAbility(), chargeData.getCharges(), null);
                    if (!serverPlayer.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    event.getLevel().playSound(
                            null, event.getPos(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 0.6F);
                }
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
        }
        if (!stack.isEmpty()) {
            return;
        }
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        boolean transferred = false;
        if (!event.getLevel().isClientSide()) {
            if (player.isShiftKeyDown()) {
                if (BridgeAdapters.vampirism().getPlayerBlood(player) >= CRUCIBLE_EXCHANGE_BLOOD_UNITS
                        && crucible.getBloodAmount() < 3000) {
                    if (BridgeAdapters.vampirism().usePlayerBlood(player, CRUCIBLE_EXCHANGE_BLOOD_UNITS)) {
                        crucible.addBlood(CRUCIBLE_EXCHANGE_MB);
                        player.playSound(SoundEvents.BOTTLE_EMPTY, 0.7F, 0.9F);
                        transferred = true;
                    }
                }
            } else if (crucible.getBloodAmount() >= CRUCIBLE_EXCHANGE_MB) {
                int drained = crucible.removeBlood(CRUCIBLE_EXCHANGE_MB);
                if (drained > 0) {
                    BridgeAdapters.vampirism().modifyPlayerBlood(
                            player,
                            Math.max(1, drained / VReference.FOOD_TO_FLUID_BLOOD),
                            0.5F);
                    player.playSound(SoundEvents.GENERIC_DRINK.value(), 0.7F, 1.0F);
                    transferred = true;
                }
            }
            if (transferred) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        } else {
            boolean canDeposit = player.isShiftKeyDown()
                    && BridgeAdapters.vampirism().getPlayerBlood(player) >= CRUCIBLE_EXCHANGE_BLOOD_UNITS
                    && crucible.getBloodAmount() < 3000;
            boolean canWithdraw = !player.isShiftKeyDown()
                    && crucible.getBloodAmount() >= CRUCIBLE_EXCHANGE_MB;
            if (canDeposit || canWithdraw) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }
}
