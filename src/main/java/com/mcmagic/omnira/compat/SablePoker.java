package com.mcmagic.omnira.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.ticket.SubLevelLoadingTicketType;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public final class SablePoker {
    private static final SubLevelLoadingTicketType<BlockPos> STAND=SubLevelLoadingTicketType.create(
            net.minecraft.resources.ResourceLocation.parse("omnira:poker_stand"),BlockPos.CODEC);
    public static void bootstrap(){}
    public static boolean ticket(ServerLevel level,BlockPos pos,boolean add){
        var container=SubLevelContainer.getContainer(level);
        var plot=container.getPlot(new ChunkPos(pos));
        if(plot==null||!(plot.getSubLevel() instanceof ServerSubLevel ship)||ship.isRemoved())return false;
        if(add)container.addForceLoadTicket(ship,STAND,pos.immutable());
        else container.removeForceLoadTicket(ship,STAND,pos);
        return add;
    }
}
