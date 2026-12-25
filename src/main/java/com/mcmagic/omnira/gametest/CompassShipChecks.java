package com.mcmagic.omnira.gametest;
import com.mcmagic.omnira.space.labyrinth.*;
import com.mcmagic.omnira.space.*;
import com.mcmagic.omnira.registry.ModBlocks;
import com.mcmagic.omnira.travel.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

final class CompassShipChecks {
    static void platform(GameTestHelper h,ServerPlayer player){
        var l=h.getLevel();var center=h.absolutePos(new BlockPos(6,4,6));
        var blocks=new java.util.LinkedHashSet<BlockPos>();
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int y=0;y<=4;y++){
            var p=center.offset(x,y,z);
            boolean solid=y==0||y==4||Math.abs(x*z)==4;
            l.setBlock(p,(solid?Blocks.QUARTZ_BLOCK:Blocks.AIR).defaultBlockState(),2);
            if(solid)blocks.add(p);
        }
        var marker=center.above();
        var state=ModBlocks.WAYMARK.get().defaultBlockState();
        l.setBlock(marker,state,2);l.setBlock(marker.above(),state.setValue(com.mcmagic.omnira.block.WaymarkBlock.HALF,DoubleBlockHalf.UPPER),2);
        var mark=(com.mcmagic.omnira.block.entity.WaymarkBlockEntity)l.getBlockEntity(marker);
        mark.placedByPlayer();mark.discover(player);var id=mark.id();
        var gatePos=marker.north();var fixed=marker.east(5);
        for(var pos:java.util.List.of(gatePos,fixed)){
            var gate=ModBlocks.STABLE_FOLD_GATE.get().defaultBlockState();
            l.setBlock(pos,gate,2);l.setBlock(pos.above(),gate.setValue(FoldGateBlock.HALF,DoubleBlockHalf.UPPER),2);
        }
        var outside=(FoldGateBlockEntity)l.getBlockEntity(fixed);
        h.assertTrue(FoldGateBlockEntity.pair(outside,(FoldGateBlockEntity)l.getBlockEntity(gatePos)),"Initial pairing failed");
        blocks.addAll(java.util.List.of(marker,marker.above(),gatePos,gatePos.above()));
        var ground=center.south(6);
        for(int x=-1;x<=1;x++)for(int z=-3;z<=3;z++)l.setBlock(fixed.below().offset(x,0,z),Blocks.STONE.defaultBlockState(),2);
        player.setPos(fixed.getCenter());
        player.setData(com.mcmagic.omnira.registry.ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(500,500));
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(com.mcmagic.omnira.registry.ModItems.RECALL_CRYSTAL.get()));
        h.assertTrue(RecallTravel.start(player,net.minecraft.world.InteractionHand.MAIN_HAND,id),"Recall did not start");
        h.runAfterDelay(61,()->{
            var set=SubLevelAssemblyHelper.gatherConnectedBlocks(center,l,256,(a,b,c,d,e)->blocks.contains(c));
            var ship=SubLevelAssemblyHelper.assembleBlocks(l,center,set.blocks(),set.boundingBox());
            var retained=new SableTestBody(ship);
            var local=ship.getPlot().getCenterBlock();
            var dir=WaymarkDirectory.get(l);
            java.util.function.IntConsumer check=pass->{
                var base=(pass==0?local:ground).above();
                var expected=(pass==0?center:ground).above();
                h.assertTrue(dir.knows(player.getUUID(),id)&&dir.get(id).pos().equals(base),"Marker lost after move "+pass);
                h.assertTrue(TravelFrame.plot(l,base)==(pass==0),"Wrong structure flag");
                h.assertTrue(outside.peer!=null&&outside.peer.pos().equals(base.north()),"Gate link stale "+pass);
                var moved=FoldGateBlockEntity.resolve(l.getServer(),outside.peer);
                h.assertTrue(moved!=null&&moved.peer!=null&&moved.peer.pos().equals(fixed),"Return link missing");
                var landing=RecallTravel.findLanding(l,player,base);
                h.assertTrue(landing!=null&&Math.abs(landing.y-marker.getY())<.2&&landing.distanceToSqr(expected.getCenter())<7,"Missed covered deck "+landing);
                var pig=h.spawn(net.minecraft.world.entity.EntityType.PIG,new BlockPos(11,5,6));
                pig.setNoAi(true);
                h.assertTrue(FoldGateTransit.transfer(outside,pig,true)&&pig.position().distanceToSqr(expected.getCenter())<10,"Transit to relocated gate failed");
                h.assertTrue(FoldGateTransit.transfer(moved,pig,true)&&pig.position().distanceToSqr(fixed.getCenter())<14,"Transit back failed");
                pig.discard();
                if(pass==0){
                    RecallTravel.advance(player);
                    h.assertTrue(player.position().distanceToSqr(landing)<.01,"Recall did not reach ship "+player.position());
                    player.setRespawnPosition(l.dimension(),base,0,true,false);
                    var compass=new ItemStack(LabyrinthContent.COMPASS.get());
                    h.assertTrue(MappingCompassItem.bind(player,compass),"Platform tracker missing");
                    var target=MappingCompassItem.destination(player,compass);
                    h.assertTrue(target!=null&&target.pos().distanceToSqr(expected.getCenter())<7,"Compass missed deck");
                    player.setRespawnPosition(l.dimension(),null,0,false,false);
                }
            };
            check.accept(0);
            h.runAfterDelay(5,()->{
                if(net.neoforged.fml.ModList.get().isLoaded("simulated")){
                    try{
                        var helper=Class.forName("dev.simulated_team.simulated.util.SimAssemblyHelper");
                        helper.getMethod("disassembleSubLevel",net.minecraft.world.level.Level.class,
                                dev.ryanhcode.sable.sublevel.SubLevel.class,BlockPos.class,BlockPos.class,
                                net.minecraft.world.level.block.Rotation.class,boolean.class)
                                .invoke(null,l,ship,local,ground,net.minecraft.world.level.block.Rotation.NONE,false);
                    }catch(ReflectiveOperationException cause){throw new IllegalStateException(cause);}
                }else{
                    var base=local.above();
                    for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)l.setBlock(ground.offset(x,0,z),Blocks.STONE.defaultBlockState(),2);
                    var transform=new SubLevelAssemblyHelper.AssemblyTransform(local,ground,0,net.minecraft.world.level.block.Rotation.NONE,l);
                    SubLevelAssemblyHelper.moveBlocks(l,transform,java.util.List.of(base,base.above(),base.north(),base.north().above()));
                }
                check.accept(1);
                h.runAfterDelay(6,()->{retained.close();h.succeed();});
            });
        });
    }
    static void unloaded(GameTestHelper h,ServerPlayer player){
        var l=h.getLevel();
        // Headless physics may not generate terrain collision at the remote test origin.
        // Leave room for free fall through the whole channel and check the live pose.
        var center=h.absolutePos(new BlockPos(6,5,6)).above(120);
        var parts=new java.util.HashSet<BlockPos>();
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            var p=center.offset(x,0,z);
            parts.add(p);l.setBlock(p,Blocks.STONE.defaultBlockState(),2);
        }
        var gathered=SubLevelAssemblyHelper.gatherConnectedBlocks(center,l,64,(a,b,c,d,e)->parts.contains(c));
        var ship=SubLevelAssemblyHelper.assembleBlocks(l,center,gathered.blocks(),gathered.boundingBox());
        var local=ship.getPlot().getCenterBlock().above();
        var state=ModBlocks.WAYMARK.get().defaultBlockState();
        l.setBlock(local,state,2);
        l.setBlock(local.above(),state.setValue(com.mcmagic.omnira.block.WaymarkBlock.HALF,DoubleBlockHalf.UPPER),2);
        var mark=(com.mcmagic.omnira.block.entity.WaymarkBlockEntity)l.getBlockEntity(local);
        mark.placedByPlayer();mark.discover(player);
        var id=mark.id();
        var container=dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l);
        var map=container.getHoldingChunkMap();
        player.setPos(center.east(5).above().getCenter());
        player.setRespawnPosition(l.dimension(),local.east(),0,true,false);
        var compass=new ItemStack(LabyrinthContent.COMPASS.get());
        h.assertTrue(MappingCompassItem.bind(player,compass),"Bind failed");
        player.setData(com.mcmagic.omnira.registry.ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(500,500));
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(com.mcmagic.omnira.registry.ModItems.RECALL_CRYSTAL.get()));
        map.moveToUnloaded(ship,new net.minecraft.world.level.ChunkPos(center));
        h.assertTrue(ship.isRemoved(),"Structure did not unload");
        player.setPos(center.east(100000).above().getCenter());
        var midpoint=center.east(50000);
        h.assertTrue(!l.hasChunkAt(midpoint),"Remote test midpoint already loaded");
        long warmStart=System.nanoTime();
        h.assertTrue(RecallTravel.start(player,net.minecraft.world.InteractionHand.MAIN_HAND,id),"Recall rejected");
        long warmNanos=System.nanoTime()-warmStart;
        h.runAfterDelay(3,()->{
            var live=container.getSubLevel(ship.getUniqueId());
            h.assertTrue(live!=null&&!live.isRemoved(),"Recall did not reload deck");
            var pos=local.west();
            var stand=ModBlocks.WONDERLAND_POKER_STAND.get().defaultBlockState();
            l.setBlock(pos,stand,2);
            l.setBlock(pos.above(),stand.setValue(com.mcmagic.omnira.time.WonderlandPokerStandBlock.HALF,DoubleBlockHalf.UPPER),2);
            var be=(com.mcmagic.omnira.time.WonderlandPokerStandBlockEntity)l.getBlockEntity(pos);
            be.tick();
            h.assertTrue(!l.getForcedChunks().contains(new net.minecraft.world.level.ChunkPos(pos).toLong())&&container.collectForceLoadedSubLevels().contains(live),"Wrong stand lease");
            l.removeBlock(pos,false);
            h.assertTrue(!container.collectForceLoadedSubLevels().contains(live),"Stand ticket leaked");
            var deck=(dev.ryanhcode.sable.sublevel.ServerSubLevel)live;
            map.moveToUnloaded(deck,new net.minecraft.world.level.ChunkPos(center));
            com.mcmagic.omnira.compat.SableCompass.resolve(l,com.mcmagic.omnira.compat.SableCompass.tracker(player),player,true);
        });
        h.runAfterDelay(8,()->{
            var target=MappingCompassItem.destination(player,compass);
            h.assertTrue(target!=null&&target.pos().distanceToSqr(center.above().getCenter())<16,"Compass did not reload deck");
            player.setRespawnPosition(l.dimension(),null,0,false,false);
            var live=(dev.ryanhcode.sable.sublevel.ServerSubLevel)container.getSubLevel(ship.getUniqueId());
            var retained=new SableTestBody(live);
            h.runAfterDelay(54,()->{
                long before=System.nanoTime();
                RecallTravel.advance(player);
                long arrivalNanos=System.nanoTime()-before;
                h.assertTrue(!l.hasChunkAt(midpoint),"Recall loaded intermediate terrain");
                com.mojang.logging.LogUtils.getLogger().info("100k deck recall, warmup {} us, landing {} us",warmNanos/1000,arrivalNanos/1000);
                var goal=TravelFrame.world(l,local.getCenter());
                h.assertTrue(goal!=null&&player.position().distanceToSqr(goal)<12,"Recall missed reloaded deck: goal="+goal+" player="+player.position()
                        +" entry="+WaymarkDirectory.get(l).get(id)+" known="+WaymarkDirectory.get(l).knows(player.getUUID(),id)
                        +" landing="+RecallTravel.findLanding(l,player,local)+" state="+l.getBlockState(local));
                retained.close();h.succeed();
            });
        });
    }
    static void verify(GameTestHelper h,ServerPlayer player){
        var l=h.getLevel();var origin=h.absolutePos(new BlockPos(5,5,5));
        l.setBlockAndUpdate(origin,Blocks.STONE.defaultBlockState());
        var gathered=SubLevelAssemblyHelper.gatherConnectedBlocks(origin,l,32,(a,b,c,d,e)->origin.equals(c));
        var ship=SubLevelAssemblyHelper.assembleBlocks(l,origin,gathered.blocks(),gathered.boundingBox());
        try(var retained=new SableTestBody(ship)){
            var local=ship.getPlot().getCenterBlock().above();
            player.setRespawnPosition(l.dimension(),local,0,true,false);
            var stack=new ItemStack(LabyrinthContent.COMPASS.get());
            h.assertTrue(MappingCompassItem.bind(player,stack),"No Sable tracking point");
            for(int i=0;i<2;i++){
                var target=MappingCompassItem.destination(player,stack.copy());
                h.assertTrue(target!=null&&target.pos().distanceToSqr(origin.above().getCenter())<4,"Plot position leaked or tracking point consumed");
            }
            var expected=ship.logicalPose().transformPosition(net.minecraft.world.phys.Vec3.atBottomCenterOf(local));
            var gate=com.mcmagic.omnira.space.FoldGateTransit.landing(l,player,local,0,0);
            h.assertTrue(gate!=null&&gate.distanceToSqr(expected)<.01,"Gate landing missing or in storage plot");
            var recall=com.mcmagic.omnira.travel.RecallTravel.findLanding(l,player,local.east());
            h.assertTrue(recall!=null&&recall.distanceToSqr(expected)<.01,"Recall landing missing or in storage plot");
            l.setBlockAndUpdate(local.below(),Blocks.STONE_SLAB.defaultBlockState());
            var slab=com.mcmagic.omnira.travel.RecallTravel.findLanding(l,player,local.east());
            h.assertTrue(slab!=null&&Math.abs(slab.y-expected.y+.5)<.1,"Half slab lost as deck support");
            player.setRespawnPosition(l.dimension(),null,0,false,false);
        }
        h.succeed();
    }
}
