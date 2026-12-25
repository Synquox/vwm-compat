package com.vwmcompat.bridge.compat.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import dev.sterner.witchery.client.AbilitySelectionScreen;
import dev.sterner.witchery.feature.ability.AbilityPlayerAttachment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class VjClientHandler {
    private boolean warnedThisSession = false;

    @SubscribeEvent
    public void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!VwmCompatConfig.RESOLVE_V_KEYBIND_CONFLICT.get() || warnedThisSession) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        KeyMapping vampSuck = findKey(mc, "key.vampirism.suck_blood");
        KeyMapping jawrWheel = findKey(mc, "key.witchery.open_ability_selection");
        if (sameBinding(vampSuck, jawrWheel)) {
            warnedThisSession = true;
            event.getPlayer().sendSystemMessage(
                    Component.translatable("vwm_compat.message.keybind_v_conflict_hint")
                            .withStyle(ChatFormatting.YELLOW)
            );
        }
    }

    @SubscribeEvent
    public void onScreenOpening(ScreenEvent.Opening event) {
        if (!VwmCompatConfig.RESOLVE_V_KEYBIND_CONFLICT.get()) {
            return;
        }
        if (!(event.getNewScreen() instanceof AbilitySelectionScreen)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }
        if (VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get()
                && BridgeAdapters.vampirism().isVampirePlayer(player)
                && BridgeAdapters.jawr().getWerewolfLevel(player) <= 0
                && BridgeAdapters.jawr().getJawrVampireLevel(player) <= 0
                && AbilityPlayerAttachment.INSTANCE.getSelectableAbilities(player).isEmpty()) {
            KeyMapping vampSuck = findKey(mc, "key.vampirism.suck_blood");
            KeyMapping jawrWheel = findKey(mc, "key.witchery.open_ability_selection");
            if (sameBinding(vampSuck, jawrWheel)) {
                event.setCanceled(true);
            }
        }
    }

    private static boolean sameBinding(KeyMapping a, KeyMapping b) {
        return a != null && b != null
                && !a.isUnbound()
                && a.getKey().equals(b.getKey())
                && a.getKeyModifier().equals(b.getKeyModifier());
    }

    private static KeyMapping findKey(Minecraft mc, String keyName) {
        for (KeyMapping mapping : mc.options.keyMappings) {
            if (keyName.equals(mapping.getName())) {
                return mapping;
            }
        }
        return null;
    }
}
