package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

public final class ElementDelivery {
    public static SpellPayload without(SpellPayload p,String key){
        return new SpellPayload(p.baseCost(),p.damage(),p.effects(),p.keywords().stream().filter(k->!k.equals(key)).toList(),p.weapon());
    }
    public static SpellPayload areaReplay(SpellPayload original,java.util.Set<SpellEffect> triggered){
        var effects=original.effects().stream().filter(triggered::contains).toList();
        return without(new SpellPayload(original.baseCost(),original.damage(),effects,original.keywords(),original.weapon()),"modifier_reprise");
    }
    public static SpellPayload deliver(Entity source,Entity owner,Entity hit,SpellPayload payload,double power,boolean area){
        var target=SpellCasting.livingTarget(hit);
        if(target==null || !target.isAlive() || target.isRemoved() || !(target.level() instanceof ServerLevel))return SpellPayload.EMPTY;
        boolean hostile=HolyMagic.hostile(owner,target),holy=HolyMagic.enabled(payload);
        if(holy && !hostile)HolyMagic.touch(owner,target);
        var triggered=payload.keywords().contains("modifier_reprise") ? new java.util.ArrayList<SpellEffect>() : null;
        boolean filter=area && payload.keywords().contains("modifier_discernment");
        for(var effect:payload.effects()){
            if(!target.isAlive() || target.isRemoved())break;
            var advanced=AdvancedElement.of(effect.operation());
            boolean healing=effect.healing() || advanced!=null && advanced.beneficial();
            boolean direct=advanced==null?!effect.utility() && !effect.darkness() && effect.duration()==0:
                    switch(advanced){case HEAVY_STRIKE,LIFE_SIPHON,SHATTER,SHADOW_EXECUTION,FULL_RESTORE->true;default->false;};
            boolean harmful=advanced==null?!effect.healing() && (!effect.utility() || effect.operation().equals("dissociation")):
                    advanced.marksDamage();
            if(filter && (healing && hostile || harmful && !hostile))continue;
            double multiplier=payload.keywords().contains("modifier_judgment") && direct &&
                    target.getHealth()<target.getMaxHealth()*.25 && (healing?!hostile:hostile)?1.5:1;
            float before=target.getHealth()+target.getAbsorptionAmount();
            boolean applied=effect.apply(source,owner,hit,power*multiplier,holy,payload.weapon());
            if(applied && multiplier>1)SpellCue.Kind.JUDGMENT.at((ServerLevel)target.level(),target.getBoundingBox().getCenter());
            if(triggered!=null && (applied || effect.darkness()))triggered.add(effect);
            if(holy && hostile && target.isAlive() && target.getHealth()+target.getAbsorptionAmount()<before)target.igniteForSeconds(10);
        }
        if(triggered==null || triggered.isEmpty())return SpellPayload.EMPTY;
        return new SpellPayload(payload.baseCost(),0,triggered,payload.keywords(),payload.weapon());
    }
    public static void reprise(Entity owner,Entity hit,SpellPayload payload,double power,double range,Vec3 point,boolean area){
        if(!payload.keywords().contains("modifier_reprise") || !(hit.level() instanceof ServerLevel level))return;
        var copy=without(payload,"modifier_reprise");
        SpellMoments.after(level,20,()->{
            if(owner!=null && (owner.isRemoved() || owner.level()!=level) || !hit.isAlive() || hit.isRemoved() || hit.level()!=level || !hit.getBoundingBox().inflate(.5).contains(point))return;
            SpellCue.Kind.REPRISE.at(level,point);
            HolyMagic.cloud(level,owner,copy,power,range,point);
            deliver(owner,owner,hit,copy,power,area);
        });
    }
    private ElementDelivery(){}
}
