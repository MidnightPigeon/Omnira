package com.mcmagic.omnira.spell;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CondensedCrystal extends Entity implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> CRYSTAL =
            SynchedEntityData.defineId(CondensedCrystal.class, EntityDataSerializers.ITEM_STACK);

    public CondensedCrystal(EntityType<? extends CondensedCrystal> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CRYSTAL, ItemStack.EMPTY);
    }
    @Override public ItemStack getItem() { return entityData.get(CRYSTAL); }
    void setCrystal(ItemStack stack) { entityData.set(CRYSTAL, stack); }
    @Override public boolean isPickable() { return isAlive(); }

    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide && isAlive() && !player.isSpectator() && !getItem().isEmpty()) {
            var inventory = player.getInventory();
            if ((inventory.getFreeSlot() >= 0 || inventory.getSlotWithRemainingSpace(getItem()) >= 0)
                    && inventory.add(getItem().copy())) discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("Crystal", getItem().saveOptional(registryAccess()));
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        setCrystal(ItemStack.parseOptional(registryAccess(), tag.getCompound("Crystal")));
    }
}
