package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.spell.Aegis;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class AegisRenderer extends EntityRenderer<Aegis> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("omnira","textures/entity/aegis.png");
    public AegisRenderer(EntityRendererProvider.Context context) {super(context);}
    @Override public void render(Aegis entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.translate(0, 1.1, 0);
        pose.scale(2.63F, 2.56F, 2.63F);
        AdvancedFormItemRenderer.drawBubble(pose, buffers, light, OverlayTexture.NO_OVERLAY, entity.hitFlash(partial));
        pose.popPose();super.render(entity,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(Aegis entity) {return TEXTURE;}
}
