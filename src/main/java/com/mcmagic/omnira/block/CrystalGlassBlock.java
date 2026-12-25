package com.mcmagic.omnira.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CrystalGlassBlock extends TransparentBlock {
    public CrystalGlassBlock(Properties properties){super(properties);}
    @Override protected boolean skipRendering(BlockState state,BlockState other,Direction face){
        return other.getBlock() instanceof CrystalGlassBlock || other.getBlock() instanceof CrystalCasingBlock
                ||super.skipRendering(state,other,face);
    }
}
