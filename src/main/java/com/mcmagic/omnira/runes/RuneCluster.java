package com.mcmagic.omnira.runes;
import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import com.mcmagic.omnira.client.renderer.StellarVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FastColor;

/** Three free-standing block glyphs around a floating seed. One cell is 1/12 of the item. */
final class RuneCluster {
    private static final String[][] MARKS={
        {"##..#",".#..#",".####",".#...",".##.."},
        {"..##.",".##..",".#.#.",".###.","...#."},
        {".###.",".#...","##.##",".###.",".#..."}
    };
    private static final int[] INKS={0x77e3ed,0xccacff,0x92baff};
    private static int mix(int a,int b,float f){
        return FastColor.ARGB32.lerp(f,a|0xff000000,b|0xff000000);
    }
    static void draw(PoseStack pose,MultiBufferSource buffers,float size,int tint,boolean lit){
        var out=buffers.getBuffer(CrystalGlassLayer.COLOR);
        double t=Util.getMillis()*.001;
        float s=size/12;
        pose.pushPose();
        pose.scale(s,s,s);
        pose.mulPose(Axis.YP.rotation((float)((t*.55)%(2*Math.PI))));
        pose.mulPose(Axis.XP.rotationDegrees(12));
        for(int i=0;i<3;i++){
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i*120));
            pose.translate(0,.75*Math.sin(t*1.55+i*2.094),3.25);
            int base=lit?tint:INKS[i];
            for(int row=0;row<5;row++)for(int col=0;col<5;col++){
                if(MARKS[i][row].charAt(col)!='#')continue;
                int rgb=mix(base,0xffffff,(4-row)*.085f+(lit?.16f:0));
                StellarVisuals.cube(pose,out,col-2,2-row,0,.5f,rgb,1);
            }
            pose.popPose();
        }
        int seed=lit?mix(tint,0xffffff,.58f):0xffdf98;
        pose.mulPose(Axis.YP.rotation((float)((t*1.35)%(2*Math.PI))));
        StellarVisuals.cube(pose,out,0,0,0,1,seed,1);
        StellarVisuals.cube(pose,out,0,4.25f,0,.55f,seed,1);
        StellarVisuals.cube(pose,out,0,-4.25f,0,.55f,seed,1);
        pose.popPose();
    }
}
