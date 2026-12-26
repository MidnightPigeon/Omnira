package com.mcmagic.omnira.spacetime;

import com.mcmagic.omnira.entity.spacetime.SpacetimeFaunaSpawning;
import com.mcmagic.omnira.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.EventHooks;

/** One bounded pack attempt in the lower stratum, using the biome's own creature entries. */
public final class CaveFauna {
    private CaveFauna() {}

    public static void spawn(ServerLevelAccessor level, ChunkPos chunk, RandomSource random) {
        var biome=level.getBiome(chunk.getMiddleBlockPosition(CorridorLayout.SPACE_BASE+16));
        if(!biome.is(SpacetimeFaunaSpawning.SPACE))return;
        var settings=biome.value().getMobSettings();
        if(random.nextFloat()>=settings.getCreatureProbability())return;
        var pack=settings.getMobs(MobCategory.CREATURE).getRandom(random).orElse(null);
        if(pack==null || (pack.type!=ModEntityTypes.RIFTSTEP_DEER.get() && pack.type!=ModEntityTypes.RIFT_MOTH.get()))return;
        int count=random.nextIntBetweenInclusive(pack.minCount,pack.maxCount);
        int cx=chunk.getMinBlockX()+4+random.nextInt(8);
        int cz=chunk.getMinBlockZ()+4+random.nextInt(8);
        SpawnGroupData group=null;
        var occupied=new java.util.HashSet<BlockPos>();
        for(int i=0;i<count;i++){
            for(int attempt=0;attempt<4;attempt++){
                int x=cx+random.nextInt(9)-4,z=cz+random.nextInt(9)-4;
                var feet=floor(level,x,z);
                if(feet==null || !occupied.add(feet))continue;
                var reason=MobSpawnType.CHUNK_GENERATION;
                if(!SpawnPlacements.isSpawnPositionOk(pack.type,level,feet)
                        || !SpawnPlacements.checkSpawnRules(pack.type,level,reason,feet,random)
                        || !level.noCollision(pack.type.getSpawnAABB(x+.5,feet.getY(),z+.5)))continue;
                if(!(pack.type.create(level.getLevel()) instanceof Mob mob))return;
                mob.moveTo(x+.5,feet.getY(),z+.5,random.nextFloat()*360,0);
                if(!EventHooks.checkSpawnPosition(mob,level,reason))continue;
                group=mob.finalizeSpawn(level,level.getCurrentDifficultyAt(feet),reason,group);
                level.addFreshEntityWithPassengers(mob);
                break;
            }
        }
    }

    private static BlockPos floor(ServerLevelAccessor level,int x,int z){
        var cursor=new BlockPos.MutableBlockPos();
        int air=0;
        for(int y=CorridorLayout.SPACE_CEILING;y>=CorridorLayout.SPACE_BASE;y--){
            cursor.set(x,y,z);
            var state=level.getBlockState(cursor);
            if(state.isAir()){air++;continue;}
            if(air>=2 && state.getFluidState().isEmpty() && state.isFaceSturdy(level,cursor,net.minecraft.core.Direction.UP))
                return cursor.above();
            air=0;
        }
        return null;
    }
}
