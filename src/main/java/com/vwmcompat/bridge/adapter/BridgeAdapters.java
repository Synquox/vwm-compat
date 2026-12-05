package com.vwmcompat.bridge.adapter;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.compat.jawr.GuardedJawrAdapter;
import com.vwmcompat.bridge.compat.jm.JawrMcaModule;
import com.vwmcompat.bridge.compat.mca.GuardedMcaAdapter;
import com.vwmcompat.bridge.compat.vampirism.GuardedVampirismAdapter;
import com.vwmcompat.bridge.compat.vj.VampirismJawrModule;
import com.vwmcompat.bridge.compat.vjm.ThreeWayModule;
import com.vwmcompat.bridge.compat.vm.VampirismMcaModule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;

public final class BridgeAdapters {
    private static IVampirismAdapter vampirism = NoopVampirism.INSTANCE;
    private static IJawrAdapter jawr = NoopJawr.INSTANCE;
    private static IMcaAdapter mca = NoopMca.INSTANCE;

    private BridgeAdapters() {
    }

    public static void registerEarlyModBus(IEventBus modEventBus) {
        if (ModPresence.hasMca()) {
            GuardedMcaAdapter.registerModBus(modEventBus);
        }
    }

    public static void initAll() {
        vampirism = ModPresence.hasVampirism()
                ? new GuardedVampirismAdapter()
                : NoopVampirism.INSTANCE;
        jawr = ModPresence.hasJawr()
                ? new GuardedJawrAdapter()
                : NoopJawr.INSTANCE;
        mca = ModPresence.hasMca()
                ? new GuardedMcaAdapter()
                : NoopMca.INSTANCE;

        mca.init();

        if (ModPresence.hasVampirismAndJawr()) {
            VampirismJawrModule.init();
        }
        if (ModPresence.hasVampirismAndMca()) {
            VampirismMcaModule.init();
        }
        if (ModPresence.hasJawrAndMca()) {
            JawrMcaModule.init();
        }
        if (ModPresence.hasAllThree()) {
            ThreeWayModule.init();
        }
    }

    public static IVampirismAdapter vampirism() {
        return vampirism;
    }

    public static IJawrAdapter jawr() {
        return jawr;
    }

    public static IMcaAdapter mca() {
        return mca;
    }

    private enum NoopVampirism implements IVampirismAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public boolean isVampirePlayer(Player player) { return false; }
        @Override public boolean isHunterPlayer(Player player) { return false; }
        @Override public boolean isInAnyFaction(Player player) { return false; }
        @Override public int getFactionLevel(Player player) { return 0; }
        @Override public boolean isVampireEntity(LivingEntity entity) { return false; }
        @Override public boolean isHunterEntity(LivingEntity entity) { return false; }
        @Override public boolean isInBatForm(Player player) { return false; }
        @Override public int getPlayerBlood(Player player) { return 0; }
        @Override public int getPlayerMaxBlood(Player player) { return 0; }
        @Override public boolean usePlayerBlood(Player player, int amount) { return false; }
        @Override public boolean isInVampireVillage(LivingEntity entity) { return false; }
        @Override public boolean isInHunterVillage(LivingEntity entity) { return false; }
        @Override public boolean modifyPlayerBlood(Player player, int deltaBlood, float saturation) { return false; }
    }

    private enum NoopJawr implements IJawrAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public int getWerewolfLevel(Player player) { return 0; }
        @Override public int getJawrVampireLevel(Player player) { return 0; }
        @Override public boolean isWerewolfEntity(LivingEntity entity) { return false; }
        @Override public boolean isVampireMob(LivingEntity entity) { return false; }
        @Override public boolean isCovenWitch(LivingEntity entity) { return false; }
        @Override public boolean isBoundFamiliar(LivingEntity entity) { return false; }
    }

    private enum NoopMca implements IMcaAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public boolean isMcaVillager(Entity entity) { return false; }
        @Override public boolean isMcaGuard(Villager villager) { return false; }
        @Override public void init() {}
    }
}
