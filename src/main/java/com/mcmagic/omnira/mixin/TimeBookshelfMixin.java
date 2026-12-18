package com.mcmagic.omnira.mixin;

import com.mcmagic.omnira.registry.TimeNatureContent;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.EnchantingTableBlock;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(EnchantmentMenu.class)
abstract class TimeBookshelfMixin {
    @Shadow @Final private ContainerLevelAccess access;

    @ModifyArg(method = "getEnchantmentList", index = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"))
    private Stream<Holder<Enchantment>> omnira$includeTreasure(Stream<Holder<Enchantment>> ordinary) {
        return access.evaluate((level, pos) -> {
            for (var offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                if (!level.getBlockState(pos.offset(offset)).is(TimeNatureContent.BOOKSHELF.get())
                        || !EnchantingTableBlock.isValidBookShelf(level, pos, offset)) continue;
                var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
                var treasure = registry.getTag(EnchantmentTags.TREASURE).stream()
                        .flatMap(tag -> tag.stream()).filter(entry -> !entry.is(EnchantmentTags.CURSE));
                return Stream.concat(ordinary, treasure).distinct();
            }
            return ordinary;
        }, ordinary);
    }
}
