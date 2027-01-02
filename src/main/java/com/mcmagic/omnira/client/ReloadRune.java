package com.mcmagic.omnira.client;

import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import com.mcmagic.omnira.client.renderer.StellarVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FastColor;

/** Two opposed, stepped arrows around the independently rotating world seed. */
final class ReloadRune {
    private static final int[][] ARC={
        {-5,-1},{-5,0},{-5,1},{-5,2},{-4,3},{-3,4},{-2,5},{-1,5},{0,5},{1,5},{2,5},{3,4},{4,3}
    };
    private static final int[] INK={0xff53ddce,0xff829aff};
    private ReloadRune(){}

    static void draw(PoseStack pose,MultiBufferSource buffers,double time){
        var out=buffers.getBuffer(CrystalGlassLayer.COLOR);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees((float)(-time*1.2%360)));
        pose.scale(.084f,.084f,.084f);
        double pulse=time%48/3;
        for(int side=0;side<2;side++){
            for(int i=0;i<ARC.length;i++){
                float shine=(float)Math.max(0,1-Math.abs(i-pulse)/2.4);
                int color=FastColor.ARGB32.lerp(.68f*shine,INK[side],0xffffffff);
                StellarVisuals.cube(pose,out,ARC[i][0],ARC[i][1],0,.495f,color,1);
            }
            StellarVisuals.cube(pose,out,3,3,0,.495f,INK[side],1);
            StellarVisuals.cube(pose,out,4,4,0,.495f,INK[side],1);
            StellarVisuals.cube(pose,out,2,3,0,.495f,INK[side],1);
            StellarVisuals.cube(pose,out,4,5,0,.495f,INK[side],1);
            StellarVisuals.cube(pose,out,4,2,0,.30f,0xffffd684,1);
            pose.mulPose(Axis.ZP.rotationDegrees(180));
        }
        pose.popPose();
    }
}
