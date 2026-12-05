package com.vwmcompat.bridge.compat.jawr;

import com.vwmcompat.bridge.adapter.IJawrAdapter;
import dev.sterner.witchery.content.entity.CovenWitchEntity;
import dev.sterner.witchery.content.entity.OwlEntity;
import dev.sterner.witchery.content.entity.VampireEntity;
import dev.sterner.witchery.content.entity.WerewolfEntity;
import dev.sterner.witchery.core.api.AfflictionLeveling;
import dev.sterner.witchery.core.api.event.AfflictionEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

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
}
