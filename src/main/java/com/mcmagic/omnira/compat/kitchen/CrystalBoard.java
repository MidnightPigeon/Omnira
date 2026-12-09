package com.mcmagic.omnira.compat.kitchen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

public final class CrystalBoard extends CuttingBoardBlock {
    CrystalBoard(Properties properties) { super(properties); }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity board) || board.isEmpty() || board.isItemCarvingBoard()) return;
        for (var tool : java.util.List.of(CrystalKitchen.KNIFE.get(), Items.SHEARS, Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE))
            if (board.processStoredItemUsingTool(new ItemStack(tool), null)) return;
    }
}
