package com.vwmcompat.bridge.mixin;

import com.vwmcompat.bridge.ModPresence;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class VwmCompatMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("vwm_compat/mixins");
    private static final String MIXIN_PKG = "com.vwmcompat.bridge.mixin.";

    @SuppressWarnings("removal")
    private static boolean hasMod(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(MIXIN_PKG)) {
            return true;
        }
        String sub = mixinClassName.substring(MIXIN_PKG.length());
        boolean hasV = hasMod(ModPresence.FACTIONAPI_ID) && hasMod(ModPresence.VAMPIRISM_ID);
        boolean hasJ = hasMod(ModPresence.JAWR_ID);
        boolean hasM = hasMod(ModPresence.MCA_ID);

        boolean apply = true;
        if (sub.startsWith("vampirism.")) {
            apply = hasV;
        } else if (sub.startsWith("jawr.")) {
            apply = hasJ;
        } else if (sub.startsWith("mca.")) {
            apply = hasM;
        } else if (sub.startsWith("vj.")) {
            apply = hasV && hasJ;
        } else if (sub.startsWith("vm.")) {
            apply = hasV && hasM;
        } else if (sub.startsWith("jm.")) {
            apply = hasJ && hasM;
        } else if (sub.startsWith("vjm.")) {
            apply = hasV && hasJ && hasM;
        } else if (sub.startsWith("client.")) {
            // Client mixins targeting vanilla classes need no mod guard.
            apply = true;
        }

        if (!apply) {
            LOGGER.debug("Skipping conditional mixin {} (missing required target mod)", mixinClassName);
        }
        return apply;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
