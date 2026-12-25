package com.mcmagic.omnira.compat.sable.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mcmagic.omnira.compat.SableZeroMass;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Sable saves the raw self tracker, bypassing the rigid-body fallback.
@Mixin(targets="dev.ryanhcode.sable.sublevel.storage.serialization.SubLevelSerializer",remap=false)
abstract class ZeroMassSaveMixin {
    @ModifyExpressionValue(method="serialize",at=@At(value="INVOKE",
        target="Ldev/ryanhcode/sable/api/physics/mass/MassTracker;getCenterOfMass()Lorg/joml/Vector3dc;"),require=0)
    private static Vector3dc omnira$saveCenter(Vector3dc center,ServerSubLevel ship){
        if(center!=null||ship.getSelfMassTracker().getMass()!=0)return center;
        return new SableZeroMass().refresh(ship).getCenterOfMass();
    }
}
