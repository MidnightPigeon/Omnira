package com.mcmagic.omnira.compat.kitchen;

import com.mcmagic.omnira.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;
import vectorwing.farmersdelight.common.registry.ModEffects;

final class KitchenFood extends Item {
    private static final String ECHOES="omnira_eel_bites", POPS="omnira_delayed_popcorn";
    enum Dish {
        SPICY("spicy_rune_stew"), SWEET("sweet_rune_stew"), THICK("thick_rune_stew"), CLEAR("clear_rune_stew"),
        EEL("yesterdays_sliced_eel"), POPCORN("unordered_popcorn");
        final String id;
        Dish(String id) { this.id=id; }
    }
    private final Dish dish;
    static void register() {
        for (var dish : Dish.values()) ModItems.ITEMS.register(dish.id, () -> new KitchenFood(dish));
        NeoForge.EVENT_BUS.addListener(KitchenFood::tick);
    }
    private KitchenFood(Dish dish) {
        super(properties(dish));
        this.dish=dish;
    }
    private static Properties properties(Dish dish) {
        var food = new FoodProperties.Builder();
        switch (dish) {
            case EEL -> food.nutrition(3).saturationModifier(1f/3);
            case POPCORN -> food.nutrition(4).saturationModifier(.25f);
            default -> food.nutrition(8).saturationModifier(.375f);
        }
        if (dish != Dish.EEL && dish != Dish.POPCORN) food.usingConvertsTo(Items.BOWL);
        return new Properties().stacksTo(16).food(food.build());
    }
    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        var result=super.finishUsingItem(stack,level,eater);
        if (!(eater instanceof ServerPlayer player)) return result;
        switch (dish) {
            case EEL -> schedule(player,ECHOES,100);
            case POPCORN -> { if (player.getRandom().nextBoolean()) schedule(player,POPS,10); }
            default -> {
                if(dish==Dish.CLEAR)
                    for(var effect:java.util.List.copyOf(player.getActiveEffects()))
                        if(effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL) player.removeEffect(effect.getEffect());
                apply(player,ModEffects.NOURISHMENT,300,0);
                switch(dish) {
                    case SPICY -> apply(player,MobEffects.DAMAGE_BOOST,60,1);
                    case SWEET -> apply(player,MobEffects.REGENERATION,60,1);
                    case THICK -> apply(player,MobEffects.ABSORPTION,120,4);
                    case CLEAR -> apply(player,MobEffects.SATURATION,30,1);
                }
            }
        }
        return result;
    }
    private static void apply(ServerPlayer p, Holder<MobEffect> effect, int seconds, int amplifier) {
        p.addEffect(new MobEffectInstance(effect,20*seconds,amplifier));
    }
    private static void schedule(ServerPlayer p,String key,int delay) {
        var tag=p.getPersistentData();
        int[] previous=tag.getIntArray(key);
        int[] pending=java.util.Arrays.copyOf(previous,previous.length+1);
        pending[previous.length]=delay;
        tag.putIntArray(key,pending);
    }
    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        advance(p,ECHOES);
        advance(p,POPS);
    }
    private static void advance(ServerPlayer p,String key) {
        var tag=p.getPersistentData();
        if (!tag.contains(key)) return;
        int[] pending=tag.getIntArray(key);
        int kept=0;
        for(int ticks:pending) {
            if(ticks>1) pending[kept++]=ticks-1;
            else if(key.equals(ECHOES)) {
                p.getFoodData().eat(3,1f/3);
                p.level().playSound(null,p.blockPosition(),SoundEvents.GENERIC_EAT,SoundSource.PLAYERS,.35f,1.2f);
            } else {
                int rgb=net.minecraft.util.Mth.hsvToRgb(p.getRandom().nextFloat(),.7f,1f);
                var color=new Vector3f((rgb>>16 & 255)/255f,(rgb>>8 & 255)/255f,(rgb & 255)/255f);
                p.serverLevel().sendParticles(new DustParticleOptions(color,.8f),p.getX(),p.getY()+p.getBbHeight()+.25,p.getZ(),18,.17,.15,.17,.04);
                p.level().playSound(null,p.blockPosition(),SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,SoundSource.PLAYERS,.55f,1.3f);
            }
        }
        if(kept==0) tag.remove(key);
        else tag.putIntArray(key,kept==pending.length?pending:java.util.Arrays.copyOf(pending,kept));
    }
}
