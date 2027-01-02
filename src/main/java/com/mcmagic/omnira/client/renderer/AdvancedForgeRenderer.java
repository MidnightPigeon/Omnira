package com.mcmagic.omnira.client.renderer;
import com.mcmagic.omnira.forging.*;
import com.mcmagic.omnira.item.SpellCoreItem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

public final class AdvancedForgeRenderer implements BlockEntityRenderer<AdvancedForgeBlockEntity> {
    public static final String[] PARTS={"base","node","button","prism","seal","rune","table","panel"};
    public AdvancedForgeRenderer(BlockEntityRendererProvider.Context context){}
    public static ModelResourceLocation model(String part){return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("omnira","block/advanced_assembly_table_"+part));}
    private static void draw(String part,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var mc=Minecraft.getInstance();com.mcmagic.omnira.client.renderer.StaticModelQuads.draw(mc.getModelManager().getModel(model(part)),pose,buffers.getBuffer(CrystalGlassLayer.ATLAS),light,overlay);
    }
    private static void item(ItemStack stack,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(stack.isEmpty())return;pose.pushPose();pose.scale(.25F,.25F,.25F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.FIXED,light,overlay,pose,CrystalGlassLayer.contents(buffers),Minecraft.getInstance().level,0);pose.popPose();
    }
    private static float smooth(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    public static int color(ItemStack core,double time){
        return SpellCoreRenderer.effectColor(core,time);
    }
    public void render(AdvancedForgeBlockEntity forge,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        double time=forge.getLevel()==null?0:forge.getLevel().getGameTime()+partial;
        pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(-forge.getBlockState().getValue(AdvancedForgeBlock.FACING).toYRot()));
        renderLocal(forge,forge.progress(partial),time,pose,buffers,light,overlay);pose.popPose();
    }
    public static void renderLocal(AdvancedForgeBlockEntity forge,float progress,double time,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        ItemStack core=forge==null?ItemStack.EMPTY:forge.getItem(9);
        boolean powered=core.getItem() instanceof SpellCoreItem;
        boolean detail=!com.mcmagic.omnira.client.StructureRendering.reduced(forge);
        boolean working=powered&&progress>0&&progress<1;
        int coreColor=color(core,time);
        MultiBufferSource glow=type->new Tint(buffers.getBuffer(CrystalGlassLayer.ATLAS),coreColor);
        MultiBufferSource baseTint=type->new Tint(buffers.getBuffer(CrystalGlassLayer.ATLAS),0xC1D7E4);
        pose.pushPose();pose.translate(-.5,0,-.5);draw("base",pose,baseTint,light,overlay);pose.popPose();
        pose.pushPose();
        if(powered)pose.mulPose(Axis.YP.rotationDegrees((float)(time*.15%360)));
        draw("table",pose,buffers,light,overlay);pose.popPose();
        draw("panel",pose,buffers,light,overlay);
        MultiBufferSource buttonTint=type->new Tint(buffers.getBuffer(CrystalGlassLayer.ATLAS),powered?coreColor:0x559FD9,160);
        pose.pushPose();pose.translate(0,.625,forge!=null && forge.buttonTicks()>0?-.71875:-.75);
        draw("button",pose,buttonTint,LightTexture.FULL_BRIGHT,overlay);pose.popPose();
        float approach=progress<=.2F?smooth(progress/.2F):1-smooth((progress-.9F)/.1F);
        for(int n=0;n<3;n++){
            int[] pos=ForgeLayout.NODES[n];double distance=1.04-.24*approach;
            pose.pushPose();pose.translate(pos[0]*distance,1.3075+.24*approach,pos[1]*distance);
            pose.mulPose(Axis.YP.rotationDegrees((float)Math.toDegrees(Math.atan2(-pos[0],-pos[1]))));pose.mulPose(Axis.XP.rotationDegrees(45+24*approach));
            draw("node",pose,buffers,light,overlay);
            if(working&&detail){
                // Four bounded pixel motes orbit beneath each plate, following its full transform.
                for(int j=0;j<4;j++){
                    double phase=time*.035+n*2+j*Math.PI/2;
                    pose.pushPose();pose.translate(Math.cos(phase)*.22,-.16-.025*Math.sin(phase*2),Math.sin(phase)*.22);
                    pose.mulPose(Axis.XP.rotationDegrees(90));pose.scale(.16F,.16F,.16F);
                    draw("button",pose,glow,LightTexture.FULL_BRIGHT,overlay);pose.popPose();
                }
            }
            if(forge!=null){pose.translate(0,.08,0);item(forge.getItem(6+n),pose,buffers,light,overlay);}pose.popPose();
        }
        float gather=smooth((progress-.7F)/.20F);
        float release=1-smooth((progress-.9F)/.10F);
        for(int i=0;i<ForgeLayout.TOOLS.length;i++){
            var corner=ForgeLayout.TOOLS[i];
            float active=smooth((progress-.04F*i)/.08F)*release;
            double x=corner[0]*.875,z=corner[1]*.875;
            double y=1.22+active*.22+(powered?.038*Math.sin(time*.065+i*1.57):0);
            int tint=net.minecraft.util.FastColor.ARGB32.lerp(active*.42F,com.mcmagic.omnira.client.ForgeSeals.color(i),coreColor|0xff000000);
            pose.pushPose();
            pose.translate(x,y,z);
            pose.mulPose(Axis.YP.rotationDegrees((float)Math.toDegrees(Math.atan2(x,z))));
            pose.translate(-.03125,-.03125,-.03125);
            draw("prism",pose,type->new Tint(buffers.getBuffer(CrystalGlassLayer.ATLAS),tint),
                    active>0?LightTexture.FULL_BRIGHT:light,overlay);
            pose.popPose();
            if(active>0 && detail){
                // Short travelling pulses make the four sources readable without hiding the ingredients.
                var mesh=buffers.getBuffer(CrystalGlassLayer.COLOR);
                for(int k=0;k<7;k++){
                    double t=(time/36+i*.25+k*.026)%1;
                    float r=(float)(1-.89*t);
                    StellarVisuals.cube(pose,mesh,(float)x*r,(float)(y+(1.72-y)*t+.42*Math.sin(Math.PI*t)),
                            (float)z*r,.012f+.002f*k,tint,active*(.23f+.105f*k));
                }
            }
        }
        if(forge!=null){
            if(powered){
                // Render the core itself, without the inventory model's additional display scaling.
                pose.pushPose();pose.translate(0,.56,0);pose.scale(.95F,.95F,.95F);pose.translate(-.5,-.5,-.5);
                SpellCoreRenderer.renderCore(core,pose,buffers,LightTexture.FULL_BRIGHT,overlay,time);pose.popPose();
            }
            for(int i=0;i<6;i++){
                var input=forge.getItem(i);
                if(input.isEmpty())continue;
                double a=i*Math.PI/3+(powered?Math.toRadians(time*.15%360):0)+approach*progress*Math.PI*2;
                double radius=.42*(1-.83*gather);
                pose.pushPose();
                pose.translate(Math.cos(a)*radius,1.2125+.23*approach+.26*gather,Math.sin(a)*radius);
                float scale=1-.78F*gather;
                pose.scale(scale,scale,scale);
                item(input,pose,buffers,light,overlay);
                pose.popPose();
            }
            pose.pushPose();pose.translate(0,1.2825,0);item(forge.output(),pose,buffers,light,overlay);pose.popPose();
        }
        if(working){
            float size=smooth(progress/.2F)*release;
            pose.pushPose();
            pose.translate(0,1.93-.22*gather,0);
            pose.mulPose(Axis.YP.rotationDegrees((float)(-time*.72%360)));
            pose.scale(size,size,size);
            draw("seal",pose,type->new Tint(buffers.getBuffer(CrystalGlassLayer.ATLAS),coreColor,174),LightTexture.FULL_BRIGHT,overlay);
            if(detail)for(int i=0;i<6;i++){
                pose.mulPose(Axis.YP.rotationDegrees(60));
                pose.pushPose();
                pose.translate(0,.06,.57);
                pose.scale(.49f,.49f,.49f);
                draw("rune",pose,glow,LightTexture.FULL_BRIGHT,overlay);
                pose.popPose();
            }
            pose.popPose();
        }
    }
    private record Tint(VertexConsumer parent,int color,int alpha) implements VertexConsumer {
        Tint(VertexConsumer parent,int color){this(parent,color,255);}
        public VertexConsumer addVertex(float x,float y,float z){parent.addVertex(x,y,z);return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){parent.setColor((color>>16)&255,(color>>8)&255,color&255,a*alpha/255);return this;}
        public VertexConsumer setUv(float u,float v){parent.setUv(u,v);return this;}
        public VertexConsumer setUv1(int u,int v){parent.setUv1(u,v);return this;}
        public VertexConsumer setUv2(int u,int v){parent.setUv2(u,v);return this;}
        public VertexConsumer setNormal(float x,float y,float z){parent.setNormal(x,y,z);return this;}
    }
}
