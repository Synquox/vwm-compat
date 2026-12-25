package com.vwmcompat.bridge.compat.mca.dialogue;

import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import com.vwmcompat.bridge.data.SupernaturalAlignment;

public final class DialogueCategory {
    public static final int VARIANTS = 3;

    private DialogueCategory() {
    }

    public static String selectKey(VillagerRelationPolicy.Context ctx, String command, int variantSeed) {
        if (command == null || command.isEmpty()) {
            return null;
        }
        String base = command.contains(".") ? command.substring(0, command.indexOf('.')) : command;
        int variant = Math.floorMod(variantSeed, VARIANTS) + 1;

        boolean isGreetOrChat = "greet".equals(base) || "chat".equals(base);
        boolean isRomance = "flirt".equals(base) || "kiss".equals(base) || "hug".equals(base);

        if (isGreetOrChat && ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE && ctx.villagerIsWitch()) {
            return "vwm_compat.dialogue.vampire_witch.greet." + variant;
        }

        if (isGreetOrChat) {
            if (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE) {
                if (ctx.playerIsHunter()) {
                    return "vwm_compat.dialogue.vampire.hunter." + variant;
                }
                if (ctx.playerIsVampire()) {
                    return "vwm_compat.dialogue.vampire.ally." + variant;
                }
                return "vwm_compat.dialogue.vampire.neutral." + variant;
            }
            if (ctx.villagerAlignment() == SupernaturalAlignment.HUNTER) {
                if (ctx.playerIsVampire() && !ctx.playerIsDisguisedVampire()) {
                    return "vwm_compat.dialogue.hunter.vampire." + variant;
                }
                if (ctx.playerIsDisguisedVampire()) {
                    return "vwm_compat.dialogue.hunter.suspicious." + variant;
                }
                if (ctx.playerIsHunter()) {
                    return "vwm_compat.dialogue.hunter.ally." + variant;
                }
                return null;
            }
            if (ctx.villagerIsWitch()) {
                if (ctx.isCovenLeader()) {
                    return "vwm_compat.dialogue.witch.leader." + variant;
                }
                if (ctx.playerIsHunter() && ctx.huntersHuntWitches()) {
                    return "vwm_compat.dialogue.witch.hunter_warn." + variant;
                }
                if (ctx.playerIsWitch()) {
                    return "vwm_compat.dialogue.witch.ally." + variant;
                }
            }
            if (ctx.playerHasGrotesque()) {
                return "vwm_compat.dialogue.human.grotesque." + variant;
            }
            if (ctx.playerIsVampire() && !ctx.playerIsDisguisedVampire()) {
                return "vwm_compat.dialogue.human.vampire." + variant;
            }
            return null;
        }

        if (isRomance) {
            if (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE && ctx.playerIsHunter()) {
                return "vwm_compat.dialogue.romance.rival." + variant;
            }
            if (ctx.villagerAlignment() == SupernaturalAlignment.HUNTER
                    && ctx.playerIsVampire()
                    && !ctx.playerIsDisguisedVampire()) {
                return "vwm_compat.dialogue.romance.rival." + variant;
            }
            if (ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE && !ctx.playerIsVampire()) {
                return "vwm_compat.dialogue.romance.vampire_mortal." + variant;
            }
            if (ctx.villagerIsWitch() && ctx.villagerAlignment() == SupernaturalAlignment.VAMPIRE) {
                return "vwm_compat.dialogue.romance.vampire_witch." + variant;
            }
            return null;
        }

        if ("procreate".equals(base) && ctx.hasSterilityCurse()) {
            return "vwm_compat.dialogue.sterile.1";
        }

        return null;
    }
}
