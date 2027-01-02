package com.mcmagic.omnira.runes;
import com.mcmagic.omnira.mana.ManaState;
import com.mcmagic.omnira.registry.ModAttachments;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import com.mcmagic.omnira.gametest.PlayerWorkstationGameTests;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_runes")
@PrefixGameTestTemplate(false)
public class RuneTests {
    @GameTest(template="spell_arena")
    public static void assemblyChain(GameTestHelper h){
        var level=h.getLevel();
        var recipes=level.getRecipeManager();
        var items=net.minecraft.core.registries.BuiltInRegistries.ITEM;
        java.util.function.Function<String,ItemStack> stack=id->items.get(
                net.minecraft.resources.ResourceLocation.parse("omnira:"+id)).getDefaultInstance();
        var base=(com.mcmagic.omnira.recipe.AssemblyRecipe)recipes.byKey(
                net.minecraft.resources.ResourceLocation.parse("omnira:assembly/amorphous_rune_cluster")).orElseThrow().value();
        var inputs=new SimpleContainer(7);
        int slot=0;
        for(int i:new int[]{6,5,4,2,1,0,3})inputs.setItem(slot++,RuneOrbs.RUNES.get(i).get().getDefaultInstance());
        var first=new com.mcmagic.omnira.recipe.AssemblyRecipe.Input(inputs);
        h.assertTrue(base.matches(first,level),"unordered six runes");
        var cluster=base.assemble(first,level.registryAccess());
        inputs.setItem(6,stack.apply("modifier_holy"));
        h.assertTrue(!base.matches(first,level),"construction required");
        var high=(com.mcmagic.omnira.forging.AdvancedForgeRecipe)recipes.byKey(
                net.minecraft.resources.ResourceLocation.parse("omnira:advanced_assembly_table/rune_aggregation_orb")).orElseThrow().value();
        var nine=new SimpleContainer(9);
        for(int i=0;i<6;i++)nine.setItem(i,stack.apply("infused_spiritual_crystal"));
        nine.setItem(6,cluster.copy());
        nine.setItem(7,stack.apply("crystal_ball"));
        nine.setItem(8,cluster.copy());
        var second=new com.mcmagic.omnira.forging.AdvancedForgeRecipe.Input(nine);
        h.assertTrue(high.matches(second,level),"advanced assembly");
        var orb=high.assemble(second,level.registryAccess());
        var portable=(com.mcmagic.omnira.recipe.AssemblyRecipe)recipes.byKey(
                net.minecraft.resources.ResourceLocation.parse("omnira:assembly/portable_rune_aggregation_orb")).orElseThrow().value();
        inputs.clearContent();
        inputs.setItem(6,orb);
        inputs.setItem(4,stack.apply("grid_frame"));
        inputs.setItem(2,stack.apply("portable_crystal_processing_table"));
        h.assertTrue(portable.matches(first,level),"portable assembly");
        var result=portable.assemble(first,level.registryAccess());
        h.assertTrue(result.is(RuneOrbs.PORTABLE.get())&&result.getRarity()==net.minecraft.world.item.Rarity.RARE
            &&cluster.getRarity()==net.minecraft.world.item.Rarity.UNCOMMON&&orb.getRarity()==cluster.getRarity(),"rarity");
        h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h){
        var player=PlayerWorkstationGameTests.menuPlayer(h,"rune-tester");
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(4,4,4))));
        player.setData(ModAttachments.MANA,new ManaState(1000,1000));
        return player;
    }
    @GameTest(template="spell_arena")
    public static void stationary(GameTestHelper h){
        var p=player(h);
        var level=h.getLevel();
        var pos=p.blockPosition().east();
        level.setBlockAndUpdate(pos,RuneOrbs.BLOCK.get().defaultBlockState());
        var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.WEST,pos,false);
        for(int i=0;i<7;i++)h.assertTrue(RuneOrbs.valid(i),"missing basic rune "+i);
        p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
        RuneMenu menu=(RuneMenu)p.containerMenu;
        h.assertTrue(menu.clickMenuButton(p,3)&&menu.clickMenuButton(p,RuneMenu.START),"link and start");
        var other=player(h);
        other.gameMode.useItemOn(other,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
        RuneMenu second=(RuneMenu)other.containerMenu;
        second.clickMenuButton(other,1);
        h.assertTrue(!second.clickMenuButton(other,RuneMenu.START),"second operator");
        other.closeContainer();
        for(int i=0;i<199;i++)menu.advance(p);
        h.assertTrue(menu.count(3)==0&&menu.progress()==199,"premature output");
        menu.advance(p);
        h.assertTrue(menu.count(3)==1&&p.getData(ModAttachments.MANA).current()==500,"cost or output");
        p.closeContainer();
        p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
        menu=(RuneMenu)p.containerMenu;
        menu.clickMenuButton(p,RuneMenu.TAKE+3);
        menu.clickMenuButton(p,RuneMenu.TAKE+3);
        h.assertTrue(p.getInventory().countItem(RuneOrbs.RUNES.get(3).get())==1&&menu.count(3)==0,"collection");
        menu.clickMenuButton(p,4);
        menu.clickMenuButton(p,RuneMenu.START);
        menu.advance(p);
        menu.clickMenuButton(p,RuneMenu.CLEAR);
        menu.advance(p);
        h.assertTrue(menu.selected()==-1&&menu.progress()==0&&p.getData(ModAttachments.MANA).current()==497.5,"unlink");
        p.closeContainer();
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void holdAndCollect(GameTestHelper h){
        var p=player(h);
        var pos=p.blockPosition().east();
        h.getLevel().setBlockAndUpdate(pos,RuneOrbs.BLOCK.get().defaultBlockState());
        var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.WEST,pos,false);
        p.gameMode.useItemOn(p,p.level(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
        RuneMenu menu=(RuneMenu)p.containerMenu;
        menu.clickMenuButton(p,0);
        menu.clickMenuButton(p,RuneMenu.START);
        for(int i=0;i<401;i++)menu.advance(p);
        h.assertTrue(menu.count(0)==2&&menu.lowMana()&&!menu.working()&&p.getData(ModAttachments.MANA).current()==0,"continuous cost");
        var inv=p.getInventory();
        var rune=RuneOrbs.RUNES.get(0).get();
        for(int i=0;i<36;i++)inv.setItem(i,new ItemStack(net.minecraft.world.item.Items.STONE,64));
        inv.setItem(8,new ItemStack(rune,63));
        menu.clickMenuButton(p,RuneMenu.TAKE);
        menu.clickMenuButton(p,RuneMenu.TAKE);
        h.assertTrue(menu.count(0)==1&&inv.countItem(rune)==64,"partial merge must debit exactly one");
        inv.setItem(17,ItemStack.EMPTY);
        menu.clickMenuButton(p,RuneMenu.TAKE);
        h.assertTrue(menu.count(0)==0&&inv.countItem(rune)==65,"remaining output");
        var channel=(io.netty.channel.embedded.EmbeddedChannel)p.connection.getConnection().channel();
        channel.runPendingTasks();
        channel.flushOutbound();
        boolean hotbar=false,backpack=false;
        Object packet;
        while((packet=channel.readOutbound())!=null){
            if(packet instanceof net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket change
                &&change.getContainerId()==-2&&change.getItem().is(rune)){
                hotbar|=change.getSlot()==8&&change.getItem().getCount()==64;
                backpack|=change.getSlot()==17&&change.getItem().getCount()==1;
            }
        }
        h.assertTrue(p.containerMenu==menu&&hotbar&&backpack,"sync both inventory regions before closing");
        p.closeContainer();
        h.succeed();
    }
    private static void choose(ServerPlayer p){
        var hand=InteractionHand.MAIN_HAND;
        p.gameMode.useItem(p,p.level(),p.getItemInHand(hand),hand);
        ((RuneMenu)p.containerMenu).clickMenuButton(p,6);
        p.closeContainer();
    }
    @GameTest(template="spell_arena")
    public static void portable(GameTestHelper h){
        var p=player(h);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(RuneOrbs.PORTABLE.get()));
        choose(p);
        var pos=p.blockPosition().east();
        p.level().setBlockAndUpdate(pos,RuneOrbs.BLOCK.get().defaultBlockState());
        p.gameMode.useItemOn(p,p.level(),p.getMainHandItem(),InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos),Direction.WEST,pos,false));
        var menu=(RuneMenu)p.containerMenu;
        menu.clickMenuButton(p,1);
        h.assertTrue(!menu.clickMenuButton(p,RuneMenu.START)&&!menu.working(),"overlapping work");
        p.closeContainer();
        p.setPos(p.position().add(.02,0,0));
        PortableWork.advance(p);
        h.assertTrue(PortableWork.active(p),"minor jitter");
        p.setPos(p.position().add(.2,0,0));
        PortableWork.advance(p);
        h.assertTrue(!PortableWork.active(p)&&p.getData(ModAttachments.MANA).current()==997.5,"movement cost");
        choose(p);
        p.hurt(p.damageSources().generic(),1);
        h.assertTrue(!PortableWork.active(p),"damage");
        choose(p);
        for(int i=0;i<200;i++)PortableWork.advance(p);
        h.assertTrue(p.getData(ModAttachments.RUNE_LIGHT)==0&&p.getData(ModAttachments.MANA).current()==497.5
            &&p.getInventory().countItem(RuneOrbs.RUNES.get(6).get())==1,"portable result");
        h.succeed();
    }
}
