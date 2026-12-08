package com.mcmagic.omnira.network;

import com.mcmagic.omnira.client.EtchingVisuals;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.*;

public record EtchingPath(UUID cast,Vec3 origin,List<List<Vec3>> lines,List<Vec3> nodes) implements CustomPacketPayload {
    public static final Type<EtchingPath> TYPE=new Type<>(ResourceLocation.parse("omnira:etching_path"));
    private static void writePoints(RegistryFriendlyByteBuf buf,List<Vec3> points){
        buf.writeCollection(points,(b,p)->b.writeVec3(p));
    }
    private static final StreamCodec<RegistryFriendlyByteBuf,EtchingPath> CODEC=StreamCodec.of((b,p)->{
        b.writeUUID(p.cast);b.writeVec3(p.origin);b.writeVarInt(p.lines.size());
        for(var line:p.lines)writePoints(b,line);
        writePoints(b,p.nodes);
    },b->{
        UUID id=b.readUUID();Vec3 origin=b.readVec3();int n=b.readVarInt();
        if(n<0 || n>16)throw new IllegalArgumentException("Invalid etching line count");
        var lines=new ArrayList<List<Vec3>>(n);
        for(int i=0;i<n;i++)lines.add(b.readList(buf->buf.readVec3()));
        return new EtchingPath(id,origin,lines,b.readList(buf->buf.readVec3()));
    });
    @Override public Type<EtchingPath> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira") public static final class Registration {
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){
            e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->EtchingVisuals.receive(p)));
        }
    }
}
