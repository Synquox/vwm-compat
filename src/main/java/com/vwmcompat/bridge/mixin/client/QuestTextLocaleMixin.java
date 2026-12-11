package com.vwmcompat.bridge.mixin.client;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Resolves pack-authored translation keys whenever Theseus creates literal text components. */
@Mixin(targets = "net.minecraft.network.chat.contents.PlainTextContents$LiteralContents")
public abstract class QuestTextLocaleMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private String vwmCompat$localizePackText(String text) {
        if (text != null && text.startsWith("vwm_compat.quest.")) {
            return Language.getInstance().getOrDefault(text);
        }
        return text;
    }
}
