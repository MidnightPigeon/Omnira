package com.mcmagic.omnira.item.staff;

import com.mcmagic.omnira.combat.OmniraDamage;
import com.mcmagic.omnira.item.UnboundCoreEffects;
import com.mcmagic.omnira.registry.ModAttributes;
import com.mcmagic.omnira.spell.*;
import com.mcmagic.omnira.spell.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

final class BladeImpact {
    private static final SpellEffect RELOAD=new SpellEffect(false,0,0,false,"reload",1,0,0);
    private final ServerPlayer owner;
    private final ItemStack staff;
    private final StaffSocket.Core core;
    private final float base,power;
    final boolean active;

    BladeImpact(ServerPlayer p,ItemStack staff,StaffSocket.Core core){
        owner=p;this.staff=staff;this.core=core;
        base=(float)p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        power=(float)p.getAttributeValue(ModAttributes.SPELL_POWER);
        active=core==StaffSocket.Core.OMNI&&p.getRandom().nextBoolean();
    }
    void hit(LivingEntity target){
        var source=new net.minecraft.world.damagesource.DamageSource(owner.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.MOB_PROJECTILE),owner,owner);
        float damage=EnchantmentHelper.modifyDamage(owner.serverLevel(),staff,target,owner.damageSources().playerAttack(owner),base)*power;
        float before=target.getHealth();
        switch(core){
            case AIR -> damage*=.5f;
            case LIGHT -> damage*=2;
            case SPACE -> {OmniraDamage.trueDamage(target,damage,source);return;}
            case OMNI -> damage*=10;
            default -> {}
        }
        target.hurt(source,damage);
        if(core==StaffSocket.Core.DARK && !UnboundCoreEffects.equipped(owner))
            owner.heal(Math.max(0,before-target.getHealth()));
        if(core==StaffSocket.Core.OMNI && target.isAlive() && !WorldEntityKinds.boss(target)
                && WorldEntityKinds.eligible(target) && !ReloadEffect.blocked(target.getType())){
            if(active)ReloadEffect.living(RELOAD,target);
            else target.discard();
        }
    }
    void seedBlock(BlockPos pos){
        var level=owner.serverLevel();
        if(active)ReloadEffect.block(RELOAD,owner,pos);
        else if(UtilitySpellEffects.allowed(owner,pos)){
            var state=level.getBlockState(pos);
            if(state.getDestroySpeed(level,pos)<0||ReloadEffect.blocked(state.getBlock()))return;
            var be=level.getBlockEntity(pos);
            if(be instanceof net.minecraft.world.Clearable storage)storage.clearContent();
            level.removeBlockEntity(pos);
            level.removeBlock(pos,false);
        }
    }
}
