package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

public interface IMcaAdapter {
    boolean isAvailable();

    boolean isMcaVillager(Entity entity);

    boolean isMcaGuard(Villager villager);

    void init();
}
