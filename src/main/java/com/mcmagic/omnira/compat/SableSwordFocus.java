package com.mcmagic.omnira.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

/** Loaded only when Sable is present; the anchor follows the structure's current pose. */
public final class SableSwordFocus {
    private SableSwordFocus() {}
    public static Supplier<Vec3> recallOrigin(net.minecraft.world.entity.Entity root){
        var ship=((EntityMovementExtension)root).sable$getTrackingSubLevel();
        var container=SubLevelContainer.getContainer(root.level());
        if(ship==null&&container!=null){
            for(var candidate:container.queryIntersecting(new dev.ryanhcode.sable.companion.math.BoundingBox3d(root.getBoundingBox().inflate(.25)))){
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
            var contact=movement.sable$getCollisionInfo();
            if(contact!=null){
                contact.preTrackingSubLevel=null;
                contact.trackingSubLevel=null;
                contact.inheritedMotion=Vec3.ZERO;
                contact.preDeltaMovement=Vec3.ZERO;
                contact.motion=Vec3.ZERO;
            }
            entity.setDeltaMovement(Vec3.ZERO);
            entity.fallDistance=0;
            entity.hasImpulse=true;
            if(entity instanceof net.minecraft.server.level.ServerPlayer player)
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,new com.mcmagic.omnira.network.ArrivalReset());
        });
    }
    // Transport the previous position by the change of pose, never by the absolute plot offset.
    public static java.util.function.Predicate<net.minecraft.world.entity.Entity> flight(Player player){
        var ship=((EntityMovementExtension)player).sable$getTrackingSubLevel();
        if(ship==null)return null;
        var previous=new dev.ryanhcode.sable.companion.math.Pose3d(ship.logicalPose());
        return projectile->{
            if(ship.isRemoved())return false;
            var local=previous.transformPositionInverse(projectile.position());
            var bounds=ship.getPlot().getBoundingBox();
            if(local.x<bounds.minX()-1 || local.x>bounds.maxX()+2 || local.z<bounds.minZ()-1
                    || local.z>bounds.maxZ()+2 || local.y<bounds.minY()-1 || local.y>bounds.maxY()+4)return false;
            var pose=ship.logicalPose();
            projectile.setPos(pose.transformPosition(local));
            projectile.setDeltaMovement(pose.transformNormal(previous.transformNormalInverse(projectile.getDeltaMovement())));
            previous.set(pose);
            return true;
        };
    }
    public static Supplier<Vec3> capture(Player player){
        var container=SubLevelContainer.getContainer(player.level());
        if(container==null)return null;
        var ship=((EntityMovementExtension)player).sable$getTrackingSubLevel();
        if(ship==null) {
            var bounds=new dev.ryanhcode.sable.companion.math.BoundingBox3d(player.getBoundingBox());
            for(var candidate:container.queryIntersecting(bounds)) {
                if(!candidate.isRemoved()&&candidate.boundingBox().toMojang().intersects(player.getBoundingBox())) {ship=candidate;break;}
            }
        }
        if(ship==null)return null;
        var captured=ship;
        Vec3 local=captured.logicalPose().transformPositionInverse(player.position());
        return ()->captured.isRemoved()?null:captured.logicalPose().transformPosition(local);
    }
}
