package com.mcmagic.omnira.gametest;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_kitchen")
@PrefixGameTestTemplate(false)
public final class KitchenGameTests {
    @GameTest(template="spell_arena", timeoutTicks=440)
    public static void kitchenMeals(GameTestHelper h) {
        if (ModList.get().isLoaded("farmersdelight")) com.mcmagic.omnira.compat.kitchen.KitchenMealChecks.prepare(h);
        else h.succeed();
    }
    @GameTest(template="spell_arena", timeoutTicks=240)
    public static void nativeKitchenContainers(GameTestHelper h) throws Exception {
        if (ModList.get().isLoaded("farmersdelight")) com.mcmagic.omnira.compat.kitchen.KitchenContainerChecks.run(h);
        h.succeed();
    }
    @GameTest(template="spell_arena", timeoutTicks=180)
    public static void optionalKitchen(GameTestHelper h) {
        boolean installed = ModList.get().isLoaded("farmersdelight");
        for (String id : List.of("infused_crystal_knife", "enchanted_cutting_board", "mana_stove", "spiritual_crystal_pot", "infused_crystal_pot",
                "spicy_rune_stew", "sweet_rune_stew", "thick_rune_stew", "clear_rune_stew", "yesterdays_sliced_eel", "unordered_popcorn")) {
            h.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("omnira",id)) == installed, "Registry: " + id);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("omnira","kitchen/"+id)).isPresent() == installed, "Recipe: " + id);
        }
        if (installed) com.mcmagic.omnira.compat.kitchen.KitchenChecks.cookAndCut(h);
        else h.succeed();
    }
}
