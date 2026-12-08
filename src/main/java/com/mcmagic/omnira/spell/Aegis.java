package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.registry.ModEntityTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import java.util.UUID;

@EventBusSubscriber(modid="omnira")
public final class Aegis extends Entity {
    private static final String SHELL="omnira_aegis_entity";
    private UUID bearer;
    private SpellPayload payload=SpellPayload.EMPTY;
    private double power;
    private int hits;
    private boolean triggering;
    private static final byte HIT_FLASH = 61;
    private int flashTick = -10;

    public float hitFlash(float partial) {
        return Math.max(0, 1 - (tickCount - flashTick + partial) / 6F);
    }
    @Override public void handleEntityEvent(byte event) {
        if (event == HIT_FLASH) flashTick = tickCount;
        else super.handleEntityEvent(event);
    }
    public Aegis(EntityType<? extends Aegis> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    public static Aegis active(Entity p){
        if(!(p instanceof ServerPlayer player))return null;
        var data=player.getPersistentData();
        if(!data.hasUUID(SHELL))return null;
        if(player.serverLevel().getEntity(data.getUUID(SHELL)) instanceof Aegis a && a.isAlive())return a;
        data.remove(SHELL);return null;
    }
    public static boolean open(ServerPlayer p,SpellPayload effects,double strength){
        if(active(p)!=null)return false;
        var shell=ModEntityTypes.AEGIS.get().create(p.serverLevel());if(shell==null)return false;
        shell.bearer=p.getUUID();shell.power=strength;shell.payload=effects;shell.setPos(p.position());
        if(!p.serverLevel().addFreshEntity(shell))return false;
        p.getPersistentData().putUUID(SHELL,shell.getUUID());return true;
    }
    public boolean belongsTo(Entity e){return e!=null && e.getUUID().equals(bearer);}
    public int hits(){return hits;}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public void tick(){
        super.tick();
        if(level() instanceof ServerLevel level){
            if(!(level.getEntity(bearer) instanceof ServerPlayer p)||!p.isAlive()){discard();return;}
            setPos(p.position());
        }
    }
    boolean charge(){
        if(isRemoved() || !(level() instanceof ServerLevel level) || !(level.getEntity(bearer) instanceof ServerPlayer p))return false;
        if(triggering)return true;
        hits++;triggering=true;
        level.broadcastEntityEvent(this, HIT_FLASH);
        if(hits==5){
            var gold=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F,.86F,.52F),.85F);
            var center=getBoundingBox().getCenter();
            for(int i=0;i<24;i++){
                double y=1-(i+.5)/12, angle=i*2.399963, radius=Math.sqrt(1-y*y);
                double x=radius*Math.cos(angle), z=radius*Math.sin(angle);
                level.sendParticles(gold,center.x+x*.8,center.y+y,center.z+z*.8,0,x,y,z,.12);
            }
        }
        try{AdvancedForms.trigger(level,p,p,payload,power,false);}
        finally{triggering=false;if(hits>=5 || !p.isAlive()){p.getPersistentData().remove(SHELL);discard();}}
        return true;
    }
    public static boolean protect(LivingEntity victim,DamageSource source){
        var shield=active(victim);if(shield==null)return false;
        if(source.getDirectEntity() instanceof com.mcmagic.omnira.spell.entity.SpellEntity s &&
                s.kind()==com.mcmagic.omnira.spell.entity.SpellEntity.Kind.SPATIAL_BLADE && shield.belongsTo(source.getEntity()))return true;
        return shield.charge();
    }
    @Override public boolean hurt(DamageSource source,float amount){return amount>0 && charge();}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void incoming(LivingIncomingDamageEvent e){
        if(e.getAmount()>0 && protect(e.getEntity(),e.getSource()))e.setCanceled(true);
    }
    @SubscribeEvent public static void knockback(LivingKnockBackEvent e){if(active(e.getEntity())!=null)e.setCanceled(true);}
    @SubscribeEvent public static void attack(AttackEntityEvent e){
        var shield=active(e.getEntity());
        if(shield!=null && e.getTarget()!=shield)e.setCanceled(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
    @Override protected void addAdditionalSaveData(CompoundTag tag){
        if(bearer!=null)tag.putUUID("Owner",bearer);tag.putInt("Hits",hits);tag.putDouble("Power",power);
        SpellPayload.CODEC.encodeStart(registryAccess().createSerializationContext(NbtOps.INSTANCE),payload).result().ifPresent(t->tag.put("Spell",t));
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){
        if(tag.hasUUID("Owner"))bearer=tag.getUUID("Owner");hits=tag.getInt("Hits");power=tag.getDouble("Power");
        SpellPayload.CODEC.parse(registryAccess().createSerializationContext(NbtOps.INSTANCE),tag.get("Spell")).result().ifPresent(p->payload=p);
    }
}
