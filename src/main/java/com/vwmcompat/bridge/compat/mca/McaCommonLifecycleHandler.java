package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.RevivalSnapshotData;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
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

import java.util.Map;

public final class McaCommonLifecycleHandler {
    private static final Identifier WEREWOLF_DAMAGE_MOD =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_werewolf_damage");
    private static final Identifier WEREWOLF_SPEED_MOD =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_werewolf_speed");

    // only match recent deaths so reused names dont inherit old state
    private static final long NAME_SNAPSHOT_MAX_AGE_TICKS = 24_000L; // 1 Minecraft day
    private static final long UUID_SNAPSHOT_MAX_AGE_TICKS = 24_000L * 30L; // 30 Minecraft days

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onVillagerDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        FactionGearManager.clearTaggedGear(mca);

        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        if (witch.covenMember()) {
            witch.covenLeader().ifPresent(leaderUuid -> {
                var leader = serverLevel.getServer().getPlayerList().getPlayer(leaderUuid);
                if (leader != null) {
                    BridgeAdapters.jawr().removeCovenVillager(leader, mca.getUUID());
                }
            });
        }
        if (!VwmCompatConfig.PRESERVE_STATE_ACROSS_REVIVAL.get()) {
            return;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerCursesData curses = mca.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
        if (!sup.isSupernatural() && curses.isEmpty() && !witch.isWitch()) {
            return;
        }
        ServerLevel snapshotLevel = serverLevel.getServer().overworld();
        RevivalSnapshotData snapshot = new RevivalSnapshotData(sup, curses, witch, snapshotLevel.getGameTime());
        RevivalSnapshotData.WorldIndex index = pruneExpired(
                snapshotLevel.getData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get()),
                snapshotLevel.getGameTime()
        );
        index = index.put(mca.getUUID().toString(), snapshot);
        String name = mca.getName().getString();
        if (!name.isEmpty()) {
            index = index.put("name:" + name, snapshot);
        }
        snapshotLevel.setData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get(), index);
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
        VillagerWitchData currentWitch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        if (currentSup.isSupernatural() || !currentCurses.isEmpty() || currentSup.curedBefore() || currentWitch.isWitch()) {
            return;
        }

        ServerLevel snapshotLevel = serverLevel.getServer().overworld();
        RevivalSnapshotData.WorldIndex originalIndex = snapshotLevel.getData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get());
        if (originalIndex.entries().isEmpty()) {
            return;
        }
        long now = snapshotLevel.getGameTime();
        RevivalSnapshotData.WorldIndex index = pruneExpired(originalIndex, now);
        String uuidKey = mca.getUUID().toString();
        String nameKey = "name:" + mca.getName().getString();
        RevivalSnapshotData snapshot = index.entries().get(uuidKey);
        String matchedKey = uuidKey;
        if (snapshot == null && mca.tickCount < 20) {
            RevivalSnapshotData byName = index.entries().get(nameKey);
            if (byName != null && (now - byName.snapshotGameTime()) <= NAME_SNAPSHOT_MAX_AGE_TICKS) {
                snapshot = byName;
                matchedKey = nameKey;
            }
        }
        if (snapshot != null) {
            mca.setData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get(), snapshot.supernatural());
            mca.setData(VwmCompatAttachments.VILLAGER_CURSES.get(), snapshot.curses());
            if (snapshot.witch() != null && snapshot.witch().isWitch()) {
                mca.setData(VwmCompatAttachments.VILLAGER_WITCH.get(), snapshot.witch());
                if (snapshot.witch().covenMember()) {
                    snapshot.witch().covenLeader().ifPresent(leaderUuid -> {
                        var leader = serverLevel.getServer().getPlayerList().getPlayer(leaderUuid);
                        if (leader != null) {
                            BridgeAdapters.jawr().registerCovenVillager(leader, mca);
                        }
                    });
                }
            }
            index = index.remove(uuidKey).remove(matchedKey);
            if (matchedKey.equals(nameKey)) {
                final RevivalSnapshotData matchedSnapshot = snapshot;
                for (Map.Entry<String, RevivalSnapshotData> entry : index.entries().entrySet()) {
                    if (!entry.getKey().startsWith("name:") && matchedSnapshot.equals(entry.getValue())) {
                        index = index.remove(entry.getKey());
                    }
                }
            }
            snapshotLevel.setData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get(), index);
        } else if (index != originalIndex) {
            snapshotLevel.setData(VwmCompatAttachments.REVIVAL_SNAPSHOTS.get(), index);
        }
    }

    private static RevivalSnapshotData.WorldIndex pruneExpired(RevivalSnapshotData.WorldIndex index, long now) {
        if (index.entries().isEmpty()) {
            return index;
        }
        RevivalSnapshotData.WorldIndex updated = index;
        for (Map.Entry<String, RevivalSnapshotData> entry : index.entries().entrySet()) {
            String key = entry.getKey();
            long maxAge = key.startsWith("name:") ? NAME_SNAPSHOT_MAX_AGE_TICKS : UUID_SNAPSHOT_MAX_AGE_TICKS;
            long age = now - entry.getValue().snapshotGameTime();
            if (age > maxAge) {
                updated = updated.remove(key);
            }
        }
        return updated;
    }

    @SubscribeEvent
    public void onVillagerTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof VillagerEntityMCA mca)
                || !(mca.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if ((mca.tickCount % 20) != 0) {
            return;
        }
        FactionGearManager.syncGear(mca);
        VillagerSupernaturalData data = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        if (data.isWerewolf() && VwmCompatConfig.PRESERVE_MCA_ON_WEREWOLF_TRANSFORM.get()) {
            boolean fullMoonNight = isFullMoonNight(serverLevel);
            if (fullMoonNight != data.transformed()) {
                data = data.withTransformed(fullMoonNight);
                if (data.factionLevel() < 1) {
                    data = data.withFactionLevel(1);
                }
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
