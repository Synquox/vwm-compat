package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface IVampirismAdapter {
    boolean isAvailable();

    boolean isVampirePlayer(Player player);

    boolean isHunterPlayer(Player player);

    boolean isInAnyFaction(Player player);

    int getFactionLevel(Player player);

    boolean isVampireEntity(LivingEntity entity);

    boolean isHunterEntity(LivingEntity entity);

    boolean isInBatForm(Player player);

    int getPlayerBlood(Player player);

    int getPlayerMaxBlood(Player player);

    boolean usePlayerBlood(Player player, int amount);

    boolean isInVampireVillage(LivingEntity entity);

    boolean isInHunterVillage(LivingEntity entity);

    boolean modifyPlayerBlood(Player player, int deltaBlood, float saturation);

    boolean isDisguisedAsVampire(Player player);

    void applyGarlicRetaliation(LivingEntity target, int durationTicks, int amplifier);

    void applyExposedEffect(LivingEntity target, int durationTicks);
}
