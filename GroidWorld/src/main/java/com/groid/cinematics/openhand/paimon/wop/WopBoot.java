package com.groid.cinematics.openhand.paimon.wop;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: switches on the ported Paimon ("Cult of Azazel: Wrath of Paimon" by wal_bos, MIT; NOTICE-paimon.txt). His own mod registered these by annotation; here they
 * are registered from {@code HandMobs.init}, which runs only with GeckoLib installed, so nothing of his is class-loaded without it.
 */
public final class WopBoot {
    /** Whether Paimon is registered (GeckoLib is installed). */
    public static boolean active;

    private WopBoot() {}

    public static void init(IEventBus modBus) {
        active = true;
        modBus.register(PaimonContent.class);
        com.groid.cinematics.gear.armor.power.Powers.register("paimon", new com.groid.cinematics.openhand.paimon.PaimonPower());   // his armor's moves
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            com.groid.cinematics.openhand.paimon.client.PaimonScripts.register();
            modBus.register(com.groid.cinematics.openhand.paimon.wop.client.PaimonClientRegistration.class);
            modBus.register(com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonEntropyDriver.Resources.class);
            for (Class<?> c : new Class<?>[]{com.groid.cinematics.openhand.paimon.wop.client.PaimonClientEvents.class,
                    com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonUltimateShaderClient.class,
                    com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonAmbientVfxEvents.class,
                    com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonEntropyRenderer.class,
                    com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonEntropyDriver.class,
                    com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonTeleportCubeVfxClient.class})
                MinecraftForge.EVENT_BUS.register(c);
        }
    }
}
