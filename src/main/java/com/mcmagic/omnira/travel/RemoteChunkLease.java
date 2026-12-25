package com.mcmagic.omnira.travel;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

/** A session holds the real chunk under the endpoint, never Sable's storage grid. */
public final class RemoteChunkLease implements AutoCloseable {
    private final UUID id=UUID.randomUUID();
    private final TicketType<UUID> type;
    private ServerLevel level;
    private ChunkPos chunk;
    public RemoteChunkLease(TicketType<UUID> type){this.type=type;}
    public boolean follow(ServerLevel target,BlockPos address){
        var world=TravelFrame.world(target,address.getCenter());
        if(world==null||!target.getWorldBorder().isWithinBounds(BlockPos.containing(world)))return false;
        var next=new ChunkPos(BlockPos.containing(world));
        if(level!=target||!next.equals(chunk)){
            target.getChunkSource().addRegionTicket(type,next,2,id);
            close();
            level=target;chunk=next;
        }
        return true;
    }
    @Override public void close(){
        if(level!=null)level.getChunkSource().removeRegionTicket(type,chunk,2,id);
        level=null;chunk=null;
    }
}
