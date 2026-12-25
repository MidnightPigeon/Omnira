package com.mcmagic.omnira.mixin;

import com.mcmagic.omnira.item.AnalysisCrystalItem;
import com.mcmagic.omnira.item.CrystallizedPhilosophersStoneItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Recipe.class)
public interface RepairItemRecipeMixin {
    // Keep the inherited default method. Adding a CraftingInput override to RepairItemRecipe
    // generates a bridge that dispatches back to subclasses calling super (e.g. Occultism).
    @Inject(method="getRemainingItems", at=@At("RETURN"))
    private void omnira$consumeRepairedCrystals(RecipeInput input, CallbackInfoReturnable<NonNullList<ItemStack>> result) {
        if (!((Object)this instanceof RepairItemRecipe)) {
            // Vanilla shapeless recipes store a fixed result. Leave custom recipes and
            // conversions using either catalyst alone in control of their own remainders.
            if (!((Object)this instanceof ShapelessRecipe recipe) || recipe.getClass() != ShapelessRecipe.class
                    || !(input instanceof CraftingInput grid)
                    || grid.ingredientCount() != 2
                    || !(recipe.getResultItem(RegistryAccess.EMPTY).getItem() instanceof AnalysisCrystalItem))
                return;
            boolean stone=false;
            for (int i=0; i<input.size(); i++)
                if (input.getItem(i).getItem() instanceof CrystallizedPhilosophersStoneItem) stone=true;
            if (!stone) return;
        }
        for (int slot=0; slot<input.size(); slot++) {
            if (input.getItem(slot).getItem() instanceof AnalysisCrystalItem)
                result.getReturnValue().set(slot, ItemStack.EMPTY);
        }
    }
}
