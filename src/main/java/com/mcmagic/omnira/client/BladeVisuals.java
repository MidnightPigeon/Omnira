package com.mcmagic.omnira.client;

import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import com.mcmagic.omnira.myriad.WorldSeedContent;
import com.mcmagic.omnira.network.BladeFrame;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.visual.SpellVolumeGeometry;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import java.util.*;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class BladeVisuals {
    private record View(ClientLevel level,long tick,BladeFrame frame,Vec3 previous,int life){}
    private static final Map<UUID,View> VIEWS=new HashMap<>();
    public static void receive(BladeFrame frame){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        int life=switch(frame.core()){
            case EARTH -> 9;
            case AIR,DARK -> 5;
            case FIRE,LIGHT -> frame.flags()==1?6:3;
            default -> 3;
        };
        var key=frame.core()==com.mcmagic.omnira.item.staff.StaffSocket.Core.EARTH?UUID.randomUUID():frame.cast();
        var old=VIEWS.get(key);
        VIEWS.put(key,new View(level,level.getGameTime(),frame,old==null||old.level!=level?frame.pos():old.frame.pos(),life));
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        var pose=event.getPoseStack();var camera=event.getCamera().getPosition();
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long tick=mc.level.getGameTime();
        double time=tick+partial;
        if(mc.player.hasData(ModAttachments.DREAM_GATE)){
            var gate=mc.player.getData(ModAttachments.DREAM_GATE);
            var pos=Vec3.atCenterOf(gate.pos()).add(0,.22+.06*Math.sin(time*.09),0);
            if(gate.dimension()==mc.level.dimension()&&pos.distanceToSqr(camera)<48*48){
                var d=pos.subtract(camera);
                pose.pushPose();pose.translate(d.x,d.y,d.z);
                pose.mulPose(Axis.YP.rotationDegrees((float)(time*2%360)));
                var out=buffer();
                for(int i=0;i<4;i++){
                    var v=new Vec3(.29,0,0).yRot(i*(float)Math.PI/2);
                    line(out,pose,v,new Vec3(0,.48,0),0xE5BEFF);
                    line(out,pose,v,new Vec3(0,-.48,0),0x92CCFF);
                }
                WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ball(),.13f,0xF0DAFF,.95f);
                pose.popPose();
            }
        }
        VIEWS.values().removeIf(v->v.level!=mc.level||tick-v.tick>=v.life);
        for(var v:VIEWS.values()){
            var d=v.previous.lerp(v.frame.pos(),Math.min(1,tick-v.tick+partial)).subtract(camera);
            pose.pushPose();pose.translate(d.x,d.y,d.z);
            draw(pose,v.frame,time,(float)((time-v.tick)/v.life));
            pose.popPose();
        }
    }
    private static VertexConsumer buffer(){
        return Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(CrystalGlassLayer.COLOR);
    }
    private static void line(VertexConsumer out,PoseStack pose,Vec3 a,Vec3 b,int color){
        pose.pushPose();pose.translate(a.x,a.y,a.z);
        WeaverVisuals.beam(out,pose,b.subtract(a),.97f,color);
        pose.popPose();
    }
    private static void draw(PoseStack pose,BladeFrame f,double time,float age){
        var out=buffer();var a=f.axis();float s=f.size();
        var up=new Vec3(0,1,0);
        switch(f.core()){
            case EARTH -> {
                for(int i=0;i<6;i++){
                    var base=new Vec3(.27,0,0).yRot((float)(i*Math.PI/3));
                    line(out,pose,base,up.scale(s),i%2==0?0xFFE596:0xCE8A48);
                }
                pose.scale(.32f,s,.32f);pose.translate(0,.45,0);
                WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ball(),.51f,0xF8CB69,.85f);
            }
            case WATER -> {
                for(int i=0;i<3;i++)if((f.flags()&(1<<i))!=0){
                    var center=a.scale((i-1)*s/3);
                    for(int j=-2;j<=2;j++){
                        var v=center.add(0,j*.1,0);
                        line(out,pose,v.subtract(a.scale(s*.16)),v.add(a.scale(s*.16)),j==2?0xDCFFFF:0x409FFB);
                    }
                }
            }
            case AIR -> line(out,pose,Vec3.ZERO,a.scale(s),0x8FFFD0);
            case DARK -> line(out,pose,Vec3.ZERO,a,0x9C51CB);
            case LIGHT -> {
                if(f.flags()==1){
                    pose.scale(1,.04f,1);
                    WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ring(),1.5f,0xFFF1A4,1-age);
                }else{
                    pose.scale(2,2,2);
                    line(out,pose,Vec3.ZERO,up.scale(.85),0xFFFFCD);
                    line(out,pose,up.scale(.56).subtract(a.scale(.27)),up.scale(.56).add(a.scale(.27)),0xFFF7A0);
                }
            }
            case FIRE,SPACE -> {
                boolean fire=f.core()==com.mcmagic.omnira.item.staff.StaffSocket.Core.FIRE;
                if(f.flags()==1){
                    WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ball(),s*Math.min(1,.4f+age*2),0xFF7928,1-age);
                    return;
                }
                var side=a.cross(up).normalize();
                if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
                var vertical=a.cross(side);
                for(int i=-3;i<=3;i++){
                    var c=side.scale(i*.43).subtract(a.scale(i*i*.055));
                    var half=vertical.scale(fire?1.5:.23);
                    line(out,pose,c.subtract(half),c.add(half),fire?0xFF9432:0xB99AFF);
                    for(int j=-1;j<=1;j++){
                        var v=c.add(half.scale(j));
                        line(out,pose,v.subtract(side.scale(.22)),v.add(side.scale(.22)),fire?0xFFDC62:0xE6DCFF);
                    }
                }
            }
            case TIME,OMNI -> {
                boolean warp=f.core()==com.mcmagic.omnira.item.staff.StaffSocket.Core.TIME;
                if(warp)WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ball(),s,0x93FFCB,.12f);
                var item=warp?ModItems.TIME_WARP_POINT.get():f.flags()==1?WorldSeedContent.ACTIVE.get():WorldSeedContent.DORMANT.get();
                var mc=Minecraft.getInstance();
                pose.mulPose(Axis.YP.rotationDegrees((float)(time*6%360)));
                mc.getItemRenderer().renderStatic(new ItemStack(item),ItemDisplayContext.FIXED,15728880,
                        net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,pose,mc.renderBuffers().bufferSource(),mc.level,0);
            }
        }
    }
}
