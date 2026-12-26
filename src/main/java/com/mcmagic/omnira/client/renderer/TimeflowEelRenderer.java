package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.client.guide.GuideIcon;
import com.mcmagic.omnira.mire.TimeflowEel;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

public final class TimeflowEelRenderer extends MobRenderer<TimeflowEel,TimeflowEelRenderer.Model> {
    public static final ResourceLocation TEXTURE=ResourceLocation.parse("omnira:textures/entity/timeflow_eel.png");
    public TimeflowEelRenderer(EntityRendererProvider.Context context){super(context,new Model(),.2F);}
    @Override public ResourceLocation getTextureLocation(TimeflowEel eel){return TEXTURE;}
    @Override protected void setupRotations(TimeflowEel eel,PoseStack pose,float age,float yaw,float partial,float scale){
        super.setupRotations(eel,pose,age,yaw,partial,scale);
        if(!GuideIcon.aquaticPose(eel)){pose.translate(.1,.1,0);pose.mulPose(Axis.ZP.rotationDegrees(90));}
    }
    public static final class Model extends EntityModel<TimeflowEel> {
        private final ModelPart root,body,tail,tip;
        private static CubeListBuilder box(int u,int v,float x,float y,float z,int w,int h,int d){
            return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);
        }
        public Model(){
            var mesh=new MeshDefinition();
            var head=mesh.getRoot().addOrReplaceChild("head",box(0,0,-2,-1.5F,-10,4,3,5),PartPose.offset(0,22,0));
            var trunk=head.addOrReplaceChild("trunk",box(0,9,-1.5F,-1.5F,-.3F,3,3,6)
                    .texOffs(20,0).addBox(-.5F,-2.5F,0,1,1,5),PartPose.offset(0,0,-5));
            for(int side:new int[]{-1,1})
                trunk.addOrReplaceChild("fin"+side,box(40,0,side<0?-2:0,0,0,2,1,3),
                        PartPose.offsetAndRotation(side*1.4F,0,0,0,-side*.3F,side*.3F));
            var rear=trunk.addOrReplaceChild("rear",box(20,9,-1,-1,-.4F,2,2,6)
                    .texOffs(20,17).addBox(-.5F,-2,0,1,1,5),PartPose.offset(0,0,5.5F));
            rear.addOrReplaceChild("tip",box(40,9,-.5F,-1.5F,-.35F,1,3,5),PartPose.offset(0,0,5.4F));
            root=LayerDefinition.create(mesh,64,32).bakeRoot();
            body=root.getChild("head").getChild("trunk");
            tail=body.getChild("rear");
            tip=tail.getChild("tip");
        }
        @Override public void setupAnim(TimeflowEel fish,float swing,float amount,float age,float yaw,float pitch){
            float wave=age*(GuideIcon.aquaticPose(fish)?.26F:.5F);
            body.yRot=.18F*(float)Math.sin(wave);
            tail.yRot=.33F*(float)Math.sin(wave-1.25F);
            tip.yRot=.48F*(float)Math.sin(wave-2.5F);
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,int color){
            root.render(pose,consumer,light,overlay,color);
        }
    }
}
