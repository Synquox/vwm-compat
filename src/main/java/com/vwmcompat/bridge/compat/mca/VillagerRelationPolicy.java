package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.data.SupernaturalAlignment;

import java.util.Set;

public final class VillagerRelationPolicy {
    public enum CommandDecision {
        ALLOW,
        DENY_CURING,
        DENY_INFECTED,
        DENY_STERILE,
        DENY_PICKUP_OPPOSING,
        DENY_HOSTILE_FACTION,
        DENY_NOT_ALLY
    }

    public record TradeDecision(boolean refused, int priceDelta) {
        public static final TradeDecision NORMAL = new TradeDecision(false, 0);
        public static final TradeDecision REFUSE = new TradeDecision(true, 0);
    }

    public record Context(
            SupernaturalAlignment villagerAlignment,
            boolean villagerIsWitch,
            boolean villagerCovenMember,
            boolean isCovenLeader,
            boolean isFamilyOrSpouse,
            int hearts,
            boolean isCuring,
            boolean isInfected,
            boolean blockPickupWhileInfected,
            boolean hasSterilityCurse,
            boolean playerIsVampire,
            boolean playerIsHunter,
            boolean playerIsDisguisedVampire,
            boolean playerIsWitch,
            boolean playerHasGrotesque,
            boolean allowVampireWitchcraft,
            boolean huntersHuntWitches,
            boolean restrictCommands,
            boolean tradeDiscounts
    ) {
        public Context(
                SupernaturalAlignment villagerAlignment,
                boolean villagerIsWitch,
                boolean villagerCovenMember,
                boolean isCovenLeader,
                boolean isFamilyOrSpouse,
                int hearts,
                boolean isCuring,
                boolean hasSterilityCurse,
                boolean playerIsVampire,
                boolean playerIsHunter,
                boolean playerIsDisguisedVampire,
                boolean playerIsWitch,
                boolean playerHasGrotesque,
                boolean allowVampireWitchcraft,
                boolean huntersHuntWitches,
                boolean restrictCommands,
                boolean tradeDiscounts
        ) {
            this(
                    villagerAlignment,
                    villagerIsWitch,
                    villagerCovenMember,
                    isCovenLeader,
                    isFamilyOrSpouse,
                    hearts,
                    isCuring,
                    false,
                    false,
                    hasSterilityCurse,
                    playerIsVampire,
                    playerIsHunter,
                    playerIsDisguisedVampire,
                    playerIsWitch,
                    playerHasGrotesque,
                    allowVampireWitchcraft,
                    huntersHuntWitches,
                    restrictCommands,
                    tradeDiscounts
            );
        }
    }

    private static final Set<String> FACTION_RESTRICTED_COMMANDS = Set.of(
            "hire_short",
            "hire_long",
            "armor",
            "profession",
            "follow",
            "following",
            "stay",
            "staying",
            "move",
            "moving",
            "gohome",
            "sethome",
            "setworkplace",
            "stay_in_village"
    );

    private VillagerRelationPolicy() {
    }

    public static CommandDecision evaluateCommand(Context ctx, String command) {
        if (command == null || command.isEmpty()) {
            return CommandDecision.ALLOW;
        }
        String base = command.contains(".") ? command.substring(0, command.indexOf('.')) : command;

        if ("pick_up".equals(base)) {
            if (ctx.isCuring()) {
                return CommandDecision.DENY_CURING;
            }
            if (ctx.isInfected() && ctx.blockPickupWhileInfected()) {
                return CommandDecision.DENY_INFECTED;
            }
            if (ctx.restrictCommands() && isOpposingFaction(ctx)) {
                return CommandDecision.DENY_PICKUP_OPPOSING;
            }
            return CommandDecision.ALLOW;
        }

        if ("procreate".equals(base) && ctx.hasSterilityCurse()) {
            return CommandDecision.DENY_STERILE;
        }

        if (!ctx.restrictCommands()) {
            return CommandDecision.ALLOW;
        }

        if ("trade".equals(base) && evaluateTrade(ctx).refused()) {
            return CommandDecision.DENY_HOSTILE_FACTION;
        }

        if (!FACTION_RESTRICTED_COMMANDS.contains(base)) {
            return CommandDecision.ALLOW;
        }

        if (ctx.isFamilyOrSpouse() || ctx.isCovenLeader()) {
            return CommandDecision.ALLOW;
        }

        if (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE) {
            if (ctx.playerIsHunter()) {
                return CommandDecision.DENY_HOSTILE_FACTION;
            }
            if (ctx.playerIsVampire() || ctx.playerIsDisguisedVampire()) {
                return CommandDecision.ALLOW;
            }
            if (ctx.villagerIsWitch() && ctx.playerIsWitch() && ctx.allowVampireWitchcraft() && ctx.hearts() >= 25) {
                return CommandDecision.ALLOW;
            }
            return ctx.hearts() >= 50 ? CommandDecision.ALLOW : CommandDecision.DENY_NOT_ALLY;
        }

        if (ctx.villagerAlignment() == SupernaturalAlignment.HUNTER) {
            if (ctx.playerIsVampire() && !ctx.playerIsDisguisedVampire()) {
                return CommandDecision.DENY_HOSTILE_FACTION;
            }
            if (ctx.playerIsHunter()) {
                return CommandDecision.ALLOW;
            }
            if (ctx.playerIsDisguisedVampire() && ctx.hearts() >= 20) {
                return CommandDecision.ALLOW;
            }
            return ctx.hearts() >= 50 ? CommandDecision.ALLOW : CommandDecision.DENY_NOT_ALLY;
        }

        if (ctx.villagerCovenMember()) {
            if (ctx.playerIsHunter() && ctx.huntersHuntWitches()) {
                return CommandDecision.DENY_HOSTILE_FACTION;
            }
            if (ctx.playerIsWitch() && ctx.hearts() >= 25) {
                return CommandDecision.ALLOW;
            }
            return ctx.hearts() >= 45 ? CommandDecision.ALLOW : CommandDecision.DENY_NOT_ALLY;
        }

        return CommandDecision.ALLOW;
    }

    public static TradeDecision evaluateTrade(Context ctx) {
        if (!ctx.tradeDiscounts()) {
            return TradeDecision.NORMAL;
        }

        boolean opposing = isOpposingFaction(ctx);
        if (opposing) {
            if (ctx.hearts() < 0 && !ctx.isFamilyOrSpouse()) {
                return TradeDecision.REFUSE;
            }
            return new TradeDecision(false, ctx.playerHasGrotesque() ? 8 : 5);
        }

        int delta = 0;

        if (ctx.isCovenLeader()) {
            delta -= 4;
        } else if (isAlliedFaction(ctx)) {
            delta -= 2;
        }

        if (ctx.villagerIsWitch() && ctx.playerIsWitch()) {
            if (!ctx.playerIsVampire() || ctx.allowVampireWitchcraft()) {
                delta -= 2;
            }
        }

        if (ctx.playerHasGrotesque() && !ctx.isCovenLeader()) {
            delta += 3;
        }

        if (ctx.villagerAlignment() == SupernaturalAlignment.NONE
                && !ctx.villagerIsWitch()
                && ctx.playerIsVampire()
                && !ctx.playerIsDisguisedVampire()
                && ctx.hearts() < 20) {
            delta += 3;
        }

        if (ctx.villagerAlignment() == SupernaturalAlignment.NONE
                && ctx.playerIsHunter()) {
            delta -= 1;
        }

        if (ctx.villagerIsWitch() && ctx.playerIsHunter() && ctx.huntersHuntWitches()) {
            delta += 4;
        }

        delta = Math.max(-5, Math.min(8, delta));
        return new TradeDecision(false, delta);
    }

    public static int greetHeartDelta(Context ctx) {
        if (isOpposingFaction(ctx)) {
            return -2;
        }
        if (ctx.isCovenLeader()) {
            return 4;
        }
        if (isAlliedFaction(ctx)) {
            return 3;
        }
        if (ctx.villagerIsWitch() && ctx.playerIsWitch()) {
            return (!ctx.playerIsVampire() || ctx.allowVampireWitchcraft()) ? 2 : 0;
        }
        if (ctx.villagerAlignment() == SupernaturalAlignment.NONE && ctx.playerIsHunter()) {
            return 1;
        }
        if (ctx.villagerAlignment() == SupernaturalAlignment.NONE
                && !ctx.villagerIsWitch()
                && ctx.playerIsVampire()
                && !ctx.playerIsDisguisedVampire()) {
            return -1;
        }
        return 0;
    }

    public static int greetMoodDelta(Context ctx) {
        if (isOpposingFaction(ctx) || ctx.playerHasGrotesque()) {
            return -3;
        }
        if (ctx.isCovenLeader() || isAlliedFaction(ctx)) {
            return 3;
        }
        if (ctx.villagerIsWitch() && ctx.playerIsWitch()) {
            return 2;
        }
        return 0;
    }

    private static boolean isAlliedFaction(Context ctx) {
        return (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE && ctx.playerIsVampire())
                || (ctx.villagerAlignment() == SupernaturalAlignment.HUNTER && ctx.playerIsHunter());
    }

    private static boolean isOpposingFaction(Context ctx) {
        if (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE && ctx.playerIsHunter()) {
            return true;
        }
        if (ctx.villagerAlignment() == SupernaturalAlignment.HUNTER
                && ctx.playerIsVampire()
                && !ctx.playerIsDisguisedVampire()) {
            return true;
        }
        return ctx.villagerIsWitch() && ctx.playerIsHunter() && ctx.huntersHuntWitches() && !ctx.isCovenLeader();
    }
}
