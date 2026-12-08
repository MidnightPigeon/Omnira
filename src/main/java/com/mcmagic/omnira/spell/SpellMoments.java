package com.mcmagic.omnira.spell;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import java.util.*;

@EventBusSubscriber(modid="omnira")
public final class SpellMoments {
    private static final Map<ServerLevel,TreeMap<Long,List<Runnable>>> JOBS=new IdentityHashMap<>();
    public static void after(ServerLevel level,int ticks,Runnable action){
        JOBS.computeIfAbsent(level,k->new TreeMap<>()).computeIfAbsent(level.getGameTime()+ticks,k->new ArrayList<>()).add(action);
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel level))return;
        var jobs=JOBS.get(level);if(jobs==null)return;
        while(!jobs.isEmpty() && jobs.firstKey()<=level.getGameTime())
            for(var action:jobs.pollFirstEntry().getValue())action.run();
        if(jobs.isEmpty())JOBS.remove(level);
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload e){JOBS.remove(e.getLevel());}
    private SpellMoments(){}
}
