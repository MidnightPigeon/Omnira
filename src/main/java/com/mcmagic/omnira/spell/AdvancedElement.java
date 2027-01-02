package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import com.mcmagic.omnira.combat.OmniraDamage;
import com.mcmagic.omnira.item.UnboundCoreEffects;
import com.mcmagic.omnira.registry.ModEffects;
import com.mcmagic.omnira.spell.world.WorldEntityKinds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import java.util.*;

public enum AdvancedElement {
    HEAVY_STRIKE,LIFE_SIPHON,SHATTER,ANNIHILATION,SHADOW_EXECUTION,
    FULL_RESTORE,CLEANSE,CRYSTALLIZATION,DISSIPATION,DISSECTION,
    INTACT_HARVEST,BANISHMENT,BEDROCK_SPELL,ASH_CLOUD,CORROSIVE_MIST;

    public final String id="element_"+name().toLowerCase(Locale.ROOT);
    private static final Map<String,AdvancedElement> BY_ID=new HashMap<>();
    static {for(var element:values()) BY_ID.put(element.id,element);}
    public static AdvancedElement of(String id){return BY_ID.get(id);}
    public static AdvancedElement of(ItemStack stack){
        var key=BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key.getNamespace().equals("omnira")?of(key.getPath()):null;
    }
    public boolean marksDamage(){
        return switch(this){
            case HEAVY_STRIKE,LIFE_SIPHON,SHATTER,ANNIHILATION,SHADOW_EXECUTION,DISSIPATION,DISSECTION,CORROSIVE_MIST -> true;
            default -> false;
        };
    }
    public boolean cloud(){return this==ASH_CLOUD || this==CORROSIVE_MIST;}
    public boolean beneficial(){return this==FULL_RESTORE || this==CRYSTALLIZATION;}
    public static final String EXTRA_ROLLS="omnira_dissection_rolls";

    public boolean apply(SpellEffect effect,Entity source,Entity owner,Entity hit,LivingEntity target,double power,boolean holy) {
        return apply(effect,source,owner,hit,target,power,holy,net.minecraft.world.item.ItemStack.EMPTY);
    }
    public boolean apply(SpellEffect effect,Entity source,Entity owner,Entity hit,LivingEntity target,double power,boolean holy,net.minecraft.world.item.ItemStack weapon){
        if(!(target.level() instanceof ServerLevel level))return false;
        boolean applied=applyEffect(effect,source,owner,hit,target,power,holy,level,weapon);
        if(applied){
            var cue=switch(this){
                case ANNIHILATION -> SpellCue.Kind.ANNIHILATE;
                case SHADOW_EXECUTION -> SpellCue.Kind.SHADOW_STRIKE;
                case FULL_RESTORE -> SpellCue.Kind.RESTORE;
                case CLEANSE -> SpellCue.Kind.CLEANSE;
                case CRYSTALLIZATION -> SpellCue.Kind.CRYSTALLIZE;
                case DISSECTION -> SpellCue.Kind.DISSECT;
                case BANISHMENT -> SpellCue.Kind.BANISH;
                default -> null;
            };
            if(cue!=null)cue.at(level,target.getBoundingBox().getCenter());
        }
        return applied;
    }
    private boolean applyEffect(SpellEffect effect,Entity source,Entity owner,Entity hit,LivingEntity target,
                                double power,boolean holy,ServerLevel level,net.minecraft.world.item.ItemStack weapon){
        var magic=SpellDamageSource.of(target,DamageTypes.INDIRECT_MAGIC,source,owner,"spell");
        var physical=SpellDamageSource.physical(target,source,owner,"spell");
        int strength=effect.enhancement(), infused=effect.infusion();
        double scaled=power*(holy?1.5:1);
        switch(this){
            case HEAVY_STRIKE -> {
                float critical=1.5F;
                if(owner instanceof Player player){
                    var event=net.neoforged.neoforge.common.CommonHooks.fireCriticalHit(player,hit,true,critical);
                    critical=event.getDamageMultiplier();
                    player.crit(hit);
                }
                return SpellDamageSource.direct(weapon,hit,infused>0?magic:physical,(float)((6+3*strength)*scaled*critical));
            }
            case LIFE_SIPHON -> {
                float before=target.getHealth();
                boolean applied=new SpellEffect(false,(effect.delay()>0?0:1)+strength,effect.delay()>0?800+(effect.delay()-1)*1200:0,infused>0)
                        .apply(source,owner,hit,power,holy,weapon);
                if(effect.delay()>0)SiphonPoison.track(target,owner);
                if(owner instanceof LivingEntity living && living!=target && !(living instanceof Player player && UnboundCoreEffects.equipped(player)))
                    SiphonPoison.restore(target,living,Math.max(0,before-target.getHealth())*.5F);
                return applied;
            }
            case SHATTER -> {
                var equipped=new ArrayList<EquipmentSlot>();
                for(var slot:EquipmentSlot.values())
                    if(slot!=EquipmentSlot.BODY && !target.getItemBySlot(slot).isEmpty())equipped.add(slot);
                boolean destroyed=false;
                if(!equipped.isEmpty()){
                    var slot=equipped.get(target.getRandom().nextInt(equipped.size()));
                    target.setItemSlot(slot,ItemStack.EMPTY);destroyed=target.getItemBySlot(slot).isEmpty();
                }
                if(destroyed)SpellCue.Kind.SHATTER.at(level,target.getBoundingBox().getCenter());
                return SpellDamageSource.direct(weapon,hit,infused>0?magic:physical,(float)(((destroyed?10:2)+3*strength)*scaled)) || destroyed;
            }
            case ANNIHILATION -> {
                if(!WorldEntityKinds.eligible(target))return false;
                if(WorldEntityKinds.boss(target)){
                    if(strength>0 && infused>0 && level.random.nextFloat()<.2F){
                        var params=new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY,target)
                                .withParameter(LootContextParams.ORIGIN,target.position()).withParameter(LootContextParams.DAMAGE_SOURCE,magic)
                                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY,owner).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY,source);
                        if(owner instanceof Player p)params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER,p).withLuck(p.getLuck());
                        level.getServer().reloadableRegistries().getLootTable(target.getLootTable())
                                .getRandomItems(params.create(LootContextParamSets.ENTITY)).forEach(target::spawnAtLocation);
                        return true;
                    }
                }else if(strength+infused>0 || WorldEntityKinds.kind(target)!=WorldEntityKinds.Kind.HOSTILE)target.discard();
                return target.isRemoved();
            }
            case BANISHMENT -> { return Banishment.entity(owner,target,600*(1+effect.delay())); }
            case SHADOW_EXECUTION -> {
                int lost=(int)Math.floor(10D*(target.getMaxHealth()-target.getHealth())/target.getMaxHealth());
                return SpellDamageSource.direct(weapon,hit,magic,(float)((4+2*lost+3*strength)*scaled));
            }
            case FULL_RESTORE -> {
                if(target.isInvertedHealAndHarm())return SpellDamageSource.direct(weapon,hit,magic,target.getMaxHealth());
                else target.heal(target.getMaxHealth());
                if(target instanceof Player p)p.getFoodData().setFoodLevel(20);
                return true;
            }
            case CLEANSE -> { return target.removeAllEffects(); }
            case CRYSTALLIZATION -> {
                boolean applied=false;
                for(var type:List.of(MobEffects.REGENERATION,MobEffects.DAMAGE_RESISTANCE))
                    applied |= target.addEffect(new MobEffectInstance(type,600*(1+effect.delay()),strength+infused),owner);
                return applied;
            }
            case DISSIPATION -> {
                boolean applied=target.addEffect(new MobEffectInstance(ModEffects.LIFE_EBB,600*(1+effect.delay()),Math.min(3,strength)),owner);
                if(applied)
                    target.getPersistentData().putInt(LifeEbb.RADIUS,5+2*infused);
                return applied;
            }
            case DISSECTION -> {
                float threshold=(float)(target.getMaxHealth()*(.10+.05*Math.min(2,strength)));
                if(target.getHealth()>threshold)return false;
                target.getPersistentData().putInt(EXTRA_ROLLS,1+Math.min(2,infused));
                try{target.setHealth(0);target.die(magic);}finally{target.getPersistentData().remove(EXTRA_ROLLS);}
                return !target.isAlive();
            }
            default -> {return false;}
        }
    }
}
