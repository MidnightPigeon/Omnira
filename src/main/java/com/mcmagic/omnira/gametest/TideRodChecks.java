package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.space.sea.*;
import com.mcmagic.omnira.mire.MireContent;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

final class TideRodChecks {
    static void reply(Player p,byte code)throws ReflectiveOperationException{
        var msg=Class.forName("com.li64.tide.network.messages.MinigameServerMsg");
        msg.getMethod("handle",msg,Player.class).invoke(null,msg.getConstructor(byte.class).newInstance(code),p);
    }
    static void starlightGame(GameTestHelper h)throws Exception{
        var p=PlayerWorkstationGameTests.menuPlayer(h,"tide-rod");
        var hand=InteractionHand.MAIN_HAND;var rod=new ItemStack(StarlightContent.ROD.get());
        p.setItemInHand(hand,rod);
        var pos=h.absolutePos(new BlockPos(5,4,5));
        var l=h.getLevel();
        h.assertTrue(rod.getItem() instanceof com.li64.tide.registries.items.TideFishingRodItem,"Non-native rod");
        var nativeRod=(com.li64.tide.registries.items.TideFishingRodItem)rod.getItem();
        h.assertTrue(rod.is(com.li64.tide.data.TideTags.Items.FISHING_RODS),"Missing angling table tag");
        p.gameMode.useItem(p,l,rod,hand);
        if(p.isUsingItem())p.releaseUsingItem();
        var hook=nativeRod.getHook(p);
        h.assertTrue(hook!=null&&hook.canFishInVoid()&&!hook.canFishInLava(),"Wrong native media");
        h.assertTrue(hook.getRod()==rod,"Cast stack lost");
        hook.discard();
        var menu=new com.li64.tide.client.gui.menus.AnglingTableMenu(5,p.getInventory());
        var inputs=List.of(rod,com.li64.tide.registries.TideItems.COPPER_LINE.getDefaultInstance(),
                com.li64.tide.registries.TideItems.RED_BOBBER.getDefaultInstance(),
                com.li64.tide.registries.TideItems.LAVAPROOF_HOOK.getDefaultInstance());
        p.setItemInHand(hand,ItemStack.EMPTY);
        for(int i=0;i<inputs.size();i++){
            var slot=menu.getSlot(i);
            h.assertTrue(slot.mayPlace(inputs.get(i)),"Rejected tackle "+i);
            slot.set(inputs.get(i));
        }
        menu.createResult();
        var equipped=menu.getSlot(4).getItem().copy();
        h.assertTrue(equipped.is(rod.getItem())&&!equipped.isDamageableItem(),"Table lost rod");
        p.setItemInHand(hand,equipped);
        var inventory=p.inventoryMenu;
        inventory.setCarried(com.li64.tide.registries.TideItems.BAIT.getDefaultInstance());
        inventory.clicked(36+p.getInventory().selected,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(inventory.getCarried().isEmpty()&&!equipped.get(com.li64.tide.data.item.TideDataComponents.BAIT_CONTENTS).isEmpty(),"Bait not inserted");
        p.gameMode.useItem(p,l,equipped,hand);
        if(p.isUsingItem())p.releaseUsingItem();
        hook=nativeRod.getHook(p);
        h.assertTrue(hook!=null&&hook.canFishInVoid()&&hook.canFishInLava()
                &&hook.getBobber().is(inputs.get(2).getItem())&&hook.getHook().is(inputs.get(3).getItem())
                &&com.li64.tide.data.rods.CustomRodManager.getLine(equipped).is(inputs.get(1).getItem()),"Tackle not applied");
        hook.discard();
        h.succeed();
    }

    static void nativeCatches(GameTestHelper h)throws Exception{
        var l=h.getLevel();
        var bite=com.li64.tide.registries.entities.misc.fishing.TideFishingHook.class.getDeclaredField("nibble");
        bite.setAccessible(true);
        for(int i=0;i<5;i++){
            var p=PlayerWorkstationGameTests.menuPlayer(h,"tide-catch"+i);
            var hand=InteractionHand.MAIN_HAND;
            var rod=new ItemStack(StarlightContent.ROD.get());
            var nativeRod=(com.li64.tide.registries.items.TideFishingRodItem)rod.getItem();
            p.setItemInHand(hand,rod);
            var pos=h.absolutePos(new BlockPos(5,4,5));
            if(i==0)pos=new BlockPos(pos.getX(),l.getMinBuildHeight()-7,pos.getZ());
            else l.setBlockAndUpdate(pos,(i==1?Blocks.WATER:i==2?MireContent.LIQUID.get():VoidSeaContent.LIQUID.get()).defaultBlockState());
            p.setPos(pos.above(3).getCenter());
            p.gameMode.useItem(p,l,rod,hand);
            if(p.isUsingItem())p.releaseUsingItem();
            var hook=nativeRod.getHook(p);
            h.assertTrue(hook!=null,"Cast failed "+i);
            hook.setPos(pos.getCenter());hook.setDeltaMovement(Vec3.ZERO);hook.tick();
            h.assertTrue(hook.getCurrentMedium()==(i==0?com.li64.tide.data.fishing.mediums.FishingMedium.VOID:
                    com.li64.tide.data.fishing.mediums.FishingMedium.WATER),"Wrong medium "+i);
            for(int attempt=0;attempt<100;attempt++){
                hook.selectCatch(rod);
                if(hook.getCatchType().name().equals("FISH"))break;
            }
            h.assertTrue(hook.getCatchType().name().equals("FISH"),"No fish for "+i);
            var item=hook.getHookedItems().getFirst().getItem();
            int initial=hook.getHookedItems().size();
            if(i==2)com.mcmagic.omnira.fate.ManuscriptReward.grant(p,"talent",new ItemStack(com.mcmagic.omnira.registry.ModItems.APEX_PREDATOR.get()));
            var area=new AABB(pos).inflate(3);
            bite.setInt(hook,20);
            p.gameMode.useItem(p,l,rod,hand);
            h.assertTrue(!hook.isRemoved()&&l.getEntitiesOfClass(ItemEntity.class,area).isEmpty(),"Early catch "+i);
            long seed=0;
            for(;;seed++){
                var rng=net.minecraft.util.RandomSource.create(seed);
                if(rng.nextInt(5)==0&&rng.nextInt(100)<3)break;
            }
            hook.getRandom().setSeed(seed);
            reply(p,i==4?(byte)0:(byte)2);
            var drops=l.getEntitiesOfClass(ItemEntity.class,area);
            if(i==4){
                h.assertTrue(drops.isEmpty(),"Failed minigame granted loot");
                continue;
            }
            h.assertTrue(drops.stream().anyMatch(d->d.getItem().is(StarlightContent.DUST_ITEM.get()))
                    &&drops.stream().anyMatch(d->d.getItem().is(com.mcmagic.omnira.registry.ModItems.NIGHT_HERON_STATUE.get())),"Missing starlight extras "+i+" "+drops);
            h.assertTrue(hook.isRemoved()&&drops.stream().anyMatch(d->d.getItem().is(item)),"Missing catch "+i+" "+item);
            if(i==2)h.assertTrue(drops.size()>initial+2,"Missing predator roll");
            var challenge=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.parse("omnira:lure_fishing_for_birds"));
            h.assertTrue(p.getAdvancements().getOrStartProgress(challenge).isDone(),"Heron challenge missing");
            var fish=drops.stream().filter(d->d.getItem().is(item)).findFirst().orElseThrow();
            fish.setNoPickUpDelay();
            int before=p.getInventory().countItem(item);
            fish.playerTouch(p);
            h.assertTrue(p.getInventory().countItem(item)>before,"Catch missing from inventory");
            drops.forEach(ItemEntity::discard);
        }
        h.succeed();
    }

    static void fishProfiles(GameTestHelper h)throws Exception{
        var l=h.getLevel();
        var p=PlayerWorkstationGameTests.menuPlayer(h,"fish-display");
        var hand=InteractionHand.MAIN_HAND;
        var pos=h.absolutePos(new BlockPos(6,5,6));
        var board=pos.east(2);
        var bite=com.li64.tide.registries.entities.misc.fishing.TideFishingHook.class.getDeclaredField("nibble");
        bite.setAccessible(true);
        for(String id:List.of("timeflow_eel","chronal_blindfish","star_jellyfish","stardust_fish")){
            var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("omnira:"+id));
            var data=com.li64.tide.data.fishing.FishData.getExact(item).orElseThrow(()->new AssertionError("Missing fish "+id));
            h.assertTrue(data.hasJournalEntry()&&data.size().isPresent()&&data.display().isPresent()&&data.bucket().isPresent(),"Profile "+id);
            var player=PlayerWorkstationGameTests.menuPlayer(h,"angler"+id.length());
            player.setPos(pos.above(3).getCenter());
            var rod=StarlightContent.ROD.get().getDefaultInstance();
            player.setItemInHand(hand,rod);
            l.setBlockAndUpdate(pos,(id.startsWith("star")?VoidSeaContent.LIQUID.get():MireContent.LIQUID.get()).defaultBlockState());
            player.gameMode.useItem(player,l,rod,hand);
            if(player.isUsingItem())player.releaseUsingItem();
            var hook=((com.li64.tide.registries.items.TideFishingRodItem)rod.getItem()).getHook(player);
            hook.setPos(pos.getCenter());hook.setDeltaMovement(Vec3.ZERO);hook.tick();
            h.assertTrue(!data.shouldKeep(hook.getContext()),"Species leaks into general pool");
            for(int i=0;i<200;i++){
                hook.selectCatch(rod);
                if(hook.getHookedItems().stream().anyMatch(s->s.is(item)))break;
            }
            h.assertTrue(hook.getCatchType().name().equals("FISH"),"Wrong catch type "+id);
            bite.setInt(hook,20);
            player.gameMode.useItem(player,l,rod,hand);reply(player,(byte)2);
            var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(2));
            var fish=drops.stream().filter(d->d.getItem().is(item)).findFirst().orElseThrow().getItem().copy();
            drops.forEach(ItemEntity::discard);
            double length=com.li64.tide.data.item.TideItemData.FISH_LENGTH.getOrDefault(fish,0.0);
            h.assertTrue(length>0,"Missing length "+id);
            var journal=com.li64.tide.data.player.TidePlayerData.getOrCreate(player);
            h.assertTrue(journal.isFishUnlocked(fish)&&journal.getDataFor(item).orElseThrow().stats.isPresent(),"Journal "+id);
            l.setBlock(board,com.li64.tide.registries.TideBlocks.FISH_DISPLAY.defaultBlockState(),2);
            var display=(com.li64.tide.registries.blocks.entities.FishDisplayBlockEntity)l.getBlockEntity(board);
            p.setPos(board.north().getCenter());p.setItemInHand(hand,fish);
            var hit=new BlockHitResult(board.getCenter(),Direction.NORTH,board,false);
            p.gameMode.useItemOn(p,l,fish,hand,hit);
            h.assertTrue(display.getDisplayStack().is(item)&&display.getFishLength()==length&&display.getDisplayData().entityType()==net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.parse("omnira:"+id)),"Board "+id);
            p.setItemInHand(hand,ItemStack.EMPTY);
            p.gameMode.useItemOn(p,l,ItemStack.EMPTY,hand,hit);
            h.assertTrue(display.isEmpty()&&p.getInventory().items.stream().anyMatch(s->s.is(item)&&com.li64.tide.data.item.TideItemData.FISH_LENGTH.getOrDefault(s,0.0)==length),"Board retrieval "+id);
            var sample=p.getInventory().items.stream().filter(s->s.is(item)).findFirst().orElseThrow().split(1);
            var satchel=com.li64.tide.registries.TideItems.FISH_SATCHEL.getDefaultInstance();
            p.setItemInHand(hand,satchel);
            var inv=p.inventoryMenu;
            int index=36+p.getInventory().selected;
            inv.setCarried(sample);
            inv.clicked(index,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
            h.assertTrue(inv.getCarried().isEmpty(),"Satchel insertion "+id);
            inv.clicked(index,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
            h.assertTrue(inv.getCarried().is(item)&&com.li64.tide.data.item.TideItemData.FISH_LENGTH.getOrDefault(inv.getCarried(),0.0)==length,"Satchel retrieval "+id);
            inv.setCarried(ItemStack.EMPTY);
            l.removeBlock(board,false);
        }
        h.succeed();
    }

    static void naturalBite(GameTestHelper h){
        var l=h.getLevel();
        var center=h.absolutePos(new BlockPos(7,5,7));
        for(var liquid:List.of(MireContent.LIQUID.get(),VoidSeaContent.LIQUID.get())){
            var p=PlayerWorkstationGameTests.menuPlayer(h,"tide-natural");
            var rod=StarlightContent.ROD.get().getDefaultInstance();
            p.setItemInHand(InteractionHand.MAIN_HAND,rod);
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)for(int y=-1;y<=0;y++)
                l.setBlockAndUpdate(center.offset(x,y,z),liquid.defaultBlockState());
            p.setPos(center.above(5).getCenter());
            p.gameMode.useItem(p,l,rod,InteractionHand.MAIN_HAND);
            if(p.isUsingItem())p.releaseUsingItem();
            var hook=((com.li64.tide.registries.items.TideFishingRodItem)rod.getItem()).getHook(p);
            hook.setPos(center.getCenter().add(0,1.3,0));
            hook.setDeltaMovement(0,-.22,0);
            for(int i=0;i<1800&&!hook.isRemoved()&&!hook.isFishHooked();i++)l.tickNonPassenger(hook);
            h.assertTrue(!hook.isRemoved()&&hook.isFishHooked()&&hook.hasHookedItem(),"Missing natural bite "+liquid);
            hook.discard();
        }
        h.succeed();
    }

    static void nativeCombat(GameTestHelper h)throws Exception{
        StellarCraftGameTests.castAndReelStrikeWithCastingRod(h);
    }

    static void nativeMediumAndSatchel(GameTestHelper h)throws Exception{
        var accepts=Class.forName("com.li64.tide.registries.items.FishSatchelItem").getMethod("canPutInSatchel",ItemStack.class);
        for(var id:List.of("timeflow_eel","chronal_blindfish","star_jellyfish","stardust_fish")){
            var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("omnira:"+id));
            h.assertTrue((boolean)accepts.invoke(null,new ItemStack(item)),"Rejected by satchel "+id);
        }
        var p=PlayerWorkstationGameTests.menuPlayer(h,"tide-native");var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,4,4));
        var medium=Class.forName("com.li64.tide.data.fishing.mediums.FishingMedium").getField("WATER").get(null);
        var test=medium.getClass().getMethod("isAt",BlockPos.class,net.minecraft.server.level.ServerLevel.class);
        for(var block:List.of(Blocks.LAVA,MireContent.LIQUID.get(),VoidSeaContent.LIQUID.get())){
            l.setBlockAndUpdate(pos,block.defaultBlockState());
            h.assertTrue((boolean)test.invoke(medium,pos,l)==(block!=Blocks.LAVA),"Bad fishing medium "+block);
            if(block==Blocks.LAVA)continue;
            var rod=new ItemStack(Items.FISHING_ROD);p.setItemInHand(InteractionHand.MAIN_HAND,rod);
            var type=Items.FISHING_ROD.getClass();
            type.getMethod("castHook",ItemStack.class,Player.class,net.minecraft.world.level.Level.class,float.class).invoke(Items.FISHING_ROD,rod,p,l,1f);
            var hook=(net.minecraft.world.entity.Entity)type.getMethod("getHook",Player.class).invoke(Items.FISHING_ROD,p);
            hook.setPos(pos.getCenter());hook.setDeltaMovement(Vec3.ZERO);hook.tick();
            var cls=hook.getClass();
            h.assertTrue(cls.getMethod("getCurrentMedium").invoke(hook)==medium,"Bobber failed to enter fluid");
            boolean fish=false;
            for(int i=0;i<25;i++){
                cls.getMethod("selectCatch",ItemStack.class).invoke(hook,rod);
                var items=(List<?>)cls.getMethod("getHookedItems").invoke(hook);
                for(var stack:items){
                    var s=(ItemStack)stack;
                    var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                    if(s.is(net.minecraft.tags.ItemTags.FISHES))
                        h.assertTrue(block==MireContent.LIQUID.get()?Set.of("omnira:timeflow_eel","omnira:chronal_blindfish").contains(id):
                                (id.equals("omnira:star_jellyfish")||id.equals("omnira:stardust_fish")),"Wrong fish "+id+" for "+block);
                    if((boolean)accepts.invoke(null,s)){
                        fish=true;h.assertTrue(cls.getMethod("getCatchType").invoke(hook).toString().equals("FISH"),"No Tide fish game");
                    }
                }
            }
            h.assertTrue(fish,"No special fish "+block);hook.discard();
        }
        h.succeed();
    }
}
