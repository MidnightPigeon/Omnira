package com.mcmagic.omnira.space.sea;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class StardustFish extends AbstractSchoolingFish {
    public StardustFish(EntityType<? extends StardustFish> type,Level level){super(type,level);}
    @Override public boolean isInWater(){return super.isInWater()||isInFluidType(VoidSeaContent.TYPE.get());}
    @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level){
        return new FishNavigation(this,level,VoidSeaContent.TYPE);
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(isEyeInFluidType(VoidSeaContent.TYPE.get()))
            setDeltaMovement(getDeltaMovement().add(0,.005,0));
    }
    @Override public ItemStack getBucketItemStack(){return new ItemStack(VoidSeaContent.STARDUST_BUCKET.get());}
    @Override protected SoundEvent getFlopSound(){return SoundEvents.COD_FLOP;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.COD_DEATH;}
    @Override protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){return SoundEvents.COD_HURT;}
    @Override public InteractionResult mobInteract(Player player,InteractionHand hand){
        var held=player.getItemInHand(hand);
        if(isAlive()&&held.is(VoidSeaContent.BUCKET.get())){
            if(!level().isClientSide){
                var filled=getBucketItemStack();
                saveToBucketTag(filled);
                player.setItemInHand(hand,net.minecraft.world.item.ItemUtils.createFilledResult(held,player,filled,false));
                playSound(getPickupSound(),1,1);
                if(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    net.minecraft.advancements.CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer,filled);
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player,hand);
    }
    @Override public int getMaxSchoolSize(){return 7;}
}
