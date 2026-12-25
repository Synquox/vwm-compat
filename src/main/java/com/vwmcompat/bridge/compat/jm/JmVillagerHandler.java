package com.vwmcompat.bridge.compat.jm;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.compat.mca.FactionGearManager;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import dev.sterner.witchery.core.api.event.PoppetEvent;
import dev.sterner.witchery.core.api.event.RitualGlyphEvent;
import dev.sterner.witchery.core.api.event.VampireAfflictionEvent;
import dev.sterner.witchery.core.api.event.WerewolfAfflictionEvent;
import dev.sterner.witchery.core.registry.WitcheryMobEffects;
import dev.sterner.witchery.core.registry.WitcheryVillagers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.FamilyTree;
import net.conczin.mca.server.world.data.FamilyTreeNode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class JmVillagerHandler {
    private static final int CURSE_DEFAULT_TICKS = 20 * 60 * 5; // 5 minutes
    private static final int MINOR_PLAYER_CURSE_TICKS = 20 * 60; // 1 minute
    private static final String FORTUNE_TELLER_TAG = "vwm_compat_fortune_teller";
    private static final String WITCH_BIRTH_CHECKED_TAG = "vwm_compat_witch_birth_checked";
    private static final String[] INFUSION_POOL = {"overworld", "nether", "end", "light"};
    private static final String[] HOSTILE_WITCH_CURSES = {"witchery:misfortune", "witchery:fragility", "witchery:befuddlement"};

    @SubscribeEvent
    public void onVillagerJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var profHolder = mca.getVillagerData().profession();
        String profId = profHolder.unwrapKey().map(k -> k.identifier().toString()).orElse("");

        if (VwmCompatConfig.PRESERVE_FORTUNE_TELLER_PROFESSION.get()) {
            if ("witchery:fortune_teller".equals(profId)) {
                mca.getPersistentData().putBoolean(FORTUNE_TELLER_TAG, true);
            } else if (mca.getPersistentData().getBooleanOr(FORTUNE_TELLER_TAG, false)
                    && "minecraft:none".equals(profId)) {
                VillagerData current = mca.getVillagerData();
                mca.setVillagerData(current.withProfession(WitcheryVillagers.INSTANCE.getFORTUNE_TELLER_PROFESSION()));
                profId = "witchery:fortune_teller";
            }
        }

        if (VwmCompatConfig.ENABLE_WITCH_VILLAGERS.get() && "witchery:fortune_teller".equals(profId)) {
            VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
            if (!witch.initialized()) {
                if (mca.getRandom().nextDouble() < VwmCompatConfig.FORTUNE_TELLER_WITCH_CHANCE.get()) {
                    String infusion = INFUSION_POOL[mca.getRandom().nextInt(INFUSION_POOL.length)];
                    mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.awakened(1, infusion));
                } else {
                    mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.markInitialized());
                }
            }
        }

        if (mca.isBaby()
                && VwmCompatConfig.ENABLE_WITCH_VILLAGERS.get()
                && VwmCompatConfig.WITCH_INHERITANCE_CHANCE.get() > 0.0
                && !mca.getPersistentData().getBooleanOr(WITCH_BIRTH_CHECKED_TAG, false)) {
            checkWitchInheritance(level, mca);
        }
    }

    private static void checkWitchInheritance(ServerLevel level, VillagerEntityMCA mca) {
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        if (witch.isWitch()) {
            mca.getPersistentData().putBoolean(WITCH_BIRTH_CHECKED_TAG, true);
            return;
        }
        Optional<FamilyTreeNode> nodeOpt = FamilyTree.get(level).getOrEmpty(mca.getUUID());
        if (nodeOpt.isEmpty()) {
            return;
        }
        FamilyTreeNode node = nodeOpt.get();
        UUID father = node.father();
        UUID mother = node.mother();
        boolean fatherWitch = isWitchParent(level, father);
        boolean motherWitch = isWitchParent(level, mother);
        boolean fatherUnloaded = father != null && level.getEntity(father) == null;
        boolean motherUnloaded = mother != null && level.getEntity(mother) == null;
        if (!fatherWitch && !motherWitch && (fatherUnloaded || motherUnloaded)) {
            return;
        }
        mca.getPersistentData().putBoolean(WITCH_BIRTH_CHECKED_TAG, true);
        if ((fatherWitch || motherWitch) && mca.getRandom().nextDouble() < VwmCompatConfig.WITCH_INHERITANCE_CHANCE.get()) {
            mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.awakened(1, "none"));
        }
    }

    private static boolean isWitchParent(ServerLevel level, UUID parentUuid) {
        if (parentUuid == null) {
            return false;
        }
        Entity entity = level.getEntity(parentUuid);
        if (entity instanceof VillagerEntityMCA parentMca) {
            return parentMca.getData(VwmCompatAttachments.VILLAGER_WITCH.get()).isWitch();
        }
        if (entity instanceof Player parentPlayer) {
            return BridgeAdapters.jawr().isWitchcraftPractitioner(parentPlayer);
        }
        return false;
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
        if (!ModPresence.hasVampirism() || VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()) {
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
        double cx = event.getPos().getX() + 0.5;
        double cy = event.getPos().getY() + 0.5;
        double cz = event.getPos().getZ() + 0.5;
        double villagerDistSqr = target.distanceToSqr(cx, cy, cz);
        Player nearestPlayer = level.getNearestPlayer(cx, cy, cz, 6.0, false);
        if (nearestPlayer != null && nearestPlayer.distanceToSqr(cx, cy, cz) < villagerDistSqr) {
            return;
        }

        if (path.contains("remove_curse")) {
            VillagerCursesData curses = target.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
            if (!curses.isEmpty()) {
                target.setData(VwmCompatAttachments.VILLAGER_CURSES.get(), VillagerCursesData.EMPTY);
            }
            VillagerSupernaturalData sup = target.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (sup.isWerewolf()) {
                target.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), sup.clearedToHuman());
            }
            if (VwmCompatConfig.ALLOW_REMOVE_CURSE_CLEAR_WITCH.get()) {
                VillagerWitchData witch = target.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
                if (witch.isWitch()) {
                    if (witch.covenMember()) {
                        witch.covenLeader().ifPresent(leaderUuid -> {
                            var leader = level.getServer().getPlayerList().getPlayer(leaderUuid);
                            if (leader != null) {
                                BridgeAdapters.jawr().removeCovenVillager(leader, target.getUUID());
                            }
                        });
                    }
                    FactionGearManager.clearTaggedGear(target);
                    target.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.clearedToMortal());
                }
            }
            return;
        }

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
        if ((mca.tickCount % 20) != 0) {
            return;
        }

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

        if (VwmCompatConfig.INTEGRATE_BREWS_WITH_MCA_SOCIAL.get() && (mca.tickCount % 40) == 0) {
            Player nearest = level.getNearestPlayer(mca, 6.0);
            if (nearest != null && nearest.hasEffect(WitcheryMobEffects.INSTANCE.getGROTESQUE())) {
                mca.getVillagerBrain().modifyMoodValue(-2);
                if (nearest instanceof ServerPlayer sp) {
                    mca.getVillagerBrain().rewardHearts(sp, -1);
                }
            }
        }

        if (VwmCompatConfig.ENABLE_WITCH_VILLAGERS.get()) {
            VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
            if (witch.isWitch()) {
                tickWitchBehavior(level, mca, witch);
            }
        }
    }

    private static void tickWitchBehavior(ServerLevel level, VillagerEntityMCA mca, VillagerWitchData witch) {
        long now = level.getGameTime();
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (sup.isVampire() && !VwmCompatConfig.ALLOW_VAMPIRE_WITCHCRAFT.get()) {
            return;
        }

        if (!VwmCompatConfig.WITCH_VILLAGER_CASTING.get() || now - witch.lastCastGameTime() < 240L) {
            return;
        }

        LivingEntity attacker = mca.getLastHurtByMob();
        if (attacker != null && attacker.isAlive() && mca.distanceToSqr(attacker) <= 64.0
                && mca.tickCount - mca.getLastHurtByMobTimestamp() < 100) {
            attacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            level.sendParticles(ParticleTypes.WITCH,
                    attacker.getX(), attacker.getY() + 1.0, attacker.getZ(),
                    10, 0.3, 0.4, 0.3, 0.05);
            mca.playSound(SoundEvents.WITCH_THROW, 0.7F, 1.0F);
            mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.withLastCastGameTime(now));
            return;
        }

        if (VwmCompatConfig.WITCH_VILLAGER_HOSTILE_CURSES.get()) {
            Player nearby = level.getNearestPlayer(mca, 7.0);
            if (nearby != null
                    && !nearby.isCreative()
                    && !nearby.isSpectator()
                    && !witch.isCovenLeader(nearby.getUUID())) {
                int hearts = mca.getVillagerBrain().getMemoriesForPlayer(nearby).getHearts();
                if (mca.isHostile() || hearts < -25) {
                    String curse = HOSTILE_WITCH_CURSES[mca.getRandom().nextInt(HOSTILE_WITCH_CURSES.length)];
                    if (BridgeAdapters.jawr().tryApplyCurseToPlayer(nearby, curse, MINOR_PLAYER_CURSE_TICKS)) {
                        level.sendParticles(ParticleTypes.WITCH,
                                nearby.getX(), nearby.getY() + 1.1, nearby.getZ(),
                                12, 0.35, 0.45, 0.35, 0.04);
                        mca.playSound(SoundEvents.WITCH_AMBIENT, 0.7F, 0.85F);
                        mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.withLastCastGameTime(now));
                        return;
                    }
                }
            }
        }

        Optional<UUID> leaderOpt = witch.covenLeader();
        if (leaderOpt.isPresent()) {
            Entity leaderEntity = level.getEntity(leaderOpt.get());
            if (leaderEntity instanceof Player leader && leader.isAlive()
                    && leader.distanceToSqr(mca) <= 64.0
                    && leader.getHealth() < leader.getMaxHealth() - 2.0F) {
                leader.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        leader.getX(), leader.getY() + 1.2, leader.getZ(),
                        6, 0.3, 0.35, 0.3, 0.02);
                mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.withLastCastGameTime(now));
                return;
            }
        }

        List<VillagerEntityMCA> allies = level.getEntitiesOfClass(
                VillagerEntityMCA.class,
                mca.getBoundingBox().inflate(6.0),
                v -> v != mca && v.isAlive() && (v.getHealth() < v.getMaxHealth() - 2.0F || v.isOnFire())
        );
        if (!allies.isEmpty()) {
            VillagerEntityMCA ally = allies.getFirst();
            if (ally.isOnFire()) {
                ally.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0));
            } else {
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
            }
            level.sendParticles(ParticleTypes.WITCH,
                    ally.getX(), ally.getY() + 1.1, ally.getZ(),
                    5, 0.25, 0.3, 0.25, 0.02);
            mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), witch.withLastCastGameTime(now));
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
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof VillagerEntityMCA mca)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        String itemId = stack.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if ("witchery:taglock".equals(itemId) && !VwmCompatConfig.ALLOW_TAGLOCK_AND_POPPETS_ON_MCA.get()) {
            event.setCanceled(true);
            return;
        }

        Player player = event.getEntity();
        if (VwmCompatConfig.ENABLE_WITCH_VILLAGERS.get()
                && VwmCompatConfig.ALLOW_COVEN_VILLAGER_RECRUITMENT.get()
                && player.isShiftKeyDown()
                && !mca.isBaby()
                && "witchery:golden_ritual_chalk".equals(itemId)) {
            VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            if (sup.isVampire() && !VwmCompatConfig.ALLOW_VAMPIRE_WITCHCRAFT.get()) {
                return;
            }
            VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
            if (witch.isCovenLeader(player.getUUID())) {
                return;
            }
            int hearts = mca.getVillagerBrain().getMemoriesForPlayer(player).getHearts();
            if (hearts < 20) {
                if (!mca.level().isClientSide()) {
                    player.sendOverlayMessage(
                            Component.translatable("vwm_compat.message.coven_recruit_low_hearts", mca.getName())
                                    .withStyle(ChatFormatting.YELLOW)
                    );
                }
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
                return;
            }
            if (!mca.level().isClientSide()) {
                String infusion = witch.infusionId();
                if ("none".equals(infusion)) {
                    infusion = INFUSION_POOL[mca.getRandom().nextInt(INFUSION_POOL.length)];
                }
                mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(),
                        witch.awakened(Math.max(1, witch.witchLevel()), infusion).withCovenLeader(player.getUUID(), 1));
                if (VwmCompatConfig.SYNC_MCA_COVEN_TO_JAWR.get()) {
                    if (witch.covenMember() && !witch.isCovenLeader(player.getUUID()) && mca.level() instanceof ServerLevel serverLevel) {
                        witch.covenLeader().ifPresent(oldLeaderUuid -> {
                            var oldLeader = serverLevel.getServer().getPlayerList().getPlayer(oldLeaderUuid);
                            if (oldLeader != null) {
                                BridgeAdapters.jawr().removeCovenVillager(oldLeader, mca.getUUID());
                            }
                        });
                    }
                    BridgeAdapters.jawr().registerCovenVillager(player, mca);
                }
                stack.consume(1, player);
                if (mca.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.WITCH,
                            mca.getX(), mca.getY() + 1.2, mca.getZ(),
                            14, 0.35, 0.45, 0.35, 0.05);
                }
                mca.playSound(SoundEvents.WITCH_CELEBRATE, 0.85F, 1.0F);
                if (player instanceof ServerPlayer sp) {
                    mca.getVillagerBrain().rewardHearts(sp, 5);
                    sp.sendOverlayMessage(
                            Component.translatable("vwm_compat.message.coven_recruited", mca.getName())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE)
                    );
                }
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMcaVillagerPoppetDamage(PoppetEvent.Damage event) {
        if (!VwmCompatConfig.ALLOW_TAGLOCK_AND_POPPETS_ON_MCA.get()
                && event.getOwner() instanceof VillagerEntityMCA) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMcaVillagerDeathPoppet(PoppetEvent.DeathProtection event) {
        if (event.getOwner() instanceof VillagerEntityMCA
                && !VwmCompatConfig.ALLOW_TAGLOCK_AND_POPPETS_ON_MCA.get()) {
            event.setCanceled(true);
        }
    }

    private static void tickVillagerCurse(ServerLevel level, VillagerEntityMCA mca, String curseId) {
        switch (curseId) {
            case "witchery:overheating" -> {
                if (mca.isInWaterOrRain()) {
                    return;
                }
                if ((mca.tickCount % 80) == 0) {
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
                if (level.isBrightOutside() && !level.isRaining() && level.canSeeSky(mca.blockPosition()) && (mca.tickCount % 60) == 0) {
                    mca.igniteForSeconds(2);
                }
            }
            case "witchery:misfortune" -> {
                if ((mca.tickCount % 160) == 0 && mca.getRandom().nextFloat() < 0.25F) {
                    level.sendParticles(ParticleTypes.WITCH, mca.getX(), mca.getY() + 1.0, mca.getZ(), 4, 0.2, 0.3, 0.2, 0.02);
                }
            }
            case "witchery:fragility" -> {
                if ((mca.tickCount % 80) == 0) {
                    mca.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, false));
                }
            }
            case "witchery:walking_nightmare" -> {
                if ((mca.tickCount % 160) == 0) {
                    level.sendParticles(ParticleTypes.SMOKE, mca.getX(), mca.getY() + 1.2, mca.getZ(), 4, 0.25, 0.3, 0.25, 0.01);
                    mca.getVillagerBrain().modifyMoodValue(-1);
                }
            }
            case "witchery:hunger", "witchery:starvation" -> {
                if ((mca.tickCount % 120) == 0) {
                    mca.addEffect(new MobEffectInstance(MobEffects.HUNGER, 140, 0, false, false));
                    mca.getVillagerBrain().modifyMoodValue(-1);
                }
            }
            case "witchery:befuddlement" -> {
                if ((mca.tickCount % 120) == 0) {
                    mca.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0, false, false));
                }
            }
            case "witchery:insanity" -> {
                if ((mca.tickCount % 160) == 0) {
                    mca.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0, false, false));
                    mca.getVillagerBrain().modifyMoodValue(-2);
                }
            }
            case "witchery:poverty", "witchery:scarcity", "witchery:sterility" -> {
                if ((mca.tickCount % 200) == 0) {
                    mca.getVillagerBrain().modifyMoodValue(-1);
                }
            }
            default -> {
            }
        }
    }
}
