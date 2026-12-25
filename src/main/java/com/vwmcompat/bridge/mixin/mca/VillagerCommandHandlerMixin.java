package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.adapter.VillagerSocialHook;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.interaction.EntityCommandHandler;
import net.conczin.mca.entity.interaction.VillagerCommandHandler;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerCommandHandler.class)
public abstract class VillagerCommandHandlerMixin extends EntityCommandHandler<VillagerEntityMCA> {
    protected VillagerCommandHandlerMixin(VillagerEntityMCA entity) {
        super(entity);
    }

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void vwmCompat$gateFactionAndCurseCommands(
            ServerPlayer player,
            String command,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!VillagerSocialHook.allowCommand(this.entity, player, command)) {
            cir.setReturnValue(true);
        }
    }
}
