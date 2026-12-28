package com.mcmagic.omnira.travel;

import com.mcmagic.omnira.item.RecallCrystalItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public final class PlayerRecall {
    private PlayerRecall(){}
    private record Snapshot(int tick,List<WaymarkDirectory.Entry> rows){}
    private static final Map<net.minecraft.server.MinecraftServer,Snapshot> CACHE=new WeakHashMap<>();
    // Only open menus request snapshots. Never retain player or level objects here.
    public static List<WaymarkDirectory.Entry> shared(ServerPlayer viewer){
        var server=viewer.server;
        int tick=server.getTickCount();
        var snapshot=CACHE.get(server);
        if(snapshot==null||snapshot.tick()!=tick){
            var rows=collect(viewer);
            snapshot=new Snapshot(tick,snapshot!=null&&snapshot.rows().equals(rows)?snapshot.rows():rows);
            CACHE.put(server,snapshot);
        }
        return snapshot.rows();
    }
    public static boolean visible(ServerPlayer viewer,ServerPlayer target){
        return target!=null && !target.getUUID().equals(viewer.getUUID()) && available(target);
    }
    private static boolean available(ServerPlayer target){
        return target.isAlive()
                && !target.isRemoved() && !target.isSpectator() && !target.hasDisconnected()
                && target.isHolding(stack->stack.getItem() instanceof RecallCrystalItem);
    }
    public static List<WaymarkDirectory.Entry> list(ServerPlayer viewer){
        return shared(viewer).stream().filter(e->!e.id().equals(viewer.getUUID())).limit(1024).toList();
    }
    private static List<WaymarkDirectory.Entry> collect(ServerPlayer viewer){
        var rows=new ArrayList<WaymarkDirectory.Entry>();
        for(var level:viewer.server.getAllLevels())for(var target:level.players()){
            if(!available(target))continue;
            rows.add(new WaymarkDirectory.Entry(target.getUUID(),level.dimension().location(),BlockPos.ZERO,target.getGameProfile().getName()));
            if(rows.size()==1025)return List.copyOf(rows);
        }
        return List.copyOf(rows);
    }
}
