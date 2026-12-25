package com.mcmagic.omnira.travel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import java.util.function.Supplier;

/** Keep block lookups in their owning plot. Only entity positions use its current pose. */
public final class TravelFrame {
    private static final boolean SABLE=net.neoforged.fml.ModList.get().isLoaded("sable");
    public static void trackMark(net.minecraft.server.level.ServerLevel level,java.util.UUID id,BlockPos pos){
        if(SABLE)com.mcmagic.omnira.compat.SableCompass.trackMark(level,id,pos);
    }
    public static void prepare(net.minecraft.server.level.ServerLevel level,java.util.UUID id,boolean finish){
        if(SABLE)com.mcmagic.omnira.compat.SableCompass.prepare(level,id,finish);
    }
    public static boolean loading(net.minecraft.server.level.ServerLevel level,java.util.UUID id){
        return SABLE&&com.mcmagic.omnira.compat.SableCompass.loading(level,id);
    }
    public static boolean plot(Level level,BlockPos pos){
        return SABLE&&com.mcmagic.omnira.compat.SableCompass.plot(level,pos);
    }
    public static Vec3 world(Level level,Vec3 point){
        return SABLE?com.mcmagic.omnira.compat.SableCompass.world(level,point):point;
    }
    public static void forget(net.minecraft.server.level.ServerLevel level,java.util.UUID id){
        if(!SABLE)return;
        com.mcmagic.omnira.item.ResonanceLinks.get(level).forget(id);
        trackMark(level,id,null);
    }
    public static boolean within(Level level,BlockPos a,BlockPos b,double range){
        if(!plot(level,a)&&!plot(level,b))return a.distSqr(b)<=range*range;
        var first=world(level,a.getCenter());var second=world(level,b.getCenter());
        return first!=null&&second!=null&&first.distanceToSqr(second)<=range*range;
    }
    public static boolean near(Entity player,BlockPos pos){
        var center=world(player.level(),pos.getCenter());
        return center!=null&&player.distanceToSqr(center)<=64;
    }
    public static void detach(Entity root){
        if(SABLE)com.mcmagic.omnira.compat.SableSwordFocus.detach(root);
    }
    static Supplier<Vec3> anchor(Entity root){
        if(SABLE){
            var moving=com.mcmagic.omnira.compat.SableSwordFocus.recallOrigin(root);
            if(moving!=null)return moving;
        }
        Vec3 origin=root.position();
        return ()->origin;
    }
}
