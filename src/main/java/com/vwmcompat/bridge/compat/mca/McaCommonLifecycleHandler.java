package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.RevivalSnapshotData;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class McaCommonLifecycleHandler {
    private static final Identifier WEREWOLF_DAMAGE_MOD =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_werewolf_damage");
    private static final Identifier WEREWOLF_SPEED_MOD =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_werewolf_speed");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onVillagerDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !VwmCompatConfig.PRESERVE_STATE_ACROSS_REVIVAL.get()) {
            return;
        }
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerCursesData curses = mca.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
        if (!sup.isSupernatural() && curses.isEmpty()) {
            return;
        }
        RevivalSnapshotData snapshot = new RevivalSnapshotData(sup, curses, serverLevel.getGameTime());
        RevivalSnapshotData.WorldIndex index = serverLevel.getData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get());
        index = index.put(mca.getUUID().toString(), snapshot);
        String name = mca.getName().getString();
        if (!name.isEmpty()) {
            index = index.put("name:" + name, snapshot);
        }
        serverLevel.setData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get(), index);
    }

    @SubscribeEvent
    public void onVillagerJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!VwmCompatConfig.PRESERVE_STATE_ACROSS_REVIVAL.get()) {
            return;
        }
        VillagerSupernaturalData currentSup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerCursesData currentCurses = mca.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
        if (currentSup.isSupernatural() || !currentCurses.isEmpty() || currentSup.curedBefore()) {
            return;
        }

        RevivalSnapshotData.WorldIndex index = serverLevel.getData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get());
        if (index.entries().isEmpty()) {
            return;
        }
        String uuidKey = mca.getUUID().toString();
        String nameKey = "name:" + mca.getName().getString();
        RevivalSnapshotData snapshot = index.entries().get(uuidKey);
        String matchedKey = uuidKey;
        if (snapshot == null && mca.tickCount < 20) {
            snapshot = index.entries().get(nameKey);
            matchedKey = nameKey;
        }
        if (snapshot != null) {
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), snapshot.supernatural());
            mca.setData(VwmCompatAttachments.VILLAGER_CURSES.get(), snapshot.curses());
            index = index.remove(uuidKey).remove(matchedKey);
            serverLevel.setData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get(), index);
        }
    }

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if ((mca.tickCount & 19) != 0) {
            return;
        }
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (data.isWerewolf() && VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            boolean fullMoonNight = isFullMoonNight(serverLevel);
            if (fullMoonNight != data.transformed()) {
                data = new VillagerSupernaturalData(
                        SupernaturalAlignment.WEREWOLF,
                        Math.max(1, data.factionLevel()),
                        0, 0, fullMoonNight, data.curedBefore()
                );
                mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), data);
            }
            applyWerewolfModifiers(mca, data.transformed());
        } else {
            applyWerewolfModifiers(mca, false);
        }
    }

    private static boolean isFullMoonNight(ServerLevel level) {
        if (!level.isDarkOutside()) {
            return false;
        }
        long clock = level.getOverworldClockTime();
        int moonPhase = (int) ((clock / 24000L % 8L + 8L) % 8L);
        return moonPhase == 0;
    }

    private static void applyWerewolfModifiers(VillagerEntityMCA mca, boolean active) {
        AttributeInstance atk = mca.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) {
            if (active && !atk.hasModifier(WEREWOLF_DAMAGE_MOD)) {
                atk.addTransientModifier(new AttributeModifier(WEREWOLF_DAMAGE_MOD, 4.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (!active && atk.hasModifier(WEREWOLF_DAMAGE_MOD)) {
                atk.removeModifier(WEREWOLF_DAMAGE_MOD);
            }
        }
        AttributeInstance spd = mca.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) {
            if (active && !spd.hasModifier(WEREWOLF_SPEED_MOD)) {
                spd.addTransientModifier(new AttributeModifier(WEREWOLF_SPEED_MOD, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!active && spd.hasModifier(WEREWOLF_SPEED_MOD)) {
                spd.removeModifier(WEREWOLF_SPEED_MOD);
            }
        }
    }
}
