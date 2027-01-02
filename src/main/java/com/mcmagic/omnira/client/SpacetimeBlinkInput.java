package com.mcmagic.omnira.client;

import com.mcmagic.omnira.mana.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber(modid="omnira",value=Dist.CLIENT)
public final class SpacetimeBlinkInput {
    @SubscribeEvent public static void attack(InputEvent.InteractionKeyMappingTriggered event){
        var mc=Minecraft.getInstance();
        if(!event.isAttack()||mc.screen!=null||mc.player==null)return;
        if(com.mcmagic.omnira.item.staff.StaffSocket.core(mc.player.getMainHandItem())!=null){
            if(mc.player.getAttackStrengthScale(.5F)>=1)
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.mcmagic.omnira.item.staff.BladeSwing());
            return;
        }
        if(SpacetimeBlink.staff(mc.player.getMainHandItem())
                && mc.player.getData(com.mcmagic.omnira.registry.ModAttachments.MANA).affinity()==Affinity.SPACETIME.ordinal()){
            if(mc.player.getMainHandItem().getItem() instanceof com.mcmagic.omnira.item.BattleStaffItem
                    && mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit && hit.getEntity().isAttackable())return;
            event.setCanceled(true);
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SpacetimeBlinkPayload());
        }
    }
}
