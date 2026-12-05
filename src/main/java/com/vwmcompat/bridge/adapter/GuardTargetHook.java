package com.vwmcompat.bridge.adapter;

import net.minecraft.world.entity.LivingEntity;

public final class GuardTargetHook {
    @FunctionalInterface
    public interface GuardEnemyPredicate {
        Boolean evaluate(LivingEntity guard, LivingEntity candidate);
    }

    private static volatile GuardEnemyPredicate overridePredicate = null;

    private GuardTargetHook() {
    }

    public static void setOverridePredicate(GuardEnemyPredicate predicate) {
        overridePredicate = predicate;
    }

    public static Boolean evaluate(LivingEntity guard, LivingEntity candidate) {
        GuardEnemyPredicate predicate = overridePredicate;
        return predicate != null ? predicate.evaluate(guard, candidate) : null;
    }
}
