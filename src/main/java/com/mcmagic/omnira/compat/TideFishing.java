package com.mcmagic.omnira.compat;

import java.util.*;
import com.li64.tide.data.fishing.CatchResult;
import com.li64.tide.data.fishing.FishingContext;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import com.mcmagic.omnira.space.sea.*;
import com.mcmagic.omnira.mire.MireContent;

/** Optional Tide 2 integration. No hard linkage to Tide on dedicated or vanilla servers. */
public final class TideFishing {
    private TideFishing(){}
    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> FISH=
            net.minecraft.tags.TagKey.create(Registries.ITEM,ResourceLocation.parse("tide:fish"));
    public static boolean fish(ItemStack stack){
        return stack.is(FISH)&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("omnira");
    }
    public static boolean special(FluidState f){return MireContent.fluid(f)||VoidSeaContent.fluid(f);}
    // Use the vanilla predicate's expected entity type without spawning a second hook or changing player.fishing.
    private static final class LootHook extends FishingHook {
        private final boolean open;
        LootHook(ServerLevel level,Projectile hook,boolean open){
            super(EntityType.FISHING_BOBBER,level);
            this.open=open;
            setPos(hook.position());
        }
        @Override public boolean isOpenWaterFishing(){return open;}
    }
    public static CatchResult catchFor(FishingContext context){
        var hook=context.hook();
        if(hook==null||!(hook.level() instanceof ServerLevel level))return null;
        var fluid=level.getFluidState(hook.blockPosition());
        if(fluid.isEmpty())fluid=level.getFluidState(hook.blockPosition().below());
        if(!special(fluid))return null;
        var params=new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN,hook.position())
                .withParameter(LootContextParams.THIS_ENTITY,new LootHook(level,hook,hook.isOpenWaterFishing()))
                .withParameter(LootContextParams.TOOL,context.rod())
                .withLuck(context.luck()).create(LootContextParamSets.FISHING);
        var id=MireContent.fluid(fluid)?"reversion_mire":"void_starflow";
        var table=level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse("omnira:fishing/"+id)));
        // Only the liquid table selects the species. Tide supplies the same per-fish
        // components and journal identity as a native catch, without a second loot roll.
        var items=table.getRandomItems(params);
        com.li64.tide.data.fishing.FishData primary=null;
        for(var stack:items){
            if(!fish(stack))continue;
            var data=com.li64.tide.data.fishing.FishData.getExact(stack).orElse(null);
            if(data==null)continue;
            var rolled=data.getResult(context);
            if(!rolled.items().isEmpty())stack.applyComponents(rolled.items().getFirst().getComponentsPatch());
            if(primary==null)primary=data;
        }
        return new CatchResult(items,Optional.ofNullable(primary));
    }
}
