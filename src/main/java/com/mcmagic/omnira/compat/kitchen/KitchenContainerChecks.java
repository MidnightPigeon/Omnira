package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.block.entity.ResonanceCoreBlockEntity;
import com.mcmagic.omnira.item.ResonanceTerminalItem;
import com.mcmagic.omnira.menu.ResonanceMenu;
import com.mcmagic.omnira.registry.*;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

public final class KitchenContainerChecks {
    public static void run(GameTestHelper h) throws Exception {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(5,3,5));
        var profile = new com.mojang.authlib.GameProfile(UUID.randomUUID(), "kitchen-access");
        var player = new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
        var conn = new Connection(PacketFlow.SERVERBOUND);
        var channel = new EmbeddedChannel(conn);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(conn);
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),conn,player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false));
        player.setGameMode(GameType.SURVIVAL);
        var nodes = new ArrayList<Block>();
        for (var entry : BuiltInRegistries.BLOCK.entrySet()) {
            var id = entry.getKey().location();
            if (!id.getNamespace().equals("farmersdelight") || !(entry.getValue() instanceof EntityBlock block)) continue;
            var be = block.newBlockEntity(pos,entry.getValue().defaultBlockState());
            if (be instanceof MenuProvider) nodes.add(entry.getValue());
        }
        // Check registry coverage against the known container families in the supported FD version.
        long cabinets = nodes.stream().filter(b -> BuiltInRegistries.BLOCK.getKey(b).getPath().endsWith("_cabinet")).count();
        long baskets = nodes.stream().filter(b -> BuiltInRegistries.BLOCK.getKey(b).getPath().endsWith("_basket")).count();
        h.assertTrue(cabinets >= 11 && baskets >= 2 && nodes.contains(vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get()), "Missing Farmer's Delight container family");
        nodes.add(CrystalKitchen.POT.get());
        nodes.add(CrystalKitchen.INFUSED_POT.get());
        try {
            for (Block block : nodes) {
                level.setBlockAndUpdate(pos,block.defaultBlockState());
                level.setBlockAndUpdate(pos.above(),ModBlocks.RESONANCE_CORE.get().defaultBlockState());
                var core=(ResonanceCoreBlockEntity)level.getBlockEntity(pos.above());
                core.owner=player.getUUID();
                var terminal=new ItemStack(ModItems.RESONANCE_TERMINAL.get());
                player.setServerLevel(level);
                player.moveTo(pos.getCenter().add(1,1,0));
                player.setItemInHand(InteractionHand.MAIN_HAND,terminal);
                player.setShiftKeyDown(true);
                player.gameMode.useItemOn(player,level,terminal,InteractionHand.MAIN_HAND,new BlockHitResult(pos.above().getCenter(),Direction.UP,pos.above(),false));
                h.assertTrue(core.kind()==2 && core.terminal!=null && ResonanceTerminalItem.data(terminal).contains("Link0"),"Item-node binding failed: "+block);
                player.setShiftKeyDown(false);
                for (var world : List.of(level,level.getServer().getLevel(Level.NETHER))) {
                    player.setServerLevel(world);
                    player.moveTo(pos.getCenter().add(100,0,0));
                    player.setData(ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(1000,1000));
                    player.gameMode.useItem(player,world,terminal,InteractionHand.MAIN_HAND);
                    h.assertTrue(player.containerMenu instanceof ResonanceMenu,"Selector missing: "+block);
                    var selector=(ResonanceMenu)player.containerMenu;
                    h.assertTrue(selector.clickMenuButton(player,0) && selector.clickMenuButton(player,ResonanceMenu.OPEN_CONTAINER),"Open failed: "+block);
                    var menu=player.containerMenu;
                    player.tick();player.doTick();
                    h.assertTrue(menu==player.containerMenu && (menu instanceof CookingPotMenu || menu instanceof ChestMenu),"Native menu closed: "+block);
                    var target=level.getBlockEntity(pos);
                    if(target instanceof CookingPotBlockEntity pot) {
                        h.assertTrue(menu instanceof CookingPotMenu potMenu && potMenu.blockEntity==pot,"Wrong kitchen target");
                        verifyPotPacket(h,channel,menu,pos);
                    }
                    int from=menu.slots.stream().filter(slot->slot.container==player.getInventory() && slot.getContainerSlot()==9).findFirst().orElseThrow().index;
                    player.getInventory().setItem(9,new ItemStack(Items.CARROT,3));
                    menu.clicked(from,0,ClickType.PICKUP,player);
                    menu.clicked(0,0,ClickType.PICKUP,player);
                    var stored=target instanceof CookingPotBlockEntity pot?pot.getInventory().getStackInSlot(0):((Container)target).getItem(0);
                    h.assertTrue(stored.is(Items.CARROT) && stored.getCount()==3,"Deposit missed target: "+block);
                    menu.clicked(0,0,ClickType.PICKUP,player);
                    menu.clicked(from,0,ClickType.PICKUP,player);
                    h.assertTrue(player.getInventory().getItem(9).getCount()==3 && menu.getSlot(0).getItem().isEmpty(),"Withdrawal failed: "+block);
                    if(target instanceof CookingPotBlockEntity pot) {
                        pot.getInventory().setStackInSlot(8,new ItemStack(Items.MUSHROOM_STEW));
                        menu.clicked(8,0,ClickType.PICKUP,player);
                        h.assertTrue(menu.getCarried().is(Items.MUSHROOM_STEW) && pot.getInventory().getStackInSlot(8).isEmpty(),"Serving inaccessible: "+block);
                        menu.setCarried(ItemStack.EMPTY);
                    }
                    player.closeContainer();
                }
                com.mcmagic.omnira.Omnira.LOGGER.info("Kitchen container passed local-dimension and cross-dimension remote access: {}",block);
                level.removeBlock(pos.above(),false);
                level.removeBlock(pos,false);
            }
        } finally {
            player.setServerLevel(level);
            channel.finishAndReleaseAll();
        }
    }
    private static void verifyPotPacket(GameTestHelper h, EmbeddedChannel channel, AbstractContainerMenu menu, BlockPos pos) {
        boolean snapshot=false, opened=false;
        Object packet;
        while((packet=channel.readOutbound())!=null) {
            if(!(packet instanceof ClientboundCustomPayloadPacket custom)) continue;
            if(custom.payload() instanceof com.mcmagic.omnira.network.RemoteContainerSnapshot copy && copy.menuId()==menu.containerId)
                snapshot=copy.loadEntity(h.getLevel(),pos,h.getLevel().getBlockState(pos)) instanceof CookingPotBlockEntity;
            if(custom.payload() instanceof net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload open && open.windowId()==menu.containerId) {
                var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.wrappedBuffer(open.additionalData()));
                try {opened=snapshot && buf.readableBytes()==Long.BYTES && buf.readBlockPos().equals(pos);}
                finally {buf.release();}
            }
        }
        h.assertTrue(opened,"Missing native cooking-pot opening position or preceding snapshot");
    }
    private KitchenContainerChecks() {}
}
