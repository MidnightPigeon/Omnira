package com.mcmagic.omnira.item.staff;

import com.mcmagic.omnira.item.staff.StaffSocket.Core;
import com.mcmagic.omnira.network.BladeFrame;
import com.mcmagic.omnira.spacetime.TimeWarpEffects;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;

@EventBusSubscriber(modid="omnira")
public final class BladeWave {
    private static final Map<ServerLevel,List<BladeWave>> ACTIVE=new IdentityHashMap<>();
    private static final Set<ServerPlayer> SWINGS=Collections.newSetFromMap(new IdentityHashMap<>());
    private final UUID id=UUID.randomUUID();
    private final ServerPlayer owner;
    private final ServerLevel level;
    private final Core core;
    private final BladeImpact impact;
    private final Vec3 origin,aim,side;
    private final double range;
    private final Set<UUID> struck=new HashSet<>();
    private final LivingEntity lock;
    private int age,lanes=7;
    private Vec3 cross;

    private BladeWave(ServerPlayer p,Core core){
        owner=p;level=p.serverLevel();this.core=core;
        var staff=p.getMainHandItem();
        range=StaffAssembly.statsFor(staff).rangeMultiplier()>1?32:16;
        impact=new BladeImpact(p,staff.copy(),core);
        side=Vec3.directionFromRotation(0,p.getYRot()+90);
        aim=core==Core.EARTH?Vec3.directionFromRotation(0,p.getYRot()):p.getLookAngle();
        origin=core==Core.EARTH?p.position():p.getEyePosition();
        lock=core==Core.LIGHT||core==Core.DARK?ray(range*2,true).stream().findFirst().orElse(null):null;
    }
    public static boolean launch(ServerPlayer p){
        var core=StaffSocket.core(p.getMainHandItem());
        if(core==null || !p.isAlive() || p.isSpectator() || p.containerMenu!=p.inventoryMenu
                || SWINGS.contains(p) || p.getAttackStrengthScale(.5F)<1)return false;
        var wave=new BladeWave(p,core);
        if((core==Core.LIGHT||core==Core.DARK)&&wave.lock==null)return false;
        SWINGS.add(p);
        if(core==Core.AIR){
            wave.frame(wave.origin,wave.aim,(float)wave.range,0);
            wave.ray(wave.range,false).forEach(wave.impact::hit);
        }else if(core==Core.DARK){
            wave.frame(wave.origin,wave.lock.getBoundingBox().getCenter().subtract(wave.origin),1,0);
            wave.impact.hit(wave.lock);
        }else ACTIVE.computeIfAbsent(p.serverLevel(),k->new ArrayList<>()).add(wave);
        return true;
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel level))return;
        // Let a normal melee attack from the same click use the original attack strength.
        SWINGS.removeIf(p->{if(p.level()!=level&&!p.isRemoved())return false;p.resetAttackStrengthTicker();return true;});
        var waves=ACTIVE.get(level);
        if(waves!=null){
            waves.removeIf(w->!w.owner.isAlive()||w.owner.isRemoved()||w.owner.level()!=level||w.step());
            if(waves.isEmpty())ACTIVE.remove(level);
        }
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        ACTIVE.remove(e.getLevel());SWINGS.removeIf(p->p.level()==e.getLevel());
    }
    private void frame(Vec3 pos,Vec3 axis,float size,int flags){
        PacketDistributor.sendToPlayersNear(level,null,pos.x,pos.y,pos.z,80,new BladeFrame(id,core,pos,axis,size,flags));
    }
    private boolean valid(LivingEntity t){
        return t!=owner && t.isAlive() && !t.isSpectator() && t.isPickable()
                && (!(t instanceof net.minecraft.world.entity.player.Player other)||owner.canHarmPlayer(other));
    }
    private List<LivingEntity> targets(AABB box){
        return level.getEntitiesOfClass(LivingEntity.class,box,this::valid);
    }
    private BlockHitResult block(Vec3 a,Vec3 b){
        return level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
    }
    private List<LivingEntity> ray(double distance,boolean stop){
        var end=origin.add(aim.scale(distance));
        var limit=stop?block(origin,end).getLocation():end;
        var hits=new ArrayList<LivingEntity>();
        for(var t:targets(new AABB(origin,limit).inflate(.01))){
            var box=t.getBoundingBox();
            if(box.contains(origin)||box.clip(origin,limit).isPresent())hits.add(t);
        }
        hits.sort(Comparator.comparingDouble(t->t.getBoundingBox().contains(origin)?0:
                t.getBoundingBox().clip(origin,limit).orElse(limit).distanceToSqr(origin)));
        return hits;
    }
    private void once(LivingEntity t){if(struck.add(t.getUUID()))impact.hit(t);}
    private boolean step(){
        age++;
        if(core==Core.LIGHT)return light();
        double speed=core==Core.EARTH||core==Core.TIME?.1:.2;
        double d=age*speed,f=d/range;
        var pos=origin.add(aim.scale(d));
        double size=1+2*f;
        switch(core){
            case EARTH -> {
                targets(new AABB(pos.add(-.45,0,-.45),pos.add(.45,size,.45))).forEach(this::once);
                if(age%4==1||d>=range)frame(pos,aim,(float)size,0);
            }
            case WATER -> {
                double width=size/3;
                for(int i=0;i<3;i++){
                    if((lanes&(1<<i))==0)continue;
                    var center=pos.add(side.scale((i-1)*width));
                    var box=AABB.ofSize(center,Math.abs(side.x)*width+.16,.5,Math.abs(side.z)*width+.16);
                    var list=targets(box);
                    if(level.getBlockCollisions(owner,box).iterator().hasNext())lanes&=~(1<<i);
                    else if(!list.isEmpty()){
                        list.sort(Comparator.comparingDouble(t->t.distanceToSqr(origin)));
                        once(list.getFirst());lanes&=~(1<<i);
                    }
                }
                frame(pos,side,(float)size,lanes);
                if(lanes==0)return true;
            }
            case FIRE,SPACE -> {
                var up=aim.cross(side).normalize();
                frame(pos,aim,1,0);
                for(int i=-3;i<=3;i++){
                    var center=pos.add(side.scale(i*.43)).subtract(aim.scale(i*i*.055));
                    var half=core==Core.FIRE?1.5:.35;
                    var box=new AABB(center.add(up.scale(half-.2)),center.subtract(up.scale(half-.2))).inflate(.22);
                    for(var t:targets(box)){
                        if(core==Core.SPACE)once(t);
                        else{
                            var bounds=t.getBoundingBox();
                            var at=new Vec3(Math.clamp(center.x,bounds.minX,bounds.maxX),Math.clamp(center.y,bounds.minY,bounds.maxY),Math.clamp(center.z,bounds.minZ,bounds.maxZ));
                            frame(at,aim,1.5f,1);
                            for(var victim:targets(AABB.ofSize(at,3,3,3)))
                                if(victim.getBoundingBox().distanceToSqr(at)<=2.25)once(victim);
                            return true;
                        }
                    }
                }
            }
            case TIME -> {
                double r=1+4*f;
                frame(pos,aim,(float)r,0);
                for(var entity:level.getEntities(owner,AABB.ofSize(pos,r*2,r*2,r*2),e->e.isAlive()&&!e.isSpectator())){
                    if(entity.getBoundingBox().distanceToSqr(pos)>r*r)continue;
                    TimeWarpEffects.saturate(entity,level.getGameTime());
                    if(age%20==0 && entity instanceof LivingEntity t&&valid(t))impact.hit(t);
                }
            }
            case OMNI -> {
                var start=pos.subtract(aim.scale(speed));
                var b=block(start,pos);
                var end=b.getLocation();
                var t=targets(new AABB(start,end).inflate(.13)).stream().filter(v->{
                    var box=v.getBoundingBox().inflate(.1);
                    return box.contains(start)||box.clip(start,end).isPresent();
                }).min(Comparator.comparingDouble(v->v.getBoundingBox().distanceToSqr(start)));
                frame(pos,aim,1,impact.active?1:0);
                if(t.isPresent()){impact.hit(t.get());return true;}
                if(b.getType()!=HitResult.Type.MISS){impact.seedBlock(b.getBlockPos());return true;}
            }
            default -> throw new IllegalStateException();
        }
        return d>=range;
    }
    private boolean light(){
        if(age<10)return false;
        if(age==10){
            if(!lock.isAlive()||lock.level()!=level)return true;
            cross=new Vec3(lock.getX(),lock.getBoundingBox().maxY+2,lock.getZ());
        }
        if(age<20){frame(cross,side,1,0);return false;}
        for(int i=0;i<5;i++){
            var next=cross.add(0,-.2,0);
            var box=AABB.ofSize(next.add(0,.1,0),.45,.25,.45);
            if(level.getBlockCollisions(owner,box).iterator().hasNext()||!targets(box).isEmpty()){
                targets(AABB.ofSize(cross,3,.5,3)).forEach(this::once);
                frame(cross,side,1,1);return true;
            }
            cross=next;
        }
        frame(cross,side,1,0);
        return age>=20+range*2||cross.y<level.getMinBuildHeight();
    }
}
