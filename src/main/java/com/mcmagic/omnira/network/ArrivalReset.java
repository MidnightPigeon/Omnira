package com.mcmagic.omnira.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

public record ArrivalReset() implements CustomPacketPayload {
    public static final Type<ArrivalReset> TYPE=new Type<>(ResourceLocation.parse("omnira:arrival_reset"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ArrivalReset> CODEC=StreamCodec.unit(new ArrivalReset());
    @Override public Type<ArrivalReset> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira")
    public static final class Registration {
        @SubscribeEvent public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event){
            event.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.mcmagic.omnira.travel.TravelFrame.detach(c.player().getRootVehicle())));
        }
    }
}
