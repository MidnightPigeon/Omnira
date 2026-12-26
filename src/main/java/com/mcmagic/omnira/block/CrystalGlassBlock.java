package com.mcmagic.omnira.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CrystalGlassBlock extends TransparentBlock {
    public CrystalGlassBlock(Properties properties){super(properties);}
    static boolean solidCrystal(BlockState state){
        var block=state.getBlock();
        return block instanceof CrystalGlassBlock || block instanceof CrystalCasingBlock
                || block instanceof InfusableCrystalBlock || block instanceof InfusedCrystalBlock;
    }
    @Override protected boolean skipRendering(BlockState state,BlockState other,Direction face){
        return solidCrystal(other)
                ||super.skipRendering(state,other,face);
    }
}
