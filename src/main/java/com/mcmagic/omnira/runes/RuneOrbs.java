package com.mcmagic.omnira.runes;

import com.mcmagic.omnira.registry.*;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

public final class RuneOrbs {
    public static final TagKey<Item> BASIC = TagKey.create(Registries.ITEM, ResourceLocation.parse("omnira:basic_runes"));
    public static final List<DeferredItem<Item>> RUNES = List.of(ModItems.ELEMENT_HARM, ModItems.ELEMENT_HEALING,
            ModItems.ELEMENT_DISSOCIATION, ModItems.ELEMENT_CONSTRUCTION, ModItems.MODIFIER_ENHANCEMENT,
            ModItems.MODIFIER_DELAY, ModItems.MODIFIER_INFUSION);
    static final int DURATION = 200;
    static final double COST = 50.0 / 20;
    private static final String ID = "rune_aggregation_orb";
    public static final DeferredBlock<Block> BLOCK = ModBlocks.BLOCKS.register(ID, OrbBlock::new);
    public static final DeferredItem<BlockItem> ITEM = ModItems.ITEMS.registerSimpleBlockItem(BLOCK,new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> CLUSTER=ModItems.ITEMS.registerSimpleItem("amorphous_rune_cluster",
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> PORTABLE = ModItems.ITEMS.register("portable_" + ID, Portable::new);
    public static final Supplier<BlockEntityType<RuneOrbEntity>> ENTITY = ModBlockEntityTypes.BLOCK_ENTITY_TYPES.register(
            ID, () -> BlockEntityType.Builder.of(RuneOrbEntity::new, BLOCK.get()).build(null));
    public static final Supplier<MenuType<RuneMenu>> MENU = ModMenuTypes.MENU_TYPES.register(ID,
            () -> IMenuTypeExtension.create((id, inventory, buf) -> new RuneMenu(id, buf.readBoolean(), null, null)));

    public static void init() {}
    private RuneOrbs() {}

    static boolean valid(int index) {
        return index >= 0 && index < RUNES.size() && RUNES.get(index).get().getDefaultInstance().is(BASIC);
    }

    private static void open(ServerPlayer player, RuneOrbEntity orb, InteractionHand hand) {
        boolean portable = orb == null;
        player.openMenu(new SimpleMenuProvider((id, inv, owner) -> new RuneMenu(id, portable, orb, hand),
                (portable ? PORTABLE.get() : ITEM.get()).getDescription()), buf -> buf.writeBoolean(portable));
    }

    private static final class Portable extends Item {
        Portable() { super(new Properties().stacksTo(1).rarity(Rarity.RARE)); }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer server && !PortableWork.active(server)) open(server, null, hand);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
    }

    private static final class OrbBlock extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Shapes.or(box(2,0,2,14,3,14), box(3,5,3,13,15,13));
        OrbBlock() { super(BlockBehaviour.Properties.of().strength(2).sound(SoundType.AMETHYST).noOcclusion()); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new RuneOrbEntity(pos, state); }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
        @Override protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                BlockPos pos, CollisionContext context) { return SHAPE; }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof RuneOrbEntity orb)
                open(server, orb, null);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
            if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof RuneOrbEntity orb)
                orb.dropContents();
            super.onRemove(state, level, pos, next, moving);
        }
    }
}
