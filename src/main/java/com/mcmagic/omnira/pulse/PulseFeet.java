package com.mcmagic.omnira.pulse;

import com.mcmagic.omnira.engine.SpacetimeEngineContent;
import com.mcmagic.omnira.registry.ModBlocks;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** Cache candidate blocks only. Direction, mode and power are always read live. */
@EventBusSubscriber(modid="omnira")
public final class PulseFeet {
    private static final Map<ServerLevel,PulseFeet> LEVELS=new WeakHashMap<>();
    private static final Direction[] FACES=Direction.values(), EMPTY={};
    private final Map<BlockPos,Direction[]> cells=new HashMap<>();
    private long epoch;

    static Direction[] outputs(ServerLevel level,BlockPos cell){
        var cache=LEVELS.computeIfAbsent(level,k->new PulseFeet());
        long now=level.getGameTime()/20;
        if(now!=cache.epoch){cache.cells.clear();cache.epoch=now;}
        var cached=cache.cells.get(cell);
        if(cached!=null)return cached;
        var faces=EMPTY;
        for(var face:FACES){
            var pos=cell.relative(face.getOpposite());
            if(!level.hasChunkAt(pos))continue;
            var state=level.getBlockState(pos);
            if(!state.is(ModBlocks.MANA_ENGINE.get())&&!state.is(SpacetimeEngineContent.BLOCK.get()))continue;
            faces=Arrays.copyOf(faces,faces.length+1);
            faces[faces.length-1]=face;
        }
        cache.cells.put(cell.immutable(),faces);
        return faces;
    }

    public static void placed(Level level,BlockPos pos){
        if(!(level instanceof ServerLevel server))return;
        var cache=LEVELS.get(server);
        if(cache!=null&&!cache.cells.isEmpty())for(var face:FACES)cache.cells.remove(pos.relative(face));
    }

    @SubscribeEvent public static void loaded(ChunkEvent.Load event){
        if(event.getLevel() instanceof ServerLevel level&&LEVELS.containsKey(level)){
            var cache=LEVELS.get(level);
            if(cache.cells.isEmpty())return;
            for(var section:event.getChunk().getSections())
                if(section.maybeHas(s->s.is(ModBlocks.MANA_ENGINE.get())||s.is(SpacetimeEngineContent.BLOCK.get()))){
                    cache.cells.clear();return;
                }
        }
    }
}
