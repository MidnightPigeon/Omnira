package com.mcmagic.omnira.client;

import com.mcmagic.omnira.travel.TravelFrame;
import com.mcmagic.omnira.registry.ModBlockEntityTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class StructureRendering {
    private static final int RANGE = 16;
    private static final boolean SABLE = net.neoforged.fml.ModList.get().isLoaded("sable");
    private StructureRendering() {}

    // Count actual submitted world renderers, not loaded chunks or invisible blocks.
    // Hysteresis prevents detail from oscillating around the density threshold.
    private static int submissions;
    private static boolean dense;
    private static int detailRadiusSquared = 16 * 16;

    public static void beginFrame() {
        if (submissions >= 64) dense = true;
        else if (submissions < 40) dense = false;
        detailRadiusSquared = dense ? 8 * 8 : 16 * 16;
        submissions = 0;
    }

    private static boolean structure(BlockEntity block) {
        return SABLE && block != null && block.getLevel() != null && TravelFrame.plot(block.getLevel(), block.getBlockPos());
    }

    public static boolean reduced(BlockEntity block) {
        if (block == null || block.getLevel() == null) return false;
        if (structure(block)) return true;
        return com.mcmagic.omnira.client.renderer.WorldGlassBuffers.collecting()
                && block.getBlockPos().distToCenterSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())
                    > detailRadiusSquared;
    }

    public static <T extends BlockEntity> void register(EntityRenderersEvent.RegisterRenderers event,
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> factory) {
        event.registerBlockEntityRenderer(type, context -> new Limited<>(factory.create(context)));
    }

    private record Limited<T extends BlockEntity>(BlockEntityRenderer<T> delegate) implements BlockEntityRenderer<T> {
        public int getViewDistance() { return delegate.getViewDistance(); }
        public boolean shouldRenderOffScreen(T block) { return delegate.shouldRenderOffScreen(block); }
        public AABB getRenderBoundingBox(T block) { return delegate.getRenderBoundingBox(block); }

        private boolean visible(T block, Vec3 camera) {
            if (block.getType() == ModBlockEntityTypes.INFUSED_CRYSTAL_MOTES.get()) return false;
            // Sable can pass a camera already transformed into the local frame.
            if (block.getBlockPos().distToCenterSqr(camera) <= RANGE * RANGE) return true;
            Vec3 center = TravelFrame.world(block.getLevel(), block.getBlockPos().getCenter());
            return center != null && center.distanceToSqr(camera) <= RANGE * RANGE;
        }

        public boolean shouldRender(T block, Vec3 camera) {
            if (structure(block)) return visible(block, camera);
            if (block.getType() == ModBlockEntityTypes.INFUSED_CRYSTAL_MOTES.get()) {
                double distance = block.getBlockPos().distToCenterSqr(camera);
                if (distance > 16 * 16) return false;
                // Count candidates before detail culling to avoid alternating every other frame.
                if (com.mcmagic.omnira.client.renderer.WorldGlassBuffers.collecting()) submissions++;
                if (distance > detailRadiusSquared) return false;
            }
            return delegate.shouldRender(block, camera);
        }

        public void render(T block, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            // Direct dispatch may skip shouldRender. Never cull previews outside a world.
            if (structure(block)) {
                if (!visible(block, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())) return;
                buffers=com.mcmagic.omnira.client.renderer.WorldGlassBuffers.structure(block.getBlockPos(),buffers);
            } else if (com.mcmagic.omnira.client.renderer.WorldGlassBuffers.collecting()
                    && block.getType() != ModBlockEntityTypes.INFUSED_CRYSTAL_MOTES.get()) {
                submissions++;
            }
            delegate.render(block, partial, pose, buffers, light, overlay);
        }
    }
}
