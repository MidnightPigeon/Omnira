package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.entity.ShadowGhost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class ShadowGhostRenderer extends EntityRenderer<ShadowGhost> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("omnira","textures/entity/shadow_ghost.png");
    private final ModelPart shell=SpiritVoxelParts.boxes(
            new float[]{-4,5,-4,8,7,8},new float[]{-3,12,-3,6,1,6},
            new float[]{-3,-4,-2,6,9,4},new float[]{-4,-7,-2.5F,8,3,5});
    private final ModelPart core=SpiritVoxelParts.boxes(new float[]{-2,7,-2,4,4,4},new float[]{-2,-2,-1,4,5,2});
    private final ModelPart mask=SpiritVoxelParts.boxes(new float[]{-3,6,-4.35F,6,4,1},
            new float[]{-2,10,-4.35F,4,1,1});
    private final ModelPart eyes=SpiritVoxelParts.boxes(new float[]{-2,8,-4.52F,1,2,1},new float[]{1,8,-4.52F,1,2,1});
    private final ModelPart cowl=SpiritVoxelParts.boxes(
            new float[]{-5,3,-3,10,2,6},new float[]{-2,2,-3,4,1,1},new float[]{-1,1,-3,2,1,1});
    private final ModelPart clasp=SpiritVoxelParts.boxes(new float[]{-.5F,2,-3.24F,1,2,1});
    private static ModelPart sleeve(float x){
        var part=SpiritVoxelParts.boxes(new float[]{-1,-5,-1,2,5,2},new float[]{-1.5F,-7,-1.5F,3,2,3});
        part.setPos(x,3,0);
        return part;
    }
    private final ModelPart left=sleeve(4),right=sleeve(-4);
    private final ModelPart fringe=SpiritVoxelParts.boxes(new float[]{-4,-2,-2,2,2,4},
            new float[]{-1,-4,-2,2,4,4},new float[]{2,-3,-2,2,3,4});
    public ShadowGhostRenderer(EntityRendererProvider.Context context) {super(context);shadowRadius=.25F;}
    @Override public void render(ShadowGhost entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();pose.translate(0,.75+Math.sin((entity.tickCount+partial)*.09)*.025,0);
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        if(entity.deathTime>0) {float s=Math.max(0,1-(entity.deathTime+partial)/20F);pose.scale(s,s,s);}
        var mesh=buffers.getBuffer(CrystalGlassLayer.SHADOW_GHOST);
        int overlay=OverlayTexture.pack(0,entity.hurtTime>0 || entity.deathTime>0);
        core.render(pose,mesh,light,overlay,0xCC9982BE);
        shell.render(pose,mesh,light,overlay,0x99FFFFFF);
        mask.render(pose,mesh,light,overlay,0xFF4A375F);
        cowl.render(pose,mesh,light,overlay,0xDE9984CE);
        clasp.render(pose,mesh,LightTexture.FULL_BRIGHT,overlay,0xFFCCFCFF);
        eyes.render(pose,mesh,LightTexture.FULL_BRIGHT,overlay,0xFFF3E8FF);
        float phase=(entity.tickCount+partial)*.08F;
        left.zRot=.23F+(float)Math.sin(phase)*.08F;
        right.zRot=-left.zRot;
        left.xRot=.18F+(float)Math.cos(phase)*.12F;
        right.xRot=.18F-(float)Math.cos(phase)*.12F;
        left.render(pose,mesh,light,overlay,0xACBBA6EE);
        right.render(pose,mesh,light,overlay,0xACBBA6EE);
        fringe.y=-6.9F;
        fringe.xRot=(float)Math.sin((entity.tickCount+partial)*.07)*.1F;
        fringe.render(pose,mesh,light,overlay,0x66FFFFFF);
        pose.popPose();super.render(entity,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(ShadowGhost entity) {return TEXTURE;}
}
