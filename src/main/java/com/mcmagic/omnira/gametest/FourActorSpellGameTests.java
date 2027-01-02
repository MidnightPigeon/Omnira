package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.entity.ShadowMist;
import com.mcmagic.omnira.menu.CrystalProcessingTableMenu;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.*;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import java.util.*;
import java.util.function.Consumer;

@GameTestHolder("omnira_advanced_spells")
public final class FourActorSpellGameTests {
    private static boolean previousPvp;
    @BeforeBatch(batch="four_actor_spells") public static void enablePvp(net.minecraft.server.level.ServerLevel level){
        previousPvp=level.getServer().isPvpAllowed();
        level.getServer().setPvpAllowed(true);
    }
    @AfterBatch(batch="four_actor_spells") public static void restorePvp(net.minecraft.server.level.ServerLevel level){
        level.getServer().setPvpAllowed(previousPvp);
    }
    private record Arena(GameTestHelper h, ServerPlayer caster, ServerPlayer peer, Wolf neutral, Husk hostile) {
        static Arena create(GameTestHelper h) {
            var caster=AdvancedSpellGameTests.player(h,"spell-caster");
            var peer=AdvancedSpellGameTests.player(h,"spell-peer");
            var origin=h.absolutePos(new BlockPos(10,16,10)).getCenter();
            caster.moveTo(origin);peer.moveTo(origin.add(0,0,2));
            h.getLevel().addNewPlayer(caster);h.getLevel().addNewPlayer(peer);
            var wolf=h.spawn(EntityType.WOLF,new BlockPos(12,16,10));
            var husk=h.spawn(EntityType.HUSK,new BlockPos(8,16,10));
            wolf.moveTo(origin.add(2,.25,0));husk.moveTo(origin.add(-2,0,0));
            caster.getFoodData().setFoodLevel(15);peer.getFoodData().setFoodLevel(15);
            wolf.setNoAi(true);husk.setNoAi(true);
            var arena=new Arena(h,caster,peer,wolf,husk);
            for(var actor:arena.actors())actor.setNoGravity(true);
            return arena;
        }
        List<LivingEntity> actors(){return List.of(caster,peer,neutral,hostile);}
        ItemStack crystal(String form,String element,String modifier){
            var slots=new SimpleContainer(9);
            slots.setItem(0,AdvancedSpellGameTests.item(form));
            slots.setItem(4,AdvancedSpellGameTests.item(element));
            slots.setItem(2,AdvancedSpellGameTests.item(modifier));
            return CrystalProcessingTableMenu.previewCrystal(slots);
        }
        void cast(ItemStack crystal,Vec3 aim){
            cast(caster,crystal,aim);
        }
        void cast(ServerPlayer player,ItemStack crystal,Vec3 aim){
            player.lookAt(Anchor.EYES,aim);
            player.setItemInHand(InteractionHand.MAIN_HAND,crystal);
            var result=player.gameMode.useItem(player,h.getLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND);
            h.assertTrue(result.consumesAction(),"Crystal use failed");
        }
        void finish(){
            AdvancedForms.endOwnedEffects(caster);AdvancedForms.endOwnedEffects(peer);
            caster.discard();peer.discard();h.succeed();
        }
    }

    private static TestFunction test(String name,Consumer<Arena> run){
        return new TestFunction("four_actor_spells",name,"omnira_advanced_spells:spell_arena",100,0,true,h->run.accept(Arena.create(h)));
    }
    @GameTestGenerator public static Collection<TestFunction> scenarios(){
        var tests=new ArrayList<TestFunction>();
        for(var species:List.of(EntityType.WOLF,EntityType.SPIDER,EntityType.PIGLIN))
            for(var state:Aggression.values())
                for(var spell:BoundarySpell.values())
                    tests.add(test("neutral_"+species.toShortString()+"_"+state.name().toLowerCase(Locale.ROOT)+"_"+spell.name().toLowerCase(Locale.ROOT),
                            a->neutralBoundary(a,species,state,spell)));
        for(var e:AdvancedElement.values()){
            if(e.cloud() || e==AdvancedElement.BEDROCK_SPELL || e==AdvancedElement.INTACT_HARVEST)
                tests.add(test("four_"+e.id,a->environment(a,e)));
            else for(int slot=1;slot<=3;slot++){
                int target=slot;
                tests.add(test("four_"+e.id+"_"+slot,a->direct(a,e,a.actors().get(target))));
            }
        }
        tests.add(test("neutral_mist_switches_recipients",a->{
            a.hostile.discard();
            var other=a.h.spawn(EntityType.WOLF,new BlockPos(11,16,10));
            other.setNoAi(true);other.setNoGravity(true);
            other.moveTo(a.caster.position().add(.9,0,0));
            a.neutral.moveTo(a.caster.position().add(-.9,0,0));
            other.setTarget(a.peer);
            a.cast(a.crystal("water_microcore","element_corrosive_mist","modifier_discernment"),a.peer.position());
            a.h.runAtTickTime(23,()->{
                float hurt=other.getHealth();
                a.h.assertTrue(hurt<other.getMaxHealth() && a.neutral.getHealth()==a.neutral.getMaxHealth(),"First cloud pulse chose wrong wolf");
                other.stopBeingAngry();a.neutral.setTarget(a.caster);
                a.h.runAtTickTime(43,()->{
                    a.h.assertTrue(other.getHealth()==hurt && a.neutral.getHealth()<a.neutral.getMaxHealth(),"Cloud kept the previous pulse's targets");
                    a.finish();
                });
            });
        }));
        tests.add(test("neutral_holy_blocked_damage",a->{
            a.neutral.setTarget(a.caster);a.neutral.setInvulnerable(true);
            a.cast(a.crystal("fire_microcore","element_shadow_execution","modifier_holy"),a.neutral.getBoundingBox().getCenter());
            a.h.assertTrue(!a.neutral.isOnFire() && !a.neutral.hasEffect(MobEffects.GLOWING)
                    && a.neutral.getHealth()==a.neutral.getMaxHealth(),"Blocked damage burned a hostile wolf or marked it friendly");
            a.finish();
        }));
        tests.add(test("neutral_owner_remains_allied",a->{
            a.neutral.tame(a.caster);a.neutral.setTarget(a.peer);
            a.cast(a.crystal("fire_microcore","element_crystallization","modifier_holy"),a.neutral.getBoundingBox().getCenter());
            a.h.assertTrue(a.neutral.hasEffect(MobEffects.GLOWING) && !a.neutral.isOnFire(),"Owner's angry wolf lost allied status");
            a.finish();
        }));
        for(var type:List.of(ModEntityTypes.AGECOIL_SNAIL.get(),ModEntityTypes.RIFTSTEP_DEER.get())){
            tests.add(test("neutral_retaliation_"+type.toShortString(),a->{
                a.neutral.discard();a.hostile.discard();
                var calm=a.h.spawn(type,new BlockPos(8,16,10));
                var angry=a.h.spawn(type,new BlockPos(12,16,10));
                for(var mob:List.of(calm,angry)){mob.setNoAi(true);mob.setNoGravity(true);mob.setHealth(5);}
                a.h.assertTrue(angry.hurt(angry.damageSources().playerAttack(a.peer),1),"Provocation failed");
                var slots=new SimpleContainer(9);
                slots.setItem(0,AdvancedSpellGameTests.item("water_microcore"));slots.setItem(1,AdvancedSpellGameTests.item("fire_microcore"));
                slots.setItem(2,AdvancedSpellGameTests.item("modifier_discernment"));slots.setItem(3,AdvancedSpellGameTests.item("modifier_holy"));
                slots.setItem(4,AdvancedSpellGameTests.item("element_full_restore"));
                float before=angry.getHealth();
                a.cast(CrystalProcessingTableMenu.previewCrystal(slots),angry.position());
                a.h.assertTrue(calm.getHealth()==calm.getMaxHealth() && calm.hasEffect(MobEffects.GLOWING)
                        && angry.getHealth()==before && !angry.hasEffect(MobEffects.GLOWING),"Retaliating mob received friendly effects");
                a.finish();
            }));
        }
        for(String id:AdvancedSpellGameTests.MODS)if(com.mcmagic.omnira.spell.AdvancedModifiers.isModifier(id))
            tests.add(test("four_"+id,a->modifier(a,id)));
        for(String id:List.of("convergence","aegis","sanctuary","etching"))
            tests.add(test("four_form_"+id,a->form(a,id)));
        tests.add(test("four_dissection_above_threshold",a->{
            float health=Math.nextUp(a.neutral.getMaxHealth()*.1F);
            a.neutral.setHealth(health);
            a.cast(a.crystal("fire_microcore","element_dissection",""),a.neutral.getBoundingBox().getCenter());
            a.h.assertTrue(a.neutral.isAlive() && a.neutral.getHealth()==health,"Execution exceeded threshold");
            a.finish();
        }));
        tests.add(test("four_independent_shields",a->{
            a.cast(a.crystal("compound_form_aegis","element_crystallization",""),a.hostile.position());
            a.cast(a.peer,a.crystal("compound_form_aegis","element_full_restore",""),a.neutral.position());
            a.peer.setHealth(4);
            a.caster.hurt(a.caster.damageSources().mobAttack(a.hostile),5);
            a.h.assertTrue(a.caster.hasEffect(MobEffects.DAMAGE_RESISTANCE) && a.peer.getHealth()==4
                    && Aegis.active(a.peer).hits()==0,"First shield triggered the second");
            a.peer.hurt(a.peer.damageSources().mobAttack(a.hostile),5);
            a.h.assertTrue(a.peer.getHealth()==a.peer.getMaxHealth() && Aegis.active(a.caster).hits()==1
                    && Aegis.active(a.peer).hits()==1,"Second shield failed to resolve independently");
            a.finish();
        }));
        tests.add(test("four_dissipation_recipient",a->{
            a.peer.moveTo(a.hostile.position().add(0,0,1));
            a.neutral.moveTo(a.hostile.position().add(0,0,-.8));
            a.caster.setHealth(8);a.peer.setHealth(8);a.neutral.setHealth(4);
            a.cast(a.crystal("fire_microcore","element_dissipation",""),a.hostile.getBoundingBox().getCenter());
            a.h.runAtTickTime(4,()->{
                a.h.assertTrue(a.hostile.getHealth()<a.hostile.getMaxHealth() && a.peer.getHealth()==9
                        && a.caster.getHealth()==8 && a.neutral.getHealth()==4,"Life loss must heal only the nearest player");
                a.finish();
            });
        }));
        return tests;
    }
    private enum Aggression { TOWARD_CASTER, TOWARD_PEER, CALMED }
    private enum BoundarySpell { HOLY_DAMAGE, HOLY_SUPPORT, DISCERN_DAMAGE, DISCERN_HEAL }

    private static void neutralBoundary(Arena a,EntityType<? extends Mob> type,Aggression state,BoundarySpell spell){
        a.neutral.discard();a.hostile.discard();
        var calm=a.h.spawn(type,new BlockPos(8,16,10));
        var provoked=a.h.spawn(type,new BlockPos(12,16,10));
        calm.moveTo(a.caster.position().add(-1.6,0,0));provoked.moveTo(a.caster.position().add(1.6,0,0));
        for(var mob:List.of(calm,provoked)){
            mob.setNoAi(true);mob.setNoGravity(true);
            mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(40);
            mob.setHealth(30);
        }
        var foe=state==Aggression.TOWARD_CASTER?a.caster:a.peer;
        boolean angry=state!=Aggression.CALMED;
        if(type==EntityType.PIGLIN){
            var memory=net.minecraft.world.entity.ai.memory.MemoryModuleType.ANGRY_AT;
            provoked.getBrain().setMemoryWithExpiry(memory,foe.getUUID(),100);
            if(!angry)provoked.getBrain().eraseMemory(memory);
        }else if(provoked instanceof NeutralMob neutral && state!=Aggression.TOWARD_CASTER){
            neutral.setPersistentAngerTarget(foe.getUUID());neutral.setRemainingPersistentAngerTime(100);
            if(!angry)neutral.stopBeingAngry();
        }else{
            provoked.setTarget(foe);
            if(!angry)provoked.setTarget(null);
        }
        boolean holy=spell==BoundarySpell.HOLY_DAMAGE || spell==BoundarySpell.HOLY_SUPPORT;
        var slots=new SimpleContainer(9);
        slots.setItem(0,AdvancedSpellGameTests.item("water_microcore"));
        slots.setItem(1,AdvancedSpellGameTests.item("fire_microcore"));
        slots.setItem(2,AdvancedSpellGameTests.item(holy?"modifier_holy":"modifier_discernment"));
        String element=switch(spell){
            case HOLY_SUPPORT -> "element_crystallization";
            case DISCERN_HEAL -> "element_full_restore";
            default -> "element_shadow_execution";
        };
        slots.setItem(4,AdvancedSpellGameTests.item(element));
        a.cast(CrystalProcessingTableMenu.previewCrystal(slots),provoked.position());
        for(var mob:List.of(calm,provoked)){
            boolean enemy=mob==provoked && angry;
            boolean ok=switch(spell){
                case HOLY_DAMAGE -> mob.getHealth()<30 && mob.isOnFire()==enemy && mob.hasEffect(MobEffects.GLOWING)==!enemy;
                case HOLY_SUPPORT -> mob.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !mob.isOnFire() && mob.hasEffect(MobEffects.GLOWING)==!enemy;
                case DISCERN_DAMAGE -> enemy?mob.getHealth()<30:mob.getHealth()==30;
                case DISCERN_HEAL -> mob.getHealth()==(enemy?30:40);
            };
            a.h.assertTrue(ok,"Expected "+(enemy?"hostile":"friendly")+" for "+type.toShortString()+", "+state+", "+spell+"; health="+mob.getHealth()
                    +", fire="+mob.isOnFire()+", glowing="+mob.hasEffect(MobEffects.GLOWING));
        }
        a.finish();
    }
    private static void direct(Arena a,AdvancedElement e,LivingEntity victim){
        if(e==AdvancedElement.SHATTER)victim.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STICK));
        if(e==AdvancedElement.CLEANSE)victim.addEffect(new MobEffectInstance(MobEffects.GLOWING,200));
        if(e==AdvancedElement.DISSECTION)victim.setHealth(victim.getMaxHealth()*.1F);
        if(e==AdvancedElement.FULL_RESTORE){victim.setHealth(4);a.peer.getFoodData().setFoodLevel(8);}
        if(e==AdvancedElement.LIFE_SIPHON)a.caster.setHealth(5);
        float before=victim.getHealth();
        var bystanders=a.actors().stream().filter(v->v!=victim && v!=a.caster).toList();
        var health=bystanders.stream().map(LivingEntity::getHealth).toList();
        a.cast(a.crystal("fire_microcore",e.id,""),victim.getBoundingBox().getCenter());
        boolean ok=switch(e){
            case HEAVY_STRIKE,SHADOW_EXECUTION -> victim.getHealth()<before;
            case LIFE_SIPHON -> victim.getHealth()<before && a.caster.getHealth()>5;
            case SHATTER -> victim.getMainHandItem().isEmpty() && victim.getHealth()<before;
            case ANNIHILATION -> victim==a.neutral?victim.isRemoved():victim.isAlive() && victim.getHealth()==before;
            case FULL_RESTORE -> victim==a.hostile?victim.getHealth()<before:victim.getHealth()==victim.getMaxHealth()
                    && (victim!=a.peer || a.peer.getFoodData().getFoodLevel()==20);
            case CLEANSE -> !victim.hasEffect(MobEffects.GLOWING);
            case CRYSTALLIZATION -> victim.hasEffect(MobEffects.REGENERATION)==!victim.isInvertedHealAndHarm() && victim.hasEffect(MobEffects.DAMAGE_RESISTANCE);
            case DISSIPATION -> victim.hasEffect(ModEffects.LIFE_EBB);
            case DISSECTION -> !victim.isAlive();
            case BANISHMENT -> victim==a.peer?a.peer.isSpectator():victim.isRemoved();
            default -> throw new AssertionError(e);
        };
        a.h.assertTrue(ok,e+" on "+victim.getType()+" health "+before+" -> "+victim.getHealth());
        for(int i=0;i<bystanders.size();i++){
            var v=bystanders.get(i);
            a.h.assertTrue(v.isAlive() && !v.isSpectator() && v.getHealth()==health.get(i) && v.getActiveEffects().isEmpty(),"Bystander affected");
        }
        a.finish();
    }
    private static void environment(Arena a,AdvancedElement e){
        var pos=a.caster.blockPosition().offset(0,1,-2);
        var level=a.h.getLevel();level.setBlockAndUpdate(pos,Blocks.BUDDING_AMETHYST.defaultBlockState());
        a.cast(a.crystal("air_microcore",e.id,""),pos.getCenter());
        if(e==AdvancedElement.INTACT_HARVEST){
            a.h.assertTrue(level.isEmptyBlock(pos) && !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(1),i->i.getItem().is(Blocks.BUDDING_AMETHYST.asItem())).isEmpty(),"Intact drop missing");
        }else if(e==AdvancedElement.BEDROCK_SPELL){
            a.h.assertTrue(level.getBlockState(pos.south()).is(ModBlocks.PURE_SOLIDIFIED_SPACETIME.get()),"Placement missing");
        }else{
            var clouds=level.getEntitiesOfClass(ShadowMist.class,a.caster.getBoundingBox().inflate(5));
            a.h.assertTrue(clouds.size()==1,"Expected one cloud, got "+clouds.size());
            var cloud=clouds.getFirst();
            if(!cloud.ash()){
                a.hostile.moveTo(cloud.position().add(.6,0,0));a.neutral.moveTo(cloud.position().add(-.6,0,0));
                a.caster.setHealth(5);
            }
            float hostile=a.hostile.getHealth(),neutral=a.neutral.getHealth();
            a.h.runAtTickTime(25,()->{
                if(e==AdvancedElement.ASH_CLOUD)a.h.assertTrue(level.isEmptyBlock(pos),"Ash did not break the isolated block");
                else a.h.assertTrue(a.hostile.getHealth()<hostile && a.neutral.getHealth()<neutral && a.caster.getHealth()>5,"Corrosive pulse or leech missing");
                a.h.assertTrue(a.peer.getHealth()==a.peer.getMaxHealth(),"Distant peer hit by cloud");
                a.finish();
            });
            return;
        }
        a.finish();
    }
    private static void modifier(Arena a,String id){
        boolean discern=id.equals("modifier_discernment"),judge=id.equals("modifier_judgment");
        var crystal=a.crystal("fire_microcore","element_shadow_execution",id);
        var payload=SpellPayload.of(crystal);
        double cost=switch(id){
            case "modifier_mana_affinity"->.5; case "modifier_overload"->1.5; case "modifier_breakthrough"->1.25;
            case "modifier_solidification"->2;case "modifier_prayer"->.75;default->1;
        };
        a.h.assertTrue(AdvancedModifiers.cost(payload)==payload.baseCost()*cost,"Cost mismatch");
        if(discern){
            var slots=new SimpleContainer(9);slots.setItem(0,AdvancedSpellGameTests.item("water_microcore"));
            slots.setItem(1,AdvancedSpellGameTests.item("fire_microcore"));slots.setItem(2,AdvancedSpellGameTests.item(id));
            slots.setItem(4,AdvancedSpellGameTests.item("element_shadow_execution"));crystal=CrystalProcessingTableMenu.previewCrystal(slots);
        }
        var victim=judge || discern?(LivingEntity)a.hostile:a.peer;
        if(judge){
            victim.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);victim.setHealth(40);
        }
        float initial=victim.getHealth();
        a.cast(crystal,victim.getBoundingBox().getCenter());
        if(id.equals("modifier_prayer")){
            a.h.assertTrue(initial==victim.getHealth() && AdvancedModifiers.praying(a.caster),"Prayer missing cast time");
            // In a connected game the player's network listener calls doTick once per tick.
            for(int tick=1;tick<=62;tick++)a.h.runAtTickTime(tick,a.caster::doTick);
        }
        if(id.equals("modifier_solidification")){
            var copy=AdvancedSpellGameTests.condensedCopy(a.h,a.caster);
            a.h.assertTrue(initial==victim.getHealth() && !SpellPayload.of(copy).keywords().contains(id),"Copy missing or cast triggered");a.finish();return;
        }
        double expected=switch(id){case "modifier_overload","modifier_buildup"->6;case "modifier_prayer"->7;
            case "modifier_breakthrough"->16;case "modifier_illumination"->4*(.5+.1*a.h.getLevel().getMaxLocalRawBrightness(a.caster.blockPosition()));
            case "modifier_judgment"->30;default->4;};
        float first=victim.getHealth();
        a.h.runAtTickTime(id.equals("modifier_prayer")?65:25,()->{
            if(id.equals("modifier_reprise"))a.h.assertTrue(first<initial && victim.getHealth()<first,"Reprise did not hit twice");
            else a.h.assertTrue(Math.abs(initial-victim.getHealth()-expected)<.02,id+" expected "+expected+" got "+(initial-victim.getHealth()));
            a.h.assertTrue(a.neutral.getHealth()==a.neutral.getMaxHealth() && (victim==a.peer || a.peer.getHealth()==a.peer.getMaxHealth()),"Collateral modifier damage");
            a.finish();
        });
    }
    private static void form(Arena a,String id){
        var crystal=a.crystal("compound_form_"+id,"element_crystallization","");
        if(id.equals("convergence"))a.neutral.moveTo(a.peer.position().add(1,.25,0));
        a.cast(crystal,a.peer.getBoundingBox().getCenter());
        if(id.equals("aegis"))a.caster.hurt(a.caster.damageSources().mobAttack(a.hostile),5);
        a.h.runAtTickTime(25,()->{
            boolean self=id.equals("aegis") || id.equals("sanctuary");
            for(var actor:a.actors()){
                boolean expected=actor==a.caster?self:actor==a.hostile?id.equals("etching"):!id.equals("aegis");
                a.h.assertTrue(actor.hasEffect(MobEffects.DAMAGE_RESISTANCE)==expected,id+" wrong recipient "+actor.getType());
            }
            a.finish();
        });
    }
}
