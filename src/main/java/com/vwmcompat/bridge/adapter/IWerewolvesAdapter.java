package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface IWerewolvesAdapter {
    boolean isAvailable();

    boolean isWerewolfPlayer(Player player);

    boolean isWerewolfEntity(LivingEntity entity);

    boolean isTransformedWerewolf(Player player);

    void init();
}
