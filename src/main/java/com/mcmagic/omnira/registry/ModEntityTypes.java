package com.mcmagic.omnira.registry;

import com.mcmagic.omnira.Omnira;
import com.mcmagic.omnira.spell.entity.SpellEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Omnira.MOD_ID);
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.spacetime.AgecoilSnail>> AGECOIL_SNAIL=ENTITY_TYPES.register("agecoil_snail",()->EntityType.Builder.of(com.mcmagic.omnira.entity.spacetime.AgecoilSnail::new,MobCategory.CREATURE).sized(.8F,.7F).clientTrackingRange(10).updateInterval(2).build("omnira:agecoil_snail"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.spell.CondensedCrystal>> CONDENSED_CRYSTAL=ENTITY_TYPES.register("condensed_crystal",()->EntityType.Builder.of(com.mcmagic.omnira.spell.CondensedCrystal::new,MobCategory.MISC).sized(.45F,.45F).clientTrackingRange(6).noSummon().build("omnira:condensed_crystal"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.spell.Aegis>> AEGIS=ENTITY_TYPES.register("aegis",()->EntityType.Builder.of(com.mcmagic.omnira.spell.Aegis::new,MobCategory.MISC).sized(2.2F,2.2F).clientTrackingRange(8).updateInterval(1).noSummon().build("omnira:aegis"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.spacetime.RiftstepDeer>> RIFTSTEP_DEER=ENTITY_TYPES.register("riftstep_deer",()->EntityType.Builder.of(com.mcmagic.omnira.entity.spacetime.RiftstepDeer::new,MobCategory.CREATURE).sized(.85F,1.7F).clientTrackingRange(10).updateInterval(2).build("omnira:riftstep_deer"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.spacetime.RiftMantis>> RIFT_MANTIS=ENTITY_TYPES.register("rift_mantis",()->EntityType.Builder.of(com.mcmagic.omnira.entity.spacetime.RiftMantis::new,MobCategory.MONSTER).sized(1F,1.95F).clientTrackingRange(10).updateInterval(2).build("omnira:rift_mantis"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.spacetime.RiftMoth>> RIFT_MOTH=ENTITY_TYPES.register("rift_moth",()->EntityType.Builder.of(com.mcmagic.omnira.entity.spacetime.RiftMoth::new,MobCategory.CREATURE).sized(.5F,.45F).clientTrackingRange(10).updateInterval(2).build("omnira:rift_moth"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.weaver.WeaverBolt>> WEAVER_BOLT=
            ENTITY_TYPES.register("weaver_bolt",()->EntityType.Builder.<com.mcmagic.omnira.weaver.WeaverBolt>of(com.mcmagic.omnira.weaver.WeaverBolt::new,MobCategory.MISC)
                    .sized(.3F,.3F).clientTrackingRange(8).updateInterval(1).noSummon().build("omnira:weaver_bolt"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.WeaverSpirit>> WEAVER_SPIRIT=
            ENTITY_TYPES.register("weaver_spirit",()->EntityType.Builder.of(com.mcmagic.omnira.entity.WeaverSpirit::new,MobCategory.MONSTER)
                    .sized(3,3).eyeHeight(1.5F).clientTrackingRange(12).updateInterval(3).fireImmune().build("omnira:weaver_spirit"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.throne.GoldenThroneSeat>> GOLDEN_THRONE_SEAT=
            ENTITY_TYPES.register("golden_throne_seat",()->EntityType.Builder.<com.mcmagic.omnira.throne.GoldenThroneSeat>of(
                    com.mcmagic.omnira.throne.GoldenThroneSeat::new,MobCategory.MISC).sized(.1F,.1F)
                    .noSave().noSummon().clientTrackingRange(6).build("omnira:golden_throne_seat"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.spacetime.TemporalAmber>> TEMPORAL_AMBER=
            ENTITY_TYPES.register("temporal_amber",()->EntityType.Builder.<com.mcmagic.omnira.spacetime.TemporalAmber>of(
                    com.mcmagic.omnira.spacetime.TemporalAmber::new,MobCategory.MISC).sized(.75F,1).clientTrackingRange(8).fireImmune().build("omnira:temporal_amber"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.item.ThrownUnorderedCluster>> THROWN_UNORDERED_CLUSTER =
            ENTITY_TYPES.register("thrown_unordered_cluster", () -> EntityType.Builder.<com.mcmagic.omnira.item.ThrownUnorderedCluster>of(
                    com.mcmagic.omnira.item.ThrownUnorderedCluster::new, MobCategory.MISC).sized(.25F,.25F)
                    .clientTrackingRange(8).updateInterval(1).build("omnira:thrown_unordered_cluster"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.spacetime.ThrownAggregate>> UNSTABLE_AGGREGATE=
            ENTITY_TYPES.register("unstable_aggregate",()->EntityType.Builder.<com.mcmagic.omnira.spacetime.ThrownAggregate>of(
                    com.mcmagic.omnira.spacetime.ThrownAggregate::new,MobCategory.MISC).sized(.3F,.3F).clientTrackingRange(8).updateInterval(1).fireImmune().build("omnira:unstable_aggregate"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.vehicle.CrystalBroomEntity>> CRYSTAL_BROOM=
            ENTITY_TYPES.register("crystal_broom",()->EntityType.Builder.<com.mcmagic.omnira.vehicle.CrystalBroomEntity>of(
                    com.mcmagic.omnira.vehicle.CrystalBroomEntity::new,MobCategory.MISC).sized(1.5F,.4F).clientTrackingRange(10).updateInterval(1).build("omnira:crystal_broom"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.vehicle.CruiseOrbEntity>> CRUISE_ORB=
            ENTITY_TYPES.register("cruise_orb",()->EntityType.Builder.<com.mcmagic.omnira.vehicle.CruiseOrbEntity>of(
                    com.mcmagic.omnira.vehicle.CruiseOrbEntity::new,MobCategory.MISC).sized(3,3).clientTrackingRange(10).updateInterval(1).build("omnira:cruise_orb"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.DreamMirror>> DREAM_MIRROR=
            ENTITY_TYPES.register("dream_mirror",()->EntityType.Builder.<com.mcmagic.omnira.entity.DreamMirror>of(
                    com.mcmagic.omnira.entity.DreamMirror::new,MobCategory.CREATURE).sized(1,1.8F).eyeHeight(.9F)
                    .clientTrackingRange(8).build("omnira:dream_mirror"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.ShadowMist>> SHADOW_MIST =
            ENTITY_TYPES.register("shadow_mist",()->EntityType.Builder.<com.mcmagic.omnira.entity.ShadowMist>of(
                    com.mcmagic.omnira.entity.ShadowMist::new,MobCategory.MISC).sized(1,.65F).clientTrackingRange(8)
                    .updateInterval(5).fireImmune().build("omnira:shadow_mist"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.mcmagic.omnira.entity.LightSpirit>> LIGHT_SPIRIT =
            ENTITY_TYPES.register("light_spirit", () -> EntityType.Builder.<com.mcmagic.omnira.entity.LightSpirit>of(
                    com.mcmagic.omnira.entity.LightSpirit::new, MobCategory.CREATURE)
                    .sized(.65F, .65F).eyeHeight(.4F).clientTrackingRange(8).build("omnira:light_spirit"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.mcmagic.omnira.entity.ShadowGhost>> SHADOW_GHOST =
            ENTITY_TYPES.register("shadow_ghost", () -> EntityType.Builder.<com.mcmagic.omnira.entity.ShadowGhost>of(
                    com.mcmagic.omnira.entity.ShadowGhost::new, MobCategory.MONSTER)
                    .sized(.6F, 1.6F).eyeHeight(1.35F).clientTrackingRange(8).build("omnira:shadow_ghost"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.item.bottle.ThrownPocketBottle>> POCKET_BOTTLE=
            ENTITY_TYPES.register("pocket_bottle",()->EntityType.Builder.<com.mcmagic.omnira.item.bottle.ThrownPocketBottle>of(
                    com.mcmagic.omnira.item.bottle.ThrownPocketBottle::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(8).updateInterval(1).build("omnira:pocket_bottle"));

    public static final DeferredHolder<EntityType<?>, EntityType<SpellEntity>> SPELL = ENTITY_TYPES.register("spell_shape",
            () -> EntityType.Builder.<SpellEntity>of(SpellEntity::new, MobCategory.MISC)
                    .sized(.36F, .36F).clientTrackingRange(8).updateInterval(1)
                    .noSave().noSummon().fireImmune().build("omnira:spell_shape"));

    private ModEntityTypes() {
    }
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.ancient.ArchaeopteryxSpirit>> ARCHAEOPTERYX_SPIRIT=
            ENTITY_TYPES.register("archaeopteryx_spirit",()->EntityType.Builder.of(com.mcmagic.omnira.ancient.ArchaeopteryxSpirit::new,MobCategory.CREATURE)
                    .sized(.65F,.7F).clientTrackingRange(8).updateInterval(1).noSummon().build("omnira:archaeopteryx_spirit"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.ancient.Velociraptor>> VELOCIRAPTOR=
            ENTITY_TYPES.register("velociraptor",()->EntityType.Builder.of(com.mcmagic.omnira.ancient.Velociraptor::new,MobCategory.CREATURE)
                    .sized(.85F,1.2F).passengerAttachments(1.05F).clientTrackingRange(8).updateInterval(1).noSummon().build("omnira:velociraptor"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.item.FlyingNeedle>> FLYING_NEEDLE=
            ENTITY_TYPES.register("flying_needle",()->EntityType.Builder.<com.mcmagic.omnira.item.FlyingNeedle>of(com.mcmagic.omnira.item.FlyingNeedle::new,MobCategory.MISC)
                    .sized(.2F,.2F).clientTrackingRange(8).updateInterval(1).noSave().noSummon().build("omnira:flying_needle"));

    public static final DeferredHolder<EntityType<?>,EntityType<com.mcmagic.omnira.entity.TimeThiefMosquito>> TIME_THIEF_MOSQUITO=
            ENTITY_TYPES.register("time_thief_mosquito",()->EntityType.Builder.of(com.mcmagic.omnira.entity.TimeThiefMosquito::new,MobCategory.MONSTER)
                    .sized(.65F,.55F).clientTrackingRange(8).updateInterval(2).build("omnira:time_thief_mosquito"));

    public static void register(IEventBus eventBus) {
        eventBus.addListener(com.mcmagic.omnira.entity.spacetime.SpacetimeFaunaSpawning::registerPlacements);
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->event.put(AGECOIL_SNAIL.get(),com.mcmagic.omnira.entity.spacetime.AgecoilSnail.attributes().build()));
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->event.put(RIFTSTEP_DEER.get(),com.mcmagic.omnira.entity.spacetime.RiftstepDeer.attributes().build()));
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->event.put(RIFT_MANTIS.get(),com.mcmagic.omnira.entity.spacetime.RiftMantis.attributes().build()));
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->event.put(RIFT_MOTH.get(),com.mcmagic.omnira.entity.spacetime.RiftMoth.attributes().build()));

        ENTITY_TYPES.register(eventBus);
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->event.put(TIME_THIEF_MOSQUITO.get(),com.mcmagic.omnira.entity.TimeThiefMosquito.attributes().build()));
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)-> {
            event.put(WEAVER_SPIRIT.get(),com.mcmagic.omnira.entity.WeaverSpirit.attributes().build());
            event.put(ARCHAEOPTERYX_SPIRIT.get(),com.mcmagic.omnira.ancient.ArchaeopteryxSpirit.attributes().build());
            event.put(VELOCIRAPTOR.get(),com.mcmagic.omnira.ancient.Velociraptor.attributes().build());
        });
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->
                event.put(DREAM_MIRROR.get(),com.mcmagic.omnira.entity.DreamMirror.attributes().build()));
        eventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event)->
                event.register(DREAM_MIRROR.get(),net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        com.mcmagic.omnira.entity.DreamMirror::canSpawn,
                        net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        eventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) ->
                { event.put(LIGHT_SPIRIT.get(), net.minecraft.world.entity.animal.allay.Allay.createAttributes()
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,8).build());
                  event.put(SHADOW_GHOST.get(),com.mcmagic.omnira.entity.ShadowGhost.attributes().build()); });
        eventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) ->
                event.register(SHADOW_GHOST.get(), net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        com.mcmagic.omnira.entity.ShadowGhost::canSpawn,
                        net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        eventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) ->
                event.register(LIGHT_SPIRIT.get(), net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        com.mcmagic.omnira.entity.LightSpirit::canSpawn,
                        net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }
}
