package com.mcmagic.omnira.item.staff;

import com.mcmagic.omnira.item.*;
import com.mcmagic.omnira.menu.ArquebusMenu;
import com.mcmagic.omnira.registry.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Supplier;
import static com.mcmagic.omnira.registry.ModItems.*;

public final class StaffSocket {
    public enum Core {
        EARTH(EARTH_MICROCORE), WATER(WATER_MICROCORE), FIRE(FIRE_MICROCORE),
        AIR(AIR_MICROCORE), LIGHT(LIGHT_MICROCORE), DARK(DARK_MICROCORE),
        TIME(TIME_MICROCORE), SPACE(SPACE_MICROCORE), OMNI(OMNI_MICROCORE);
        private final Supplier<? extends net.minecraft.world.item.Item> item;
        Core(Supplier<? extends net.minecraft.world.item.Item> item){this.item=item;}
        public static Core of(ItemStack stack){
            if(!stack.isEmpty())for(var c:values())if(stack.is(c.item.get()))return c;
            return null;
        }
    }
    public static boolean supports(ItemStack staff){
        return staff.getItem() instanceof BattleStaffItem || staff.is(DREAM_SHAPING_STAFF.get());
    }
    public static boolean accepts(ItemStack staff,ItemStack input){
        return staff.getItem() instanceof BattleStaffItem ? Core.of(input)!=null :
                staff.is(DREAM_SHAPING_STAFF.get()) && input.is(DreamContent.DREAM_CRYSTAL_BEDROCK.get().asItem());
    }
    public static Core core(ItemStack staff){
        return staff.getItem() instanceof BattleStaffItem?Core.of(ArcaneArquebusItem.crystal(staff)):null;
    }
    public static InteractionResultHolder<ItemStack> open(Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(!player.level().isClientSide){
            int slot=hand==InteractionHand.MAIN_HAND?player.getInventory().selected:40;
            player.openMenu(new SimpleMenuProvider((id,inv,p)->ArquebusMenu.sword(id,inv,slot),stack.getHoverName()),buf->buf.writeInt(slot));
        }
        return InteractionResultHolder.success(stack);
    }
    public static void tooltip(ItemStack stack,java.util.List<net.minecraft.network.chat.Component> lines){
        var content=ArcaneArquebusItem.crystal(stack);
        if(!content.isEmpty())lines.add(content.getHoverName().copy().withStyle(net.minecraft.ChatFormatting.AQUA));
        lines.add(net.minecraft.network.chat.Component.translatable("tooltip.omnira.staff.socket").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
