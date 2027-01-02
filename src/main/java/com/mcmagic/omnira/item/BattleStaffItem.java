package com.mcmagic.omnira.item;

import com.mcmagic.omnira.item.staff.StaffAssembly;
import com.mcmagic.omnira.item.staff.StaffPartItem;
import com.mcmagic.omnira.item.staff.StaffPart;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import com.mcmagic.omnira.registry.ModAttributes;
import com.mcmagic.omnira.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import java.util.List;

@EventBusSubscriber(modid="omnira")
public final class BattleStaffItem extends StaffItem {
    private final StaffAssembly.Stats stats;
    private final int runes,enhancements;

    public BattleStaffItem(Properties properties,int damage,float speed,double power,int ticks,int runes,int enhancements){
        // SwordItem adds the tier bonus. Player base attributes are 1 damage and 4 speed.
        super(properties.attributes(SwordItem.createAttributes(Tiers.IRON,damage-1-Tiers.IRON.getAttackDamageBonus(),speed-4)));
        this.runes=runes;this.enhancements=enhancements;
        stats=new StaffAssembly.Stats(power,0,1,ticks,1,1,0);
    }
    public int capacity(StaffPart.SlotKind kind){
        return kind==StaffPart.SlotKind.RUNE?runes:enhancements;
    }
    public StaffAssembly.Stats stats(ItemStack stack){
        double power=stats.power(),range=1,speed=1,reduction=0,cooldownReduction=0;
        for(var upgrade:StaffAssembly.installed(stack)){
            var rune=StaffPart.of(upgrade);
            if(rune==null||rune.upgradeSlot()!=StaffPart.SlotKind.RUNE)continue;
            power+=rune.power();range+=rune.range();speed+=rune.speed();
            reduction+=rune.reduction();cooldownReduction+=rune.cooldownReduction();
        }
        return new StaffAssembly.Stats(power,reduction,stats.shots(),stats.cooldownTicks(),speed,range,cooldownReduction);
    }
    public static void meleeRunes(ItemAttributeModifierEvent event){
        for(var rune:StaffAssembly.installed(event.getItemStack())){
            boolean wide=rune.is(ModItems.WIDE_AREA_RUNE.get());
            if(!wide&&!rune.is(ModItems.SWIFTNESS_RUNE.get()))continue;
            event.replaceModifier(wide?Attributes.ENTITY_INTERACTION_RANGE:Attributes.ATTACK_SPEED,
                    new AttributeModifier(ResourceLocation.fromNamespaceAndPath("omnira",wide?"battle_reach":"battle_speed"),
                            wide?2:.5,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);
        }
    }
    @Override public int getEnchantmentValue(){return Tiers.IRON.getEnchantmentValue();}
    @Override public boolean isEnchantable(ItemStack stack){return !stack.isEnchanted();}
    @Override public boolean canPerformAction(ItemStack stack,net.neoforged.neoforge.common.ItemAbility ability){
        return ability==net.neoforged.neoforge.common.ItemAbilities.SWORD_SWEEP;
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        var upgrades=StaffAssembly.installed(stack);
        for(var kind:StaffPart.SlotKind.values())
            lines.add(Component.translatable("tooltip.omnira.staff.slots."+kind.getSerializedName(),
                    StaffAssembly.usedSlots(upgrades,kind),capacity(kind)).withStyle(ChatFormatting.GRAY));
        for(var upgrade:upgrades)lines.add(upgrade.getHoverName().copy().withStyle(ChatFormatting.DARK_AQUA));
        lines.add(Component.translatable("tooltip.omnira.battle_staff").withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("tooltip.omnira.staff.base_cycle",1,StaffPartItem.format(stats.cooldownTicks()/20D)).withStyle(ChatFormatting.GRAY));
        com.mcmagic.omnira.item.staff.StaffSocket.tooltip(stack,lines);
    }
    @Override public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level,Player player,net.minecraft.world.InteractionHand hand){
        if(player.isShiftKeyDown())return com.mcmagic.omnira.item.staff.StaffSocket.open(player,hand);
        return super.use(level,player,hand);
    }
    @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context){
        var p=context.getPlayer();
        return p!=null&&p.isShiftKeyDown()?use(context.getLevel(),p,context.getHand()).getResult():net.minecraft.world.InteractionResult.PASS;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void melee(LivingIncomingDamageEvent event){
        var source=event.getSource();
        if(source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() instanceof Player player
                && player.getMainHandItem().getItem() instanceof BattleStaffItem)
            event.setAmount((float)(event.getAmount()*player.getAttributeValue(ModAttributes.SPELL_POWER)));
    }
    @SubscribeEvent
    public static void ritualOnly(AttackEntityEvent event){
        if(event.getEntity().getMainHandItem().is(ModItems.DREAM_SHAPING_STAFF.get()))event.setCanceled(true);
    }
}
