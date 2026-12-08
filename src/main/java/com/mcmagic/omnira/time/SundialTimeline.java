package com.mcmagic.omnira.time;

import java.util.HashSet;
import java.util.Comparator;
import java.util.List;
import com.mcmagic.omnira.item.MemoryCubeBlockItem;
import com.mcmagic.omnira.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Only explicitly curated, equal-unit item groups can cross timelines. */
public final class SundialTimeline {
    private static final TagKey<Item> INGOTS=TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("c","ingots"));

    public static List<ItemStack> choices(ItemStack input){
        if(input.isEmpty())return List.of();
        if(input.is(ModItems.MEMORY_CUBE.get())){
            var plain=new ItemStack(ModItems.MEMORY_CUBE.get());
            var peaceful=MemoryCubeBlockItem.withState(plain.copy(),true);
            var corrupted=MemoryCubeBlockItem.withState(plain.copy(),false);
            if(ItemStack.isSameItemSameComponents(input,plain)||ItemStack.isSameItemSameComponents(input,corrupted))
                return List.of(peaceful);
            if(ItemStack.isSameItemSameComponents(input,peaceful))return List.of(corrupted);
            return List.of();
        }
        if(!ItemStack.isSameItemSameComponents(input,new ItemStack(input.getItem())))return List.of();
        var candidates=new HashSet<Item>();
        input.getTags().filter(SundialTimeline::isTimelineGroup).forEach(tag ->
                BuiltInRegistries.ITEM.getTag(tag).ifPresent(group ->
                        group.forEach(holder -> candidates.add(holder.value()))));
        candidates.remove(input.getItem());
        return candidates.stream().sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey,
                Comparator.comparing(ResourceLocation::toString))).map(ItemStack::new).toList();
    }

    private static boolean isTimelineGroup(TagKey<Item> tag){
        var id=tag.location();
        return tag.equals(INGOTS) || id.getNamespace().equals("omnira") && id.getPath().startsWith("timeline/");
    }
    private SundialTimeline(){}
}
