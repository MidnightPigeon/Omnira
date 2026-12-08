package com.mcmagic.omnira.client;

import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import com.mcmagic.omnira.network.EtchingPath;
import com.mcmagic.omnira.spell.visual.SpellVolumeGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import java.util.*;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class EtchingVisuals {
    private record Frame(ClientLevel level,long tick,EtchingPath path){}
    private static final Map<UUID,Frame> FRAMES=new HashMap<>();
    @SubscribeEvent public static void inputs(net.neoforged.neoforge.client.event.MovementInputUpdateEvent event){
        var player=event.getEntity();
        if(!com.mcmagic.omnira.spell.AdvancedForms.suspended(player))return;
        var input=event.getInput();
        input.forwardImpulse=input.leftImpulse=0;
        input.up=input.down=input.left=input.right=input.jumping=input.shiftKeyDown=false;
        player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        player.fallDistance=0;
    }
    public static void receive(EtchingPath path){
        ClientLevel level=Minecraft.getInstance().level;
        if(level==null)return;
        FRAMES.put(path.cast(),new Frame(level,level.getGameTime(),path));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH) public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || FRAMES.isEmpty())return;
        var mc=Minecraft.getInstance();
        FRAMES.values().removeIf(frame->frame.level!=mc.level || frame.level.getGameTime()-frame.tick>=7);
        var pose=event.getPoseStack();var camera=event.getCamera().getPosition();
        var out=mc.renderBuffers().bufferSource().getBuffer(CrystalGlassLayer.COLOR);
        for(var frame:FRAMES.values()){
            double fraction=Math.clamp((frame.level.getGameTime()-frame.tick+mc.getTimer().getGameTimeDeltaPartialTick(false))/4D,0,1);
            for(var line:frame.path.lines()){
                for(int i=1;i<line.size();i++){
                    var start=line.get(i-1);
                    var end=line.get(i);
                    if(i==line.size()-1)end=start.lerp(end,fraction);
                    if(start.distanceToSqr(end)<1.e-8)continue;
                    var delta=start.subtract(camera);
                    pose.pushPose();pose.translate(delta.x,delta.y,delta.z);
                    WeaverVisuals.beam(out,pose,end.subtract(start),.93F,0x1B1324);
                    pose.popPose();
                }
            }
            for(var point:frame.path.nodes()){
                var delta=point.subtract(camera);pose.pushPose();pose.translate(delta.x,delta.y,delta.z);
                WeaverVisuals.volume(out,pose,SpellVolumeGeometry.ball(),.12F,0x23172E,.95F);pose.popPose();
            }
        }
    }
    private EtchingVisuals(){}
}
