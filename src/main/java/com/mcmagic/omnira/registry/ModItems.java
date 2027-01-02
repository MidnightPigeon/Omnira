package com.mcmagic.omnira.registry;

import com.mcmagic.omnira.Omnira;
import com.mcmagic.omnira.item.LowTierMagicCrystalItem;
import com.mcmagic.omnira.item.PrimaryMicrocoreItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Omnira.MOD_ID);
    public static final DeferredItem<com.mcmagic.omnira.item.IndustrialWheelItem> INDUSTRIAL_WHEEL=ITEMS.registerItem("industrial_wheel",com.mcmagic.omnira.item.IndustrialWheelItem::new);
    public static final DeferredItem<Item> INCOMPLETE_INDUSTRIAL_WHEEL=ITEMS.registerSimpleItem("incomplete_industrial_wheel",new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> UNORDERED_ELEMENT_CLUSTER=ITEMS.registerItem("unordered_element_cluster",com.mcmagic.omnira.item.UnorderedClusterItem::new);
    public static final DeferredItem<Item> MUSIC_DISC_LIU_NIAN=ITEMS.registerSimpleItem("music_disc_liu_nian",new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
            .jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","liu_nian"))));
    public static final DeferredItem<Item> MUSIC_DISC_WEAVER_SPIRIT=ITEMS.registerSimpleItem("music_disc_weaver_spirit",new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
            .jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","weaver_spirit"))));
    public static final DeferredItem<Item> MUSIC_DISC_MI_MENG_YE=ITEMS.registerSimpleItem("music_disc_mi_meng_ye",new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
            .jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","mi_meng_ye"))));
    public static final DeferredItem<Item> MUSIC_DISC_SPACE=ITEMS.registerSimpleItem("music_disc_space",new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
            .jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","po_sui_shi_jie"))));
    public static final DeferredItem<com.mcmagic.omnira.weaver.FounderApprovalItem> FOUNDER_APPROVAL=
            ITEMS.registerItem("founder_approval",com.mcmagic.omnira.weaver.FounderApprovalItem::new);
    public static final DeferredItem<Item> VOYAGER_VIOLIN=ITEMS.register("voyager_violin",()->
            new com.mcmagic.omnira.music.VoyagerViolinItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<BlockItem> CRYSTAL_SIGN=ITEMS.register("crystal_sign",()->new com.mcmagic.omnira.sign.CrystalSigns.PlacementItem(
            new Item.Properties().stacksTo(16),ModBlocks.CRYSTAL_SIGN.get(),ModBlocks.CRYSTAL_WALL_SIGN.get(),null));
    public static final DeferredItem<BlockItem> WISDOM_SIGN=ITEMS.register("marvelous_wisdom_sign",()->new com.mcmagic.omnira.sign.CrystalSigns.PlacementItem(
            new Item.Properties().stacksTo(16),ModBlocks.WISDOM_SIGN.get(),ModBlocks.WISDOM_WALL_SIGN.get(),ModBlocks.WISDOM_HANGING_SIGN.get()));
    public static final DeferredItem<BlockItem> ROUGH_ALCHEMICAL_ENERGY_CORE=ITEMS.registerSimpleBlockItem(ModBlocks.ROUGH_ALCHEMICAL_ENERGY_CORE);
    public static final DeferredItem<BlockItem> ROUGH_ALCHEMY_CAULDRON=ITEMS.register("rough_alchemy_cauldron",()->new com.mcmagic.omnira.alchemy.AlchemyCauldronItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> REACTION_POOL=ITEMS.register("large_alchemical_reaction_pool",()->new com.mcmagic.omnira.alchemy.ReactionPoolBlock.PlacementItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> PRIMITIVE_REACTION_CAULDRON=ITEMS.registerSimpleBlockItem(ModBlocks.PRIMITIVE_REACTION_CAULDRON);
    public static final DeferredItem<BlockItem> TEMPORAL_MOTE=ITEMS.registerSimpleBlockItem(ModBlocks.TEMPORAL_MOTE);
    public static final DeferredItem<BlockItem> SPATIAL_REMNANT=ITEMS.registerSimpleBlockItem(ModBlocks.SPATIAL_REMNANT);
    public static final DeferredItem<BlockItem> FOLD_GATE_FRAME=ITEMS.registerSimpleBlockItem(ModBlocks.FOLD_GATE_FRAME);
    public static final DeferredItem<BlockItem> STABLE_FOLD_GATE=ITEMS.registerSimpleBlockItem(ModBlocks.STABLE_FOLD_GATE);
    public static final DeferredItem<BlockItem> UNSTABLE_FOLD_GATE=ITEMS.registerSimpleBlockItem(ModBlocks.UNSTABLE_FOLD_GATE);
    public static final DeferredItem<Item> SPACE_WARP_POINT=ITEMS.registerSimpleItem("space_warp_point",new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> PURE_MIRROR=ITEMS.registerSimpleItem("pure_mirror");
    public static final DeferredItem<BlockItem> WONDERLAND_POKER_STAND=ITEMS.registerSimpleBlockItem(ModBlocks.WONDERLAND_POKER_STAND);
    public static final DeferredItem<Item> DREAM_RABBIT_REMAINS=ITEMS.register("dream_rabbit_remains",()->new com.mcmagic.omnira.dream.DreamRabbitItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),false));
    public static final DeferredItem<Item> ALICE_DREAM_RABBIT_SIGIL=ITEMS.register("alice_dream_rabbit_sigil",()->new com.mcmagic.omnira.dream.DreamRabbitItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE),true));
    public static final DeferredItem<Item> SPACETIME_ANCHORING_SIGIL=ITEMS.registerItem("spacetime_anchoring_sigil",com.mcmagic.omnira.spacetime.AnchoringSigilItem::new);
    public static final DeferredItem<Item> PHASE_CONCEALMENT_CHARM=ITEMS.registerItem("phase_concealment_charm",com.mcmagic.omnira.space.phase.PhaseConcealmentItem::new);
    public static final DeferredItem<BlockItem> MEMORY_CUBE=ITEMS.register("memory_cube",()->new com.mcmagic.omnira.item.MemoryCubeBlockItem(ModBlocks.MEMORY_CUBE.get(),new Item.Properties()));
    public static final DeferredItem<Item> PEACEFUL_MEMORY=ITEMS.register("peaceful_memory_cube",()->new com.mcmagic.omnira.item.MemoryCubeItem(new Item.Properties(),true));
    public static final DeferredItem<Item> CORRUPTED_MEMORY=ITEMS.register("corrupted_memory_cube",()->new com.mcmagic.omnira.item.MemoryCubeItem(new Item.Properties(),false));
    public static final DeferredItem<Item> AGECOIL_SNAIL_EGG=ITEMS.register("agecoil_snail_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.AGECOIL_SNAIL,0xEBE5CB,0x86BD89,new Item.Properties()));
    public static final DeferredItem<Item> RIFTSTEP_DEER_EGG=ITEMS.register("riftstep_deer_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.RIFTSTEP_DEER,0x70899E,0xD4F6F0,new Item.Properties()));
    public static final DeferredItem<Item> RIFT_MANTIS_EGG=ITEMS.register("rift_mantis_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.RIFT_MANTIS,0x303963,0xBFB4F3,new Item.Properties()));
    public static final DeferredItem<Item> RIFT_MOTH_EGG=ITEMS.register("rift_moth_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.RIFT_MOTH,0xE8E8E0,0x9CCDD2,new Item.Properties()));
    public static final DeferredItem<Item> TIME_THIEF_MOSQUITO_EGG=ITEMS.register("time_thief_mosquito_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.TIME_THIEF_MOSQUITO,0x517D69,0xD6F4AA,new Item.Properties()));
    public static final DeferredItem<Item> TIME_WARP_POINT=ITEMS.registerSimpleItem("time_warp_point",new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> GOLDEN_THRONE=ITEMS.registerSimpleBlockItem(ModBlocks.GOLDEN_THRONE);
    public static final DeferredItem<BlockItem> GOLDEN_TOILET=ITEMS.registerSimpleBlockItem(ModBlocks.GOLDEN_TOILET);
    public static final DeferredItem<BlockItem> PURE_SOLIDIFIED_SPACETIME=ITEMS.registerSimpleBlockItem(ModBlocks.PURE_SOLIDIFIED_SPACETIME);
    public static final DeferredItem<Item> UNSTABLE_SPACETIME_AGGREGATE=ITEMS.registerItem("unstable_spacetime_aggregate",com.mcmagic.omnira.spacetime.UnstableAggregateItem::new,new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BlockItem> ADVANCED_FORGE=ITEMS.register("advanced_assembly_table",()->new com.mcmagic.omnira.forging.AdvancedForgeItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> RESONANCE_CORE=ITEMS.registerSimpleBlockItem(ModBlocks.RESONANCE_CORE);
    public static final DeferredItem<BlockItem> SPACETIME_PORT=ITEMS.registerSimpleBlockItem(ModBlocks.SPACETIME_PORT);
    public static final DeferredItem<Item> RESONANCE_TERMINAL=ITEMS.registerItem("resonance_terminal",com.mcmagic.omnira.item.ResonanceTerminalItem::new);
    public static final DeferredItem<Item> ENHANCED_RESONANCE_TERMINAL=ITEMS.registerItem("enhanced_resonance_terminal",p->new com.mcmagic.omnira.item.ResonanceTerminalItem(p,6));
    public static final DeferredItem<Item> CRUISE_ORB=ITEMS.registerItem("cruise_orb",com.mcmagic.omnira.vehicle.CruiseOrbItem::new,new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> CRYSTAL_BROOM=ITEMS.registerItem("crystal_broom",com.mcmagic.omnira.vehicle.CrystalBroomItem::new);
    public static final DeferredItem<BlockItem> LIQUID_CRYSTAL_BALL=ITEMS.register("liquid_crystal_ball",()->new com.mcmagic.omnira.item.PortableOrbBlockItem(ModBlocks.LIQUID_CRYSTAL_BALL.get(),new Item.Properties()));
    public static final DeferredItem<Item> BASIC_STACKING_UPGRADE=upgrade("basic_stacking_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.STACKING);
    public static final DeferredItem<Item> INFUSED_STACKING_UPGRADE=upgrade("infused_stacking_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.INFUSED_STACKING);
    public static final DeferredItem<Item> SPACETIME_STABILIZATION_UPGRADE=upgrade("spacetime_stabilization_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.STABILIZATION);
    public static final DeferredItem<Item> LAVA_PRODUCTION_UPGRADE=upgrade("lava_production_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.LAVA);
    public static final DeferredItem<Item> INFUSED_INTAKE_UPGRADE=upgrade("infused_intake_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.INFUSED_INTAKE);
    public static final DeferredItem<Item> INTAKE_UPGRADE=upgrade("intake_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.INTAKE);
    public static final DeferredItem<Item> OUTPUT_UPGRADE=upgrade("output_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.OUTPUT);
    public static final DeferredItem<Item> SPEED_UPGRADE=upgrade("speed_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.SPEED);
    public static final DeferredItem<Item> RECIPE_CONTROL_UPGRADE=upgrade("recipe_control_upgrade",com.mcmagic.omnira.item.OrbUpgradeItem.Kind.RECIPE_CONTROL);
    private static DeferredItem<Item> upgrade(String name,com.mcmagic.omnira.item.OrbUpgradeItem.Kind kind) {
        return ITEMS.register(name,()->new com.mcmagic.omnira.item.OrbUpgradeItem(new Item.Properties(),kind));
    }
    public static final DeferredItem<BlockItem> NIGHT_HERON_STATUE=ITEMS.registerSimpleBlockItem(ModBlocks.NIGHT_HERON_STATUE);
    public static final DeferredItem<Item> LIFE_ENDER=ITEMS.registerItem("life_ender",com.mcmagic.omnira.item.LifeEnderItem::new);
    public static final DeferredItem<Item> CRYSTALLIZED_NAIL=ITEMS.register("crystallized_bone_nail",()->new com.mcmagic.omnira.item.RitualSwordItem(new Item.Properties(),com.mcmagic.omnira.item.RitualSwordItem.Kind.NAIL));
    public static final DeferredItem<Item> ARCANE_NEEDLE=ITEMS.register("arcane_needle",()->new com.mcmagic.omnira.item.RitualSwordItem(new Item.Properties(),com.mcmagic.omnira.item.RitualSwordItem.Kind.NEEDLE));
    public static final java.util.List<DeferredItem<Item>> NAIL_UPGRADES=com.mcmagic.omnira.item.RitualSwordUpgrades.register(ITEMS,com.mcmagic.omnira.item.RitualSwordItem.Kind.NAIL);
    public static final java.util.List<DeferredItem<Item>> NEEDLE_UPGRADES=com.mcmagic.omnira.item.RitualSwordUpgrades.register(ITEMS,com.mcmagic.omnira.item.RitualSwordItem.Kind.NEEDLE);
    public static final DeferredItem<BlockItem> ADVANCED_CONDENSATION_TABLE=ITEMS.registerSimpleBlockItem(ModBlocks.ADVANCED_CONDENSATION_TABLE);
    public static final DeferredItem<BlockItem> PURE_VESSEL=ITEMS.registerSimpleBlockItem(ModBlocks.PURE_VESSEL);
    public static final DeferredItem<Item> PARADOX_DUST=ITEMS.register("paradox_dust",()->new com.mcmagic.omnira.paradox.ParadoxDustItem(new Item.Properties()));
    public static final DeferredItem<Item> ARCANE_ARQUEBUS=ITEMS.registerItem("arcane_arquebus",com.mcmagic.omnira.item.ArcaneArquebusItem::new,new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> ANCESTOR_LAUNCHER=ITEMS.registerSimpleItem("ancestor_launcher",new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> KINGS_NEW_CLOTHES=ITEMS.registerSimpleItem("kings_new_clothes",new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> DREAM_MIRROR_SPAWN_EGG=ITEMS.register("dream_mirror_spawn_egg",()->
            new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.DREAM_MIRROR,0x749DCF,0xB498D8,new Item.Properties()));
    public static final DeferredItem<Item> SHADOW_GHOST_SPAWN_EGG = ITEMS.register("shadow_ghost_spawn_egg", () ->
            new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.SHADOW_GHOST,0xBCA4DC,0x685086,new Item.Properties()));
    public static final DeferredItem<Item> LIGHT_SPIRIT_SPAWN_EGG = ITEMS.register("light_spirit_spawn_egg", () ->
            new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntityTypes.LIGHT_SPIRIT, 0xF4E8A6, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<Item> CRYSTAL_PICKAXE=ITEMS.register("crystal_pickaxe",()->new com.mcmagic.omnira.item.CrystalPickaxeItem(new Item.Properties(),false));
    public static final DeferredItem<Item> INFUSED_CRYSTAL_PICKAXE=ITEMS.register("infused_crystal_pickaxe",()->new com.mcmagic.omnira.item.CrystalPickaxeItem(new Item.Properties().rarity(Rarity.UNCOMMON),true));
    public static final DeferredItem<BlockItem> WAYMARK=ITEMS.registerSimpleBlockItem(ModBlocks.WAYMARK);
    public static final DeferredItem<Item> RECALL_CRYSTAL=ITEMS.register("recall_crystal",()->new com.mcmagic.omnira.item.RecallCrystalItem(new Item.Properties(),false));
    public static final DeferredItem<Item> ENHANCED_RECALL_CRYSTAL=ITEMS.register("enhanced_recall_crystal",()->new com.mcmagic.omnira.item.RecallCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON),true));
    public static final DeferredItem<Item> DREAM_CRYSTAL_SHARD=ITEMS.registerSimpleItem("dream_crystal_shard");
    public static final DeferredItem<Item> POCKET_MAGIC_BOTTLE=ITEMS.register("pocket_magic_bottle",()->
            new com.mcmagic.omnira.item.bottle.PocketBottleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> RITUAL_ENERGY_CORE=ITEMS.registerSimpleBlockItem(ModBlocks.RITUAL_ENERGY_CORE);
    public static final DeferredItem<BlockItem> ADVANCED_RITUAL_ENERGY_CORE=ITEMS.registerSimpleBlockItem(ModBlocks.ADVANCED_RITUAL_ENERGY_CORE,new Item.Properties().rarity(Rarity.UNCOMMON));
    // Display-only ritual results; neither item is obtainable or listed in a creative tab.
    public static final DeferredItem<BlockItem> DREAM_PORTAL=ITEMS.registerSimpleBlockItem(ModBlocks.DREAM_PORTAL);
    public static final DeferredItem<Item> SPACETIME_MIRROR=ITEMS.registerSimpleItem("spacetime_mirror",new Item.Properties());
    public static final DeferredItem<BlockItem> CORRIDOR_GATEWAY=ITEMS.registerSimpleBlockItem(ModBlocks.CORRIDOR_GATEWAY);
    public static final DeferredItem<com.mcmagic.omnira.item.GuideBookItem> GUIDE_BOOK=
            ITEMS.registerItem("guide_book",com.mcmagic.omnira.item.GuideBookItem::new,new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> INFUSED_GRIMOIRE=grimoire("infused_grimoire",com.mcmagic.omnira.item.InfusedGrimoireItem.Kind.INFUSED);
    public static final DeferredItem<Item> SANCTIFIED_GRIMOIRE=grimoire("sanctified_grimoire",com.mcmagic.omnira.item.InfusedGrimoireItem.Kind.SANCTIFIED);
    public static final DeferredItem<Item> CORRUPTED_GRIMOIRE=grimoire("corrupted_grimoire",com.mcmagic.omnira.item.InfusedGrimoireItem.Kind.CORRUPTED);
    private static DeferredItem<Item> grimoire(String id,com.mcmagic.omnira.item.InfusedGrimoireItem.Kind kind) {
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.InfusedGrimoireItem(p,kind));
    }
    public static final DeferredItem<BlockItem> CRYSTAL_PEDESTAL=ITEMS.registerSimpleBlockItem(ModBlocks.CRYSTAL_PEDESTAL);
    public static final DeferredItem<BlockItem> CRYSTAL_BALL=ITEMS.register("crystal_ball",()->new com.mcmagic.omnira.item.PortableOrbBlockItem(ModBlocks.CRYSTAL_BALL.get(),new Item.Properties()));
    public static final DeferredItem<BlockItem> PERMANENT_VOID_CRYSTAL=ITEMS.registerSimpleBlockItem(ModBlocks.PERMANENT_VOID_CRYSTAL);
    public static final DeferredItem<BlockItem> MANA_ENGINE=ITEMS.registerSimpleBlockItem(ModBlocks.MANA_ENGINE);
    public static final DeferredItem<BlockItem> CRYSTAL_CASING=ITEMS.registerSimpleBlockItem(ModBlocks.CRYSTAL_CASING);
    public static final DeferredItem<BlockItem> INFUSED_CRYSTAL_CASING=ITEMS.registerSimpleBlockItem(ModBlocks.INFUSED_CRYSTAL_CASING);

    public static final DeferredItem<BlockItem> SIMPLE_CONDENSATION_TABLE=ITEMS.registerSimpleBlockItem(ModBlocks.SIMPLE_CONDENSATION_TABLE);
    public static final DeferredItem<Item> SPIRITUAL_CRYSTAL=ITEMS.registerSimpleItem("spiritual_crystal",new Item.Properties());
    public static final DeferredItem<Item> INFUSED_SPIRITUAL_CRYSTAL=ITEMS.registerSimpleItem("infused_spiritual_crystal",new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> RESONANCE_CRYSTAL=ITEMS.registerSimpleItem("resonance_crystal",new Item.Properties());
    public static final DeferredItem<Item> ARCANE_DUST =
            ITEMS.registerItem("arcane_dust",com.mcmagic.omnira.item.ArcaneDustItem::new,new Item.Properties());

    public static final DeferredItem<com.mcmagic.omnira.item.PortableTableItem> PORTABLE_TABLE =
            ITEMS.register("portable_crystal_processing_table", () -> new com.mcmagic.omnira.item.PortableTableItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> CRYSTAL_PROCESSING_TABLE =
            ITEMS.registerSimpleBlockItem(ModBlocks.CRYSTAL_PROCESSING_TABLE);
    public static final DeferredItem<BlockItem> ANALYSIS_ARTISAN_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.ANALYSIS_ARTISAN_TABLE);

    public static final DeferredItem<Item> SHADOW_MANUSCRIPT = ITEMS.registerSimpleItem("shadow_manuscript");
    public static final DeferredItem<Item> TRAVELER_MANUSCRIPT = ITEMS.registerItem("traveler_manuscript",com.mcmagic.omnira.item.TravelerManuscriptItem::new,new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> PSYKER_TALENT=fate("psyker_talent",com.mcmagic.omnira.item.FateCurioItem.Kind.PSYKER);
    public static final DeferredItem<Item> TIME_THIEF_TALENT=fate("time_thief_talent",com.mcmagic.omnira.item.FateCurioItem.Kind.TIME_THIEF);
    public static final DeferredItem<Item> AMON_GAZE=fate("amon_gaze",com.mcmagic.omnira.item.FateCurioItem.Kind.AMON_GAZE);
    public static final DeferredItem<Item> APEX_PREDATOR=fate("apex_predator",com.mcmagic.omnira.item.FateCurioItem.Kind.APEX_PREDATOR);
    public static final DeferredItem<Item> SPATIAL_OVERLOAD=fate("spatial_overload",com.mcmagic.omnira.item.FateCurioItem.Kind.SPATIAL_OVERLOAD);
    public static final DeferredItem<Item> PLUNDER_SCYTHE=ITEMS.register("plunder_scythe",()->new com.mcmagic.omnira.fate.FatePairItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON),APEX_PREDATOR,SPATIAL_OVERLOAD));
    public static final DeferredItem<Item> TIME_THIEVING_MONOCLE=ITEMS.register("time_thieving_monocle",()->new com.mcmagic.omnira.fate.TimeThievingMonocleItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> ARCANIST_TALENT=fate("arcanist_talent",com.mcmagic.omnira.item.FateCurioItem.Kind.ARCANIST);
    public static final DeferredItem<Item> STORM_CURSE=fate("storm_curse",com.mcmagic.omnira.item.FateCurioItem.Kind.STORM);
    public static final DeferredItem<Item> RAIN_SOAKED_SUITCASE=ITEMS.registerItem("rain_soaked_suitcase",com.mcmagic.omnira.fate.RainSoakedSuitcaseItem::new,new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> KHORNE_BLESSING=fate("khorne_blessing",com.mcmagic.omnira.item.FateCurioItem.Kind.KHORNE);
    public static final DeferredItem<Item> TZEENTCH_BLESSING=fate("tzeentch_blessing",com.mcmagic.omnira.item.FateCurioItem.Kind.TZEENTCH);
    public static final DeferredItem<Item> NURGLE_BLESSING=fate("nurgle_blessing",com.mcmagic.omnira.item.FateCurioItem.Kind.NURGLE);
    public static final DeferredItem<Item> SLAANESH_BLESSING=fate("slaanesh_blessing",com.mcmagic.omnira.item.FateCurioItem.Kind.SLAANESH);
    public static final java.util.List<DeferredItem<Item>> BLESSINGS=java.util.List.of(KHORNE_BLESSING,TZEENTCH_BLESSING,NURGLE_BLESSING,SLAANESH_BLESSING);
    private static DeferredItem<Item> fate(String id,com.mcmagic.omnira.item.FateCurioItem.Kind kind) {
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.FateCurioItem(p,kind));
    }
    public static final DeferredItem<Item> SHADOW_MIST = ITEMS.register("shadow_mist",com.mcmagic.omnira.item.ShadowMistItem::new);
    public static final DeferredItem<Item> SPACETIME_KNOT = ITEMS.registerSimpleItem("spacetime_knot",new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<Item> SPELL_INK =
            ITEMS.registerSimpleItem("spell_ink", new Item.Properties().durability(128));

    public static final DeferredItem<Item> LOW_TIER_MAGIC_CRYSTAL =
            ITEMS.registerItem("low_tier_magic_crystal", LowTierMagicCrystalItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> EARTH_MICROCORE = registerPrimaryMicrocore("earth_microcore");
    public static final DeferredItem<Item> WATER_MICROCORE = registerPrimaryMicrocore("water_microcore");
    public static final DeferredItem<Item> FIRE_MICROCORE = registerPrimaryMicrocore("fire_microcore");
    public static final DeferredItem<Item> AIR_MICROCORE = registerPrimaryMicrocore("air_microcore");

    public static final DeferredItem<Item> LIGHT_MICROCORE = registerMicrocore("light_microcore", Rarity.UNCOMMON);
    public static final DeferredItem<Item> DARK_MICROCORE = registerMicrocore("dark_microcore", Rarity.UNCOMMON);

    public static final DeferredItem<Item> SPACE_MICROCORE = ITEMS.registerItem("space_microcore",com.mcmagic.omnira.item.CompositeMicrocoreItem::new,new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> TIME_MICROCORE = ITEMS.registerItem("time_microcore",com.mcmagic.omnira.item.CompositeMicrocoreItem::new,new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<Item> OMNI_MICROCORE = registerMicrocore("omni_microcore", Rarity.EPIC);
    public static final DeferredItem<Item> WORLD_ROTATION_CRYSTAL=ITEMS.registerItem("world_rotation_crystal",
            com.mcmagic.omnira.item.WorldRotationCrystalItem::new,new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

    public static final DeferredItem<Item> TEST_SPELL_CORE=ITEMS.registerItem("primordial_spell_core",com.mcmagic.omnira.item.SpellCoreItem::new,new Item.Properties());
    public static final DeferredItem<Item> DREAM_SPELL_CORE=ITEMS.registerItem("dream_spell_core",p->new com.mcmagic.omnira.item.SpellCoreItem(p,true),new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> LIGHT_DARK_SPELL_CORE=ITEMS.registerItem("light_dark_spell_core",p->new com.mcmagic.omnira.item.SpellCoreItem(p,com.mcmagic.omnira.item.SpellCoreItem.Kind.LIGHT_DARK),new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> UNBOUND_MANA_CORE=ITEMS.registerItem("unbound_mana_core",p->new com.mcmagic.omnira.item.SpellCoreItem(p,com.mcmagic.omnira.item.SpellCoreItem.Kind.UNBOUND),new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPACETIME_SPELL_CORE=ITEMS.registerItem("spacetime_spell_core",p->new com.mcmagic.omnira.item.SpellCoreItem(p,com.mcmagic.omnira.item.SpellCoreItem.Kind.SPACETIME),new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> SPELL_HEAVY_STRIKE = ITEMS.registerSimpleItem("element_heavy_strike", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_LIFE_SIPHON = ITEMS.registerSimpleItem("element_life_siphon", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_SHATTER = ITEMS.registerSimpleItem("element_shatter", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_ANNIHILATION = ITEMS.registerSimpleItem("element_annihilation", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_SHADOW_EXECUTION = ITEMS.registerSimpleItem("element_shadow_execution", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_FULL_RESTORE = ITEMS.registerSimpleItem("element_full_restore", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_CLEANSE = ITEMS.registerSimpleItem("element_cleanse", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_CRYSTALLIZATION = ITEMS.registerSimpleItem("element_crystallization", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_DISSIPATION = ITEMS.registerSimpleItem("element_dissipation", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_DISSECTION = ITEMS.registerSimpleItem("element_dissection", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_INTACT_HARVEST = ITEMS.registerSimpleItem("element_intact_harvest", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_BANISHMENT = ITEMS.registerSimpleItem("element_banishment", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_BEDROCK_SPELL = ITEMS.registerSimpleItem("element_bedrock_spell", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_ASH_CLOUD = ITEMS.registerSimpleItem("element_ash_cloud", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_CORROSIVE_MIST = ITEMS.registerSimpleItem("element_corrosive_mist", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_MANA_AFFINITY = ITEMS.registerSimpleItem("modifier_mana_affinity", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_OVERLOAD = ITEMS.registerSimpleItem("modifier_overload", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_REPRISE = ITEMS.registerSimpleItem("modifier_reprise", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_ILLUMINATION = ITEMS.registerSimpleItem("modifier_illumination", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_BREAKTHROUGH = ITEMS.registerSimpleItem("modifier_breakthrough", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_BUILDUP = ITEMS.registerSimpleItem("modifier_buildup", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_JUDGMENT = ITEMS.registerSimpleItem("modifier_judgment", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_SOLIDIFICATION = ITEMS.registerSimpleItem("modifier_solidification", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_PRAYER = ITEMS.registerSimpleItem("modifier_prayer", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_DISCERNMENT = ITEMS.registerSimpleItem("modifier_discernment", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPELL_CONVERGENCE = ITEMS.registerSimpleItem("compound_form_convergence", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> SPELL_AEGIS = ITEMS.registerSimpleItem("compound_form_aegis", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> SPELL_SANCTUARY = ITEMS.registerSimpleItem("compound_form_sanctuary", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> SPELL_ETCHING = ITEMS.registerSimpleItem("compound_form_etching", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> ELEMENT_HARM=ITEMS.registerSimpleItem("element_harm",new Item.Properties());
    public static final DeferredItem<Item> ELEMENT_HEALING=ITEMS.registerSimpleItem("element_healing",new Item.Properties());
    public static final DeferredItem<com.mcmagic.omnira.item.FulfillmentStarItem> FULFILLMENT_STAR=ITEMS.registerItem("fulfillment_star",com.mcmagic.omnira.item.FulfillmentStarItem::new,new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> MODIFIER_ENHANCEMENT=ITEMS.registerSimpleItem("modifier_enhancement",new Item.Properties());
    public static final DeferredItem<Item> MODIFIER_DELAY=ITEMS.registerSimpleItem("modifier_delay",new Item.Properties());
    public static final DeferredItem<Item> MODIFIER_INFUSION=ITEMS.registerSimpleItem("modifier_infusion",new Item.Properties());
    public static final DeferredItem<Item> MODIFIER_HOLY=ITEMS.registerSimpleItem("modifier_holy",new Item.Properties());
    public static final DeferredItem<Item> ELEMENT_RELOAD=ITEMS.registerSimpleItem("element_reload",new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> ELEMENT_DARK_MIST=ITEMS.registerSimpleItem("element_dark_mist",new Item.Properties());
    public static final DeferredItem<Item> GRID_FRAME=ITEMS.registerSimpleItem("grid_frame");
    public static final DeferredItem<Item> CRUDE_LIGHT_CORE=ITEMS.registerSimpleItem("crude_light_core");
    public static final DeferredItem<Item> ANALYSIS_CRYSTAL=ITEMS.register("analysis_crystal",com.mcmagic.omnira.item.AnalysisCrystalItem::new);
    public static final DeferredItem<Item> PHILOSOPHERS_STONE=ITEMS.register("crystallized_philosophers_stone",com.mcmagic.omnira.item.CrystallizedPhilosophersStoneItem::new);
    public static final DeferredItem<Item> GRID_PLUGIN_REVERSE=ITEMS.registerSimpleItem("grid_plugin_reverse");
    public static final DeferredItem<Item> GRID_PLUGIN_REPEAT=ITEMS.registerSimpleItem("grid_plugin_repeat");
    public static final DeferredItem<Item> GRID_PLUGIN_RETURN=ITEMS.registerSimpleItem("grid_plugin_return");
    public static final DeferredItem<Item> GRID_PLUGIN_UNORDERED=ITEMS.registerSimpleItem("grid_plugin_unordered");
    public static final DeferredItem<Item> BASIC_CRYSTAL_GRID=grid("basic_crystal_grid",3,50,0,0,0,0);
    public static final DeferredItem<Item> ELEMENTAL_CRYSTAL_GRID=grid("elemental_crystal_grid",5,100,.1,10,.05,0);
    public static final DeferredItem<Item> ARCANE_CRYSTAL_GRID=grid("arcane_crystal_grid",8,300,.2,10,.1,.1);
    public static final DeferredItem<Item> OMNI_CRYSTAL_GRID=grid("omni_crystal_grid",12,500,.5,10,.2,.1);
    private static DeferredItem<com.mcmagic.omnira.item.BattleStaffItem> battleStaff(String id,int damage,float speed,double power,int ticks,int runes,int enhancements){
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.BattleStaffItem(p,damage,speed,power,ticks,runes,enhancements));
    }
    public static final DeferredItem<com.mcmagic.omnira.item.BattleStaffItem> BASIC_BATTLE_STAFF=battleStaff("basic_battle_staff",6,1.5F,.20,40,1,1);
    public static final DeferredItem<com.mcmagic.omnira.item.BattleStaffItem> CRYSTALLIZED_BATTLE_STAFF=battleStaff("crystallized_battle_staff",4,1.5F,.30,30,1,2);
    public static final DeferredItem<com.mcmagic.omnira.item.BattleStaffItem> SHARPENED_BATTLE_STAFF=battleStaff("sharpened_battle_staff",10,2F,.10,40,2,1);
    public static final DeferredItem<Item> DREAM_SHAPING_STAFF=ITEMS.registerItem("dream_shaping_staff",com.mcmagic.omnira.item.DreamShapingStaffItem::new,new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MODULAR_STAFF=ITEMS.registerItem("modular_staff",com.mcmagic.omnira.item.StaffItem::new,new Item.Properties());
    private static DeferredItem<Item> grid(String id,int capacity,double mana,double regen,double reduction,double power,double cooldownReduction) {
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.CrystalGridItem(p,capacity,mana,regen,reduction,power,cooldownReduction),new Item.Properties());
    }

    public static final DeferredItem<BlockItem> ARCANE_ASSEMBLY_TABLE=ITEMS.registerSimpleBlockItem(ModBlocks.ARCANE_ASSEMBLY_TABLE);
    public static final DeferredItem<Item> WOODEN_STAFF_SHAFT=staffPart("wooden_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,0,0,0,0);
    public static final DeferredItem<Item> SHADOW_STAFF_SHAFT=staffPart("shadow_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,.1,0,0,0,2);
    public static final DeferredItem<Item> TIME_STAFF_SHAFT=ITEMS.registerItem("time_staff_shaft",p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
            com.mcmagic.omnira.item.staff.StaffPart.component("time_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,.1,0,0,0).withSlots(2,0).withRegeneration(.2)),new Item.Properties());
    public static final DeferredItem<Item> BLAZE_STAFF_SHAFT=staffPart("blaze_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,.1,0,0,0);
    public static final DeferredItem<Item> IRON_REINFORCEMENT=staffPart("iron_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,0,0,0,0);
    public static final DeferredItem<Item> DIAMOND_REINFORCEMENT=staffPart("diamond_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,0,5,0,0);
    public static final DeferredItem<Item> NETHERITE_REINFORCEMENT=staffPart("netherite_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,0,10,0,0);
    public static final DeferredItem<Item> LIGHT_CORE_REINFORCEMENT=staffPart("light_core_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,.1,5,0,0);
    public static final DeferredItem<Item> SPIRITUAL_CRYSTAL_TIP=staffPart("spiritual_crystal_tip",com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,0,0,1,60);
    public static final DeferredItem<Item> INFUSED_CRYSTAL_TIP=staffPart("infused_crystal_tip",com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,0,0,1,60,2);
    public static final DeferredItem<Item> SPACETIME_AGGREGATE_TIP=ITEMS.registerItem("spacetime_aggregate_tip",p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
            new com.mcmagic.omnira.item.staff.StaffPart(com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,.2,0,1,40,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/spacetime_aggregate_tip"),1,0,1,
                    com.mcmagic.omnira.item.staff.StaffPart.SlotKind.ENHANCEMENT,0,.1,0,0,true)),new Item.Properties());
    public static final DeferredItem<Item> MULTI_ARCANE_TIP=staffPart("multi_arcane_tip",com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,0,0,2,60,2);
    public static final DeferredItem<Item> ELEMENTAL_FUSION_TIP=staffPart("elemental_fusion_tip",com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,0,0,1,20,2);
    public static final DeferredItem<Item> STORM_TIP=bossTip("storm_tip",.1,40,1,.5,.1,0,true);
    public static final DeferredItem<Item> ABYSS_TIP=bossTip("abyss_tip",.5,20,2,0,0,0,false);
    private static DeferredItem<Item> bossTip(String id,double power,int cooldown,int runes,double speed,double reduction,double range,boolean independent){
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
                new com.mcmagic.omnira.item.staff.StaffPart(com.mcmagic.omnira.item.staff.StaffPart.Role.TIP,power,0,1,cooldown,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/"+id),1,0,runes,
                        com.mcmagic.omnira.item.staff.StaffPart.SlotKind.ENHANCEMENT,speed,reduction,range,0,independent)),new Item.Properties());
    }
    public static final DeferredItem<Item> MONSTROUS_STAFF_SHAFT=staffPart("monstrous_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,.2,0,0,0,2);
    public static final DeferredItem<Item> REMNANT_STAFF_SHAFT=ITEMS.registerItem("remnant_staff_shaft",p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
            com.mcmagic.omnira.item.staff.StaffPart.component("remnant_staff_shaft",com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT,0,10,0,0).withSlots(2,0).withRegeneration(.3)),new Item.Properties());
    public static final DeferredItem<Item> IGNITIUM_REINFORCEMENT=staffPart("ignitium_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,.3,5,0,0);
    public static final DeferredItem<Item> WITHERITE_REINFORCEMENT=ITEMS.registerItem("witherite_reinforcement",p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
            new com.mcmagic.omnira.item.staff.StaffPart(com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,.1,10,0,0,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/witherite_reinforcement"),1,0,0,com.mcmagic.omnira.item.staff.StaffPart.SlotKind.ENHANCEMENT,0,.1)),new Item.Properties());
    public static final DeferredItem<Item> CURSIUM_REINFORCEMENT=staffPart("cursium_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,.15,0,0,0);
    public static final DeferredItem<Item> GUARD_REINFORCEMENT=staffPart("guard_reinforcement",com.mcmagic.omnira.item.staff.StaffPart.Role.REINFORCEMENT,0,10,0,0);
    public static final DeferredItem<Item> SWIFTNESS_RUNE=ITEMS.registerItem("swiftness_rune",p ->
            new com.mcmagic.omnira.item.staff.StaffPartItem(p,new com.mcmagic.omnira.item.staff.StaffPart(
                    com.mcmagic.omnira.item.staff.StaffPart.Role.UPGRADE,0,0,0,0,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/swiftness_rune"),
                    1,0,0,com.mcmagic.omnira.item.staff.StaffPart.SlotKind.RUNE,.5,.2)),new Item.Properties());
    public static final DeferredItem<Item> WIDE_AREA_RUNE=ITEMS.registerItem("wide_area_rune",p ->
            new com.mcmagic.omnira.item.staff.StaffPartItem(p,new com.mcmagic.omnira.item.staff.StaffPart(
                    com.mcmagic.omnira.item.staff.StaffPart.Role.UPGRADE,0,0,0,0,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/wide_area_rune"),
                    1,0,0,com.mcmagic.omnira.item.staff.StaffPart.SlotKind.RUNE,0,0,.5)),new Item.Properties());
    public static final DeferredItem<Item> AMPLIFICATION_RUNE=ITEMS.registerItem("amplification_rune",p ->
            new com.mcmagic.omnira.item.staff.StaffPartItem(p,new com.mcmagic.omnira.item.staff.StaffPart(
                    com.mcmagic.omnira.item.staff.StaffPart.Role.UPGRADE,.5,0,0,0,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("omnira","item/staff_parts/amplification_rune"),
                    1,0,0,com.mcmagic.omnira.item.staff.StaffPart.SlotKind.RUNE)),new Item.Properties());
    private static DeferredItem<Item> staffPart(String id,com.mcmagic.omnira.item.staff.StaffPart.Role role,double power,double reduction,int shots,int cooldown) {
        return staffPart(id,role,power,reduction,shots,cooldown,1);
    }
    private static DeferredItem<Item> staffPart(String id,com.mcmagic.omnira.item.staff.StaffPart.Role role,double power,double reduction,int shots,int cooldown,int slots) {
        return ITEMS.registerItem(id,p->new com.mcmagic.omnira.item.staff.StaffPartItem(p,
                com.mcmagic.omnira.item.staff.StaffPart.component(id,role,power,reduction,shots,cooldown)
                        .withSlots(role==com.mcmagic.omnira.item.staff.StaffPart.Role.SHAFT?slots:0,
                                role==com.mcmagic.omnira.item.staff.StaffPart.Role.TIP?slots:0)),new Item.Properties());
    }

    public static final DeferredItem<Item> ELEMENT_DISSOCIATION=ITEMS.registerSimpleItem("element_dissociation",new Item.Properties());
    public static final DeferredItem<Item> ELEMENT_CONSTRUCTION=ITEMS.registerSimpleItem("element_construction",new Item.Properties());
    public static final DeferredItem<Item> MILK_SUSPENSION=ITEMS.registerSimpleItem("milk_suspension",new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> VOID_CRYSTAL=ITEMS.register("void_crystal",()->new BlockItem(ModBlocks.PERMANENT_VOID_CRYSTAL.get(),new Item.Properties()));
    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    private static DeferredItem<Item> registerMicrocore(String name, Rarity rarity) {
        return ITEMS.registerSimpleItem(name, new Item.Properties().rarity(rarity));
    }

    private static DeferredItem<Item> registerPrimaryMicrocore(String name) {
        return ITEMS.registerItem(name, PrimaryMicrocoreItem::new, new Item.Properties());
    }
}
