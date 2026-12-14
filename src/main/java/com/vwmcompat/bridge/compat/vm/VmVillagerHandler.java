package com.vwmcompat.bridge.compat.vm;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import de.teamlapen.faction.api.event.FactionVillageEvent;
import de.teamlapen.vampirism.api.VampirismFactions;
import de.teamlapen.vampirism.common.core.ModEffects;
import de.teamlapen.vampirism.common.world.entity.ExtendedCreature;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.FamilyTree;
import net.conczin.mca.server.world.data.FamilyTreeNode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
    private static final String SOCIAL_GREETED_TAG = "vwm_compat_faction_greeted";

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

        // Cure in place with a garlic injection or weakness plus a golden apple.
        if (VwmCompatConfig.ENABLE_IN_PLACE_CURE.get() && data.isVampire()) {
            boolean garlicInjection = "vampirism:injection_garlic".equals(itemId);
            boolean weaknessApple = "minecraft:golden_apple".equals(itemId) && mca.hasEffect(MobEffects.WEAKNESS);
            if (garlicInjection || weaknessApple) {
                if (!mca.level().isClientSide()) {
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.clearedToHuman());
                    mca.removeEffect(ModEffects.SANGUINARE);
                    mca.removeEffect(MobEffects.WEAKNESS);
                    mca.setHealth(mca.getMaxHealth());
                    stack.consume(1, player);
                    if (mca.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                mca.getX(), mca.getY() + 1.2, mca.getZ(),
                                12, 0.35, 0.4, 0.35, 0.05);
                        mca.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, 0.8F, 1.1F);
                    }
                    if (player instanceof ServerPlayer sp) {
                        mca.getVillagerBrain().rewardHearts(sp, 5);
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

        // Small heart bonus the first time a same-faction player greets them.
        if (VwmCompatConfig.FACTION_DIALOGUE_REACTIONS.get()
                && !mca.level().isClientSide()
                && player instanceof ServerPlayer serverPlayer
                && data.isSupernatural()) {
            boolean matches = (data.isVampire() && BridgeAdapters.vampirism().isVampirePlayer(serverPlayer))
                    || (data.isHunter() && BridgeAdapters.vampirism().isHunterPlayer(serverPlayer));
            if (matches && !mca.getPersistentData().getBooleanOr(SOCIAL_GREETED_TAG, false)) {
                mca.getPersistentData().putBoolean(SOCIAL_GREETED_TAG, true);
                mca.getVillagerBrain().rewardHearts(serverPlayer, 3);
            }
        }
    }

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!VwmCompatConfig.VAMPIRE_VILLAGER_SUN_SHELTER.get()) {
            return;
        }
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel level)) {
            return;
        }
        if ((mca.tickCount & 19) != 0) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!data.isVampire()) {
            return;
        }

        // Seek shade and take a little fire damage in direct sunlight.
        if (level.isBrightOutside() && !level.isRaining() && level.canSeeSky(mca.blockPosition()) && !mca.hasEffect(ModEffects.SUNSCREEN)) {
            mca.getResidency().getHome()
                    .filter(pos -> pos.dimension() == level.dimension())
                    .ifPresent(pos -> mca.moveTowardsPersistent(pos.pos(), 0.65F, 2));
            if ((mca.tickCount & 39) == 0 && mca.isAlive()) {
                mca.igniteForSeconds(2);
                mca.hurtServer(level, mca.damageSources().inFire(), 1.0F);
            }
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

        // Keep the MCA villager instead of converting it.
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
                        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                                current.withAlignment(SupernaturalAlignment.VAMPIRE, 1));
                    }
                } else if (isHunterCapture && current.isVampire()) {
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), current.clearedToHuman());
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
            // The family tree may not be ready yet; retry on a later join instead of losing inheritance forever.
            return;
        }
        mca.getPersistentData().putBoolean(BIRTH_CHECKED_TAG, true);
        FamilyTreeNode node = nodeOpt.get();
        boolean vampireParent = isVampireParent(level, node.father()) || isVampireParent(level, node.mother());
        if (vampireParent && mca.getRandom().nextDouble() < VwmCompatConfig.VAMPIRE_INHERITANCE_CHANCE.get()) {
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
