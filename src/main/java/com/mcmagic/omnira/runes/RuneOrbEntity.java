package com.mcmagic.omnira.runes;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class RuneOrbEntity extends BlockEntity {
    private final int[] counts = new int[7];
    RuneMenu worker;
    int light;
    public RuneOrbEntity(BlockPos pos, BlockState state) { super(RuneOrbs.ENTITY.get(), pos, state); }
    int count(int i) { return counts[i]; }
    ItemStack output(int i) { return new ItemStack(RuneOrbs.RUNES.get(i).get(), counts[i]); }
    boolean full(int i) { return counts[i] >= RuneOrbs.RUNES.get(i).get().getDefaultInstance().getMaxStackSize(); }
    void produce(int i) { counts[i]++; sync(); }
    void take(int i, ServerPlayer player) {
        ItemStack stack = output(i);
        if (stack.isEmpty()) return;
        var inventory=player.getInventory();
        int[] before=new int[inventory.getContainerSize()];
        for(int slot=0;slot<before.length;slot++)before[slot]=inventory.getItem(slot).getCount();
        // Inventory.add may return false after merging a partial stack.
        player.addItem(stack);
        if (counts[i] != stack.getCount()) {
            counts[i] = stack.getCount();
            sync();
            // This dial has no inventory slots. -2 targets raw player inventory indices
            // even while another menu is open, including merges into the off hand.
            for(int slot=0;slot<before.length;slot++){
                var after=inventory.getItem(slot);
                if(after.getCount()!=before[slot]&&after.is(RuneOrbs.RUNES.get(i).get()))
                    player.connection.send(new ClientboundContainerSetSlotPacket(-2,0,slot,after));
            }
        }
    }
    void dropContents() {
        for (int i=0;i<7;i++) if (counts[i]>0)
            Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,output(i));
    }
    void sync() {
        setChanged();
        if (!isRemoved()) level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag,provider);
        tag.putIntArray("Outputs",counts);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag,provider);
        int[] stored=tag.getIntArray("Outputs");
        System.arraycopy(stored,0,counts,0,Math.min(stored.length,7));
        light=tag.getInt("Light");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tag=saveWithoutMetadata(provider);
        tag.putInt("Light",light);
        return tag;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
