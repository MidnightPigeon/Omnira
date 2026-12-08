package com.mcmagic.omnira.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;

public final class EngineGridData {
    private static final Codec<Double> MULTIPLIER = Codec.doubleRange(1, Double.MAX_VALUE);
    public static final DataMapType<Item, Double> OUTPUT = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath("omnira", "engine_grid_multiplier"), Registries.ITEM, MULTIPLIER)
            .synced(MULTIPLIER, true).build();

    private static int revision;

    public static void onReload(DataMapsUpdatedEvent event) {
        if (event.getRegistryKey() == Registries.ITEM && event.getCause() == DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD)
            revision++;
    }

    public static int revision() { return revision; }

    private EngineGridData() {}
}
