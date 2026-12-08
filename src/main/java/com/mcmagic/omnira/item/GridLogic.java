package com.mcmagic.omnira.item;

import com.mcmagic.omnira.menu.CrystalGridMenu;
import com.mcmagic.omnira.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import java.util.List;

public enum GridLogic implements StringRepresentable {
    REVERSE("reverse"), REPEAT("repeat"), RETURN("return"), UNORDERED("unordered");

    public static final Codec<GridLogic> CODEC=StringRepresentable.fromEnum(GridLogic::values);
    private final String id;
    GridLogic(String id){this.id=id;}
    @Override public String getSerializedName(){return id;}
    public static GridLogic of(ItemStack grid){return grid.get(ModDataComponents.GRID_PLUGIN);}
    public static NonNullList<ItemStack> slots(ItemStack grid,int size){
        var slots=NonNullList.withSize(size,ItemStack.EMPTY);
        grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(slots);
        return slots;
    }
    public static int occupied(List<ItemStack> slots){
        int mask=0;
        for(int i=0;i<slots.size();i++)if(CrystalGridMenu.isCrystal(slots.get(i)))mask|=1<<i;
        return mask;
    }
    public static final int SHUFFLE_MIN_SPELLS=3;
    public static boolean shuffleActive(ItemStack grid){
        return of(grid)==UNORDERED && grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY)
                .stream().filter(CrystalGridMenu::isCrystal).limit(SHUFFLE_MIN_SPELLS).count()==SHUFFLE_MIN_SPELLS;
    }
    public static void editContents(ItemStack grid,List<ItemStack> spells){
        // Re-arm on activation, including grids saved below the threshold by older versions.
        if(of(grid)==UNORDERED && Integer.bitCount(occupied(spells))>=SHUFFLE_MIN_SPELLS && !shuffleActive(grid))
            grid.set(ModDataComponents.GRID_ROUND,following(round(grid)));
        grid.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(spells));
    }
    public static int cycleCooldown(ItemStack grid){
        GridLogic mode=of(grid);
        if(mode==REPEAT || mode==RETURN || shuffleActive(grid))return 0;
        return mode==REVERSE?StaffItem.CHAIN_COOLDOWN_TICKS/2:StaffItem.CHAIN_COOLDOWN_TICKS;
    }
    public static boolean returning(ItemStack grid){return grid.getOrDefault(ModDataComponents.GRID_RETURNING,false);}
    public static long round(ItemStack grid){return grid.getOrDefault(ModDataComponents.GRID_ROUND,1L);}
    public static boolean used(ItemStack crystal,long round){
        Long used=crystal.get(ModDataComponents.GRID_USED_ROUND);
        return used!=null && used==round;
    }
    private static long following(long seed){return seed*6364136223846793005L+1442695040888963407L;}
    public static int rank(long seed,int slot){
        long value=seed+0x9e3779b97f4a7c15L*(slot+1);
        value=(value^(value>>>30))*0xbf58476d1ce4e5b9L;
        value=(value^(value>>>27))*0x94d049bb133111ebL;
        return (int)(value^(value>>>31));
    }
    private static int available(List<ItemStack> slots,int mask,long seed){
        for(int i=0;i<slots.size();i++)if(used(slots.get(i),seed))mask&=~(1<<i);
        return mask;
    }
    public int castingSlots(int mask){
        return switch(this){
            case REPEAT -> mask & 1;
            case RETURN -> mask & ~1;
            default -> mask;
        };
    }
    public boolean disablesSlot(int index){return castingSlots(1<<index)==0;}
    public static int next(ItemStack grid,List<ItemStack> slots){
        int mask=occupied(slots),size=slots.size();
        GridLogic mode=of(grid);
        if(mode!=null)mask=mode.castingSlots(mask);
        if(mask==0)return -1;
        if(mode==UNORDERED && Integer.bitCount(mask)>=SHUFFLE_MIN_SPELLS){
            long seed=round(grid);
            int remaining=available(slots,mask,seed);
            if(remaining==0){seed=following(seed);remaining=mask;}
            int best=-1;
            for(int i=0;i<size;i++)if((remaining&(1<<i))!=0 && (best<0 || rank(seed,i)>rank(seed,best)))best=i;
            return best;
        }
        int direction=mode==REVERSE || mode==RETURN && returning(grid)?-1:1;
        int cursor=grid.getOrDefault(ModDataComponents.GRID_CURSOR,mode==REVERSE?size-1:0);
        for(int i=0;i<size;i++){
            int slot=Math.floorMod(cursor+i*direction,size);
            if((mask&(1<<slot))!=0)return slot;
        }
        return -1;
    }
    public static void advance(ItemStack grid,int slot,int size){
        var mode=of(grid);
        int direction=mode==REVERSE || mode==RETURN && returning(grid)?-1:1;
        int cursor=Math.floorMod(slot+direction,size);
        if(mode==RETURN || mode==UNORDERED){
            var slots=slots(grid,size);
            int mask=mode.castingSlots(occupied(slots));
            if(mode==RETURN && (direction>0?slot==31-Integer.numberOfLeadingZeros(mask):slot==Integer.numberOfTrailingZeros(mask))){
                grid.set(ModDataComponents.GRID_RETURNING,direction>0);
                cursor=slot;
            }
            if(mode==UNORDERED && Integer.bitCount(mask)>=SHUFFLE_MIN_SPELLS){
                long seed=round(grid);
                if(available(slots,mask,seed)==0)seed=following(seed);
                var crystal=slots.get(slot).copy();
                crystal.set(ModDataComponents.GRID_USED_ROUND,seed);
                slots.set(slot,crystal);
                grid.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(slots));
                grid.set(ModDataComponents.GRID_ROUND,seed);
            }
        }
        if(mode!=null)grid.set(ModDataComponents.GRID_CAST_NUMBER,grid.getOrDefault(ModDataComponents.GRID_CAST_NUMBER,0)+1);
        grid.set(ModDataComponents.GRID_CURSOR,cursor);
    }
    public static int baseCooldown(ItemStack grid,int ticks){return of(grid)==REPEAT?ticks*2:ticks;}
}
