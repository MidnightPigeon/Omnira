package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.menu.CrystalProcessingTableMenu;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("omnira_advanced_spells")
@PrefixGameTestTemplate(false)
public final class AdvancedSpellGameTests {
    @GameTest(template="spell_arena")
    public static void legacyRuneStacks(GameTestHelper h) {
        for(var pair:List.of(
                List.of("sharp_breath","element_harm"),
                List.of("healing_dew","element_healing"),
                List.of("dissociation_thread","element_dissociation"),
                List.of("construction_matrix","element_construction"),
                List.of("amplification_star","modifier_enhancement"),
                List.of("lingering_thread","modifier_delay"),
                List.of("infusion_bud","modifier_infusion"),
                List.of("holy_halo","modifier_holy"),
                List.of("life_drain_origin","element_dark_mist"),
                List.of("miniature_world","element_reload"))){
            var oldId=pair.getFirst();
            var newId=pair.getLast();
            var tag=new net.minecraft.nbt.CompoundTag();
            tag.putString("id","omnira:"+oldId);
            tag.putInt("count",3);
            var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),tag);
            h.assertTrue(restored.getCount()==3 && BuiltInRegistries.ITEM.getKey(restored.getItem()).getPath().equals(newId),
                    "Legacy rune failed to migrate: "+oldId);
            var inputs=new SimpleContainer(9);
            inputs.setItem(0,item("earth_microcore"));
            boolean element=CrystalProcessingTableMenu.isElement(restored);
            h.assertTrue(element || CrystalProcessingTableMenu.isModifier(restored),"Legacy rune rejected: "+oldId);
            inputs.setItem(element?4:2,restored.copyWithCount(1));
            if(!element)inputs.setItem(4,item("element_harm"));
            var crystal=CrystalProcessingTableMenu.previewCrystal(inputs);
            var expected=SpellPayload.of(crystal);
            h.assertTrue(crystal.has(ModDataComponents.SPELL_PATTERN)&&expected.effects().size()==1,
                    "Cannot write crystal with "+oldId);
            inputs.setItem(element?4:2,item(newId));
            h.assertTrue(ItemStack.matches(crystal,CrystalProcessingTableMenu.previewCrystal(inputs)),"Legacy crystal differs: "+oldId);
        }
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void legacyComponentNames(GameTestHelper h) {
        for (var id : List.of("spell_heavy_strike", "spell_prayer", "spell_aegis")) {
            var current = item(ModRegistryAliases.currentComponentId(id));
            h.assertTrue(!current.isEmpty() && item(id).is(current.getItem()), "Missing item alias for " + id);
        }
        var saved = com.google.gson.JsonParser.parseString("""
                {"base_cost":40,"effects":[{"healing":false,"amplifier":0,"duration":0,
                "operation":"spell_heavy_strike"}],"keywords":["spell_heavy_strike","spell_prayer"]}
                """);
        var payload = SpellPayload.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, saved).getOrThrow();
        h.assertTrue(payload.effects().getFirst().operation().equals(AdvancedElement.HEAVY_STRIKE.id)
                && payload.keywords().equals(List.of("element_heavy_strike", "modifier_prayer")),
                "Existing crystal lost its element or modifier");
        h.succeed();
    }
    static ItemStack item(String id){if(id.isEmpty())return ItemStack.EMPTY;return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("omnira",id)).getDefaultInstance();}
    static final List<String> MODS=List.of("","modifier_enhancement","modifier_infusion","modifier_holy","modifier_delay",
            "modifier_mana_affinity","modifier_overload","modifier_reprise","modifier_illumination","modifier_breakthrough","modifier_buildup","modifier_judgment","modifier_solidification","modifier_prayer","modifier_discernment");
    static net.minecraft.server.level.ServerPlayer player(GameTestHelper h){
        return player(h,"branch-test");
    }
    static net.minecraft.server.level.ServerPlayer player(GameTestHelper h,String name){
        var p=BranchAdvancementGameTests.player(h,name);
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        try {
            var protection=net.minecraft.server.level.ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            protection.setAccessible(true);
            protection.setInt(p,0);
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
        p.setPos(h.absolutePos(new BlockPos(5,3,5)).getCenter());return p;
    }
    private static SpellPayload payload(AdvancedElement e,int strength,int infusion){
        return new SpellPayload(40,0,List.of(SpellEffect.utility(e.id,strength,0,infusion)),List.of(e.id));
    }
    @GameTest(template="spell_arena") public static void authoringCrossProduct(GameTestHelper h){
        var forms=new ArrayList<String[]>();var primary=List.of("earth_microcore","water_microcore","fire_microcore","air_microcore");
        for(var target:primary){
            forms.add(new String[]{target,""});
            for(var shape:primary)forms.add(new String[]{target,shape});
        }
        for(var key:List.of("time_microcore","space_microcore","compound_form_convergence","compound_form_aegis","compound_form_sanctuary","compound_form_etching"))forms.add(new String[]{key,""});
        forms.add(new String[]{"","unordered_element_cluster"});
        var elements=new ArrayList<>(List.of("element_harm","element_healing","element_dissociation","element_construction","element_dark_mist","element_reload"));
        for(var e:AdvancedElement.values())elements.add(e.id);
        var inv=new SimpleContainer(9);
        for(var form:forms){
            inv.setItem(0,form[0].isEmpty()?ItemStack.EMPTY:item(form[0]));inv.setItem(1,form[1].isEmpty()?ItemStack.EMPTY:item(form[1]));
            for(var element:elements){
                inv.setItem(4,item(element));h.assertTrue(CrystalProcessingTableMenu.isElement(inv.getItem(4)),element);
                for(var modifier:MODS){
                    inv.setItem(2,item(modifier));
                    var crystal=CrystalProcessingTableMenu.previewCrystal(inv);
                    var value=SpellPayload.of(crystal);
                    h.assertTrue(crystal.has(ModDataComponents.SPELL_PATTERN)&&value.effects().size()==1,"Lost effect "+element+" / "+modifier+" / "+form[0]);
                    if(AdvancedModifiers.isModifier(modifier))h.assertTrue(value.keywords().contains(modifier),"Lost modifier "+modifier);
                    if(AdvancedElement.of(element)!=null)h.assertTrue(value.effects().getFirst().operation().equals(element),element);
                }
            }
        }
        inv.setItem(0,item("unordered_element_cluster"));inv.setItem(1,item("unordered_element_cluster"));inv.setItem(4,ItemStack.EMPTY);
        for(var modifier:MODS){
            inv.setItem(2,item(modifier));if(!modifier.isEmpty())h.assertTrue(CrystalProcessingTableMenu.validChaosSlot(inv,2,inv.getItem(2)),modifier);
            h.assertTrue(CrystalProcessingTableMenu.previewCrystal(inv).get(ModDataComponents.SPELL_PATTERN).chaosTheory(),"Lost beam");
        }
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void actualSelfCastAndDuplicateModifiers(GameTestHelper h){
        var p=player(h);var inv=new SimpleContainer(9);inv.setItem(0,item("water_microcore"));inv.setItem(4,item("element_shadow_execution"));
        inv.setItem(2,item("modifier_breakthrough"));inv.setItem(3,item("modifier_breakthrough"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(inv);var payload=SpellPayload.of(crystal);
        h.assertTrue(payload.effects().getFirst().enhancement()==4 && AdvancedModifiers.cost(payload)==payload.baseCost()*1.25,"Breakthrough stacked twice");
        p.setHealth(p.getMaxHealth());float before=p.getHealth();
        h.assertTrue(SpellCasting.cast(p,crystal.get(ModDataComponents.SPELL_PATTERN),payload,1),"Self cast failed");
        h.assertTrue(p.getHealth()==before-16,"Shadow execution did not use four enhancements: "+p.getHealth());
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void sanctuaryAndShield(GameTestHelper h){
        var p=player(h);p.setHealth(3);
        var payload=payload(AdvancedElement.FULL_RESTORE,0,0);
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.SANCTUARY,payload,1,SpellCasting.Modifiers.NONE),"Sanctuary failed");
        var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));cow.setNoAi(true);cow.setNoGravity(true);cow.setHealth(2);
        h.assertTrue(Aegis.open(p,payload,1) && !Aegis.open(p,payload,1),"Duplicate shield");
        h.runAtTickTime(62,()->{h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Timed sanctuary pulse missed");h.succeed();});
    }
    @GameTest(template="spell_arena") public static void shieldInterceptsFiveSeparateHits(GameTestHelper h){
        var p=player(h);h.getLevel().addNewPlayer(p);
        p.setHealth(2);
        h.assertTrue(Aegis.open(p,payload(AdvancedElement.FULL_RESTORE,0,0),1),"Shield creation failed");
        var shield=Aegis.active(p);
        for(int i=1;i<=4;i++){
            if(i%2==0)p.hurt(p.damageSources().magic(),6);
            else shield.hurt(p.damageSources().playerAttack(p),1);
            h.assertTrue(shield.hits()==i && p.getHealth()==p.getMaxHealth(),"Shield missed charge "+i);
        }
        shield.hurt(p.damageSources().playerAttack(p),1);
        h.assertTrue(Aegis.active(p)==null && shield.isRemoved(),"Fifth hit failed to break shield");
        p.discard();h.succeed();
    }
    @GameTest(template="spell_arena") public static void materialElementInteractions(GameTestHelper h){
        var p=player(h);
        var pos=h.absolutePos(new BlockPos(6,3,5));
        var level=h.getLevel();
        for(var modifier:MODS){
            var inv=new SimpleContainer(9);inv.setItem(0,item("air_microcore"));inv.setItem(2,item(modifier));
            for(var element:AdvancedElement.values()){
                inv.setItem(4,item(element.id));
                var payload=SpellPayload.of(CrystalProcessingTableMenu.previewCrystal(inv));
                var effect=payload.effects().getFirst();
                var target=h.spawn(EntityType.COW,new BlockPos(6,4,5));
                target.setNoAi(true);target.setHealth(element==AdvancedElement.DISSECTION?1:5);
                target.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STICK));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING,100));
                float health=target.getHealth();
                ElementDelivery.deliver(p,p,target,payload,1,false);
                String name=element+" / "+modifier;
                switch(element){
                    case LIFE_SIPHON -> h.assertTrue(effect.delay()>0?target.hasEffect(MobEffects.POISON):target.getHealth()<health,name);
                    case SHADOW_EXECUTION,HEAVY_STRIKE -> h.assertTrue(target.getHealth()<health,name);
                    case SHATTER -> h.assertTrue(target.getMainHandItem().isEmpty() && target.getHealth()<health,name);
                    case ANNIHILATION,BANISHMENT -> h.assertTrue(target.isRemoved(),name);
                    case FULL_RESTORE -> h.assertTrue(target.getHealth()==target.getMaxHealth(),name);
                    case CLEANSE -> h.assertTrue(!target.hasEffect(MobEffects.GLOWING),name);
                    case CRYSTALLIZATION -> h.assertTrue(target.hasEffect(MobEffects.REGENERATION),name);
                    case DISSECTION -> h.assertTrue(!target.isAlive(),name);
                    case DISSIPATION -> h.assertTrue(target.hasEffect(ModEffects.LIFE_EBB),name);
                    default -> h.assertTrue(target.getHealth()==health,name);
                }
                target.discard();
                if(element==AdvancedElement.INTACT_HARVEST || element==AdvancedElement.CRYSTALLIZATION || element==AdvancedElement.ANNIHILATION){
                    level.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST.defaultBlockState());
                    UtilitySpellEffects.applyBlock(effect,p,pos,net.minecraft.core.Direction.UP,pos.above());
                    h.assertTrue(!level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST),name+" block");
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void etchingStraightensOnlyTheCompletedLeg(GameTestHelper h){
        var origin=net.minecraft.world.phys.Vec3.ZERO;
        var first=origin.add(1,0,0);
        var bend=first.add(.6,0,0);
        var turn=bend.add(.4,0,.4);
        var tip=turn.add(0,0,.6);
        var trail=new EtchingTrail(origin);
        trail.connect(first);
        trail.sample(bend);
        trail.sample(turn);
        h.assertTrue(trail.sample(tip).equals(List.of(origin,first,bend,turn,tip)),"Pursuit lost its curved flight path");
        trail.connect(tip);
        var outgoing=tip.add(.3,0,.2);
        h.assertTrue(trail.sample(outgoing).equals(List.of(origin,first,tip,tip,outgoing)),
                "Contact must discard old bends and start interpolation at the new node");
        h.succeed();
    }

    @GameTest(template="spell_arena") public static void etchingLaunchesFromBodyMidplane(GameTestHelper h){
        var p=player(h);
        double y=p.getBoundingBox().getCenter().y;
        var targets=new java.util.ArrayList<net.minecraft.world.entity.animal.Chicken>();
        for(int i=0;i<3;i++){
            var bird=h.spawn(EntityType.CHICKEN,new BlockPos(7,3,5));
            bird.setNoAi(true);bird.setNoGravity(true);
            double angle=i*Math.PI/2;
            bird.moveTo(p.getX()+1.8*Math.cos(angle),y-.35+(i-1)*.9,p.getZ()+1.8*Math.sin(angle));
            bird.setHealth(1);targets.add(bird);
        }
        AdvancedForms.cast(p,SpellPattern.Mode.ETCHING,payload(AdvancedElement.FULL_RESTORE,0,0),1,SpellCasting.Modifiers.NONE);
        h.runAtTickTime(15,()->{
            h.assertTrue(targets.get(1).getHealth()==targets.get(1).getMaxHealth(),"Central cross-section missed");
            h.assertTrue(targets.get(0).getHealth()==1 && targets.get(2).getHealth()==1,"Initial lines left the body midplane");h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void etchingAndSolidificationAddBeforeDiscount(GameTestHelper h){
        var p=player(h);
        var slots=new SimpleContainer(9);
        slots.setItem(0,item("compound_form_etching"));slots.setItem(2,item("modifier_solidification"));
        slots.setItem(3,item("modifier_mana_affinity"));slots.setItem(4,item("element_full_restore"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(slots);
        var mana=p.getData(ModAttachments.MANA);
        double cost=SpellPayload.of(crystal).baseCost()*2.5;
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;p.setItemInHand(hand,crystal);
        p.setData(ModAttachments.MANA,mana.withCurrent(cost-1));
        h.assertTrue(!p.gameMode.useItem(p,h.getLevel(),crystal,hand).consumesAction() && !crystal.isEmpty()
                && p.getData(ModAttachments.MANA).current()==cost-1,"Underfunded cast spent resources");
        p.setData(ModAttachments.MANA,mana.withCurrent(cost));
        h.assertTrue(p.gameMode.useItem(p,h.getLevel(),crystal,hand).consumesAction() && p.getData(ModAttachments.MANA).current()==0,
                "Internal percentages must sum to 250%");
        h.succeed();
    }
    @GameTest(template="spell_arena",timeoutTicks=75) public static void etchingStaffChargesDoubleAndLinksThroughWalls(GameTestHelper h){
        var p=player(h);p.setNoGravity(true);
        var slots=new SimpleContainer(9);
        slots.setItem(0,item("compound_form_etching"));slots.setItem(4,item("element_full_restore"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(slots);
        var grid=new ItemStack(ModItems.BASIC_CRYSTAL_GRID.get());
        grid.set(net.minecraft.core.component.DataComponents.CONTAINER,net.minecraft.world.item.component.ItemContainerContents.fromItems(List.of(crystal)));
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio("crystal_grid",0,grid);
        var staff=com.mcmagic.omnira.item.staff.StaffAssembly.basic().create();
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;p.setItemInHand(hand,staff);
        var first=h.spawn(EntityType.COW,new BlockPos(8,3,5));
        var next=h.spawn(EntityType.COW,new BlockPos(11,3,7));
        first.moveTo(p.position().add(3,0,0));next.moveTo(p.position().add(6,0,2));
        for(var cow:List.of(first,next)){cow.setNoGravity(true);cow.setNoAi(true);cow.setHealth(1);}
        for(int x:new int[]{1,4})for(int y=0;y<3;y++)for(int z=-2;z<=3;z++)
            h.getLevel().setBlockAndUpdate(p.blockPosition().offset(x,y,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var mana=p.getData(ModAttachments.MANA);
        var context=com.mcmagic.omnira.item.staff.StaffCastContext.capture(p,staff);
        double expected=com.mcmagic.omnira.mana.ManaCosts.cost(2.0*SpellPayload.of(crystal).baseCost(),1,context.reduction());
        h.assertTrue(p.gameMode.useItem(p,h.getLevel(),staff,hand).consumesAction(),"Staff rejected Etching");
        h.assertTrue(mana.current()-p.getData(ModAttachments.MANA).current()==expected,"Incorrect Etching mana debit");
        h.runAtTickTime(24,()->h.assertTrue(first.getHealth()==first.getMaxHealth() && next.getHealth()==1,"Initial line failed to cross the first wall"));
        h.runAtTickTime(59,()->{h.assertTrue(next.getHealth()==next.getMaxHealth(),"Seeking line failed to cross the second wall");AdvancedForms.endOwnedEffects(p);h.succeed();});
    }
    @GameTest(template="spell_arena",timeoutTicks=85) public static void etchingFollowsMovingPrey(GameTestHelper h){
        var p=player(h);
        var first=h.spawn(EntityType.COW,new BlockPos(6,3,5));
        first.setNoAi(true);first.setNoGravity(true);first.moveTo(p.position().add(1.5,0,0));first.setHealth(1);
        var prey=h.spawn(EntityType.COW,new BlockPos(9,3,6));
        prey.setNoAi(true);prey.setNoGravity(true);prey.moveTo(p.position().add(5,0,1.25));prey.setHealth(1);
        AdvancedForms.cast(p,SpellPattern.Mode.ETCHING,payload(AdvancedElement.FULL_RESTORE,0,0),1,SpellCasting.Modifiers.NONE);
        h.runAtTickTime(18,()->h.assertTrue(first.getHealth()==first.getMaxHealth() && prey.getHealth()==1,"Invalid pursuit setup"));
        for(int tick=19;tick<=33;tick++){
            double offset=1.25-(tick-18)*.14;
            h.runAtTickTime(tick,()->prey.moveTo(p.position().add(5,0,offset)));
        }
        h.runAtTickTime(62,()->{h.assertTrue(prey.getHealth()==prey.getMaxHealth(),"Line missed the moving second target");h.succeed();});
    }
    @GameTest(template="spell_arena",timeoutTicks=430) public static void etchingClockStopsAfterNinePulses(GameTestHelper h){
        var p=player(h);
        // The fully extended lines reach 60 blocks, beyond the spacing of adjacent GameTests.
        p.setPos(p.position().add(0,80,0));
        var cow=h.spawn(EntityType.COW,new BlockPos(7,3,5));cow.setNoAi(true);cow.setNoGravity(true);
        cow.moveTo(p.getX()+1.5,p.getY(),p.getZ());cow.setHealth(1);p.setHealth(4);
        var spell=new SpellPayload(40,0,List.of(SpellEffect.utility(AdvancedElement.FULL_RESTORE.id,0,0,0)),List.of("modifier_reprise"));
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.ETCHING,spell,1,SpellCasting.Modifiers.NONE),"Etching failed");
        h.runAtTickTime(14,()->{h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"First contact missed");cow.setHealth(2);});
        h.runAtTickTime(35,()->h.assertTrue(cow.getHealth()==2,"Second set of lines struck an existing link"));
        for(int i=1;i<=9;i++)h.runAtTickTime(i*40+3,()->{
            h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Periodic pulse missing");cow.setHealth(2);
        });
        h.runAtTickTime(404,()->{
            h.assertTrue(cow.getHealth()==2 && p.getHealth()==4,"Extra terminal pulse or caster hit");
            h.assertTrue(!p.isNoGravity(),"Suspension leaked after completion");h.succeed();
        });
    }
    @GameTest(template="spell_arena",timeoutTicks=325) public static void sanctuaryIncludesFinalPulse(GameTestHelper h){
        var p=player(h);var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));cow.setNoAi(true);cow.setNoGravity(true);
        cow.moveTo(p.position().add(4.9,0,0));cow.setHealth(2);
        var below=h.spawn(EntityType.COW,new BlockPos(5,1,6));below.setNoAi(true);below.setNoGravity(true);below.setHealth(2);
        var spell=payload(AdvancedElement.FULL_RESTORE,0,0);
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.SANCTUARY,spell,1,SpellCasting.Modifiers.NONE),"Cast failed");
        h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Immediate pulse missed");cow.setHealth(2);
        for(int i=1;i<=5;i++)h.runAtTickTime(i*60+3,()->{
            h.assertTrue(cow.getHealth()==cow.getMaxHealth() && below.getHealth()==2,"Hemisphere pulse failed");cow.setHealth(2);
        });
        h.runAtTickTime(308,h::succeed);
    }
    @GameTest(template="spell_arena") public static void failedExecutionCannotReprise(GameTestHelper h){
        var p=player(h);p.setXRot(0);p.setYRot(0);
        var cow=h.spawn(EntityType.COW,new BlockPos(5,3,8));cow.setNoAi(true);cow.setNoGravity(true);
        cow.moveTo(p.position().add(0,.5,3));
        var spell=new SpellPayload(40,0,List.of(SpellEffect.utility(AdvancedElement.DISSECTION.id,0,0,0)),List.of("modifier_reprise"));
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.CONVERGENCE,spell,1,SpellCasting.Modifiers.NONE),"No target");
        h.runAtTickTime(12,()->{h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Unexpected primary hit");cow.setHealth(.5F);});
        h.runAtTickTime(30,()->{h.assertTrue(cow.isAlive(),"Failed execution replayed");h.succeed();});
    }
    @GameTest(template="spell_arena") public static void failedPlacementCannotReprise(GameTestHelper h){
        var p=player(h);
        var pos=h.absolutePos(new BlockPos(7,3,7));
        var level=h.getLevel();
        level.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos.above(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var spell=new SpellPayload(40,0,List.of(SpellEffect.utility(AdvancedElement.BEDROCK_SPELL.id,0,0,0)),List.of("modifier_reprise"));
        SpellCasting.applyDirectBlock(p,spell,1,1,pos,net.minecraft.core.Direction.UP,pos.above());
        level.removeBlock(pos.above(),false);
        h.runAtTickTime(24,()->{h.assertTrue(level.isEmptyBlock(pos.above()),"Blocked placement replayed");h.succeed();});
    }
    @GameTest(template="spell_arena") public static void mixedRepriseKeepsOnlyTriggeredElements(GameTestHelper h){
        var p=player(h);
        var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));
        cow.setNoAi(true);cow.setNoGravity(true);cow.setHealth(5);
        var spell=new SpellPayload(40,0,List.of(SpellEffect.utility(AdvancedElement.DISSECTION.id,0,0,0),
                SpellEffect.utility(AdvancedElement.FULL_RESTORE.id,0,0,0)),List.of("modifier_reprise"));
        var triggered=ElementDelivery.deliver(p,p,cow,spell,1,false);
        h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Initial heal failed");
        ElementDelivery.reprise(p,cow,triggered,1,1,cow.getBoundingBox().getCenter(),false);
        cow.setHealth(.5F);
        h.runAtTickTime(24,()->{h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Successful heal or failed execution replayed incorrectly");h.succeed();});
    }
    @GameTest(template="spell_arena") public static void sanctuaryGlowsAndHealsFriendlyTarget(GameTestHelper h){
        var p=player(h);var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));cow.setHealth(2);
        var spell=new SpellPayload(40,0,List.of(SpellEffect.utility(AdvancedElement.FULL_RESTORE.id,0,0,0)),List.of("holy"));
        AdvancedForms.cast(p,SpellPattern.Mode.SANCTUARY,spell,1,SpellCasting.Modifiers.NONE);
        h.assertTrue(cow.getHealth()==cow.getMaxHealth() && cow.hasEffect(MobEffects.GLOWING),"Missing friendly holy pulse");
        for(var e:List.of(AdvancedElement.CLEANSE,AdvancedElement.INTACT_HARVEST,AdvancedElement.BANISHMENT,AdvancedElement.BEDROCK_SPELL))
            h.assertTrue(!payload(e,0,0).hasHarm(),"Incorrect damage marker: "+e);
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void convergenceSplitsWedgesByRecipient(GameTestHelper h){
        var p=player(h);p.setXRot(0);p.setYRot(0);
        var cow=h.spawn(EntityType.COW,new BlockPos(5,3,8));
        cow.setNoAi(true);cow.setNoGravity(true);cow.moveTo(p.position().add(0,.5,3));
        cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(40);cow.setHealth(40);
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.CONVERGENCE,payload(AdvancedElement.SHADOW_EXECUTION,0,0),1,SpellCasting.Modifiers.NONE),"No target");
        var blocker=h.spawn(EntityType.COW,new BlockPos(6,3,8));
        blocker.setNoAi(true);blocker.setNoGravity(true);blocker.moveTo(cow.position().add(1,0,0));
        h.runAtTickTime(8,()->{
            h.assertTrue(cow.getHealth()==32 && blocker.getHealth()==blocker.getMaxHealth()-4,
                    "Expected two wedges on target and one on interceptor: "+cow.getHealth()+", "+blocker.getHealth());
            h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void etchingRetargetsAfterInitialLineClaimsPrey(GameTestHelper h){
        var p=player(h);var start=p.position();
        var anchor=h.spawn(EntityType.COW,new BlockPos(6,3,5));
        anchor.setNoAi(true);anchor.setNoGravity(true);anchor.moveTo(start.add(2,0,0));
        var prey=h.spawn(EntityType.COW,new BlockPos(6,3,6));
        prey.setNoAi(true);prey.setNoGravity(true);prey.moveTo(start.add(3,0,1.3));prey.setHealth(1);
        var other=h.spawn(EntityType.COW,new BlockPos(8,3,6));
        other.setNoAi(true);other.setNoGravity(true);other.moveTo(start.add(4,0,1.3));other.setHealth(1);
        AdvancedForms.cast(p,SpellPattern.Mode.ETCHING,payload(AdvancedElement.FULL_RESTORE,0,0),1,SpellCasting.Modifiers.NONE);
        h.runAtTickTime(14,()->prey.moveTo(start.add(0,0,1.5)));
        h.runAtTickTime(16,()->h.assertTrue(prey.getHealth()==prey.getMaxHealth(),"Initial line failed to claim tracked target"));
        h.runAtTickTime(35,()->{
            h.assertTrue(other.getHealth()==other.getMaxHealth(),"Seeker failed to redirect to the next target");
            AdvancedForms.endOwnedEffects(p);h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void etchingHitsInitialShaftWhileSuspended(GameTestHelper h){
        var p=player(h);p.setDeltaMovement(0,-1.1,0);p.fallDistance=10;
        var start=p.position();
        AdvancedForms.cast(p,SpellPattern.Mode.ETCHING,payload(AdvancedElement.FULL_RESTORE,0,0),1,SpellCasting.Modifiers.NONE);
        h.assertTrue(AdvancedForms.suspended(p) && p.getDeltaMovement().lengthSqr()==0 && p.fallDistance==0,"Fall not arrested on cast");
        h.runAtTickTime(30,()->{
            var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));
            cow.setNoAi(true);cow.setNoGravity(true);cow.moveTo(start.add(1.5,0,0));cow.setHealth(1);
            h.runAtTickTime(34,()->{
                h.assertTrue(cow.getHealth()==cow.getMaxHealth(),"Target entering extended shaft missed");
                AdvancedForms.endOwnedEffects(p);
                h.assertTrue(!AdvancedForms.suspended(p) && !AdvancedForms.suspended(cow),"Suspension leaked after ending");
                h.succeed();
            });
        });
    }
    @GameTest(template="spell_arena") public static void convergenceDamageIsOneTripleHit(GameTestHelper h){
        var p=player(h);p.setXRot(0);p.setYRot(0);
        var cow=h.spawn(EntityType.COW,new BlockPos(5,3,8));cow.setNoAi(true);cow.setNoGravity(true);
        cow.moveTo(p.position().add(0,.5,3));cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(40);
        cow.setHealth(40);
        h.assertTrue(AdvancedForms.cast(p,SpellPattern.Mode.CONVERGENCE,payload(AdvancedElement.SHADOW_EXECUTION,0,0),1,SpellCasting.Modifiers.NONE),"No target");
        h.runAtTickTime(8,()->{h.assertTrue(cow.getHealth()==28,"Three wedges should cause one 12-damage hit, got "+cow.getHealth());h.succeed();});
    }
    @GameTest(template="spell_arena") public static void poisonSiphonsOnlyActualHealthLost(GameTestHelper h){
        var p=player(h);h.getLevel().addNewPlayer(p);p.setHealth(3);
        var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));cow.setNoAi(true);
        var spell=SpellEffect.utility(AdvancedElement.LIFE_SIPHON.id,0,1,0);
        spell.apply(p,p,cow,1,false);
        h.runAtTickTime(3,()->{
            h.assertTrue(p.getHealth()==3.5F && cow.getHealth()==cow.getMaxHealth()-1,"Poison pulse did not leech half a heart point");
            p.discard();h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void selfBurstCountsShellAndProtectedBearer(GameTestHelper h){
        var p=player(h);h.getLevel().addNewPlayer(p);
        var shellPayload=payload(AdvancedElement.FULL_RESTORE,0,0);
        h.assertTrue(Aegis.open(p,shellPayload,1),"Shield missing");
        var shell=Aegis.active(p);
        SpellCasting.burst(h.getLevel(),p,1,new SpellPayload(30,0,List.of(new SpellEffect(false,1,0))),p.getBoundingBox().getCenter(),false);
        h.assertTrue(shell.hits()==2 && p.getHealth()==p.getMaxHealth(),"Self burst count "+shell.hits());
        p.discard();h.succeed();
    }
    @GameTest(template="spell_arena") public static void banishmentRestoresOnlyVacantBlocks(GameTestHelper h){
        var level=h.getLevel();var p=player(h);var base=h.absolutePos(new BlockPos(6,3,5));
        var chest=net.minecraft.world.level.block.Blocks.CHEST;
        var stone=net.minecraft.world.level.block.Blocks.STONE;
        level.setBlockAndUpdate(base,chest.defaultBlockState());
        ((net.minecraft.world.Container)level.getBlockEntity(base)).setItem(0,new ItemStack(Items.EMERALD,7));
        level.setBlockAndUpdate(base.east(),stone.defaultBlockState());
        Banishment.block(level,base,5);Banishment.block(level,base.east(),5);
        level.setBlockAndUpdate(base.east(),net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState());
        var cow=h.spawn(EntityType.COW,new BlockPos(7,4,4));cow.setNoGravity(true);cow.setNoAi(true);cow.setHealth(4);
        var id=cow.getUUID();var origin=cow.position();Banishment.entity(p,cow,5);
        h.assertTrue(level.isEmptyBlock(base) && cow.isRemoved(),"Banishment failed");
        h.runAtTickTime(8,()->{
            h.assertTrue(level.getBlockState(base).is(chest) && ((net.minecraft.world.Container)level.getBlockEntity(base)).getItem(0).getCount()==7,"Inventory was lost");
            h.assertTrue(level.getBlockState(base.east()).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK),"Occupied return overwrote block");
            h.assertTrue(level.getEntity(id) instanceof LivingEntity returned && returned.getHealth()==4 && returned.position().distanceTo(origin)<.01,"Entity return lost identity or position");
            h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void combinedModifierAndElementPairs(GameTestHelper h){
        var table=new SimpleContainer(9);table.setItem(0,item("water_microcore"));
        var elements=new ArrayList<>(List.of("element_harm","element_healing","element_dissociation","element_construction","element_dark_mist","element_reload"));
        for(var element:AdvancedElement.values())elements.add(element.id);
        for(var left:elements)for(var right:elements){
            table.setItem(4,item(left));table.setItem(5,item(right));
            for(int i=0;i<MODS.size();i++)for(int k=i;k<MODS.size();k++){
                String first=MODS.get(i),second=MODS.get(k);
                table.setItem(2,item(first));table.setItem(3,item(second));
                var payload=SpellPayload.of(CrystalProcessingTableMenu.previewCrystal(table));
                h.assertTrue(payload.effects().size()==(left.equals(right)?1:2),"Lost or repeated authored elements");
                if(AdvancedElement.of(left)!=null)h.assertTrue(payload.effects().getFirst().operation().equals(left),"Reordered "+left);
                if(AdvancedElement.of(right)!=null)h.assertTrue(payload.effects().getLast().operation().equals(right),"Reordered "+right);
                double expected=payload.baseCost();
                for(var key:new java.util.HashSet<>(List.of(first,second)))expected+=payload.baseCost()*switch(key){
                    case "modifier_mana_affinity"->-.5;case "modifier_overload"->.5;case "modifier_breakthrough"->.25;
                    case "modifier_solidification"->1;case "modifier_prayer"->-.25;default->0;
                };
                h.assertTrue(AdvancedModifiers.cost(payload)==expected,"Incorrect combined cost "+first+" + "+second);
            }
        }
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void dissectionRollsLootAndDeathOnce(GameTestHelper h){
        var p=player(h);
        for(int infusion=0;infusion<=3;infusion++){
            var cow=h.spawn(EntityType.COW,new BlockPos(3+infusion*4,3,4));
            var data=new net.minecraft.nbt.CompoundTag();cow.addAdditionalSaveData(data);
            data.putString("DeathLootTable","omnira:tests/predator");cow.readAdditionalSaveData(data);
            cow.setHealth(2);var effect=SpellEffect.utility(AdvancedElement.DISSECTION.id,2,0,infusion);
            effect.apply(p,p,cow,1);effect.apply(p,p,cow,1);
            int drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,cow.getBoundingBox().inflate(1.5))
                    .stream().filter(item->item.getItem().is(Items.DIAMOND)).mapToInt(item->item.getItem().getCount()).sum();
            h.assertTrue(cow.isDeadOrDying() && drops==Math.min(4,2+infusion),"Execution rolls "+drops+" infusion "+infusion);
        }
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void modifierMaterialsDoNotMultiply(GameTestHelper h){
        var table=new SimpleContainer(9);table.setItem(0,item("water_microcore"));table.setItem(4,item("element_shadow_execution"));
        table.setItem(2,item("modifier_breakthrough"));table.setItem(3,item("modifier_breakthrough"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(table);
        var parts=com.mcmagic.omnira.guidance.UniversalUnderstanding.materials(crystal);
        h.assertTrue(parts.size()==5 && parts.stream().filter(s->s.is(ModItems.SPELL_BREAKTHROUGH.get())).count()==2 && parts.stream().noneMatch(s->s.is(ModItems.MODIFIER_ENHANCEMENT.get()) || s.is(ModItems.ELEMENT_HARM.get())),"Disassembly returned unwritten base components");
        table.setItem(2,item("modifier_solidification"));table.setItem(3,item("modifier_solidification"));
        var p=player(h);crystal=CrystalProcessingTableMenu.previewCrystal(table);
        h.assertTrue(AdvancedModifiers.solidify(p,crystal),"Solidification failed");
        var data=SpellPayload.of(condensedCopy(h,p));
        h.assertTrue(data.baseCost()==20 && !data.keywords().contains("modifier_solidification") && data.effects().getFirst().operation().equals("element_shadow_execution"),"Bad copied payload");
        h.succeed();
    }
    static ItemStack condensedCopy(GameTestHelper h,ServerPlayer p){
        var drops=h.getLevel().getEntitiesOfClass(CondensedCrystal.class,p.getBoundingBox().inflate(2),
                entity->entity.getItem().has(ModDataComponents.SPELL_PATTERN));
        h.assertTrue(drops.size()==1,"Expected exactly one condensed crystal");
        var drop=drops.getFirst();
        h.assertTrue(drop.position().subtract(p.getEyePosition()).dot(p.getLookAngle())>0,"Crystal did not appear in front");
        return drop.getItem();
    }
    @GameTest(template="spell_arena") public static void solidificationPreemptsPrayerAndEtching(GameTestHelper h){
        var p=player(h);
        var slots=new SimpleContainer(9);
        slots.setItem(0,item("compound_form_etching"));slots.setItem(2,item("modifier_solidification"));
        slots.setItem(3,item("modifier_prayer"));slots.setItem(4,item("element_full_restore"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(slots);
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;p.setItemInHand(hand,crystal);
        p.setHealth(4);
        p.setData(ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(150,150));
        h.assertTrue(p.gameMode.useItem(p,h.getLevel(),crystal,hand).consumesAction() && crystal.isEmpty(),"Copy cast did not finish immediately");
        var copy=condensedCopy(h,p);var keys=SpellPayload.of(copy).keywords();
        h.assertTrue(!AdvancedModifiers.praying(p) && !AdvancedForms.suspended(p) && p.getHealth()==4,"Copied spell triggered during solidification");
        h.assertTrue(copy.get(ModDataComponents.SPELL_PATTERN).mode()==SpellPattern.Mode.ETCHING && keys.contains("modifier_prayer")
                && keys.contains("element_full_restore") && !keys.contains("modifier_solidification"),"Copy lost its written spell");
        var entity=h.getLevel().getEntitiesOfClass(CondensedCrystal.class,p.getBoundingBox().inflate(2)).getFirst();
        var at=entity.position();
        p.setPos(at);
        entity.playerTouch(p);
        h.runAfterDelay(10,()->{
            h.assertTrue(entity.isAlive() && entity.position().equals(at),"Touch or gravity displaced the crystal");
            for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
            p.interactOn(entity,hand);
            h.assertTrue(entity.isAlive(),"Full inventory erased the crystal");
            p.getInventory().setItem(0,ItemStack.EMPTY);
            p.interactOn(entity,hand);
            p.interactOn(entity,hand);
            h.assertTrue(entity.isRemoved() && ItemStack.matches(copy,p.getInventory().getItem(0)),"Manual pickup failed");
            h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void buildupAndPrayerFollowCaster(GameTestHelper h){
        var p=player(h);
        var buildup=new SpellPayload(40,0,List.of(),List.of("modifier_buildup"));
        AdvancedModifiers.cooldown(p,20);
        for(int i=0;i<50;i++){p.tickCount++;AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));}
        h.assertTrue(AdvancedModifiers.power(p,buildup,1)==1.25,"Expected half buildup after cooldown + 30 ticks");
        for(int i=0;i<30;i++){p.tickCount++;AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));}
        h.assertTrue(AdvancedModifiers.power(p,buildup,1)==1.5,"Expected full buildup");
        var inv=new SimpleContainer(9);inv.setItem(0,item("water_microcore"));inv.setItem(2,item("modifier_prayer"));inv.setItem(4,item("element_healing"));
        var crystal=CrystalProcessingTableMenu.previewCrystal(inv);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,crystal);
        int[] fired={0};
        AdvancedModifiers.beginPrayer(p,crystal,crystal,()->fired[0]++);
        p.setPos(p.position().add(.1,0,0));p.tickCount++;
        AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        h.assertTrue(!AdvancedModifiers.praying(p) && fired[0]==0,"Displacement failed to cancel prayer");
        AdvancedModifiers.beginPrayer(p,crystal,crystal,()->fired[0]++);
        p.setYRot(175);p.setXRot(30);
        for(int i=0;i<59;i++){p.tickCount++;AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));}
        h.assertTrue(fired[0]==0,"Prayer finished early");p.tickCount++;
        AdvancedModifiers.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        h.assertTrue(fired[0]==1,"Turning interrupted prayer");h.succeed();
    }
    @GameTest(template="spell_arena") public static void judgmentAndDiscernmentChooseRecipients(GameTestHelper h){
        var p=player(h);var hostile=h.spawn(EntityType.ZOMBIE,new BlockPos(6,3,5));
        hostile.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));hostile.setNoAi(true);
        var friend=h.spawn(EntityType.COW,new BlockPos(7,3,5));
        var spell=new SpellPayload(50,0,List.of(SpellEffect.utility(AdvancedElement.SHADOW_EXECUTION.id,0,0,0)),List.of("modifier_discernment","modifier_judgment"));
        for(var e:List.of(hostile,friend)){e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);e.setHealth(40);}
        ElementDelivery.deliver(p,p,friend,spell,1,true);ElementDelivery.deliver(p,p,hostile,spell,1,true);
        h.assertTrue(friend.getHealth()==40 && hostile.getHealth()==10,"Area damage or judgment threshold incorrect");
        var direct=ElementDelivery.without(spell,"modifier_judgment");
        ElementDelivery.deliver(p,p,friend,direct,1,false);h.assertTrue(friend.getHealth()==20,"Discernment filtered a direct hit");h.succeed();
    }
    @GameTest(template="spell_arena") public static void elementEffectOrder(GameTestHelper h){
        var p=player(h);var cow=h.spawn(EntityType.COW,new BlockPos(6,3,5));
        var buff=SpellEffect.utility(AdvancedElement.CRYSTALLIZATION.id,1,1,1);
        var clean=SpellEffect.utility(AdvancedElement.CLEANSE.id,0,0,0);
        ElementDelivery.deliver(p,p,cow,new SpellPayload(40,0,List.of(buff,clean)),1,false);
        h.assertTrue(!cow.hasEffect(MobEffects.REGENERATION),"Cleanse order");
        ElementDelivery.deliver(p,p,cow,new SpellPayload(40,0,List.of(clean,buff)),1,false);
        var regen=cow.getEffect(MobEffects.REGENERATION);
        h.assertTrue(regen!=null && regen.getAmplifier()==2 && regen.getDuration()==1200,"Crystallization order");
        h.succeed();
    }
}
