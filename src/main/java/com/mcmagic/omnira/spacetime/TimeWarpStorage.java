package com.mcmagic.omnira.spacetime;

import com.mcmagic.omnira.registry.ModItems;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** Either warp point's complete stack collapses into one aggregate in unprotected storage. */
public final class TimeWarpStorage {
    private TimeWarpStorage(){}
    private static boolean warpPoint(ItemStack stack){return stack.is(ModItems.TIME_WARP_POINT.get())||stack.is(ModItems.SPACE_WARP_POINT.get());}
    public static boolean container(Container storage,boolean immune){
        return !immune && inspect(storage,false,-1);
    }
    static boolean inspect(Container storage,boolean immune,long now){
        if(storage instanceof net.minecraft.world.inventory.ResultContainer
                || com.mcmagic.omnira.storage.PassiveStorageInspection.unopened(storage))return false;
        boolean player=storage instanceof Inventory;
        boolean repair=now>=0&&!player&&!(storage instanceof net.minecraft.world.inventory.CraftingContainer);
        if(immune&&!repair)return false;
        boolean active=false;
        for(int slot=player?9:0,end=player?36:storage.getContainerSize();slot<end;slot++){
            var stack=storage.getItem(slot);
            if(stack.isEmpty())continue;
            var next=update(stack,immune,repair,now);
            if(next!=null){
                if(next!=stack)storage.setItem(slot,next);
                active=true;
            }
        }
        return active;
    }
    public static boolean handler(IItemHandler storage,boolean immune){
        return !immune && inspect(storage,false,-1);
    }
    static boolean inspect(IItemHandler storage,boolean immune,long now){
        if(!(storage instanceof IItemHandlerModifiable mutable)
                || com.mcmagic.omnira.storage.PassiveStorageInspection.unopened(storage))return false;
        boolean active=false;
        for(int slot=0,end=storage.getSlots();slot<end;slot++){
            var stack=storage.getStackInSlot(slot);
            if(stack.isEmpty())continue;
            var next=update(stack,immune,now>=0,now);
            if(next!=null){
                if(next!=stack)mutable.setStackInSlot(slot,next);
                active=true;
            }
        }
        return active;
    }
    // null leaves the slot idle. Returning the same stack keeps it tracked without writing.
    private static ItemStack update(ItemStack stack,boolean immune,boolean repair,long now){
        if(!immune&&warpPoint(stack))return stack.getCount()==16
                ?new ItemStack(ModItems.UNSTABLE_SPACETIME_AGGREGATE.get()):stack;
        if(!repair||!UnstableAggregateItem.isAggregate(stack)||stack.getDamageValue()==0)return null;
        var copy=stack.copy();
        return AggregateStorage.repair(copy,now)?copy:stack;
    }
}
