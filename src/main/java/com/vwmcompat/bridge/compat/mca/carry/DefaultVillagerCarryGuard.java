package com.vwmcompat.bridge.compat.mca.carry;

import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import com.vwmcompat.bridge.compat.mca.VillagerSocialCoordinator;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class DefaultVillagerCarryGuard implements IVillagerCarryGuard {
    public static final DefaultVillagerCarryGuard INSTANCE = new DefaultVillagerCarryGuard();

    private DefaultVillagerCarryGuard() {
    }

    @Override
    public VillagerRelationPolicy.CommandDecision checkCarryAllowed(LivingEntity villager, Player player) {
        if (!(villager instanceof VillagerEntityMCA mca) || player == null) {
            return VillagerRelationPolicy.CommandDecision.ALLOW;
        }
        return VillagerRelationPolicy.evaluateCommand(VillagerSocialCoordinator.buildContext(mca, player), "pick_up");
    }
}
