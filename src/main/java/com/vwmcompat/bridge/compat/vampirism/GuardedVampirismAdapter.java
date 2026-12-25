package com.vwmcompat.bridge.compat.vampirism;

import com.vwmcompat.bridge.adapter.IVampirismAdapter;
import de.teamlapen.faction.api.factions.IFactionHelper;
import de.teamlapen.faction.api.factions.IFactionPlayerHandler;
import de.teamlapen.faction.common.core.FactionAttachments;
import de.teamlapen.faction.common.util.TotemHelper;
import de.teamlapen.vampirism.api.VampirismFactions;
import de.teamlapen.vampirism.api.world.entity.player.vampire.IVampirePlayer;
import de.teamlapen.vampirism.common.core.ModEffects;
import de.teamlapen.vampirism.common.world.entity.player.vampire.actions.VampireActions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class GuardedVampirismAdapter implements IVampirismAdapter {
    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean isVampirePlayer(Player player) {
        return IFactionHelper.get().isEntityOfFaction(player, VampirismFactions.VAMPIRE);
    }

    @Override
    public boolean isHunterPlayer(Player player) {
        return IFactionHelper.get().isEntityOfFaction(player, VampirismFactions.HUNTER);
    }

    @Override
    public boolean isInAnyFaction(Player player) {
        return IFactionHelper.get().getFaction(player) != null;
    }

    @Override
    public int getFactionLevel(Player player) {
        IFactionPlayerHandler handler = player.getData(FactionAttachments.FACTION_PLAYER_HANDLER);
        return handler.getCurrentLevel();
    }

    @Override
    public boolean isVampireEntity(LivingEntity entity) {
        return IFactionHelper.get().isEntityOfFaction(entity, VampirismFactions.VAMPIRE);
    }

    @Override
    public boolean isHunterEntity(LivingEntity entity) {
        return IFactionHelper.get().isEntityOfFaction(entity, VampirismFactions.HUNTER);
    }

    @Override
    public boolean isInBatForm(Player player) {
        return player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .map(vp -> vp.getActionHandler().isActionActive(VampireActions.BAT_FORM))
                .orElse(false);
    }

    @Override
    public int getPlayerBlood(Player player) {
        return player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .map(vp -> vp.getBloodStats().getBloodLevel())
                .orElse(0);
    }

    @Override
    public int getPlayerMaxBlood(Player player) {
        return player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .map(vp -> vp.getBloodStats().getMaxBlood())
                .orElse(0);
    }

    @Override
    public boolean usePlayerBlood(Player player, int amount) {
        if (amount <= 0) {
            return true;
        }
        return player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .map(vp -> vp.useBlood(amount, true))
                .orElse(false);
    }

    @Override
    public boolean isInVampireVillage(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }
        return TotemHelper.getTotemNearPos(level, entity.blockPosition(), true)
                .map(t -> VampirismFactions.VAMPIRE.getId().equals(
                        t.getControllingFaction().unwrapKey().map(k -> k.identifier()).orElse(null)))
                .orElse(false);
    }

    @Override
    public boolean isInHunterVillage(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }
        return TotemHelper.getTotemNearPos(level, entity.blockPosition(), true)
                .map(t -> VampirismFactions.HUNTER.getId().equals(
                        t.getControllingFaction().unwrapKey().map(k -> k.identifier()).orElse(null)))
                .orElse(false);
    }

    @Override
    public boolean modifyPlayerBlood(Player player, int deltaBlood, float saturation) {
        IFactionPlayerHandler handler = player.getData(FactionAttachments.FACTION_PLAYER_HANDLER);
        return handler.factionPlayer(VampirismFactions.VAMPIRE)
                .map(vampirePlayer -> applyBlood(vampirePlayer, deltaBlood, saturation))
                .orElse(false);
    }

    private static boolean applyBlood(IVampirePlayer vampirePlayer, int deltaBlood, float saturation) {
        if (deltaBlood == 0) {
            return true;
        }
        vampirePlayer.getBloodStats().addBlood(deltaBlood, saturation);
        return true;
    }

    @Override
    public boolean isDisguisedAsVampire(Player player) {
        return player.hasEffect(ModEffects.DISGUISE_AS_VAMPIRE);
    }

    @Override
    public void applyGarlicRetaliation(LivingEntity target, int durationTicks, int amplifier) {
        target.addEffect(new MobEffectInstance(ModEffects.GARLIC, durationTicks, amplifier));
        target.addEffect(new MobEffectInstance(MobEffects.POISON, Math.max(60, durationTicks / 2), 0));
    }

    @Override
    public void applyExposedEffect(LivingEntity target, int durationTicks) {
        target.addEffect(new MobEffectInstance(ModEffects.EXPOSED, durationTicks, 0));
    }
}
