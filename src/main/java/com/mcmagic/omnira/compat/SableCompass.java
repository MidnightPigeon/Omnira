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
        var point=SubLevelTrackingPointSavedData.getOrLoad(level).take(key,false);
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
