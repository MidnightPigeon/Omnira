package com.mcmagic.omnira.runes;
import com.mcmagic.omnira.mana.ManaEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class RuneMenu extends AbstractContainerMenu {
    static final int START=7, STOP=8, CLEAR=9, TAKE=10;
    final boolean portable;
    private final RuneOrbEntity orb;
    private final InteractionHand hand;
    private final ContainerData data=new SimpleContainerData(10);
    RuneMenu(int id,boolean portable,RuneOrbEntity orb,InteractionHand hand) {
        super(RuneOrbs.MENU.get(),id);
        this.portable=portable;
        this.orb=orb;
        this.hand=hand;
        addDataSlots(data);
        refresh();
    }
    boolean working(){return orb!=null&&orb.worker==this;}
    boolean lowMana(){return data.get(9)>0;}
    int selected(){return data.get(7)-1;}
    int progress(){return data.get(8);}
    int count(int i){return data.get(i);}
    private void refresh(){if(orb!=null) for(int i=0;i<7;i++)data.set(i,orb.count(i));}
    @Override public boolean stillValid(Player player) {
        return player.isAlive() && !player.isSpectator() && (portable ?
            hand!=null && player.getItemInHand(hand).is(RuneOrbs.PORTABLE.get()) :
            orb!=null && !orb.isRemoved() && player.level()==orb.getLevel() && player.canInteractWithBlock(orb.getBlockPos(),4));
    }
    @Override public ItemStack quickMoveStack(Player player,int i){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player player,int id){
        if(!(player instanceof ServerPlayer server)||!stillValid(player))return false;
        if(portable)return RuneOrbs.valid(id)&&PortableWork.start(server,hand,id);
        if(id==STOP||id==CLEAR){
            stop();
            if(id==CLEAR)data.set(7,0);
        }else if(id>=TAKE&&id<TAKE+7){
            orb.take(id-TAKE,server);
            refresh();
            broadcastChanges();
        }else if(orb.worker!=null)return false;
        else if(RuneOrbs.valid(id))data.set(7,id+1);
        else if(id==START&&RuneOrbs.valid(selected())&&!orb.full(selected())){
            if(PortableWork.active(server)){
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.omnira.rune_busy"),true);
                return false;
            }
            data.set(9,0);
            orb.worker=this;
            orb.light=selected()+1;
            orb.sync();
        }else return false;
        return true;
    }
    void advance(ServerPlayer player){
        if(orb==null)return;
        refresh();
        if(lowMana())data.set(9,data.get(9)-1);
        if(!working())return;
        if(!stillValid(player)||orb.full(selected())||PortableWork.active(player)){
            stop();
            return;
        }
        if(!ManaEvents.trySpendExact(player,RuneOrbs.COST)){
            data.set(9,24);
            PortableWork.insufficient(player);
            stop();
            return;
        }
        data.set(8,progress()+1);
        if(progress()>=RuneOrbs.DURATION){
            orb.produce(selected());
            data.set(8,0);
            if(orb.full(selected()))stop();
            refresh();
        }
    }
    private void stop(){
        if(orb!=null&&orb.worker==this){
            orb.worker=null;
            orb.light=0;
            data.set(8,0);
            orb.sync();
        }
    }
    @Override public void removed(Player player){stop();super.removed(player);}
}
