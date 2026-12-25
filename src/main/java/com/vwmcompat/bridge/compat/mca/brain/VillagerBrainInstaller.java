package com.vwmcompat.bridge.compat.mca.brain;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.vwmcompat.bridge.ModPresence;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.schedule.Activity;

public final class VillagerBrainInstaller {
    private VillagerBrainInstaller() {
    }

    public static void install(VillagerEntityMCA mca, Brain<VillagerEntityMCA> brain) {
        if (ModPresence.hasVampirism()) {
            brain.addActivity(
                    Activity.CORE,
                    ImmutableList.of(
                            Pair.of(2, new VampireSeekShadeBehavior()),
                            Pair.of(3, new VampireNocturnalScheduleBehavior()),
                            Pair.of(4, new VillagerFleeThreatBehavior()),
                            Pair.of(5, new HunterAlertAndPatrolBehavior())
                    ),
                    ImmutableSet.of(),
                    ImmutableSet.of()
            );
            brain.addActivity(
                    Activity.IDLE,
                    ImmutableList.of(Pair.of(2, new VampireNightHuntBehavior())),
                    ImmutableSet.of(),
                    ImmutableSet.of()
            );
        }
        if (ModPresence.hasJawr()) {
            brain.addActivity(
                    Activity.IDLE,
                    ImmutableList.of(Pair.of(3, new WitchStationActivityBehavior())),
                    ImmutableSet.of(),
                    ImmutableSet.of()
            );
            brain.addActivity(
                    Activity.WORK,
                    ImmutableList.of(Pair.of(4, new WitchStationActivityBehavior())),
                    ImmutableSet.of(),
                    ImmutableSet.of()
            );
        }
    }
}
