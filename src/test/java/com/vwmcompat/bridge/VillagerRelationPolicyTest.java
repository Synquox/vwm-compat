package com.vwmcompat.bridge;

import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy.CommandDecision;
import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy.Context;
import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy.TradeDecision;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class VillagerRelationPolicyTest {
    private static Context ctx(
            SupernaturalAlignment align,
            boolean villagerWitch,
            boolean covenMember,
            boolean covenLeader,
            boolean family,
            int hearts,
            boolean curing,
            boolean sterile,
            boolean playerVamp,
            boolean playerHunter,
            boolean disguised,
            boolean playerWitch,
            boolean grotesque,
            boolean allowVampWitch,
            boolean huntersHuntWitches
    ) {
        return new Context(
                align, villagerWitch, covenMember, covenLeader, family, hearts, curing, sterile,
                playerVamp, playerHunter, disguised, playerWitch, grotesque,
                allowVampWitch, huntersHuntWitches, true, true
        );
    }

    @Test
    void curingBlocksPickUpAndSterilityBlocksProcreate() {
        Context curing = ctx(SupernaturalAlignment.VAMPIRE, false, false, false, true, 100, true, false,
                true, false, false, false, false, true, false);
        assertEquals(CommandDecision.DENY_CURING, VillagerRelationPolicy.evaluateCommand(curing, "pick_up"));

        Context sterile = ctx(SupernaturalAlignment.NONE, false, false, false, true, 100, false, true,
                false, false, false, false, false, true, false);
        assertEquals(CommandDecision.DENY_STERILE, VillagerRelationPolicy.evaluateCommand(sterile, "procreate"));

        Context infected = new Context(
                SupernaturalAlignment.NONE, false, false, false, true, 100,
                false, true, true, false,
                false, false, false, false, false,
                true, false, true, true
        );
        assertEquals(CommandDecision.DENY_INFECTED, VillagerRelationPolicy.evaluateCommand(infected, "pick_up"));
    }

    @Test
    void vampireVillagerCommandsAndTradesRespectFactions() {
        Context vampPlayer = ctx(SupernaturalAlignment.VAMPIRE, false, false, false, false, 10, false, false,
                true, false, false, false, false, true, false);
        assertEquals(CommandDecision.ALLOW, VillagerRelationPolicy.evaluateCommand(vampPlayer, "follow"));
        assertEquals(-2, VillagerRelationPolicy.evaluateTrade(vampPlayer).priceDelta());
        assertFalse(VillagerRelationPolicy.evaluateTrade(vampPlayer).refused());

        Context hunterLowHearts = ctx(SupernaturalAlignment.VAMPIRE, false, false, false, false, -10, false, false,
                false, true, false, false, false, true, false);
        assertEquals(CommandDecision.DENY_HOSTILE_FACTION, VillagerRelationPolicy.evaluateCommand(hunterLowHearts, "hire_short"));
        assertEquals(CommandDecision.DENY_PICKUP_OPPOSING, VillagerRelationPolicy.evaluateCommand(hunterLowHearts, "pick_up"));
        assertEquals(TradeDecision.REFUSE, VillagerRelationPolicy.evaluateTrade(hunterLowHearts));

        Context humanLowHearts = ctx(SupernaturalAlignment.VAMPIRE, false, false, false, false, 10, false, false,
                false, false, false, false, false, true, false);
        assertEquals(CommandDecision.DENY_NOT_ALLY, VillagerRelationPolicy.evaluateCommand(humanLowHearts, "follow"));
        assertEquals(CommandDecision.DENY_NOT_ALLY, VillagerRelationPolicy.evaluateCommand(humanLowHearts, "following"));
        assertEquals(CommandDecision.DENY_NOT_ALLY, VillagerRelationPolicy.evaluateCommand(humanLowHearts, "staying"));
        assertEquals(CommandDecision.DENY_NOT_ALLY, VillagerRelationPolicy.evaluateCommand(humanLowHearts, "moving"));
    }

    @Test
    void hunterVillagerHonorsHuntersAndRejectsUndisguisedVampires() {
        Context hunterAlly = ctx(SupernaturalAlignment.HUNTER, false, false, false, false, 0, false, false,
                false, true, false, false, false, true, false);
        assertEquals(CommandDecision.ALLOW, VillagerRelationPolicy.evaluateCommand(hunterAlly, "armor"));
        assertEquals(-2, VillagerRelationPolicy.evaluateTrade(hunterAlly).priceDelta());

        Context undisguisedVamp = ctx(SupernaturalAlignment.HUNTER, false, false, false, false, -5, false, false,
                true, false, false, false, false, true, false);
        assertEquals(CommandDecision.DENY_HOSTILE_FACTION, VillagerRelationPolicy.evaluateCommand(undisguisedVamp, "follow"));
        assertTrue(VillagerRelationPolicy.evaluateTrade(undisguisedVamp).refused());

        Context disguisedVamp = ctx(SupernaturalAlignment.HUNTER, false, false, false, false, 25, false, false,
                true, false, true, false, false, true, false);
        assertEquals(CommandDecision.ALLOW, VillagerRelationPolicy.evaluateCommand(disguisedVamp, "follow"));
        assertFalse(VillagerRelationPolicy.evaluateTrade(disguisedVamp).refused());
    }

    @Test
    void covenWitchObeysLeaderAndDiscountsCovenTrades() {
        Context leader = ctx(SupernaturalAlignment.NONE, true, true, true, false, 20, false, false,
                false, false, false, true, false, true, false);
        assertEquals(CommandDecision.ALLOW, VillagerRelationPolicy.evaluateCommand(leader, "hire_long"));
        assertEquals(-5, VillagerRelationPolicy.evaluateTrade(leader).priceDelta());
        assertEquals(4, VillagerRelationPolicy.greetHeartDelta(leader));

        Context vampWitchLeader = ctx(SupernaturalAlignment.VAMPIRE, true, true, true, false, 20, false, false,
                true, false, false, true, false, true, false);
        assertEquals(CommandDecision.ALLOW, VillagerRelationPolicy.evaluateCommand(vampWitchLeader, "follow"));
        assertEquals(-5, VillagerRelationPolicy.evaluateTrade(vampWitchLeader).priceDelta());

        Context hunterWhenHuntingWitches = ctx(SupernaturalAlignment.NONE, true, true, false, false, -5, false, false,
                false, true, false, false, false, true, true);
        assertEquals(CommandDecision.DENY_HOSTILE_FACTION, VillagerRelationPolicy.evaluateCommand(hunterWhenHuntingWitches, "follow"));
        assertTrue(VillagerRelationPolicy.evaluateTrade(hunterWhenHuntingWitches).refused());
    }
}
