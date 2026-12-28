package com.mcmagic.omnira.network;

import com.mcmagic.omnira.menu.WaymarkMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import com.mcmagic.omnira.travel.WaymarkDirectory.Entry;
import net.minecraft.core.BlockPos;
import java.util.List;

/** Only names and dimensions are needed for display and cost previews. */
public record RecallPlayersPayload(int menuId,List<Entry> players) implements CustomPacketPayload {
    public static final Type<RecallPlayersPayload> TYPE=new Type<>(ResourceLocation.parse("omnira:recall_players"));
    public static final StreamCodec<RegistryFriendlyByteBuf,RecallPlayersPayload> CODEC=new StreamCodec<>(){
        public RecallPlayersPayload decode(RegistryFriendlyByteBuf buf){
            return new RecallPlayersPayload(buf.readVarInt(),buf.readList(b->
                    new Entry(b.readUUID(),b.readResourceLocation(),BlockPos.ZERO,b.readUtf(32))));
        }
        public void encode(RegistryFriendlyByteBuf buf,RecallPlayersPayload value){
            buf.writeVarInt(value.menuId());
            buf.writeCollection(value.players(),(b,row)->{
                b.writeUUID(row.id());b.writeResourceLocation(row.dimension());b.writeUtf(row.name(),32);
            });
        }
    };
    public Type<RecallPlayersPayload> type(){return TYPE;}
    @EventBusSubscriber(modid="omnira")
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
            event.registrar("1").playToClient(TYPE,CODEC,(value,context)->context.enqueueWork(()->{
                if(context.player().containerMenu instanceof WaymarkMenu menu&&menu.containerId==value.menuId())
                    menu.updatePlayers(value.players());
            }));
        }
    }
}
