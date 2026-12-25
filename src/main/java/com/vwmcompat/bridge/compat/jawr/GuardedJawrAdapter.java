package com.vwmcompat.bridge.compat.jawr;

import com.vwmcompat.bridge.adapter.IJawrAdapter;
import dev.sterner.witchery.content.entity.CovenWitchEntity;
import dev.sterner.witchery.content.entity.OwlEntity;
import dev.sterner.witchery.content.entity.VampireEntity;
import dev.sterner.witchery.content.entity.WerewolfEntity;
import dev.sterner.witchery.core.api.AfflictionLeveling;
import dev.sterner.witchery.core.api.event.AfflictionEvent;
import dev.sterner.witchery.core.registry.WitcheryMobEffects;
import dev.sterner.witchery.feature.ability.AbilityPlayerAttachment;
import dev.sterner.witchery.feature.coven.CovenPlayerAttachment;
import dev.sterner.witchery.feature.curse.CurseHandler;
import dev.sterner.witchery.feature.infusion.InfusionPlayerAttachment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class GuardedJawrAdapter implements IJawrAdapter {
    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public int getWerewolfLevel(Player player) {
        AfflictionLeveling leveling = AfflictionEvent.INSTANCE.getLeveling("werewolf");
        return leveling != null ? leveling.getLevel(player) : 0;
    }

    @Override
    public int getJawrVampireLevel(Player player) {
        AfflictionLeveling leveling = AfflictionEvent.INSTANCE.getLeveling("vampire");
        return leveling != null ? leveling.getLevel(player) : 0;
    }

    @Override
    public boolean isWerewolfEntity(LivingEntity entity) {
        return entity instanceof WerewolfEntity;
    }

    @Override
    public boolean isVampireMob(LivingEntity entity) {
        return entity instanceof VampireEntity;
    }

    @Override
    public boolean isCovenWitch(LivingEntity entity) {
        return entity instanceof CovenWitchEntity;
    }

    @Override
    public boolean isBoundFamiliar(LivingEntity entity) {
        if (entity instanceof OwlEntity owl) {
            return owl.isTame();
        }
        return entity instanceof TamableAnimal tamable
                && tamable.isTame()
                && "witchery".equals(entity.getType().builtInRegistryHolder().key().identifier().getNamespace());
    }

    @Override
    public boolean isWitchcraftPractitioner(Player player) {
        var infusion = InfusionPlayerAttachment.getData(player);
        if (infusion != null && infusion.getType() != null && !"none".equalsIgnoreCase(infusion.getType().getId())) {
            return true;
        }
        var coven = CovenPlayerAttachment.getData(player);
        if (coven != null && (!coven.getCovenWitches().isEmpty() || !coven.getPlayerMembers().isEmpty())) {
            return true;
        }
        return !AbilityPlayerAttachment.INSTANCE.getSelectableAbilities(player).isEmpty();
    }

    @Override
    public boolean hasGrotesqueEffect(Player player) {
        return player.hasEffect(WitcheryMobEffects.INSTANCE.getGROTESQUE());
    }

    @Override
    public boolean tryApplyCurseToPlayer(Player player, String curseId, int durationTicks) {
        if (player == null || curseId == null || curseId.isEmpty() || player.level().isClientSide()) {
            return false;
        }
        Identifier id = Identifier.tryParse(curseId);
        if (id == null) {
            return false;
        }
        return CurseHandler.INSTANCE.addCurse(player, null, id, false, durationTicks, null);
    }

    @Override
    public void registerCovenVillager(Player leader, LivingEntity villager) {
        if (leader == null || villager == null || leader.level().isClientSide()) {
            return;
        }
        String marker = villager.getUUID().toString();
        var data = CovenPlayerAttachment.getData(leader);
        List<CovenPlayerAttachment.Data.WitchData> witches = new ArrayList<>(data.getCovenWitches());
        boolean alreadyPresent = witches.stream()
                .anyMatch(w -> marker.equals(w.getEntityData().getStringOr("vwm_compat_villager_uuid", "")));
        if (alreadyPresent) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("vwm_compat_villager_uuid", marker);
        tag.putString("vwm_compat_source", "mca");
        witches.add(new CovenPlayerAttachment.Data.WitchData(tag, villager.getHealth(), villager.getName(), true));
        CovenPlayerAttachment.setData(leader,
                new CovenPlayerAttachment.Data(witches, data.getPlayerMembers(), data.getLastRitualTime()), true);
    }

    @Override
    public void removeCovenVillager(Player leader, UUID villagerUuid) {
        if (leader == null || villagerUuid == null || leader.level().isClientSide()) {
            return;
        }
        String marker = villagerUuid.toString();
        var data = CovenPlayerAttachment.getData(leader);
        List<CovenPlayerAttachment.Data.WitchData> witches = new ArrayList<>(data.getCovenWitches());
        boolean removed = witches.removeIf(w ->
                marker.equals(w.getEntityData().getStringOr("vwm_compat_villager_uuid", "")));
        if (removed) {
            CovenPlayerAttachment.setData(leader,
                    new CovenPlayerAttachment.Data(witches, data.getPlayerMembers(), data.getLastRitualTime()), true);
        }
    }
}
