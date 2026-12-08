package com.mcmagic.omnira.client.renderer;

import com.mcmagic.omnira.network.FormVisual;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import java.util.ArrayList;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class WorldFormVisuals {
    private record Cast(ClientLevel level,long start,FormVisual visual,int duration){}
    private static final ArrayList<Cast> casts=new ArrayList<>();
    public static void receive(FormVisual visual){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        boolean wedges=visual.kind()==FormVisual.Kind.WEDGES;
        if(!wedges)casts.removeIf(c->c.visual.caster()==visual.caster() && c.visual.kind()!=FormVisual.Kind.WEDGES);
        if(visual.kind()!=FormVisual.Kind.CLEAR)
            casts.add(new Cast(level,level.getGameTime(),visual,wedges?6:visual.kind()==FormVisual.Kind.LAST_PULSE?12:61));
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || casts.isEmpty())return;
        var mc=Minecraft.getInstance();
        casts.removeIf(c->c.level!=mc.level || mc.level.getGameTime()-c.start>=c.duration);
        var pose=e.getPoseStack();
        var buffers=mc.renderBuffers().bufferSource();
        for(var c:casts){
            float age=c.level.getGameTime()-c.start+mc.getTimer().getGameTimeDeltaPartialTick(false);
            var v=c.visual;
            var offset=v.center().subtract(e.getCamera().getPosition());
            pose.pushPose();pose.translate(offset.x,offset.y,offset.z);
            if(v.kind()==FormVisual.Kind.WEDGES){
                double t=Math.clamp((age-1)/4,0,1);
                for(int i=0;i<3;i++){
                    double degrees=v.yaw()+120*i, angle=Math.toRadians(degrees);
                    double distance=1+Math.min(v.width()*.5/Math.max(.00001,Math.abs(Math.cos(angle))),
                            v.depth()*.5/Math.max(.00001,Math.abs(Math.sin(angle))));
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees((float)-degrees));
                    pose.translate(distance*(1-t*t),0,0);pose.scale(1.6F,1.6F,1.6F);
                    AdvancedFormItemRenderer.draw(AdvancedFormItemRenderer.Part.WEDGE,pose,buffers,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,.96F);
                    pose.popPose();
                }
            }else{
                float fade=v.kind()==FormVisual.Kind.LAST_PULSE?Math.max(0,1-age/12):1;
                pose.pushPose();
                // Fit the altar's .4665 model radius to the actual five-block boundary.
                pose.translate(0,.07,0);pose.scale(5/.4665F,.25F,5/.4665F);
                AdvancedFormItemRenderer.draw(AdvancedFormItemRenderer.Part.ALTAR,pose,buffers,LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY,.46F*fade);
                pose.popPose();
                // The vault is an open lattice of fine crystal ribs, with its equator at model Y=.32.
                pose.pushPose();
                float scale=5/.407F;
                pose.scale(scale,5/.414F,scale);pose.translate(0,.18,0);
                AdvancedFormItemRenderer.draw(AdvancedFormItemRenderer.Part.VAULT,pose,buffers,LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY,fade*(.13F+.08F*Math.max(0,1-age/12)));
                pose.popPose();
                if(age>0 && age<12){
                    float radius=5*age/12;
                    pose.translate(0,.20,0);pose.scale(radius/.412F,1,radius/.412F);
                    AdvancedFormItemRenderer.draw(AdvancedFormItemRenderer.Part.WAVE,pose,buffers,LightTexture.FULL_BRIGHT,
                            OverlayTexture.NO_OVERLAY,fade*.88F*(1-age/12));
                }
            }
            pose.popPose();
        }
    }
    private WorldFormVisuals(){}
}
