package com.mcmagic.omnira.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;

public final class FirstPersonArms {
    private FirstPersonArms(){}
    public static org.joml.Quaternionf basis(org.joml.Vector3f direction,org.joml.Vector3f normal){
        var across=new org.joml.Vector3f(direction).cross(normal).normalize();
        normal=new org.joml.Vector3f(across).cross(direction).normalize();
        return new org.joml.Quaternionf().setFromNormalized(new org.joml.Matrix3f().setColumn(0,across).setColumn(1,direction).setColumn(2,normal));
    }
    public static void hand(net.minecraft.client.player.AbstractClientPlayer player,HumanoidArm arm,org.joml.Vector3f wrist,
                             PoseStack pose,MultiBufferSource buffers,int light){
        if(player.isInvisible()||!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer))return;
        var model=renderer.getModel();boolean right=arm==HumanoidArm.RIGHT;int side=right?1:-1;
        pose.pushPose();pose.translate(wrist.x,wrist.y,wrist.z);
        pose.mulPose(basis(new org.joml.Vector3f(-side*.3F,.75F,-.5F).normalize(),new org.joml.Vector3f(0,0,1)));
        pose.translate(side/16.0,-.625,0);
        for(var part:new net.minecraft.client.model.geom.ModelPart[]{right?model.rightArm:model.leftArm,right?model.rightSleeve:model.leftSleeve}){
            var saved=part.storePose();part.setPos(0,0,0);part.setRotation(0,0,0);
            part.render(pose,buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(player.getSkin().texture())),light,OverlayTexture.NO_OVERLAY);
            part.loadPose(saved);
        }
        pose.popPose();
    }
}
