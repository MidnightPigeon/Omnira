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

@GameTestHolder("omnira_tide") @PrefixGameTestTemplate(false)
public final class TideIntegrationTests {
    static void winIfPending(Player p)throws ReflectiveOperationException{
        if(p.fishing!=null&&net.neoforged.fml.ModList.get().isLoaded("tide"))reply(p,(byte)2);
    }
    static void reply(Player p,byte code)throws ReflectiveOperationException{
        var msg=Class.forName("com.li64.tide.network.messages.MinigameServerMsg");
        msg.getMethod("handle",msg,Player.class).invoke(null,msg.getConstructor(byte.class).newInstance(code),p);
    }
    @GameTest(template="spell_arena") public static void starlightGame(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        var p=PlayerWorkstationGameTests.menuPlayer(h,"tide-rod");
        var hand=InteractionHand.MAIN_HAND;var rod=new ItemStack(StarlightContent.ROD.get());
        p.setItemInHand(hand,rod);
        var pos=h.absolutePos(new BlockPos(5,4,5));
        var bite=FishingHook.class.getDeclaredField("nibble");bite.setAccessible(true);
        var l=h.getLevel();
        for(var block:List.of(Blocks.WATER,MireContent.LIQUID.get(),VoidSeaContent.LIQUID.get())){
            l.setBlockAndUpdate(pos,block.defaultBlockState());
            for(byte code=0;code<4;code++){
                p.gameMode.useItem(p,l,rod,hand);var hook=p.fishing;hook.setPos(pos.getCenter());bite.setInt(hook,20);
                p.gameMode.useItem(p,l,rod,hand);
                h.assertTrue(p.fishing==hook&&!hook.isRemoved(),"Skipped game: "+block);
                var area=new AABB(pos).inflate(1);
                h.assertTrue(l.getEntitiesOfClass(ItemEntity.class,area).isEmpty(),"Early catch");
                reply(p,code);var items=l.getEntitiesOfClass(ItemEntity.class,area);
                h.assertTrue(p.fishing==null&&items.isEmpty()==(code<2),"Wrong outcome "+code+" "+block);
                items.forEach(ItemEntity::discard);
            }
        }
        h.succeed();
    }
    @GameTest(template="spell_arena") public static void nativeMediumAndSatchel(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        var accepts=Class.forName("com.li64.tide.registries.items.FishSatchelItem").getMethod("canPutInSatchel",ItemStack.class);
        for(var id:List.of("timeflow_eel","chronal_blindfish","star_jellyfish")){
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
                                id.equals("omnira:star_jellyfish"),"Wrong fish "+id+" for "+block);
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
