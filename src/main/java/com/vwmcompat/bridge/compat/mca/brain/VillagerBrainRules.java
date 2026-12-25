package com.vwmcompat.bridge.compat.mca.brain;

import com.vwmcompat.bridge.data.SupernaturalAlignment;

public final class VillagerBrainRules {
    public static final int DEFAULT_MAX_FACTION_LEVEL = 5;
    public static final int VAMPIRE_HUNT_BLOOD_THRESHOLD = 12;

    private VillagerBrainRules() {
    }

    public static boolean needsShade(
            SupernaturalAlignment alignment,
            boolean brightOutside,
            boolean raining,
            boolean canSeeSky,
            boolean hasSunscreen,
            boolean wearingHelmet,
            boolean sunShelterEnabled
    ) {
        return sunShelterEnabled
                && alignment == SupernaturalAlignment.VAMPIRE
                && brightOutside
                && !raining
                && canSeeSky
                && !hasSunscreen
                && !wearingHelmet;
    }

    public static boolean shouldPreferIndoorRest(
            SupernaturalAlignment alignment,
            int factionLevel,
            boolean brightOutside,
            boolean hasSunscreen,
            boolean wearingHelmet
    ) {
        if (alignment != SupernaturalAlignment.VAMPIRE) {
            return false;
        }
        if (!brightOutside || hasSunscreen || wearingHelmet) {
            return false;
        }
        return factionLevel >= 0;
    }

    public static boolean canHuntNow(
            SupernaturalAlignment alignment,
            boolean huntingEnabled,
            int bloodLevel,
            boolean isDarkOutside,
            boolean canSeeSky,
            boolean isCuring,
            long gameTime,
            long lastBiteGameTime,
            long cooldownTicks
    ) {
        if (!huntingEnabled || alignment != SupernaturalAlignment.VAMPIRE || isCuring) {
            return false;
        }
        if (bloodLevel > VAMPIRE_HUNT_BLOOD_THRESHOLD) {
            return false;
        }
        if (!isDarkOutside && canSeeSky) {
            return false;
        }
        return (gameTime - lastBiteGameTime) >= cooldownTicks;
    }

    public static boolean shouldHuntPlayer(
            boolean isCreativeOrSpectator,
            boolean isVampirePlayer,
            boolean isDisguisedVampire,
            int playerHearts,
            int heartThreshold
    ) {
        if (isCreativeOrSpectator || isVampirePlayer || isDisguisedVampire) {
            return false;
        }
        return playerHearts < heartThreshold;
    }

    public static boolean shouldNonGuardFlee(
            SupernaturalAlignment selfAlignment,
            boolean isGuard,
            boolean isCuring
    ) {
        if (isGuard || isCuring) {
            return false;
        }
        return selfAlignment != SupernaturalAlignment.HUNTER;
    }

    public static int bloodHealIntervalTicks(int factionLevel) {
        return factionLevel >= 3 ? 60 : 100;
    }

    public static int vampireSunDamageIntervalTicks(int factionLevel) {
        return factionLevel >= 4 ? 60 : 40;
    }

    public static float nextFactionLevelFromCount(int currentLevel, int currentActions, int requiredActions) {
        if (currentLevel >= DEFAULT_MAX_FACTION_LEVEL || currentActions < requiredActions) {
            return currentLevel;
        }
        return Math.min(DEFAULT_MAX_FACTION_LEVEL, currentLevel + 1);
    }
}
