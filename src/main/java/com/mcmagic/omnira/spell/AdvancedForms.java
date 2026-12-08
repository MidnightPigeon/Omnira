package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import com.mcmagic.omnira.network.FormVisual;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

import java.util.*;

@net.neoforged.fml.common.EventBusSubscriber(modid="omnira")
public final class AdvancedForms {
    private record Sanctuary(ServerLevel level,Vec3 center){}
    private static final Map<ServerPlayer,Sanctuary> SANCTUARIES=new WeakHashMap<>();
    private static final Map<ServerPlayer,Set<Etching>> ETCHINGS=new WeakHashMap<>();
    public static void endOwnedEffects(ServerPlayer player){
        clearSanctuary(player);
        var effects=ETCHINGS.remove(player);
        if(effects!=null)for(var effect:effects)effect.finish();
    }
    private static void clearSanctuary(ServerPlayer p){
        var field=SANCTUARIES.remove(p);
        if(field!=null)net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(field.level,null,
                field.center.x,field.center.y,field.center.z,128,
                new FormVisual(FormVisual.Kind.CLEAR,p.getId(),field.center,0,0,0));
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p)endOwnedEffects(p);
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void changeLevel(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){
        if(event.getEntity() instanceof ServerPlayer p)endOwnedEffects(p);
    }
    private static final Map<Entity,Lock> LOCKS=new WeakHashMap<>();
    @net.neoforged.bus.api.SubscribeEvent
    public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        SANCTUARIES.clear();ETCHINGS.clear();LOCKS.clear();
    }
    private static final ResourceLocation SUSPENSION=ResourceLocation.parse("omnira:etching_suspension");
    public static boolean suspended(LivingEntity e){
        var gravity=e.getAttribute(Attributes.GRAVITY);
        return gravity!=null && gravity.hasModifier(SUSPENSION);
    }
    private static void release(Entity e,UUID source){
        var lock=LOCKS.get(e);
        if(lock==null || !lock.sources.remove(source) || !lock.sources.isEmpty())return;
        if(e instanceof LivingEntity living){
            var gravity=living.getAttribute(Attributes.GRAVITY);
            if(gravity!=null)gravity.removeModifier(SUSPENSION);
        }
        e.fallDistance=0;
        LOCKS.remove(e);
    }
    private record Lock(Vec3 point,Set<UUID> sources){}
    private static boolean here(ServerLevel level,ServerPlayer p){return p.isAlive() && !p.isRemoved() && p.level()==level;}
    public static boolean cast(ServerPlayer p,SpellPattern.Mode mode,SpellPayload payload,double power,SpellCasting.Modifiers mods){
        var level=p.serverLevel();Vec3 center=p.position();
        switch(mode){
            case CONVERGENCE -> {
                var hit=SpellCasting.target(p,SpellTargetingRule.TARGET_MAX_RANGE*(1+mods.selectionBonus())*(mods.range()>1?2:1),true);
                if(!(hit instanceof EntityHitResult contact) || SpellCasting.livingTarget(contact.getEntity())==null)return false;
                var target=contact.getEntity();var box=target.getBoundingBox();var point=box.getCenter();
                FormVisual.send(p,FormVisual.Kind.WEDGES,point,box.getXsize(),box.getZsize());
                var starts=new ArrayList<Vec3>();
                for(int i=0;i<3;i++){
                    double angle=i*2*Math.PI/3+p.getYRot()*Math.PI/180;var dir=new Vec3(Math.cos(angle),0,Math.sin(angle));
                    double distance=1+Math.min(box.getXsize()*.5/Math.max(.00001,Math.abs(dir.x)),box.getZsize()*.5/Math.max(.00001,Math.abs(dir.z)));
                    var start=point.add(dir.scale(distance));starts.add(start);
                }
                SpellMoments.after(level,5,()->{
                    if(here(level,p))resolveWedges(level,p,starts,point,target,payload,power);
                });
            }
            case AEGIS -> {return Aegis.open(p,payload,power);}
            case SANCTUARY -> {
                clearSanctuary(p);
                var field=new Sanctuary(level,center);SANCTUARIES.put(p,field);
                for(int tick=0;tick<=300;tick+=60){
                    int t=tick;Runnable pulse=()->{
                        if(field!=SANCTUARIES.get(p))return;
                        if(!here(level,p)){clearSanctuary(p);return;}
                        sanctuary(level,p,field,payload,power,t==300);
                        if(t==300 && !payload.keywords().contains("modifier_reprise"))SANCTUARIES.remove(p);
                    };if(tick==0)pulse.run();else SpellMoments.after(level,tick,pulse);
                }
            }
            case ETCHING -> new Etching(level,p,payload,power).start();
            default -> {return false;}
        }
        return true;
    }
    private record Contact(Entity entity,Vec3 point){}
    private static Optional<Vec3> intersect(AABB box,Vec3 start,Vec3 end){
        return box.inflate(1.e-7).contains(start)?Optional.of(start):box.clip(start,end);
    }
    private static void resolveWedges(ServerLevel level,ServerPlayer caster,List<Vec3> starts,Vec3 center,Entity selected,
                                      SpellPayload payload,double power){
        var counts=new LinkedHashMap<Entity,Integer>();
        var hitParts=new HashMap<Entity,Entity>();
        for(var start:starts){
            // Include the selected part explicitly; some multipart bosses are indexed by their parent.
            var candidates=level.getEntities((Entity)null,new AABB(start,center).inflate(.01),e->e!=selected && !(e instanceof Aegis shield && shield.belongsTo(caster)) && e.isPickable() && e.isAlive() && !e.isSpectator());
            var hits=java.util.stream.Stream.concat(java.util.stream.Stream.of(selected)
                    .filter(e->e.isAlive() && !e.isRemoved() && e.level()==level),candidates.stream());
            var hit=hits.flatMap(e->intersect(e.getBoundingBox(),start,center).stream().map(at->new Contact(e,at)))
                    .min(Comparator.comparingDouble(c->start.distanceToSqr(c.point))).orElse(null);
            if(hit==null)continue;
            var living=SpellCasting.livingTarget(hit.entity);
            Entity recipient=living!=null?living:hit.entity;
            counts.merge(recipient,1,Integer::sum);
            hitParts.putIfAbsent(recipient,hit.entity);
            if(recipient!=SpellCasting.livingTarget(selected))
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,hit.point.x,hit.point.y,hit.point.z,4,.045,.045,.045,.025);
        }
        counts.forEach((recipient,count)->{
            if(!recipient.isAlive())return;
            double strength=power*count;
            if(recipient instanceof LivingEntity)trigger(level,caster,hitParts.get(recipient),payload,strength,false);
            else if(recipient instanceof Aegis shield && payload.effects().stream().anyMatch(e->e.damagesShield(strength)))
                shield.hurt(level.damageSources().magic(),1);
        });
    }
    private static void sanctuary(ServerLevel level,ServerPlayer p,Sanctuary field,SpellPayload payload,double power,boolean last){
        Vec3 center=field.center;
        FormVisual.send(p,last && !payload.keywords().contains("modifier_reprise")?FormVisual.Kind.LAST_PULSE:FormVisual.Kind.SANCTUARY,center,0,0);
        HolyMagic.cloud(level,p,payload,power,1,center);
        var triggered=payload.keywords().contains("modifier_reprise")?new HashSet<SpellEffect>():null;
        if(triggered!=null)payload.effects().stream().filter(SpellEffect::darkness).forEach(triggered::add);
        for(var target:level.getEntitiesOfClass(LivingEntity.class,new AABB(center.add(-5,-.001,-5),center.add(5,5,5)),e->e.isAlive()&&!e.isSpectator())){
            var box=target.getBoundingBox();
            if(HolyMagic.hostile(p,target) || box.maxY<center.y || box.distanceToSqr(center)>25)continue;
            var result=ElementDelivery.deliver(p,p,target,payload,power,true);
            if(triggered!=null)triggered.addAll(result.effects());
        }
        if(triggered!=null){
            var copy=ElementDelivery.areaReplay(payload,triggered);
            SpellMoments.after(level,20,()->{
                if(!here(level,p) || field!=SANCTUARIES.get(p))return;
                SpellCue.Kind.REPRISE.at(level,center);
                sanctuary(level,p,field,copy,power,last);
                if(last)SANCTUARIES.remove(p);
            });
        }
    }
    static void trigger(ServerLevel level,ServerPlayer p,Entity target,SpellPayload payload,double power,boolean area){
        var point=target.getBoundingBox().getCenter();
        HolyMagic.cloud(level,p,payload,power,1,point);
        var triggered=ElementDelivery.deliver(p,p,target,payload,power,area);
        ElementDelivery.reprise(p,target,triggered,power,1,point,area);
    }
    private static final class Etching {
        final UUID id=UUID.randomUUID();final ServerLevel level;final ServerPlayer player;
        final SpellPayload payload;final double power;final Vec3 origin;
        final List<Line> lines=new ArrayList<>();final Set<Entity> locked=new HashSet<>();
        final Map<UUID,LivingEntity> links=new LinkedHashMap<>();final List<Vec3> nodes=new ArrayList<>();
        int age;boolean ended;
        Etching(ServerLevel l,ServerPlayer p,SpellPayload s,double power){
            level=l;player=p;payload=s;this.power=power;origin=p.getBoundingBox().getCenter();
        }
        void emit(){
            for(int i=0;i<8;i++)lines.add(new Line(origin,new Vec3(Math.cos(i*Math.PI/4),0,Math.sin(i*Math.PI/4))));
        }
        void lock(Entity e){
            if(locked.add(e)){
                var lock=LOCKS.computeIfAbsent(e,k->{
                    if(k instanceof LivingEntity living){
                        var gravity=living.getAttribute(Attributes.GRAVITY);
                        if(gravity!=null)gravity.addOrUpdateTransientModifier(new AttributeModifier(SUSPENSION,-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                    }
                    k.setDeltaMovement(Vec3.ZERO);k.fallDistance=0;k.hurtMarked=true;
                    if(k instanceof ServerPlayer p){
                        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
                        if(!p.isPassenger())p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());
                    }
                    return new Lock(k.position(),new HashSet<>());
                });
                lock.sources.add(id);
            }
        }
        void start(){ETCHINGS.computeIfAbsent(player,p->new HashSet<>()).add(this);lock(player.getRootVehicle());lock(player);emit();tick();}
        void finish(){
            if(ended)return;
            ended=true;
            var owned=ETCHINGS.get(player);
            if(owned!=null){owned.remove(this);if(owned.isEmpty())ETCHINGS.remove(player);}
            for(var e:locked)release(e,id);
        }
        void tick(){
            if(ended || !here(level,player) || age>=400){finish();return;}
            if(age==20 && payload.keywords().contains("modifier_reprise")){SpellCue.Kind.REPRISE.at(level,origin);emit();}
            for(var e:locked){
                if(e.isRemoved() || e.level()!=level)continue;
                var pos=LOCKS.get(e).point;e.setDeltaMovement(Vec3.ZERO);e.fallDistance=0;
                if(!e.isPassenger() && e.position().distanceToSqr(pos)>.000001)e.teleportTo(pos.x,pos.y,pos.z);
            }
            if(age>0 && age%40==0){
                for(var e:List.copyOf(links.values()))if(e.isAlive()&&!e.isRemoved())touch(e);
            }
            // Resolve shaft contacts first so a seeker never advances toward a newly linked target.
            for(var line:lines)if(!line.seeking)extend(line);
            for(var line:lines)if(line.seeking && line.linkAge!=age)extend(line);
            if(age%4==0){
                var path=new com.mcmagic.omnira.network.EtchingPath(id,origin,lines.stream().map(Line::path).toList(),List.copyOf(nodes));
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level,null,origin.x,origin.y,origin.z,128,path);
            }
            age++;SpellMoments.after(level,1,this::tick);
        }
        void touch(LivingEntity e){
            var point=e.getBoundingBox().getCenter();var copy=ElementDelivery.without(payload,"modifier_reprise");
            trigger(level,player,e,copy,power,true);
            if(e.isDeadOrDying())nodes.add(point);
        }
        void extend(Line l){
            if(l.seeking && (l.target==null || links.containsKey(l.target.getUUID()) || !l.target.isAlive() || l.target.level()!=level || l.target.isSpectator())){
                if(l.target==null && age<l.nextSearchAge)return;
                double remaining=(400-age)*.15;
                l.target=level.getEntitiesOfClass(LivingEntity.class,new AABB(l.pos,l.pos).inflate(remaining),
                        e->e!=player && e.isAlive() && !e.isSpectator() && !links.containsKey(e.getUUID()))
                        .stream().min(Comparator.comparingDouble(e->e.distanceToSqr(l.pos))).orElse(null);
                if(l.target==null){l.nextSearchAge=age+10;return;}
            }
            if(l.target!=null)l.dir=l.target.getBoundingBox().getCenter().subtract(l.pos).normalize();
            var end=l.pos.add(l.dir.scale(.15));
            if(!level.hasChunkAt(BlockPos.containing(end)))end=l.pos;
            var start=l.seeking?l.pos:origin;
            var tip=end;
            var contact=level.getEntitiesOfClass(LivingEntity.class,new AABB(start,tip).inflate(.075),
                    e->e!=player && e.isAlive() && !e.isSpectator() && !links.containsKey(e.getUUID()))
                    .stream().flatMap(e->intersect(e.getBoundingBox().inflate(.075),start,tip).stream().map(at->new Contact(e,at)))
                    .min(Comparator.comparingDouble(c->start.distanceToSqr(c.point))).map(c->(LivingEntity)c.entity).orElse(null);
            l.pos=end;
            if(contact!=null){l.pos=contact.getBoundingBox().getCenter();l.trail.connect(l.pos);links.put(contact.getUUID(),contact);lock(contact);touch(contact);l.seeking=true;l.linkAge=age;l.target=null;}
        }
    }
    private static final class Line {
        Vec3 pos,dir;LivingEntity target;boolean seeking;int linkAge=-1,nextSearchAge;
        final EtchingTrail trail;
        Line(Vec3 pos,Vec3 dir){this.pos=pos;this.dir=dir;trail=new EtchingTrail(pos);}
        List<Vec3> path(){
            return trail.sample(pos);
        }
    }
    private AdvancedForms(){}
}
