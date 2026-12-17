package com.vwmcompat.bridge.compat.forbiddenmagic;

import com.vwmcompat.bridge.adapter.IForbiddenMagicAdapter;
import dev.sterner.witchery_forbidden_magic.feature.affliction.lich.LichPlayerAttachment;
import dev.sterner.witchery_forbidden_magic.feature.necromancy.EtherealEntityAttachment;
import dev.sterner.witchery_forbidden_magic.feature.petrification.PetrifiedEntityAttachment;
import dev.sterner.witchery_forbidden_magic.feature.possession.SoulFormPlayerAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class GuardedForbiddenMagicAdapter implements IForbiddenMagicAdapter {
    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean isLich(Player player) {
        return LichPlayerAttachment.getData(player).isLich();
    }

    @Override
    public int getLichLevel(Player player) {
        return LichPlayerAttachment.getData(player).getLevel();
    }

    @Override
    public boolean isSoulFormOrPossessing(Player player) {
        SoulFormPlayerAttachment.Data data = SoulFormPlayerAttachment.getData(player);
        return data.isSoulFormActive() || data.isHosted();
    }

    @Override
    public boolean isPetrified(LivingEntity entity) {
        return PetrifiedEntityAttachment.INSTANCE.has(entity)
                && PetrifiedEntityAttachment.INSTANCE.getData(entity).isPetrified();
    }

    @Override
    public boolean isEthereal(LivingEntity entity) {
        return EtherealEntityAttachment.getData(entity).isEthereal();
    }

    @Override
    public boolean isOwnedEtherealUndead(LivingEntity entity) {
        EtherealEntityAttachment.Data data = EtherealEntityAttachment.getData(entity);
        return data.isEthereal() && data.getOwnerUUID() != null;
    }
}
