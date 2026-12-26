package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.client.guide.GuideIcon;
import com.mcmagic.omnira.archaeology.ChronalBlindfish;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class ChronalBlindfishRenderer extends MobRenderer<ChronalBlindfish,ChronalBlindfishRenderer.Model> {
    public ChronalBlindfishRenderer(EntityRendererProvider.Context context){super(context,new Model(),.16F);}
    @Override public ResourceLocation getTextureLocation(ChronalBlindfish fish){return ResourceLocation.parse("omnira:textures/entity/chronal_blindfish.png");}
    @Override protected int getBlockLightLevel(ChronalBlindfish fish,BlockPos pos){return Math.max(10,super.getBlockLightLevel(fish,pos));}
    @Override protected void setupRotations(ChronalBlindfish fish,PoseStack pose,float age,float yaw,float partial,float scale){
        super.setupRotations(fish,pose,age,yaw,partial,scale);
        if(!GuideIcon.aquaticPose(fish)){pose.translate(.1,.1,0);pose.mulPose(Axis.ZP.rotationDegrees(90));}
    }
    public static final class Model extends EntityModel<ChronalBlindfish> {
        private final ModelPart root,body,tail,tip;
        private static CubeListBuilder box(int u,int v,float x,float y,float z,int w,int h,int d){
            return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);
        }
        public Model(){
            var mesh=new MeshDefinition();
            var torso=mesh.getRoot().addOrReplaceChild("body",box(0,0,-2,-2.5F,-4,4,5,7)
                    .texOffs(24,0).addBox(-1.5F,-1.5F,-6,3,3,2)
                    .texOffs(36,0).addBox(-.5F,-4.5F,-2,1,2,4),PartPose.offset(0,21.5F,0));
            var rear=torso.addOrReplaceChild("rear",box(0,14,-1,-1.5F,-.25F,2,3,3),PartPose.offset(0,0,3));
            rear.addOrReplaceChild("tip",box(14,14,-.5F,-2.5F,-.25F,1,5,3),PartPose.offset(0,0,2.6F));
            for(int side:new int[]{-1,1}){
                torso.addOrReplaceChild("barbel"+side,box(32,14,-.5F,0,-3,1,1,3),
                        PartPose.offsetAndRotation(side*.85F,.35F,-5.6F,.38F,-side*.24F,0));
                torso.addOrReplaceChild("fin"+side,box(44,14,side<0?-2:0,0,0,2,1,3),
                        PartPose.offsetAndRotation(side*1.8F,.25F,-2,0,-side*.32F,side*.42F));
            }
            root=LayerDefinition.create(mesh,64,32).bakeRoot();
            body=root.getChild("body");
            tail=body.getChild("rear");
            tip=tail.getChild("tip");
        }
        @Override public void setupAnim(ChronalBlindfish fish,float swing,float amount,float age,float yaw,float pitch){
            tail.yRot=.26F*(float)Math.sin(age*.33F);
            tip.yRot=.35F*(float)Math.sin(age*.33F-1);
            body.getChild("barbel1").xRot=.38F+.09F*(float)Math.sin(age*.19F);
            body.getChild("barbel-1").xRot=.38F+.09F*(float)Math.sin(age*.19F+.7F);
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,int color){
            root.render(pose,consumer,light,overlay,color);
        }
    }
}
