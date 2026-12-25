package com.vwmcompat.bridge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class VwmCompatConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_BRIDGE_LOGS;

    public static final ModConfigSpec.BooleanValue UNIFY_VAMPIRISM_OWNERSHIP;
    public static final ModConfigSpec.BooleanValue ALLOW_VAMPIRE_WEREWOLF_HYBRID;
    public static final ModConfigSpec.BooleanValue ALLOW_VAMPIRE_WITCHCRAFT;
    public static final ModConfigSpec.BooleanValue UNIFY_BLOOD_ECONOMY;
    public static final ModConfigSpec.BooleanValue PREVENT_DOUBLE_SUN_DAMAGE;
    public static final ModConfigSpec.BooleanValue UNIFY_GARLIC_DEBUFFS;
    public static final ModConfigSpec.BooleanValue ALLOW_JAWR_CURE_VAMPIRISM;
    public static final ModConfigSpec.BooleanValue SUPPRESS_JAWR_BLOOD_HEALING;
    public static final ModConfigSpec.BooleanValue CURSE_OF_UNDEAD_AFFECTS_VAMPIRES;
    public static final ModConfigSpec.BooleanValue GUARD_POPPET_DAMAGE_LOOPS;
    public static final ModConfigSpec.BooleanValue PROTECT_FAMILIARS_FROM_MINIONS;
    public static final ModConfigSpec.BooleanValue PREVENT_BROOM_IN_BAT_FORM;
    public static final ModConfigSpec.BooleanValue SYNC_VAMPIRISM_IN_SPIRIT_WORLD;
    public static final ModConfigSpec.BooleanValue HUNTERS_HUNT_WEREWOLVES;
    public static final ModConfigSpec.BooleanValue HUNTERS_HUNT_WITCHES;
    public static final ModConfigSpec.BooleanValue HOLY_WATER_AFFECTS_JAWR_VAMPIRES;
    public static final ModConfigSpec.BooleanValue SUPPRESS_JAWR_VAMPIRE_HUD;
    public static final ModConfigSpec.BooleanValue RESOLVE_V_KEYBIND_CONFLICT;
    public static final ModConfigSpec.BooleanValue SUNSTONE_PENDANT_MITIGATES_SUN;
    public static final ModConfigSpec.BooleanValue ALLOW_VAMPIRISM_CRUCIBLE_ABILITIES;

    public static final ModConfigSpec.BooleanValue KEEP_REAL_MCA_VILLAGERS;
    public static final ModConfigSpec.BooleanValue ENABLE_IN_PLACE_CURE;
    public static final ModConfigSpec.BooleanValue VAMPIRE_VILLAGER_SUN_SHELTER;
    public static final ModConfigSpec.BooleanValue GUARDS_TARGET_HOSTILE_VAMPIRES;
    public static final ModConfigSpec.BooleanValue SYNC_TOTEM_WITH_MCA_VILLAGE;
    public static final ModConfigSpec.BooleanValue ALLOW_VAMPIRE_MARRIAGE_AND_CHILDREN;
    public static final ModConfigSpec.DoubleValue VAMPIRE_INHERITANCE_CHANCE;
    public static final ModConfigSpec.BooleanValue PRESERVE_STATE_ACROSS_REVIVAL;
    public static final ModConfigSpec.BooleanValue RENDER_VILLAGER_VAMPIRE_OVERLAY;
    public static final ModConfigSpec.BooleanValue FACTION_DIALOGUE_REACTIONS;
    public static final ModConfigSpec.BooleanValue RESPECT_BAT_FORM_DIMENSIONS;
    public static final ModConfigSpec.BooleanValue ENABLE_HUNTER_VILLAGERS;
    public static final ModConfigSpec.BooleanValue ENABLE_VAMPIRE_VILLAGER_HUNTING;
    public static final ModConfigSpec.DoubleValue VAMPIRE_VILLAGER_BITE_INFECTION_CHANCE;
    public static final ModConfigSpec.BooleanValue HUNTER_VILLAGER_BITE_RETALIATION;
    public static final ModConfigSpec.BooleanValue REQUIRE_THREE_STEP_CURE;
    public static final ModConfigSpec.BooleanValue ENABLE_FACTION_TRADE_DISCOUNTS;
    public static final ModConfigSpec.BooleanValue ENABLE_BONUS_FACTION_TRADES;
    public static final ModConfigSpec.BooleanValue ENABLE_FACTION_COMMAND_RESTRICTIONS;
    public static final ModConfigSpec.DoubleValue NATURAL_VILLAGE_SPAWN_ALIGNMENT_CHANCE;
    public static final ModConfigSpec.IntValue VAMPIRE_HUNT_PLAYER_HEART_THRESHOLD;
    public static final ModConfigSpec.BooleanValue BLOCK_PICKUP_WHILE_INFECTED;
    public static final ModConfigSpec.BooleanValue ENABLE_FACTION_VISUAL_GEAR;
    public static final ModConfigSpec.BooleanValue ROMANCE_TENSION_BETWEEN_RIVALS;
    public static final ModConfigSpec.BooleanValue RENDER_VILLAGER_HUNTER_OVERLAY;
    public static final ModConfigSpec.BooleanValue RENDER_VAMPIRE_COLLAR;

    public static final ModConfigSpec.BooleanValue PRESERVE_MCA_ON_WEREWOLF_TRANSFORM;
    public static final ModConfigSpec.BooleanValue REDIRECT_VILLAGER_VAMPIRISM_TO_BRIDGE;
    public static final ModConfigSpec.BooleanValue ALLOW_TAGLOCK_AND_POPPETS_ON_MCA;
    public static final ModConfigSpec.BooleanValue ALLOW_CURSES_ON_MCA_VILLAGERS;
    public static final ModConfigSpec.BooleanValue INTEGRATE_BREWS_WITH_MCA_SOCIAL;
    public static final ModConfigSpec.BooleanValue PRESERVE_FORTUNE_TELLER_PROFESSION;
    public static final ModConfigSpec.BooleanValue GUARDS_IGNORE_NEUTRAL_WITCHES;
    public static final ModConfigSpec.BooleanValue ENABLE_WITCH_VILLAGERS;
    public static final ModConfigSpec.BooleanValue WITCH_VILLAGER_CASTING;
    public static final ModConfigSpec.BooleanValue WITCH_VILLAGER_BREWING;
    public static final ModConfigSpec.DoubleValue FORTUNE_TELLER_WITCH_CHANCE;
    public static final ModConfigSpec.BooleanValue ALLOW_COVEN_VILLAGER_RECRUITMENT;
    public static final ModConfigSpec.BooleanValue SYNC_MCA_COVEN_TO_JAWR;
    public static final ModConfigSpec.BooleanValue ALLOW_REMOVE_CURSE_CLEAR_WITCH;
    public static final ModConfigSpec.DoubleValue WITCH_INHERITANCE_CHANCE;
    public static final ModConfigSpec.BooleanValue WITCH_VILLAGER_HOSTILE_CURSES;
    public static final ModConfigSpec.BooleanValue RENDER_VILLAGER_WITCH_OVERLAY;
    public static final ModConfigSpec.BooleanValue RENDER_WITCH_HAT;

    public static final ModConfigSpec.BooleanValue ALLOW_HYBRID_MCA_VILLAGERS;
    public static final ModConfigSpec.BooleanValue INTEGRATE_POPPETS_AND_GRAVES_FOR_MCA;
    public static final ModConfigSpec.BooleanValue COORDINATE_VILLAGE_FACTION_HOSTILITY;
    public static final ModConfigSpec.BooleanValue PROTECT_OWNED_FAMILIARS_FROM_GUARDS;

    public static final ModConfigSpec.BooleanValue ALLOW_DUAL_WEREWOLF;
    public static final ModConfigSpec.BooleanValue UNIFY_SILVER_AND_WEREWOLF_WEAKNESS;
    public static final ModConfigSpec.BooleanValue KEEP_REAL_MCA_ON_WEREWOLVES_ADDON;
    public static final ModConfigSpec.BooleanValue ALLOW_LICH_FACTION_HYBRID;
    public static final ModConfigSpec.BooleanValue SYNC_VAMPIRISM_WITH_SOUL_FORM_AND_POSSESSION;
    public static final ModConfigSpec.BooleanValue HOLY_WATER_AFFECTS_ETHEREAL_UNDEAD;
    public static final ModConfigSpec.BooleanValue PROTECT_SUMMONED_UNDEAD_FROM_GUARDS;
    public static final ModConfigSpec.BooleanValue FIX_WEREWOLVES_MCA_PLAYER_RENDERER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("core");
        ENABLE_BRIDGE_LOGS = b
                .comment("Log which parts of the bridge are active at startup.")
                .define("enableBridgeLogs", true);
        b.pop();

        b.push("vampirism_jawr");
        UNIFY_VAMPIRISM_OWNERSHIP = b
                .comment("Let Vampirism own player vampirism and disable JAWR's separate vampire progression.")
                .define("unifyVampirismOwnership", true);
        ALLOW_VAMPIRE_WEREWOLF_HYBRID = b
                .comment("Allow a player to be both a Vampirism vampire/hunter and a JAWR werewolf.")
                .define("allowVampireWerewolfHybrid", false);
        ALLOW_VAMPIRE_WITCHCRAFT = b
                .comment("Allow vampires and hunters to use JAWR witchcraft.")
                .define("allowVampireWitchcraft", true);
        UNIFY_BLOOD_ECONOMY = b
                .comment("Send blood gained or lost through JAWR into Vampirism's blood stats.")
                .define("unifyBloodEconomy", true);
        PREVENT_DOUBLE_SUN_DAMAGE = b
                .comment("Stop JAWR from applying its own sun damage to Vampirism vampires.")
                .define("preventDoubleSunDamage", true);
        UNIFY_GARLIC_DEBUFFS = b
                .comment("Stop JAWR from applying a second garlic effect to Vampirism vampires.")
                .define("unifyGarlicDebuffs", true);
        ALLOW_JAWR_CURE_VAMPIRISM = b
                .comment("Allow JAWR's remove curse ritual and Lilith's garlic cure to cure Vampirism vampirism.")
                .define("allowJawrCureVampirism", false);
        SUPPRESS_JAWR_BLOOD_HEALING = b
                .comment("Stop JAWR's own blood healing on Vampirism vampires.")
                .define("suppressJawrBloodHealing", true);
        CURSE_OF_UNDEAD_AFFECTS_VAMPIRES = b
                .comment("Let JAWR's Curse of the Undead cause sunburn on players who are already vampires.")
                .define("curseOfUndeadAffectsVampires", false);
        GUARD_POPPET_DAMAGE_LOOPS = b
                .comment("Stop poppets from redirecting or cancelling DBNO, blood loss, staking or faction damage.")
                .define("guardPoppetDamageLoops", true);
        PROTECT_FAMILIARS_FROM_MINIONS = b
                .comment("Stop Vampirism minions from targeting their owner's JAWR familiars.")
                .define("protectFamiliarsFromMinions", true);
        PREVENT_BROOM_IN_BAT_FORM = b
                .comment("Block brooms in Bat Form and keep Light Infusion flight after leaving it.")
                .define("preventBroomInBatForm", true);
        SYNC_VAMPIRISM_IN_SPIRIT_WORLD = b
                .comment("Leave Bat Form when entering a Witchery dimension.")
                .define("syncVampirismInSpiritWorld", true);
        HUNTERS_HUNT_WEREWOLVES = b
                .comment("Let Vampirism hunters attack hostile JAWR werewolves.")
                .define("huntersHuntWerewolves", true);
        HUNTERS_HUNT_WITCHES = b
                .comment("Let Vampirism hunters treat witches as hostile.")
                .define("huntersHuntWitches", false);
        HOLY_WATER_AFFECTS_JAWR_VAMPIRES = b
                .comment("Let holy water and stakes deal extra damage to JAWR vampire mobs.")
                .define("holyWaterAffectsJawrVampires", true);
        SUPPRESS_JAWR_VAMPIRE_HUD = b
                .comment("Hide JAWR's blood HUD while Vampirism owns vampirism.")
                .define("suppressJawrVampireHud", true);
        RESOLVE_V_KEYBIND_CONFLICT = b
                .comment("Keep JAWR's ability wheel from taking the V key from pure Vampirism vampires.")
                .define("resolveVKeybindConflict", true);
        SUNSTONE_PENDANT_MITIGATES_SUN = b
                .comment("Let an empowered Sunstone Pendant halve sunlight damage for vampires.")
                .define("sunstonePendantReducesVampirismSunDamage", true);
        ALLOW_VAMPIRISM_CRUCIBLE_ABILITIES = b
                .comment("Allow high-level Vampirism vampires (level 10+) to charge Blood Crucible temporary abilities.")
                .define("allowVampirismCrucibleAbilities", true);
        b.pop();

        b.push("vampirism_mca");
        KEEP_REAL_MCA_VILLAGERS = b
                .comment("Keep turned MCA villagers as real MCA villagers instead of swapping the entity.")
                .define("keepRealMcaVillagers", true);
        ENABLE_IN_PLACE_CURE = b
                .comment("Allow curing supernatural MCA villagers in place with a garlic injection or weakness and a golden apple.")
                .define("enableInPlaceCure", true);
        VAMPIRE_VILLAGER_SUN_SHELTER = b
                .comment("Make vampire MCA villagers seek shade and burn in direct sunlight.")
                .define("vampireVillagerSunShelter", true);
        GUARDS_TARGET_HOSTILE_VAMPIRES = b
                .comment("Make MCA guards attack hostile vampires.")
                .define("guardsTargetHostileVampires", true);
        SYNC_TOTEM_WITH_MCA_VILLAGE = b
                .comment("Keep faction totems and MCA villages in sync.")
                .define("syncTotemWithMcaVillage", true);
        ALLOW_VAMPIRE_MARRIAGE_AND_CHILDREN = b
                .comment("Allow supernatural MCA villagers to marry and have children.")
                .define("allowVampireMarriageAndChildren", true);
        VAMPIRE_INHERITANCE_CHANCE = b
                .comment("Chance from 0.0 to 1.0 that a child of a vampire villager inherits vampirism.")
                .defineInRange("vampireInheritanceChance", 0.5, 0.0, 1.0);
        PRESERVE_STATE_ACROSS_REVIVAL = b
                .comment("Restore supernatural and curse state after a tombstone death or revival.")
                .define("preserveStateAcrossRevival", true);
        RENDER_VILLAGER_VAMPIRE_OVERLAY = b
                .comment("Draw fangs and eyes on vampire MCA villagers.")
                .define("renderVillagerVampireOverlay", true);
        FACTION_DIALOGUE_REACTIONS = b
                .comment("Give same-faction MCA villagers a small heart bonus when you greet them.")
                .define("factionDialogueReactions", true);
        RESPECT_BAT_FORM_DIMENSIONS = b
                .comment("Stop MCA player scaling from overriding Bat Form size and eye height.")
                .define("respectBatFormDimensions", true);
        ENABLE_HUNTER_VILLAGERS = b
                .comment("Allow MCA villagers to become vampire hunters on hunter village capture or player enlistment.")
                .define("enableHunterVillagers", true);
        ENABLE_VAMPIRE_VILLAGER_HUNTING = b
                .comment("Allow hungry vampire MCA villagers to hunt and bite nearby targets at night or in shade.")
                .define("enableVampireVillagerHunting", true);
        VAMPIRE_VILLAGER_BITE_INFECTION_CHANCE = b
                .comment("Chance from 0.0 to 1.0 that a vampire MCA villager's bite infects a human MCA villager with Sanguinare.")
                .defineInRange("vampireVillagerBiteInfectionChance", 0.25, 0.0, 1.0);
        HUNTER_VILLAGER_BITE_RETALIATION = b
                .comment("Make hunter MCA villagers poison/apply garlic effects to vampires that bite them.")
                .define("hunterVillagerBiteRetaliation", true);
        REQUIRE_THREE_STEP_CURE = b
                .comment("Require Weakness + Golden Apple followed by a timed cure (accelerated by Garlic Injection) instead of instant one-item curing.")
                .define("requireThreeStepCure", false);
        ENABLE_FACTION_TRADE_DISCOUNTS = b
                .comment("Adjust MCA villager emerald trade prices based on vampire/hunter/witch alignment and coven leadership.")
                .define("enableFactionTradeDiscounts", true);
        ENABLE_BONUS_FACTION_TRADES = b
                .comment("Add a small set of faction-themed bonus trade offers to vampire, hunter, and witch MCA villagers.")
                .define("enableBonusFactionTrades", true);
        ENABLE_FACTION_COMMAND_RESTRICTIONS = b
                .comment("Restrict faction-sensitive MCA commands based on alignment, curing state, and curses such as sterility.")
                .define("enableFactionCommandRestrictions", true);
        NATURAL_VILLAGE_SPAWN_ALIGNMENT_CHANCE = b
                .comment("Chance from 0.0 to 1.0 that a newly spawned MCA villager inside a vampire or hunter village starts aligned to that faction.")
                .defineInRange("naturalVillageSpawnAlignmentChance", 0.35, 0.0, 1.0);
        VAMPIRE_HUNT_PLAYER_HEART_THRESHOLD = b
                .comment("Hungry vampire MCA villagers hunt non-vampire players whose hearts are below this value (-100 to 100).")
                .defineInRange("vampireHuntPlayerHeartThreshold", -20, -100, 100);
        BLOCK_PICKUP_WHILE_INFECTED = b
                .comment("Prevent picking up MCA villagers who are actively infected with Sanguinare.")
                .define("blockPickupWhileInfected", true);
        ENABLE_FACTION_VISUAL_GEAR = b
                .comment("Equip hunter guards/archers and casting witch villagers with faction-appropriate drop-protected gear.")
                .define("enableFactionVisualGear", true);
        ROMANCE_TENSION_BETWEEN_RIVALS = b
                .comment("Add mild heart tension commentary when rival factions (e.g. hunter and vampire) flirt or kiss.")
                .define("romanceTensionBetweenRivals", false);
        RENDER_VILLAGER_HUNTER_OVERLAY = b
                .comment("Draw hunter badge/eye overlays on hunter MCA villagers.")
                .define("renderVillagerHunterOverlay", true);
        RENDER_VAMPIRE_COLLAR = b
                .comment("Render a subtle high collar/brooch detail on vampire MCA villagers.")
                .define("renderVampireCollar", true);
        b.pop();

        b.push("jawr_mca");
        PRESERVE_MCA_ON_WEREWOLF_TRANSFORM = b
                .comment("Keep the MCA villager when JAWR would replace it with a werewolf.")
                .define("preserveMcaOnWerewolfTransform", true);
        REDIRECT_VILLAGER_VAMPIRISM_TO_BRIDGE = b
                .comment("Store JAWR villager vampirism on the bridge attachment instead of JAWR's own data.")
                .define("redirectVillagerVampirismToBridge", true);
        ALLOW_TAGLOCK_AND_POPPETS_ON_MCA = b
                .comment("Allow taglocks and poppets to be used on MCA villagers.")
                .define("allowTaglockAndPoppetsOnMcaVillagers", true);
        ALLOW_CURSES_ON_MCA_VILLAGERS = b
                .comment("Allow JAWR curses to apply and tick on MCA villagers.")
                .define("allowCursesOnMcaVillagers", true);
        INTEGRATE_BREWS_WITH_MCA_SOCIAL = b
                .comment("Let Brew of Love and Brew of the Grotesque affect MCA hearts and mood.")
                .define("integrateBrewsWithMcaSocial", true);
        PRESERVE_FORTUNE_TELLER_PROFESSION = b
                .comment("Keep the JAWR fortune teller profession on MCA villagers.")
                .define("preserveFortuneTellerProfession", true);
        GUARDS_IGNORE_NEUTRAL_WITCHES = b
                .comment("Stop MCA guards from attacking peaceful coven witches.")
                .define("guardsIgnoreNeutralWitches", true);
        ENABLE_WITCH_VILLAGERS = b
                .comment("Allow MCA villagers (especially fortune tellers) to awaken as witches and join player covens.")
                .define("enableWitchVillagers", true);
        WITCH_VILLAGER_CASTING = b
                .comment("Allow witch MCA villagers to cast defensive hexes and support buffs for allies and their coven leader.")
                .define("witchVillagerCasting", true);
        WITCH_VILLAGER_BREWING = b
                .comment("Allow witch MCA villagers to brew near Witchery cauldrons and altars for ambient buffs and particles.")
                .define("witchVillagerBrewing", true);
        FORTUNE_TELLER_WITCH_CHANCE = b
                .comment("Chance from 0.0 to 1.0 that a fortune teller MCA villager naturally awakens as a witch.")
                .defineInRange("fortuneTellerWitchChance", 0.6, 0.0, 1.0);
        ALLOW_COVEN_VILLAGER_RECRUITMENT = b
                .comment("Allow players to initiate trusted MCA villagers into their coven using Golden Ritual Chalk.")
                .define("allowCovenVillagerRecruitment", true);
        SYNC_MCA_COVEN_TO_JAWR = b
                .comment("Register recruited MCA witch villagers into the leader's JAWR CovenPlayerAttachment so they count toward coven size.")
                .define("syncMcaCovenToJawr", true);
        ALLOW_REMOVE_CURSE_CLEAR_WITCH = b
                .comment("Allow the remove_curse ritual to also revert awakened witch MCA villagers back to mortal.")
                .define("allowRemoveCurseClearWitch", false);
        WITCH_INHERITANCE_CHANCE = b
                .comment("Chance from 0.0 to 1.0 that a child of a witch villager inherits witch affinity.")
                .defineInRange("witchInheritanceChance", 0.4, 0.0, 1.0);
        WITCH_VILLAGER_HOSTILE_CURSES = b
                .comment("Allow hostile witch MCA villagers (or witches with very low hearts) to cast minor curses on players.")
                .define("witchVillagerHostileCurses", true);
        RENDER_VILLAGER_WITCH_OVERLAY = b
                .comment("Draw subtle mystic rune/eye overlays on witch MCA villagers.")
                .define("renderVillagerWitchOverlay", true);
        RENDER_WITCH_HAT = b
                .comment("Render a slim witch hat on witch MCA villagers when no helmet is worn.")
                .define("renderWitchHat", true);
        b.pop();

        b.push("three_way");
        ALLOW_HYBRID_MCA_VILLAGERS = b
                .comment("Allow an MCA villager to be both a vampire and a werewolf.")
                .define("allowHybridMcaVillagers", false);
        INTEGRATE_POPPETS_AND_GRAVES_FOR_MCA = b
                .comment("Stop poppet rescues from creating duplicate MCA graves.")
                .define("integratePoppetsAndGravesForMca", true);
        COORDINATE_VILLAGE_FACTION_HOSTILITY = b
                .comment("Make MCA guard hostility follow faction totems.")
                .define("coordinateVillageFactionHostility", true);
        PROTECT_OWNED_FAMILIARS_FROM_GUARDS = b
                .comment("Stop MCA guards from attacking player-owned JAWR familiars.")
                .define("protectOwnedFamiliarsFromGuards", true);
        b.pop();

        b.push("addons");
        ALLOW_DUAL_WEREWOLF = b
                .comment("Allow a player to be both a Werewolves-addon werewolf and a JAWR werewolf.")
                .define("allowDualWerewolf", false);
        UNIFY_SILVER_AND_WEREWOLF_WEAKNESS = b
                .comment("Let JAWR silver weapons affect Werewolves-addon werewolves and Werewolves silver weapons affect JAWR werewolves.")
                .define("unifySilverAndWerewolfWeakness", true);
        KEEP_REAL_MCA_ON_WEREWOLVES_ADDON = b
                .comment("Keep MCA villagers as real MCA villagers when the Werewolves addon infects or cures them.")
                .define("keepRealMcaOnWerewolvesAddon", true);
        ALLOW_LICH_FACTION_HYBRID = b
                .comment("Allow a player to combine JAWR: Forbidden Magic Lichdom with a Vampirism or Werewolves faction.")
                .define("allowLichFactionHybrid", false);
        SYNC_VAMPIRISM_WITH_SOUL_FORM_AND_POSSESSION = b
                .comment("Deactivate Bat Form when entering Soul Form/Possession and protect Soul Form, Possessed, and Petrified vampires from Vampirism sun damage.")
                .define("syncVampirismWithSoulFormAndPossession", true);
        HOLY_WATER_AFFECTS_ETHEREAL_UNDEAD = b
                .comment("Let Vampirism holy water and stakes deal extra damage to hostile Forbidden Magic ethereal undead.")
                .define("holyWaterAffectsEtherealUndead", true);
        PROTECT_SUMMONED_UNDEAD_FROM_GUARDS = b
                .comment("Stop MCA guards from attacking player-owned Forbidden Magic necromancy summons unless provoked.")
                .define("protectSummonedUndeadFromGuards", true);
        FIX_WEREWOLVES_MCA_PLAYER_RENDERER = b
                .comment("Let transformed Werewolves players use the vanilla player renderer so MCA does not hide their werewolf form, keep MCA's player model for everyone else, and hide Werewolves' stale one-time MCA warning.")
                .define("fixWerewolvesMcaPlayerRenderer", true);
        b.pop();

        SPEC = b.build();
    }

    private VwmCompatConfig() {
    }
}
