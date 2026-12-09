package com.mcmagic.omnira.compat.kitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.CookingPotBlock;

public final class InfusedPot extends CookingPotBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty STIRRING =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("stirring");
    private static final VoxelShape GLOBE = box(3, 3.5, 3, 13, 14, 13);
    InfusedPot(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(STIRRING, false));
    }

    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STIRRING);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return GLOBE; }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // The native client ticker only emits steam and bubbles from a fixed pot rim.
        return level.isClientSide ? null : super.getTicker(level, state, type);
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!random.nextBoolean()) return;
        double angle = random.nextDouble() * Math.PI * 2;
        level.addParticle(ParticleTypes.END_ROD, pos.getX()+.5+.35*Math.cos(angle), pos.getY()+.39+random.nextDouble()*.28,
                pos.getZ()+.5+.35*Math.sin(angle), -.003*Math.sin(angle), .009, .003*Math.cos(angle));
    }
}
