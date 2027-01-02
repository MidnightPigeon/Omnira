package com.mcmagic.omnira.compat.kitchen;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

public final class KitchenMealChecks {
    private static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }
    public static void prepare(GameTestHelper h) {
        String[] runes={"element_harm","element_healing","element_construction","element_dissociation"};
        var player=FakePlayerFactory.getMinecraft(h.getLevel());
        var base=new BlockPos(3,3,4);
        for(int i=0;i<5;i++) {
            var pos=base.offset(i*2,0,0);
            h.setBlock(pos.below(),CrystalKitchen.STOVE.get());
            h.setBlock(pos,CrystalKitchen.POT.get());
            var inv=((CookingPotBlockEntity)h.getBlockEntity(pos)).getInventory();
            var inputs=i==4?List.of("omnira:unordered_element_cluster","farmersdelight:rice","farmersdelight:rice","minecraft:sugar"):
                List.of("omnira:void_starflow_bucket","minecraft:brown_mushroom","farmersdelight:onion","omnira:"+runes[i]);
            for(int slot=0;slot<inputs.size();slot++) inv.setStackInSlot(slot,new ItemStack(item(inputs.get(slot))));
            if (i<4) inv.setStackInSlot(7,new ItemStack(Items.BOWL));
        }
        var board=base.south(3);
        h.setBlock(board,CrystalKitchen.BOARD.get());
        var at=h.absolutePos(board);
        player.moveTo(at.getCenter().add(0,1,0));
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item("omnira:timeflow_eel")));
        player.gameMode.useItemOn(player,h.getLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.UP,at,false));
        h.runAfterDelay(5,()->{
            var drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(at).inflate(2));
            h.assertTrue(drops.stream().anyMatch(e->e.getItem().is(item("omnira:yesterdays_sliced_eel"))),"No eel platter from cutting");
        });
        h.runAfterDelay(410,()->{
            var flavors=KitchenFood.Dish.values();
            var effects=List.of(MobEffects.DAMAGE_BOOST,MobEffects.REGENERATION,MobEffects.ABSORPTION,MobEffects.SATURATION);
            int[] durations={1200,1200,2400,600};
            for(int i=0;i<5;i++) {
                var pot=(CookingPotBlockEntity)h.getBlockEntity(base.offset(i*2,0,0));
                var serving=pot.getInventory().getStackInSlot(8);
                var dish=i==4?KitchenFood.Dish.POPCORN:flavors[i];
                h.assertTrue(serving.is(item("omnira:"+dish.id)) && serving.getCount()==(i==4?4:1),"Wrong cooked result: "+dish);
                h.assertTrue(pot.getInventory().getStackInSlot(7).isEmpty(),"Missing container consumption");
                if(i==4) {
                    int bowls=player.getInventory().countItem(Items.BOWL);
                    var eaten=serving.copy().finishUsingItem(h.getLevel(),player);
                    h.assertTrue(eaten.is(item("omnira:unordered_popcorn")) && eaten.getCount()==3
                            && player.getInventory().countItem(Items.BOWL)==bowls,"Eating loose popcorn returned a bowl");
                    var last=serving.copyWithCount(1).finishUsingItem(h.getLevel(),player);
                    h.assertTrue(last.isEmpty(),"Last handful returned a container");
                    continue;
                }
                player.addEffect(new MobEffectInstance(MobEffects.POISON,400));
                player.getFoodData().setFoodLevel(8);
                serving.copy().finishUsingItem(h.getLevel(),player);
                var effect=player.getEffect(effects.get(i));
                h.assertTrue(effect!=null && effect.getDuration()==durations[i] && effect.getAmplifier()==(i==2?4:1),"Wrong flavor effect: "+dish);
                var nourishment=player.getEffect(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT);
                h.assertTrue(nourishment!=null && nourishment.getDuration()==6000,"Missing five-minute nourishment");
                if(i==3) h.assertTrue(!player.hasEffect(MobEffects.POISON) && player.hasEffect(MobEffects.ABSORPTION),"Dissociation cleanse failed");
            }
            h.succeed();
        });
    }
    private KitchenMealChecks() {}
}
