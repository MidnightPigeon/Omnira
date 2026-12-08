package com.mcmagic.omnira.spell;

import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** A line keeps its locked nodes and only the flight path after the most recent contact. */
public final class EtchingTrail {
    private final List<Vec3> anchors=new ArrayList<>();
    private final List<Vec3> bends=new ArrayList<>();
    private Vec3 lastSample;

    public EtchingTrail(Vec3 origin){connect(origin);}

    public void connect(Vec3 point){
        anchors.add(point);
        bends.clear();
        lastSample=point;
    }

    /** The final two points delimit one network interval for client interpolation. */
    public List<Vec3> sample(Vec3 tip){
        var points=new ArrayList<>(anchors);
        points.addAll(bends);
        points.add(lastSample);
        points.add(tip);
        var preceding=bends.isEmpty()?anchors.getLast():bends.getLast();
        var incoming=lastSample.subtract(preceding);
        var outgoing=tip.subtract(lastSample);
        if(incoming.lengthSqr()>1.e-10 && outgoing.lengthSqr()>1.e-10 &&
                (incoming.dot(outgoing)<=0 || incoming.cross(outgoing).lengthSqr()>1.e-8*incoming.lengthSqr()*outgoing.lengthSqr())){
            bends.add(lastSample);
        }
        lastSample=tip;
        return points;
    }
}
