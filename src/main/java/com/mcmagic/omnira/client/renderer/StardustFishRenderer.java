package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.client.guide.GuideIcon;
import com.mcmagic.omnira.space.sea.StardustFish;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class StardustFishRenderer extends MobRenderer<StardustFish,StardustFishRenderer.Model> {
    public StardustFishRenderer(EntityRendererProvider.Context context){super(context,new Model(),.16F);}
    @Override public ResourceLocation getTextureLocation(StardustFish fish){return ResourceLocation.parse("omnira:textures/entity/stardust_fish.png");}
    @Override protected int getBlockLightLevel(StardustFish fish,BlockPos pos){return Math.max(10,super.getBlockLightLevel(fish,pos));}
    @Override protected void setupRotations(StardustFish fish,PoseStack pose,float age,float yaw,float partial,float scale){
        super.setupRotations(fish,pose,age,yaw,partial,scale);
        if(!GuideIcon.aquaticPose(fish)){pose.translate(.1,.1,0);pose.mulPose(Axis.ZP.rotationDegrees(90));}
    }
    public static final class Model extends EntityModel<StardustFish> {
        private final ModelPart root,tail;
        private final ModelPart[] lights=new ModelPart[3];
        public Model(){
            super(CrystalGlassLayer::entity);
            var mesh=new MeshDefinition();
            var body=mesh.getRoot().addOrReplaceChild("body",CubeListBuilder.create()
                    .texOffs(0,0).addBox(-1.5F,-2,-5,3,4,7)
                    .texOffs(0,12).addBox(-.5F,-3,-2,1,1,3),PartPose.offset(0,22,0));
            for(int side:new int[]{-1,1})
                body.addOrReplaceChild("fin"+side,CubeListBuilder.create().texOffs(10,12)
                        .addBox(side<0?-2:0,0,0,2,1,2),PartPose.offsetAndRotation(side*1.35F,.3F,-2,0,-side*.35F,side*.35F));
            body.addOrReplaceChild("tail",CubeListBuilder.create()
                    .texOffs(20,0).addBox(-1,-1,-.35F,2,2,2)
                    .texOffs(20,4).addBox(-.5F,-2.5F,1.5F,1,5,5),PartPose.offset(0,0,1.7F));
            for(int i=0;i<3;i++)
                body.addOrReplaceChild("spark"+i,CubeListBuilder.create().texOffs(20,14)
                        .addBox(-.5F,-.5F,-.5F,1,1,1),PartPose.offset(0,i==1?.7F:-.5F,i*1.7F-2.5F));
            root=LayerDefinition.create(mesh,32,16).bakeRoot();
            tail=root.getChild("body").getChild("tail");
            for(int i=0;i<3;i++)lights[i]=root.getChild("body").getChild("spark"+i);
        }
        @Override public void setupAnim(StardustFish fish,float swing,float amount,float age,float yaw,float pitch){
            tail.yRot=(float)Math.sin(age*.48F)*.38F;
            for(int i=0;i<3;i++){
                var light=lights[i];
                light.xScale=light.yScale=light.zScale=.64F+.32F*(float)Math.sin(age*.13F+i*2+fish.getId());
            }
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,int color){root.render(pose,consumer,light,overlay,color);}
    }
}
