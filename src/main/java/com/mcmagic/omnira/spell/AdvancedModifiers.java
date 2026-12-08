package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import com.mcmagic.omnira.registry.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.*;
import java.util.*;

@EventBusSubscriber(modid="omnira")
public final class AdvancedModifiers {
    private static final Set<String> IDS=Set.of("modifier_mana_affinity","modifier_overload","modifier_reprise","modifier_illumination",
            "modifier_breakthrough","modifier_buildup","modifier_judgment","modifier_solidification","modifier_prayer","modifier_discernment");
    public static boolean isModifier(String id){return IDS.contains(id);}
    public static String keyword(ItemStack stack){
        var key=BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key.getNamespace().equals("omnira") && IDS.contains(key.getPath())?key.getPath():"";
    }
    private static final String BUILDUP="omnira_spell_buildup_remaining";
    public static void cooldown(Player player,int ticks){player.getPersistentData().putInt(BUILDUP,60+Math.max(0,ticks));}
    public static void sustainedCast(Player p){
        var data=p.getPersistentData();data.putInt(BUILDUP,Math.max(60,data.getInt(BUILDUP)));
    }
    public static double power(Player player,SpellPayload payload,double base){
        var keys=payload.keywords();
        double multiplier=1;
        if(keys.contains("modifier_overload"))multiplier+=.5;
        if(keys.contains("modifier_prayer"))multiplier+=.75;
        if(keys.contains("modifier_buildup"))multiplier+=.5*(1-Math.clamp(player.getPersistentData().getInt(BUILDUP),0,60)/60D);
        if(keys.contains("modifier_illumination"))multiplier*=.5+.1*player.level().getMaxLocalRawBrightness(player.blockPosition());
        return base*multiplier;
    }
    public static void castFeedback(Player player,SpellPayload payload){
        if(player.level() instanceof ServerLevel level && payload.keywords().contains("modifier_buildup")
                && player.getPersistentData().getInt(BUILDUP)==0)
            SpellCue.Kind.CHARGED.at(level,player.getBoundingBox().getCenter());
    }
    public static double cost(SpellPayload payload){
        return cost(payload,null);
    }
    public static double cost(SpellPayload payload,SpellPattern pattern){
        var keys=payload.keywords();
        int percent=100;
        if(pattern!=null && pattern.mode()==SpellPattern.Mode.ETCHING)percent+=100;
        if(keys.contains("modifier_solidification"))percent+=100;
        if(keys.contains("modifier_mana_affinity"))percent-=50;
        if(keys.contains("modifier_overload"))percent+=50;
        if(keys.contains("modifier_breakthrough"))percent+=25;
        if(keys.contains("modifier_prayer"))percent-=25;
        return payload.baseCost()*(Math.max(0,percent)/100.0);
    }
    public static boolean solidify(ServerPlayer player,ItemStack crystal){
        var payload=SpellPayload.of(crystal);
        if(!payload.keywords().contains("modifier_solidification"))return false;
        var copy=crystal.copyWithCount(1);var keys=new ArrayList<>(payload.keywords());
        int components=Collections.frequency(keys,"modifier_solidification");
        keys.removeIf("modifier_solidification"::equals);
        copy.set(ModDataComponents.SPELL_PAYLOAD,new SpellPayload(Math.max(0,payload.baseCost()-10*components),payload.damage(),payload.effects(),keys));
        var level=player.serverLevel();
        var eye=player.getEyePosition();
        var forward=player.getLookAngle();
        var hit=level.clip(new net.minecraft.world.level.ClipContext(eye,eye.add(forward.scale(1.25)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,player));
        var point=eye.add(forward.scale(Math.max(0,eye.distanceTo(hit.getLocation())-.2)));
        var suspended=new CondensedCrystal(com.mcmagic.omnira.registry.ModEntityTypes.CONDENSED_CRYSTAL.get(),level);
        suspended.setPos(point);suspended.setCrystal(copy);level.addFreshEntity(suspended);
        SpellCue.Kind.COPY.at(level,point);
        return true;
    }
    private record Prayer(ServerPlayer player,ItemStack carrier,ItemStack crystal,Vec3 pos,ServerLevel level,int started,Runnable finish){}
    private static final Map<UUID,Prayer> PRAYERS=new HashMap<>();
    public static boolean praying(Player p){return PRAYERS.containsKey(p.getUUID());}
    public static void cancel(Player p){
        if(PRAYERS.remove(p.getUUID())!=null)p.displayClientMessage(net.minecraft.network.chat.Component.empty(),true);
    }
    private static final Set<UUID> COMPLETING=new HashSet<>();
    public static boolean beginPrayer(ServerPlayer p,ItemStack carrier,ItemStack crystal,Runnable finish){
        var keys=SpellPayload.of(crystal).keywords();
        if(!keys.contains("modifier_prayer") || keys.contains("modifier_solidification") || COMPLETING.contains(p.getUUID()))return false;
        if(PRAYERS.putIfAbsent(p.getUUID(),new Prayer(p,carrier,crystal.copy(),p.position(),p.serverLevel(),p.tickCount,finish))==null)
            progress(p,0);
        return true;
    }
    private static void progress(ServerPlayer p,int steps){
        var line=net.minecraft.network.chat.Component.translatable("spell_component.omnira.modifier_prayer")
                .append("  ").withStyle(net.minecraft.ChatFormatting.GOLD);
        line.append(net.minecraft.network.chat.Component.literal("▰".repeat(steps)).withStyle(net.minecraft.ChatFormatting.YELLOW));
        line.append(net.minecraft.network.chat.Component.literal("▱".repeat(12-steps)).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        p.displayClientMessage(line,true);
    }
    @SubscribeEvent public static void hurt(LivingDamageEvent.Post e){
        if(e.getNewDamage()>0 && e.getEntity() instanceof ServerPlayer p)cancel(p);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){PRAYERS.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var data=p.getPersistentData();int remaining=data.getInt(BUILDUP);
        if(remaining>0 && !com.mcmagic.omnira.time.StilledTime.pauseSpellCooldown(p)){
            if(remaining==1)data.remove(BUILDUP);else data.putInt(BUILDUP,remaining-1);
        }
        var prayer=PRAYERS.get(p.getUUID());if(prayer==null)return;
        if(!p.isAlive() || p.isSpectator() || p.level()!=prayer.level || p.position().distanceToSqr(prayer.pos)>1.e-8 ||
                p.getMainHandItem()!=prayer.carrier && p.getOffhandItem()!=prayer.carrier){cancel(p);return;}
        if(prayer.carrier.getItem() instanceof com.mcmagic.omnira.item.StaffItem || prayer.carrier.getItem() instanceof com.mcmagic.omnira.item.IndustrialWheelItem){
            if(!ItemStack.isSameItemSameComponents(prayer.crystal,com.mcmagic.omnira.item.StaffItem.nextCrystal(p))){cancel(p);return;}
        }
        if(prayer.carrier.getItem() instanceof com.mcmagic.omnira.item.ArcaneArquebusItem &&
                !ItemStack.isSameItemSameComponents(prayer.crystal,com.mcmagic.omnira.item.ArcaneArquebusItem.crystal(prayer.carrier))){cancel(p);return;}
        int elapsed=p.tickCount-prayer.started;
        if(elapsed<60){if(elapsed>0 && elapsed%5==0)progress(p,elapsed/5);return;}
        progress(p,12);
        PRAYERS.remove(p.getUUID());COMPLETING.add(p.getUUID());
        try{prayer.finish.run();}finally{COMPLETING.remove(p.getUUID());}
    }
    private AdvancedModifiers(){}
}
