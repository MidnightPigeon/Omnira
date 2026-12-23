package com.mcmagic.omnira.compat.tide.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Pseudo
@Mixin(targets="com.li64.tide.registries.entities.misc.fishing.TideFishingHook",remap=false)
abstract class TideCatchTypeMixin {
    @Shadow protected List<ItemStack> hookedItems;

    // Tide normally recognizes only its journal entries at this step.
    @ModifyExpressionValue(method="selectCatch",at=@At(value="INVOKE",target="Lcom/li64/tide/data/fishing/CatchResult;isFish()Z"),require=0)
    private boolean omnira$recognizeFish(boolean original){
        return original||hookedItems.stream().anyMatch(com.mcmagic.omnira.compat.TideFishing::fish);
    }
}
