package com.mcmagic.omnira.compat.jei;

import com.mcmagic.omnira.registry.ModItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import java.util.List;

/** Display-only symbols: never recipe ingredients or transferable items. */
final class WritingSymbols {
    static void draw(GuiGraphics g,int x,int y,boolean element,int index){
        double time=net.minecraft.Util.getMillis()/1000.0+index*.43;
        double phase=time%3/3;
        float scale=(float)Math.sin(Math.PI*phase);
        if(scale<.15F)return;
        var choices=BuiltInRegistries.ITEM.getTag(element?ModItemTags.SPELL_ELEMENTS:ModItemTags.SPELL_MODIFIERS);
        if(choices.isEmpty() || choices.get().size()==0)return;
        var items=choices.get();
        var stack=new ItemStack(items.get((int)(time/3)%items.size()));
        g.pose().pushPose();g.pose().translate(x+8,y+8,0);g.pose().scale(scale,scale,1);g.renderFakeItem(stack,-8,-8);g.pose().popPose();
    }
    static List<Component> tooltip(boolean element){return List.of(Component.translatable(element?"jei.omnira.symbolic_element":"jei.omnira.symbolic_modifier"),Component.translatable("jei.omnira.symbolic_only"));}
    private WritingSymbols(){}
}
