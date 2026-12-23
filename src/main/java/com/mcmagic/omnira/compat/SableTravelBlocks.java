package com.mcmagic.omnira.compat;

import com.mcmagic.omnira.block.WaymarkBlock;
import com.mcmagic.omnira.block.entity.WaymarkBlockEntity;
import com.mcmagic.omnira.space.FoldGateBlock;
import com.mcmagic.omnira.space.FoldGateBlockEntity;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Sable restores block entity NBT before afterMove, in both assembly directions. */
public final class SableTravelBlocks {
    public static WaymarkBlock makeWaymarkBlock(BlockBehaviour.Properties p){return new Mark(p);}
    public static FoldGateBlock makeFoldGateBlock(BlockBehaviour.Properties p){return new Gate(p);}

    private static final class Mark extends WaymarkBlock implements BlockSubLevelAssemblyListener {
        Mark(Properties p){super(p);}
        @Override public void afterMove(ServerLevel from,ServerLevel to,BlockState state,BlockPos old,BlockPos dest){
            if(to.getBlockEntity(dest) instanceof WaymarkBlockEntity mark)mark.register();
        }
    }

    private static final class Gate extends FoldGateBlock implements BlockSubLevelAssemblyListener {
        Gate(Properties p){super(p);}
        @Override public void afterMove(ServerLevel from,ServerLevel to,BlockState state,BlockPos old,BlockPos dest){
            if(!(to.getBlockEntity(dest) instanceof FoldGateBlockEntity gate)||gate.peer==null)return;
            var other=FoldGateBlockEntity.resolve(to.getServer(),gate.peer);
            if(other!=null&&other.identity.equals(gate.peerIdentity)&&gate.identity.equals(other.peerIdentity)
                    &&GlobalPos.of(from.dimension(),old).equals(other.peer)){
                other.peer=GlobalPos.of(to.dimension(),dest);
                other.sync();
            }
        }
    }
}
