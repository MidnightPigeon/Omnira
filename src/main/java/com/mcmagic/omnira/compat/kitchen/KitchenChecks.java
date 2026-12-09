package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.block.entity.ManaEngineAccess;
import com.mcmagic.omnira.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.block.entity.*;

public final class KitchenChecks {
    private static Item food(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", id)); }
    public static void cookAndCut(GameTestHelper h) {
        BlockPos stove = new BlockPos(4,3,4), pot = stove.above(), board = stove.east(3), standard = stove.west(2);
        h.setBlock(stove, CrystalKitchen.STOVE.get().defaultBlockState().setValue(ManaStove.FACING, Direction.NORTH));
        h.setBlock(stove.south(), ModBlocks.MANA_ENGINE.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        ((ManaEngineAccess)h.getBlockEntity(stove.south())).engineState().inventory.setItem(0,new ItemStack(ModItems.TEST_SPELL_CORE.get()));
        h.setBlock(pot, CrystalKitchen.INFUSED_POT.get());
        h.setBlock(standard, CrystalKitchen.STOVE.get());
        h.setBlock(standard.above(), CrystalKitchen.POT.get());
        var infused = (CookingPotBlockEntity)h.getBlockEntity(pot);
        var plain = (CookingPotBlockEntity)h.getBlockEntity(standard.above());
        var player = FakePlayerFactory.getMinecraft(h.getLevel());
        var pos = h.absolutePos(pot);
        player.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+1);
        h.assertTrue(infused.createMenu(1,player.getInventory(),player).stillValid(player), "Crystal pot menu closed");
        var rice = food("rice");
        infused.getInventory().setStackInSlot(0, new ItemStack(rice));
        plain.getInventory().setStackInSlot(0, new ItemStack(rice));
        h.setBlock(board, CrystalKitchen.BOARD.get());
        pos = h.absolutePos(board);
        player.setPos(pos.getX()+.5,pos.getY()+1,pos.getZ());
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(food("cabbage")));
        player.gameMode.useItemOn(player,h.getLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(pos.getCenter(),Direction.UP,pos,false));
        for (var at : java.util.List.of(stove, standard)) {
            var surface = h.absolutePos(at);
            player.setPos(surface.getX()+.5,surface.getY(),surface.getZ()-1);
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COD,4));
            for (int i=0;i<4;i++)
                player.gameMode.useItemOn(player,h.getLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND,
                        new BlockHitResult(surface.getCenter(),Direction.NORTH,surface,false));
            var fire = (net.minecraft.world.level.block.entity.CampfireBlockEntity)h.getBlockEntity(at);
            h.assertTrue(fire.getItems().stream().allMatch(s -> s.is(Items.COD)), "Four roasting positions not accessible");
        }
        h.runAfterDelay(55, () -> {
            var hot=(com.mcmagic.omnira.mixin.WorldRotationCampfireAccessor)h.getBlockEntity(stove);
            var cold=(com.mcmagic.omnira.mixin.WorldRotationCampfireAccessor)h.getBlockEntity(standard);
            for(int i=0;i<4;i++)
                h.assertTrue(Math.abs(hot.omnira$progress()[i]-2*cold.omnira$progress()[i])<=2,"Roasting speed mismatch");
        });
        h.runAfterDelay(5, () -> {
            h.assertTrue(h.getBlockState(pot).getValue(InfusedPot.STIRRING), "Orb should stir while cooking");
            h.assertTrue(((CuttingBoardBlockEntity)h.getBlockEntity(board)).isEmpty(), "Board did not finish");
            var drops = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(h.absolutePos(board)).inflate(3));
            h.assertTrue(drops.stream().anyMatch(e -> e.getItem().is(food("cabbage_leaf"))), "No cut produce");
        });
        h.runAfterDelay(65, () -> {
            h.assertTrue(!h.getBlockState(pot).getValue(InfusedPot.STIRRING), "Orb continued stirring after cooking");
            h.assertTrue(h.getBlockState(stove).getValue(ManaStove.FLAME)>0, "Rear pulse missing");
            h.assertTrue(infused.getInventory().getStackInSlot(8).is(food("cooked_rice")), "Accelerated automatic serving failed");
            h.assertTrue(plain.getMeal().isEmpty(), "Unpowered stove accelerated");
        });
        h.runAfterDelay(110, () -> {
            h.assertTrue(plain.getMeal().is(food("cooked_rice")) && plain.getInventory().getStackInSlot(8).isEmpty(), "Plain pot should await a bowl");
            infused.getInventory().setStackInSlot(8,new ItemStack(Items.COBBLESTONE,64));
            infused.getInventory().setStackInSlot(0,new ItemStack(rice));
        });
        h.runAfterDelay(165, () -> {
            h.assertTrue(infused.getMeal().is(food("cooked_rice")) && infused.getInventory().getStackInSlot(8).getCount()==64, "Blocked output lost a serving");
            infused.getInventory().setStackInSlot(8,ItemStack.EMPTY);
        });
        h.runAfterDelay(170, () -> {
            h.assertTrue(infused.getMeal().isEmpty() && infused.getInventory().getStackInSlot(8).is(food("cooked_rice")), "Output did not resume");
            h.succeed();
        });
    }
    private KitchenChecks() {}
}
