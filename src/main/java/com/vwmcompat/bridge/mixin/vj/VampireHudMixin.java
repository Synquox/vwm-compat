package com.vwmcompat.bridge.mixin.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import dev.sterner.witchery.feature.affliction.vampire.VampireHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VampireHud.class)
public abstract class VampireHudMixin {
    @Inject(method = "renderHud", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$suppressJawrVampireHud(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (shouldSuppress()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSunOverlay", at = @At("HEAD"), cancellable = true)
    private static void vwmCompat$suppressJawrSunOverlay(GuiGraphicsExtractor guiGraphics, Minecraft mc, CallbackInfo ci) {
        if (shouldSuppress()) {
            ci.cancel();
        }
    }

    private static boolean shouldSuppress() {
        if (!VwmCompatConfig.UNIFY_VAMPIRISM_OWNERSHIP.get() || !VwmCompatConfig.SUPPRESS_JAWR_VAMPIRE_HUD.get()) {
            return false;
        }
        Player player = Minecraft.getInstance().player;
        return player != null && BridgeAdapters.vampirism().isVampirePlayer(player);
    }
}
