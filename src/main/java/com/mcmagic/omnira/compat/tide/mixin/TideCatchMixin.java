package com.mcmagic.omnira.compat.tide.mixin;

import com.mcmagic.omnira.compat.TideFishing;
import com.mcmagic.omnira.space.sea.StarlightFloat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.li64.tide.data.TideFishingManager",remap=false)
abstract class TideCatchMixin {
    @Inject(method="selectCatch(Lcom/li64/tide/data/fishing/FishingContext;)Lcom/li64/tide/data/fishing/CatchResult;",at=@At("HEAD"),cancellable=true,require=0)
    private void omnira$special(@Coerce Object context,CallbackInfoReturnable<Object> ci){
        var result=TideFishing.catchFor(context);
        if(result!=null)ci.setReturnValue(result);
    }
}
