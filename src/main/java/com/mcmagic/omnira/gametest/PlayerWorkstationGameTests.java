package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.item.PortableTableItem;
import com.mcmagic.omnira.menu.CrystalProcessingTableMenu;
import com.mcmagic.omnira.menu.PortableTableMenu;
import com.mcmagic.omnira.registry.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_player_workstations")
@PrefixGameTestTemplate(false)
public final class PlayerWorkstationGameTests {
    public static ServerPlayer menuPlayer(GameTestHelper h,String name){
        var player=AdvancedSpellGameTests.player(h,name);
        var connection=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
        player.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),connection,player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(player.getGameProfile(),false));
        return player;
    }
    private static void clickBlock(ServerPlayer player,BlockPos pos){
        var hit=new BlockHitResult(pos.getCenter().add(0,.5,0),Direction.UP,pos,false);
        player.gameMode.useItemOn(player,player.serverLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
    }
    private static void useHeld(ServerPlayer player){
        player.gameMode.useItem(player,player.serverLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND);
    }
    private static void shiftFromInventory(ServerPlayer player,int inventorySlot){
        var menu=player.containerMenu;
        var slot=menu.slots.stream().filter(s->s.container==player.getInventory() && s.getContainerSlot()==inventorySlot).findFirst().orElseThrow();
        menu.clicked(slot.index,0,ClickType.QUICK_MOVE,player);
    }
    @GameTest(template="spell_arena") public static void placeOpenDepositAndRetrieveAsSecondPlayer(GameTestHelper h){
        var first=menuPlayer(h,"table-owner");var second=menuPlayer(h,"table-peer");
        var base=h.absolutePos(new BlockPos(5,2,5));var machine=base.above();
        first.moveTo(base.getCenter().add(2,1,0));second.moveTo(base.getCenter().add(-2,1,0));
        h.getLevel().setBlockAndUpdate(base,Blocks.STONE.defaultBlockState());
        var type=ModBlocks.CRYSTAL_PROCESSING_TABLE.get();
        first.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(type));
        clickBlock(first,base);
        h.assertTrue(first.getMainHandItem().isEmpty() && h.getLevel().getBlockState(machine).is(type),"Table placement did not consume one item");
        clickBlock(first,machine);
        h.assertTrue(first.containerMenu instanceof CrystalProcessingTableMenu && first.containerMenu.stillValid(first),"Placed table did not open");
        first.getInventory().setItem(9,new ItemStack(ModItems.WATER_MICROCORE.get()));
        shiftFromInventory(first,9);
        h.assertTrue(first.getInventory().getItem(9).isEmpty() && first.containerMenu.getSlot(0).getItem().is(ModItems.WATER_MICROCORE),"Core deposit failed");
        first.closeContainer();
        clickBlock(second,machine);
        h.assertTrue(second.containerMenu instanceof CrystalProcessingTableMenu && second.containerMenu.getSlot(0).getItem().is(ModItems.WATER_MICROCORE),"Peer could not see deposit");
        second.containerMenu.clicked(0,0,ClickType.QUICK_MOVE,second);second.closeContainer();
        clickBlock(first,machine);
        h.assertTrue(first.containerMenu.getSlot(0).getItem().isEmpty() && second.getInventory().countItem(ModItems.WATER_MICROCORE.get())==1,"Withdrawal lost or duplicated core");
        first.closeContainer();h.succeed();
    }
    @GameTest(template="spell_arena") public static void storagePersistsAcrossSixNativeWorkstationMenus(GameTestHelper h){
        var p=menuPlayer(h,"machine-user");
        var pos=h.absolutePos(new BlockPos(5,3,5));p.moveTo(pos.getCenter().add(2,0,0));
        for(String prefix:java.util.List.of("crystal_","infused_crystal_")){
            for(String kind:java.util.List.of("furnace","anvil","grindstone")){
                var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira",prefix+kind);
                h.getLevel().setBlockAndUpdate(pos,net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(id).defaultBlockState());
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);clickBlock(p,pos);
                h.assertTrue(p.containerMenu instanceof com.mcmagic.omnira.workstation.CrystalWorkstationMenu && p.containerMenu.stillValid(p),id+" did not open its own machine");
                var ingredient=kind.equals("furnace")?new ItemStack(Items.COAL,17):new ItemStack(Items.IRON_PICKAXE);
                p.getInventory().setItem(9,ingredient.copy());shiftFromInventory(p,9);p.closeContainer();clickBlock(p,pos);
                int slot=kind.equals("furnace")?1:0;
                h.assertTrue(ItemStack.matches(p.containerMenu.getSlot(slot).getItem(),ingredient),id+" lost the input after reopening");
                p.containerMenu.clicked(slot,0,ClickType.QUICK_MOVE,p);p.closeContainer();
                h.assertTrue(p.getInventory().countItem(ingredient.getItem())==ingredient.getCount(),id+" failed to return exact input");
                p.getInventory().clearContent();
            }
        }
        h.succeed();
    }
    @GameTest(template="spell_arena",timeoutTicks=90) public static void portableTableReloadAndCastProduct(GameTestHelper h){
        var p=menuPlayer(h,"portable-user");h.getLevel().addNewPlayer(p);p.setNoGravity(true);
        var table=new ItemStack(ModItems.PORTABLE_TABLE.get());p.setItemInHand(InteractionHand.MAIN_HAND,table);
        p.getInventory().setItem(9,new ItemStack(ModItems.WATER_MICROCORE.get()));
        p.getInventory().setItem(10,new ItemStack(ModItems.SPIRITUAL_CRYSTAL.get()));
        p.getInventory().setItem(11,AdvancedSpellGameTests.item("element_full_restore"));
        useHeld(p);h.assertTrue(p.containerMenu instanceof PortableTableMenu,"Portable table did not open");
        for(int i=9;i<=11;i++)shiftFromInventory(p,i);
        p.closeContainer();useHeld(p);
        h.assertTrue(p.containerMenu instanceof PortableTableMenu && p.containerMenu.getSlot(4).getItem().is(ModItems.SPIRITUAL_CRYSTAL),"Center slot failed to persist");
        p.closeContainer();p.setShiftKeyDown(true);useHeld(p);p.setShiftKeyDown(false);
        h.assertTrue(table.has(ModDataComponents.PORTABLE_WORK),"Sneak-use did not start assembly");
        for(int i=1;i<=PortableTableItem.DURATION;i++)h.runAtTickTime(i,p::doTick);
        h.runAtTickTime(PortableTableItem.DURATION+1,()->{
            var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(5),e->e.getItem().is(ModItems.LOW_TIER_MAGIC_CRYSTAL));
            h.assertTrue(drops.size()==1 && PortableTableItem.load(table).isEmpty(),"Assembly must empty the table and drop one crystal");
            var drop=drops.getFirst();var product=drop.getItem().copy();drop.setNoPickUpDelay();drop.playerTouch(p);
            int slot=p.getInventory().findSlotMatchingItem(product);
            if(slot<0 || slot>=9)throw new AssertionError("Product was not collected in the hotbar");
            p.getInventory().selected=slot;p.setHealth(4);useHeld(p);
            h.assertTrue(p.getHealth()==p.getMaxHealth() && p.getMainHandItem().isEmpty(),"Picked-up crystal did not cast once");
            p.discard();h.succeed();
        });
    }
}
