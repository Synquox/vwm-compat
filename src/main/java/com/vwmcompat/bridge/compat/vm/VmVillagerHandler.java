package com.vwmcompat.bridge.compat.vm;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.compat.mca.FactionGearManager;
import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import com.vwmcompat.bridge.compat.mca.VillagerSocialCoordinator;
import com.vwmcompat.bridge.compat.mca.brain.VillagerBrainRules;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import de.teamlapen.faction.api.event.FactionVillageEvent;
import de.teamlapen.vampirism.api.VampirismFactions;
import de.teamlapen.vampirism.api.event.BloodDrinkEvent;
import de.teamlapen.vampirism.common.core.ModDamageTypes;
import de.teamlapen.vampirism.common.core.ModEffects;
import de.teamlapen.vampirism.common.world.entity.ExtendedCreature;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.FamilyTree;
import net.conczin.mca.server.world.data.FamilyTreeNode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Optional;
import java.util.UUID;

public final class VmVillagerHandler {
    private static final String BIRTH_CHECKED_TAG = "vwm_compat_birth_checked";
    private static final String SPAWN_ALIGN_CHECKED_TAG = "vwm_compat_spawn_align_checked";
    private static final String SOCIAL_GREETED_TAG = "vwm_compat_faction_greeted";
    private static final int SANGUINARE_CONVERT_TICKS = 2400;
    private static final int THREE_STEP_CURE_TICKS = 600; // 30 seconds

    @SubscribeEvent
    public void onSanguinareExpired(MobEffectEvent.Expired event) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get()) {
            return;
        }
        if (!(event.getEntity() instanceof VillagerEntityMCA mca) || mca.level().isClientSide()) {
            return;
        }
        var instance = event.getEffectInstance();
        if (instance != null && instance.is(ModEffects.SANGUINARE)) {
            ExtendedCreature.getSafe(mca).ifPresent(ExtendedCreature::makeVampire);
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof VillagerEntityMCA mca)) {
            return;
        }
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        String itemId = stack.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");

        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());

        if (VwmCompatConfig.ENABLE_IN_PLACE_CURE.get() && data.isVampire()) {
            boolean garlicInjection = "vampirism:injection_garlic".equals(itemId);
            boolean weaknessApple = "minecraft:golden_apple".equals(itemId) && mca.hasEffect(MobEffects.WEAKNESS);
            if (garlicInjection || weaknessApple) {
                if (!mca.level().isClientSide()) {
                    if (VwmCompatConfig.REQUIRE_THREE_STEP_CURE.get()) {
                        handleThreeStepCure(mca, player, stack, data, garlicInjection);
                    } else {
                        completeCure(mca, player, stack, data);
                    }
                }
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
            if ("vampirism:garlic".equals(itemId)
                    || "witchery:garlic".equals(itemId)
                    || "vampirism:garlic_bread".equals(itemId)
                    || "vampirism:purified_garlic".equals(itemId)) {
                if (!mca.level().isClientSide()) {
                    player.sendOverlayMessage(
                            Component.translatable("vwm_compat.message.villager_rejects_garlic", mca.getName())
                                    .withStyle(ChatFormatting.RED)
                    );
                }
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
                return;
            }
        }

        if (VwmCompatConfig.ENABLE_HUNTER_VILLAGERS.get()
                && player.isShiftKeyDown()
                && !mca.isBaby()
                && !data.isSupernatural()
                && BridgeAdapters.vampirism().isHunterPlayer(player)
                && ("vampirism:stake".equals(itemId)
                || "vampirism:garlic_bread".equals(itemId)
                || "vampirism:purified_garlic".equals(itemId))) {
            int hearts = mca.getVillagerBrain().getMemoriesForPlayer(player).getHearts();
            if (hearts >= 10) {
                if (!mca.level().isClientSide()) {
                    int lvl = mca.isGuard() ? 2 : 1;
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                            data.withAlignment(SupernaturalAlignment.HUNTER, lvl));
                    stack.consume(1, player);
                    if (mca.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                mca.getX(), mca.getY() + 1.2, mca.getZ(),
                                10, 0.3, 0.35, 0.3, 0.05);
                    }
                    mca.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.9F, 1.1F);
                    if (player instanceof ServerPlayer sp) {
                        mca.getVillagerBrain().rewardHearts(sp, 3);
                        sp.sendOverlayMessage(
                                Component.translatable("vwm_compat.message.hunter_enlisted", mca.getName())
                                        .withStyle(ChatFormatting.GOLD)
                        );
                    }
                }
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
        }

        if (VwmCompatConfig.FACTION_DIALOGUE_REACTIONS.get()
                && !mca.level().isClientSide()
                && player instanceof ServerPlayer serverPlayer) {
            String greetKey = SOCIAL_GREETED_TAG + "_" + serverPlayer.getUUID();
            if (!mca.getPersistentData().getBooleanOr(greetKey, false)) {
                VillagerRelationPolicy.Context ctx = VillagerSocialCoordinator.buildContext(mca, serverPlayer);
                int heartDelta = VillagerRelationPolicy.greetHeartDelta(ctx);
                int moodDelta = VillagerRelationPolicy.greetMoodDelta(ctx);
                if (heartDelta != 0 || moodDelta != 0) {
                    mca.getPersistentData().putBoolean(greetKey, true);
                    if (heartDelta != 0) {
                        mca.getVillagerBrain().rewardHearts(serverPlayer, heartDelta);
                    }
                    if (moodDelta != 0) {
                        mca.getVillagerBrain().modifyMoodValue(moodDelta);
                    }
                }
            }
        }
    }

    private static void handleThreeStepCure(
            VillagerEntityMCA mca,
            Player player,
            ItemStack stack,
            VillagerSupernaturalData data,
            boolean garlicInjection
    ) {
        if (garlicInjection) {
            if (data.isCuring()) {
                completeCure(mca, player, stack, data);
            } else {
                player.sendOverlayMessage(
                        Component.translatable("vwm_compat.message.cure_needs_weakness_apple", mca.getName())
                                .withStyle(ChatFormatting.YELLOW)
                );
            }
            return;
        }
        if (data.isCuring()) {
            return;
        }
        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.withCuringTicks(THREE_STEP_CURE_TICKS));
        mca.removeEffect(MobEffects.WEAKNESS);
        stack.consume(1, player);
        if (mca.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.WITCH,
                    mca.getX(), mca.getY() + 1.2, mca.getZ(),
                    10, 0.3, 0.35, 0.3, 0.03);
        }
        mca.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, 0.6F, 0.85F);
        if (player instanceof ServerPlayer sp) {
            sp.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.cure_started", mca.getName())
                            .withStyle(ChatFormatting.GREEN)
            );
        }
    }

    private static void completeCure(
            VillagerEntityMCA mca,
            Player player,
            ItemStack stack,
            VillagerSupernaturalData data
    ) {
        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.clearedToHuman());
        FactionGearManager.clearTaggedGear(mca);
        mca.removeEffect(ModEffects.SANGUINARE);
        mca.removeEffect(MobEffects.WEAKNESS);
        mca.setHealth(mca.getMaxHealth());
        if (stack != null && player != null) {
            stack.consume(1, player);
        }
        if (mca.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    mca.getX(), mca.getY() + 1.2, mca.getZ(),
                    12, 0.35, 0.4, 0.35, 0.05);
            mca.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, 0.8F, 1.1F);
        }
        if (player instanceof ServerPlayer sp) {
            mca.getVillagerBrain().rewardHearts(sp, 5);
            sp.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.cure_finished", mca.getName())
                            .withStyle(ChatFormatting.GREEN)
            );
        }
    }

    @SubscribeEvent
    public void onPlayerDrinkBlood(BloodDrinkEvent.PlayerDrinkBloodEvent event) {
        if (!VwmCompatConfig.HUNTER_VILLAGER_BITE_RETALIATION.get()) {
            return;
        }
        var entityOpt = event.getBloodSource().getEntity();
        if (entityOpt.isEmpty() || !(entityOpt.get() instanceof VillagerEntityMCA victim)) {
            return;
        }
        VillagerSupernaturalData data = victim.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!data.isHunter()) {
            return;
        }
        LivingEntity biter = event.getVampire().asEntity();
        if (biter != null && !biter.level().isClientSide()) {
            BridgeAdapters.vampirism().applyGarlicRetaliation(biter, 160, Math.min(2, Math.max(0, data.factionLevel() - 1)));
            if (biter instanceof ServerPlayer sp) {
                victim.getVillagerBrain().rewardHearts(sp, -10);
                sp.sendOverlayMessage(
                        Component.translatable("vwm_compat.message.hunter_bite_retaliation", victim.getName())
                                .withStyle(ChatFormatting.DARK_GREEN)
                );
            }
        }
    }

    @SubscribeEvent
    public void onEntityDrinkBlood(BloodDrinkEvent.EntityDrinkBloodEvent event) {
        if (!VwmCompatConfig.HUNTER_VILLAGER_BITE_RETALIATION.get()) {
            return;
        }
        var entityOpt = event.getBloodSource().getEntity();
        if (entityOpt.isEmpty() || !(entityOpt.get() instanceof VillagerEntityMCA victim)) {
            return;
        }
        VillagerSupernaturalData data = victim.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!data.isHunter()) {
            return;
        }
        LivingEntity biter = event.getVampire().asEntity();
        if (biter != null && !biter.level().isClientSide()) {
            BridgeAdapters.vampirism().applyGarlicRetaliation(biter, 140, 0);
        }
    }

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel level)) {
            return;
        }
        if ((mca.tickCount % 20) != 0) {
            return;
        }

        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());

        if (VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get()
                && !data.isSupernatural()
                && mca.hasEffect(ModEffects.SANGUINARE)) {
            int nextTicks = data.sanguinareTicks() + 20;
            if (nextTicks >= SANGUINARE_CONVERT_TICKS) {
                ExtendedCreature.getSafe(mca).ifPresent(ExtendedCreature::makeVampire);
                return;
            }
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.withSanguinareTicks(nextTicks));
            if ((mca.tickCount % 100) == 0) {
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                        mca.getX(), mca.getY() + 1.2, mca.getZ(), 2, 0.2, 0.25, 0.2, 0.01);
            }
            return;
        } else if (data.sanguinareTicks() > 0) {
            data = data.withSanguinareTicks(0);
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data);
        }

        if (data.isCuring()) {
            int remaining = data.curingTicks() - 20;
            if (remaining <= 0) {
                completeCure(mca, null, null, data);
            } else {
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.withCuringTicks(remaining));
                if ((mca.tickCount % 40) == 0) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            mca.getX(), mca.getY() + 1.2, mca.getZ(), 3, 0.25, 0.3, 0.25, 0.02);
                }
            }
            return;
        }

        if (data.isHunter() && VwmCompatConfig.HUNTER_VILLAGER_BITE_RETALIATION.get() && (mca.tickCount % 100) == 0) {
            ExtendedCreature.getSafe(mca).ifPresent(ext -> {
                if (ext.getPoisonousBloodDuration() < 100) {
                    ext.setPoisonousBlood(200);
                }
            });
        }

        if (!data.isVampire()) {
            return;
        }

        boolean inDirectSun = VillagerBrainRules.needsShade(
                data.alignment(),
                level.isBrightOutside(),
                level.isRaining(),
                level.canSeeSky(mca.blockPosition()),
                mca.hasEffect(ModEffects.SUNSCREEN),
                !mca.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),
                VwmCompatConfig.VAMPIRE_VILLAGER_SUN_SHELTER.get()
        );

        if (inDirectSun) {
            int sunInterval = VillagerBrainRules.vampireSunDamageIntervalTicks(data.factionLevel());
            if ((mca.tickCount % sunInterval) == 0 && mca.isAlive()) {
                DamageSource sunDamage = level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(ModDamageTypes.SUN_DAMAGE)
                        .map(DamageSource::new)
                        .orElseGet(() -> mca.damageSources().inFire());
                mca.igniteForSeconds(2);
                mca.hurtServer(level, sunDamage, 1.0F);
            }
            return;
        }

        int healInterval = VillagerBrainRules.bloodHealIntervalTicks(data.factionLevel());
        if ((mca.tickCount % healInterval) == 0
                && mca.getHealth() < mca.getMaxHealth()
                && data.bloodLevel() >= 4
                && (level.isDarkOutside() || !level.canSeeSky(mca.blockPosition()))) {
            mca.heal(1.0F);
            data = data.withBloodLevel(data.bloodLevel() - 1);
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data);
        }
    }

    @SubscribeEvent
    public void onVillagerCaptureFinishPre(FactionVillageEvent.VillagerCaptureFinish.Pre event) {
        if (!VwmCompatConfig.SYNC_TOTEM_WITH_MCA_VILLAGE.get() && !VwmCompatConfig.KEEP_REAL_MCA_VILLAGERS.get()) {
            return;
        }
        boolean hasMca = false;
        for (Villager v : event.getVillager()) {
            if (v instanceof VillagerEntityMCA) {
                hasMca = true;
                break;
            }
        }
        if (!hasMca) {
            return;
        }

        event.setDisableEntityConversion(true);
        if (!VwmCompatConfig.SYNC_TOTEM_WITH_MCA_VILLAGE.get()) {
            return;
        }

        var capturing = event.getCapturingFaction();
        var capId = capturing.unwrapKey().map(k -> k.identifier()).orElse(null);
        boolean isVampireCapture = VampirismFactions.VAMPIRE.getId().equals(capId);
        boolean isHunterCapture = VampirismFactions.HUNTER.getId().equals(capId);

        for (Villager v : event.getVillager()) {
            if (v instanceof VillagerEntityMCA mca) {
                VillagerSupernaturalData current = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
                if (isVampireCapture) {
                    if (VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() || !current.isSupernatural()) {
                        int lvl = mca.isGuard() ? 2 : 1;
                        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                                current.withAlignment(SupernaturalAlignment.VAMPIRE, lvl));
                    }
                } else if (isHunterCapture) {
                    if (current.isVampire()) {
                        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), current.clearedToHuman());
                    } else if (VwmCompatConfig.ENABLE_HUNTER_VILLAGERS.get()
                            && !current.isSupernatural()
                            && !mca.isBaby()
                            && (mca.isGuard() || mca.getRandom().nextFloat() < 0.3F)) {
                        int lvl = mca.isGuard() ? 2 : 1;
                        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                                current.withAlignment(SupernaturalAlignment.HUNTER, lvl));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onBabyJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!mca.isBaby()
                && !mca.getPersistentData().getBooleanOr(SPAWN_ALIGN_CHECKED_TAG, false)
                && VwmCompatConfig.SYNC_TOTEM_WITH_MCA_VILLAGE.get()
                && VwmCompatConfig.NATURAL_VILLAGE_SPAWN_ALIGNMENT_CHANCE.get() > 0.0) {
            mca.getPersistentData().putBoolean(SPAWN_ALIGN_CHECKED_TAG, true);
            VillagerSupernaturalData cur = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (!cur.isSupernatural() && !cur.curedBefore()
                    && mca.getRandom().nextDouble() < VwmCompatConfig.NATURAL_VILLAGE_SPAWN_ALIGNMENT_CHANCE.get()) {
                if (BridgeAdapters.vampirism().isInVampireVillage(mca)) {
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                            cur.withAlignment(SupernaturalAlignment.VAMPIRE, mca.isGuard() ? 2 : 1));
                    return;
                }
                if (VwmCompatConfig.ENABLE_HUNTER_VILLAGERS.get()
                        && BridgeAdapters.vampirism().isInHunterVillage(mca)) {
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                            cur.withAlignment(SupernaturalAlignment.HUNTER, mca.isGuard() ? 2 : 1));
                    return;
                }
            }
        }

        if (!mca.isBaby() || !VwmCompatConfig.ALLOW_VAMPIRE_MARRIAGE_AND_CHILDREN.get()) {
            return;
        }
        if (mca.getPersistentData().getBooleanOr(BIRTH_CHECKED_TAG, false)) {
            return;
        }

        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (data.isSupernatural() || data.curedBefore()) {
            mca.getPersistentData().putBoolean(BIRTH_CHECKED_TAG, true);
            return;
        }

        Optional<FamilyTreeNode> nodeOpt = FamilyTree.get(level).getOrEmpty(mca.getUUID());
        if (nodeOpt.isEmpty()) {
            return;
        }
        FamilyTreeNode node = nodeOpt.get();
        UUID father = node.father();
        UUID mother = node.mother();
        boolean fatherVamp = isVampireParent(level, father);
        boolean motherVamp = isVampireParent(level, mother);
        boolean fatherUnloaded = father != null && level.getEntity(father) == null;
        boolean motherUnloaded = mother != null && level.getEntity(mother) == null;
        if (!fatherVamp && !motherVamp && (fatherUnloaded || motherUnloaded)) {
            return;
        }
        mca.getPersistentData().putBoolean(BIRTH_CHECKED_TAG, true);
        if ((fatherVamp || motherVamp) && mca.getRandom().nextDouble() < VwmCompatConfig.VAMPIRE_INHERITANCE_CHANCE.get()) {
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                    data.withAlignment(SupernaturalAlignment.VAMPIRE, 1));
        }
    }

    private static boolean isVampireParent(ServerLevel level, UUID parentUuid) {
        if (parentUuid == null) {
            return false;
        }
        Entity entity = level.getEntity(parentUuid);
        if (entity instanceof VillagerEntityMCA parentMca) {
            return parentMca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get()).isVampire();
        }
        if (entity instanceof Player parentPlayer) {
            return BridgeAdapters.vampirism().isVampirePlayer(parentPlayer);
        }
        return false;
    }
}
