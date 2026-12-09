package com.mcmagic.omnira.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.*;

public final class PopcornRenderer extends BlockEntityWithoutLevelRenderer {
    public static final java.util.List<ModelResourceLocation> PARTS = java.util.List.of(
            CrystalGridRenderer.part("unordered_popcorn","pile"),
            CrystalGridRenderer.part("unordered_popcorn","cream"),
            CrystalGridRenderer.part("unordered_popcorn","pink"));
    public PopcornRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels()); }
    @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        var mc=Minecraft.getInstance();
        double ticks=mc.level==null?0:mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false);
        var vertices=buffers.getBuffer(Sheets.solidBlockSheet());
        StaticModelQuads.draw(mc.getModelManager().getModel(PARTS.get(0)),pose,vertices,light,overlay);
        for(int i=1;i<=2;i++) {
            double phase=(ticks+(i==1?0:27))%(i==1?48:67);
            double hop=phase<12?Math.sin(Math.PI*phase/12):0;
            pose.pushPose();
            pose.translate(i==1?.35:.66,.57+hop*.17,i==1?.50:.64);
            pose.mulPose(Axis.ZP.rotationDegrees((float)(hop*(i==1?18:-23))));
            StaticModelQuads.draw(mc.getModelManager().getModel(PARTS.get(i)),pose,vertices,light,overlay);
            pose.popPose();
        }
    }
}
