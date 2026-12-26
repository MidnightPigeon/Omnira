package com.mcmagic.omnira.compat.tide.mixin;

import com.li64.tide.Tide;
import com.li64.tide.registries.entities.misc.fishing.TideFishingHook;
import com.mcmagic.omnira.space.sea.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;

@Pseudo
@Mixin(value=TideFishingHook.class,remap=false)
abstract class TideHookMixin {
    @Shadow protected List<ItemStack> hookedItems;
    @Shadow private int timeUntilHooked;
    @Unique private int omnira$biteAge;
    @Unique private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> omnira$approaching =
            net.minecraft.network.syncher.SynchedEntityData.defineId(TideFishingHook.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Inject(method="defineSynchedData",at=@At("TAIL"))
    private void omnira$define(net.minecraft.network.syncher.SynchedEntityData.Builder builder,CallbackInfo ci){
        builder.define(omnira$approaching,false);
    }

    @Unique private static final String omnira$retrieve="retrieve(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;)I";

    @Inject(method="onHitEntity",at=@At("TAIL"))
    private void omnira$hit(EntityHitResult hit,CallbackInfo ci){
        var hook=(TideFishingHook)(Object)this;
        if(!hook.level().isClientSide && hook.getRod().is(StarlightContent.ROD.get()) && hook.getHookedIn()==hit.getEntity())
            RodStrike.hit(hook.getPlayerOwner(),hook.getRod(),hit.getEntity());
    }

    @Inject(method=omnira$retrieve,at=@At(value="INVOKE",target="Lcom/li64/tide/registries/entities/misc/fishing/TideFishingHook;pullEntity(Lnet/minecraft/world/entity/Entity;)V"))
    private void omnira$reel(ItemStack rod,ServerLevel level,Player player,CallbackInfoReturnable<Integer> ci){
        var hook=(TideFishingHook)(Object)this;
        if(rod.is(StarlightContent.ROD.get()) && hook.getRod()==rod && hook.getHookedIn()!=null)
            RodStrike.hit(player,rod,hook.getHookedIn());
    }

    // Second trigger is the successful catch, before advancements, satchel and loot delivery.
    @Inject(method=omnira$retrieve,at=@At(value="FIELD",target="Lnet/minecraft/advancements/CriteriaTriggers;FISHING_ROD_HOOKED:Lnet/minecraft/advancements/critereon/FishingRodHookedTrigger;",ordinal=1))
    private void omnira$reward(ItemStack rod,ServerLevel level,Player player,CallbackInfoReturnable<Integer> ci){
        if(hookedItems==null||hookedItems.isEmpty())return;
        var hook=(TideFishingHook)(Object)this;
        boolean star=rod.is(StarlightContent.ROD.get())&&hook.getRod().is(StarlightContent.ROD.get());
        boolean extra=com.mcmagic.omnira.fate.PredatorFate.extraLoot(player);
        if(!star&&!extra)return;
        var items=new ArrayList<>(hookedItems);
        // A bonus roll belongs to the successful cast, independent of extra loot selection.
        if(star)RodStrike.bonus(hook.getRandom(),items);
        if(extra)items.addAll(Tide.FISHING_MANAGER.selectCatch(hook.getContext()).items());
        hookedItems=items;
    }

    @Inject(method="tick",at=@At("TAIL"))
    private void omnira$phase(CallbackInfo ci){
        var hook=(TideFishingHook)(Object)this;
        if(hook.isRemoved())return;
        if(!hook.level().isClientSide){
            // Tide only synchronizes the bite. Send the approach transition, never its countdown.
            boolean approaching=timeUntilHooked>0;
            if(hook.getEntityData().get(omnira$approaching)!=approaching)
                hook.getEntityData().set(omnira$approaching,approaching);
            return;
        }
        boolean star=hook.getRod().is(StarlightContent.ROD.get());
        if(!star&&!com.mcmagic.omnira.compat.TideFishing.special(hook.getFluidState()))return;
        int phase=hook.isFishHooked()?3:hook.getEntityData().get(omnira$approaching)?2:1;
        omnira$biteAge=phase==3?omnira$biteAge+1:0;
        StarflowFishing.showPhase(hook,phase,star,omnira$biteAge);
    }
}
