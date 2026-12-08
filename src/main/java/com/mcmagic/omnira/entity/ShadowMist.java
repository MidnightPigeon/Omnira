package com.mcmagic.omnira.entity;

import com.mcmagic.omnira.network.SpellCue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;

public final class ShadowMist extends Entity {
    public static final int LIFETIME=400, EXPANSION_TICKS=20;
    private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(ShadowMist.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLLAPSE_START=SynchedEntityData.defineId(ShadowMist.class,EntityDataSerializers.INT);
    public static final int COLLAPSE_TICKS=20;
    private static final EntityDataAccessor<Float> SPELL_SIZE=SynchedEntityData.defineId(ShadowMist.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SPELL_LIFE=SynchedEntityData.defineId(ShadowMist.class,EntityDataSerializers.INT);
    private java.util.UUID caster;
    private float spellDamage;
    private boolean excludeOwner;
    public void excludeOwner(boolean value){excludeOwner=value;}
    private boolean seeking,holy;
    private static final EntityDataAccessor<Boolean> ASH=SynchedEntityData.defineId(ShadowMist.class,EntityDataSerializers.BOOLEAN);
    public boolean ash(){return entityData.get(ASH);}
    private boolean corrosive,discernment;
    private float damageStep;
    private final java.util.Map<java.util.UUID,Integer> exposures=new java.util.HashMap<>();
    public void discernment(boolean value){discernment=value;}
    private java.util.UUID abyssCast;
    public void abyssCast(java.util.UUID id){abyssCast=id;}
    public java.util.UUID abyssCast(){return abyssCast;}
    public boolean spellCloud(){return entityData.get(SPELL_SIZE)>0;}
    public int lifetime(){return spellCloud()?entityData.get(SPELL_LIFE):LIFETIME;}
    public void configureSpell(Entity owner,com.mcmagic.omnira.spell.SpellEffect effect,double power,double range,boolean holy) {
        caster=owner==null?null:owner.getUUID();this.holy=holy;seeking=effect.infusion()>0;
        var kind=com.mcmagic.omnira.spell.AdvancedElement.of(effect.operation());
        entityData.set(ASH,kind==com.mcmagic.omnira.spell.AdvancedElement.ASH_CLOUD);
        corrosive=kind==com.mcmagic.omnira.spell.AdvancedElement.CORROSIVE_MIST;
        if(ash())seeking=false;
        damageStep=(float)(Math.max(0,power)*(holy?1.5:1));
        spellDamage=(float)((1+effect.enhancement())*Math.max(0,power)*(holy?1.5:1));
        entityData.set(SPELL_SIZE,(float)(3*Math.clamp(range,.1,3)));
        entityData.set(SPELL_LIFE,400*(1+effect.delay()));
        refreshDimensions();
    }
    public ShadowMist(EntityType<? extends ShadowMist> type,Level level) {super(type,level);noPhysics=true;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {builder.define(ASH,false);builder.define(AGE,0);builder.define(COLLAPSE_START,-1);builder.define(SPELL_SIZE,0F);builder.define(SPELL_LIFE,400);}
    public int age() {return entityData.get(AGE);}
    public boolean collapsing() {return entityData.get(COLLAPSE_START)>=0;}
    public boolean consumeForConversion() {
        if(spellCloud() || level().isClientSide || !isAlive() || collapsing() || age()>=LIFETIME) return false;
        entityData.set(COLLAPSE_START,age());return true;
    }
    public float diameter(float partial) {
        if(spellCloud())return entityData.get(SPELL_SIZE);
        float expansionAge=collapsing()?entityData.get(COLLAPSE_START):age()+partial;
        return 1+2*Math.min(1,expansionAge/EXPANSION_TICKS);
    }
    public float opacity(float partial) {
        if(spellCloud())return Math.clamp((lifetime()-age()-partial)/20F,0,1);
        if(collapsing()) return Math.max(0,(1-entityData.get(COLLAPSE_START)/(float)LIFETIME)
                *(1-(age()+partial-entityData.get(COLLAPSE_START))/COLLAPSE_TICKS));
        return Math.max(0,1-(age()+partial)/LIFETIME);
    }
    @Override public EntityDimensions getDimensions(Pose pose) {float d=diameter(0);return EntityDimensions.scalable(d,d*.65F);}
    @Override public void tick() {
        super.tick();
        if(!level().isClientSide) {
            entityData.set(AGE,age()+1);
            if((spellCloud()?age()>lifetime():age()>=lifetime()) || (collapsing() && age()-entityData.get(COLLAPSE_START)>=COLLAPSE_TICKS)) {discard();return;}
        }
        refreshDimensions();
        if(!level().isClientSide && spellCloud())tickSpell();
        if(!level().isClientSide && !spellCloud() && !collapsing() && age()%10==0) {
            double radius=diameter(0)/2;
            for(var entity:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox(),e->e.isAlive()&&!e.isSpectator())) {
                double dx=entity.getX()-getX(),dz=entity.getZ()-getZ();
                double reach=radius+entity.getBbWidth()/2;
                if(dx*dx+dz*dz<=reach*reach) entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS,200,0));
            }
        }
        if(level().isClientSide && random.nextFloat()<opacity(0)*.5F) {
            double radius=diameter(0)*.5;
            level().addParticle(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.025F,.015F,.035F),.8F),
                    getX()+(random.nextDouble()-.5)*radius*2,getY()+random.nextDouble()*getBbHeight(),getZ()+(random.nextDouble()-.5)*radius*2,0,.015,0);
        }
    }
    private void tickSpell() {
        var server=(net.minecraft.server.level.ServerLevel)level();
        Entity owner=caster==null?null:server.getEntity(caster);
        if(seeking && age()%5==0) {
            var center=getBoundingBox().getCenter();
            var target=server.getEntitiesOfClass(LivingEntity.class,new net.minecraft.world.phys.AABB(center,center).inflate(5),
                    e->e.isAlive() && !e.isSpectator() && (!discernment || com.mcmagic.omnira.spell.HolyMagic.hostile(owner,e)) && (!excludeOwner||!e.getUUID().equals(caster)) && e.getBoundingBox().getCenter().distanceToSqr(center)<=25)
                    .stream().filter(e->server.clip(new net.minecraft.world.level.ClipContext(center,e.getBoundingBox().getCenter(),
                            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getType()==net.minecraft.world.phys.HitResult.Type.MISS)
                    .min(java.util.Comparator.comparingDouble(e->e.distanceToSqr(this))).orElse(null);
            setDeltaMovement(target==null?net.minecraft.world.phys.Vec3.ZERO:target.getBoundingBox().getCenter().subtract(center).normalize().scale(.04));
        }
        if(seeking) {
            var end=position().add(getDeltaMovement());
            if(server.hasChunkAt(net.minecraft.core.BlockPos.containing(end))) {
                noPhysics=false;move(MoverType.SELF,getDeltaMovement());noPhysics=true;
            }
        }
        if(corrosive && !exposures.isEmpty())exposures.keySet().removeIf(id->{
            var e=server.getEntity(id);return e==null || !getBoundingBox().intersects(e.getBoundingBox())
                    || Math.hypot(e.getX()-getX(),e.getZ()-getZ())>diameter(0)/2;
        });
        if(age()%20!=0)return;
        if(ash()){
            if(owner instanceof net.minecraft.server.level.ServerPlayer p)com.mcmagic.omnira.spell.AshHarvest.breakOne(p,blockPosition());
            return;
        }
        double radius=diameter(0)/2;
        for(var target:server.getEntitiesOfClass(LivingEntity.class,getBoundingBox(),e->e.isAlive()&&!e.isSpectator()&&(!excludeOwner||!e.getUUID().equals(caster)))) {
            double dx=target.getX()-getX(),dz=target.getZ()-getZ();
            if(dx*dx+dz*dz>radius*radius || discernment && !com.mcmagic.omnira.spell.HolyMagic.hostile(owner,target))continue;
            boolean hostile=com.mcmagic.omnira.spell.HolyMagic.hostile(owner,target);
            if(holy && !hostile)com.mcmagic.omnira.spell.HolyMagic.touch(owner,target);
            float before=target.getHealth();
            boolean hurt=target.hurt(com.mcmagic.omnira.spell.SpellDamageSource.of(target,net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC,this,owner,"spell"),spellDamage+(corrosive?(exposures.merge(target.getUUID(),1,(a,b)->Math.min(4,a+b))-1)*damageStep:0));
            float actual=Math.max(0,before-target.getHealth());
            if(corrosive && actual>0)SpellCue.Kind.CORRODE.at(server,target.getBoundingBox().getCenter());
            if(holy && hostile && actual>0)target.igniteForSeconds(10);
            if(hurt && actual>0 && !(owner instanceof net.minecraft.world.entity.player.Player p && com.mcmagic.omnira.item.UnboundCoreEffects.equipped(p)) && owner instanceof LivingEntity living && living.isAlive() && target!=owner)
                living.heal(holy?(float)Math.ceil(actual*1.5):actual);
        }
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Ash",ash());tag.putBoolean("Corrosive",corrosive);tag.putBoolean("Discernment",discernment);tag.putFloat("DamageStep",damageStep);
        var counts=new CompoundTag();exposures.forEach((id,count)->counts.putInt(id.toString(),count));tag.put("Exposures",counts);
        tag.putInt("MistAge",age());tag.putInt("CollapseStart",entityData.get(COLLAPSE_START));
        tag.putFloat("SpellSize",entityData.get(SPELL_SIZE));tag.putInt("SpellLife",lifetime());
        if(caster!=null)tag.putUUID("Caster",caster);
        tag.putFloat("SpellDamage",spellDamage);tag.putBoolean("Seeking",seeking);tag.putBoolean("Holy",holy);
        tag.putBoolean("ExcludeOwner",excludeOwner);
        if(abyssCast!=null){
            tag.putUUID("AbyssCast",abyssCast);
            var hits=new net.minecraft.nbt.ListTag();
            for(var id:com.mcmagic.omnira.compat.AbyssTipEffects.mistHits(level(),abyssCast))hits.add(net.minecraft.nbt.NbtUtils.createUUID(id));
            tag.put("AbyssHits",hits);
        }
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(ASH,tag.getBoolean("Ash"));corrosive=tag.getBoolean("Corrosive");discernment=tag.getBoolean("Discernment");damageStep=tag.getFloat("DamageStep");
        var counts=tag.getCompound("Exposures");for(var id:counts.getAllKeys())exposures.put(java.util.UUID.fromString(id),Math.clamp(counts.getInt(id),1,4));
        entityData.set(SPELL_SIZE,Math.clamp(tag.getFloat("SpellSize"),0,9));
        entityData.set(SPELL_LIFE,Math.clamp(tag.getInt("SpellLife"),400,3600));
        caster=tag.hasUUID("Caster")?tag.getUUID("Caster"):null;
        spellDamage=Math.clamp(tag.getFloat("SpellDamage"),0,100000);seeking=tag.getBoolean("Seeking");holy=tag.getBoolean("Holy");
        excludeOwner=tag.getBoolean("ExcludeOwner");
        abyssCast=tag.hasUUID("AbyssCast")?tag.getUUID("AbyssCast"):null;
        if(abyssCast!=null)for(var hit:tag.getList("AbyssHits",net.minecraft.nbt.Tag.TAG_INT_ARRAY))
            com.mcmagic.omnira.compat.AbyssTipEffects.mistHits(level(),abyssCast).add(net.minecraft.nbt.NbtUtils.loadUUID(hit));
        entityData.set(AGE,Math.clamp(tag.getInt("MistAge"),0,lifetime()));
        entityData.set(COLLAPSE_START,tag.contains("CollapseStart")?Math.clamp(tag.getInt("CollapseStart"),-1,age()):-1);
    }
}
