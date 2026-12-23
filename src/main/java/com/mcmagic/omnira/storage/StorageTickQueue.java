package com.mcmagic.omnira.storage;

import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Stable phase per block, including when a machine marks itself dirty every tick. */
public final class StorageTickQueue {
    private final List<Set<BlockEntity>> phases;

    public StorageTickQueue(int period) {
        phases=java.util.stream.IntStream.range(0,period)
                .<Set<BlockEntity>>mapToObj(i->ConcurrentHashMap.newKeySet()).toList();
    }

    public void add(BlockEntity block) {
        phases.get(Math.floorMod(Long.hashCode(block.getBlockPos().asLong()*0x9E3779B97F4A7C15L),phases.size())).add(block);
    }

    public List<BlockEntity> due(long now,boolean all) {
        var due=new java.util.ArrayList<BlockEntity>();
        int phase=Math.floorMod(now,phases.size());
        for(int i=0;i<phases.size();i++){
            if(!all&&i!=phase)continue;
            var bucket=phases.get(i);
            for(var block:bucket)if(bucket.remove(block))due.add(block);
        }
        return due;
    }

    public void clear(){phases.forEach(Set::clear);}
}
