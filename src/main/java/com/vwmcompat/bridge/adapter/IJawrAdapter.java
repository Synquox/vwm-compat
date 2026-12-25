package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public interface IJawrAdapter {
    boolean isAvailable();

    int getWerewolfLevel(Player player);

    int getJawrVampireLevel(Player player);

    default boolean isWerewolfPlayer(Player player) {
        return getWerewolfLevel(player) > 0;
    }

    boolean isWerewolfEntity(LivingEntity entity);

    boolean isVampireMob(LivingEntity entity);

    boolean isCovenWitch(LivingEntity entity);

    boolean isBoundFamiliar(LivingEntity entity);

    boolean isWitchcraftPractitioner(Player player);

    boolean hasGrotesqueEffect(Player player);

    boolean tryApplyCurseToPlayer(Player player, String curseId, int durationTicks);

    void registerCovenVillager(Player leader, LivingEntity villager);

    void removeCovenVillager(Player leader, UUID villagerUuid);
}
