package com.vwmcompat.bridge.compat.jm;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import dev.sterner.witchery.core.api.event.RitualGlyphEvent;
import dev.sterner.witchery.core.api.event.VampireAfflictionEvent;
import dev.sterner.witchery.core.api.event.WerewolfAfflictionEvent;
import dev.sterner.witchery.core.registry.WitcheryMobEffects;
import dev.sterner.witchery.core.registry.WitcheryVillagers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class JmVillagerHandler {
    private static final int CURSE_DEFAULT_TICKS = 20 * 60 * 5; // 5 minutes
    private static final String FORTUNE_TELLER_TAG = "vwm_compat_fortune_teller";

    @SubscribeEvent
    public void onVillagerJoin(EntityJoinLevelEvent event) {
        if (!VwmCompatConfig.PRESERVE_FORTUNE_TELLER_PROFESSION.get()
                || !(event.getEntity() instanceof VillagerEntityMCA mca)
                || mca.level().isClientSide()) {
            return;
        }
        var profHolder = mca.getVillagerData().profession();
        String profId = profHolder.unwrapKey().map(k -> k.identifier().toString()).orElse("");
        if ("witchery:fortune_teller".equals(profId)) {
            mca.getPersistentData().putBoolean(FORTUNE_TELLER_TAG, true);
        } else if (mca.getPersistentData().getBooleanOr(FORTUNE_TELLER_TAG, false)
                && "minecraft:none".equals(profId)) {
            VillagerData current = mca.getVillagerData();
            mca.setVillagerData(current.withProfession(WitcheryVillagers.INSTANCE.getFORTUNE_TELLER_PROFESSION()));
        }
    }

    @SubscribeEvent
    public void onVillagerWerewolfInfected(WerewolfAfflictionEvent.VillagerInfected event) {
        if (!(event.getVillager() instanceof VillagerEntityMCA mca)
                || !VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (!VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get()
                && data.isSupernatural()
                && !data.isWerewolf()) {
            event.setCanceled(true);
            return;
        }
        mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                data.withAlignment(SupernaturalAlignment.WEREWOLF, 1));
    }

    @SubscribeEvent
    public void onVillagerHalfBlooded(VampireAfflictionEvent.VillagerHalfBlooded event) {
        if (!(event.getVillager() instanceof VillagerEntityMCA mca)
                || !VwmCompatConfig.REDIRECT_VILLAGER_VAMPIRISM_TO_BRIDGE.get()) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (ModPresence.hasVampirism() && VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
            if (VwmCompatConfig.ALLOW_HYBRID_MCA_VILLAGERS.get() || !data.isSupernatural()) {
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(),
                        data.withAlignment(SupernaturalAlignment.VAMPIRE, 1));
            }
        }
    }

    @SubscribeEvent
    public void onRitualFinished(RitualGlyphEvent.Finished event) {
        ServerLevel level = event.getLevel();
        String path = event.getRecipeId().getPath();
        AABB box = new AABB(event.getPos()).inflate(6.0);
        List<VillagerEntityMCA> nearby = level.getEntitiesOfClass(VillagerEntityMCA.class, box);
        if (nearby.isEmpty()) {
            return;
        }
        VillagerEntityMCA target = nearestVillager(nearby, event.getPos());
        if (target == null) {
            return;
        }

        // remove_curse wipes curses and lycanthropy from the village target, not the whole area.
        if (path.contains("remove_curse")) {
            VillagerCursesData curses = target.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
            if (!curses.isEmpty()) {
                target.setData(VwmCompatAttachments.VILLAGER_CURSES.get(), VillagerCursesData.EMPTY);
            }
            VillagerSupernaturalData sup = target.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (sup.isWerewolf()) {
                target.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), sup.clearedToHuman());
            }
            return;
        }

        // Attach the curse to the nearest villager.
        if (VwmCompatConfig.ALLOW_CURSES_ON_MCA_VILLAGERS.get() && path.startsWith("curse_of_")) {
            String curseId = switch (path) {
                case "curse_of_misfortune" -> "witchery:misfortune";
                case "curse_of_overheating" -> "witchery:overheating";
                case "curse_of_sinking" -> "witchery:sinking";
                case "curse_of_the_undead" -> "witchery:undead";
                default -> "witchery:" + path.substring("curse_of_".length());
            };
            VillagerCursesData curses = target.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
            target.setData(VwmCompatAttachments.VILLAGER_CURSES.get(),
                    curses.withCurse(curseId, CURSE_DEFAULT_TICKS));
        }
    }

    private static VillagerEntityMCA nearestVillager(List<VillagerEntityMCA> villagers, BlockPos pos) {
        VillagerEntityMCA nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (VillagerEntityMCA villager : villagers) {
            double distance = villager.distanceToSqr(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = villager;
            }
        }
        return nearest;
    }

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel level)) {
            return;
        }
        if ((mca.tickCount & 19) != 0) {
            return;
        }

        // Tick curses once per second.
        if (VwmCompatConfig.ALLOW_CURSES_ON_MCA_VILLAGERS.get()) {
            VillagerCursesData curses = mca.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
            if (!curses.isEmpty()) {
                VillagerCursesData updated = curses;
                for (Map.Entry<String, Integer> entry : new ArrayList<>(curses.activeCurses().entrySet())) {
                    String curseId = entry.getKey();
                    int remaining = entry.getValue();
                    tickVillagerCurse(level, mca, curseId);
                    if (remaining > 0) {
                        int next = remaining - 20;
                        updated = next <= 0 ? updated.withoutCurse(curseId) : updated.withCurse(curseId, next);
                    }
                }
                if (updated != curses) {
                    mca.setData(VwmCompatAttachments.VILLAGER_CURSES.get(), updated);
                }
            }
        }

        // Grotesque brew scares nearby villagers.
        if (VwmCompatConfig.INTEGRATE_BREWS_WITH_MCA_SOCIAL.get() && (mca.tickCount & 39) == 0) {
            Player nearest = level.getNearestPlayer(mca, 6.0);
            if (nearest != null && nearest.hasEffect(WitcheryMobEffects.INSTANCE.getGROTESQUE())) {
                mca.getVillagerBrain().modifyMoodValue(-2);
                if (nearest instanceof ServerPlayer sp) {
                    mca.getVillagerBrain().rewardHearts(sp, -1);
                }
            }
        }
    }

    @SubscribeEvent
    public void onGrotesqueApplied(MobEffectEvent.Added event) {
        if (!VwmCompatConfig.INTEGRATE_BREWS_WITH_MCA_SOCIAL.get()) {
            return;
        }
        if (event.getEffectInstance().is(WitcheryMobEffects.INSTANCE.getGROTESQUE())
                && event.getEntity() instanceof Player player
                && player.level() instanceof ServerLevel serverLevel) {
            List<VillagerEntityMCA> nearby = serverLevel.getEntitiesOfClass(
                    VillagerEntityMCA.class, new AABB(player.blockPosition()).inflate(8.0));
            for (VillagerEntityMCA v : nearby) {
                v.getVillagerBrain().modifyMoodValue(-5);
                if (player instanceof ServerPlayer sp) {
                    v.getVillagerBrain().rewardHearts(sp, -2);
                }
            }
        }
    }

    @SubscribeEvent
    public void onTaglockInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof VillagerEntityMCA)) {
            return;
        }
        String itemId = event.getItemStack().typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if ("witchery:taglock".equals(itemId) && !VwmCompatConfig.ALLOW_TAGLOCK_AND_POPPETS_ON_MCA.get()) {
            event.setCanceled(true);
        }
    }

    private static void tickVillagerCurse(ServerLevel level, VillagerEntityMCA mca, String curseId) {
        switch (curseId) {
            case "witchery:overheating" -> {
                if (mca.isInWaterOrRain()) {
                    return;
                }
                if ((mca.tickCount & 79) == 0) {
                    mca.igniteForSeconds(2);
                }
            }
            case "witchery:sinking" -> {
                if (mca.isInWater()) {
                    mca.setDeltaMovement(mca.getDeltaMovement().add(0.0, -0.06, 0.0));
                }
            }
            case "witchery:undead" -> {
                VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
                if (sup.isVampire() && !VwmCompatConfig.CURSE_OF_UNDEAD_AFFECTS_VAMPIRES.get()) {
                    return;
                }
                if (level.isBrightOutside() && !level.isRaining() && level.canSeeSky(mca.blockPosition()) && (mca.tickCount & 59) == 0) {
                    mca.igniteForSeconds(2);
                }
            }
            case "witchery:misfortune" -> {
                if ((mca.tickCount & 159) == 0 && mca.getRandom().nextFloat() < 0.25F) {
                    level.sendParticles(ParticleTypes.WITCH, mca.getX(), mca.getY() + 1.0, mca.getZ(), 4, 0.2, 0.3, 0.2, 0.02);
                }
            }
            case "witchery:fragility" -> {
                if ((mca.tickCount & 79) == 0) {
                    mca.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, false));
                }
            }
            case "witchery:walking_nightmare" -> {
                if ((mca.tickCount & 159) == 0) {
                    level.sendParticles(ParticleTypes.SMOKE, mca.getX(), mca.getY() + 1.2, mca.getZ(), 4, 0.25, 0.3, 0.25, 0.01);
                    mca.getVillagerBrain().modifyMoodValue(-1);
                }
            }
            default -> {
                // Other curses are only tracked so they can be dispelled and restored later.
            }
        }
    }
}
