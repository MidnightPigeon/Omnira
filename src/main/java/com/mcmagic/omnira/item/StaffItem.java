package com.mcmagic.omnira.item;

import com.mcmagic.omnira.mana.*;
import com.mcmagic.omnira.item.staff.StaffCastContext;
import com.mcmagic.omnira.menu.CrystalGridMenu;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.*;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.Level;
import java.util.List;

public class StaffItem extends Item {
    public static final int CHAIN_COOLDOWN_TICKS=80;
    public StaffItem(Properties properties) {super(properties.stacksTo(1));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack held=player.getItemInHand(hand);
        // Offhand casting is dispatched by the physical-use click packet, not held-use repeats.
        if(hand==InteractionHand.OFF_HAND) return InteractionResultHolder.success(held);
        if(level.isClientSide) return InteractionResultHolder.success(held);
        if(player.isShiftKeyDown()) {CrystalGridItem.open(player,-2);return InteractionResultHolder.success(held);}
        return castHeld((ServerPlayer)player,held);
    }
    public InteractionResultHolder<ItemStack> castHeld(ServerPlayer player,ItemStack held) {
        if(!player.isAlive() || player.isSpectator() || player.getCooldowns().isOnCooldown(this) || player.containerMenu!=player.inventoryMenu) return InteractionResultHolder.fail(held);
        if(held.getItem()!=this || held!=player.getMainHandItem() && held!=player.getOffhandItem()) return InteractionResultHolder.fail(held);
        var context=StaffCastContext.capture(player,held);
        var stats=context.stats();
        boolean independent=com.mcmagic.omnira.item.staff.StaffPart.of(com.mcmagic.omnira.item.staff.StaffAssembly.of(held).tip()).independentCooldown();
        int baseCooldown=independent?GridLogic.baseCooldown(CrystalGridMenu.locate(player,-2),stats.cooldownTicks()):sequenceCooldown(CrystalGridMenu.locate(player,-2),stats.shots(),stats.cooldownTicks());
        int spellCooldown=nextSpellCooldown(player);
        if(com.mcmagic.omnira.spell.AdvancedModifiers.beginPrayer(player,held,nextCrystal(player),()->castHeld(player,held)))return InteractionResultHolder.success(held);
        int successes=castSequenceContents(player,context,1,held);
        if(successes==0) return InteractionResultHolder.fail(held);
        held.set(ModDataComponents.STAFF_CAST_AT,player.level().getGameTime());
        int cooldown=Math.max(spellCooldown,SpellCooldowns.ticks(baseCooldown,context.cooldownReduction(),1));
        com.mcmagic.omnira.spell.AdvancedModifiers.cooldown(player,cooldown);
        player.getCooldowns().addCooldown(this,cooldown+(spellCooldown>0?0:(stats.shots()-1)*com.mcmagic.omnira.item.staff.StaffEvents.SHOT_INTERVAL));
        com.mcmagic.omnira.item.staff.StaffEvents.queue(player,held,spellCooldown>0 || ChaosBeam.active(player)?0:stats.shots()-1,cooldown);
        return InteractionResultHolder.success(held);
    }
    public static int sequenceCooldown(ItemStack grid,int shots,int staffCooldown) {
        if(!(grid.getItem() instanceof CrystalGridItem item)) return staffCooldown;
        GridLogic mode=GridLogic.of(grid);
        int cycle=GridLogic.cycleCooldown(grid);
        if(cycle==0)
            return GridLogic.baseCooldown(grid,staffCooldown);
        ItemStack preview=grid.copy();
        for(int i=0;i<shots;i++) {
            int slot=CrystalGridMenu.next(preview,item.capacity);
            if(slot<0) return staffCooldown;
            GridLogic.advance(preview,slot,item.capacity);
            int next=CrystalGridMenu.next(preview,item.capacity);
            if(mode==GridLogic.REVERSE){
                if(next>=slot)return Math.max(staffCooldown,cycle);
            }else if(next<=slot)return Math.max(staffCooldown,cycle);
        }
        return staffCooldown;
    }
    public static ItemStack nextCrystal(ServerPlayer p){
        var grid=CrystalGridMenu.locate(p,-2);
        if(!(grid.getItem() instanceof CrystalGridItem item))return ItemStack.EMPTY;
        var list=NonNullList.withSize(item.capacity,ItemStack.EMPTY);
        grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(list);
        int slot=CrystalGridMenu.next(grid,item.capacity);
        return slot<0?ItemStack.EMPTY:list.get(slot);
    }
    public static int nextSpellCooldown(ServerPlayer player){
        var grid=CrystalGridMenu.locate(player,-2);if(!(grid.getItem() instanceof CrystalGridItem item))return 0;
        int slot=CrystalGridMenu.next(grid,item.capacity);if(slot<0)return 0;
        var list=NonNullList.withSize(item.capacity,ItemStack.EMPTY);grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(list);
        var pattern=list.get(slot).get(ModDataComponents.SPELL_PATTERN);return pattern!=null&&pattern.worldRotation()?com.mcmagic.omnira.spell.world.WorldRotation.cooldown(player):0;
    }
    public static int castSequence(ServerPlayer player,ItemStack staff,int count) {
        if(!(staff.getItem() instanceof StaffItem)) return 0;
        int successes=castSequenceContents(player,StaffCastContext.capture(player,staff),count,staff);
        if(successes>0)staff.set(ModDataComponents.STAFF_CAST_AT,player.level().getGameTime());
        return successes;
    }
    public static int castSequenceContents(ServerPlayer player,StaffCastContext context,int count,ItemStack carrier) {
        if(ChaosBeam.active(player))return 0;
        ItemStack grid=CrystalGridMenu.locate(player,-2);
        if(!(grid.getItem() instanceof CrystalGridItem item)) {
            player.displayClientMessage(Component.translatable("message.omnira.grid.missing"),true);return 0;
        }
        NonNullList<ItemStack> list=NonNullList.withSize(item.capacity,ItemStack.EMPTY);
        grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(list);
        int successes=0;
        for(int shot=0;shot<count;shot++) {
            int slot=CrystalGridMenu.next(grid,item.capacity);
            if(slot<0) {player.displayClientMessage(Component.translatable("message.omnira.grid.empty"),true);break;}
            ItemStack crystal=list.get(slot);
            var pattern=crystal.get(ModDataComponents.SPELL_PATTERN);
            if(pattern!=null&&pattern.worldRotation()){
                if(!com.mcmagic.omnira.spell.world.WorldRotation.cast(player))break;
                com.mcmagic.omnira.fate.ArcanistFate.completed(player,grid);
                GridLogic.advance(grid,slot,item.capacity);
                com.mcmagic.omnira.progression.BranchProgress.spell(player,grid,slot,CrystalGridMenu.next(grid,item.capacity));successes++;break;
            }
            SpellPayload payload=com.mcmagic.omnira.item.staff.StaffEnhancements.apply(SpellPayload.of(crystal),context.enhancements());
            if(carrier.getItem() instanceof BattleStaffItem && carrier.isEnchanted())payload=payload.fromWeapon(carrier);
            double cost=ManaCosts.cost(com.mcmagic.omnira.spell.AdvancedModifiers.cost(payload,pattern),1,context.reduction());
            if(!player.getData(ModAttachments.MANA).canSpend(cost)) {
                player.displayClientMessage(Component.translatable("message.omnira.mana.insufficient"),true);break;
            }
            if(com.mcmagic.omnira.spell.AdvancedModifiers.solidify(player,crystal)){
                player.setData(ModAttachments.MANA,player.getData(ModAttachments.MANA).spend(cost));
            }else if(pattern!=null && pattern.chaosTheory()){
                if(carrier.isEmpty() || !ChaosBeam.start(player,carrier==player.getOffhandItem()?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND,
                        grid,payload,context.power(),cost,context.stats().rangeMultiplier()))break;
            } else {
                if(!SpellCasting.castFrom(player,grid,pattern,payload,context.power(),
                        new SpellCasting.Modifiers(context.stats().speedMultiplier(),context.stats().rangeMultiplier(),context.stats().selectionBonus()))) {
                    player.displayClientMessage(Component.translatable("message.omnira.crystal.invalid_target"),true);break;
                }
                player.setData(ModAttachments.MANA,player.getData(ModAttachments.MANA).spend(cost));
            }
            GridLogic.advance(grid,slot,item.capacity);
            com.mcmagic.omnira.progression.BranchProgress.spell(player,grid,slot,CrystalGridMenu.next(grid,item.capacity));
            successes++;
            if(ChaosBeam.active(player))break;
        }
        return successes;
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack,ItemStack newStack,boolean slotChanged){
        if(slotChanged)return true;
        var oldCopy=oldStack.copy();var newCopy=newStack.copy();
        oldCopy.remove(ModDataComponents.STAFF_CAST_AT);newCopy.remove(ModDataComponents.STAFF_CAST_AT);
        return !ItemStack.matches(oldCopy,newCopy);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        var assembly=com.mcmagic.omnira.item.staff.StaffAssembly.of(stack);
        boolean details=net.neoforged.fml.loading.FMLEnvironment.dist.isClient() && net.minecraft.client.gui.screens.Screen.hasShiftDown();
        if(details) {
            for(var part:assembly.components()) lines.add(part.getHoverName().copy().withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
            for(var kind:com.mcmagic.omnira.item.staff.StaffPart.SlotKind.values())
                lines.add(Component.translatable("tooltip.omnira.staff.slots."+kind.getSerializedName(),
                        assembly.usedSlots(kind),assembly.slotCapacity(kind)).withStyle(net.minecraft.ChatFormatting.GRAY));
        } else lines.add(Component.translatable("tooltip.omnira.staff.details").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        var stats=assembly.stats();
        if(assembly.tip().is(com.mcmagic.omnira.registry.ModItems.ABYSS_TIP.get()))lines.add(Component.translatable("tooltip.omnira.staff.abyss").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
        if(stats.selectionBonus()>0)lines.add(Component.translatable("tooltip.omnira.staff.selection_bonus",50).withStyle(net.minecraft.ChatFormatting.AQUA));
        if(stats.rangeMultiplier()>1) lines.add(Component.translatable("tooltip.omnira.staff.range").withStyle(net.minecraft.ChatFormatting.AQUA));
        if(stats.speedMultiplier()>1) lines.add(Component.translatable("tooltip.omnira.staff.speed",
                Math.round((stats.speedMultiplier()-1)*100)).withStyle(net.minecraft.ChatFormatting.AQUA));
        lines.add(Component.translatable("tooltip.omnira.staff.base_cycle",stats.shots(),com.mcmagic.omnira.item.staff.StaffPartItem.format(stats.cooldownTicks()/20D)).withStyle(net.minecraft.ChatFormatting.GRAY));
        if(stats.shots()>1) lines.add(Component.translatable("tooltip.omnira.staff.interval","0.3").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.omnira.staff.edit").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
