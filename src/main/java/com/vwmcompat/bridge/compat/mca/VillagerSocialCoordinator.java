package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.adapter.VillagerSocialHook;
import com.vwmcompat.bridge.compat.mca.dialogue.VillagerDialogueService;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

public final class VillagerSocialCoordinator implements VillagerSocialHook.Handler {
    public static final VillagerSocialCoordinator INSTANCE = new VillagerSocialCoordinator();
    private static final String BONUS_VAMPIRE_TRADES_TAG = "vwm_compat_bonus_vamp_trades";
    private static final String BONUS_VAMPIRE_ELITE_TRADES_TAG = "vwm_compat_bonus_vamp_elite_trades";
    private static final String BONUS_HUNTER_TRADES_TAG = "vwm_compat_bonus_hunter_trades";
    private static final String BONUS_HUNTER_ELITE_TRADES_TAG = "vwm_compat_bonus_hunter_elite_trades";
    private static final String BONUS_WITCH_TRADES_TAG = "vwm_compat_bonus_witch_trades";
    private static final String HUNTER_KILLS_TAG = "vwm_compat_hunter_hits";

    // track exact delta per offer so prices dont drift after level-up
    private static final Map<MerchantOffer, Integer> OFFER_DELTAS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private VillagerSocialCoordinator() {
    }

    public static VillagerRelationPolicy.Context buildContext(VillagerEntityMCA mca, Player player) {
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        VillagerCursesData curses = mca.getData(VwmCompatAttachments.VILLAGER_CURSES.get());

        int hearts = mca.getVillagerBrain().getMemoriesForPlayer(player).getHearts();
        boolean isFamilyOrSpouse = isFamilyOrSpouse(mca, player.getUUID());
        boolean isCovenLeader = witch.isCovenLeader(player.getUUID());

        boolean isInfected = sup.sanguinareTicks() > 0 || hasSanguinareEffect(mca);

        return new VillagerRelationPolicy.Context(
                sup.alignment(),
                witch.isWitch(),
                witch.covenMember(),
                isCovenLeader,
                isFamilyOrSpouse,
                hearts,
                sup.isCuring(),
                isInfected,
                VwmCompatConfig.BLOCK_PICKUP_WHILE_INFECTED.get(),
                curses.hasCurse("witchery:sterility"),
                BridgeAdapters.vampirism().isVampirePlayer(player),
                BridgeAdapters.vampirism().isHunterPlayer(player),
                BridgeAdapters.vampirism().isDisguisedAsVampire(player),
                BridgeAdapters.jawr().isWitchcraftPractitioner(player),
                BridgeAdapters.jawr().hasGrotesqueEffect(player),
                VwmCompatConfig.ALLOW_VAMPIRE_WITCHCRAFT.get(),
                VwmCompatConfig.HUNTERS_HUNT_WITCHES.get(),
                VwmCompatConfig.ENABLE_FACTION_COMMAND_RESTRICTIONS.get(),
                VwmCompatConfig.ENABLE_FACTION_TRADE_DISCOUNTS.get()
        );
    }

    private static boolean hasSanguinareEffect(VillagerEntityMCA mca) {
        return mca.getActiveEffectsMap().keySet().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(k -> "vampirism:sanguinare".equals(k.identifier().toString()))
                        .orElse(false));
    }

    private static boolean isFamilyOrSpouse(VillagerEntityMCA mca, UUID playerUuid) {
        if (mca.getRelationships().isMarriedTo(playerUuid)) {
            return true;
        }
        return mca.getRelationships().getFamilyEntry().isRelative(playerUuid);
    }

    @Override
    public boolean allowCommand(LivingEntity villager, ServerPlayer player, String command) {
        if (!(villager instanceof VillagerEntityMCA mca)) {
            return true;
        }
        VillagerRelationPolicy.Context ctx = buildContext(mca, player);
        VillagerDialogueService.maybeSpeak(mca, player, ctx, command);
        VillagerRelationPolicy.CommandDecision decision = VillagerRelationPolicy.evaluateCommand(ctx, command);
        if (decision == VillagerRelationPolicy.CommandDecision.ALLOW) {
            return true;
        }
        String key = switch (decision) {
            case DENY_CURING -> "vwm_compat.message.command_denied_curing";
            case DENY_INFECTED -> "vwm_compat.message.command_denied_infected";
            case DENY_STERILE -> "vwm_compat.message.command_denied_sterile";
            case DENY_PICKUP_OPPOSING -> "vwm_compat.message.command_denied_pickup_opposing";
            case DENY_HOSTILE_FACTION -> "vwm_compat.message.command_denied_hostile_faction";
            case DENY_NOT_ALLY -> "vwm_compat.message.command_denied_not_ally";
            case ALLOW -> null;
        };
        if (key != null) {
            player.sendOverlayMessage(Component.translatable(key, mca.getName()).withStyle(ChatFormatting.RED));
        }
        return false;
    }

    @Override
    public void adjustOffers(LivingEntity villager, MerchantOffers offers) {
        if (!(villager instanceof VillagerEntityMCA mca) || offers == null) {
            return;
        }
        if (mca.level().isClientSide()) {
            return;
        }

        if (VwmCompatConfig.ENABLE_BONUS_FACTION_TRADES.get()) {
            appendBonusFactionTrades(mca, offers);
        }

        if (offers.isEmpty()) {
            return;
        }

        Player customer = mca.getTradingPlayer();
        if (customer == null) {
            customer = mca.getInteractions().getInteractingPlayer().orElse(null);
        }

        int desiredDelta = 0;
        if (customer != null && VwmCompatConfig.ENABLE_FACTION_TRADE_DISCOUNTS.get()) {
            VillagerRelationPolicy.TradeDecision decision =
                    VillagerRelationPolicy.evaluateTrade(buildContext(mca, customer));
            desiredDelta = decision.refused() ? 8 : decision.priceDelta();
        }

        for (MerchantOffer offer : offers) {
            int previous = OFFER_DELTAS.getOrDefault(offer, 0);
            int adjustment = desiredDelta - previous;
            if (adjustment != 0) {
                offer.addToSpecialPriceDiff(adjustment);
                if (desiredDelta == 0) {
                    OFFER_DELTAS.remove(offer);
                } else {
                    OFFER_DELTAS.put(offer, desiredDelta);
                }
            }
        }
    }

    private static void appendBonusFactionTrades(VillagerEntityMCA mca, MerchantOffers offers) {
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());

        if (sup.isVampire() && !mca.getPersistentData().getBooleanOr(BONUS_VAMPIRE_TRADES_TAG, false)) {
            boolean added = false;
            added |= tryAddEmeraldOffer(offers, 6, "vampirism:blood_bottle", 1, 8, 5);
            added |= tryAddEmeraldOffer(offers, 10, "vampirism:vampire_fang", 1, 6, 8);
            if (added) {
                mca.getPersistentData().putBoolean(BONUS_VAMPIRE_TRADES_TAG, true);
            }
        }

        if (sup.isVampire() && sup.factionLevel() >= 4
                && !mca.getPersistentData().getBooleanOr(BONUS_VAMPIRE_ELITE_TRADES_TAG, false)) {
            if (tryAddEmeraldOffer(offers, 18, "vampirism:pure_blood_0", 1, 3, 12)) {
                mca.getPersistentData().putBoolean(BONUS_VAMPIRE_ELITE_TRADES_TAG, true);
            }
        }

        if (sup.isHunter() && !mca.getPersistentData().getBooleanOr(BONUS_HUNTER_TRADES_TAG, false)) {
            boolean added = false;
            added |= tryAddEmeraldOffer(offers, 4, "vampirism:garlic_bread", 2, 8, 4);
            added |= tryAddEmeraldOffer(offers, 7, "vampirism:stake", 1, 6, 6);
            added |= tryAddEmeraldOffer(offers, 9, "vampirism:holy_water_bottle_normal", 1, 6, 8);
            if (added) {
                mca.getPersistentData().putBoolean(BONUS_HUNTER_TRADES_TAG, true);
            }
        }

        if (sup.isHunter() && sup.factionLevel() >= 4
                && !mca.getPersistentData().getBooleanOr(BONUS_HUNTER_ELITE_TRADES_TAG, false)) {
            boolean added = false;
            added |= tryAddEmeraldOffer(offers, 14, "vampirism:holy_water_bottle_enhanced", 1, 4, 10);
            added |= tryAddEmeraldOffer(offers, 6, "vampirism:quarrel_garlic", 8, 6, 8);
            if (added) {
                mca.getPersistentData().putBoolean(BONUS_HUNTER_ELITE_TRADES_TAG, true);
            }
        }

        if (witch.isWitch() && !mca.getPersistentData().getBooleanOr(BONUS_WITCH_TRADES_TAG, false)) {
            boolean added = false;
            added |= tryAddEmeraldOffer(offers, 3, "witchery:rowan_berries", 3, 10, 4);
            added |= tryAddEmeraldOffer(offers, 5, "witchery:wine_glass", 1, 8, 5);
            added |= tryAddEmeraldOffer(offers, 12, "witchery:golden_ritual_chalk", 1, 4, 10);
            if (added) {
                mca.getPersistentData().putBoolean(BONUS_WITCH_TRADES_TAG, true);
            }
        }
    }

    private static boolean tryAddEmeraldOffer(
            MerchantOffers offers,
            int emeraldCost,
            String itemId,
            int count,
            int maxUses,
            int xp
    ) {
        Identifier id = Identifier.tryParse(itemId);
        if (id == null) {
            return false;
        }
        Optional<Item> itemOpt = BuiltInRegistries.ITEM.getOptional(id);
        if (itemOpt.isEmpty() || itemOpt.get() == Items.AIR) {
            return false;
        }
        offers.add(new MerchantOffer(
                new ItemCost(Items.EMERALD, emeraldCost),
                new ItemStack(itemOpt.get(), count),
                maxUses,
                xp,
                0.05F
        ));
        return true;
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().isDirect()
                || !(event.getSource().getEntity() instanceof VillagerEntityMCA attacker)
                || !(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        float modified = modifyMeleeDamage(attacker, event.getEntity(), level, event.getAmount());
        if (modified != event.getAmount()) {
            event.setAmount(modified);
        }
    }

    @Override
    public float modifyMeleeDamage(LivingEntity attacker, LivingEntity target, ServerLevel level, float baseDamage) {
        if (!(attacker instanceof VillagerEntityMCA mca)) {
            return baseDamage;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        boolean targetIsVampire = BridgeAdapters.vampirism().isVampireEntity(target)
                || BridgeAdapters.jawr().isVampireMob(target)
                || (target instanceof VillagerEntityMCA targetMca
                && targetMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire());

        if (sup.isHunter() && targetIsVampire) {
            return baseDamage + 2.5F + Math.min(3.0F, sup.factionLevel() * 0.5F);
        }
        if (sup.isVampire()) {
            return baseDamage + 1.5F + Math.min(2.5F, sup.factionLevel() * 0.4F);
        }
        return baseDamage;
    }

    @Override
    public void onMeleeHit(LivingEntity attacker, LivingEntity target, ServerLevel level) {
        if (!(attacker instanceof VillagerEntityMCA mca) || !target.isAlive()) {
            return;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());

        boolean targetIsVampire = BridgeAdapters.vampirism().isVampireEntity(target)
                || BridgeAdapters.jawr().isVampireMob(target)
                || (target instanceof VillagerEntityMCA targetMca
                && targetMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire());

        if (sup.isHunter() && targetIsVampire) {
            BridgeAdapters.vampirism().applyExposedEffect(target, 120);
            if (VwmCompatConfig.HUNTER_VILLAGER_BITE_RETALIATION.get()) {
                BridgeAdapters.vampirism().applyGarlicRetaliation(target, 100, Math.min(2, Math.max(0, sup.factionLevel() - 1)));
            }
            int hits = mca.getPersistentData().getIntOr(HUNTER_KILLS_TAG, 0) + 1;
            if (hits >= 6 && sup.factionLevel() < 5) {
                mca.getPersistentData().putInt(HUNTER_KILLS_TAG, 0);
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), sup.withFactionLevel(sup.factionLevel() + 1));
            } else {
                mca.getPersistentData().putInt(HUNTER_KILLS_TAG, hits);
            }
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 6, 0.25, 0.3, 0.25, 0.05);
        }

        if (sup.isVampire() && !targetIsVampire) {
            int nextBlood = Math.min(VillagerSupernaturalData.DEFAULT_MAX_BLOOD, sup.bloodLevel() + 1);
            if (nextBlood != sup.bloodLevel()) {
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), sup.withBloodLevel(nextBlood));
            }
            if (mca.getHealth() < mca.getMaxHealth()) {
                mca.heal(1.0F);
            }
        }

        if (witch.isWitch() && VwmCompatConfig.WITCH_VILLAGER_CASTING.get()) {
            long now = level.getGameTime();
            if (now - witch.lastCastGameTime() >= 160L) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0));
                level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
                mca.playSound(SoundEvents.WITCH_THROW, 0.7F, 1.0F);
                mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.withLastCastGameTime(now));
            }
        }
    }
}
