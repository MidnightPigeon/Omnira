package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.compat.CrystalEncasing;
import com.mcmagic.omnira.registry.ModBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasableBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_crystal_encasing")
@PrefixGameTestTemplate(false)
public final class CrystalEncasingGameTests {
    @GameTest(template="spell_arena") public static void woodAndWrench(GameTestHelper h){
        var p=PlayerWorkstationGameTests.menuPlayer(h,"casing-tool");var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,4,4));p.setPos(pos.getCenter().add(0,0,2));
        var hit=new BlockHitResult(pos.getCenter(),Direction.SOUTH,pos,false);
        var hand=InteractionHand.MAIN_HAND;
        for(String family:java.util.List.of("shadow","time"))for(String part:java.util.List.of("log","wood")){
            var wood=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse("omnira:stripped_"+family+"_"+part));
            for(boolean brass:new boolean[]{true,false}){
                l.setBlockAndUpdate(pos,wood.defaultBlockState());
                var held=new ItemStack(brass?com.simibubi.create.AllItems.BRASS_INGOT.get():com.simibubi.create.AllItems.ANDESITE_ALLOY.get());
                p.setItemInHand(hand,held);p.gameMode.useItemOn(p,l,held,hand,hit);
                h.assertTrue(l.getBlockState(pos).is(brass?AllBlocks.BRASS_CASING.get():AllBlocks.ANDESITE_CASING.get()),"No casing "+wood+" brass="+brass);
            }
        }
        var tool=new ItemStack(com.simibubi.create.AllItems.WRENCH.get());p.setItemInHand(hand,tool);
        for(var block:java.util.List.of(ModBlocks.CRYSTAL_CASING.get(),ModBlocks.INFUSED_CRYSTAL_CASING.get())){
            l.setBlockAndUpdate(pos,block.defaultBlockState());p.setShiftKeyDown(false);
            p.gameMode.useItemOn(p,l,tool,hand,hit);
            h.assertTrue(l.getBlockState(pos).is(block),"Ordinary wrench removed casing");
            p.setShiftKeyDown(true);p.gameMode.useItemOn(p,l,tool,hand,hit);
            h.assertTrue(l.getBlockState(pos).isAir()&&p.getInventory().countItem(block.asItem())==1,"Sneak wrench failed "+block);
        }
        h.succeed();
    }
    @GameTest(template="spell_arena",timeoutTicks=240)
    public static void crystalPipePumpFlow(GameTestHelper h){PortCreateAutomationChecks.pipes(h,true,0);}
    @GameTest(template="spell_arena",timeoutTicks=240)
    public static void infusedPipePumpFlow(GameTestHelper h){PortCreateAutomationChecks.pipes(h,true,1);}
    @GameTest(template="spell_arena")
    public static void crystalMassIsZero(GameTestHelper h) {
        if(!net.neoforged.fml.ModList.get().isLoaded("sable")){h.succeed();return;}
        for(var block:java.util.List.of(ModBlocks.CRYSTAL_CASING.get(),ModBlocks.INFUSED_CRYSTAL_CASING.get(),ModBlocks.MANA_ENGINE.get(),
                ModBlocks.CRYSTAL_PROCESSING_TABLE.get(),ModBlocks.ANALYSIS_ARTISAN_TABLE.get(),
                ModBlocks.ARCANE_ASSEMBLY_TABLE.get(),ModBlocks.CRYSTAL_PEDESTAL.get(),ModBlocks.CRYSTAL_BALL.get(),
                CrystalEncasing.SHAFT.get(),CrystalEncasing.COG.get(),CrystalEncasing.LARGE_COG.get(),
                CrystalEncasing.INFUSED_SHAFT.get(),CrystalEncasing.INFUSED_COG.get(),CrystalEncasing.INFUSED_LARGE_COG.get(),
                CrystalEncasing.PIPE.get(),CrystalEncasing.INFUSED_PIPE.get())) {
            h.assertTrue(dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper.getMass(
                    h.getLevel(),h.absolutePos(new BlockPos(1,2,1)),block.defaultBlockState())==0,"Expected zero mass: "+block);
        }
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void pipesRetainConnectionsAndUnwrap(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        var pos=h.absolutePos(new BlockPos(4,3,4));
        var properties=com.simibubi.create.content.fluids.pipes.EncasedPipeBlock.FACING_TO_PROPERTY_MAP;
        for(int family=0;family<2;family++)for(int mask=0;mask<64;mask++){
            var casing=new ItemStack(family==0?ModBlocks.CRYSTAL_CASING.get():ModBlocks.INFUSED_CRYSTAL_CASING.get());
            player.setItemInHand(InteractionHand.MAIN_HAND,casing);
            var original=AllBlocks.FLUID_PIPE.getDefaultState();
            for(var direction:Direction.values())original=original.setValue(properties.get(direction),(mask&(1<<direction.ordinal()))!=0);
            h.getLevel().setBlock(pos,original,2);
            var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
            ((EncasableBlock)original.getBlock()).tryEncase(original,h.getLevel(),pos,casing,player,InteractionHand.MAIN_HAND,hit);
            var state=h.getLevel().getBlockState(pos);
            h.assertTrue(state.is(family==0?CrystalEncasing.PIPE.get():CrystalEncasing.INFUSED_PIPE.get()),"Pipe encasing missing");
            h.assertTrue(casing.getCount()==1,"Encasing consumed casing");
            for(var direction:Direction.values())h.assertTrue(state.getValue(properties.get(direction)).equals(original.getValue(properties.get(direction))),"Pipe topology changed");
            var be=h.getLevel().getBlockEntity(pos);
            h.assertTrue(be!=null&&be.getType().isValid(state),"Pipe entity does not support crystal casing");
            var behaviour=com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour.get(h.getLevel(),pos,
                    com.simibubi.create.content.fluids.FluidTransportBehaviour.TYPE);
            h.assertTrue(behaviour!=null,"Missing native fluid transport");
            for(var direction:Direction.values())h.assertTrue(behaviour.canHaveFlowToward(state,direction)==state.getValue(properties.get(direction)),"Closed pipe face can transfer");
            ((IWrenchable)state.getBlock()).onWrenched(state,new UseOnContext(h.getLevel(),player,InteractionHand.MAIN_HAND,new ItemStack(Items.STICK),hit));
            h.assertTrue(h.getLevel().getBlockState(pos).is(AllBlocks.FLUID_PIPE.get()),"Wrench did not restore native pipe");
        }
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void encaseToggleAndUnwrap(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        var originals=java.util.List.of(AllBlocks.SHAFT.get(),AllBlocks.COGWHEEL.get(),AllBlocks.LARGE_COGWHEEL.get());
        for(int family=0;family<2;family++) {
        var casing=new ItemStack(family==0?ModBlocks.CRYSTAL_CASING.get():ModBlocks.INFUSED_CRYSTAL_CASING.get());
        player.setItemInHand(InteractionHand.MAIN_HAND,casing);
        var wrapped=family==0?java.util.List.of(CrystalEncasing.SHAFT.get(),CrystalEncasing.COG.get(),CrystalEncasing.LARGE_COG.get())
                :java.util.List.of(CrystalEncasing.INFUSED_SHAFT.get(),CrystalEncasing.INFUSED_COG.get(),CrystalEncasing.INFUSED_LARGE_COG.get());
        for(int i=0;i<3;i++) for(var axis:Direction.Axis.values()) {
            var pos=h.absolutePos(new BlockPos(2+i*3,3+axis.ordinal()*3,2));
            var original=originals.get(i).defaultBlockState().setValue(BlockStateProperties.AXIS,axis);
            h.getLevel().setBlockAndUpdate(pos,original);
            var face=Direction.fromAxisAndDirection(axis,Direction.AxisDirection.POSITIVE);
            var hit=new BlockHitResult(Vec3.atCenterOf(pos),face,pos,false);
            ((EncasableBlock)original.getBlock()).tryEncase(original,h.getLevel(),pos,casing,player,InteractionHand.MAIN_HAND,hit);
            var state=h.getLevel().getBlockState(pos);
            h.assertTrue(state.is(wrapped.get(i)) && casing.getCount()==1,"Encasing must preserve item and select crystal variant");
            h.assertTrue(!state.canOcclude(),"Casing must remain transparent");
            var be=h.getLevel().getBlockEntity(pos);
            h.assertTrue(be!=null && be.getType().isValid(state),"Create entity must support the variant");
            var block=(IRotate)state.getBlock();
            boolean before=block.hasShaftTowards(h.getLevel(),pos,state,face);
            var context=new UseOnContext(h.getLevel(),player,InteractionHand.MAIN_HAND,new ItemStack(Items.STICK),hit);
            ((IWrenchable)state.getBlock()).onWrenched(state,context);
            var changed=h.getLevel().getBlockState(pos);
            h.assertTrue(block.hasShaftTowards(h.getLevel(),pos,changed,face)!=before,"Wrench must toggle axial connection");
            if(i!=0){
                var opposite=face.getOpposite();
                boolean front=!before,other=block.hasShaftTowards(h.getLevel(),pos,state,opposite);
                var wrench=new ItemStack(com.simibubi.create.AllItems.WRENCH.get());
                player.setItemInHand(InteractionHand.MAIN_HAND,wrench);
                for(var side:java.util.List.of(opposite,face,opposite)){
                    var toggle=new UseOnContext(h.getLevel(),player,InteractionHand.MAIN_HAND,wrench,hit.withDirection(side));
                    ((IWrenchable)changed.getBlock()).onWrenched(changed,toggle);
                    changed=h.getLevel().getBlockState(pos);
                    if(side==opposite)other=!other;else front=!front;
                    h.assertTrue(changed.is(wrapped.get(i))&&changed.getValue(BlockStateProperties.AXIS)==axis
                            &&block.hasShaftTowards(h.getLevel(),pos,changed,opposite)==other
                            &&block.hasShaftTowards(h.getLevel(),pos,changed,face)==front,
                            "Wrong cog shaft state after wrenching "+side);
                }
                player.setItemInHand(InteractionHand.MAIN_HAND,casing);
            }
            ((IWrenchable)changed.getBlock()).onSneakWrenched(changed,context);
            h.assertTrue(h.getLevel().getBlockState(pos).equals(original),"Unwrap must preserve original axis and component");
        }
        }
        h.succeed();
    }
}
