package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface IForbiddenMagicAdapter {
    boolean isAvailable();

    boolean isLich(Player player);

    int getLichLevel(Player player);

    boolean isSoulFormOrPossessing(Player player);

    boolean isPetrified(LivingEntity entity);

    boolean isEthereal(LivingEntity entity);

    boolean isOwnedEtherealUndead(LivingEntity entity);
}
