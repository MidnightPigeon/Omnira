package com.mcmagic.omnira.client.hud;

import com.mcmagic.omnira.item.GridLogic;
import com.mcmagic.omnira.registry.ModDataComponents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class GridLogicDisplay {
    private static final ResourceLocation SHEET=ResourceLocation.parse("omnira:textures/gui/grid_logic.png");
    private static final int[] COLORS={0xffffce81,0xffa7eeab,0xffd6a4ff,0xff80e0ff,0xffff9fae,0xffa8b9ff};
    private double snake,origin,destination;
    private float started,lastTime=-100,castTime=-100;
    private int lastCast;
    private GridLogic previous;

    public void draw(GuiGraphics g,ItemStack grid,List<ItemStack> slots,int next,float time){
        var mode=GridLogic.of(grid);
        int casts=grid.getOrDefault(ModDataComponents.GRID_CAST_NUMBER,0);
        boolean reset=previous!=mode || time-lastTime>3 || time<lastTime;
        previous=mode;lastTime=time;
        if(mode==null)return;
        if(!reset && casts!=lastCast)castTime=time;
        if(reset)castTime=time-100;
        lastCast=casts;
        switch(mode){
            case REVERSE -> {
                double target=Math.max(0,next)*360.0/slots.size();
                if(reset){snake=origin=destination=target;started=time;}
                float t=Mth.clamp((time-started)/6,0,1);
                snake=origin-Mth.positiveModulo(origin-destination,360.0)*t*t*(3-2*t);
                if(target!=destination){origin=snake;destination=target;started=time;}
                tile(g,Math.floorMod((int)Math.round(snake/3),120));
            }
            case RETURN -> tile(g,GridLogic.returning(grid)?121:120);
            case REPEAT -> {
                int phase=(int)((time-castTime)*1.2);
                int frame=switch(phase){case 0,4 -> 123;case 1,3 -> 124;case 2 -> 125;default -> 122;};
                tile(g,frame);
            }
            case UNORDERED -> {
                boolean active=Integer.bitCount(GridLogic.occupied(slots))>=GridLogic.SHUFFLE_MIN_SPELLS;
                tile(g,active?126:127);
                long seed=GridLogic.round(grid);
                for(int i=0;i<slots.size();i++){
                    if(!com.mcmagic.omnira.menu.CrystalGridMenu.isCrystal(slots.get(i)))continue;
                    double a=i*Math.PI*2/slots.size();
                    int x=x(a),y=y(a);
                    boolean lit=active && GridLogic.used(slots.get(i),seed);
                    int color=lit?COLORS[Math.floorMod(GridLogic.rank(seed,i),COLORS.length)]:0xff687682;
                    g.fill(x-2,y,x+3,y+1,color);g.fill(x,y-2,x+1,y+3,color);
                    if(lit)g.fill(x,y,x+1,y+1,0xfffff8ed);
                }
            }
        }
    }
    private static int x(double angle){return (int)Math.round(Math.sin(angle)*22);}
    private static int y(double angle){return -(int)Math.round(Math.cos(angle)*22);}
    private static void tile(GuiGraphics g,int frame){
        g.blit(SHEET,-24,-24,(frame%16)*48f,(frame/16)*48f,48,48,768,384);
    }
}
