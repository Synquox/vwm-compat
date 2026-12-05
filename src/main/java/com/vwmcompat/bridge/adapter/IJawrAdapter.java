package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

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
}
