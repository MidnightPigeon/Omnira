package com.mcmagic.omnira.compat.tide.mixin;

import com.mcmagic.omnira.compat.TideFishing;
import com.mcmagic.omnira.space.sea.StarlightFloat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="com.li64.tide.data.fishing.mediums.WaterMedium",remap=false)
abstract class TideMediumMixin {
    @Unique private static final net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> omnira$waterFishing=
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID,net.minecraft.resources.ResourceLocation.parse("tide:types/water_fishing"));
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method={"isAt","canFishIn","drawAmbientSplash","drawFishTrail"},
            at=@At(value="INVOKE",target="Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"),require=0)
    private boolean omnira$fishable(net.minecraft.world.level.material.FluidState fluid,net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> tag,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original){
        return original.call(fluid,tag)||tag==net.minecraft.tags.FluidTags.WATER&&TideFishing.special(fluid)&&fluid.is(omnira$waterFishing);
    }
}
