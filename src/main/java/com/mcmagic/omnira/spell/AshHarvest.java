package com.mcmagic.omnira.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.CommonHooks;
import java.util.*;

public final class AshHarvest {
    private static final List<BlockPos> OFFSETS=BlockPos.betweenClosedStream(-10,-10,-10,10,10,10)
            .filter(p->p.distSqr(BlockPos.ZERO)<=100).map(BlockPos::immutable).toList();
    public static void breakOne(ServerPlayer p,BlockPos center){
        var level=p.serverLevel();
        int size=OFFSETS.size(),start=level.random.nextInt(size);
        // A random coprime stride visits each candidate once without allocating a shuffled list.
        int stride;
        do{stride=1+level.random.nextInt(size-1);}while(gcd(stride,size)!=1);
        for(int i=0,index=start;i<size;i++,index=(index+stride)%size){
            var pos=center.offset(OFFSETS.get(index));
            if(!level.hasChunkAt(pos) || level.isEmptyBlock(pos) || !UtilitySpellEffects.allowed(p,pos))continue;
            var state=level.getBlockState(pos);
            if(state.getDestroySpeed(level,pos)<0 || state.getCollisionShape(level,pos).isEmpty() && !state.getFluidState().isEmpty())continue;
            if(CommonHooks.fireBlockBreak(level,p.gameMode.getGameModeForPlayer(),p,pos,state).isCanceled())continue;
            var be=level.getBlockEntity(pos);
            var tool=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE);
            if(level.removeBlock(pos,false)){
                level.levelEvent(2001,pos,net.minecraft.world.level.block.Block.getId(state));
                state.getBlock().playerDestroy(level,p,pos,state,be,tool);
                return;
            }
        }
    }
    private static int gcd(int a,int b){while(b!=0){int r=a%b;a=b;b=r;}return a;}
    private AshHarvest(){}
}
