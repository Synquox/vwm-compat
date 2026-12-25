package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.adapter.GuardTargetHook;
import com.vwmcompat.bridge.adapter.IMcaAdapter;
import com.vwmcompat.bridge.adapter.VillagerSocialHook;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

public final class GuardedMcaAdapter implements IMcaAdapter {
    public GuardedMcaAdapter() {
    }

    public static void registerModBus(IEventBus modEventBus) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            McaClientOverlayHandler.register(modEventBus);
        }
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean isMcaVillager(Entity entity) {
        return entity instanceof VillagerEntityMCA;
    }

    @Override
    public boolean isMcaGuard(Villager villager) {
        if (villager instanceof VillagerEntityMCA mcaVillager) {
            String path = mcaVillager.getVillagerData().profession().unwrapKey()
                    .map(k -> k.identifier().getPath())
                    .orElse("");
            return "guard".equals(path) || "archer".equals(path);
        }
        return false;
    }

    @Override
    public void init() {
        GuardTargetHook.setOverridePredicate(GuardTargetCoordinator::evaluate);
        VillagerSocialHook.setHandler(VillagerSocialCoordinator.INSTANCE);
        NeoForge.EVENT_BUS.register(VillagerSocialCoordinator.INSTANCE);
        NeoForge.EVENT_BUS.register(new McaCommonLifecycleHandler());
    }
}
