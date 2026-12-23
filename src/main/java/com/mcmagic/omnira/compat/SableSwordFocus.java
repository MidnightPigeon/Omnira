package com.mcmagic.omnira.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

/** Loaded only when Sable is present; the anchor follows the structure's current pose. */
public final class SableSwordFocus {
    private SableSwordFocus() {}
    public static Supplier<Vec3> capture(Player player) {
        return capture(player,true);
    }
    public static Supplier<Vec3> recallOrigin(net.minecraft.world.entity.Entity root){
        var ship=((EntityMovementExtension)root).sable$getTrackingSubLevel();
        var container=SubLevelContainer.getContainer(root.level());
        if(ship==null&&container!=null){
            for(var candidate:container.getAllSubLevels()){
                if(!candidate.isRemoved()&&candidate.boundingBox().toMojang().inflate(.25).intersects(root.getBoundingBox())){
                    ship=candidate;break;
                }
            }
        }
        if(ship==null)return null;
        var source=ship;
        // The physics pose and player movement packet may refer to different ticks.
        return ()->!source.isRemoved()&&(((EntityMovementExtension)root).sable$getTrackingSubLevel()==source
                ||source.boundingBox().toMojang().inflate(.5).intersects(root.getBoundingBox()))?root.position():null;
    }
    public static void detach(net.minecraft.world.entity.Entity root){
        root.getSelfAndPassengers().forEach(entity->{
            var movement=(EntityMovementExtension)entity;
            if(movement.sable$getTrackingSubLevel()!=null)movement.sable$setTrackingSubLevel(null);
            movement.sable$setLastTrackingSubLevelID(null);
        });
    }
    public static Supplier<Vec3> captureTracked(net.minecraft.world.entity.Entity player){
        return capture(player,false);
    }
    private static Supplier<Vec3> capture(net.minecraft.world.entity.Entity player,boolean nearby){
        var container=SubLevelContainer.getContainer(player.level());
        if(container==null)return null;
        var ship=((EntityMovementExtension)player).sable$getTrackingSubLevel();
        if(ship==null&&nearby) {
            for(var candidate:container.getAllSubLevels()) {
                if(candidate.boundingBox().toMojang().intersects(player.getBoundingBox())) {ship=candidate;break;}
            }
        }
        if(ship==null)return null;
        var captured=ship;
        Vec3 local=captured.logicalPose().transformPositionInverse(player.position());
        return ()->captured.isRemoved()?null:captured.logicalPose().transformPosition(local);
    }
}
