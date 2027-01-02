package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.spell.*;
import com.mcmagic.omnira.spell.entity.SpellEntity;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.menu.CrystalProcessingTableMenu;
import com.mcmagic.omnira.block.entity.CrystalProcessingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import com.mojang.authlib.GameProfile;
import java.util.*;

@GameTestHolder("omnira_spell_elements")
@PrefixGameTestTemplate(false)
public final class SpellElementGameTests {
    @GameTest(template="spell_arena") public static void dedicatedModifiersReplaceRawMaterials(GameTestHelper h) {
        var slots=new net.minecraft.world.SimpleContainer(9);
        slots.setItem(0,new ItemStack(ModItems.AIR_MICROCORE.get()));slots.setItem(1,new ItemStack(ModItems.AIR_MICROCORE.get()));
        slots.setItem(4,new ItemStack(ModItems.ELEMENT_HARM.get()));
        var raw=java.util.List.of(Items.IRON_BLOCK,Items.CLOCK,ModItems.SPIRITUAL_CRYSTAL.get());
        var refined=java.util.List.of(ModItems.MODIFIER_ENHANCEMENT.get(),ModItems.MODIFIER_DELAY.get(),ModItems.MODIFIER_INFUSION.get());
        var words=java.util.List.of("enhancement","delay","infusion");
        for(int i=0;i<3;i++) {
            slots.setItem(2,new ItemStack(raw.get(i)));
            var before=CrystalProcessingTableMenu.previewCrystal(slots);
            h.assertTrue(!com.mcmagic.omnira.spell.SpellPayload.of(before).keywords().contains(words.get(i)),"Raw material still applies modifier");
            h.assertTrue(com.mcmagic.omnira.item.staff.StaffEnhancements.keyword(slots.getItem(2)).isEmpty(),"Raw staff modifier accepted");
            slots.setItem(2,new ItemStack(refined.get(i)));
            var crystal=CrystalProcessingTableMenu.previewCrystal(slots);
            h.assertTrue(com.mcmagic.omnira.spell.SpellPayload.of(crystal).keywords().contains(words.get(i)),"Dedicated modifier missing");
            var expected=refined.get(i);
            h.assertTrue(com.mcmagic.omnira.guidance.UniversalUnderstanding.materials(crystal).stream().anyMatch(s->s.is(expected)),"Inverse recipe returned raw modifier");
        }
        h.assertTrue(CrystalProcessingTableMenu.mayPlace(7,new ItemStack(ModItems.SPIRITUAL_CRYSTAL.get()))&&!CrystalProcessingTableMenu.mayPlace(7,new ItemStack(ModItems.MODIFIER_INFUSION.get())),"Substrate changed with modifier");
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void compositionAndSlotRoles(GameTestHelper h) {
        var inventory=new SimpleContainer(9);
        inventory.setItem(4,new ItemStack(ModItems.ELEMENT_HARM.get()));
        inventory.setItem(5,new ItemStack(ModItems.ELEMENT_HEALING.get()));
        for(int clocks=0;clocks<=2;clocks++) for(int iron=0;iron<=2-clocks;iron++) {
            inventory.setItem(2,ItemStack.EMPTY);inventory.setItem(3,ItemStack.EMPTY);
            for(int i=0;i<clocks+iron;i++) inventory.setItem(2+i,new ItemStack(i<clocks?ModItems.MODIFIER_DELAY.get():ModItems.MODIFIER_ENHANCEMENT.get(),64));
            var effects=CrystalProcessingTableMenu.composeEffects(inventory);
            h.assertTrue(effects.size()==2 && !effects.getFirst().healing() && effects.getLast().healing(),"Wrong element mapping");
            for(var effect:effects) {
                h.assertTrue(effect.amplifier()==(clocks>0?0:1)+iron,"Wrong potion level");
                h.assertTrue(effect.duration()==(clocks==0?0:800+1200*(clocks-1)),"Wrong duration");
            }
        }
        inventory.setItem(2,new ItemStack(ModItems.MODIFIER_INFUSION.get()));
        inventory.setItem(3,new ItemStack(ModItems.MODIFIER_DELAY.get()));
        h.assertTrue(CrystalProcessingTableMenu.composeEffects(inventory).stream().allMatch(e->e.infused() && e.duration()==800),
                "Infusion must preserve delayed composition");
        h.assertTrue(CrystalProcessingTableMenu.mayPlace(4,new ItemStack(ModItems.ELEMENT_HARM.get())),"Tag missing");
        h.assertTrue(!CrystalProcessingTableMenu.mayPlace(5,new ItemStack(ModItems.MODIFIER_DELAY.get())),"Clock accepted as element");
        h.assertTrue(!CrystalProcessingTableMenu.mayPlace(2,new ItemStack(Items.DIAMOND)),"Untagged modifier accepted");
        inventory.setItem(5,new ItemStack(ModItems.ELEMENT_HARM.get()));
        h.assertTrue(CrystalProcessingTableMenu.composeEffects(inventory).size()==1,"Repeated elements must apply once");
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void componentSlotsFollowTags(GameTestHelper h) {
        var contents=new SimpleContainer(9);
        var player=AdvancedSpellGameTests.player(h);
        var table=new CrystalProcessingTableMenu(1,player.getInventory(),contents);
        for(Item item:net.minecraft.core.registries.BuiltInRegistries.ITEM){
            var stack=item.getDefaultInstance();
            boolean element=stack.is(ModItemTags.SPELL_ELEMENTS);
            boolean modifier=stack.is(ModItemTags.SPELL_MODIFIERS);
            h.assertTrue(table.getSlot(4).mayPlace(stack)==element && table.getSlot(2).mayPlace(stack)==modifier,"Table: "+item);
            h.assertTrue(com.mcmagic.omnira.item.PortableTableItem.accepts(contents,3,stack)==element
                    && com.mcmagic.omnira.item.PortableTableItem.accepts(contents,2,stack)==modifier,"Portable: "+item);
            h.assertTrue(com.mcmagic.omnira.aggregation.AggregationRingBlockEntity.accepts(2,stack)==element
                    && com.mcmagic.omnira.aggregation.AggregationRingBlockEntity.accepts(5,stack)==modifier,"Ring: "+item);
        }
        player.getInventory().setItem(9,new ItemStack(ModItems.SPELL_PRAYER.get()));
        h.assertTrue(!table.quickMoveStack(player,9).isEmpty() && contents.getItem(2).is(ModItems.SPELL_PRAYER),"Quick move lost advanced modifier");
        contents.setItem(2,new ItemStack(Items.DIAMOND));
        player.getInventory().setItem(9,new ItemStack(Items.DIAMOND));
        h.assertTrue(table.quickMoveStack(player,9).isEmpty() && contents.getItem(2).getCount()==1,"Quick move merged into obsolete modifier");
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void optionalShapeAndDirectSelf(GameTestHelper h) {
        var inventory=new SimpleContainer(9);
        inventory.setItem(0,new ItemStack(ModItems.WATER_MICROCORE.get()));
        inventory.setItem(4,new ItemStack(ModItems.ELEMENT_HEALING.get()));
        inventory.setItem(5,new ItemStack(ModItems.ELEMENT_HEALING.get()));
        var crystal=CrystalProcessingTableMenu.previewCrystal(inventory);
        var pattern=crystal.get(ModDataComponents.SPELL_PATTERN);
        var payload=SpellPayload.of(crystal);
        h.assertTrue(pattern!=null && pattern.shapeElement()==null && payload.effects().size()==1
                && payload.baseCost()==30 && payload.keywords().size()==1,"Optional shape or duplicate element writing failed");
        var encoded=SpellPattern.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,pattern).getOrThrow();
        h.assertTrue(SpellPattern.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,encoded).getOrThrow().equals(pattern),
                "Shape-free crystal did not persist");
        crystal.set(ModDataComponents.SPELL_PAYLOAD,new SpellPayload(30,0,
                List.of(payload.effects().getFirst(),payload.effects().getFirst()),List.of("healing","healing")));
        h.assertTrue(SpellPayload.of(crystal).effects().size()==1 && SpellPayload.of(crystal).keywords().size()==1,
                "Previously written duplicate elements still stack");
        crystal.set(ModDataComponents.SPELL_PAYLOAD,payload);
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"direct-self"));
        player.setPos(h.absoluteVec(new Vec3(5.5,2,5.5)));
        h.getLevel().addFreshEntity(player);
        player.setHealth(4);
        h.assertTrue(SpellCasting.cast(player,pattern,payload,1) && player.getHealth()>4,"Direct self spell failed");
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void vanillaInstantAndTimedEffects(GameTestHelper h) {
        var cow=h.spawn(EntityType.COW,5,2,5);
        var undead=h.spawn(EntityType.ZOMBIE,8,2,8);
        var spell=SpellEntity.spawn(h.getLevel(),cow,SpellEntity.Kind.PROJECTILE,cow.position());
        cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
        cow.setHealth(20);
        SpellEffect harm=new SpellEffect(false,1,0,true),heal=SpellEffect.compose(true,0,0);
        harm.apply(spell,cow,cow,1);
        h.assertTrue(cow.getHealth()==8,"Instant harm II must deal vanilla 12 damage");
        cow.setHealth(2);heal.apply(spell,cow,cow,1);
        h.assertTrue(cow.getHealth()==10,"Instant health II must heal vanilla 8");
        undead.setHealth(2);harm.apply(spell,cow,undead,1);
        h.assertTrue(undead.getHealth()==10,"Undead inversion missing");
        SpellEffect.compose(false,1,1).apply(spell,cow,cow,1);
        h.assertTrue(cow.getEffect(MobEffects.POISON).getAmplifier()==1 && cow.getEffect(MobEffects.POISON).getDuration()==800,"Poison II/40s missing");
        SpellEffect.compose(true,2,0).apply(spell,cow,cow,1);
        h.assertTrue(cow.getEffect(MobEffects.REGENERATION).getAmplifier()==0 && cow.getEffect(MobEffects.REGENERATION).getDuration()==2000,"Regeneration I/100s missing");
        cow.setHealth(1);MobEffects.POISON.value().applyEffectTick(cow,0);
        h.assertTrue(cow.getHealth()==1,"Poison must not kill");
        var payload=new SpellPayload(60,0,List.of(harm,SpellEffect.compose(true,1,1)));
        var encoded=SpellPayload.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,payload).getOrThrow();
        h.assertTrue(SpellPayload.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,encoded).getOrThrow().equals(payload),"Payload does not persist");
        h.succeed();
    }
    @GameTest(template="spell_arena")
    public static void potionWritingAndConsumption(GameTestHelper h) {
        h.setBlock(4,2,4,ModBlocks.CRYSTAL_PROCESSING_TABLE.get());
        var table=(CrystalProcessingTableBlockEntity)h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(4,2,4)));
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"potion-test"));
        player.setPos(h.absoluteVec(new Vec3(4.5,2,6.5)));
        var menu=new CrystalProcessingTableMenu(1,player.getInventory(),table,table);
        table.setItem(0,new ItemStack(ModItems.WATER_MICROCORE.get()));
        table.setItem(1,new ItemStack(ModItems.FIRE_MICROCORE.get()));
        table.setItem(2,new ItemStack(ModItems.MODIFIER_DELAY.get(),4));
        table.setItem(3,new ItemStack(ModItems.MODIFIER_ENHANCEMENT.get(),4));
        table.setItem(4,new ItemStack(ModItems.ELEMENT_HARM.get(),4));
        table.setItem(5,new ItemStack(ModItems.ELEMENT_HEALING.get(),4));
        table.setItem(6,new ItemStack(Items.INK_SAC));
        table.setItem(7,new ItemStack(ModItems.SPIRITUAL_CRYSTAL.get()));
        h.assertTrue(menu.baseManaCost()==60 && menu.clickMenuButton(player,0),"Writing rejected valid potion ingredients");
        h.runAtTickTime(65,()->{
            menu.broadcastChanges();
            var payload=SpellPayload.of(table.getItem(8));
            h.assertTrue(payload.effects().size()==2 && payload.effects().stream().allMatch(e->e.amplifier()==1 && e.duration()==800),"Wrong written payload");
            for(int i=2;i<6;i++) h.assertTrue(table.getItem(i).getCount()==3,"Must consume one component per slot");
            h.assertTrue(player.getData(ModAttachments.MANA).current()==40,"Wrong mana charge");
            h.succeed();
        });
    }
}
