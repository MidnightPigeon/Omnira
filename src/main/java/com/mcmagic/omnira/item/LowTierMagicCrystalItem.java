package com.mcmagic.omnira.item;

import com.mcmagic.omnira.registry.ModDataComponents;
import com.mcmagic.omnira.spell.ElementType;
import com.mcmagic.omnira.spell.SpellPattern;
import com.mcmagic.omnira.spell.SpellCasting;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class LowTierMagicCrystalItem extends Item {
    public LowTierMagicCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.get(ModDataComponents.SPELL_PATTERN.get()) == null) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("tooltip.omnira.low_tier_magic_crystal.unwritten"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if(player instanceof net.minecraft.server.level.ServerPlayer p){
            if(com.mcmagic.omnira.spell.AdvancedModifiers.beginPrayer(p,stack,stack,()->use(level,p,hand)))return InteractionResultHolder.success(stack);
            var written=com.mcmagic.omnira.spell.SpellPayload.of(stack);
            if(written.keywords().contains("modifier_solidification")){
                double cost=com.mcmagic.omnira.mana.ManaCosts.cost(p,com.mcmagic.omnira.spell.AdvancedModifiers.cost(written,stack.get(ModDataComponents.SPELL_PATTERN)));
                if(!com.mcmagic.omnira.mana.ManaEvents.trySpendExact(p,cost))return InteractionResultHolder.fail(stack);
                com.mcmagic.omnira.spell.AdvancedModifiers.solidify(p,stack);stack.consume(1,p);
                p.getCooldowns().addCooldown(this,20);com.mcmagic.omnira.spell.AdvancedModifiers.cooldown(p,20);
                return InteractionResultHolder.success(stack);
            }
        }
        if(stack.get(ModDataComponents.SPELL_PATTERN).chaosTheory()){
            if(player instanceof net.minecraft.server.level.ServerPlayer p){
                var payload=com.mcmagic.omnira.spell.SpellPayload.of(stack);
                if(!com.mcmagic.omnira.spell.ChaosBeam.start(p,hand,ItemStack.EMPTY,payload,p.getAttributeValue(com.mcmagic.omnira.registry.ModAttributes.SPELL_POWER),
                        com.mcmagic.omnira.mana.ManaCosts.cost(p,com.mcmagic.omnira.spell.AdvancedModifiers.cost(payload,stack.get(ModDataComponents.SPELL_PATTERN)))))return InteractionResultHolder.fail(stack);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
        if (!level.isClientSide) {
            if (!SpellCasting.castFrom(player,stack, stack.get(ModDataComponents.SPELL_PATTERN.get()), com.mcmagic.omnira.spell.SpellPayload.of(stack), player.getAttributeValue(com.mcmagic.omnira.registry.ModAttributes.SPELL_POWER),SpellCasting.Modifiers.NONE)) {
                player.displayClientMessage(Component.translatable("message.omnira.crystal.invalid_target"), true);
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this, com.mcmagic.omnira.spell.SpellCooldowns.ticks(player,20,1));
            player.awardStat(Stats.ITEM_USED.get(this));
            com.mcmagic.omnira.spell.AdvancedModifiers.cooldown(player,com.mcmagic.omnira.spell.SpellCooldowns.ticks(player,20,1));
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        if(player instanceof net.minecraft.server.level.ServerPlayer p)com.mcmagic.omnira.spell.ChaosBeam.beforeDrop(p,stack);
        return !stack.isEmpty() && super.onDroppedByPlayer(stack,player);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        SpellPattern pattern = stack.get(ModDataComponents.SPELL_PATTERN.get());
        if (pattern == null) {
            tooltipComponents.add(Component.translatable("tooltip.omnira.low_tier_magic_crystal.unwritten")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        var payload=com.mcmagic.omnira.spell.SpellPayload.of(stack);
        var form=pattern.composite()?Component.translatable("spell_composite.omnira."+pattern.compositeName()).withStyle(s->s.withColor(pattern.tooltipColor())):
                keyword("spell_target_keyword",pattern.targetKeyword().getSerializedName(),pattern.targetElement());
        if(pattern.shapeElement()!=null)form.append(Component.literal(", ").withStyle(ChatFormatting.GRAY))
                .append(keyword("spell_shape_keyword",pattern.shapeKeyword().getSerializedName(),pattern.shapeElement()));
        tooltipComponents.add(form);
        if(!payload.keywords().isEmpty()) {
            var line=Component.empty();
            for(String key:payload.visibleKeywords()) {
                if(!line.getSiblings().isEmpty()) line.append(", ");
                line.append(Component.translatable("spell_component.omnira."+key));
            }
            tooltipComponents.add(line.withStyle(ChatFormatting.GRAY));
        } else {
            // Pre-keyword crystals retain known elements; never invent their historical materials.
            for(var effect:payload.effects())
                tooltipComponents.add(Component.translatable("spell_component.omnira."+ (effect.utility()?effect.operation():effect.healing()?"healing":"harm"))
                        .withStyle(ChatFormatting.GRAY));
        }
    }

    private static MutableComponent keyword(String prefix, String keyword, ElementType sourceElement) {
        return Component.translatable(prefix + ".omnira." + keyword)
                .withStyle(style -> style.withColor(sourceElement.tooltipColor()));
    }
}
