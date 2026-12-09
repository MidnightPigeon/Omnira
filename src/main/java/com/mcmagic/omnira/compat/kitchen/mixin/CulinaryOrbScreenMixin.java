package com.mcmagic.omnira.compat.kitchen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mcmagic.omnira.compat.kitchen.CrystalKitchen;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.client.gui.CookingPotScreen;

@Mixin(value = CookingPotScreen.class, remap = false)
abstract class CulinaryOrbScreenMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation omnira$arrow = ResourceLocation.fromNamespaceAndPath("omnira", "textures/gui/container/culinary_orb_progress.png");

    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE", ordinal = 2,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"))
    private void omnira$progress(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v,
            int width, int height, Operation<Void> draw) {
        var pot = ((CookingPotScreen)(Object)this).getMenu().blockEntity;
        if (pot != null && pot.getBlockState().is(CrystalKitchen.INFUSED_POT.get()))
            graphics.blit(omnira$arrow, x, y, 0, 0, Math.min(width, 24), height, 24, 17);
        else draw.call(graphics, texture, x, y, u, v, width, height);
    }

    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"))
    private void omnira$crystalPanel(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v,
            int width, int height, Operation<Void> draw) {
        var pot = ((CookingPotScreen)(Object)this).getMenu().blockEntity;
        boolean orb = pot != null && pot.getBlockState().is(CrystalKitchen.INFUSED_POT.get());
        if (orb) RenderSystem.setShaderColor(.72F, .91F, 1F, 1F);
        draw.call(graphics, texture, x, y, u, v, width, height);
        if (orb) {
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            for (int corner : new int[]{x + 4, x + width - 7}) {
                graphics.fill(corner, y + 4, corner + 3, y + 5, 0xFF97C6D1);
                graphics.fill(corner + 1, y + 3, corner + 2, y + 6, 0xFFDEFAFF);
            }
        }
    }
}
