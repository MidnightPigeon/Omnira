package com.mcmagic.omnira.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mcmagic.omnira.spell.SiphonPoison;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="net.minecraft.world.effect.PoisonMobEffect")
abstract class SiphonPoisonMixin {
    @WrapOperation(method="applyEffectTick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean omnira$siphon(LivingEntity target,DamageSource source,float amount,Operation<Boolean> damage){
        float before=target.getHealth();
        boolean accepted=damage.call(target,source,amount);
        if(accepted)SiphonPoison.afterTick(target,before);
        return accepted;
    }
}
