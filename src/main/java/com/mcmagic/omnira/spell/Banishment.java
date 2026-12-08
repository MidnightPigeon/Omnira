package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.*;

@EventBusSubscriber(modid="omnira")
public final class Banishment extends SavedData {
    private static final String PLAYER="omnira_banished_player";
    private static final Factory<Banishment> FACTORY=new Factory<>(Banishment::new,Banishment::load,null);
    private final ListTag returns=new ListTag();
    private static Banishment data(ServerLevel level){
        return level.getDataStorage().computeIfAbsent(FACTORY,"omnira_banishment");
    }
    private static Banishment load(CompoundTag tag,HolderLookup.Provider lookup){
        var data=new Banishment();data.returns.addAll(tag.getList("Returns",Tag.TAG_COMPOUND));return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){tag.put("Returns",returns.copy());return tag;}
    private static CompoundTag marker(ServerLevel level,BlockPos pos,int ticks){
        var tag=new CompoundTag();tag.putLong("At",pos.asLong());tag.putLong("Return",level.getGameTime()+ticks);return tag;
    }
    public static boolean block(ServerLevel level,BlockPos pos,int duration){
        var state=level.getBlockState(pos);
        if(state.isAir())return false;
        var tag=marker(level,pos,duration);tag.put("Block",NbtUtils.writeBlockState(state));
        var be=level.getBlockEntity(pos);
        if(be!=null){tag.put("Data",be.saveWithFullMetadata(level.registryAccess()));level.removeBlockEntity(pos);}
        var data=data(level);
        if(level.removeBlock(pos,false)){data.returns.add(tag);data.setDirty();return true;}
        else if(be!=null && level.getBlockState(pos).equals(state)){be.clearRemoved();level.setBlockEntity(be);}
        return false;
    }
    public static boolean entity(Entity owner,LivingEntity victim,int duration){
        if(owner==victim || !(victim.level() instanceof ServerLevel level))return false;
        if(victim instanceof ServerPlayer player){
            if(player.isSpectator() || player.getPersistentData().contains(PLAYER))return false;
            var tag=marker(level,player.blockPosition(),duration);
            tag.putDouble("X",player.getX());tag.putDouble("Y",player.getY());tag.putDouble("Z",player.getZ());
            tag.putString("Dimension",level.dimension().location().toString());
            tag.putString("Mode",player.gameMode.getGameModeForPlayer().getName());
            player.getPersistentData().put(PLAYER,tag);player.setGameMode(GameType.SPECTATOR);
            return true;
        }
        var tag=marker(level,victim.blockPosition(),duration);
        var saved=new CompoundTag();
        if(!victim.saveAsPassenger(saved))return false;
        victim.ejectPassengers();saved.remove("Passengers");
        tag.put("Entity",saved);var data=data(level);data.returns.add(tag);data.setDirty();victim.discard();return true;
    }
    @SubscribeEvent public static void tickPlayer(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.getPersistentData().contains(PLAYER))return;
        var tag=p.getPersistentData().getCompound(PLAYER);
        var key=net.minecraft.resources.ResourceLocation.tryParse(tag.getString("Dimension"));
        var original=key==null?null:p.server.getLevel(net.minecraft.resources.ResourceKey.create(Registries.DIMENSION,key));
        if(original!=null && original!=p.level())
            p.teleportTo(original,tag.getDouble("X"),tag.getDouble("Y"),tag.getDouble("Z"),p.getYRot(),p.getXRot());
        else if(p.distanceToSqr(tag.getDouble("X"),tag.getDouble("Y"),tag.getDouble("Z"))>.000001)
            p.connection.teleport(tag.getDouble("X"),tag.getDouble("Y"),tag.getDouble("Z"),p.getYRot(),p.getXRot());
        if(p.level().getGameTime()>=tag.getLong("Return")){
            p.getPersistentData().remove(PLAYER);p.setGameMode(GameType.byName(tag.getString("Mode")));
            SpellCue.Kind.RETURN.at(p.serverLevel(),p.getBoundingBox().getCenter());
        }
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var data=level.getDataStorage().get(FACTORY,"omnira_banishment");
        if(data==null || data.returns.isEmpty())return;
        for(var it=data.returns.iterator();it.hasNext();){
            var tag=(CompoundTag)it.next();var pos=BlockPos.of(tag.getLong("At"));
            if(level.getGameTime()<tag.getLong("Return") || !level.hasChunkAt(pos))continue;
            if(tag.contains("Block")){
                var state=NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK),tag.getCompound("Block"));
                if(level.isEmptyBlock(pos) && level.setBlock(pos,state,3)){
                    SpellCue.Kind.RETURN.at(level,pos.getCenter());
                    if(tag.contains("Data") && level.getBlockEntity(pos)!=null){
                    var restored=level.getBlockEntity(pos);
                    restored.loadWithComponents(tag.getCompound("Data"),level.registryAccess());
                    restored.setChanged();level.sendBlockUpdated(pos,state,state,3);
                    level.updateNeighbourForOutputSignal(pos,state.getBlock());
                    }
                }
            }else {
                var entity=EntityType.create(tag.getCompound("Entity"),level);
                if(entity.isPresent() && level.getEntity(entity.get().getUUID())==null){
                    if(!level.addFreshEntity(entity.get())){tag.putLong("Return",level.getGameTime()+20);data.setDirty();continue;}
                    SpellCue.Kind.RETURN.at(level,entity.get().getBoundingBox().getCenter());
                }
            }
            it.remove();data.setDirty();
        }
    }
}
