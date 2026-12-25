package com.vwmcompat.bridge.command;

import com.mojang.brigadier.CommandDispatcher;
import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Comparator;
import java.util.List;

public final class VwmCompatCommands {
    private VwmCompatCommands() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("vwm_compat")
                .then(Commands.literal("status")
                        .executes(ctx -> executeStatus(ctx.getSource())))
                .then(Commands.literal("inspect")
                        .executes(ctx -> executeInspect(ctx.getSource()))));
    }

    private static int executeStatus(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("[VWM Compat] Loaded: " + ModPresence.summary())
                .withStyle(ChatFormatting.GOLD), false);
        source.sendSuccess(() -> Component.literal(String.format(
                "Modules -> Vampirism×JAWR=%s | Vampirism×MCA=%s | JAWR×MCA=%s | Three-Way=%s | Werewolves=%s | ForbiddenMagic=%s",
                ModPresence.hasVampirismAndJawr(),
                ModPresence.hasVampirismAndMca(),
                ModPresence.hasJawrAndMca(),
                ModPresence.hasAllThree(),
                ModPresence.hasWerewolves(),
                ModPresence.hasForbiddenMagic()
        )).withStyle(ChatFormatting.GRAY), false);

        if (source.getEntity() instanceof Player player) {
            source.sendSuccess(() -> Component.literal(String.format(
                    "Player -> Vampire=%s | Hunter=%s | WerewolvesAddon=%s | Level=%d | Blood=%d/%d | JAWRWerewolf=%d | Lich=%d | SoulForm=%s",
                    BridgeAdapters.vampirism().isVampirePlayer(player),
                    BridgeAdapters.vampirism().isHunterPlayer(player),
                    BridgeAdapters.werewolves().isWerewolfPlayer(player),
                    BridgeAdapters.vampirism().getFactionLevel(player),
                    BridgeAdapters.vampirism().getPlayerBlood(player),
                    BridgeAdapters.vampirism().getPlayerMaxBlood(player),
                    BridgeAdapters.jawr().getWerewolfLevel(player),
                    BridgeAdapters.forbiddenMagic().getLichLevel(player),
                    BridgeAdapters.forbiddenMagic().isSoulFormOrPossessing(player)
            )).withStyle(ChatFormatting.AQUA), false);
        }
        return 1;
    }

    private static int executeInspect(CommandSourceStack source) {
        if (!(source.getEntity() instanceof Player player)) {
            source.sendFailure(Component.literal("Must be run by a player."));
            return 0;
        }
        List<Villager> nearby = player.level().getEntitiesOfClass(
                Villager.class,
                new AABB(player.blockPosition()).inflate(10.0),
                v -> BridgeAdapters.mca().isMcaVillager(v)
        );
        if (nearby.isEmpty()) {
            source.sendFailure(Component.literal("No MCA villager found within 10 blocks."));
            return 0;
        }
        Villager target = nearby.stream()
                .min(Comparator.comparingDouble(v -> v.distanceToSqr(player)))
                .orElseThrow();
        VillagerSupernaturalData sup = target.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerCursesData curses = target.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
        VillagerWitchData witch = target.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        String prof = target.getVillagerData().profession().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("unknown");
        source.sendSuccess(() -> Component.literal(String.format(
                "[MCA Villager] %s | prof=%s | alignment=%s (lvl=%d, blood=%d, curing=%d, sang=%d, transformed=%s, curedBefore=%s) | witch=%s (lvl=%d, infusion=%s, coven=%s, leader=%s) | petrified=%s | curses=%s | vampireVillage=%s | hunterVillage=%s",
                target.getName().getString(),
                prof,
                sup.alignment().name(),
                sup.factionLevel(),
                sup.bloodLevel(),
                sup.curingTicks(),
                sup.sanguinareTicks(),
                sup.transformed(),
                sup.curedBefore(),
                witch.isWitch(),
                witch.witchLevel(),
                witch.infusionId(),
                witch.covenMember(),
                witch.hasCovenLeader() ? witch.covenLeaderUuid() : "none",
                BridgeAdapters.forbiddenMagic().isPetrified(target),
                curses.activeCurses().keySet(),
                BridgeAdapters.vampirism().isInVampireVillage(target),
                BridgeAdapters.vampirism().isInHunterVillage(target)
        )).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }
}
