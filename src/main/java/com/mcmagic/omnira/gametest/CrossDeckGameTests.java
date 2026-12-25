package com.mcmagic.omnira.gametest;

import static com.mcmagic.omnira.world.dimension.ModDimensions.*;
import com.mcmagic.omnira.space.labyrinth.*;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.travel.*;
import com.mcmagic.omnira.menu.WaymarkMenu;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_crossdeck") @PrefixGameTestTemplate(false)
public final class CrossDeckGameTests {
    @GameTest(template="spell_arena",batch="normal0",timeoutTicks=700)
    public static void normal0(GameTestHelper h){run(h,0,Level.NETHER,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="enhanced0",timeoutTicks=700)
    public static void enhanced0(GameTestHelper h){run(h,1,Level.NETHER,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="compass0",timeoutTicks=700)
    public static void compass0(GameTestHelper h){run(h,2,Level.NETHER,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="normal1",timeoutTicks=700)
    public static void normal1(GameTestHelper h){run(h,0,DREAM_REALM,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="enhanced1",timeoutTicks=700)
    public static void enhanced1(GameTestHelper h){run(h,1,DREAM_REALM,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="compass1",timeoutTicks=700)
    public static void compass1(GameTestHelper h){run(h,2,DREAM_REALM,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="normal2",timeoutTicks=700)
    public static void normal2(GameTestHelper h){run(h,0,SPACETIME_CORRIDOR,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="enhanced2",timeoutTicks=700)
    public static void enhanced2(GameTestHelper h){run(h,1,SPACETIME_CORRIDOR,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="compass2",timeoutTicks=700)
    public static void compass2(GameTestHelper h){run(h,2,SPACETIME_CORRIDOR,Level.OVERWORLD);}
    @GameTest(template="spell_arena",batch="normal3",timeoutTicks=700)
    public static void normal3(GameTestHelper h){run(h,0,DREAM_REALM,SPACETIME_CORRIDOR);}
    @GameTest(template="spell_arena",batch="enhanced3",timeoutTicks=700)
    public static void enhanced3(GameTestHelper h){run(h,1,DREAM_REALM,SPACETIME_CORRIDOR);}
    @GameTest(template="spell_arena",batch="compass3",timeoutTicks=700)
    public static void compass3(GameTestHelper h){run(h,2,DREAM_REALM,SPACETIME_CORRIDOR);}
    @GameTest(template="spell_arena",batch="normal4",timeoutTicks=700)
    public static void normal4(GameTestHelper h){run(h,0,SPACETIME_CORRIDOR,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="enhanced4",timeoutTicks=700)
    public static void enhanced4(GameTestHelper h){run(h,1,SPACETIME_CORRIDOR,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="compass4",timeoutTicks=700)
    public static void compass4(GameTestHelper h){run(h,2,SPACETIME_CORRIDOR,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="normal5",timeoutTicks=700)
    public static void normal5(GameTestHelper h){run(h,0,Level.OVERWORLD,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="enhanced5",timeoutTicks=700)
    public static void enhanced5(GameTestHelper h){run(h,1,Level.OVERWORLD,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="compass5",timeoutTicks=700)
    public static void compass5(GameTestHelper h){run(h,2,Level.OVERWORLD,DREAM_REALM);}
    @GameTest(template="spell_arena",batch="normal6",timeoutTicks=700)
    public static void normal6(GameTestHelper h){run(h,0,Level.OVERWORLD,SPACETIME_CORRIDOR);}
    @GameTest(template="spell_arena",batch="enhanced6",timeoutTicks=700)
    public static void enhanced6(GameTestHelper h){run(h,1,Level.OVERWORLD,SPACETIME_CORRIDOR);}
    @GameTest(template="spell_arena",batch="compass6",timeoutTicks=700)
    public static void compass6(GameTestHelper h){run(h,2,Level.OVERWORLD,SPACETIME_CORRIDOR);}

    private static void run(GameTestHelper h,int mode,net.minecraft.resources.ResourceKey<Level> from,net.minecraft.resources.ResourceKey<Level> to){
        var l=h.getLevel().getServer().getLevel(to);
        var level=l.getServer().getLevel(from);
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"deck-test");
        var player=new ServerPlayer(l.getServer(),l,profile,ClientInformation.createDefault());
        var connection=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        var channel=new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(player.server,connection,player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false)){
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
        };
        var center=new BlockPos(40,235,40);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)l.getChunkAt(center.offset(16*x,0,16*z));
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
        var hand=InteractionHand.MAIN_HAND;
        player.setPos(center.east(6).getCenter());
        var stack=new ItemStack(mode==2?LabyrinthContent.COMPASS.get():mode==1?ModItems.ENHANCED_RECALL_CRYSTAL.get():ModItems.RECALL_CRYSTAL.get());
        player.setItemInHand(hand,stack);
        player.setData(ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(500,500));
        if(mode==2){
            player.setRespawnPosition(l.dimension(),local.east(),0,true,false);
            player.setShiftKeyDown(true);
            stack.use(l,player,hand);
            h.assertTrue(MappingCompassItem.bound(stack)&&com.mcmagic.omnira.compat.SableCompass.tracker(player)!=null,"Binding missing");
            player.setShiftKeyDown(false);
        }
        var initialLease=new SableTestBody(ship);
        // Allow Sable to compute the assembled bounds before simulating an unload.
        h.runAfterDelay(5,()->{
        player.setServerLevel(level);
        player.gameMode.setLevel(level);
        player.setPos(32.5,100,32.5);
        container.removeForceLoadTicket(ship,dev.ryanhcode.sable.api.sublevel.ticket.SubLevelLoadingTicketType.COMMAND_FORCED,net.minecraft.util.Unit.INSTANCE);
        map.moveToUnloaded(ship,new net.minecraft.world.level.ChunkPos(center));
        h.assertTrue(ship.isRemoved(),"Deck still present");
        stack.use(level,player,hand);
        if(mode!=2){
            var menu=(WaymarkMenu)player.containerMenu;
            h.assertTrue(menu.entries.getFirst().id().equals(id)&&menu.clickMenuButton(player,0),"Selection failed");
        }else h.assertTrue(player.isUsingItem(),"Not channeling");
        // Do not force-load the destination or assume a fixed number of ticks for terrain I/O.
        h.runAfterDelay(1,new Runnable(){
            int tick;
            @Override public void run(){
                tick++;
                if(tick==60||tick==659)com.mojang.logging.LogUtils.getLogger().info("Check {} time={} resident={} held={} chunk={}",tick,l.getGameTime(),container.getSubLevel(ship.getUniqueId())!=null,map.getHoldingSubLevel(ship.getUniqueId())!=null,l.hasChunkAt(center));
                if(tick<=60){
                    if(mode==2){
                        stack.onUseTick(level,player,61-tick);
                        if(tick==60)stack.finishUsingItem(level,player);
                    }else RecallTravel.advance(player);
                }else TravelWait.tick(player);
                if(tick<60||TravelWait.active(player)){
                    h.assertTrue(player.serverLevel()==level,"Early transfer");
                    h.runAfterDelay(1,()->run());
                    return;
                }
                var live=(dev.ryanhcode.sable.sublevel.ServerSubLevel)container.getSubLevel(ship.getUniqueId());
                try{
                    h.assertTrue(live!=null,"Missing deck at arrival tick "+tick+" player="+player.level().dimension());
                    var pos=live.logicalPose().transformPositionInverse(player.position());
                    var delta=pos.subtract(net.minecraft.world.phys.Vec3.atBottomCenterOf(local));
                    var mana=player.getData(ModAttachments.MANA).current();
                    com.mojang.logging.LogUtils.getLogger().info("Deck from {} mode {} dimension {} delta {} mana {} tick {}",from,mode,player.level().dimension(),delta,mana,tick);
                    h.assertTrue(player.level()==l&&Math.abs(delta.y)<.2&&Math.abs(delta.x)<2.5&&Math.abs(delta.z)<2.5,"Missed deck "+delta);
                    h.assertTrue(Math.abs(mana-(mode==2?0:mode==1?400:200))<1e-6,"Cost "+mana);
                }finally{
                    player.serverLevel().removePlayerImmediately(player,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                    if(live!=null)container.removeSubLevel(live,dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason.REMOVED);
                    channel.finishAndReleaseAll();
                }
                h.succeed();
            }
        });
        });
    }
}

