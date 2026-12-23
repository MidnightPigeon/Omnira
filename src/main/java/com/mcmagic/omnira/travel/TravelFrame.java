package com.mcmagic.omnira.travel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import java.util.function.Supplier;

/** Keep block lookups in their owning plot. Only entity positions use its current pose. */
public final class TravelFrame {
    private static boolean enabled(){return net.neoforged.fml.ModList.get().isLoaded("sable");}
    public static boolean plot(Level level,BlockPos pos){
        return enabled()&&com.mcmagic.omnira.compat.SableCompass.plot(level,pos);
    }
    public static Vec3 world(Level level,Vec3 point){
        return enabled()?com.mcmagic.omnira.compat.SableCompass.world(level,point):point;
    }
    public static boolean near(Entity player,BlockPos pos){
        var center=world(player.level(),pos.getCenter());
        return center!=null&&player.distanceToSqr(center)<=64;
    }
    static void detach(Entity root){
        if(enabled())com.mcmagic.omnira.compat.SableSwordFocus.detach(root);
    }
    static Supplier<Vec3> anchor(Entity root){
        if(enabled()){
            var moving=com.mcmagic.omnira.compat.SableSwordFocus.recallOrigin(root);
            if(moving!=null)return moving;
        }
        Vec3 origin=root.position();
        return ()->origin;
    }
}
