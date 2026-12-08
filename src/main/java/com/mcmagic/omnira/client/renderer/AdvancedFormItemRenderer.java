package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Miniatures of the four cast volumes, animated in local coordinates. */
public final class AdvancedFormItemRenderer extends BlockEntityWithoutLevelRenderer {
    enum Part {
        WEDGE, SPARK, SHELL, SEAMS, ALTAR, VAULT, WAVE, HUB, THREADS;

        final ModelResourceLocation model = ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(
                "omnira", "item/form/" + name().toLowerCase(java.util.Locale.ROOT)));
    }

    public AdvancedFormItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (Part part : Part.values()) event.register(part.model);
    }

    static void draw(Part part, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float alpha) {
        var model = Minecraft.getInstance().getModelManager().getModel(part.model);
        pose.pushPose();
        pose.translate(-.5, -.5, -.5);
        if (alpha < 1) {
            ParticleModelQuads.tinted(StaticModelQuads.collect(model), pose, buffers.getBuffer(CrystalGlassLayer.ATLAS),
                    light, overlay, 0xFFFFFF, alpha);
        } else {
            StaticModelQuads.draw(model, pose, buffers.getBuffer(Sheets.cutoutBlockSheet()), light, overlay);
        }
        pose.popPose();
    }

    /** Golden bubble: the middle stays clear, facets facing away from the viewer catch the light. */
    static void drawBubble(PoseStack pose, MultiBufferSource buffers, int light, int overlay, float glow) {
        draw(Part.SEAMS, pose, buffers, light, overlay, .68F + .25F * glow);
        var shell = Minecraft.getInstance().getModelManager().getModel(Part.SHELL.model);
        var out = buffers.getBuffer(CrystalGlassLayer.ATLAS);
        pose.pushPose();
        pose.translate(-.5, -.5, -.5);
        var normal = new org.joml.Vector3f();
        for (var quad : StaticModelQuads.collect(shell)) {
            // The sphere is centred at (.5,.5,.5). Its facet centre gives a stable radial normal.
            int[] data = quad.getVertices();
            normal.zero();
            for (int i = 0; i < data.length; i += 8) {
                normal.add(Float.intBitsToFloat(data[i]) - .5F, Float.intBitsToFloat(data[i + 1]) - .5F,
                        Float.intBitsToFloat(data[i + 2]) - .5F);
            }
            if (normal.lengthSquared() < 1.0E-8F) continue;
            normal.mul(pose.last().normal()).normalize();
            float rim = 1 - Math.min(1, Math.abs(normal.z));
            float alpha = .14F + .62F * rim * rim + .15F * glow;
            out.putBulkData(pose.last(), quad, 1, .94F, .74F, alpha, light, overlay);
        }
        pose.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        var mc = Minecraft.getInstance();
        double ticks = mc.level == null ? net.minecraft.Util.getMillis() / 50.0
                : mc.level.getGameTime() + mc.getTimer().getGameTimeDeltaPartialTick(false);
        pose.pushPose();
        pose.translate(.5, .5, .5);
        if (stack.is(ModItems.SPELL_CONVERGENCE.get())) {
            // Slow separation followed by the five-tick strike.
            double phase = ticks % 34;
            double radius = phase < 29 ? .12 + .21 * Math.sin(phase / 29 * Math.PI / 2)
                    : .12 + .21 * (34 - phase) / 5;
            for (int i = 0; i < 3; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(120 * i));
                pose.translate(radius, 0, 0);
                draw(Part.WEDGE, pose, buffers, light, overlay, 1);
                pose.popPose();
            }
            draw(Part.SPARK, pose, buffers, light, overlay, 1);
        } else if (stack.is(ModItems.SPELL_AEGIS.get())) {
            drawBubble(pose, buffers, light, overlay, (float)(.5 + .5 * Math.cos(ticks * .1)));
        } else if (stack.is(ModItems.SPELL_SANCTUARY.get())) {
            draw(Part.ALTAR, pose, buffers, light, overlay, 1);
            draw(Part.VAULT, pose, buffers, light, overlay, 1);
            float phase = (float)(ticks % 60 / 60);
            float radius = .16F + .84F * phase;
            pose.scale(radius, 1, radius);
            draw(Part.WAVE, pose, buffers, light, overlay, (1 - phase) * .9F);
        } else if (stack.is(ModItems.SPELL_ETCHING.get())) {
            draw(Part.HUB, pose, buffers, light, overlay, 1);
            double phase = ticks % 72;
            float extension = (float)(.3 + .7 * Math.min(1, phase / 40) * Math.min(1, (72 - phase) / 8));
            pose.scale(extension, 1, extension);
            draw(Part.THREADS, pose, buffers, light, overlay, 1);
        }
        pose.popPose();
    }
}
