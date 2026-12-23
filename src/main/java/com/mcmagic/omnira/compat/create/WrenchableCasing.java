package com.mcmagic.omnira.compat.create;

import com.mcmagic.omnira.block.CrystalCasingBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Standalone shells use Create's native sneak-wrench dismantling only. */
public final class WrenchableCasing extends CrystalCasingBlock implements IWrenchable {
    public static CrystalCasingBlock make(Properties properties){return new WrenchableCasing(properties);}
    private WrenchableCasing(Properties properties){super(properties);}
    @Override public InteractionResult onWrenched(BlockState state,UseOnContext context){
        return InteractionResult.PASS;
    }
}
