package com.vwmcompat.bridge;

import com.vwmcompat.bridge.compat.mca.brain.VillagerBrainRules;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class VillagerBrainRuleTest {
    @Test
    void needsShadeRespectsSunProtectionAndConfig() {
        assertTrue(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, false, true, false, false, true));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, true, true, false, false, true));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, false, false, false, false, true));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, false, true, true, false, true));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, false, true, false, true, true));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.VAMPIRE, true, false, true, false, false, false));
        assertFalse(VillagerBrainRules.needsShade(SupernaturalAlignment.HUNTER, true, false, true, false, false, true));
    }

    @Test
    void vampireHuntRespectsCooldownThresholdAndLight() {
        assertTrue(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 10, true, true, false, 500L, 100L, 200L));
        assertTrue(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 10, false, false, false, 500L, 100L, 200L));
        assertFalse(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 10, false, true, false, 500L, 100L, 200L));
        assertFalse(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 18, true, true, false, 500L, 100L, 200L));
        assertFalse(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 10, true, true, true, 500L, 100L, 200L));
        assertFalse(VillagerBrainRules.canHuntNow(
                SupernaturalAlignment.VAMPIRE, true, 10, true, true, false, 250L, 100L, 200L));
    }

    @Test
    void huntPlayerAndFleeAndProgressionRules() {
        assertTrue(VillagerBrainRules.shouldHuntPlayer(false, false, false, -25, -20));
        assertFalse(VillagerBrainRules.shouldHuntPlayer(false, false, false, -10, -20));
        assertFalse(VillagerBrainRules.shouldHuntPlayer(true, false, false, -100, -20));
        assertFalse(VillagerBrainRules.shouldHuntPlayer(false, true, false, -100, -20));
        assertFalse(VillagerBrainRules.shouldHuntPlayer(false, false, true, -100, -20));

        assertTrue(VillagerBrainRules.shouldNonGuardFlee(SupernaturalAlignment.NONE, false, false));
        assertTrue(VillagerBrainRules.shouldNonGuardFlee(SupernaturalAlignment.VAMPIRE, false, false));
        assertFalse(VillagerBrainRules.shouldNonGuardFlee(SupernaturalAlignment.HUNTER, false, false));
        assertFalse(VillagerBrainRules.shouldNonGuardFlee(SupernaturalAlignment.VAMPIRE, true, false));
        assertFalse(VillagerBrainRules.shouldNonGuardFlee(SupernaturalAlignment.VAMPIRE, false, true));

        assertEquals(100, VillagerBrainRules.bloodHealIntervalTicks(1));
        assertEquals(60, VillagerBrainRules.bloodHealIntervalTicks(3));
        assertEquals(40, VillagerBrainRules.vampireSunDamageIntervalTicks(2));
        assertEquals(60, VillagerBrainRules.vampireSunDamageIntervalTicks(4));
    }
}
