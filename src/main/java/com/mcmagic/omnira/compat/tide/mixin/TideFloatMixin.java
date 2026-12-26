package com.mcmagic.omnira.compat.tide.mixin;
import com.li64.tide.registries.entities.misc.fishing.*;
import com.li64.tide.data.rods.CustomRodManager;
import com.mcmagic.omnira.space.sea.StarlightContent;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value=TideFishingBobberLayer.class,remap=false)
abstract class TideFloatMixin {
    @Unique private static final ModelResourceLocation omnira$model=ModelResourceLocation.standalone(ResourceLocation.parse("omnira:item/starlight_float"));
    @Inject(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/li64/tide/registries/entities/misc/fishing/TideFishingHook;FFFFFF)V",at=@At("HEAD"),cancellable=true)
    private void omnira$float(PoseStack pose, MultiBufferSource buffers,int light,TideFishingHook hook,
            float a,float b,float c,float d,float e,float f,CallbackInfo ci){
        if(!hook.getRod().is(StarlightContent.ROD.get())||CustomRodManager.hasBobber(hook.getRod()))return;
        ci.cancel();
        var mc=Minecraft.getInstance();
        pose.pushPose();
        // Undo the inverted axes inherited from Tide’s entity layer.
        pose.scale(-1,-1,1);
        pose.translate(0,.25 - 1.13 * 1.2 / 16,0);
        pose.scale(1.2F,1.2F,1.2F);
        pose.translate(-.5,-.5,-.5);
        mc.getItemRenderer().renderModelLists(mc.getModelManager().getModel(omnira$model),ItemStack.EMPTY,
                LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,pose,buffers.getBuffer(Sheets.cutoutBlockSheet()));
        pose.popPose();
    }
}
