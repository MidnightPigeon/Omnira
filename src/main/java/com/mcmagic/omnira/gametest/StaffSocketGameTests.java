package com.mcmagic.omnira.gametest;

import com.mcmagic.omnira.item.staff.*;
import com.mcmagic.omnira.menu.ArquebusMenu;
import com.mcmagic.omnira.registry.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import java.util.UUID;

@GameTestHolder("omnira_staff_enhancement")
@PrefixGameTestTemplate(false)
public final class StaffSocketGameTests {
    private static FakePlayer load(GameTestHelper h,Item item,Item material){
        var p=new FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"socket"));
        p.setPos(h.absoluteVec(new Vec3(4,3,3)));
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
        p.getInventory().setItem(9,new ItemStack(material,2));
        var menu=ArquebusMenu.sword(1,p.getInventory(),0);
        h.assertTrue(!menu.getSlot(0).mayPlace(new ItemStack(Items.DIRT)),"Wrong socket filter");
        menu.quickMoveStack(p,1);
        h.assertTrue(p.getInventory().getItem(9).getCount()==1&&menu.getSlot(0).getItem().is(material),"Socket must accept one");
        return p;
    }
    @GameTest(template="spell_arena") public static void gate(GameTestHelper h){
        var item=ModItems.DREAM_SHAPING_STAFF.get();
        var loader=load(h,item,DreamContent.DREAM_CRYSTAL_BEDROCK.get().asItem());
        var profile=loader.getGameProfile();
        var level=h.getLevel();
        var p=new net.minecraft.server.level.ServerPlayer(level.getServer(),level,profile,net.minecraft.server.level.ClientInformation.createDefault());
        var connection=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        var channel=new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(p.server,connection,p,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false)){
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
        };
        p.setPos(loader.position());
        p.setItemInHand(InteractionHand.MAIN_HAND,loader.getMainHandItem().copy());
        var stack=p.getMainHandItem();
        var pos=p.blockPosition().east();
        p.setShiftKeyDown(true);
        item.useOn(new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(pos.getCenter(),net.minecraft.core.Direction.NORTH,pos,false)));
        p.setShiftKeyDown(false);
        h.assertTrue(p.getData(ModAttachments.DREAM_GATE).pos().equals(pos.above()),"Gate position");
        p.setData(ModAttachments.MANA,com.mcmagic.omnira.mana.ManaState.initial());
        item.use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        for(int i=60;i>30;i--)item.onUseTick(h.getLevel(),p,stack,i);
        h.assertTrue(Math.abs(p.getData(ModAttachments.MANA).current()-50)<.001,"Gate half cost");
        for(int i=30;i>0;i--)item.onUseTick(h.getLevel(),p,stack,i);
        h.getLevel().setBlockAndUpdate(pos.above(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        item.finishUsingItem(stack,h.getLevel(),p);
        h.assertTrue(p.position().distanceTo(Vec3.atBottomCenterOf(pos.above()))<.01,"Blocked gate: "+p.position()+" expected "+pos.above());
        h.assertTrue(p.getData(ModAttachments.MANA).current()==0,"Mana left after gate");
        h.assertTrue(!loader.hasData(ModAttachments.DREAM_GATE),"Gate stored on staff");
        channel.finishAndReleaseAll();p.discard();
        h.succeed();
    }
    private static void wave(GameTestHelper h,Item core,int ticks)throws Exception{
        var p=load(h,ModItems.BASIC_BATTLE_STAFF.get(),core);
        p.setYRot(0);p.setXRot(0);
        var equip=LivingEntity.class.getDeclaredMethod("detectEquipmentUpdates");equip.setAccessible(true);equip.invoke(p);
        var cooldown=LivingEntity.class.getDeclaredField("attackStrengthTicker");cooldown.setAccessible(true);cooldown.setInt(p,50);
        var t=EntityType.COW.create(h.getLevel());t.setNoAi(true);t.setNoGravity(true);
        t.setPos(p.position().add(0,.45,3));h.getLevel().addFreshEntity(t);
        boolean omni=core==ModItems.OMNI_MICROCORE.get();
        if(omni){
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(60);
            t.setHealth(60);
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(20);
            t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,100));
        }
        var hp=t.getHealth();
        h.assertTrue(BladeWave.launch(p)&&!BladeWave.launch(p),"Swing or cooldown");
        h.runAfterDelay(ticks,()->{
            h.assertTrue(!t.isAlive()||t.getHealth()<hp,"No impact: "+core);
            // Check the original target even if the secondary effect has removed it.
            if(omni)h.assertTrue(Math.abs(t.getHealth()-(60-6*1.2*10*.84*.8))<.01,
                    "Expected 72 raw damage before armor and Resistance I, remaining HP: "+t.getHealth());
            p.discard();h.succeed();
        });
    }
    @GameTest(template="spell_arena") public static void waveEARTH(GameTestHelper h)throws Exception{wave(h,ModItems.EARTH_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveWATER(GameTestHelper h)throws Exception{wave(h,ModItems.WATER_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveFIRE(GameTestHelper h)throws Exception{wave(h,ModItems.FIRE_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveAIR(GameTestHelper h)throws Exception{wave(h,ModItems.AIR_MICROCORE.get(),2);}
    @GameTest(template="spell_arena") public static void waveLIGHT(GameTestHelper h)throws Exception{wave(h,ModItems.LIGHT_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveDARK(GameTestHelper h)throws Exception{wave(h,ModItems.DARK_MICROCORE.get(),2);}
    @GameTest(template="spell_arena") public static void waveTIME(GameTestHelper h)throws Exception{wave(h,ModItems.TIME_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveSPACE(GameTestHelper h)throws Exception{wave(h,ModItems.SPACE_MICROCORE.get(),35);}
    @GameTest(template="spell_arena") public static void waveOMNI(GameTestHelper h)throws Exception{wave(h,ModItems.OMNI_MICROCORE.get(),35);}
}
