package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.item.CrystalPickaxeItem.CrystalTier;
import com.mcmagic.omnira.item.HeldManaRepair;
import com.mcmagic.omnira.registry.ModBlocks;
import com.mcmagic.omnira.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import vectorwing.farmersdelight.common.block.CookingPotBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

public final class CrystalKitchen {
    public static final DeferredBlock<CrystalBoard> BOARD = ModBlocks.BLOCKS.register("enchanted_cutting_board", () -> new CrystalBoard(crystal()));
    public static final DeferredBlock<ManaStove> STOVE = ModBlocks.BLOCKS.register("mana_stove", ManaStove::new);
    public static final DeferredBlock<CookingPotBlock> POT = ModBlocks.BLOCKS.register("spiritual_crystal_pot", () -> new CookingPotBlock(crystal()));
    public static final DeferredBlock<CookingPotBlock> INFUSED_POT = ModBlocks.BLOCKS.register("infused_crystal_pot", () -> new InfusedPot(crystal()));
    public static final net.neoforged.neoforge.registries.DeferredItem<KnifeItem> KNIFE = ModItems.ITEMS.register("infused_crystal_knife", () ->
        new KnifeItem(CrystalTier.INFUSED, new Item.Properties().attributes(DiggerItem.createAttributes(CrystalTier.INFUSED, 1, -2))) {
            @Override public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
                super.inventoryTick(stack, level, owner, slot, selected);
                if (owner instanceof ServerPlayer player && level.getGameTime() % 10 == 0) HeldManaRepair.repair(stack, player);
            }
        });
    static BlockBehaviour.Properties crystal() {
        return BlockBehaviour.Properties.of().strength(2).sound(SoundType.AMETHYST).noOcclusion();
    }
    public static void register(IEventBus bus) {
        KitchenFood.register();
        for (var pot : java.util.List.of(POT, INFUSED_POT))
            ModItems.ITEMS.register(pot.getId().getPath(), () -> new vectorwing.farmersdelight.common.item.CookingPotItem(pot.get(), new Item.Properties().stacksTo(1)));
        for (var block : java.util.List.of(BOARD, STOVE))
            ModItems.ITEMS.registerSimpleBlockItem(block);
        bus.addListener((BlockEntityTypeAddBlocksEvent event) -> {
            event.modify(ModBlockEntityTypes.CUTTING_BOARD.get(), BOARD.get());
            event.modify(ModBlockEntityTypes.COOKING_POT.get(), POT.get(), INFUSED_POT.get());
            event.modify(BlockEntityType.CAMPFIRE, STOVE.get());
        });
    }
    private CrystalKitchen() {}
}
