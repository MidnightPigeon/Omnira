package com.mcmagic.omnira.registry;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Keeps existing worlds and stored items readable after public ID corrections. */
public final class ModRegistryAliases {
    private ModRegistryAliases() {}

    private static final java.util.Map<String, String> SPELL_COMPONENTS = java.util.Map.ofEntries(
            java.util.Map.entry("spell_heavy_strike", "element_heavy_strike"),
            java.util.Map.entry("spell_life_siphon", "element_life_siphon"),
            java.util.Map.entry("spell_shatter", "element_shatter"),
            java.util.Map.entry("spell_annihilation", "element_annihilation"),
            java.util.Map.entry("spell_shadow_execution", "element_shadow_execution"),
            java.util.Map.entry("spell_full_restore", "element_full_restore"),
            java.util.Map.entry("spell_cleanse", "element_cleanse"),
            java.util.Map.entry("spell_crystallization", "element_crystallization"),
            java.util.Map.entry("spell_dissipation", "element_dissipation"),
            java.util.Map.entry("spell_dissection", "element_dissection"),
            java.util.Map.entry("spell_intact_harvest", "element_intact_harvest"),
            java.util.Map.entry("spell_banishment", "element_banishment"),
            java.util.Map.entry("spell_bedrock_spell", "element_bedrock_spell"),
            java.util.Map.entry("spell_ash_cloud", "element_ash_cloud"),
            java.util.Map.entry("spell_corrosive_mist", "element_corrosive_mist"),
            java.util.Map.entry("spell_mana_affinity", "modifier_mana_affinity"),
            java.util.Map.entry("spell_overload", "modifier_overload"),
            java.util.Map.entry("spell_reprise", "modifier_reprise"),
            java.util.Map.entry("spell_illumination", "modifier_illumination"),
            java.util.Map.entry("spell_breakthrough", "modifier_breakthrough"),
            java.util.Map.entry("spell_buildup", "modifier_buildup"),
            java.util.Map.entry("spell_judgment", "modifier_judgment"),
            java.util.Map.entry("spell_solidification", "modifier_solidification"),
            java.util.Map.entry("spell_prayer", "modifier_prayer"),
            java.util.Map.entry("spell_discernment", "modifier_discernment"),
            java.util.Map.entry("spell_convergence", "compound_form_convergence"),
            java.util.Map.entry("spell_aegis", "compound_form_aegis"),
            java.util.Map.entry("spell_sanctuary", "compound_form_sanctuary"),
            java.util.Map.entry("spell_etching", "compound_form_etching"));

    public static String currentComponentId(String id) {
        return SPELL_COMPONENTS.getOrDefault(id, id);
    }

    public static void install() {
        // Migrate stored items without changing the spell operation codec.
        alias(ModItems.ITEMS, "sharp_breath", "element_harm");
        alias(ModItems.ITEMS, "healing_dew", "element_healing");
        alias(ModItems.ITEMS, "dissociation_thread", "element_dissociation");
        alias(ModItems.ITEMS, "construction_matrix", "element_construction");
        alias(ModItems.ITEMS, "amplification_star", "modifier_enhancement");
        alias(ModItems.ITEMS, "lingering_thread", "modifier_delay");
        alias(ModItems.ITEMS, "infusion_bud", "modifier_infusion");
        alias(ModItems.ITEMS, "holy_halo", "modifier_holy");
        alias(ModItems.ITEMS, "life_drain_origin", "element_dark_mist");
        alias(ModItems.ITEMS, "miniature_world", "element_reload");

        SPELL_COMPONENTS.forEach((oldId, newId) -> alias(ModItems.ITEMS, oldId, newId));
        alias(ModItems.ITEMS, "crystal_blouse", "crystal_top");
        alias(ModBlocks.BLOCKS, "void_fissure", "void_crevice");
        alias(ModItems.ITEMS, "void_fissure", "void_crevice");

        alias(ModBlocks.BLOCKS, "test_spell_core", "primordial_spell_core");
        alias(ModItems.ITEMS, "test_spell_core", "primordial_spell_core");
        alias(ModItems.ITEMS, "crystallized_nail", "crystallized_bone_nail");
        alias(ModItems.ITEMS, "sharpened_bone_nail", "sharpened_crystallized_bone_nail");
        alias(ModItems.ITEMS, "channelled_bone_nail", "channelled_crystallized_bone_nail");
        alias(ModItems.ITEMS, "coiled_bone_nail", "threaded_paradox_bone_nail");
        alias(ModItems.ITEMS, "pure_bone_nail", "pure_paradox_bone_nail");
        alias(ModItems.ITEMS, "hivesteel_arcane_needle", "tempered_paradox_needle");
        alias(ModItems.ITEMS, "pale_steel_arcane_needle", "pale_paradox_needle");

        alias(ModBlocks.BLOCKS, "spatial_crystal", "rough_spatial_crystal_block");
        alias(ModItems.ITEMS, "spatial_crystal", "rough_spatial_crystal_block");
        alias(ModBlocks.BLOCKS, "excited_spatial_crystal", "excited_rough_spatial_crystal_block");
        alias(ModItems.ITEMS, "excited_spatial_crystal", "excited_rough_spatial_crystal_block");

        for (String variant : new String[] {"", "cracked_", "sandbound_"}) {
            alias(ModBlocks.BLOCKS, variant + "eventide_bricks", variant + "time_eroded_bricks");
            alias(ModItems.ITEMS, variant + "eventide_bricks", variant + "time_eroded_bricks");
            for (String shape : new String[] {"stairs", "slab", "wall"}) {
                String oldName = variant + "eventide_brick_" + shape;
                String newName = variant + "time_eroded_brick_" + shape;
                alias(ModBlocks.BLOCKS, oldName, newName);
                alias(ModItems.ITEMS, oldName, newName);
            }
        }

    }

    private static void alias(DeferredRegister<?> register, String oldId, String newId) {
        register.addAlias(id(oldId), id(newId));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("omnira", path);
    }
}
