package com.mcmagic.omnira.space;

import com.mcmagic.omnira.util.GameTimeCooldown;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** Bounded searches never dig an arrival chamber or move entities into solid/liquid terrain. */
public final class FoldGateTransit {
    private FoldGateTransit(){}
    public static float unstableDamage(float maximumHealth,double roll){return (float)Math.ceil(maximumHealth*(.2+Math.clamp(roll,0,1)*.3));}
    public static Vec3 landing(ServerLevel level,Entity root,BlockPos origin,int horizontal,int vertical){
        for(int r=0;r<=horizontal;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            for(int dy=0;dy<=vertical*2;dy++){
                int y=origin.getY()+(dy%2==0?dy/2:-(dy+1)/2);var p=new BlockPos(origin.getX()+dx,y,origin.getZ()+dz);
                if(y<=level.getMinBuildHeight()||y+root.getBbHeight()>=level.getMaxBuildHeight())continue;
                level.getChunkAt(p);
                if(!level.getBlockState(p.below()).isFaceSturdy(level,p.below(),Direction.UP))continue;
                var point=com.mcmagic.omnira.travel.TravelFrame.world(level,Vec3.atBottomCenterOf(p));
                if(point==null||!level.getWorldBorder().isWithinBounds(BlockPos.containing(point)))continue;
                boolean safe=true;
                for(var member:root.getSelfAndPassengers().toList()){
                    var box=member.getBoundingBox().move(point.subtract(root.position()));
                    for(int x=net.minecraft.util.Mth.floor(box.minX)>>4;x<=net.minecraft.util.Mth.floor(box.maxX)>>4;x++)
                        for(int z=net.minecraft.util.Mth.floor(box.minZ)>>4;z<=net.minecraft.util.Mth.floor(box.maxZ)>>4;z++)level.getChunk(x,z);
                    if(box.minY<level.getMinBuildHeight()||box.maxY>=level.getMaxBuildHeight()||!level.getWorldBorder().isWithinBounds(box)||!level.noCollision(box)||level.containsAnyLiquid(box)){safe=false;break;}
                }
                if(safe)return point;
            }
        }
        return null;
    }
    private static boolean notifyRiders(Entity root,String reason){
        root.getSelfAndPassengers().forEach(member->{
            if(member instanceof ServerPlayer player)com.mcmagic.omnira.travel.RecallTravel.message(player,reason);
        });
        return false;
    }
    public static boolean transfer(FoldGateBlockEntity gate,Entity root,boolean stable){
        if(!(gate.getLevel() instanceof ServerLevel source))return false;
        ServerLevel destination;Vec3 arrival=null;float yaw=root.getYRot();
        if(stable){
            if(gate.peer==null)return false;
            gate.preparePeer(true);
            var other=FoldGateBlockEntity.resolve(source.getServer(),gate.peer);
            if(other==null){
                var level=source.getServer().getLevel(gate.peer.dimension());
                if(level==null)return notifyRiders(root,"dimension");
                if(gate.peerIdentity!=null&&com.mcmagic.omnira.travel.TravelFrame.loading(level,gate.peerIdentity))
                    return notifyRiders(root,"gate_loading");
                return notifyRiders(root,"gate");
            }
            other.followPeer();
            if(!FoldGateBlock.stable(other.getBlockState())||!other.identity.equals(gate.peerIdentity)||!gate.identity.equals(other.peerIdentity)
                    ||other.peer==null||!other.peer.equals(GlobalPos.of(source.dimension(),gate.getBlockPos()))){gate.unlink();return notifyRiders(root,"gate");}
            destination=(ServerLevel)other.getLevel();var direction=other.getBlockState().getValue(FoldGateBlock.FACING);
            for(var side:new Direction[]{direction,direction.getOpposite()}){
                arrival=landing(destination,root,other.getBlockPos().relative(side,2),1,2);if(arrival!=null)break;
            }
            yaw=direction.toYRot();
        }else{
            var worlds=new java.util.ArrayList<ServerLevel>();source.getServer().getAllLevels().forEach(worlds::add);
            destination=worlds.get(source.random.nextInt(worlds.size()));
            double scale=source.dimensionType().coordinateScale()/destination.dimensionType().coordinateScale();
            var center=com.mcmagic.omnira.travel.TravelFrame.world(source,gate.getBlockPos().getCenter());
            if(center==null)return false;
            double mappedX=Math.floor(center.x)*scale,mappedZ=Math.floor(center.z)*scale;
            for(int attempt=0;attempt<16&&arrival==null;attempt++){
                double angle=source.random.nextDouble()*Math.PI*2,distance=128+source.random.nextDouble()*384;
                int x=net.minecraft.util.Mth.floor(mappedX+Math.cos(angle)*distance),z=net.minecraft.util.Mth.floor(mappedZ+Math.sin(angle)*distance);
                var origin=new BlockPos(x,Math.clamp(net.minecraft.util.Mth.floor(center.y),destination.getMinBuildHeight()+1,destination.getMaxBuildHeight()-3),z);
                arrival=landing(destination,root,origin,0,destination.getHeight());
            }
            if(arrival==null)return notifyRiders(root,"exit");
            for(var member:root.getSelfAndPassengers().toList())if(member instanceof ServerPlayer p&&!p.isCreative()&&!p.isSpectator()){
                float damage=unstableDamage(p.getMaxHealth(),source.random.nextDouble());
                com.mcmagic.omnira.combat.OmniraDamage.trueDamage(p,damage,p.damageSources().genericKill());
                if(!p.isAlive())return false;
            }
        }
        if(arrival==null)return notifyRiders(root,"exit");
        long now=source.getServer().overworld().getGameTime();
        root.getSelfAndPassengers().forEach(e->GameTimeCooldown.start(e, "OmniraFoldGateCooldown", now, 60));
        var arrived=com.mcmagic.omnira.space.anchor.StabilityField.portalTravel(root,new DimensionTransition(destination,arrival,Vec3.ZERO,yaw,root.getXRot(),
                DimensionTransition.PLACE_PORTAL_TICKET.then(e->e.fallDistance=0)));
        if(arrived==null)return notifyRiders(root,"rejected");
        return true;
    }
}
