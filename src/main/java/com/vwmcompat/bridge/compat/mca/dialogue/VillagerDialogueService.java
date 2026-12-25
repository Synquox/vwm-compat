package com.vwmcompat.bridge.compat.mca.dialogue;

import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class VillagerDialogueService {
    private static final String DIALOGUE_CD_PREFIX = "vwm_compat_dialogue_cd_";
    private static final long DIALOGUE_COOLDOWN_TICKS = 160L; // 8 seconds

    private VillagerDialogueService() {
    }

    public static void maybeSpeak(
            VillagerEntityMCA mca,
            ServerPlayer player,
            VillagerRelationPolicy.Context ctx,
            String command
    ) {
        if (!VwmCompatConfig.FACTION_DIALOGUE_REACTIONS.get() || mca.level().isClientSide()) {
            return;
        }
        String key = DialogueCategory.selectKey(ctx, command, mca.getRandom().nextInt(DialogueCategory.VARIANTS));
        if (key == null) {
            return;
        }

        long now = mca.level().getGameTime();
        String cdTag = DIALOGUE_CD_PREFIX + player.getUUID();
        long last = mca.getPersistentData().getLongOr(cdTag, 0L);
        if (now - last < DIALOGUE_COOLDOWN_TICKS) {
            return;
        }
        mca.getPersistentData().putLong(cdTag, now);
        mca.sendChatMessage(Component.translatable(key), player);

        if (VwmCompatConfig.ROMANCE_TENSION_BETWEEN_RIVALS.get()
                && key.startsWith("vwm_compat.dialogue.romance.rival.")) {
            mca.getVillagerBrain().modifyMoodValue(-2);
        }
    }
}
