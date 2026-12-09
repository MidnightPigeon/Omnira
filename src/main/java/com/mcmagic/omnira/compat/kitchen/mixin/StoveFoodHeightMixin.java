package com.mcmagic.omnira.compat.kitchen.mixin;

import com.mcmagic.omnira.compat.kitchen.ManaStove;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(CampfireRenderer.class)
abstract class StoveFoodHeightMixin {
    @ModifyConstant(method = "render(Lnet/minecraft/world/level/block/entity/CampfireBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", constant = @Constant(floatValue = 0.44921875F))
    private float omnira$stoveTop(float height, CampfireBlockEntity fire, float partialTick, com.mojang.blaze3d.vertex.PoseStack poses,
                                  net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay) {
        return fire.getBlockState().getBlock() instanceof ManaStove ? height + 9 / 16F : height;
    }
}
