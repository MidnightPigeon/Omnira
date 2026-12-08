package com.mcmagic.omnira.network;

import com.mcmagic.omnira.client.SpellCueParticles;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A discrete, successful spell event. Geometry is generated locally by nearby clients. */
public record SpellCue(Kind kind,Vec3 point,Vec3 destination) implements CustomPacketPayload {
    public enum Kind {
        SIPHON(0xb84e70), SHATTER(0xf0a866), ANNIHILATE(0x8f80cf), SHADOW_STRIKE(0x9f6cc0),
        RESTORE(0x96deb0), CLEANSE(0xa3e2e4), CRYSTALLIZE(0x8ed6e6), EBB(0xd688ac),
        DISSECT(0xff8399), BANISH(0x9c90ec), CORRODE(0xa3ad68), REPRISE(0x93abeb),
        RETURN(0x9bb2f1), INTACT(0x86d7cc), COPY(0xa7dbff), JUDGMENT(0xffda8d), CHARGED(0xefaf63);
        public final int rgb;
        Kind(int rgb){this.rgb=rgb;}
        public void at(ServerLevel level,Vec3 point){between(level,point,point);}
        public void between(ServerLevel level,Vec3 point,Vec3 destination){
            PacketDistributor.sendToPlayersNear(level,null,point.x,point.y,point.z,48,new SpellCue(this,point,destination));
        }
    }
    public static final Type<SpellCue> TYPE=new Type<>(ResourceLocation.parse("omnira:spell_cue"));
    private static final StreamCodec<RegistryFriendlyByteBuf,SpellCue> CODEC=StreamCodec.of((b,p)->{
        b.writeEnum(p.kind);b.writeVec3(p.point);b.writeVec3(p.destination);
    },b->new SpellCue(b.readEnum(Kind.class),b.readVec3(),b.readVec3()));
    @Override public Type<SpellCue> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira") public static final class Registration{
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
            event.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->SpellCueParticles.show(p)));
        }
    }
}
