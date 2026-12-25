package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.block.entity.*;
import com.mcmagic.omnira.item.*;
import com.mcmagic.omnira.menu.*;
import com.mcmagic.omnira.registry.ModBlocks;
import com.mcmagic.omnira.storage.NodeTransport;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

final class ResonanceShipChecks {
    static void run(GameTestHelper h,ServerPlayer player,ResonanceCoreBlockEntity node,CrystalBallBlockEntity ball){
        var l=h.getLevel();
        var base=ball.getBlockPos();
        var fixed=base.east(4);
        l.setBlockAndUpdate(fixed,Blocks.BARREL.defaultBlockState());
        l.setBlockAndUpdate(fixed.above(),ModBlocks.RESONANCE_CORE.get().defaultBlockState());
        var other=(ResonanceCoreBlockEntity)l.getBlockEntity(fixed.above());
        h.assertTrue(NodeTransport.pair(other,node),"Initial tuning failed");
        var set=SubLevelAssemblyHelper.gatherConnectedBlocks(base,l,12,(a,b,c,d,e)->c.equals(base)||c.equals(base.above()));
        var ship=SubLevelAssemblyHelper.assembleBlocks(l,base,set.blocks(),set.boundingBox());
        var local=ship.getPlot().getCenterBlock();
        var moved=(ResonanceCoreBlockEntity)l.getBlockEntity(local.above());
        h.assertTrue(moved!=null&&moved.terminal!=null&&moved.identity.equals(node.identity),"Binding lost during assembly");
        h.assertTrue(local.above().equals(other.peer)&&fixed.above().equals(moved.peer),"Single endpoint move broke tuning");
        ((net.minecraft.world.Container)l.getBlockEntity(fixed)).setItem(0,new ItemStack(Items.DIAMOND));
        NodeTransport.tick(other);
        h.assertTrue(((CrystalBallBlockEntity)l.getBlockEntity(local)).getItem(0).is(Items.DIAMOND),"Transfer failed across ship boundary");
        var terminal=player.getInventory().getItem(0);
        var container=dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l);
        container.getHoldingChunkMap().moveToUnloaded(ship,new net.minecraft.world.level.ChunkPos(base));
        ResonanceLinks.prune(terminal,l,true);
        var tag=ResonanceTerminalItem.data(terminal);
        h.assertTrue(tag.contains("Link0")&&tag.getCompound("Link0").getLong("Pos")==local.above().asLong(),"Terminal did not follow node");
        var menu=new ResonanceMenu(2,player.getInventory(),0);
        player.containerMenu=menu;
        h.assertTrue(menu.clickMenuButton(player,0),"Could not select ship");
        h.runAfterDelay(5,()->{
            menu.broadcastChanges();
            h.assertTrue(menu.clickMenuButton(player,ResonanceMenu.OPEN_CONTAINER),"Could not open after unload");
            var nativeMenu=player.containerMenu;
            h.assertTrue(nativeMenu instanceof CrystalBallMenu&&nativeMenu.stillValid(player),"Native menu lost access");
            nativeMenu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,player);
            h.assertTrue(nativeMenu.getCarried().is(Items.DIAMOND),"Wrong native inventory");
            player.closeContainer();
            var live=(dev.ryanhcode.sable.sublevel.ServerSubLevel)container.getSubLevel(ship.getUniqueId());
            var retained=new SableTestBody(live);
            retained.close();
            h.succeed();
        });
    }
}
