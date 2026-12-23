package com.mcmagic.omnira.registry;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mcmagic.omnira.Omnira;
import com.mcmagic.omnira.item.staff.StaffAssembly;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** Explicit functional groups keep progression and material families together. */
public final class ModCreativeModeTabs {
    public enum Category { SPELLS, COMPONENTS, RESEARCH, STORAGE, BUILDING, MISC }
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,Omnira.MOD_ID);
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> MAGIC_MOD_TAB=tab("omnira",Category.SPELLS,null,()->StaffAssembly.basic().create());
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> COMPONENTS_TAB=tab("spell_components",Category.COMPONENTS,MAGIC_MOD_TAB.getKey(),()->ModItems.SHARP_BREATH.get().getDefaultInstance());
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> RESEARCH_TAB=tab("research",Category.RESEARCH,COMPONENTS_TAB.getKey(),()->ModItems.ANALYSIS_ARTISAN_TABLE.get().getDefaultInstance());
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> STORAGE_TAB=tab("storage",Category.STORAGE,RESEARCH_TAB.getKey(),()->ModItems.CRYSTAL_BALL.get().getDefaultInstance());
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> BUILDING_TAB=tab("building",Category.BUILDING,STORAGE_TAB.getKey(),()->DreamContent.CRYSTAL_COLUMN.get().asItem().getDefaultInstance());
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> MISC_TAB=tab("misc",Category.MISC,BUILDING_TAB.getKey(),()->ModItems.RESONANCE_CRYSTAL.get().getDefaultInstance());
    private static DeferredHolder<CreativeModeTab,CreativeModeTab> tab(String id,Category category,ResourceKey<CreativeModeTab> before,java.util.function.Supplier<ItemStack> icon){
        return CREATIVE_MODE_TABS.register(id,()->{
            var builder=CreativeModeTab.builder().title(Component.translatable("itemGroup.omnira."+category.name().toLowerCase(Locale.ROOT)))
                    .icon(icon).displayItems((parameters,output)->contents(category).forEach(output::accept));
            if(before!=null)builder.withTabsBefore(before);
            return builder.build();
        });
    }
    public static List<CreativeModeTab> groupTabs(List<CreativeModeTab> sorted){
        var own=List.of(MAGIC_MOD_TAB.get(),COMPONENTS_TAB.get(),RESEARCH_TAB.get(),STORAGE_TAB.get(),BUILDING_TAB.get(),MISC_TAB.get());
        var result=new ArrayList<CreativeModeTab>();
        boolean inserted=false;
        for(var tab:sorted){
            if(own.contains(tab)){
                if(!inserted){own.stream().filter(sorted::contains).forEach(result::add);inserted=true;}
            }else result.add(tab);
        }
        return List.copyOf(result);
    }
    private static final JsonObject CATALOG=readCatalog();
    private static JsonObject readCatalog(){
        try(var in=new InputStreamReader(Objects.requireNonNull(ModCreativeModeTabs.class.getResourceAsStream("/omnira-creative-catalog.json")),StandardCharsets.UTF_8)){
            return new Gson().fromJson(in,JsonObject.class);
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot read creative catalog",ex);}
    }
    private static final Map<String,String> REQUIREMENTS=requirements();
    private static Map<String,String> requirements(){
        var map=new HashMap<String,String>();
        for(var category:Category.values())for(var entry:CATALOG.getAsJsonArray(category.name().toLowerCase(Locale.ROOT))){
            var group=entry.getAsJsonObject();
            if(group.has("requires"))for(var id:group.getAsJsonArray("items"))
                map.put(id.getAsString(),group.get("requires").getAsString());
        }
        map.put("industrial_wheel","create");
        map.put("incomplete_industrial_wheel","create");
        return Map.copyOf(map);
    }
    public static boolean unavailable(Item item){
        var key=BuiltInRegistries.ITEM.getKey(item);
        if(key==null||!key.getNamespace().equals(Omnira.MOD_ID))return false;
        var mod=REQUIREMENTS.get(key.getPath());
        return mod!=null&&!net.neoforged.fml.ModList.get().isLoaded(mod);
    }
    public static boolean unavailableStack(ItemStack stack){
        if(unavailable(stack.getItem()))return true;
        if(!stack.is(ModItems.MODULAR_STAFF.get()))return false;
        var staff=StaffAssembly.of(stack);
        return unavailable(staff.shaft().getItem())||unavailable(staff.reinforcement().getItem())
                ||unavailable(staff.tip().getItem())||staff.upgrades().stream().anyMatch(s->unavailable(s.getItem()));
    }
    public static boolean hidden(Item item){
        return unavailable(item)||item==ModItems.INCOMPLETE_INDUSTRIAL_WHEEL.get()
                ||item==ModItems.PERMANENT_VOID_CRYSTAL.get()
                ||item==com.mcmagic.omnira.codex.MyriadCodexContent.HEART_ITEM.get()
                ||item==DreamContent.CRYSTAL_COLUMN_CAPITAL.get().asItem()
                ||item==ModItems.DREAM_PORTAL.get()||item==ModItems.CORRIDOR_GATEWAY.get()||item==ModItems.SPACETIME_MIRROR.get();
    }
    public static List<String> declaredIds(Category category){
        var ids=new ArrayList<String>();
        for(var entry:CATALOG.getAsJsonArray(category.name().toLowerCase(Locale.ROOT))) {
            var group=entry.getAsJsonObject();
            if(group.has("requires") && !net.neoforged.fml.ModList.get().isLoaded(group.get("requires").getAsString()))continue;
            for(var id:group.getAsJsonArray("items"))ids.add(id.getAsString());
        }
        return List.copyOf(ids);
    }
    public static List<Item> uncategorized(){
        var declared=new HashSet<String>();for(var category:Category.values())declared.addAll(declaredIds(category));
        return ModItems.ITEMS.getEntries().stream().<Item>map(h->h.get()).filter(i->!hidden(i)&&!declared.contains(BuiltInRegistries.ITEM.getKey(i).getPath()))
                .sorted(Comparator.comparing(i->BuiltInRegistries.ITEM.getKey(i).toString())).toList();
    }
    public static List<ItemStack> contents(Category category){
        var result=new ArrayList<ItemStack>();
        for(String id:declaredIds(category)){
            var key=ResourceLocation.fromNamespaceAndPath(Omnira.MOD_ID,id);
            if(!BuiltInRegistries.ITEM.containsKey(key))continue;
            var item=BuiltInRegistries.ITEM.get(key);if(hidden(item))continue;
            result.add(item==ModItems.MODULAR_STAFF.get()?StaffAssembly.basic().create():new ItemStack(item));
            if(item==ModItems.MEMORY_CUBE.get())result.add(com.mcmagic.omnira.item.MemoryCubeBlockItem.withState(new ItemStack(item),true));
        }
        // Keep new content accessible; tests require explicit assignment before release.
        if(category==Category.MISC)uncategorized().forEach(i->result.add(new ItemStack(i)));
        return List.copyOf(result);
    }
    private ModCreativeModeTabs(){}
    public static void register(IEventBus bus){CREATIVE_MODE_TABS.register(bus);}
}
