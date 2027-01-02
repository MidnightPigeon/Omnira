package com.mcmagic.omnira.network;

import com.mcmagic.omnira.client.BladeVisuals;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.*;

public record BladeFrame(UUID cast,com.mcmagic.omnira.item.staff.StaffSocket.Core core,Vec3 pos,Vec3 axis,float size,int flags) implements CustomPacketPayload {
    public static final Type<BladeFrame> TYPE=new Type<>(ResourceLocation.parse("omnira:blade_frame"));
    private static final StreamCodec<RegistryFriendlyByteBuf,BladeFrame> CODEC=StreamCodec.of((b,p)->{
        b.writeUUID(p.cast);b.writeEnum(p.core);b.writeVec3(p.pos);b.writeVec3(p.axis);b.writeFloat(p.size);b.writeVarInt(p.flags);
    },b->new BladeFrame(b.readUUID(),b.readEnum(com.mcmagic.omnira.item.staff.StaffSocket.Core.class),b.readVec3(),b.readVec3(),b.readFloat(),b.readVarInt()));
    @Override public Type<BladeFrame> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira") public static final class Registration {
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){
            e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->BladeVisuals.receive(p)));
        }
    }
}
