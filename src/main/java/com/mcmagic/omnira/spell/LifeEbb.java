package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class LifeEbb extends MobEffect {
    static final String RADIUS="omnira_life_ebb_radius";
    public LifeEbb(){super(MobEffectCategory.HARMFUL,0x985D83);}
    @Override public boolean shouldApplyEffectTickThisTick(int remaining,int amplifier){return remaining%20==0;}
    @Override public boolean applyEffectTick(LivingEntity target,int amplifier){
        if(!(target.level() instanceof ServerLevel level))return true;
        float before=target.getHealth();
        com.mcmagic.omnira.combat.OmniraDamage.trueDamage(target,1<<Math.clamp(amplifier,0,3),target.damageSources().magic());
        float loss=before-target.getHealth();
        if(loss<=0)return true;
        int radius=Math.max(5,target.getPersistentData().getInt(RADIUS));
        var nearby=level.getEntitiesOfClass(LivingEntity.class,target.getBoundingBox().inflate(radius),
                e->e!=target && e.isAlive() && !e.isSpectator() && target.distanceToSqr(e)<=radius*radius);
        nearby.stream().min(java.util.Comparator.comparing((LivingEntity e)->!(e instanceof Player))
                .thenComparingDouble(target::distanceToSqr)).ifPresent(recipient->{
            SpellCue.Kind.EBB.between(level,target.getBoundingBox().getCenter(),recipient.getBoundingBox().getCenter());
            if(recipient.isInvertedHealAndHarm())recipient.hurt(recipient.damageSources().magic(),loss);
            else recipient.heal(loss);
        });
        return true;
    }
}
