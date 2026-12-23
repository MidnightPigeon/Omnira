package com.mcmagic.omnira.compat.tide.mixin;

import com.mcmagic.omnira.compat.TideFishing;
import com.mcmagic.omnira.space.sea.StarlightFloat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.li64.tide.registries.entities.misc.fishing.HookAccessor",remap=false)
abstract class TideFloatMixin {
    @Inject(method="bobberRemoved",at=@At("HEAD"),cancellable=true,require=0)
    private static void omnira$keepFloat(Player player,CallbackInfoReturnable<Boolean> ci){
        if(player!=null&&player.fishing instanceof StarlightFloat star&&star.omnira$isStarlight())ci.setReturnValue(false);
    }
}
