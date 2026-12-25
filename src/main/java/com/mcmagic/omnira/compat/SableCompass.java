package com.mcmagic.omnira.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.mixinterface.respawn_point.ServerPlayerRespawnExtension;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

/** Read Sable's own persistent respawn tracker without taking ownership of it. */
public final class SableCompass {
    public static void trackMark(ServerLevel level,UUID id,BlockPos pos){
        var data=SubLevelTrackingPointSavedData.getOrLoad(level);
        if(pos==null||!plot(level,pos)){
            if(data.getTrackingPoint(id)!=null)data.removeTrackingPoint(id);
            return;
        }
        var plot=SubLevelContainer.getContainer(level).getPlot(new net.minecraft.world.level.ChunkPos(pos));
        if(plot==null||!(plot.getSubLevel() instanceof dev.ryanhcode.sable.sublevel.ServerSubLevel ship))return;
        var key=data.generateTrackingPoint(pos.getCenter(),ship);
        data.setTrackingPoint(id,data.getTrackingPoint(key));
        data.removeTrackingPoint(key);
    }
    // Warm the real holding chunk, never a chunk in the sublevel storage grid.
    public static void prepare(ServerLevel level,UUID key,boolean finish){
        var container=SubLevelContainer.getContainer(level);
        var data=SubLevelTrackingPointSavedData.getOrLoad(level);
        var point=data.getTrackingPoint(key);
        if(container==null||point==null||!point.inSubLevel()||point.subLevelID()==null)return;
        var pointer=point.lastSavedSubLevelPointer();
        var map=container.getHoldingChunkMap();
        if(pointer!=null&&container.getSubLevel(point.subLevelID())==null){
            var chunk=pointer.chunkPos();
            level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL,chunk,2,chunk.getMiddleBlockPosition(0));
            if(map.getHoldingSubLevel(point.subLevelID())==null){
                // take(false) reads the whole saved structure when it is not resident.
                // Let the holding chunk ticket warm it first; force recovery only at arrival.
                if(finish)map.snatchAndLoad(pointer,point.subLevelID());
                return;
            }
        }
        if(!finish){
            var target=data.take(key,false);
            if(target==null)return;
            var vec=target.position();
            var real=BlockPos.containing(vec.x(),vec.y(),vec.z());
            if(!plot(level,real)){
                var chunk=new net.minecraft.world.level.ChunkPos(real);
                level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL,chunk,2,real);
                if(level.hasChunkAt(real)&&map.getHoldingSubLevel(point.subLevelID())!=null)
                    map.updateChunkStatus(chunk,true);
            }
        }
    }
    public static boolean hasTracker(ServerLevel level,UUID key){
        return SubLevelTrackingPointSavedData.getOrLoad(level).getTrackingPoint(key)!=null;
    }
    // A missing tracker is a broken binding, not a pending chunk.
    public static boolean loading(ServerLevel level,UUID key){
        var tracked=SubLevelTrackingPointSavedData.getOrLoad(level).getTrackingPoint(key);
        if(tracked==null||!tracked.inSubLevel()||tracked.subLevelID()==null)return false;
        var container=SubLevelContainer.getContainer(level);
        if(container==null)return true;
        var ship=container.getSubLevel(tracked.subLevelID());
        if(ship==null||ship.isRemoved()){
            prepare(level,key,false);
            return true;
        }
        var point=SubLevelTrackingPointSavedData.getOrLoad(level).take(key,false);
        if(point==null)return true;
        var v=point.position();
        var real=BlockPos.containing(v.x(),v.y(),v.z());
        if(plot(level,real)||!level.getWorldBorder().isWithinBounds(real)||level.hasChunkAt(real))return false;
        prepare(level,key,false);
        return true;
    }
    public static UUID tracker(ServerPlayer player){
        return player instanceof ServerPlayerRespawnExtension ext ? ext.sable$getRespawnPoint() : null;
    }
    public static boolean plot(net.minecraft.world.level.Level level,BlockPos pos){
        var container=SubLevelContainer.getContainer(level);
        return container!=null&&container.inBounds(pos);
    }
    public static boolean samePlot(net.minecraft.world.level.Level level,BlockPos base,BlockPos candidate){
        var c=SubLevelContainer.getContainer(level);
        var plot=c.getPlot(new net.minecraft.world.level.ChunkPos(base));
        return plot!=null&&c.inBounds(candidate)&&plot==c.getPlot(new net.minecraft.world.level.ChunkPos(candidate));
    }
    public static Vec3 world(net.minecraft.world.level.Level level,Vec3 point){
        var pos=BlockPos.containing(point);
        if(!plot(level,pos))return point;
        var plot=SubLevelContainer.getContainer(level).getPlot(new net.minecraft.world.level.ChunkPos(pos));
        if(plot==null||plot.getSubLevel()==null||plot.getSubLevel().isRemoved())return null;
        return plot.getSubLevel().logicalPose().transformPosition(point);
    }
    public static Vec3 resolve(ServerLevel level,UUID key,ServerPlayer player,boolean preparing){
        prepare(level,key,!preparing);
        var data=SubLevelTrackingPointSavedData.getOrLoad(level);
        var tracked=data.getTrackingPoint(key);
        if(tracked!=null&&tracked.inSubLevel()){
            // prepare already requested the real holding chunk. Never read it again
            // for a preview or try to use a stale placeholder as a landing site.
            var active=SubLevelContainer.getContainer(level);
            if(preparing||active==null||tracked.subLevelID()==null||active.getSubLevel(tracked.subLevelID())==null)return null;
        }
        var point=data.take(key,false);
        if(point==null)return null;
        var v=point.position();
        var result=new Vec3(v.x(),v.y(),v.z());
        if(plot(level,BlockPos.containing(result)))return null;
        if(preparing)return result;
        if(point.subLevelId()!=null){
            var container=SubLevelContainer.getContainer(level);
            var ship=container==null?null:container.getSubLevel(point.subLevelId());
            if(ship==null||ship.isRemoved())return null;
            var local=ship.logicalPose().transformPositionInverse(result);
            return com.mcmagic.omnira.travel.RecallTravel.findLanding(level,player,BlockPos.containing(local),0);
        }
        return result;
    }
}
