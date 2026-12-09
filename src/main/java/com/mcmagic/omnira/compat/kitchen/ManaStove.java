package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.mixin.WorldRotationCampfireAccessor;
import com.mcmagic.omnira.pulse.*;
import net.minecraft.core.BlockPos;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.*;

public final class ManaStove extends CampfireBlock implements RearPulseConsumer {
    public static final IntegerProperty FLAME = IntegerProperty.create("flame", 0, 5);
    ManaStove() {
        super(false, 0, CrystalKitchen.crystal().lightLevel(s -> 10 + s.getValue(FLAME)));
        registerDefaultState(defaultBlockState().setValue(FLAME, 0));
    }
    public int minimumPulse() { return 1; }
    public int maximumPulse() { return 256; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FLAME);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return super.getStateForPlacement(ctx).setValue(WATERLOGGED, false).setValue(LIT, true).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }
    @Override public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) { return false; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.block(); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, BlockEntityType.CAMPFIRE, ManaStove::cook);
    }
    private static void cook(Level level, BlockPos pos, BlockState state, CampfireBlockEntity fire) {
        var power = PulseNetworks.power(level, pos);
        int flame = power.running() ? Math.clamp((int)Math.ceil(power.allocated() * 5 / 256), 1, 5) : 0;
        if (flame != state.getValue(FLAME) || !state.getValue(LIT))
            level.setBlock(pos, state.setValue(FLAME, flame).setValue(LIT, true), Block.UPDATE_CLIENTS);
        if (flame > 0) {
            int[] progress = ((WorldRotationCampfireAccessor)fire).omnira$progress();
            for (int i = 0; i < progress.length; i++) if (!fire.getItems().get(i).isEmpty()) progress[i]++;
        }
        CampfireBlockEntity.cookTick(level, pos, state, fire);
    }
}
