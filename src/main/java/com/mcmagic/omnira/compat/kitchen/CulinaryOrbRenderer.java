package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

public final class CulinaryOrbRenderer implements BlockEntityRenderer<CookingPotBlockEntity> {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        com.mcmagic.omnira.client.StructureRendering.register(event,ModBlockEntityTypes.COOKING_POT.get(), context -> new CulinaryOrbRenderer());
    }

    @Override public void render(CookingPotBlockEntity pot, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!pot.getBlockState().is(CrystalKitchen.INFUSED_POT.get()) || pot.getLevel() == null) return;
        var mc = Minecraft.getInstance();
        double time = pot.getLevel().getGameTime() + partial + (pot.getBlockPos().asLong() & 255);
        pose.pushPose();
        pose.translate(0, .05 + Math.sin(time * .035) * .018, 0);
        var ladle = mc.getBlockRenderer().getBlockModel(pot.getBlockState());
        pose.pushPose();
        if (pot.getBlockState().getValue(InfusedPot.STIRRING)) {
            double phase = time * .085;
            pose.translate(.5 + .055 * Math.cos(phase), .5, .5 + .055 * Math.sin(phase));
            pose.mulPose(com.mojang.math.Axis.YP.rotation((float)-phase));
            pose.translate(-.5, -.5, -.5);
        }
        StaticModelQuads.draw(ladle, pose, buffers.getBuffer(net.minecraft.client.renderer.Sheets.solidBlockSheet()), light, overlay);
        pose.popPose();
        if (!com.mcmagic.omnira.client.StructureRendering.reduced(pot)) for (int slot = 0; slot < CookingPotBlockEntity.MEAL_DISPLAY_SLOT; slot++) {
            var stack = pot.getInventory().getStackInSlot(slot);
            if (!stack.isEmpty()) CrystalBallRenderer.floatingItem(stack, slot, pot.getLevel(), time, pose, buffers, overlay);
        }
        var shell = mc.getModelManager().getModel(CrystalBallRenderer.model("shell"));
        StaticModelQuads.draw(shell, pose, buffers.getBuffer(CrystalGlassLayer.ATLAS), light, overlay);
        pose.popPose();
    }
}
