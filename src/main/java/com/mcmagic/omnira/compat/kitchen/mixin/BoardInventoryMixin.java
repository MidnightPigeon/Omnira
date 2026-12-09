package com.mcmagic.omnira.compat.kitchen.mixin;

import com.mcmagic.omnira.compat.kitchen.CrystalBoard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.*;

@Mixin(value = SyncedBlockEntity.class, remap = false)
abstract class BoardInventoryMixin {
    @Inject(method = "inventoryChanged", at = @At("RETURN"))
    private void omnira$scheduleCut(CallbackInfo ci) {
        if ((Object)this instanceof CuttingBoardBlockEntity board && board.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                && board.getBlockState().getBlock() instanceof CrystalBoard block && !board.isEmpty())
            level.scheduleTick(board.getBlockPos(), block, 1);
    }
}
