package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import com.mcmagic.omnira.item.UnboundCoreEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid="omnira")
public final class SiphonPoison {
    private static final String OWNER="omnira_siphon_poison_owner";
    static void track(LivingEntity victim,Entity owner) {
        if(owner instanceof LivingEntity && owner!=victim && victim.hasEffect(MobEffects.POISON))
            victim.getPersistentData().putUUID(OWNER,owner.getUUID());
    }
    public static void afterTick(LivingEntity victim,float before) {
        if(before<=victim.getHealth() || !(victim.level() instanceof ServerLevel level))return;
        var data=victim.getPersistentData();
        if(data.hasUUID(OWNER) && level.getEntity(data.getUUID(OWNER)) instanceof LivingEntity owner &&
                owner.isAlive() && !(owner instanceof Player p && UnboundCoreEffects.equipped(p)))
            restore(victim,owner,(before-victim.getHealth())*.5F);
    }
    static void restore(LivingEntity victim,LivingEntity owner,float amount){
        float before=owner.getHealth();
        owner.heal(amount);
        if(owner.getHealth()>before && owner.level() instanceof ServerLevel level)
            SpellCue.Kind.SIPHON.between(level,victim.getBoundingBox().getCenter(),owner.getBoundingBox().getCenter());
    }
    @SubscribeEvent public static void added(MobEffectEvent.Added e) {
        if(e.getEffectInstance().is(MobEffects.POISON))e.getEntity().getPersistentData().remove(OWNER);
    }
    private SiphonPoison(){}
}
