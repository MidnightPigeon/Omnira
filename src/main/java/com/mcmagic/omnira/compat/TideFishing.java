package com.mcmagic.omnira.compat;

import java.util.*;
import java.lang.reflect.*;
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
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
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
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static boolean warned;
    private static void warn(Exception e){
        if(!warned){warned=true;LOG.warn("Tide fishing API unavailable",e);}
    }
    public static boolean start(ServerPlayer p){
        if(!net.neoforged.fml.ModList.get().isLoaded("tide"))return false;
        try{
            var config=Class.forName("com.li64.tide.Tide").getField("SERVER_CONFIG").get(null);
            var game=config.getClass().getField("minigame").get(config);
            if(!game.getClass().getField("doMinigame").getBoolean(game))return false;
            float difficulty=game.getClass().getField("minigameDifficultyMultiplier").getFloat(game);
            var msg=Class.forName("com.li64.tide.network.messages.MinigameClientMsg")
                    .getConstructor(byte.class,byte.class,byte.class,float.class,float.class)
                    .newInstance((byte)0,(byte)0,(byte)0,.8f,Math.max(.05f,.025f*difficulty));
            PacketDistributor.sendToPlayer(p,(CustomPacketPayload)msg);
            return true;
        }catch(ReflectiveOperationException e){warn(e);return false;}
    }
    public static boolean interact(){
        if(!net.neoforged.fml.ModList.get().isLoaded("tide"))return false;
        try{
            var overlay=Class.forName("com.li64.tide.client.gui.overlays.CatchMinigameOverlay");
            if(!(boolean)overlay.getMethod("isActive").invoke(null))return false;
            overlay.getMethod("interact").invoke(null);
            return true;
        }catch(ReflectiveOperationException e){warn(e);return false;}
    }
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
    public static Object catchFor(Object context){
        try{
            var type=context.getClass();
            var hook=(Projectile)type.getMethod("hook").invoke(context);
            if(hook==null||!(hook.level() instanceof ServerLevel level))return null;
            var fluid=level.getFluidState(hook.blockPosition());
            if(!special(fluid))return null;
            var rod=(ItemStack)type.getMethod("rod").invoke(context);
            var open=(boolean)hook.getClass().getMethod("isOpenWaterFishing").invoke(hook);
            var params=new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN,hook.position())
                    .withParameter(LootContextParams.THIS_ENTITY,new LootHook(level,hook,open))
                    .withParameter(LootContextParams.TOOL,rod)
                    .withLuck((int)type.getMethod("luck").invoke(context)).create(LootContextParamSets.FISHING);
            var id=MireContent.fluid(fluid)?"reversion_mire":"void_starflow";
            var table=level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse("omnira:fishing/"+id)));
            var items=table.getRandomItems(params);
            return Class.forName("com.li64.tide.data.fishing.CatchResult").getConstructor(List.class,Optional.class).newInstance(items,Optional.empty());
        }catch(ReflectiveOperationException e){warn(e);return null;}
    }
}
