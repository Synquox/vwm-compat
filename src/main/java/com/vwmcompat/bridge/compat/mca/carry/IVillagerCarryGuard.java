package com.vwmcompat.bridge.compat.mca.carry;

import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface IVillagerCarryGuard {
    VillagerRelationPolicy.CommandDecision checkCarryAllowed(LivingEntity villager, Player player);
}
