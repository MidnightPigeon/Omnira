package com.mcmagic.omnira.client.screen;

import com.mcmagic.omnira.menu.CrystalGridMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CrystalGridScreen extends ResponsiveContainerScreen<CrystalGridMenu> {
    private static final ResourceLocation VANILLA=ResourceLocation.withDefaultNamespace("textures/gui/container/crafting_table.png");
    private final ResourceLocation background;
    private final com.mcmagic.omnira.client.hud.GridLogicDisplay pluginDisplay=new com.mcmagic.omnira.client.hud.GridLogicDisplay();
    public CrystalGridScreen(CrystalGridMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title);
        imageWidth=176;imageHeight=240;inventoryLabelY=146;
        background=ResourceLocation.fromNamespaceAndPath("omnira","textures/gui/container/crystal_grid_"+menu.capacity+".png");
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY) {
        g.blit(background,leftPos,topPos+142,0,142,176,98,176,240);
        g.blit(VANILLA,leftPos+7,topPos+157,7,83,162,76,256,256);
        g.blit(VANILLA,leftPos,topPos+236,0,162,176,4,256,256);
        g.blit(VANILLA,leftPos,topPos+142,4,94,0F,50F,4,1,256,256);
        g.blit(VANILLA,leftPos+172,topPos+142,4,94,172F,50F,4,1,256,256);
        MachinePanelArt.grid(CrystalUi.pixels(g,leftPos,topPos),menu.capacity,menu.nextSlot(),CrystalUi.time(partial));
        var grid=menu.icon();
        if(grid.has(com.mcmagic.omnira.registry.ModDataComponents.GRID_PLUGIN)){
            var slots=new java.util.ArrayList<net.minecraft.world.item.ItemStack>(menu.capacity);
            for(int i=0;i<menu.capacity;i++)slots.add(menu.getSlot(i).getItem());
            g.pose().pushPose();
            g.pose().translate(leftPos+88,topPos+80,0);
            g.pose().scale(1.625f,1.375f,1);
            pluginDisplay.draw(g,grid,slots,menu.nextSlot(),minecraft.player.tickCount+partial);
            g.pose().popPose();
        }
        g.renderItem(menu.icon(),leftPos+80,topPos+72);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY) {
        CrystalUi.title(g,font,title,88,7,166,0xFFE0F3EF);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFF404040,false);
    }
    @Override protected void renderContent(GuiGraphics g,int x,int y,float partial) {
        super.renderContent(g,x,y,partial);
        var logic=com.mcmagic.omnira.item.GridLogic.of(menu.icon());
        if(logic!=null){
            g.pose().pushPose();
            g.pose().translate(0,0,300);
            for(int i=0;i<menu.capacity;i++){
                if(!logic.disablesSlot(i))continue;
                var slot=menu.getSlot(i);
                g.fill(leftPos+slot.x,topPos+slot.y,leftPos+slot.x+16,topPos+slot.y+16,0x78828893);
            }
            g.pose().popPose();
        }
        renderTooltip(g,x,y);
    }
}
