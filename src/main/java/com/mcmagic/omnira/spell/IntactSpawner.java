package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.item.bottle.BottleStorage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.bus.api.*;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Vanilla restricts spawner NBT placement to operators. Restore only server-captured data. */
@net.neoforged.fml.common.EventBusSubscriber(modid="omnira")
public final class IntactSpawner {
    private static final String KEY="OmniraIntactSpawner";
    static void capture(ServerLevel level,SpawnerBlockEntity source,ItemStack item){
        source.saveToItem(item,level.registryAccess());
        var record=new CompoundTag();
        record.put(KEY,source.saveWithFullMetadata(level.registryAccess()));
        var id=BottleStorage.get(level).put(record);
        CustomData.update(DataComponents.CUSTOM_DATA,item,tag->tag.putUUID(KEY,id));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent event){
        if(!event.getPlacedBlock().is(Blocks.SPAWNER)||!(event.getLevel() instanceof ServerLevel level)
                ||!(event.getEntity() instanceof Player player)
                ||!(level.getBlockEntity(event.getPos()) instanceof SpawnerBlockEntity spawner))return;
        var tag=spawner.components().getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        if(!tag.hasUUID(KEY))return;
        var id=tag.getUUID(KEY);
        var store=BottleStorage.get(level);
        var record=store.get(id);
        if(record==null||!record.contains(KEY))return;
        spawner.loadWithComponents(record.getCompound(KEY),level.registryAccess());
        spawner.setChanged();
        level.sendBlockUpdated(event.getPos(),spawner.getBlockState(),spawner.getBlockState(),3);
        store.remove(id);
    }
}
