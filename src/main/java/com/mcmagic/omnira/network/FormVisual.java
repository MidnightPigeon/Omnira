package com.mcmagic.omnira.network;

import com.mcmagic.omnira.client.renderer.WorldFormVisuals;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record FormVisual(Kind kind,int caster,Vec3 center,float yaw,double width,double depth) implements CustomPacketPayload {
    public enum Kind { WEDGES, SANCTUARY, LAST_PULSE, CLEAR }
    public static final Type<FormVisual> TYPE=new Type<>(ResourceLocation.parse("omnira:form_visual"));
    private static final StreamCodec<RegistryFriendlyByteBuf,FormVisual> CODEC=StreamCodec.of((b,p)->{
        b.writeEnum(p.kind);b.writeVarInt(p.caster);b.writeVec3(p.center);
        b.writeFloat(p.yaw);b.writeDouble(p.width);b.writeDouble(p.depth);
    },b->new FormVisual(b.readEnum(Kind.class),b.readVarInt(),b.readVec3(),b.readFloat(),b.readDouble(),b.readDouble()));
    public static void send(ServerPlayer caster,Kind kind,Vec3 center,double width,double depth){
        PacketDistributor.sendToPlayersNear(caster.serverLevel(),null,center.x,center.y,center.z,128,
                new FormVisual(kind,caster.getId(),center,caster.getYRot(),width,depth));
    }
    @Override public Type<FormVisual> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira") public static final class Registration {
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){
            e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->WorldFormVisuals.receive(p)));
        }
    }
}
