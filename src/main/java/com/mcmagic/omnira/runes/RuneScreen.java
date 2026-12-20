package com.mcmagic.omnira.runes;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import com.mcmagic.omnira.client.renderer.CrystalGlassLayer;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

final class RuneScreen extends AbstractContainerScreen<RuneMenu> {
    private boolean dragging,holding,finished;
    private double angle;
    RuneScreen(RuneMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);
        imageWidth=imageHeight=210;
        dragging=menu.portable;
    }
    private void send(int id){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private double x(int i){return width/2+(65*Math.cos(angle+i*2*Math.PI/7));}
    private double y(int i){return height/2+(65*Math.sin(angle+i*2*Math.PI/7));}
    private static boolean hit(double dx,double dy){return dx*dx+dy*dy<=225;}
    private int at(double mx,double my){
        for(int i=0;i<7;i++)if(hit(mx-x(i),my-y(i)))return i;
        return -1;
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(menu.portable)return true;
        if(hit(mx-width/2,my-height/2)){
            if(button==1){dragging=holding=false;send(RuneMenu.CLEAR);}
            else if(button==0){
                if(menu.selected()<0)dragging=true;
                else {holding=true;send(RuneMenu.START);}
            }
        }else if(button==0&&at(mx,my)>=0)send(RuneMenu.TAKE+at(mx,my));
        return true;
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(finished||button!=(menu.portable?1:0))return true;
        if(dragging&&at(mx,my)>=0)send(at(mx,my));
        if(holding)send(RuneMenu.STOP);
        dragging=holding=false;
        if(menu.portable){finished=true;onClose();}
        return true;
    }
    @Override public void containerTick(){
        super.containerTick();
        var win=minecraft.getWindow();
        int button=menu.portable?1:0;
        if((dragging||holding)&&GLFW.glfwGetMouseButton(win.getWindow(),button)==GLFW.GLFW_RELEASE)
            mouseReleased(minecraft.mouseHandler.xpos()*width/win.getScreenWidth(),
                minecraft.mouseHandler.ypos()*height/win.getScreenHeight(),button);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        int cx=width/2,cy=height/2;
        if(!menu.portable)super.renderBackground(g,mx,my,partial);
        angle=-Util.getMillis()*.000085;
        int hover=at(mx,my),chosen=menu.selected();
        int tint=chosen>=0?RuneClient.COLORS[chosen]:0xb1f5ff;
        RuneDial dial=new RuneDial(g);
        dial.face(cx,cy,menu.portable);
        for(int i=0;i<7;i++)dial.line(x(i),y(i),x(i+1),y(i+1),1.1,0xffa3cad7);
        if(dragging||chosen>=0){
            double u=dragging?mx:x(chosen),v=dragging?my:y(chosen);
            dial.line(cx,cy,u,v,4,0x48000000|tint);
            dial.line(cx,cy,u,v,1.4,0xff000000|tint);
        }
        for(int i=0;i<7;i++)dial.socket(x(i),y(i),RuneClient.COLORS[i],i==hover,i==chosen,menu.count(i)>0);
        dial.progress(cx,cy,menu.progress(),0xff000000|tint);
        g.flush();
        var pose=g.pose();
        for(int i=0;i<7;i++){
            var stack=RuneOrbs.RUNES.get(i).get().getDefaultInstance();
            pose.pushPose();
            pose.translate(x(i),y(i),0);
            g.renderItem(stack,-8,-8);
            if(menu.count(i)>0)g.renderItemDecorations(font,stack,-8,-8,Integer.toString(menu.count(i)));
            pose.popPose();
        }
        g.flush();
        pose.pushPose();
        pose.translate(cx,cy,150);
        pose.scale(40,-40,40);
        var buffers=minecraft.renderBuffers().bufferSource();
        RuneCluster.draw(pose,buffers,1,menu.lowMana()?0xff2536:tint,dragging||chosen>=0||menu.lowMana());
        buffers.endBatch(CrystalGlassLayer.COLOR);
        pose.popPose();
        if(menu.lowMana())g.drawCenteredString(font,Component.translatable("message.omnira.mana.insufficient"),cx,cy+25,0xffff8181);
        if(hover>=0)g.renderTooltip(font,RuneOrbs.RUNES.get(hover).get().getDescription(),mx,my);
    }
}
