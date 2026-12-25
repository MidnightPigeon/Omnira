package com.mcmagic.omnira.space.labyrinth;

import com.mcmagic.omnira.mixin.CompassRespawnAccessor;
import com.mcmagic.omnira.registry.ModAttachments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import com.mcmagic.omnira.compat.SableCompass;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import com.mcmagic.omnira.travel.TravelWait;
import com.mcmagic.omnira.travel.TravelFrame;
import com.mcmagic.omnira.travel.RecallTravel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;

public final class MappingCompassItem extends Item {
    public static final int DURATION=60;
    private static final String BINDING="OmniraCompassRespawn";
    public MappingCompassItem(Properties properties){super(properties.stacksTo(1));}
    public static boolean bound(ItemStack stack){return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().contains(BINDING);}
    private static boolean sable(){return net.neoforged.fml.ModList.get().isLoaded("sable");}
    public static boolean bind(ServerPlayer player,ItemStack stack){
        var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();data.remove(BINDING);
        var pos=player.getRespawnPosition();var level=player.server.getLevel(player.getRespawnDimension());
        if(pos!=null&&level!=null){
            var tag=new CompoundTag();tag.putString("Dimension",level.dimension().location().toString());
            tag.putFloat("Angle",player.getRespawnAngle());tag.putBoolean("Forced",player.isRespawnForced());
            UUID tracker=sable()?SableCompass.tracker(player):null;
            if(tracker!=null)tag.putUUID("Tracker",tracker);
            else{
                if(sable()&&SableCompass.plot(level,pos))return false;
                tag.putLong("Pos",pos.asLong());
                if(level.hasChunkAt(pos))tag.putString("Block",net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString());
            }
            data.put(BINDING,tag);
        }
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(data));return data.contains(BINDING);
    }
    private record Arrival(DimensionTransition target,boolean bound){}
    private static void prepare(ServerLevel level,BlockPos pos){
        if(!level.hasChunkAt(pos))level.getChunkSource().addRegionTicket(TicketType.PORTAL,new ChunkPos(pos),2,pos);
    }
    private static Arrival resolve(ServerPlayer player,ItemStack stack,boolean prepareOnly){
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound(BINDING);
        var id=ResourceLocation.tryParse(tag.getString("Dimension"));
        var level=id==null?null:player.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
        if(level!=null){
            if(tag.hasUUID("Tracker")){
                var point=sable()?SableCompass.resolve(level,tag.getUUID("Tracker"),player,prepareOnly):null;
                if(point==null)return null;
                prepare(level,BlockPos.containing(point));
                return new Arrival(new DimensionTransition(level,point,Vec3.ZERO,tag.getFloat("Angle"),0,DimensionTransition.DO_NOTHING),true);
            }
            if(tag.contains("Pos")){
                var pos=BlockPos.of(tag.getLong("Pos"));
                if(sable()&&SableCompass.plot(level,pos)){
                    // Legacy bindings can reuse a matching personal tracker, never load plot coordinates as terrain.
                    var tracker=pos.equals(player.getRespawnPosition())&&level.dimension().equals(player.getRespawnDimension())?SableCompass.tracker(player):null;
                    var point=tracker==null?null:SableCompass.resolve(level,tracker,player,prepareOnly);
                    if(point==null)return null;
                    prepare(level,BlockPos.containing(point));
                    return new Arrival(new DimensionTransition(level,point,Vec3.ZERO,tag.getFloat("Angle"),0,DimensionTransition.DO_NOTHING),true);
                }
                prepare(level,pos);
                if(prepareOnly||!level.hasChunkAt(pos))return null;
                if(!tag.contains("Block")||net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString().equals(tag.getString("Block"))){
                    var resolved=CompassRespawnAccessor.omnira$respawn(level,pos,tag.getFloat("Angle"),tag.getBoolean("Forced"),true);
                    var state=level.getBlockState(pos);
                    boolean validBed=state.getBlock() instanceof net.minecraft.world.level.block.BedBlock&&level.dimensionType().bedWorks();
                    boolean validAnchor=state.is(net.minecraft.world.level.block.Blocks.RESPAWN_ANCHOR)
                            &&level.dimensionType().respawnAnchorWorks()&&state.getValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE)>0;
                    if(resolved.isEmpty()&&(validBed||validAnchor)){
                        var nearby=com.mcmagic.omnira.travel.RecallTravel.findLanding(level,player,pos,0);
                        if(nearby!=null)return new Arrival(new DimensionTransition(level,nearby,Vec3.ZERO,tag.getFloat("Angle"),0,DimensionTransition.DO_NOTHING),true);
                    }
                    if(resolved.isPresent()){
                        var target=resolved.get();
                        return new Arrival(new DimensionTransition(level,target.position(),Vec3.ZERO,target.yaw(),0,DimensionTransition.DO_NOTHING),true);
                    }
                }
            }
        }
        return worldSpawn(player,prepareOnly);
    }
    private static Arrival worldSpawn(ServerPlayer player,boolean prepareOnly){
        var world=player.server.overworld();
        var spawn=world.getSharedSpawnPos();
        prepare(world,spawn);
        if(prepareOnly)return null;
        // Bound work independently of the spawnRadius gamerule. Never probe unloaded columns.
        for(var column:BlockPos.spiralAround(spawn,4,net.minecraft.core.Direction.EAST,net.minecraft.core.Direction.SOUTH)){
            if(!world.hasChunkAt(column)||!world.getWorldBorder().isWithinBounds(column))continue;
            var surface=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column);
            for(var pos:List.of(column.immutable(),surface)){
                if(world.isOutsideBuildHeight(pos)||!world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),net.minecraft.core.Direction.UP))continue;
                if(!world.getFluidState(pos).isEmpty()||!world.getFluidState(pos.above()).isEmpty())continue;
                var feet=Vec3.atBottomCenterOf(pos);
                if(world.noCollision(player,player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(feet)))
                    return new Arrival(new DimensionTransition(world,feet,Vec3.ZERO,world.getSharedSpawnAngle(),0,DimensionTransition.DO_NOTHING),false);
            }
        }
        return null;
    }
    public static DimensionTransition destination(ServerPlayer player,ItemStack stack){
        var arrival=resolve(player,stack,false);
        return arrival==null?null:arrival.target();
    }
    private record Tracked(ServerLevel level,UUID key) {}
    private static Tracked tracked(ServerPlayer player,ItemStack stack){
        if(!sable()||!bound(stack))return null;
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound(BINDING);
        var id=ResourceLocation.tryParse(tag.getString("Dimension"));
        var level=id==null?null:player.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
        if(level==null)return null;
        if(tag.hasUUID("Tracker"))return new Tracked(level,tag.getUUID("Tracker"));
        if(!tag.contains("Pos"))return null;
        var pos=BlockPos.of(tag.getLong("Pos"));
        if(!SableCompass.plot(level,pos)||!pos.equals(player.getRespawnPosition())||!level.dimension().equals(player.getRespawnDimension()))return null;
        var key=SableCompass.tracker(player);
        return key==null?null:new Tracked(level,key);
    }
    private static void finishChannel(ServerPlayer player,ItemStack stack){
        var tracker=tracked(player,stack);
        if(tracker!=null){
            TravelFrame.prepare(tracker.level(),tracker.key(),true);
            if(TravelFrame.loading(tracker.level(),tracker.key())){
                TravelWait.begin(player,stack,()->TravelFrame.loading(tracker.level(),tracker.key()),()->returnHome(player,stack,true));
                return;
            }
        }
        returnHome(player,stack);
    }
    public static boolean returnHome(ServerPlayer player,ItemStack stack){
        return returnHome(player,stack,false);
    }
    private static boolean returnHome(ServerPlayer player,ItemStack stack,boolean alreadyPaid){
        var arrival=resolve(player,stack,false);
        if(arrival==null){
            var tracker=tracked(player,stack);
            if(tracker!=null)RecallTravel.message(player,SableCompass.hasTracker(tracker.level(),tracker.key())?"landing":"tracking");
            else RecallTravel.message(player,bound(stack)?"respawn":"spawn");
            return false;
        }
        var target=arrival.target();
        if(!target.newLevel().hasChunkAt(BlockPos.containing(target.pos()))){RecallTravel.message(player,"terrain");return false;}
        var source=player.serverLevel();var origin=player.position();
        if(!com.mcmagic.omnira.space.anchor.StabilityField.toolTravel(player,true,()->
                player.teleportTo(target.newLevel(),target.pos().x,target.pos().y,target.pos().z,Set.of(),target.yRot(),target.xRot()))){RecallTravel.message(player,"rejected");return false;}
        if(!alreadyPaid)player.setData(ModAttachments.MANA,player.getData(ModAttachments.MANA).withCurrent(0));
        if(arrival.bound())
            com.mcmagic.omnira.progression.BranchProgress.record(player,"bound_return");
        com.mcmagic.omnira.travel.TravelFrame.detach(player.getRootVehicle());
        player.setDeltaMovement(Vec3.ZERO);player.fallDistance=0;
        source.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,origin.x,origin.y+1,origin.z,12,.3,.5,.3,.02);
        target.newLevel().playSound(null,player.blockPosition(),net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,net.minecraft.sounds.SoundSource.PLAYERS,.7F,1.3F);
        target.newLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,player.getX(),player.getY()+1,player.getZ(),12,.3,.5,.3,.02);
        return true;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer server&&TravelWait.active(server)){
            RecallTravel.message(server,"loading");
            return InteractionResultHolder.fail(stack);
        }
        if(player.isShiftKeyDown()){
            if(player instanceof ServerPlayer server)server.displayClientMessage(Component.translatable(bind(server,stack)?"message.omnira.compass.bound":"message.omnira.compass.world_spawn"),true);
        }else if(player.isAlive()&&!player.isSpectator())player.startUsingItem(hand);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public int getUseDuration(ItemStack stack,LivingEntity user){return DURATION;}
    @Override public void onUseTick(Level level,LivingEntity user,ItemStack stack,int remaining){
        if(user instanceof ServerPlayer player && remaining>0)
            com.mcmagic.omnira.travel.TravelMana.drain(player,remaining,remaining-1);
        if(level instanceof net.minecraft.server.level.ServerLevel server&&remaining%5==0){
            if(user instanceof ServerPlayer player&&remaining==DURATION){
                resolve(player,stack,true);
                if(bound(stack))worldSpawn(player,true);
            }
            double phase=(DURATION-remaining)*.3;
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,user.getX()+Math.cos(phase)*.4,user.getY()+1,user.getZ()+Math.sin(phase)*.4,1,0,0,0,0);
        }
    }
    @Override public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context){
        var player=context.getPlayer();if(player==null)return InteractionResult.PASS;
        return use(context.getLevel(),player,context.getHand()).getResult();
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity user){
        if(user instanceof ServerPlayer player)finishChannel(player,stack);
        return stack;
    }
    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,List<Component> lines,TooltipFlag flag){
        lines.add(Component.translatable("tooltip.omnira.compass.bind").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.omnira.compass.recall").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
