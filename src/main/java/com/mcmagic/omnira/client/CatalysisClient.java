package com.mcmagic.omnira.client;

import com.mcmagic.omnira.alchemy.catalysis.*;
import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class CatalysisClient {
    private static final com.google.gson.JsonObject GEOMETRY=geometry();
    private record Part(double x,double y,double z,double xx,double yy,double zz,int color,int faces,ResourceLocation texture,boolean glow){}
    private static final java.util.List<Part> PARTS=parts();
    private static final ResourceLocation GLOW=ResourceLocation.parse("omnira:block/reaction_pool_glow");
    private static final int[] CORE_COLORS={0xDDDCC18A,0xDD8DCFF7,0xDDF4A8AD,0xDDE2FFF1};
    private static java.util.List<Part> parts(){
        var parts=new java.util.ArrayList<Part>();
        for(var element:GEOMETRY.getAsJsonArray("parts")){
            var part=element.getAsJsonObject();var a=part.getAsJsonArray("from");var b=part.getAsJsonArray("to");String material=part.get("material").getAsString();
            parts.add(new Part(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble(),b.get(0).getAsDouble(),b.get(1).getAsDouble(),b.get(2).getAsDouble(),
                    (int)Long.parseLong(part.get("color").getAsString(),16),part.get("faces").getAsInt(),ResourceLocation.parse("omnira:block/reaction_pool_"+material),material.equals("glow")));
        }
        return java.util.List.copyOf(parts);
    }
    private static com.google.gson.JsonObject geometry(){
        try(var reader=new java.io.InputStreamReader(java.util.Objects.requireNonNull(CatalysisClient.class.getResourceAsStream("/assets/omnira/geometry/catalysis_chamber.json")),java.nio.charset.StandardCharsets.UTF_8)){
            return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
        }catch(java.io.IOException e){throw new IllegalStateException("Missing catalysis geometry",e);}
    }
    @SubscribeEvent public static void screens(RegisterMenuScreensEvent e){e.register(CatalysisContent.MENU.get(),com.mcmagic.omnira.client.screen.CatalysisScreen::new);}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){com.mcmagic.omnira.client.StructureRendering.register(e,CatalysisContent.ENTITY.get(),context->new BlockEntityRenderer<CatalysisBlockEntity>(){
        public void render(CatalysisBlockEntity be,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
            if(be.getBlockState().getValue(CatalysisBlock.PART)!=0||be.getLevel()==null)return;
            pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(180-be.getBlockState().getValue(CatalysisBlock.FACING).toYRot()));pose.translate(-.5,0,-.5);
            draw(be,be.getLevel().getGameTime()+partial,pose,buffers,light,overlay);pose.popPose();
        }
        @Override public AABB getRenderBoundingBox(CatalysisBlockEntity be){return new AABB(be.getBlockPos()).expandTowards(0,1.6,0);}
    });}
    public static void draw(CatalysisBlockEntity be,double time,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var mc=Minecraft.getInstance();var atlas=mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        var glow=atlas.apply(GLOW);
        for(var part:PARTS){
            cuboid(pose,buffers,atlas.apply(part.texture),part.x,part.y,part.z,part.xx,part.yy,part.zz,part.color,part.glow?LightTexture.FULL_BRIGHT:light,overlay,part.faces);
        }
        for(int side=0;side<2;side++){
            double x=.22+side*.56;
            if(be!=null)item(be.upgrades.getStackInSlot(side),x,.45,.02,.15F,0,pose,buffers,light,overlay);
        }
        if(be!=null)item(be.upgrades.getStackInSlot(2),.5,.225,.02,.15F,0,pose,buffers,light,overlay);
        var plan=be==null?null:be.plan();boolean working=be!=null&&be.catalyzing();
        baseCore(be,time,working,pose,buffers,light,overlay,glow);
        if(be!=null){
            var fluid=be.tank.getFluid();
            if(!fluid.isEmpty()){
                var ext=IClientFluidTypeExtensions.of(fluid.getFluid());int color=ext.getTintColor(fluid);if((color>>>24)==0)color|=0xFF000000;
                var sprite=atlas.apply(ext.getStillTexture(fluid));var liquid=GEOMETRY.getAsJsonObject("liquid");double radius=liquid.get("radius").getAsDouble();
                double minimum=liquid.get("min_width").getAsDouble(),maximum=liquid.get("max_width").getAsDouble(),width=minimum+(maximum-minimum)*fluid.getAmount()/4000.;
                double outer=radius+width/2,inner=radius-width/2,low=liquid.get("bottom").getAsDouble(),high=low+width;
                cuboid(pose,buffers,sprite,.5-outer,low,.5-outer,.5+outer,high,.5-inner,color,light,overlay,63);
                cuboid(pose,buffers,sprite,.5-outer,low,.5+inner,.5+outer,high,.5+outer,color,light,overlay,63);
                cuboid(pose,buffers,sprite,.5-outer,low,.5-inner,.5-inner,high,.5+inner,color,light,overlay,60);
                cuboid(pose,buffers,sprite,.5+inner,low,.5-inner,.5+outer,high,.5+inner,color,light,overlay,60);
                for(int n=0;n<8;n++){
                    double t=(time*.008+n/8.)%1*4,a=.5-radius,b=.5+radius,x,z;
                    if(t<1){x=a+(b-a)*t;z=a;}else if(t<2){x=b;z=a+(b-a)*(t-1);}else if(t<3){x=b-(b-a)*(t-2);z=b;}else{x=a;z=b-(b-a)*(t-3);}
                    double r=Math.min(width*.18,.012);box(pose,buffers,glow,x-r,high+.001,z-r,x+r,high+.006,z+r,0xBED8F7F5,LightTexture.FULL_BRIGHT,overlay);
                }
            }
            var soil=be.items.getStackInSlot(0);if(soil.getItem() instanceof BlockItem block){
                pose.pushPose();pose.translate(.28125,1.04,.28125);pose.scale(.4375F,.18F,.4375F);
                mc.getBlockRenderer().renderSingleBlock(block.getBlock().defaultBlockState(),pose,CrystalGlassLayer.contents(buffers),light,overlay);pose.popPose();
            }
            if(soil.is(com.mcmagic.omnira.registry.ModItems.PURE_MIRROR.get())){
                pose.pushPose();pose.translate(.5,1.08,.5);pose.mulPose(Axis.XP.rotationDegrees(90));
                item(soil,0,0,0,.7F,0,pose,buffers,light,overlay);pose.popPose();
            }
            if(soil.is(com.mcmagic.omnira.registry.ModItems.TEST_SPELL_CORE.get())&&be.items.getStackInSlot(1).is(com.mcmagic.omnira.registry.ModItems.ARCANE_DUST.get())){
                item(soil,.5,1.43,.5,.35F,time*.18,pose,buffers,light,overlay);
                float growth=(be.visualStage(time)-1)/3F;int grains=8+(int)(growth*16);
                for(int i=0;i<grains;i++){
                    double angle=time*.014+i*2.39996,radius=.12+(i%3)*.027;
                    com.mcmagic.omnira.client.renderer.StellarVisuals.cube(pose,buffers,(float)(.5+Math.cos(angle)*radius),
                            (float)(1.43+Math.sin(angle*.7)*.1),(float)(.5+Math.sin(angle)*radius),.009F,i%2==0?0xBD99EF:0x875BBE,.9F);
                }
            }else if(soil.is(com.mcmagic.omnira.myriad.MiniatureWorldContent.PROBABILITY_CLOUD.get())){
                pose.pushPose();pose.translate(.5,1.4,.5);pose.scale(.65F,.65F,.65F);ProbabilityCloudClient.draw(time,pose,buffers);pose.popPose();
                float growth=(be.visualStage(time)-1)/3F;
                item(be.items.getStackInSlot(1),.5,1.73,.5,.2F+.15F*growth,time*.35,pose,buffers,light,overlay);
            }else if(CatalysisGrowthVisuals.sealed(soil)){
                CatalysisGrowthVisuals.sealedGrowth(be,time,pose,buffers,light,overlay);
            }else if(plan!=null&&CatalysisGrowthVisuals.fungal(plan)){
                CatalysisGrowthVisuals.fungus(plan,be.visualStage(time),pose,buffers,light,overlay);
            }else if(plan!=null&&plan.yield()==CatalysisGrowth.Yield.TREE){
                CatalysisGrowthVisuals.tree(plan,be.visualStage(time),pose,buffers,light,overlay);
            }else if(plan!=null&&!plan.plant().isAir()){
                boolean fruit=plan.yield()==CatalysisGrowth.Yield.FRUIT;
                boolean fruitVisible=fruit&&(be.stemReady()||be.stage()>=4);
                float growth=(be.visualStage(time)-1F)/Math.max(1,plan.stages()-1);
                float scale=fruit?(fruitVisible?be.stemReady()?.12F+.20F*growth:.12F:.38F):.28F+.33F*growth;
                var visual=fruit?fruitVisible?(plan.plant().is(net.minecraft.world.level.block.Blocks.MELON_STEM)?net.minecraft.world.level.block.Blocks.MELON:net.minecraft.world.level.block.Blocks.PUMPKIN).defaultBlockState()
                        :plan.plant().setValue(net.minecraft.world.level.block.StemBlock.AGE,be.stemStage()-1):plan.visual(be.stage());
                pose.pushPose();pose.translate(.5-scale/2,1.22,.5-scale/2);pose.scale(scale,scale,scale);
                mc.getBlockRenderer().renderSingleBlock(visual,pose,CrystalGlassLayer.contents(buffers),light,overlay);
                if(visual.is(net.minecraft.world.level.block.Blocks.PITCHER_CROP)&&visual.getValue(net.minecraft.world.level.block.PitcherCropBlock.AGE)>=3){
                    pose.translate(0,1,0);
                    mc.getBlockRenderer().renderSingleBlock(visual.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,
                            net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),pose,CrystalGlassLayer.contents(buffers),light,overlay);
                }
                pose.popPose();
            }else item(be.items.getStackInSlot(1),.5,1.43,.5,.35F,time*.35,pose,buffers,light,overlay);
            item(be.items.getStackInSlot(2),.5,2.25+Math.sin(time*.05)*.025,.5,.28F,time*.5,pose,buffers,light,overlay);
        }
        boolean natural=be!=null&&plan!=null&&be.naturallyGrowing();
        if(working||natural)for(int i=0;i<10;i++){
            double phase=(time*(natural?.002:.006)+i*.1)%1,angle=time*(natural?.006:.018)+i*2.4;
            double x=.5+Math.cos(angle)*.32,z=.5+Math.sin(angle)*.32,y=1.15+phase*1.3;
            box(pose,buffers,glow,x-.012,y-.012,z-.012,x+.012,y+.012,z+.012,natural?0xC29CE8A0:i%2==0?0xD9DBFFFF:0xC2AEF0CE,LightTexture.FULL_BRIGHT,overlay);
        }
    }
    private static final MachineRotation CORE_ROTATION=new MachineRotation(45,5);
    private static void baseCore(CatalysisBlockEntity be,double time,boolean working,PoseStack pose,MultiBufferSource buffers,int light,int overlay,TextureAtlasSprite glow){
        pose.pushPose();
        pose.translate(.5,.5+(working?Math.sin(time*.045)*.025:0),.5);
        pose.mulPose(Axis.YP.rotationDegrees((float)CORE_ROTATION.angle(be,time,working?.6:0)));
        pose.scale(.4375F,.4375F,.4375F);pose.translate(-.5,-.5,-.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(com.mcmagic.omnira.registry.ModBlocks.ROUGH_ALCHEMICAL_ENERGY_CORE.get().defaultBlockState(),
                pose,CrystalGlassLayer.contents(buffers),working?LightTexture.FULL_BRIGHT:light,overlay);
        pose.popPose();
        if(!working)return;
        for(int i=0;i<8;i++){
            double angle=time*.035+i*Math.PI/4;
            double x=.5+Math.cos(angle)*.32,z=.5+Math.sin(angle)*.32,y=.5+Math.sin(angle*2)*.12;
            double radius=.012+(.5+.5*Math.sin(time*.08+i))*.004;
            box(pose,buffers,glow,x-radius,y-radius,z-radius,x+radius,y+radius,z+radius,CORE_COLORS[i%4],LightTexture.FULL_BRIGHT,overlay);
        }
    }
    private static void item(ItemStack stack,double x,double y,double z,float scale,double angle,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(stack.isEmpty())return;pose.pushPose();pose.translate(x,y,z);pose.mulPose(Axis.YP.rotationDegrees((float)angle));pose.scale(scale,scale,scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.NONE,light,overlay,pose,CrystalGlassLayer.contents(buffers),Minecraft.getInstance().level,0);pose.popPose();
    }
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
    private static final int[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
    private static void box(PoseStack pose,MultiBufferSource buffers,TextureAtlasSprite sprite,double x,double y,double z,double xx,double yy,double zz,int color,int light,int overlay){
        cuboid(pose,buffers,sprite,x,y,z,xx,yy,zz,color,light,overlay,63);
    }
    private static void cuboid(PoseStack pose,MultiBufferSource buffers,TextureAtlasSprite sprite,double x,double y,double z,double xx,double yy,double zz,int color,int light,int overlay,int mask){
        var out=buffers.getBuffer(CrystalGlassLayer.ATLAS);
        var normal=new org.joml.Vector3f();var across=new org.joml.Vector3f();
        float dx=(float)xx-(float)x,dy=(float)yy-(float)y,dz=(float)zz-(float)z;
        for(int face=0;face<6;face++){
            if((mask&(1<<face))==0)continue;
            var f=FACES[face];var a=CORNERS[f[0]];var b=CORNERS[f[1]];var d=CORNERS[f[3]];
            normal.set((b[0]-a[0])*dx,(b[1]-a[1])*dy,(b[2]-a[2])*dz);
            across.set((d[0]-a[0])*dx,(d[1]-a[1])*dy,(d[2]-a[2])*dz);normal.cross(across).normalize();
            for(int i=0;i<4;i++){
                var v=CORNERS[f[i]];
                out.addVertex(pose.last(),(float)(v[0]==0?x:xx),(float)(v[1]==0?y:yy),(float)(v[2]==0?z:zz)).setColor(color)
                        .setUv(sprite.getU(i>=2?1:0),sprite.getV(i==1||i==2?1:0)).setOverlay(overlay).setLight(light).setNormal(pose.last(),normal.x,normal.y,normal.z);
            }
        }
    }
    @SubscribeEvent public static void items(RegisterClientExtensionsEvent e){e.registerItem(new IClientItemExtensions(){private BlockEntityWithoutLevelRenderer renderer;
        public BlockEntityWithoutLevelRenderer getCustomRenderer(){if(renderer==null)renderer=new BlockEntityWithoutLevelRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels()){
            @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
                pose.pushPose();pose.translate(.5,.01,.5);pose.scale(.38F,.38F,.38F);pose.translate(-.5,0,-.5);draw(null,0,pose,buffers,light,overlay);pose.popPose();
            }};return renderer;}
    },CatalysisContent.ITEM.get());}
    private CatalysisClient(){}
}
