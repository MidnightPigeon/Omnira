package com.mcmagic.omnira.client;

import com.mcmagic.omnira.network.SpellCue;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class SpellCueParticles {
    private SpellCueParticles(){}
    public static void show(SpellCue cue){
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        var right=new Vec3(mc.gameRenderer.getMainCamera().getLeftVector()).scale(-1);
        var up=new Vec3(mc.gameRenderer.getMainCamera().getUpVector());
        int rgb=cue.kind().rgb;
        var dust=new DustParticleOptions(new Vector3f((rgb>>16)/255F,(rgb>>8&255)/255F,(rgb&255)/255F),.52F);
        var origin=cue.point();
        for(int i=0;i<12;i++){
            double t=i/11D, a=i*Math.PI/6, x=0,y=0;
            var center=origin;
            switch(cue.kind()){
                case SIPHON, EBB -> {
                    // Short luminous dashes bend upward between donor and recipient.
                    center=origin.lerp(cue.destination(),t);
                    y=Math.sin(t*Math.PI)*(cue.kind()==SpellCue.Kind.EBB?.36:.18);
                    if(cue.kind()==SpellCue.Kind.SIPHON)x=.08*Math.sin(4*Math.PI*t);
                }
                case SHATTER -> {int arm=i/4;double d=(1+i%4)*.095;
                    x=d*Math.cos(arm*2.1)+((i%4==2)?.07:0);y=d*Math.sin(arm*2.1);}
                case ANNIHILATE -> {x=.31*Math.cos(a);y=.31*Math.sin(a);if((i&1)==0){x*=.45;y*=.45;}}
                case SHADOW_STRIKE -> {x=(t-.5)*.65;y=x*.85+(i%2)*.09;}
                case RESTORE -> {double d=(i%6-2.5)*.09;if(i<6)x=d;else y=d;}
                case CLEANSE -> {x=.29*Math.cos(a);y=.12*Math.sin(a)+t*.32;}
                case CRYSTALLIZE -> {x=.18*Math.cos(a);y=Math.copySign(.33*(1-Math.abs(Math.cos(a))),Math.sin(a));}
                case DISSECT -> {x=(i%6-2.5)*.10;y=i<6?x:-x;}
                case RETURN -> {double d=(i%3+1)*.085;double q=(i/3)*Math.PI/2;
                    x=d*Math.cos(q);y=d*Math.sin(q);}
                case INTACT -> {double signX=i/6==0?-1:1,signY=(i/3)%2==0?-1:1;
                    x=signX*(i%3==0?.16:.27);y=signY*(i%3==2?.16:.27);}
                case BANISH -> {x=.24*Math.cos(a)*(1-t*.65);y=.32*Math.sin(a)*(1-t*.65);}
                case CORRODE -> {x=(i/4-1)*.12;y=.16-(i%4)*.09-Math.abs(x)*.4;}
                case REPRISE -> {double angle=(i%6)*Math.PI/3;x=(i/6-.5)*.31+.16*Math.cos(angle);y=.16*Math.sin(angle);}
                case COPY -> {double angle=(i%6)*Math.PI/3;x=(i/6-.5)*.19+.18*Math.cos(angle);y=(i/6-.5)*.12+.24*Math.sin(angle);}
                case JUDGMENT -> {x=(i%6-2.5)*.10;y=Math.abs(x)*1.3+(i/6)*.13;}
                case CHARGED -> {x=(i%6-2.5)*.08;y=-Math.abs(x)+(i/6)*.16;}
            }
            var pos=center.add(right.scale(x)).add(up.scale(y));
            mc.level.addParticle(dust,pos.x,pos.y,pos.z,0,0,0);
        }
    }
}
