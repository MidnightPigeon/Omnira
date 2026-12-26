package com.mcmagic.omnira.gametest;

import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("omnira_tide") @PrefixGameTestTemplate(false)
public final class TideIntegrationTests {
    @GameTest(template="spell_arena")
    public static void starlightGame(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        TideRodChecks.starlightGame(h);
    }
    @GameTest(template="spell_arena")
    public static void nativeCatches(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        TideRodChecks.nativeCatches(h);
    }
    @GameTest(template="spell_arena")
    public static void fishProfiles(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        TideRodChecks.fishProfiles(h);
    }
    @GameTest(template="spell_arena")
    public static void nativeCombat(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        TideRodChecks.nativeCombat(h);
    }
    @GameTest(template="spell_arena")
    public static void nativeMediumAndSatchel(GameTestHelper h)throws Exception{
        if(!net.neoforged.fml.ModList.get().isLoaded("tide")){h.succeed();return;}
        TideRodChecks.nativeMediumAndSatchel(h);
    }
}
