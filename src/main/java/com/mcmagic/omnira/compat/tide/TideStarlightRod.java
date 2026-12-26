package com.mcmagic.omnira.compat.tide;

import static com.mcmagic.omnira.space.sea.StarlightRodItem.*;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.common.*;

public final class TideStarlightRod extends com.li64.tide.registries.items.TideFishingRodItem {
    public static FishingRodItem make() { return new TideStarlightRod(); }

    private TideStarlightRod() {
        super(1, 32.0, properties());
    }

    @Override public boolean isVoidproof(ItemStack stack) { return true; }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return hurtEnemyForStar(stack, target, attacker);
    }

    @Override public boolean isEnchantable(ItemStack stack) { return true; }

    @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return supportsEnchantmentForStar(stack, enchantment);
    }

    @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return primaryForStar(stack, enchantment);
    }

    @Override public boolean canPerformAction(ItemStack stack, ItemAbility action) {
        return action == ItemAbilities.SWORD_SWEEP || super.canPerformAction(stack, action);
    }
}
