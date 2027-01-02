package com.mcmagic.omnira.spell;

import com.mcmagic.omnira.network.SpellCue;

import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.block.entity.VoidCrystalBlockEntity;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.CommonHooks;

public final class UtilitySpellEffects {
    public static boolean allowed(ServerPlayer player,BlockPos pos) {
        return player.isAlive() && !player.isSpectator() && player.mayBuild() && player.serverLevel().hasChunkAt(pos)
                && !player.level().isOutsideBuildHeight(pos) && player.level().getWorldBorder().isWithinBounds(pos)
                && player.level().mayInteract(player,pos);
    }
    public static boolean applyLiving(SpellEffect effect,Entity source,Entity owner,LivingEntity target,double power) {
        return applyLiving(effect,source,owner,target,power,true);
    }
    public static boolean applyLiving(SpellEffect effect,Entity source,Entity owner,LivingEntity target,double power,boolean physicalDamage) {
        return applyLiving(effect,source,owner,target,power,physicalDamage,net.minecraft.world.item.ItemStack.EMPTY);
    }
    public static boolean applyLiving(SpellEffect effect,Entity source,Entity owner,LivingEntity target,double power,boolean physicalDamage,net.minecraft.world.item.ItemStack weapon) {
        if(!(owner instanceof ServerPlayer player) || !target.isAlive() || target.isSpectator()
                || target instanceof Player p && (p.isCreative() || !player.canHarmPlayer(p))) return false;
        if(effect.operation().equals("construction")) {ConstructionLock.apply(target,effect,player);return ConstructionLock.locked(target);}
        if(effect.operation().equals("reload")) {
            var replacement=com.mcmagic.omnira.spell.world.ReloadEffect.replaceLiving(effect,target);
            if(replacement!=null){
                if(source instanceof com.mcmagic.omnira.spell.entity.SpellEntity spell)spell.remapDirectTarget(target,replacement);
                com.mcmagic.omnira.progression.BranchProgress.record(player,"rewrite_common_sense");
            }
            return replacement!=null;
        }
        boolean applied=false;
        int rounds=1+effect.enhancement(),yield=1+effect.infusion();
        for(int round=0;round<rounds && target.isAlive();round++) {
            int remaining=yield;
            for(EquipmentSlot slot:EquipmentSlot.values()) {
                if(target instanceof com.mcmagic.omnira.entity.DreamMirror mirror && mirror.virtualEquipment(slot)) continue;
                var equipment=target.getItemBySlot(slot);
                if(!equipment.isEmpty() && remaining-->0) {
                    applied=true;target.setItemSlot(slot,ItemStack.EMPTY);
                    target.spawnAtLocation(equipment.copy());
                }
                if(remaining<=0) break;
            }
            if(target instanceof Sheep sheep && sheep.readyForShearing()) {
                var shears=new ItemStack(Items.SHEARS);
                var wool=sheep.onSheared(player,shears,target.level(),target.blockPosition());
                applied |= !wool.isEmpty();
                for(var stack:wool) target.spawnAtLocation(stack.copy());
                if(!wool.isEmpty() && effect.infusion()>0) target.spawnAtLocation(wool.getFirst().copyWithCount(effect.infusion()));
            } else if(target instanceof Chicken chicken && !chicken.isBaby()) {
                applied=true;target.spawnAtLocation(new ItemStack(Items.EGG,yield));
            } else if(target instanceof Cow cow && !cow.isBaby()) {
                applied=true;for(int i=0;i<yield;i++) target.spawnAtLocation(new ItemStack(ModItems.MILK_SUSPENSION.get()));
            }
        }
        if(physicalDamage && effect.delay()==0) applied |= SpellDamageSource.direct(weapon,target,SpellDamageSource.physical(target,source,owner,"dissociation"),effect.physicalDamage(power));
        return applied;
    }
    public static boolean applyBlock(SpellEffect effect,Entity owner,BlockPos hit,Direction face,BlockPos placement) {
        return applyBlock(effect,owner,hit,face,placement,new BlockBatch());
    }
    public static void applyBurstBlocks(java.util.List<SpellEffect> effects,Entity owner,java.util.List<BlockPos> positions) {
        applyBurstBlocks(effects,owner,positions,null);
    }
    public static void applyBurstBlocks(java.util.List<SpellEffect> effects,Entity owner,java.util.List<BlockPos> positions,java.util.Set<SpellEffect> triggered){
        var utility=effects.stream().filter(e->e.utility() || AdvancedBlockEffects.applies(AdvancedElement.of(e.operation())) || AdvancedElement.of(e.operation())==AdvancedElement.BEDROCK_SPELL).toList();
        var batch=new BlockBatch();
        for(var pos:positions) for(var effect:utility){
            if(applyBlock(effect,owner,pos,Direction.UP,pos,batch) && triggered!=null)triggered.add(effect);
        }
    }
    private static final class BlockBatch {
        final java.util.Map<SpellEffect,ItemStack> tools=new java.util.HashMap<>();
        int breakEffects;
        int spellCues;
        ItemStack tool(SpellEffect effect,ServerLevel level) {
            return tools.computeIfAbsent(effect,key->{
                var tool=new ItemStack(key.enhancement()==0?Items.IRON_PICKAXE:key.enhancement()==1?Items.DIAMOND_PICKAXE:Items.NETHERITE_PICKAXE);
                tool.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FORTUNE),1+key.infusion());
                return tool;
            });
        }
    }
    private static boolean applyBlock(SpellEffect effect,Entity owner,BlockPos hit,Direction face,BlockPos placement,BlockBatch batch) {
        if(!(owner instanceof ServerPlayer player))return false;
        var advanced=AdvancedElement.of(effect.operation());
        if(AdvancedBlockEffects.applies(advanced)){
            boolean applied=AdvancedBlockEffects.apply(advanced,effect,player,hit);
            if(applied && batch.spellCues<4){
                var cue=switch(advanced){
                    case CRYSTALLIZATION -> SpellCue.Kind.CRYSTALLIZE;
                    case INTACT_HARVEST -> SpellCue.Kind.INTACT;
                    case ANNIHILATION -> SpellCue.Kind.ANNIHILATE;
                    case BANISHMENT -> SpellCue.Kind.BANISH;
                    default -> null;
                };
                if(cue!=null){cue.at(player.serverLevel(),hit.getCenter());batch.spellCues++;}
            }
            return applied;
        }
        if(!effect.utility() && advanced!=AdvancedElement.BEDROCK_SPELL)return false;
        var level=player.serverLevel();
        if(effect.operation().equals("reload")){return com.mcmagic.omnira.spell.world.ReloadEffect.block(effect,player,hit);}
        if(effect.operation().equals("dissociation")) {
            if(!allowed(player,hit)) return false;
            var state=level.getBlockState(hit);
            if(state.is(ModBlocks.SPACE_WARP_POINT.get())) {
                return com.mcmagic.omnira.spacetime.TimeWarpPointBlock.harvest(level,hit,player);
            }
            if(state.isAir() || state.getDestroySpeed(level,hit)<0) return false;
            var tool=batch.tool(effect,level);
            if(state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false;
            if(CommonHooks.fireBlockBreak(level,player.gameMode.getGameModeForPlayer(),player,hit,state).isCanceled()) return false;
            var blockEntity=level.getBlockEntity(hit);
            if(level.removeBlock(hit,false)) {
                if(batch.breakEffects++<16) level.levelEvent(2001,hit,Block.getId(state));
                // Custom block loot hooks may mutate the tool; keep the cached template pristine.
                state.getBlock().playerDestroy(level,player,hit,state,blockEntity,tool.copy());
                return true;
            }
        } else if(effect.operation().equals("construction") || advanced==AdvancedElement.BEDROCK_SPELL) {
            if(advanced==null && com.mcmagic.omnira.spacetime.TimeWarpPointBlock.harvestNearby(level,placement,player))return true;
            if(!allowed(player,placement)) return false;
            var old=level.getBlockState(placement);
            if(!old.canBeReplaced() || !old.getFluidState().isEmpty() || level.getBlockEntity(placement)!=null) return false;
            var block=effect.infusion()>0
                    ? (effect.enhancement()>0?ModBlocks.PERMANENT_REINFORCED_VOID_CRYSTAL:ModBlocks.PERMANENT_VOID_CRYSTAL)
                    : (effect.enhancement()>0?ModBlocks.REINFORCED_VOID_CRYSTAL:ModBlocks.VOID_CRYSTAL);
            var state=advanced==AdvancedElement.BEDROCK_SPELL?ModBlocks.PURE_SOLIDIFIED_SPACETIME.get().defaultBlockState():block.get().defaultBlockState();
            if(!level.isUnobstructed(state,placement,net.minecraft.world.phys.shapes.CollisionContext.empty())) return false;
            var snapshot=net.neoforged.neoforge.common.util.BlockSnapshot.create(level.dimension(),level,placement);
            if(!level.setBlock(placement,state,3)) return false;
            if(net.neoforged.neoforge.event.EventHooks.onBlockPlace(player,snapshot,face)) {
                snapshot.restore();return false;
            }
            if(level.getBlockEntity(placement) instanceof VoidCrystalBlockEntity crystal)
                crystal.configure(400*(1<<effect.delay()),effect.infusion()>0);
            return true;
        }
        return false;
    }
}
