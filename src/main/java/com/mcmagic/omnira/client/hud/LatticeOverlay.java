package com.mcmagic.omnira.client.hud;

import com.mcmagic.omnira.item.CrystalGridItem;
import com.mcmagic.omnira.mana.SpacetimeBlink;
import com.mcmagic.omnira.mana.Affinity;
import com.mcmagic.omnira.menu.CrystalGridMenu;
import com.mcmagic.omnira.mana.ManaCosts;
import com.mcmagic.omnira.registry.*;
import com.mcmagic.omnira.spell.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Quiet spell-chain HUD: shape glyphs replace indistinguishable crystal item icons. */
public final class LatticeOverlay {
    private static final GridLogicDisplay PLUGIN_DISPLAY=new GridLogicDisplay();
    private LatticeOverlay() {}
    private static boolean blinkVisible(net.minecraft.world.entity.player.Player player){
        return com.mcmagic.omnira.item.staff.StaffSocket.core(player.getMainHandItem())==null && SpacetimeBlink.staff(player.getMainHandItem())
                && player.getData(ModAttachments.MANA).affinity()==Affinity.SPACETIME.ordinal();
    }
    static boolean dragHandleContains(double dx,double dy,float scale){
        var mc=Minecraft.getInstance();
        var player=mc.player;
        if(player==null || mc.options.hideGui || !player.isAlive() || player.isSpectator())return false;
        if(blinkVisible(player) && Math.max(Math.abs(dx),Math.abs(dy))<=7*scale)return true;
        return Math.hypot(dx,dy)<=38*scale
                && (SpacetimeBlink.staff(player.getMainHandItem()) || SpacetimeBlink.staff(player.getOffhandItem()))
                && CrystalGridMenu.locate(player,-2).getItem() instanceof CrystalGridItem;
    }
    public static void render(GuiGraphics g,DeltaTracker delta) {
        if(Minecraft.getInstance().screen==null)draw(g,delta);
    }
    static void draw(GuiGraphics g,DeltaTracker delta){
        var mc=Minecraft.getInstance();
        var player=mc.player;
        if(player==null || mc.options.hideGui || !player.isAlive() || player.isSpectator()) return;
        ItemStack staff=SpacetimeBlink.staff(player.getMainHandItem())?player.getMainHandItem():player.getOffhandItem();
        if(!SpacetimeBlink.staff(staff))return;
        boolean blink=blinkVisible(player);
        ItemStack grid=CrystalGridMenu.locate(player,-2);
        if(!blink && !(grid.getItem() instanceof CrystalGridItem))return;
        var stats=staff.getItem() instanceof com.mcmagic.omnira.item.IndustrialWheelItem?com.mcmagic.omnira.item.IndustrialWheelItem.stats(staff):com.mcmagic.omnira.item.staff.StaffAssembly.statsFor(staff);
        var center=ManaHudPosition.gridCenter(g.guiWidth(),g.guiHeight());
        float scale=ManaHudPosition.gridScale(g.guiWidth(),g.guiHeight());
        g.pose().pushPose();
        try{
        g.pose().translate(center.x(),center.y(),0);
        g.pose().scale(scale,scale,1);
        int cx=0,cy=0,radius=32;
        if(blink){
            float cooldown=player.getCooldowns().getCooldownPercent(staff.getItem(),delta.getGameTimeDeltaPartialTick(false));
            blinkGlyph(g,cx,cy,cooldown,player.getData(ModAttachments.MANA).canSpend(com.mcmagic.omnira.mana.SpacetimeBlink.manaCost(CastAttributes.reduction(player,stats.reduction()))));
        }
        if(!(grid.getItem() instanceof CrystalGridItem item)) return;
        NonNullList<ItemStack> stacks=NonNullList.withSize(item.capacity,ItemStack.EMPTY);
        grid.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(stacks);
        int next=com.mcmagic.omnira.item.GridLogic.next(grid,stacks);
        int second=-1;
        if(next>=0 && stats.shots()>1) {
            ItemStack preview=grid.copy();
            com.mcmagic.omnira.item.GridLogic.advance(preview,next,item.capacity);
            second=CrystalGridMenu.next(preview,item.capacity);
        }
        // Hollow stepped circle, with no panel obscuring the world.
        var logic=com.mcmagic.omnira.item.GridLogic.of(grid);
        if(logic!=com.mcmagic.omnira.item.GridLogic.RETURN && logic!=com.mcmagic.omnira.item.GridLogic.UNORDERED)for(int i=0;i<24;i++) {
            double a=i*Math.PI/12,b=(i+1)*Math.PI/12;
            line(g,cx+(int)Math.round(Math.sin(a)*22),cy-(int)Math.round(Math.cos(a)*22),
                    cx+(int)Math.round(Math.sin(b)*22),cy-(int)Math.round(Math.cos(b)*22),0x506F8595);
        }
        float ticks=player.tickCount+delta.getGameTimeDeltaPartialTick(false);
        PLUGIN_DISPLAY.draw(g,grid,stacks,next,ticks);
        for(int i=0;i<item.capacity;i++) {
            double a=i*Math.PI*2/item.capacity,b=(i+1)*Math.PI*2/item.capacity;
            int x=cx+(int)Math.round(Math.sin(a)*radius),y=cy-(int)Math.round(Math.cos(a)*radius);
            int nx=cx+(int)Math.round(Math.sin(b)*radius),ny=cy-(int)Math.round(Math.cos(b)*radius);
            line(g,x,y,nx,ny,0x806F8595);
            int ax=(x+nx)/2,ay=(y+ny)/2;
            double direction=Math.atan2(ny-y,nx-x);
            if(logic==null)for(double offset:new double[]{-.7,.7}) line(g,ax,ay,
                    ax-(int)Math.round(Math.cos(direction+offset)*3),ay-(int)Math.round(Math.sin(direction+offset)*3),0xB0B5BBC7);
        }
        for(int i=0;i<item.capacity;i++) {
            double a=i*Math.PI*2/item.capacity;
            int x=cx+(int)Math.round(Math.sin(a)*radius),y=cy-(int)Math.round(Math.cos(a)*radius);
            var pattern=stacks.get(i).get(ModDataComponents.SPELL_PATTERN);
            if(pattern==null) {if(logic!=null && logic.disablesSlot(i))g.fill(x-5,y-5,x+5,y+5,0x78828893);g.fill(x-1,y-1,x+1,y+1,0x807A7C87);continue;}
            if(i==next || i==second) {
                int color=i==next?0xFFF4E4AA:0xFF9BABA8;
                line(g,x-6,y-6,x+5,y-6,color);line(g,x-6,y+5,x+5,y+5,color);
                line(g,x-6,y-6,x-6,y+5,color);line(g,x+5,y-6,x+5,y+5,color);
            }
            glyph(g,x-4,y-4,pattern,i==next?255:175,ticks);
            ElementBadge.draw(g,x+2,y+2,pattern,stacks.get(i).getOrDefault(ModDataComponents.SPELL_PAYLOAD,SpellPayload.EMPTY));
            if(logic!=null && logic.disablesSlot(i))g.fill(x-5,y-5,x+5,y+5,0x78828893);
        }
        if(next<0) return;
        var crystal=stacks.get(next);
        var pattern=crystal.get(ModDataComponents.SPELL_PATTERN);
        Component label=patternLabel(pattern);
        text(g,label,cx,cy+44,86);
        var payload=SpellPayload.of(crystal);
        var keywords=Component.empty();
        java.util.List<String> keys=payload.keywords().isEmpty()
                ?payload.effects().stream().map(effect->effect.utility()?effect.operation():effect.healing()?"healing":"harm").toList()
                :payload.visibleKeywords();
        for(String key:keys) {
            if(!keywords.getSiblings().isEmpty()) keywords.append(" · ");
            keywords.append(Component.translatable("spell_component.omnira."+key));
        }
        text(g,keywords.withStyle(style->style.withColor(0xDED4BD)),cx,cy+55,86);
        double reduction=CastAttributes.reduction(player,stats.reduction());
        double cost=ManaCosts.cost(com.mcmagic.omnira.spell.AdvancedModifiers.cost(payload,pattern),1,reduction);
        String number=number(cost);
        if(pattern!=null&&pattern.worldRotation())number=Component.translatable("hud.omnira.world_rotation.all_mana").getString();
        if(second>=0&&(pattern==null||!pattern.worldRotation())) number+=" + "+number(ManaCosts.cost(com.mcmagic.omnira.spell.AdvancedModifiers.cost(SpellPayload.of(stacks.get(second)),stacks.get(second).get(ModDataComponents.SPELL_PATTERN)),1,reduction));
        text(g,Component.translatable("hud.omnira.chain.cost",number)
                .withStyle(s->s.withColor(player.getData(com.mcmagic.omnira.registry.ModAttachments.MANA).canSpend(cost)?0xDDDEE5:0xF08B8B)),cx,cy+66,86);
        if(second>=0) {
            var following=stacks.get(second).get(ModDataComponents.SPELL_PATTERN);
            text(g,patternLabel(following).copy().withStyle(s->s.withColor(0xAAB8BF)),cx,cy-46,86);
        }
        }finally{g.pose().popPose();}
    }
    // Each illuminated row marks recovered cooldown; the two halves share the mana bar palette.
    private static void blinkGlyph(GuiGraphics g,int x,int y,float cooldown,boolean funded){
        for(int row=0;row<11;row++){
            int half=Math.abs(row-5)*4/5;
            int color=row<11*cooldown || !funded?0xFF676579:row<5?0xFFAFF2B2:0xFF91D6FF;
            g.fill(x-half-1,y+row-5,x+half+2,y+row-4,0xFF37364D);
            if(row==0 || row==10 || row==5)g.fill(x-half,y+row-5,x+half+1,y+row-4,color);
            else{
                g.fill(x-half,y+row-5,x-half+1,y+row-4,color);
                g.fill(x+half,y+row-5,x+half+1,y+row-4,color);
            }
        }
    }
    private static String number(double value) {
        return value==(int)value?Integer.toString((int)value):String.format(java.util.Locale.ROOT,"%.1f",value);
    }
    private static void glyph(GuiGraphics g,int x,int y,SpellPattern pattern,int alpha,float ticks) {
        g.fill(x-1,y-1,x+8,y+8,0x80202228);
        SpellGlyph.of(pattern).draw(g,x,y,pattern,alpha,ticks);
    }
    private static Component patternLabel(SpellPattern pattern) {
        if(pattern.composite())return Component.translatable("spell_composite.omnira."+pattern.compositeName())
                .withStyle(s->s.withColor(pattern.tooltipColor()));
        var label=Component.translatable("spell_target_keyword.omnira."+pattern.targetKeyword().getSerializedName())
                .withStyle(s->s.withColor(pattern.tooltipColor()));
        if(pattern.shapeElement()!=null)label.append(Component.literal(" · "))
                .append(Component.translatable("spell_shape_keyword.omnira."+pattern.shapeKeyword().getSerializedName())
                        .withStyle(s->s.withColor(pattern.shapeElement().tooltipColor())));
        return label;
    }
    private static void text(GuiGraphics g,Component text,int x,int y,int width) {
        var font=Minecraft.getInstance().font;
        float scale=Math.min(.85F,width/(float)Math.max(1,font.width(text)));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
        g.drawString(font,text,-font.width(text)/2,0,0xFFFFFFFF,true);g.pose().popPose();
    }
    static void line(GuiGraphics g,int x,int y,int endX,int endY,int color) {
        int dx=Math.abs(endX-x),dy=-Math.abs(endY-y),sx=x<endX?1:-1,sy=y<endY?1:-1,err=dx+dy;
        while(true) {
            g.fill(x,y,x+1,y+1,color);
            if(x==endX && y==endY) break;
            int e=2*err;
            if(e>=dy) {err+=dy;x+=sx;} if(e<=dx) {err+=dx;y+=sy;}
        }
    }
}
