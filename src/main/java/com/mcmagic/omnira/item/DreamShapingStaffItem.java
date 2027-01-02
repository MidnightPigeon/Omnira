package com.mcmagic.omnira.item;

import com.mcmagic.omnira.item.staff.StaffSocket;
import com.mcmagic.omnira.registry.ModAttachments;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.mcmagic.omnira.registry.ModAttachments.DREAM_GATE;

public final class DreamShapingStaffItem extends Item {
    private static final int CHANNEL=60;
    public DreamShapingStaffItem(Properties properties){super(properties);}
    private static boolean loaded(ItemStack stack){return StaffSocket.accepts(stack,ArcaneArquebusItem.crystal(stack));}

    @Override public InteractionResult useOn(UseOnContext context){
        var p=context.getPlayer();
        if(p==null || !p.isShiftKeyDown())return InteractionResult.PASS;
        if(!loaded(context.getItemInHand()))return StaffSocket.open(p,context.getHand()).getResult();
        if(p instanceof ServerPlayer player){
            player.setData(DREAM_GATE,GlobalPos.of(player.level().dimension(),context.getClickedPos().above().immutable()));
            player.displayClientMessage(Component.translatable("message.omnira.dream_gate.marked"),true);
        }
        return InteractionResult.sidedSuccess(p.level().isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        var stack=p.getItemInHand(hand);
        if(p.isShiftKeyDown())return StaffSocket.open(p,hand);
        if(!loaded(stack)||!p.hasData(DREAM_GATE)){
            if(!level.isClientSide)p.displayClientMessage(Component.translatable("message.omnira.dream_gate.missing"),true);
            return InteractionResultHolder.fail(stack);
        }
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    @Override public int getUseDuration(ItemStack stack,LivingEntity entity){return CHANNEL;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.BOW;}
    @Override public void onUseTick(Level level,LivingEntity user,ItemStack stack,int remaining){
        if(!(user instanceof ServerPlayer p)||remaining<=0)return;
        var mana=p.getData(ModAttachments.MANA);
        p.setData(ModAttachments.MANA,mana.withCurrent(mana.current()*(remaining-1)/remaining));
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity user){
        if(user instanceof ServerPlayer p && loaded(stack) && p.hasData(DREAM_GATE)){
            var gate=p.getData(DREAM_GATE);
            var destination=p.serverLevel().getServer().getLevel(gate.dimension());
            if(destination==null){p.displayClientMessage(Component.translatable("message.omnira.dream_gate.unavailable"),true);return stack;}
            var point=Vec3.atBottomCenterOf(gate.pos());
            p.stopRiding();
            if(p.teleportTo(destination,point.x,point.y,point.z,Set.of(),p.getYRot(),p.getXRot())){
                p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;p.fallDistance=0;
            }else p.displayClientMessage(Component.translatable("message.omnira.dream_gate.unavailable"),true);
        }
        return stack;
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext c,List<Component> lines,TooltipFlag flag){
        StaffSocket.tooltip(stack,lines);
        lines.add(Component.translatable("tooltip.omnira.dream_gate"));
    }
}
