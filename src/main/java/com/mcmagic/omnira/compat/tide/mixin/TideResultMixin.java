package com.mcmagic.omnira.compat.tide.mixin;

import com.mcmagic.omnira.compat.TideFishing;
import com.mcmagic.omnira.space.sea.StarlightFloat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.li64.tide.network.messages.MinigameServerMsg",remap=false)
abstract class TideResultMixin {
    @Shadow public abstract byte event();
    @Inject(method="handle",at=@At("HEAD"),cancellable=true,require=0)
    private static void omnira$result(@Coerce Object message,Player player,CallbackInfo ci){
        // A late overlay timeout may arrive after the bobber has been discarded.
        if(player.fishing==null){ci.cancel();return;}
        if(player.fishing instanceof StarlightFloat star&&star.omnira$isStarlight()){
            ci.cancel();
            byte code=((TideResultMixin)message).event();
            if(player instanceof net.minecraft.server.level.ServerPlayer server)
                server.server.execute(()->star.omnira$finishGame(code));
        }
    }
}
