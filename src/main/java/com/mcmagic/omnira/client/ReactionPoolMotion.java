package com.mcmagic.omnira.client;

/** Per-pool render state. All distances are local, including on moving structures. */
final class ReactionPoolMotion {
    static final int MOTES=24;
    private static final int[] COLORS={
        0xFF79F5FF,0xFFFFBC66,0xFFD391FF,0xFF8FFFAD,0xFFFF7798,0xFF829EFF,
        0xFFFFED81,0xFF41D1A8,0xFFFCB7FF,0xFF63ACFF,0xFFFF8852,0xFFB7EA59,
        0xFFCEEFFF,0xFFBA81EB,0xFFEC597C,0xFF6FDBAD,0xFFABB8FF,0xFFEAD0A0,
        0xFF62CEE7,0xFFF392BD,0xFFA3F3CA,0xFFFC9A83,0xFFCEB8FF,0xFFEFF7BA
    };
    double last,phase,left,right;
    boolean initialized;
    private double height,spread,blend=1;
    private int count;
    private int[] from,to;

    double advance(double time,boolean powered,int reactions){
        boolean snap=!initialized||time<last||time-last>40;
        double dt=snap?0:time-last;
        height=snap?(powered?1:0):step(height,powered,dt/14);
        boolean active=powered&&reactions>0;
        spread=snap?(active?1:0):step(spread,active,dt/10);
        blend=Math.min(1,blend+dt/8);
        // Keep the last palette until the final lights have returned to the orb.
        if(active&&count!=reactions){
            if(to==null){from=new int[MOTES];to=new int[MOTES];}
            for(int j=0;j<MOTES;j++){
                from[j]=color(j);
                to[j]=COLORS[j%reactions];
            }
            blend=count==0||snap||spread==0?1:0;
            count=reactions;
        }else if(!active&&spread==0)count=0;
        last=time;
        initialized=true;
        return dt;
    }
    private static double step(double v,boolean up,double amount){
        return Math.clamp(v+(up?amount:-amount),0,1);
    }
    private static double smooth(double v){return v*v*(3-2*v);}
    double lift(double time){
        // Tiny clearance keeps the two translucent contact faces distinct.
        return (-1.98+smooth(height)*(2.33+.32*Math.sin(time*.055)))/16;
    }
    double expansion(){return smooth(spread);}
    int color(int i){
        if(blend>=1)return to[i];
        double t=smooth(blend);
        return 0xFF000000|channel(i,16,t)|channel(i,8,t)|channel(i,0,t);
    }
    private int channel(int i,int shift,double t){
        int a=from[i]>>shift&255,b=to[i]>>shift&255;
        return (int)Math.round(a+(b-a)*t)<<shift;
    }
}
