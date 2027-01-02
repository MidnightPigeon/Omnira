package com.mcmagic.omnira.guidance;

import com.mcmagic.omnira.item.*;
import com.mcmagic.omnira.item.staff.StaffAssembly;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.SpellPayload;
import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** Inverse of the stored spell/staff composition, not a crafting-history ledger. */
public final class UniversalUnderstanding {
    private UniversalUnderstanding() {}
    public static List<ItemStack> materials(ItemStack stack) {
        if (stack.is(ModItems.MODULAR_STAFF.get())) {
            var assembly=StaffAssembly.of(stack);
            return assembly.valid()?assembly.components():List.of();
        }
        if (!(stack.getItem() instanceof LowTierMagicCrystalItem)) return List.of();
        var result=new ArrayList<ItemStack>();
        boolean advanced=stack.is(com.mcmagic.omnira.aggregation.AggregationContent.CRYSTAL.get())||stack.getItem() instanceof WorldRotationCrystalItem;
        result.add(new ItemStack(advanced?ModItems.INFUSED_SPIRITUAL_CRYSTAL.get():ModItems.SPIRITUAL_CRYSTAL.get()));
        var pattern=stack.get(ModDataComponents.SPELL_PATTERN);
        if (pattern==null) return result;
        if(pattern.chaosTheory() || pattern.unordered())
            result.add(new ItemStack(ModItems.UNORDERED_ELEMENT_CLUSTER.get(),pattern.chaosTheory()?2:1));
        else if(pattern.advanced())result.add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","compound_form_"+pattern.compositeName()))));
        else result.add(new ItemStack(pattern.targetElement().microcoreItem().get()));
        if (pattern.shapeElement()!=null) result.add(new ItemStack(pattern.shapeElement().microcoreItem().get()));
        if (pattern.worldRotation()) return result;
        // Element keywords are unique, while repeated modifier keywords encode their multiplicity.
        var seen=new HashSet<String>();
        var written=new ArrayList<>(keywords(SpellPayload.of(stack)));
        if(pattern.unordered())written.remove("enhancement"); // Innate, never paid as a material.
        for (var keyword:written) {
            Item item=switch(keyword) {
                case "harm" -> ModItems.ELEMENT_HARM.get();
                case "healing" -> ModItems.ELEMENT_HEALING.get();
                case "dark_breath" -> ModItems.ELEMENT_DARK_MIST.get();
                case "dissociation" -> ModItems.ELEMENT_DISSOCIATION.get();
                case "construction" -> ModItems.ELEMENT_CONSTRUCTION.get();
                case "reload" -> com.mcmagic.omnira.registry.ModItems.ELEMENT_RELOAD.get();
                case "delay" -> ModItems.MODIFIER_DELAY.get();
                case "holy" -> ModItems.MODIFIER_HOLY.get();
                case "enhancement" -> ModItems.MODIFIER_ENHANCEMENT.get();
                case "infusion" -> ModItems.MODIFIER_INFUSION.get();
                default -> (com.mcmagic.omnira.spell.AdvancedElement.of(keyword)!=null || com.mcmagic.omnira.spell.AdvancedModifiers.isModifier(keyword))?net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira",keyword)):null;
            };
            boolean modifier=Set.of("delay","holy","enhancement","infusion").contains(keyword) || com.mcmagic.omnira.spell.AdvancedModifiers.isModifier(keyword);
            if (item!=null && (modifier||seen.add(keyword))) result.add(new ItemStack(item));
        }
        return List.copyOf(result);
    }
    private static List<String> keywords(SpellPayload payload) {
        var result=new ArrayList<>(payload.keywords());
        int enhancement=0,delay=0,infusion=0;
        for(var effect:payload.effects()) {
            boolean advanced=com.mcmagic.omnira.spell.AdvancedElement.of(effect.operation())!=null;
            String element=advanced||effect.utility()||effect.darkness()?effect.operation():effect.healing()?"healing":"harm";
            if(!result.contains(element))result.add(element);
            boolean potion=!advanced&&!effect.utility()&&!effect.darkness();
            enhancement=Math.max(enhancement,potion?Math.max(0,effect.amplifier()-(effect.duration()>0?0:1)):effect.enhancement());
            delay=Math.max(delay,potion&&effect.duration()>0?1+Math.max(0,(effect.duration()-800)/1200):effect.delay());
            infusion=Math.max(infusion,Math.max(effect.infusion(),effect.infused()?1:0));
        }
        // Older crystals may predate keywords; shared modifiers are inferred once, not once per effect.
        if(result.contains("modifier_breakthrough"))enhancement=Math.max(0,enhancement-4);
        if(!result.contains("enhancement"))for(int i=0;i<enhancement;i++)result.add("enhancement");
        if(!result.contains("delay"))for(int i=0;i<delay;i++)result.add("delay");
        if(!result.contains("infusion"))for(int i=0;i<infusion;i++)result.add("infusion");
        return result;
    }
    public static void use(Player player) {
        if (player.level().isClientSide || player.isSpectator() || !player.isAlive()) return;
        var mana=player.getData(ModAttachments.MANA);
        double maximum=player.getAttributeValue(ModAttributes.MAX_MANA);
        player.setData(ModAttachments.MANA,new com.mcmagic.omnira.mana.ManaState(Math.max(mana.current(),maximum),maximum,mana.affinity()));
        var held=player.getMainHandItem();
        var result=materials(held);
        if (!result.isEmpty()) {
            held.shrink(1);
            for(var material:result) {
                var output=material.copy();player.addItem(output);
                if(!output.isEmpty())player.drop(output,false);
            }
        }
    }
}
