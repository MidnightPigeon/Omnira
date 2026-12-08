package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.mire.MillTreasures;
import com.mcmagic.omnira.block.entity.CrystalBallBlockEntity;
import com.mcmagic.omnira.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("omnira_mill_treasures")
@PrefixGameTestTemplate(false)
public final class MillTreasureGameTests {
    private static List<MillTreasures.Site> sites(BlockPos p){return List.of(
            new MillTreasures.Site(p,false,"omnira:chests/rusty_lake_mill_cellar"),
            new MillTreasures.Site(p.east(2),false,"omnira:chests/rusty_lake_mill_workshop"),
            new MillTreasures.Site(p.south(3),true,"omnira:chests/rusty_lake_mill_memory"),
            new MillTreasures.Site(p.south(3).east(2),true,"omnira:chests/rusty_lake_mill_echo"));}
    private static CrystalBallBlockEntity ball(GameTestHelper h,BlockPos p){return (CrystalBallBlockEntity)h.getLevel().getBlockEntity(p);}
    private static MillTreasures setup(GameTestHelper h,BlockPos p){
        var biome=h.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(com.mcmagic.omnira.mire.MireCycle.BIOME);
        for(int cx=(p.getX()>>4)-1;cx<=(p.getX()>>4)+1;cx++)for(int cz=(p.getZ()>>4)-1;cz<=(p.getZ()>>4)+1;cz++)h.getLevel().getChunk(cx,cz).fillBiomesFromNoise((x,y,z,s)->biome,h.getLevel().getChunkSource().randomState().sampler());
        var level=h.getLevel();for(var s:sites(p))level.setBlockAndUpdate(s.pos(),s.reversed()?Blocks.AIR.defaultBlockState():ModBlocks.CRYSTAL_BALL.get().defaultBlockState());
        var data=new MillTreasures();h.assertTrue(data.register(level,p,sites(p)),"Registration failed");h.assertTrue(!data.register(level,p,sites(p)),"Duplicate registration reset treasures");return data;
    }
    @GameTest(template="spell_arena")
    public static void outsideMireDoesNotSwitch(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(5,4,5));var data=setup(h,p);
        var plain=l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
        for(int cx=(p.getX()>>4)-1;cx<=(p.getX()>>4)+1;cx++)for(int cz=(p.getZ()>>4)-1;cz<=(p.getZ()>>4)+1;cz++)l.getChunk(cx,cz).fillBiomesFromNoise((x,y,z,s)->plain,l.getChunkSource().randomState().sampler());
        data.pulse(l,6000);
        h.assertTrue(ball(h,p)!=null&&ball(h,p.east(2))!=null,"Ordinary treasure outside mire disappeared");
        h.assertTrue(l.isEmptyBlock(p.south(3))&&l.isEmptyBlock(p.south(3).east(2)),"Reversed treasure appeared outside mire");h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void phasePersistenceAndFiniteLoot(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(5,4,5));var data=setup(h,p);ball(h,p).setItem(0,new ItemStack(Items.DIAMOND,7));
        data.pulse(l,6000);h.assertTrue(l.isEmptyBlock(p)&&l.isEmptyBlock(p.east(2)),"Ordinary treasures stayed visible");
        for(var s:sites(p))if(s.reversed())h.assertTrue(ball(h,s.pos()).hasPendingLoot(),"Reversed treasure not misted");
        h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(p).inflate(6)).isEmpty(),"Phase transition dropped items");
        var player=PlayerWorkstationGameTests.menuPlayer(h,"orb-viewer");
        var menu=CrystalBallGameTests.openOrb(h,ball(h,p.south(3)),player);
        h.assertTrue(!menu.ball.isEmpty(),"Memory table missing");
        for(int i=0;i<menu.storageSlots;i++)menu.clicked(i,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,player);
        player.getInventory().setItem(9,new ItemStack(Items.EMERALD,3));
        menu.clicked(menu.playerStart,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,player);
        player.closeContainer();
        data=MillTreasures.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());data.pulse(l,7200);
        h.assertTrue(ball(h,p).getItem(0).getCount()==7&&l.isEmptyBlock(p.south(3)),"Snapshot lost normal inventory");ball(h,p).clearContent();
        data.pulse(l,12000);var stored=CrystalBallGameTests.openOrb(h,ball(h,p.south(3)),player).ball.getItem(0);
        h.assertTrue(stored.is(Items.EMERALD)&&stored.getCount()==3,"Reversed loot rerolled or lost contents");player.closeContainer();
        data.pulse(l,13200);h.assertTrue(ball(h,p).isEmpty(),"Emptied normal treasure refilled");
        data=MillTreasures.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());data.pulse(l,18000);
        h.assertTrue(CrystalBallGameTests.openOrb(h,ball(h,p.south(3)),player).ball.getItem(0).is(Items.EMERALD),"Hidden snapshot lost after reload");player.closeContainer();h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void destroyedAndOccupiedSites(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(5,4,5));var data=setup(h,p);
        l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(p.south(3),Blocks.DIAMOND_BLOCK.defaultBlockState());
        data.pulse(l,6000);h.assertTrue(l.getBlockState(p.south(3)).is(Blocks.DIAMOND_BLOCK),"Player obstruction overwritten");
        h.assertTrue(ball(h,p.south(3).east(2)).hasPendingLoot(),"Unobstructed treasure missing");
        l.setBlockAndUpdate(p.south(3),Blocks.AIR.defaultBlockState());data.pulse(l,6020);h.assertTrue(ball(h,p.south(3)).hasPendingLoot(),"Deferred spawn did not recover");
        l.setBlockAndUpdate(p.east(2),Blocks.GOLD_BLOCK.defaultBlockState());data.pulse(l,7200);
        h.assertTrue(l.isEmptyBlock(p)&&l.getBlockState(p.east(2)).is(Blocks.GOLD_BLOCK),"Removed normal resurrected or player block overwritten");
        l.setBlockAndUpdate(p.east(2),Blocks.AIR.defaultBlockState());data.pulse(l,7220);h.assertTrue(ball(h,p.east(2))!=null,"Hidden normal snapshot lost when obstructed");
        data.pulse(l,12000);var victim=ball(h,p.south(3));victim.setLootTable(null);victim.clearContent();l.setBlockAndUpdate(p.south(3),Blocks.AIR.defaultBlockState());
        data.pulse(l,12020);data.pulse(l,13200);data.pulse(l,18000);h.assertTrue(l.isEmptyBlock(p.south(3)),"Destroyed reverse treasure regenerated");h.succeed();
    }
}
