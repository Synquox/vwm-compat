package com.vwmcompat.bridge.mixin.client;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Resolves pack-authored translation keys whenever a literal text component is created.
 *
 * <p>Theseus renders quest titles, subtitles, descriptions, task/reward titles and group
 * names with {@link Component#literal(String)}. Literal contents are never passed through
 * the language manager, so quest JSON that uses translation keys would otherwise show the
 * raw key. The translations themselves live in a resource pack; this is only the resolver.
 */
@Mixin(Component.class)
public abstract class QuestTextLocaleMixin {
    @ModifyVariable(method = "literal", at = @At("HEAD"), argsOnly = true)
    private static String vwmCompat$localizePackText(String text) {
        if (text != null && text.startsWith("vwm_compat.quest.")) {
            return Language.getInstance().getOrDefault(text);
        }
        return text;
    }
}
