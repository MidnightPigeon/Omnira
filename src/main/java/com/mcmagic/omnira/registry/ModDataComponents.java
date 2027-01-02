package com.mcmagic.omnira.registry;

import com.mcmagic.omnira.Omnira;
import com.mcmagic.omnira.spell.SpellPattern;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Omnira.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> STAFF_CAST_AT=DATA_COMPONENTS.registerComponentType("staff_cast_at",b->b.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> WHEEL_SPIN_START=DATA_COMPONENTS.registerComponentType("wheel_spin_start",b->b.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<net.minecraft.world.item.component.ItemContainerContents>> BATTLE_STAFF_UPGRADES=
            DATA_COMPONENTS.registerComponentType("battle_staff_upgrades",b->b.persistent(net.minecraft.world.item.component.ItemContainerContents.CODEC).networkSynchronized(net.minecraft.world.item.component.ItemContainerContents.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<net.minecraft.world.item.component.ItemContainerContents>> WHEEL_RUNE=
            DATA_COMPONENTS.registerComponentType("wheel_rune",b->b.persistent(net.minecraft.world.item.component.ItemContainerContents.CODEC).networkSynchronized(net.minecraft.world.item.component.ItemContainerContents.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Double>> WHEEL_PHASE=DATA_COMPONENTS.registerComponentType("wheel_phase",b->b.persistent(com.mojang.serialization.Codec.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> WHEEL_STEP=DATA_COMPONENTS.registerComponentType("wheel_step",b->b.persistent(com.mojang.serialization.Codec.intRange(0,15)));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> WHEEL_CAST_AT=DATA_COMPONENTS.registerComponentType("wheel_cast_at",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<java.util.UUID>> ARCANIST_CARRIER=
            DATA_COMPONENTS.registerComponentType("arcanist_carrier",b->b.persistent(net.minecraft.core.UUIDUtil.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> SUITCASE_OPEN_UNTIL=
            DATA_COMPONENTS.registerComponentType("suitcase_open_until",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> AGGREGATE_TICKS=
            DATA_COMPONENTS.registerComponentType("aggregate_ticks",b->b.persistent(com.mojang.serialization.Codec.intRange(0,9)));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> AGGREGATE_REPAIRED_AT=
            DATA_COMPONENTS.registerComponentType("aggregate_repaired_at",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> SPELL_COOLDOWN_DURATION=
            DATA_COMPONENTS.registerComponentType("spell_cooldown_duration",b->b.persistent(com.mojang.serialization.Codec.intRange(1,72000)));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<java.util.UUID>> SPELL_COOLDOWN_ID=
            DATA_COMPONENTS.registerComponentType("spell_cooldown_id",b->b.persistent(net.minecraft.core.UUIDUtil.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> SPELL_READY_AT=
            DATA_COMPONENTS.registerComponentType("spell_ready_at",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Boolean>> ANCESTOR_LAUNCHER=
            DATA_COMPONENTS.registerComponentType("ancestor_launcher",b->b.persistent(com.mojang.serialization.Codec.BOOL));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<com.mcmagic.omnira.item.ArquebusPlugin>> ARQUEBUS_PLUGIN=
            DATA_COMPONENTS.registerComponentType("arquebus_plugin",b->b.persistent(com.mcmagic.omnira.item.ArquebusPlugin.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<com.mcmagic.omnira.item.staff.StaffPart>> STAFF_PART=
            DATA_COMPONENTS.registerComponentType("staff_part",b->b.persistent(com.mcmagic.omnira.item.staff.StaffPart.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<com.mcmagic.omnira.item.staff.StaffAssembly>> STAFF_ASSEMBLY=
            DATA_COMPONENTS.registerComponentType("staff_assembly",b->b.persistent(com.mcmagic.omnira.item.staff.StaffAssembly.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<java.util.UUID>> BOTTLE_CAPTURE=
            DATA_COMPONENTS.registerComponentType("bottle_capture",b->b.persistent(net.minecraft.core.UUIDUtil.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpellPattern>> SPELL_PATTERN =
            DATA_COMPONENTS.registerComponentType("spell_pattern", builder -> builder
                    .persistent(SpellPattern.CODEC)
                    .cacheEncoding());

    public static final DeferredHolder<DataComponentType<?>,DataComponentType<com.mcmagic.omnira.spell.SpellPayload>> SPELL_PAYLOAD =
            DATA_COMPONENTS.registerComponentType("spell_payload",b->b.persistent(com.mcmagic.omnira.spell.SpellPayload.CODEC).cacheEncoding());
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<com.mcmagic.omnira.item.GridLogic>> GRID_PLUGIN =
            DATA_COMPONENTS.registerComponentType("grid_plugin",b->b.persistent(com.mcmagic.omnira.item.GridLogic.CODEC));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Boolean>> GRID_RETURNING =
            DATA_COMPONENTS.registerComponentType("grid_returning",b->b.persistent(com.mojang.serialization.Codec.BOOL));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> GRID_ROUND =
            DATA_COMPONENTS.registerComponentType("grid_round",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Long>> GRID_USED_ROUND =
            DATA_COMPONENTS.registerComponentType("grid_used_round",b->b.persistent(com.mojang.serialization.Codec.LONG));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> GRID_CAST_NUMBER =
            DATA_COMPONENTS.registerComponentType("grid_cast_number",b->b.persistent(com.mojang.serialization.Codec.INT));
    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> GRID_CURSOR =
            DATA_COMPONENTS.registerComponentType("grid_cursor",b->b.persistent(com.mojang.serialization.Codec.intRange(0,11)));

    public static final DeferredHolder<DataComponentType<?>,DataComponentType<Integer>> PORTABLE_WORK =
            DATA_COMPONENTS.registerComponentType("portable_work", b -> b.persistent(com.mojang.serialization.Codec.intRange(1,60)));

    private ModDataComponents() {
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
