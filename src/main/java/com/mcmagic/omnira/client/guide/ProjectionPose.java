package com.mcmagic.omnira.client.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

final class ProjectionPose {
    private static ClientSubLevel ship(Level level,BlockPos pos){
        var plot=SubLevelContainer.getContainer(level).getPlot(new ChunkPos(pos));
        return plot!=null && plot.getSubLevel() instanceof ClientSubLevel client ? client : null;
    }
    static Vec3 localLook(Level level,BlockPos base,Vec3 look){
        var ship=ship(level,base);
        return ship==null?look:ship.renderPose().transformNormalInverse(look);
    }
    static void apply(Level level,BlockPos base,Vec3 camera,PoseStack pose){
        var transform=ship(level,base).renderPose();
        var at=transform.transformPosition(Vec3.atBottomCenterOf(base)).subtract(camera);
        pose.translate(at.x,at.y,at.z);
        pose.mulPose(new org.joml.Quaternionf(transform.orientation()));
    }
}
