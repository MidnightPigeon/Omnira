package com.mcmagic.omnira.travel;

import com.mcmagic.omnira.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;

public final class TravelMana {
    private TravelMana() {}

    /** All-mana travel includes regeneration during the channel. */
    public static void drain(ServerPlayer player,int remaining,int next){
        if(remaining<=0 || next>=remaining)return;
        var mana=player.getData(ModAttachments.MANA);
        if(mana.current()>0)player.setData(ModAttachments.MANA,mana.withCurrent(mana.current()*next/remaining));
    }
}
