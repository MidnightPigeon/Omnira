package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.menu.CrystalProcessingTableMenu;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.*;
import com.mcmagic.omnira.mana.ManaState;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("omnira_spell_cast_matrix")
@PrefixGameTestTemplate(false)
public final class SpellCastMatrixTests {
    // One arena per shape. Each case uses the actual crystal item and its survival consumption path.
    private static final class Arena {
        final GameTestHelper h;
        final net.minecraft.server.level.ServerPlayer player;
        final SimpleContainer table=new SimpleContainer(9);
        final List<String> elements=new ArrayList<>(List.of("element_harm","element_healing","element_dissociation","element_construction","element_dark_mist","element_reload"));
        Runnable verify=()->{};
        Runnable prayerTick=()->{};
        final boolean beam;
        final int height;
        Arena(GameTestHelper h,String target,String shape,int row){
            height=6+row*9;
            this.h=h;player=AdvancedSpellGameTests.player(h);h.getLevel().addNewPlayer(player);
            if(!target.isEmpty())table.setItem(0,AdvancedSpellGameTests.item(target));
            if(!shape.isEmpty())table.setItem(1,AdvancedSpellGameTests.item(shape));
            beam=target.equals("unordered_element_cluster");
            if(beam)elements.clear();else for(var element:AdvancedElement.values())elements.add(element.id);
            if(beam)elements.add("");
        }
        void next(){
            var sequence=h.startSequence();
            for(String element:elements)for(String modifier:AdvancedSpellGameTests.MODS){
                sequence.thenExecute(()->start(element,modifier));
                if(modifier.equals("modifier_prayer"))sequence.thenExecuteFor(60,()->prayerTick.run());
                sequence.thenIdle(7).thenExecute(()->verify.run()).thenIdle(1);
            }
            sequence.thenExecute(player::discard).thenSucceed();
        }
        void start(String element,String modifier){
            var level=h.getLevel();var origin=h.absolutePos(new BlockPos(7,height,7));
            for(var pos:BlockPos.betweenClosed(origin.offset(-2,0,-2),origin.offset(2,3,4))){
                if(!level.isEmptyBlock(pos))level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
            }
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
                level.setBlockAndUpdate(origin.offset(x,-1,z),Blocks.BEDROCK.defaultBlockState());
            level.setBlockAndUpdate(origin.offset(0,1,4),Blocks.STONE.defaultBlockState());
            player.stopRiding();
            player.removeAllEffects();player.clearFire();player.setRemainingFireTicks(0);player.getInventory().clearContent();
            player.getAbilities().invulnerable=false;
            player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
            player.setHealth(player.getMaxHealth());player.invulnerableTime=0;
            player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            player.moveTo(origin.getX()+.5,origin.getY(),origin.getZ()+.5,0,0);
            player.setNoGravity(true);
            player.setData(ModAttachments.MANA,new ManaState(500,500));
            var target=h.spawn(EntityType.COW,new BlockPos(7,height,9));
            target.moveTo(player.getX(),player.getY()+.45,player.getZ()+2.2);target.setNoAi(true);target.setNoGravity(true);
            table.setItem(2,AdvancedSpellGameTests.item(modifier));
            if(!beam)table.setItem(4,AdvancedSpellGameTests.item(element));
            var crystal=CrystalProcessingTableMenu.previewCrystal(table);
            var pattern=crystal.get(ModDataComponents.SPELL_PATTERN);
            var start=player.position();
            String description=pattern.serializedName()+" / "+element+" / "+modifier;
            player.setItemInHand(InteractionHand.MAIN_HAND,crystal);
            var result=crystal.getItem().use(level,player,InteractionHand.MAIN_HAND);
            h.assertTrue(result.getResult().consumesAction(),description+" rejected target="+SpellCasting.target(player,12,true)+" alive="+player.isAlive()+" at "+player.position()+" target="+target.getBoundingBox());
            boolean prayer=modifier.equals("modifier_prayer");
            boolean copy=modifier.equals("modifier_solidification");
            // A headless ServerPlayer has no network connection ticking its movement/PlayerTickEvent.
            // Drive the same handler on real server ticks for the complete channel duration.
            if(prayer){
                int started=player.tickCount;
                int[] elapsed={0};
                prayerTick=()->{
                    player.tickCount=Math.max(player.tickCount,started+(++elapsed[0]));
                    AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
                };
            }
            verify=()->{
                if(beam && !copy)ChaosBeam.stop(player);
                h.assertTrue(crystal.isEmpty(),description+" incomplete, distance moved="+player.position().distanceTo(start)+" hp="+player.getHealth()+" age="+player.tickCount+" praying="+AdvancedModifiers.praying(player)+" effects="+player.getActiveEffects());
                if(copy){
                    boolean found=false;
                    for(var drop:level.getEntitiesOfClass(com.mcmagic.omnira.spell.CondensedCrystal.class,new AABB(origin).inflate(4))){
                        var stack=drop.getItem();
                        if(!stack.has(ModDataComponents.SPELL_PATTERN))continue;
                        var keys=SpellPayload.of(stack).keywords();
                        if(!keys.contains("modifier_solidification") && stack.get(ModDataComponents.SPELL_PATTERN).equals(pattern))found=true;
                    }
                    h.assertTrue(found,description+" missing usable copy");
                }
                AdvancedForms.endOwnedEffects(player);player.stopRiding();target.discard();
                for(var e:level.getEntitiesOfClass(Entity.class,new AABB(origin).inflate(8),e->!(e instanceof net.minecraft.world.entity.player.Player)))e.discard();
            };
        }
    }
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_earth_microcore_direct(GameTestHelper h){new Arena(h,"earth_microcore","",0).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_earth_microcore_earth_microcore(GameTestHelper h){new Arena(h,"earth_microcore","earth_microcore",1).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_earth_microcore_water_microcore(GameTestHelper h){new Arena(h,"earth_microcore","water_microcore",2).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_earth_microcore_fire_microcore(GameTestHelper h){new Arena(h,"earth_microcore","fire_microcore",3).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_earth_microcore_air_microcore(GameTestHelper h){new Arena(h,"earth_microcore","air_microcore",4).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_water_microcore_direct(GameTestHelper h){new Arena(h,"water_microcore","",5).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_water_microcore_earth_microcore(GameTestHelper h){new Arena(h,"water_microcore","earth_microcore",6).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_water_microcore_water_microcore(GameTestHelper h){new Arena(h,"water_microcore","water_microcore",7).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_water_microcore_fire_microcore(GameTestHelper h){new Arena(h,"water_microcore","fire_microcore",8).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_water_microcore_air_microcore(GameTestHelper h){new Arena(h,"water_microcore","air_microcore",9).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_fire_microcore_direct(GameTestHelper h){new Arena(h,"fire_microcore","",10).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_fire_microcore_earth_microcore(GameTestHelper h){new Arena(h,"fire_microcore","earth_microcore",11).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_fire_microcore_water_microcore(GameTestHelper h){new Arena(h,"fire_microcore","water_microcore",12).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_fire_microcore_fire_microcore(GameTestHelper h){new Arena(h,"fire_microcore","fire_microcore",13).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_fire_microcore_air_microcore(GameTestHelper h){new Arena(h,"fire_microcore","air_microcore",14).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_air_microcore_direct(GameTestHelper h){new Arena(h,"air_microcore","",15).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_air_microcore_earth_microcore(GameTestHelper h){new Arena(h,"air_microcore","earth_microcore",16).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_air_microcore_water_microcore(GameTestHelper h){new Arena(h,"air_microcore","water_microcore",17).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_air_microcore_fire_microcore(GameTestHelper h){new Arena(h,"air_microcore","fire_microcore",18).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_air_microcore_air_microcore(GameTestHelper h){new Arena(h,"air_microcore","air_microcore",19).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_time_microcore_direct(GameTestHelper h){new Arena(h,"time_microcore","",20).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_space_microcore_direct(GameTestHelper h){new Arena(h,"space_microcore","",21).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_spell_convergence_direct(GameTestHelper h){new Arena(h,"compound_form_convergence","",22).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_spell_aegis_direct(GameTestHelper h){new Arena(h,"compound_form_aegis","",23).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_spell_sanctuary_direct(GameTestHelper h){new Arena(h,"compound_form_sanctuary","",24).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_spell_etching_direct(GameTestHelper h){new Arena(h,"compound_form_etching","",25).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_random_unordered_element_cluster(GameTestHelper h){new Arena(h,"","unordered_element_cluster",26).next();}
    @GameTest(template="spell_arena",timeoutTicks=9000) public static void case_unordered_element_cluster_unordered_element_cluster(GameTestHelper h){new Arena(h,"unordered_element_cluster","unordered_element_cluster",27).next();}
}
