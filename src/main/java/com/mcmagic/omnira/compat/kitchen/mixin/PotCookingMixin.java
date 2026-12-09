package com.mcmagic.omnira.compat.kitchen.mixin;

import com.mcmagic.omnira.compat.kitchen.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

@Mixin(value = CookingPotBlockEntity.class, remap = false)
abstract class PotCookingMixin {
    @Shadow private int cookTime;
    @Unique private boolean omnira$processed;
    @Inject(method = "cookingTick", at = @At("RETURN"))
    private static void omnira$syncStirring(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state, CookingPotBlockEntity pot,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (!(state.getBlock() instanceof InfusedPot)) return;
        var self = (PotCookingMixin)(Object)pot;
        boolean stirring = self.omnira$processed;
        self.omnira$processed = false;
        if (state.getValue(InfusedPot.STIRRING) != stirring && level.getBlockEntity(pos) == pot)
            level.setBlock(pos, pot.getBlockState().setValue(InfusedPot.STIRRING, stirring), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void omnira$orbName(CallbackInfoReturnable<net.minecraft.network.chat.Component> result) {
        var pot = (CookingPotBlockEntity)(Object)this;
        if (pot.getCustomName() == null && pot.getBlockState().is(CrystalKitchen.INFUSED_POT.get()))
            result.setReturnValue(CrystalKitchen.INFUSED_POT.get().getName());
    }
    @Inject(method = "processCooking", at = @At("HEAD"))
    private void omnira$accelerateCooking(RecipeHolder<CookingPotRecipe> recipe, CookingPotBlockEntity pot, CallbackInfoReturnable<Boolean> ci) {
        if (pot.getLevel() == null) return;
        omnira$processed = pot.getBlockState().getBlock() instanceof InfusedPot;
        var stove = pot.getLevel().getBlockState(pot.getBlockPos().below());
        if (stove.is(CrystalKitchen.STOVE.get()) && stove.getValue(ManaStove.FLAME) > 0) cookTime++;
    }
    @Inject(method = "doesMealHaveContainer", at = @At("HEAD"), cancellable = true)
    private void omnira$autoServe(ItemStack meal, CallbackInfoReturnable<Boolean> ci) {
        if (((CookingPotBlockEntity)(Object)this).getBlockState().is(CrystalKitchen.INFUSED_POT.get())) ci.setReturnValue(false);
    }
}
