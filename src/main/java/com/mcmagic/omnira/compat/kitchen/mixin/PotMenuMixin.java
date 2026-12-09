package com.mcmagic.omnira.compat.kitchen.mixin;

import com.mcmagic.omnira.compat.kitchen.CrystalKitchen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

@Mixin(value = CookingPotMenu.class, remap = false)
abstract class PotMenuMixin {
    @ModifyExpressionValue(method = "stillValid",
            at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"))
    private Object omnira$expectedPot(Object original) {
        var pot = ((CookingPotMenu)(Object)this).blockEntity;
        if (pot != null && (pot.getBlockState().is(CrystalKitchen.POT.get()) || pot.getBlockState().is(CrystalKitchen.INFUSED_POT.get())))
            return pot.getBlockState().getBlock();
        return original;
    }
}
