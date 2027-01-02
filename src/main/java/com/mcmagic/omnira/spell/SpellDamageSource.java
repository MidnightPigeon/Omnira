package com.mcmagic.omnira.spell;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;

/** Presentation is independent of damage tags, armor rules and attribution. */
public final class SpellDamageSource extends DamageSource {
    private final String message;
    private ItemStack weapon=ItemStack.EMPTY;
    @Override public ItemStack getWeaponItem(){return weapon.isEmpty()?super.getWeaponItem():weapon;}
    public static boolean direct(ItemStack staff,Entity hit,SpellDamageSource source,float amount){
        return enchantedHit(staff,hit,source,amount,false);
    }
    static boolean enchantedHit(ItemStack staff,Entity hit,SpellDamageSource source,float amount,boolean trueDamage){
        var target=SpellCasting.livingTarget(hit);
        if(staff.isEmpty() || amount<=0 || target==null || !(target.level() instanceof ServerLevel level)
                || !(source.getEntity() instanceof LivingEntity caster))
            return trueDamage&&target!=null?com.mcmagic.omnira.combat.OmniraDamage.trueDamage(target,amount,source):direct(hit,source,amount);
        source.weapon=staff;
        float damage=EnchantmentHelper.modifyDamage(level,staff,target,source,amount);
        boolean applied=trueDamage?com.mcmagic.omnira.combat.OmniraDamage.trueDamage(target,damage,source):direct(hit,source,damage);
        if(!applied)return false;
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level,target,source,staff);
        float push=EnchantmentHelper.modifyKnockback(level,staff,target,source,0);
        if(push>0 && caster!=target)target.knockback(push*.5,caster.getX()-target.getX(),caster.getZ()-target.getZ());
        return true;
    }
    public SpellDamageSource(Holder<DamageType> type,Entity source,Entity owner,String message) {
        super(type,source,owner);this.message=message;
    }
    public static boolean direct(Entity hit,SpellDamageSource source,float amount){
        var target=SpellCasting.livingTarget(hit);
        if(target!=null && amount>0 && !target.isInvulnerableTo(source) && Aegis.protect(target,source))return false;
        if(target!=null && source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
                && player.getData(com.mcmagic.omnira.registry.ModAttachments.AFFINITY).active()==com.mcmagic.omnira.mana.Affinity.SPACETIME)
            return com.mcmagic.omnira.combat.OmniraDamage.trueDamage(target,amount,source);
        return hit.hurt(source,amount);
    }
    public static SpellDamageSource of(LivingEntity target,ResourceKey<DamageType> type,Entity source,Entity owner,String message) {
        return new SpellDamageSource(target.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type),source,owner,message);
    }
    public static SpellDamageSource physical(LivingEntity target,Entity source,Entity owner,String message) {
        boolean burst=source instanceof com.mcmagic.omnira.spell.entity.SpellEntity spell&&spell.kind()==com.mcmagic.omnira.spell.entity.SpellEntity.Kind.BURST;
        return of(target,burst?(owner instanceof net.minecraft.world.entity.player.Player?DamageTypes.PLAYER_EXPLOSION:DamageTypes.EXPLOSION):DamageTypes.MOB_PROJECTILE,source,owner,message);
    }
    @Override public Component getLocalizedDeathMessage(LivingEntity victim) {
        Entity attacker=getEntity()!=null?getEntity():getDirectEntity();
        return attacker==null?Component.translatable("death.attack.omnira."+message+".unattributed",victim.getDisplayName())
                :Component.translatable("death.attack.omnira."+message,victim.getDisplayName(),attacker.getDisplayName());
    }
}
