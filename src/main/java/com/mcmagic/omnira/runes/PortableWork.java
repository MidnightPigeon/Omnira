package com.mcmagic.omnira.runes;
import com.mcmagic.omnira.mana.ManaEvents;
import com.mcmagic.omnira.registry.ModAttachments;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="omnira")
public final class PortableWork {
    private static final Map<ServerPlayer,PortableWork> JOBS=new WeakHashMap<>();
    // Compare against the original position so a slow drift cannot accumulate.
    private static final double TOLERANCE = 1.0 / 16;
    private final Vec3 origin;
    private final ServerLevel level;
    private final InteractionHand hand;
    private final ItemStack held;
    private final int rune;
    private int elapsed;
    private PortableWork(ServerPlayer player,InteractionHand hand,int rune){
        this.hand=hand;
        this.rune=rune;
        held=player.getItemInHand(hand);
        origin=player.position();
        level=player.serverLevel();
    }
    static boolean active(ServerPlayer player){return JOBS.containsKey(player);}
    static boolean start(ServerPlayer player,InteractionHand hand,int rune){
        if(active(player)||player.containerMenu instanceof RuneMenu menu&&menu.working())return false;
        JOBS.put(player,new PortableWork(player,hand,rune));
        player.setData(ModAttachments.RUNE_LIGHT,rune+1);
        return true;
    }
    private static void end(ServerPlayer player){
        if(JOBS.remove(player)!=null)player.setData(ModAttachments.RUNE_LIGHT,0);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer player)end(player);
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer player&&event.getNewDamage()>0)end(player);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer player){
            if(player.containerMenu instanceof RuneMenu menu)menu.advance(player);
            if(!JOBS.isEmpty())advance(player);
        }
    }
    static void insufficient(ServerPlayer player){
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.omnira.mana.insufficient")
            .withStyle(net.minecraft.ChatFormatting.RED),true);
    }
    static void advance(ServerPlayer player){
        PortableWork job=JOBS.get(player);
        if(job==null)return;
        if(!player.isAlive()||player.isSpectator()||player.level()!=job.level||
            job.held!=player.getItemInHand(job.hand)||job.held.isEmpty()||
            player.position().distanceToSqr(job.origin)>TOLERANCE*TOLERANCE){
            end(player);
        }else if(!ManaEvents.trySpendExact(player,RuneOrbs.COST)){
            insufficient(player);
            player.serverLevel().sendParticles(new net.minecraft.core.particles.DustParticleOptions(
                new org.joml.Vector3f(1,.08f,.12f),1),player.getX(),player.getY()+1,player.getZ(),14,.35,.45,.35,0);
            end(player);
        }else if(++job.elapsed>=RuneOrbs.DURATION){
            end(player);
            var result=RuneOrbs.RUNES.get(job.rune).get().getDefaultInstance();
            if(!player.addItem(result))player.drop(result,false);
        }
    }
}
