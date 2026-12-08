package com.mcmagic.omnira.recipe;

import com.mcmagic.omnira.registry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.List;

public record AssemblyRecipe(List<Ingredient> slots,ItemStack result,boolean outerShapeless,String operation,boolean returnRemainders) implements Recipe<AssemblyRecipe.Input> {
    private static final java.util.Set<String> PRESERVING_OPERATIONS=java.util.Set.of("resonant_orb","grid_plugin","grid_upgrade","staff_upgrade","arquebus_upgrade");
    public AssemblyRecipe(List<Ingredient> slots,ItemStack result) {this(slots,result,false,"fixed");}
    public AssemblyRecipe(List<Ingredient> slots,ItemStack result,boolean outerShapeless) {this(slots,result,outerShapeless,"fixed");}
    public AssemblyRecipe(List<Ingredient> slots,ItemStack result,boolean outerShapeless,String operation) {this(slots,result,outerShapeless,operation,true);}
    public AssemblyRecipe {
        slots=List.copyOf(slots);
        // Legacy JSON/network flags remain readable; outer materials are unordered except diagonal staff assembly.
        outerShapeless=!operation.equals("staff");
        result=result.copy();
        if(!List.of("fixed","alternating","grid_plugin","grid_upgrade","staff","staff_upgrade","arquebus","arquebus_upgrade","armor_exchange","resonant_orb","void_orb").contains(operation)) throw new IllegalArgumentException("Unknown assembly operation: "+operation);
        boolean pairedPorts=result.is(com.mcmagic.omnira.registry.ModItems.SPACETIME_PORT.get()) && result.getCount()==2;
        if(slots.size()!=7 || slots.stream().allMatch(Ingredient::isEmpty) || result.getCount()!=1 && !pairedPorts)
            throw new IllegalArgumentException("Assembly requires seven positions, at least one component and one result");
    }
    public record Input(Container container) implements RecipeInput {
        @Override public ItemStack getItem(int slot) {return container.getItem(slot);}
        @Override public int size() {return 7;}
    }
    public static final MapCodec<AssemblyRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
            Ingredient.CODEC.listOf().fieldOf("slots").forGetter(AssemblyRecipe::slots),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AssemblyRecipe::result),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("outer_shapeless",false).forGetter(AssemblyRecipe::outerShapeless),
            com.mojang.serialization.Codec.STRING.optionalFieldOf("operation","fixed").forGetter(AssemblyRecipe::operation),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("return_remainders",true).forGetter(AssemblyRecipe::returnRemainders)).apply(i,AssemblyRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf,AssemblyRecipe> STREAM_CODEC=new StreamCodec<>() {
        @Override public AssemblyRecipe decode(RegistryFriendlyByteBuf buf) {
            var slots=new java.util.ArrayList<Ingredient>();
            for(int i=0;i<7;i++) slots.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            return new AssemblyRecipe(slots,ItemStack.STREAM_CODEC.decode(buf),buf.readBoolean(),buf.readUtf(),buf.readBoolean());
        }
        @Override public void encode(RegistryFriendlyByteBuf buf,AssemblyRecipe recipe) {
            for(var ingredient:recipe.slots) Ingredient.CONTENTS_STREAM_CODEC.encode(buf,ingredient);
            ItemStack.STREAM_CODEC.encode(buf,recipe.result);
            buf.writeBoolean(recipe.outerShapeless);
            buf.writeUtf(recipe.operation);
            buf.writeBoolean(recipe.returnRemainders);
        }
    };
    @Override public boolean matches(Input input,Level level) {
        for(int i=0;i<input.size();i++) {
            boolean preserves=i==6 && PRESERVING_OPERATIONS.contains(operation);
            if(!preserves && !RecipeInputSafety.empty(input.getItem(i)))return false;
        }
        if(result.is(com.mcmagic.omnira.space.sea.StellarCraftContent.ORB_ITEM.get())&&!StarClusterOrbCraftRecipe.emptyOrb(input.getItem(6)))return false;

        if(operation.equals("armor_exchange") && com.mcmagic.omnira.registry.ArmorContent.exchange(input.getItem(6),result).isEmpty())return false;
        if(result.is(com.mcmagic.omnira.registry.ModItems.LIQUID_CRYSTAL_BALL.get()) && input.getItem(6).has(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA))return false;
        if(result.is(com.mcmagic.omnira.registry.ModItems.SPACETIME_STABILIZATION_UPGRADE.get()) && input.getItem(6).getOrDefault(net.minecraft.core.component.DataComponents.CONTAINER,
                net.minecraft.world.item.component.ItemContainerContents.EMPTY).stream().anyMatch(s->!s.isEmpty()))return false;
        if(operation.equals("arquebus_upgrade") && (!(input.getItem(6).getItem() instanceof com.mcmagic.omnira.item.ArcaneArquebusItem)
                || com.mcmagic.omnira.item.ArcaneArquebusItem.upgraded(input.getItem(6)))) return false;
        if(operation.startsWith("staff")) return !StaffAssemblyRecipes.assemble(input,operation).isEmpty();
        if(operation.equals("grid_plugin") && input.getItem(6).has(com.mcmagic.omnira.registry.ModDataComponents.GRID_PLUGIN))return false;
        return matches(slots.get(6),input.getItem(6)) && matchOuter(input,0,0)
                && (!operation.equals("grid_upgrade") || !GridAssemblyRecipes.upgrade(input,result).isEmpty());
    }
    private static boolean matches(Ingredient ingredient,ItemStack stack) {return ingredient.isEmpty()?stack.isEmpty():ingredient.test(stack);}
    private boolean matchOuter(Input input,int slot,int used) {
        return matchSlots(input,slot,used,6);
    }
    private boolean matchSlots(Input input,int slot,int used,int limit) {
        if(slot==limit) return true;
        for(int i=0;i<limit;i++) if((used&(1<<i))==0 && matches(slots.get(i),input.getItem(slot)) && matchSlots(input,slot+1,used|(1<<i),limit)) return true;
        return false;
    }
    @Override public ItemStack assemble(Input input,HolderLookup.Provider registries) {
        if(result.is(com.mcmagic.omnira.registry.ModItems.INFUSED_CRYSTAL_PICKAXE.get())
                &&input.getItem(6).is(com.mcmagic.omnira.registry.ModItems.CRYSTAL_PICKAXE.get()))
            return RecipeInputSafety.upgradePickaxe(input.getItem(6),result);
        if(operation.equals("resonant_orb")){
            var orb=result.copy();var source=input.getItem(6);
            source.getComponentsPatch().entrySet().forEach(entry->{
                if(entry.getValue().isPresent())copyComponent(orb,entry.getKey(),entry.getValue().get());
            });
            return orb;
        }
        if(operation.equals("armor_exchange"))return com.mcmagic.omnira.registry.ArmorContent.exchange(input.getItem(6),result);
        if(operation.equals("arquebus_upgrade")) {
            var gun=input.getItem(6).copyWithCount(1);
            if(com.mcmagic.omnira.item.ArcaneArquebusItem.upgraded(gun)) return ItemStack.EMPTY;
            var plugin=com.mcmagic.omnira.item.ArquebusPlugin.of(result);
            if(plugin==com.mcmagic.omnira.item.ArquebusPlugin.NONE) return ItemStack.EMPTY;
            gun.remove(com.mcmagic.omnira.registry.ModDataComponents.ANCESTOR_LAUNCHER);
            gun.set(com.mcmagic.omnira.registry.ModDataComponents.ARQUEBUS_PLUGIN,plugin);
            return gun;
        }
        if(operation.equals("grid_plugin")) {
            var source=input.getItem(6);
            var plugin=result.get(com.mcmagic.omnira.registry.ModDataComponents.GRID_PLUGIN);
            if(plugin==null || !(source.getItem() instanceof com.mcmagic.omnira.item.CrystalGridItem grid)
                    || source.has(com.mcmagic.omnira.registry.ModDataComponents.GRID_PLUGIN))return ItemStack.EMPTY;
            var installed=source.copyWithCount(1);
            installed.set(com.mcmagic.omnira.registry.ModDataComponents.GRID_PLUGIN,plugin);
            installed.set(com.mcmagic.omnira.registry.ModDataComponents.GRID_CURSOR,plugin==com.mcmagic.omnira.item.GridLogic.REVERSE?grid.capacity-1:0);
            if(plugin==com.mcmagic.omnira.item.GridLogic.UNORDERED)
                installed.set(com.mcmagic.omnira.registry.ModDataComponents.GRID_ROUND,java.util.concurrent.ThreadLocalRandom.current().nextLong());
            return installed;
        }
        if(operation.equals("grid_upgrade")) return GridAssemblyRecipes.upgrade(input,result);
        return operation.startsWith("staff")?StaffAssemblyRecipes.assemble(input,operation):result.copy();
    }
    public List<Ingredient> displaySlots() {return operation.equals("staff")?StaffAssemblyRecipes.displaySlots():slots;}
    public List<AssemblyRecipe> displayRecipes() {
        if(operation.equals("staff"))return StaffAssemblyRecipes.previews();
        if(operation.equals("staff_upgrade"))return StaffAssemblyRecipes.upgradePreviews(this);
        var input=new net.minecraft.world.SimpleContainer(7);
        for(int i=0;i<7;i++)if(!slots.get(i).isEmpty()){
            var choices=slots.get(i).getItems();
            if(choices.length==0)return List.of();
            input.setItem(i,choices[0].copyWithCount(1));
        }
        var output=assemble(new Input(input),null);
        return output.isEmpty()?List.of():List.of(new AssemblyRecipe(slots,output,outerShapeless,operation,returnRemainders));
    }
    @Override public net.minecraft.core.NonNullList<ItemStack> getRemainingItems(Input input) {
        return returnRemainders?Recipe.super.getRemainingItems(input):net.minecraft.core.NonNullList.withSize(input.size(),ItemStack.EMPTY);
    }
    @SuppressWarnings({"unchecked","rawtypes"}) private static void copyComponent(ItemStack stack,net.minecraft.core.component.DataComponentType type,Object value){stack.set(type,value);}
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) {return result.copy();}
    @Override public boolean canCraftInDimensions(int w,int h) {return true;}
    @Override public boolean isSpecial() {return true;}
    @Override public RecipeType<?> getType() {return ModRecipes.ASSEMBLY_TYPE.get();}
    @Override public RecipeSerializer<?> getSerializer() {return ModRecipes.ASSEMBLY_SERIALIZER.get();}
}
