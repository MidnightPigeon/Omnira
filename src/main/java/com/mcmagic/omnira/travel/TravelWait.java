package com.mcmagic.omnira.travel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

// Only entered after a paid channel. Poll on the server thread, never repeat the cast.
public final class TravelWait {
    private TravelWait() {}
    private record Pending(net.minecraft.world.level.Level level,Entity root, Supplier<Vec3> anchor, ItemStack item,
                           long start, BooleanSupplier loading, Runnable resume) {}
    private static final Map<UUID, Pending> WAITING=new HashMap<>();

    public static boolean active(ServerPlayer player) {return WAITING.containsKey(player.getUUID());}
    public static void begin(ServerPlayer player, ItemStack stack, BooleanSupplier loading, Runnable resume) {
        var root=player.getRootVehicle();
        WAITING.put(player.getUUID(),new Pending(player.level(),root,TravelFrame.anchor(root),stack,
                player.server.overworld().getGameTime(),loading,resume));
        RecallTravel.message(player,"loading");
    }
    public static void cancel(ServerPlayer player,String reason) {
        if(WAITING.remove(player.getUUID())!=null&&reason!=null)RecallTravel.message(player,reason);
    }
    static void clear(){WAITING.clear();}
    public static void tick(ServerPlayer player) {
        if(WAITING.isEmpty())return;
        var wait=WAITING.get(player.getUUID());
        if(wait==null)return;
        var origin=wait.anchor.get();
        if(player.getRootVehicle()!=wait.root){cancel(player,"mount");return;}
        if(player.level()!=wait.level||!player.isAlive()||player.isSpectator()||player.isSleeping()
                ||origin==null||wait.root.position().distanceToSqr(origin)>.0001){
            cancel(player,"moved");return;
        }
        if(player.getMainHandItem()!=wait.item&&player.getOffhandItem()!=wait.item){
            cancel(player,"switched");return;
        }
        long elapsed=player.server.overworld().getGameTime()-wait.start;
        if(elapsed%5!=0)return;
        if(!wait.loading.getAsBoolean()){
            cancel(player,null);
            wait.resume.run();
        }else if(elapsed>=600)cancel(player,"timeout");
        else if(elapsed%30==0)RecallTravel.message(player,"loading");
    }
}
