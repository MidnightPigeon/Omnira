package com.mcmagic.omnira.runes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

/** One GUI batch, including subpixel edges and the seven moving bezels. */
final class RuneDial {
    private static final double TAU=2*Math.PI;
    private static final int GOLD=0xffefd39c, ICE=0xffb6e2ee;
    private final VertexConsumer out;
    private final Matrix4f matrix;
    private final double feather=1.0/Minecraft.getInstance().getWindow().getGuiScale();
    RuneDial(GuiGraphics g){
        g.flush();
        matrix=g.pose().last().pose();
        out=Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.gui());
    }
    private void v(double x,double y,int color){
        out.addVertex(matrix,(float)x,(float)y,0).setColor(color);
    }
    void line(double x,double y,double u,double b,double width,int color){
        double length=Math.max(.001,Math.hypot(u-x,b-y));
        double k=Math.max(.02,(width-feather)*.5)/length,dx=(b-y)*k,dy=(x-u)*k;
        v(x+dx,y+dy,color);v(x-dx,y-dy,color);v(u-dx,b-dy,color);v(u+dx,b+dy,color);
        double ex=dx+(b-y)*feather/length,ey=dy+(x-u)*feather/length;
        int clear=color&0xffffff;
        v(x+ex,y+ey,clear);v(x+dx,y+dy,color);v(u+dx,b+dy,color);v(u+ex,b+ey,clear);
        v(x-dx,y-dy,color);v(x-ex,y-ey,clear);v(u-ex,b-ey,clear);v(u-dx,b-dy,color);
    }
    private void arc(double x,double y,double r,double R,double start,double span,int inner,int outer){
        int n=Math.max(2,(int)Math.ceil(span*Math.sqrt(R*3/feather)));
        double a=Math.cos(start),b=Math.sin(start);
        for(int j=1;j<=n;j++){
            double theta=start+span*j/n,c=Math.cos(theta),d=Math.sin(theta);
            v(x+a*r,y+b*r,inner);v(x+c*r,y+d*r,inner);
            v(x+c*R,y+d*R,outer);v(x+a*R,y+b*R,outer);
            a=c;b=d;
        }
    }
    private void ring(double x,double y,double r,double w,int color){
        double fade=Math.min(w,feather),inner=r-w+fade*.5,outer=r-fade*.5;
        arc(x,y,inner-fade,inner,0,TAU,color&0xffffff,color);
        if(outer>inner)arc(x,y,inner,outer,0,TAU,color,color);
        arc(x,y,outer,outer+fade,0,TAU,color,color&0xffffff);
    }
    void face(int x,int y,boolean portable){
        if(!portable){
            arc(x,y,0,105,0,TAU,0xff41627a,0xff192c46);
            ring(x,y,105,2,0xffa8cfdc);
            ring(x,y,103,1,0xff64869f);
            ring(x,y,100,.7,GOLD);
            ring(x,y,84,1,0xff638299);
            arc(x,y,36,83,0,TAU,0x005daace,0x385daace);
        }else{
            arc(x,y,85,100,0,TAU,0x90223a52,0xb41d2945);
            ring(x,y,100,1,GOLD);
        }
        ring(x,y,86,.8,ICE);
        for(int i=0;i<28;i++){
            double a=TAU*i/28,dx=Math.cos(a),dy=Math.sin(a);
            int col=i%4==0?GOLD:ICE;
            double u=x+93*dx,b=y+93*dy;
            line(u-3*dx,b-3*dy,u+3*dx,b+3*dy,1.2,col);
            for(int side:new int[]{-1,1}){
                double tx=side*dy*2.8,ty=-side*dx*2.8;
                line(u+3*dx,b+3*dy,u+tx,b+ty,1,col);
                if(i%4==0||i%4==2)line(u+tx,b+ty,u-3*dx,b-3*dy,1,col);
                if(i%4==1)line(u+tx,b+ty,u+tx+3*dx,b+ty+3*dy,1,col);
            }
            a+=TAU/56;
            for(int k=-1;k<=1;k++){
                double c=Math.cos(a+k*.027),s=Math.sin(a+k*.027);
                line(x+c*(k==0?90:93),y+s*(k==0?90:93),x+c*96,y+s*96,.95,k==0?GOLD:0x887db5cd);
            }
        }
    }
    void socket(double x,double y,int rgb,boolean hover,boolean selected,boolean ready){
        int col=0xff000000|rgb;
        if(hover||selected)arc(x,y,15,21,0,TAU,0x99000000|rgb,rgb);
        arc(x,y,0,15,0,TAU,0xff405772,0xff152638);
        ring(x,y,15,1.1,hover||selected?col:ICE);
        ring(x,y,12.7,.7,0xff779bae);
        for(int i=0;i<4;i++){
            double a=TAU*i/4;
            arc(x,y,15.5,16.5,a-.37,.74,GOLD,GOLD);
            double u=x+16*Math.cos(a),b=y+16*Math.sin(a);
            line(u,b-1.45,u,b+1.45,2.8,selected?col:GOLD);
        }
        if(ready)ring(x,y,11.5,1.4,col);
        if(hover)arc(x,y,0,13,0,TAU,rgb,0x80000000|rgb);
    }
    void progress(int x,int y,int ticks,int color){
        if(ticks>0)arc(x,y,24,26,-Math.PI/2,TAU*ticks/RuneOrbs.DURATION,color,color);
    }
}
