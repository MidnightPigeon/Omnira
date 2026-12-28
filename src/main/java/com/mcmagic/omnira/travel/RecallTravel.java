package com.mcmagic.omnira.travel;

import com.mcmagic.omnira.block.WaymarkBlock;
import com.mcmagic.omnira.block.entity.WaymarkBlockEntity;
import com.mcmagic.omnira.item.RecallCrystalItem;
import com.mcmagic.omnira.mana.ManaCosts;
import com.mcmagic.omnira.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import com.mcmagic.omnira.world.dimension.DreamTransitRules;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;

@EventBusSubscriber(modid="omnira")
public final class RecallTravel {
    public static final int DURATION=60;
    private record Channel(UUID target,ServerLevel source,java.util.function.Supplier<Vec3> origin,Entity root,InteractionHand hand,ItemStack stack,long started,double cost,ServerPlayer beacon,ServerLevel beaconLevel) {}
    private static final Map<UUID,Channel> CHANNELS=new HashMap<>();
    public static void message(ServerPlayer player,String key) {player.displayClientMessage(Component.translatable("message.omnira.recall."+key),true);}
    public static void cancel(ServerPlayer player,String reason) {
        TravelWait.cancel(player,reason);
        if(CHANNELS.remove(player.getUUID())!=null) {
            player.setData(ModAttachments.RECALL_TICKS,0);
            if(reason!=null) message(player,reason);
        }
    }
    public static boolean start(ServerPlayer player,InteractionHand hand,UUID target) {
        return begin(player,hand,target,null);
    }
    public static boolean startPlayer(ServerPlayer player,InteractionHand hand,WaymarkDirectory.Entry row){
        var level=player.server.getLevel(ResourceKey.create(Registries.DIMENSION,row.dimension()));
        if(level==null||!(level.getEntity(row.id()) instanceof ServerPlayer beacon)||!PlayerRecall.visible(player,beacon)){
            message(player,"player_unavailable");return false;
        }
        return begin(player,hand,row.id(),beacon);
    }
    private static boolean begin(ServerPlayer player,InteractionHand hand,UUID target,ServerPlayer beacon){
        if(TravelWait.active(player)){message(player,"loading");return false;}
        if(!player.getItemInHand(hand).is(ModItems.ENHANCED_RECALL_CRYSTAL.get())&&com.mcmagic.omnira.space.anchor.StabilityField.contains(player)){message(player,"field");return false;}
        if(!DreamTransitRules.allowed(player.getRootVehicle())){message(player,"riders");return false;}
        if(!player.isAlive() || player.isSpectator() || player.isSleeping()
                || !(player.getItemInHand(hand).getItem() instanceof RecallCrystalItem crystal)) return false;
        var directory=WaymarkDirectory.get(player.serverLevel());
        var entry=beacon!=null?new WaymarkDirectory.Entry(target,beacon.level().dimension().location(),beacon.blockPosition(),"")
                :directory.knows(player.getUUID(),target)?directory.get(target):null;
        if(entry==null) {message(player,"record");return false;}
        double cost=ManaCosts.cost(player,crystal.baseCost(!entry.dimension().equals(player.level().dimension().location())));
        if(!player.getData(ModAttachments.MANA).canSpend(cost)) {message(player,"mana");return false;}
        var root=player.getRootVehicle();
        var dest=player.server.getLevel(ResourceKey.create(Registries.DIMENSION,entry.dimension()));
        if(beacon==null&&dest!=null){
            if(TravelFrame.plot(dest,entry.pos()))TravelFrame.prepare(dest,target,false);
            else if(!dest.hasChunkAt(entry.pos())&&dest.getWorldBorder().isWithinBounds(entry.pos()))
                dest.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL,
                        new net.minecraft.world.level.ChunkPos(entry.pos()),2,entry.pos());
        }
        CHANNELS.put(player.getUUID(),new Channel(target,player.serverLevel(),TravelFrame.anchor(root),root,hand,player.getItemInHand(hand),player.level().getGameTime(),cost,beacon,beacon==null?null:dest));
        player.setData(ModAttachments.RECALL_TICKS,DURATION);
        return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {if(event.getEntity() instanceof ServerPlayer player){TravelWait.tick(player);advance(player);}}
    public static void advance(ServerPlayer player) {
        var channel=CHANNELS.get(player.getUUID());if(channel==null) return;
        if(channel.beacon()!=null && (!PlayerRecall.visible(player,channel.beacon())
                ||channel.beacon().serverLevel()!=channel.beaconLevel()
                ||channel.beaconLevel().getEntity(channel.target())!=channel.beacon())){
            cancel(player,"player_unavailable");return;
        }
        var anchor=channel.origin().get();
        if(anchor==null || !player.isAlive() || player.isSpectator() || player.getRootVehicle()!=channel.root() || player.isSleeping() || player.serverLevel()!=channel.source()
                || channel.root().position().distanceToSqr(anchor)>0.0001 || player.getItemInHand(channel.hand())!=channel.stack()) {
            cancel(player,player.getItemInHand(channel.hand())!=channel.stack()?"switched":
                    player.getRootVehicle()!=channel.root()?"mount":"moved");return;
        }
        int remaining=player.getData(ModAttachments.RECALL_TICKS);
        int next=(int)Math.clamp(DURATION-(player.level().getGameTime()-channel.started()),0L,(long)DURATION);
        if(next>=remaining)return;
        double due=channel.cost()*(remaining-next)/DURATION;
        if(due>0){
            var mana=player.getData(ModAttachments.MANA);
            if(mana.current()+1e-8<due){cancel(player,"mana");return;}
            player.setData(ModAttachments.MANA,mana.spend(Math.min(mana.current(),due)));
        }
        if(next>0){player.setData(ModAttachments.RECALL_TICKS,next);return;}
        cancel(player,null);
        complete(player,channel);
    }
    private static void complete(ServerPlayer player,Channel channel) {
        if(channel.beacon()!=null){
            var target=channel.beacon();
            arrive(player,channel,target.serverLevel(),target.blockPosition());
            return;
        }
        var directory=WaymarkDirectory.get(player.serverLevel());var entry=directory.get(channel.target());
        if(!directory.knows(player.getUUID(),channel.target())) {message(player,"record");return;}
        if(entry==null) {message(player,"missing");return;}
        ServerLevel destination=player.server.getLevel(ResourceKey.create(Registries.DIMENSION,entry.dimension()));
        if(destination==null) {message(player,"dimension");return;}
        boolean plot=TravelFrame.plot(destination,entry.pos());
        if(plot)TravelFrame.prepare(destination,entry.id(),true);
        if(plot&&TravelFrame.loading(destination,entry.id())){
            TravelWait.begin(player,channel.stack(),()->{
                var current=directory.get(channel.target());
                return current!=null&&current.pos().equals(entry.pos())&&current.dimension().equals(entry.dimension())
                        &&TravelFrame.loading(destination,entry.id());
            },()->complete(player,channel));
            return;
        }
        if(plot&&TravelFrame.world(destination,entry.pos().getCenter())==null){message(player,"tracking");return;}
        if(!plot)destination.getChunkAt(entry.pos());
        boolean deathMark=com.mcmagic.omnira.spacetime.AmberDirectory.get(destination).owns(player.getUUID(),entry.id());
        if(!deathMark && (!(destination.getBlockEntity(entry.pos()) instanceof WaymarkBlockEntity mark) || !mark.id().equals(entry.id())
                || !destination.getBlockState(entry.pos().above()).is(ModBlocks.WAYMARK.get())
                || destination.getBlockState(entry.pos().above()).getValue(WaymarkBlock.HALF)!=DoubleBlockHalf.UPPER)) {
            if(!plot)directory.remove(entry.id());message(player,"missing");return;
        }
        arrive(player,channel,destination,entry.pos());
    }
    private static void arrive(ServerPlayer player,Channel channel,ServerLevel destination,BlockPos base){
        Vec3 landing=findLanding(destination,player,base);
        if(landing==null) {message(player,channel.root()==player?"landing":"vehicle_space");return;}
        var root=channel.root();
        if(!channel.stack().is(ModItems.ENHANCED_RECALL_CRYSTAL.get())&&com.mcmagic.omnira.space.anchor.StabilityField.blocks(root,destination,landing)){message(player,"field");return;}
        if(!DreamTransitRules.allowed(root)){message(player,"riders");return;}
        if(destination!=channel.source())for(var member:root.getSelfAndPassengers().toList())
            if(!member.canChangeDimensions(channel.source(),destination)){
                message(player,member==player?"dimension_denied":"passenger");return;
            }else if(!net.neoforged.neoforge.common.CommonHooks.onTravelToDimension(member,destination.dimension())){
                message(player,"cancelled");return;
            }
        boolean success;
        if(root==player){
            success=com.mcmagic.omnira.space.anchor.StabilityField.toolTravel(root,channel.stack().is(ModItems.ENHANCED_RECALL_CRYSTAL.get()),()->player.teleportTo(destination,landing.x,landing.y,landing.z,Set.of(),player.getYRot(),player.getXRot()));
            success=success && player.serverLevel()==destination && player.position().distanceToSqr(landing)<.01;
        }else{
            var arrived=com.mcmagic.omnira.space.anchor.StabilityField.toolTravel(root,channel.stack().is(ModItems.ENHANCED_RECALL_CRYSTAL.get()),()->root.changeDimension(new DimensionTransition(destination,landing,Vec3.ZERO,root.getYRot(),root.getXRot(),entity->{
                entity.setDeltaMovement(Vec3.ZERO);entity.fallDistance=0;entity.placePortalTicket(entity.blockPosition());
            })));
            success=arrived!=null && player.getRootVehicle()==arrived && player.serverLevel()==destination
                    && arrived.position().distanceToSqr(landing)<.01;
        }
        if(!success) {message(player,root==player?"rejected":"vehicle_failed");return;}
        TravelFrame.detach(player.getRootVehicle());
        player.setDeltaMovement(Vec3.ZERO);player.fallDistance=0;
        destination.playSound(null,player.blockPosition(),SoundEvents.ENDERMAN_TELEPORT,SoundSource.PLAYERS,.7F,1.3F);
        destination.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,landing.x,landing.y+1,landing.z,12,.3,.5,.3,.02);
    }
    public static Vec3 findLanding(ServerLevel level,ServerPlayer player,BlockPos base) {
        return findLanding(level,player,base,1);
    }
    public static Vec3 findLanding(ServerLevel level,ServerPlayer player,BlockPos base,int minRadius) {
        var root=player.getRootVehicle();
        double lowest=root.getY();
        for(var passenger:root.getIndirectPassengers())lowest=Math.min(lowest,passenger.getBoundingBox().minY);
        double lift=root.getY()-lowest;
        boolean ship=TravelFrame.plot(level,base);
        Vec3 fallback=null,deckFallback=null;
        boolean loadedDeckArea=false;
        for(int dy:new int[]{0,-1,1,-2,2,-3,3}) for(int radius=minRadius;radius<=6;radius++)
            for(int x=-radius;x<=radius;x++) for(int z=-radius;z<=radius;z++) {
                if(Math.max(Math.abs(x),Math.abs(z))!=radius) continue;
                var feet=base.offset(x,dy,z);var floor=feet.below();
                if(feet.getY()<level.getMinBuildHeight()+1 || feet.getY()+2>=level.getMaxBuildHeight()) continue;
                if(ship&&!com.mcmagic.omnira.compat.SableCompass.samePlot(level,base,feet))continue;
                if(!ship&&!level.hasChunkAt(feet))level.getChunkAt(feet);
                var support=level.getBlockState(floor);
                if(dangerous(support)||level.getFluidState(floor).is(net.minecraft.tags.FluidTags.LAVA))continue;
                var shape=support.getCollisionShape(level,floor);
                if(shape.isEmpty())continue;
                double top=shape.max(Direction.Axis.Y,.5,.5);
                if(!(top>0&&top<=1.5))continue;
                if(dangerous(level.getBlockState(feet)) || dangerous(level.getBlockState(feet.above()))
                        || !level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty()) continue;
                var local=Vec3.atBottomCenterOf(floor).add(0,top,0);
                var point=TravelFrame.world(level,local);
                if(point==null)continue;
                point=point.add(0,lift+(ship?.0625:0),0);
                var box=root.getDimensions(root==player?net.minecraft.world.entity.Pose.STANDING:root.getPose()).makeBoundingBox(point);
                for(var passenger:root.getIndirectPassengers())box=box.minmax(passenger.getBoundingBox().move(point.subtract(root.position())));
                if(box.minY<level.getMinBuildHeight() || box.maxY>=level.getMaxBuildHeight()
                        || !level.getWorldBorder().isWithinBounds(box))continue;
                var body=box.deflate(1e-6);
                if(ship&&!clearBlocks(level,body.move(local.add(0,lift,0).subtract(point))))continue;
                var min=BlockPos.containing(box.minX,box.minY,box.minZ);
                var max=BlockPos.containing(box.maxX,box.maxY,box.maxZ);
                // A moving deck can leave the warmed area. Only a clear deck candidate
                // may request cold terrain, never every column in the search radius.
                if(ship&&!level.hasChunksAt(min,max)){
                    if(loadedDeckArea)continue;
                    loadedDeckArea=true;
                    level.getChunkAt(min);
                    if(!level.hasChunkAt(max))level.getChunkAt(max);
                }
                boolean hazard=false;
                for(var at:BlockPos.betweenClosed(min,max))
                    if(dangerous(level.getBlockState(at)) || !level.getFluidState(at).isEmpty()){hazard=true;break;}
                if(hazard&&!ship)continue;
                // The same deck can intersect its projected world box due to pitch or interpolation.
                // Test the deck in its own frame and the terrain independently of physics entities.
                if(ship){
                    if(hazard||!clearBlocks(level,body)){
                        if(deckFallback==null)deckFallback=point;
                        continue;
                    }
                }else if(!level.noCollision(body))continue;
                if(level.getEntities(root,body,e->e.isAlive()&&!e.isSpectator()&&e.getRootVehicle()!=root
                        &&e instanceof net.minecraft.world.entity.LivingEntity).isEmpty()) return point;
                if(fallback==null)fallback=point;
            }
        return fallback!=null?fallback:deckFallback;
    }
    private static boolean clearBlocks(ServerLevel level,net.minecraft.world.phys.AABB box){
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
            var state=level.getBlockState(at);
            if(dangerous(state)||!state.getFluidState().isEmpty())return false;
            if(state.getCollisionShape(level,at).toAabbs().stream().anyMatch(shape->shape.move(at).intersects(box)))return false;
        }
        return true;
    }
    private static boolean dangerous(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(BlockTags.FIRE) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CACTUS) || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE) || state.getBlock() instanceof CampfireBlock;
    }
    @SubscribeEvent public static void damaged(LivingDamageEvent.Post event) {
        if(event.getNewDamage()>0 && event.getEntity() instanceof ServerPlayer player) cancel(player,"hurt");
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {if(event.getEntity() instanceof ServerPlayer player) cancel(player,null);}
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {CHANNELS.clear();TravelWait.clear();}
}
