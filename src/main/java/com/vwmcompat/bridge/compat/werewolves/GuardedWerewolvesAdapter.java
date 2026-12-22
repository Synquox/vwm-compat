package com.vwmcompat.bridge.compat.werewolves;

import com.vwmcompat.bridge.ModPresence;
import com.vwmcompat.bridge.adapter.IWerewolvesAdapter;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.faction.api.factions.IFactionHelper;
import de.teamlapen.werewolves.api.WerewolvesFactions;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.common.world.attachments.WerewolfVillagerAttachment;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class GuardedWerewolvesAdapter implements IWerewolvesAdapter {
    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean isWerewolfPlayer(Player player) {
        return IFactionHelper.get().isEntityOfFaction(player, WerewolvesFactions.WEREWOLF);
    }

    @Override
    public boolean isWerewolfEntity(LivingEntity entity) {
        return IFactionHelper.get().isEntityOfFaction(entity, WerewolvesFactions.WEREWOLF);
    }

    @Override
    public boolean isTransformedWerewolf(Player player) {
        if (!isWerewolfPlayer(player)) {
            return false;
        }
        return !WerewolfPlayer.get(player).getForm().is(WerewolfForms.HUMAN.getKey());
    }

    @Override
    public void init() {
        if (ModPresence.hasMca() && VwmCompatConfig.KEEP_REAL_MCA_ON_WEREWOLVES_ADDON.get()) {
            WerewolfVillagerAttachment.addPreventWerewolfCheck(McaCheck::isMcaVillager);
        }
    }

    private static final class McaCheck {
        private static boolean isMcaVillager(Object villager) {
            return villager instanceof VillagerEntityMCA;
        }
    }
}
