package com.vwmcompat.bridge.adapter;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.trading.MerchantOffers;

public final class VillagerSocialHook {
    public interface Handler {
        boolean allowCommand(LivingEntity villager, ServerPlayer player, String command);

        void adjustOffers(LivingEntity villager, MerchantOffers offers);

        float modifyMeleeDamage(LivingEntity attacker, LivingEntity target, ServerLevel level, float baseDamage);

        void onMeleeHit(LivingEntity attacker, LivingEntity target, ServerLevel level);
    }

    private static volatile Handler handler = null;

    private VillagerSocialHook() {
    }

    public static void setHandler(Handler next) {
        handler = next;
    }

    public static boolean allowCommand(LivingEntity villager, ServerPlayer player, String command) {
        Handler h = handler;
        return h == null || h.allowCommand(villager, player, command);
    }

    public static void adjustOffers(LivingEntity villager, MerchantOffers offers) {
        Handler h = handler;
        if (h != null) {
            h.adjustOffers(villager, offers);
        }
    }

    public static float modifyMeleeDamage(LivingEntity attacker, Entity target, ServerLevel level, float baseDamage) {
        Handler h = handler;
        if (h != null && target instanceof LivingEntity living) {
            return h.modifyMeleeDamage(attacker, living, level, baseDamage);
        }
        return baseDamage;
    }

    public static void onMeleeHit(LivingEntity attacker, Entity target, ServerLevel level) {
        Handler h = handler;
        if (h != null && target instanceof LivingEntity living) {
            h.onMeleeHit(attacker, living, level);
        }
    }
}
