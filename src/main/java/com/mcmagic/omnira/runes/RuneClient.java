package com.mcmagic.omnira.runes;
import com.mcmagic.omnira.client.renderer.*;
import com.mcmagic.omnira.registry.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mcmagic.omnira.client.FirstPersonArms;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class RuneClient {
    public static boolean charging(Player player){
        return player.isAlive()&&player.hasData(ModAttachments.RUNE_LIGHT)
            &&player.getData(ModAttachments.RUNE_LIGHT)>0&&player.isHolding(RuneOrbs.PORTABLE.get());
    }
    private static float lift(float age){return (float)Math.sin(age*.15f);}
    public static void cup(ModelPart right,ModelPart left,float age){
        right.xRot=left.xRot=-1.16f-.045f*lift(age);
        right.yRot=-.30f;
        left.yRot=.30f;
        right.zRot=left.zRot=0;
    }
    public static void held(Player player,PoseStack pose,MultiBufferSource buffers,int light,float partial,float age){
        pose.pushPose();
        pose.translate(0,(player.isCrouching()?.365:.175)-lift(age)*.024,-.62);
        pose.scale(.52f,-.52f,-.52f);
        pose.translate(-.5,-.5,-.5);
        draw(null,true,player.getData(ModAttachments.RUNE_LIGHT),pose,buffers,light,OverlayTexture.NO_OVERLAY,partial);
        pose.popPose();
    }
    @SubscribeEvent public static void firstPerson(RenderHandEvent event){
        var player=Minecraft.getInstance().player;
        if(player==null||!charging(player))return;
        event.setCanceled(true);
        if(event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
        var pose=event.getPoseStack();
        var buffers=event.getMultiBufferSource();
        float partial=event.getPartialTick();
        float y=-.285f+.018f*lift(player.tickCount+partial);
        for(var arm:net.minecraft.world.entity.HumanoidArm.values()){
            float side=arm==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1;
            FirstPersonArms.hand(player,arm,new org.joml.Vector3f(side*.222f,y-.15f,-.69f),
                pose,buffers,event.getPackedLight());
        }
        pose.pushPose();
        pose.translate(0,y,-.77);
        pose.scale(.49f,.49f,.49f);
        pose.translate(-.5,-.5,-.5);
        draw(null,true,player.getData(ModAttachments.RUNE_LIGHT),pose,buffers,event.getPackedLight(),
            OverlayTexture.NO_OVERLAY,partial);
        pose.popPose();
    }
    // RuneOrbs.RUNES order: damage, healing, dissociation, construction, enhancement, delay, infusion.
    static final int[] COLORS={0xff547d,0x71f9cd,0xd181ff,0x83d9eb,0xff9832,0x91e55a,0xeb78f9};
    @SubscribeEvent public static void screens(RegisterMenuScreensEvent event){
        event.register(RuneOrbs.MENU.get(),RuneScreen::new);
    }
    @SubscribeEvent public static void inputs(MovementInputUpdateEvent event){
        if(event.getEntity().getData(ModAttachments.RUNE_LIGHT)==0)return;
        var input=event.getInput();
        input.forwardImpulse=input.leftImpulse=0;
        input.up=input.down=input.left=input.right=input.jumping=input.shiftKeyDown=false;
    }
    @SubscribeEvent public static void particles(PlayerTickEvent.Post event){
        var player=event.getEntity();
        if(!player.level().isClientSide||!player.hasData(ModAttachments.RUNE_LIGHT))return;
        int index=player.getData(ModAttachments.RUNE_LIGHT)-1;
        if(index<0)return;
        int color=COLORS[index];
        var dust=new DustParticleOptions(new org.joml.Vector3f((color>>16)/255f,(color>>8&255)/255f,(color&255)/255f),.65f);
        for(int i=0;i<2;i++){
            double a=player.tickCount*.15+i*Math.PI;
            double y=.15+(player.tickCount%40)*.036;
            player.level().addParticle(dust,player.getX()+.68*Math.cos(a),player.getY()+y,
                player.getZ()+.68*Math.sin(a),0,.025,0);
        }
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event){
        com.mcmagic.omnira.client.StructureRendering.register(event,RuneOrbs.ENTITY.get(),ctx->(orb,partial,pose,buffers,light,overlay)->
            draw(orb,false,orb.light,pose,buffers,light,overlay,partial));
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent event){
        event.registerItem(new IClientItemExtensions(){
            private OrbRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer(){
                if(renderer==null)renderer=new OrbRenderer();
                return renderer;
            }
        },RuneOrbs.ITEM.get(),RuneOrbs.PORTABLE.get(),RuneOrbs.CLUSTER.get());
    }
    private static final class OrbRenderer extends BlockEntityWithoutLevelRenderer {
        OrbRenderer(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
        @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,
                MultiBufferSource buffers,int light,int overlay){
            var mc=Minecraft.getInstance();
            if(stack.is(RuneOrbs.CLUSTER.get())){
                pose.pushPose();
                pose.translate(.5,.5,.5);
                RuneCluster.draw(pose,buffers,1,0,false);
                pose.popPose();
                return;
            }
            boolean portable=stack.is(RuneOrbs.PORTABLE.get());
            int active=portable&&mc.player!=null&&(stack==mc.player.getMainHandItem()||stack==mc.player.getOffhandItem())
                ?mc.player.getData(ModAttachments.RUNE_LIGHT):0;
            draw(null,portable,active,pose,buffers,light,overlay,mc.getTimer().getGameTimeDeltaPartialTick(true));
        }
    }
    private static void draw(RuneOrbEntity orb,boolean portable,int active,PoseStack pose,MultiBufferSource buffers,
                             int light,int overlay,float partial){
        var mc=Minecraft.getInstance();
        double t=mc.level==null?0:mc.level.getGameTime()+partial;
        if(!portable)StaticModelQuads.draw(mc.getModelManager().getModel(CrystalBallRenderer.model("guidance_base")),
            pose,buffers.getBuffer(CrystalGlassLayer.ATLAS),light,overlay);
        pose.pushPose();
        pose.translate(0,portable?0:.125+Math.sin(t*.035)*.018,0);
        pose.pushPose();
        pose.translate(.5,.5,.5);
        if(orb!=null)pose.mulPose(Axis.YP.rotation((float)((t*.022)%(Math.PI*2))));
        RuneCluster.draw(pose,buffers,portable?.40f:.30f,active>0?COLORS[active-1]:0,active>0);
        if(orb!=null&&!com.mcmagic.omnira.client.StructureRendering.reduced(orb))for(int i=0;i<7;i++)if(orb.count(i)>0){
            pose.pushPose();
            double angle=t*.018+i*Math.PI*2/7;
            pose.translate(.208*Math.cos(angle),.208*Math.sin(angle),0);
            pose.scale(.115f,.115f,.115f);
            mc.getItemRenderer().renderStatic(orb.output(i),ItemDisplayContext.FIXED,LightTexture.FULL_BRIGHT,
                overlay,pose,buffers,mc.level,i);
            pose.popPose();
        }
        pose.popPose();
        StaticModelQuads.draw(mc.getModelManager().getModel(CrystalBallRenderer.model("shell")),pose,
            buffers.getBuffer(CrystalGlassLayer.ATLAS),light,overlay);
        pose.popPose();
    }
}
