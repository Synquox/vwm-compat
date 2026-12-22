package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import de.teamlapen.werewolves.common.core.ModEffects;
import de.teamlapen.werewolves.common.world.attachments.WerewolfVillagerAttachment;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class WerewolvesMcaHandler {

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_ON_WEREWOLVES_ADDON.get()) {
            return;
        }
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || mca.level().isClientSide()
                || (mca.tickCount & 19) != 0) {
            return;
        }
        // Mirror Werewolves-addon villager flag onto the bridge attachment and clear the addon flag
        // so MCA villagers never lose their identity to entity replacement.
        WerewolfVillagerAttachment.getOpt(mca).ifPresent(att -> {
            if (att.isWerewolf()) {
                VillagerSupernaturalData current = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
                if (VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() || !current.isSupernatural()) {
                    mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                            current.withAlignment(SupernaturalAlignment.WEREWOLF, 1));
                }
                att.setWerewolf(false, mca.getRandom());
            }
        });
    }

    @SubscribeEvent
    public void onLupusSanguinemApplicable(MobEffectEvent.Applicable event) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_ON_WEREWOLVES_ADDON.get()
                || !event.getEffectInstance().is(ModEffects.LUPUS_SANGUINEM)
                || !(event.getEntity() instanceof VillagerEntityMCA mca)) {
            return;
        }
        VillagerSupernaturalData current = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (current.isWerewolf()
                || (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() && current.isSupernatural())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onLupusSanguinemExpired(MobEffectEvent.Expired event) {
        if (!VwmCompatConfig.KEEP_REAL_MCA_ON_WEREWOLVES_ADDON.get()
                || !(event.getEntity() instanceof VillagerEntityMCA mca)
                || mca.level().isClientSide()) {
            return;
        }
        var instance = event.getEffectInstance();
        if (instance != null && instance.is(ModEffects.LUPUS_SANGUINEM)) {
            VillagerSupernaturalData current = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() || !current.isSupernatural()) {
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                        current.withAlignment(SupernaturalAlignment.WEREWOLF, 1));
            }
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!VwmCompatConfig.ENABLE_IN_PLACE_CURE.get()
                || !VwmCompatConfig.KEEP_REAL_MCA_ON_WEREWOLVES_ADDON.get()
                || !(event.getTarget() instanceof VillagerEntityMCA mca)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        String itemId = stack.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if (!"werewolves:injection_un_werewolf".equals(itemId)) {
            return;
        }

        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!data.isWerewolf()) {
            return;
        }

        Player player = event.getEntity();
        if (!mca.level().isClientSide()) {
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data.clearedToHuman());
            mca.removeEffect(ModEffects.LUPUS_SANGUINEM);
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
    }
}
