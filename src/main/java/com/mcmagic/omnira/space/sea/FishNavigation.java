package com.mcmagic.omnira.space.sea;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.*;
import net.neoforged.neoforge.fluids.FluidType;
import java.util.function.Supplier;

/** Keep custom habitat fluids local to these small fish, without tagging them as water. */
public final class FishNavigation extends WaterBoundPathNavigation {
    private final Supplier<FluidType> habitat;

    public FishNavigation(Mob mob, Level level, Supplier<FluidType> habitat) {
        super(mob, level);
        this.habitat = habitat;
    }

    @Override protected PathFinder createPathFinder(int limit) {
        nodeEvaluator = new SwimNodeEvaluator(false) {
            @Override public PathType getPathTypeOfMob(PathfindingContext context,int x,int y,int z,Mob fish) {
                var state = context.getBlockState(new BlockPos(x,y,z));
                if (state.getFluidState().getFluidType() == habitat.get() && !state.blocksMotion()) return PathType.WATER;
                return super.getPathTypeOfMob(context,x,y,z,fish);
            }
        };
        return new PathFinder(nodeEvaluator,limit);
    }

    @Override public boolean isStableDestination(BlockPos pos) {
        return !level.getFluidState(pos).isEmpty() && super.isStableDestination(pos);
    }
}
