package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.registry.DreamContent;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.CommonHooks;
import java.util.*;

final class AdvancedBlockEffects {
    static boolean applies(AdvancedElement e){
        return e==AdvancedElement.ANNIHILATION || e==AdvancedElement.INTACT_HARVEST ||
                e==AdvancedElement.CRYSTALLIZATION || e==AdvancedElement.BANISHMENT;
    }
    private static boolean single(BlockState s){
        return !(s.getBlock() instanceof com.mcmagic.omnira.item.bottle.BottleMultiblock) && !s.hasProperty(BlockStateProperties.BED_PART) && !s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
            && !(s.getBlock() instanceof net.minecraft.world.level.block.piston.PistonHeadBlock)
            && s.getBlock().asItem()!=Items.AIR;
    }
    static boolean apply(AdvancedElement e,SpellEffect effect,ServerPlayer player,BlockPos pos){
        if(!UtilitySpellEffects.allowed(player,pos))return false;
        var level=player.serverLevel();var state=level.getBlockState(pos);
        if(state.isAir())return false;
        if(e!=AdvancedElement.BANISHMENT && state.getDestroySpeed(level,pos)<0)return false;
        if((e==AdvancedElement.INTACT_HARVEST||e==AdvancedElement.CRYSTALLIZATION) && !single(state))return false;
        int tier=effect.enhancement()+effect.infusion();
        var tool=new ItemStack(tier==0?Items.IRON_PICKAXE:tier==1?Items.DIAMOND_PICKAXE:Items.NETHERITE_PICKAXE);
        if((e==AdvancedElement.INTACT_HARVEST || e==AdvancedElement.ANNIHILATION) &&
                state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state))return false;
        if(CommonHooks.fireBlockBreak(level,player.gameMode.getGameModeForPlayer(),player,pos,state).isCanceled())return false;
        switch(e){
            case BANISHMENT -> {return Banishment.block(level,pos,600*(1+effect.delay()));}
            case CRYSTALLIZATION -> {
                level.removeBlockEntity(pos);
                return level.setBlockAndUpdate(pos,(effect.infusion()>0?DreamContent.INFUSED_CRYSTAL_BLOCK:DreamContent.SPIRITUAL_CRYSTAL_BLOCK).get().defaultBlockState());
            }
            case ANNIHILATION -> {level.removeBlockEntity(pos);return level.removeBlock(pos,false);}
            case INTACT_HARVEST -> {
                tool.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SILK_TOUCH),1);
                var be=level.getBlockEntity(pos);
                var drops=Block.getDrops(state,level,pos,be,player,tool);
                if(drops.isEmpty()){
                    var intact=new ItemStack(state.getBlock());
                    if(be instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner)
                        IntactSpawner.capture(level,spawner,intact);
                    drops=List.of(intact);
                }
                if(!level.removeBlock(pos,false))return false;
                for(var stack:drops)Block.popResource(level,pos,stack);
                return true;
            }
            default -> {return false;}
        }
    }
    private AdvancedBlockEffects(){}
}
