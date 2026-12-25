package com.vwmcompat.bridge.mixin.mca;

import com.vwmcompat.bridge.adapter.VillagerSocialHook;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerEntityMCA.class)
public abstract class VillagerEntityMCATradeMixin {
    @Inject(method = "getOffers", at = @At("RETURN"))
    private void vwmCompat$applyFactionTradePricing(CallbackInfoReturnable<MerchantOffers> cir) {
        VillagerSocialHook.adjustOffers((VillagerEntityMCA) (Object) this, cir.getReturnValue());
    }
}
