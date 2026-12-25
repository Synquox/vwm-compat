package com.vwmcompat.bridge.adapter;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.compat.forbiddenmagic.ForbiddenMagicCompatModule;
import com.vwmcompat.bridge.compat.forbiddenmagic.GuardedForbiddenMagicAdapter;
import com.vwmcompat.bridge.compat.jawr.GuardedJawrAdapter;
import com.vwmcompat.bridge.compat.jm.JawrMcaModule;
import com.vwmcompat.bridge.compat.mca.GuardedMcaAdapter;
import com.vwmcompat.bridge.compat.vampirism.GuardedVampirismAdapter;
import com.vwmcompat.bridge.compat.vj.VampirismJawrModule;
import com.vwmcompat.bridge.compat.vjm.ThreeWayModule;
import com.vwmcompat.bridge.compat.vm.VampirismMcaModule;
import com.vwmcompat.bridge.compat.werewolves.GuardedWerewolvesAdapter;
import com.vwmcompat.bridge.compat.werewolves.WerewolvesCompatModule;
import com.vwmcompat.bridge.compat.werewolves.WerewolvesMcaRendererFix;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;

import java.util.UUID;

public final class BridgeAdapters {
    private static IVampirismAdapter vampirism = NoopVampirism.INSTANCE;
    private static IJawrAdapter jawr = NoopJawr.INSTANCE;
    private static IMcaAdapter mca = NoopMca.INSTANCE;
    private static IWerewolvesAdapter werewolves = NoopWerewolves.INSTANCE;
    private static IForbiddenMagicAdapter forbiddenMagic = NoopForbiddenMagic.INSTANCE;

    private BridgeAdapters() {
    }

    public static void registerEarlyModBus(IEventBus modEventBus) {
        if (ModPresence.hasMca()) {
            GuardedMcaAdapter.registerModBus(modEventBus);
        }
        if (ModPresence.hasMca() && ModPresence.hasWerewolves()) {
            WerewolvesMcaRendererFix.registerModBus(modEventBus);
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
        werewolves = ModPresence.hasWerewolves()
                ? new GuardedWerewolvesAdapter()
                : NoopWerewolves.INSTANCE;
        forbiddenMagic = ModPresence.hasForbiddenMagic()
                ? new GuardedForbiddenMagicAdapter()
                : NoopForbiddenMagic.INSTANCE;

        mca.init();
        werewolves.init();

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
        if (ModPresence.hasWerewolves()) {
            WerewolvesCompatModule.init();
        }
        if (ModPresence.hasForbiddenMagic()) {
            ForbiddenMagicCompatModule.init();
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

    public static IWerewolvesAdapter werewolves() {
        return werewolves;
    }

    public static IForbiddenMagicAdapter forbiddenMagic() {
        return forbiddenMagic;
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
        @Override public boolean isDisguisedAsVampire(Player player) { return false; }
        @Override public void applyGarlicRetaliation(LivingEntity target, int durationTicks, int amplifier) {}
        @Override public void applyExposedEffect(LivingEntity target, int durationTicks) {}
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
        @Override public boolean isWitchcraftPractitioner(Player player) { return false; }
        @Override public boolean hasGrotesqueEffect(Player player) { return false; }
        @Override public boolean tryApplyCurseToPlayer(Player player, String curseId, int durationTicks) { return false; }
        @Override public void registerCovenVillager(Player leader, LivingEntity villager) {}
        @Override public void removeCovenVillager(Player leader, UUID villagerUuid) {}
    }

    private enum NoopMca implements IMcaAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public boolean isMcaVillager(Entity entity) { return false; }
        @Override public boolean isMcaGuard(Villager villager) { return false; }
        @Override public void init() {}
    }

    private enum NoopWerewolves implements IWerewolvesAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public boolean isWerewolfPlayer(Player player) { return false; }
        @Override public boolean isWerewolfEntity(LivingEntity entity) { return false; }
        @Override public boolean isTransformedWerewolf(Player player) { return false; }
        @Override public void init() {}
    }

    private enum NoopForbiddenMagic implements IForbiddenMagicAdapter {
        INSTANCE;

        @Override public boolean isAvailable() { return false; }
        @Override public boolean isLich(Player player) { return false; }
        @Override public int getLichLevel(Player player) { return 0; }
        @Override public boolean isSoulFormOrPossessing(Player player) { return false; }
        @Override public boolean isPetrified(LivingEntity entity) { return false; }
        @Override public boolean isEthereal(LivingEntity entity) { return false; }
        @Override public boolean isOwnedEtherealUndead(LivingEntity entity) { return false; }
    }
}
