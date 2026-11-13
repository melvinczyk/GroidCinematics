package com.groid.cinematics.added.devourer;

import com.groid.cinematics.added.devourer.command.DogCommands;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import com.groid.cinematics.added.devourer.registry.ModItems;
import com.groid.cinematics.added.devourer.registry.ModLoot;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.ArrayList;

/**
 * GROID: switches on the ported Devourer of Gods ("DoG" by Yuruni, ported with his permission; models CC BY 4.0 by SCOURGE NERDS; docs/notices/NOTICE-devourer.txt). His own mod
 * registered everything by annotation; here it is registered from {@code HandMobs.init}, which runs only with GeckoLib installed, so nothing of his is class-loaded without it.
 * Not ported: his soundtrack (another composer's), the disc, the config screens and sync, the Ender Dragon devour cameo. His two mixins are {@code mixin/} (groidcinematics.devourer.mixins.json).
 */
public final class DevourerBoot {
    /** Whether the Devourer is registered (GeckoLib is installed). */
    public static boolean active;

    private DevourerBoot() {}

    public static void init(IEventBus modBus) {
        active = true;
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, DogConfig.COMMON_SPEC, "groidcinematics-devourer.toml");
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, DogConfig.CLIENT_SPEC, "groidcinematics-devourer-client.toml");
        ModEntities.register(modBus);
        ModSounds.register(modBus);
        ModEffects.register(modBus);
        ModItems.register(modBus);
        ModLoot.register(modBus);
        modBus.register(ModEntities.class);                         // his attributes
        modBus.addListener(DevourerBoot::commonSetup);
        CineCommand.branch(DogCommands::command);
        for (Class<?> c : new Class<?>[]{com.groid.cinematics.added.devourer.event.DogDeathTaunts.class, com.groid.cinematics.added.devourer.event.DogSummonGuard.class,
                com.groid.cinematics.added.devourer.event.CosmicFlameHandler.class, com.groid.cinematics.added.devourer.event.DevouredVitalityHandler.class,
                com.groid.cinematics.added.devourer.event.DogReloadHandler.class, com.groid.cinematics.added.devourer.event.DogPierceHandler.class,
                com.groid.cinematics.added.devourer.event.EnchantDevourHandler.class, com.groid.cinematics.added.devourer.event.DogDropsHandler.class,
                com.groid.cinematics.added.devourer.event.DogDespawnHandler.class, com.groid.cinematics.added.devourer.event.DogForcedTickHandler.class})
            MinecraftForge.EVENT_BUS.register(c);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DogNetwork.register();
            // his body holds chunk tickets while he lives; on a fresh world load they are stale, so drop them all
            ForgeChunkManager.setForcedChunkLoadingCallback(Dog.MODID, (level, helper) -> {
                new ArrayList<>(helper.getEntityTickets().keySet()).forEach(helper::removeAllTickets);
                new ArrayList<>(helper.getBlockTickets().keySet()).forEach(helper::removeAllTickets);
            });
        });
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(com.groid.cinematics.added.devourer.client.ClientSetup.class);
            for (Class<?> c : new Class<?>[]{com.groid.cinematics.added.devourer.client.DogAttackRelay.class,
                    com.groid.cinematics.added.devourer.client.DeathTauntController.class, com.groid.cinematics.added.devourer.client.render.WarpRingEffects.class,
                    com.groid.cinematics.added.devourer.client.render.LaserCameraShake.class, com.groid.cinematics.added.devourer.client.render.CosmicFlameWorldEffects.class,
                    com.groid.cinematics.added.devourer.client.render.ScreenShaker.class, com.groid.cinematics.added.devourer.client.render.DogDeathEffects.class,
                    com.groid.cinematics.added.devourer.client.render.DogIntroEffects.class, com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects.class,
                    com.groid.cinematics.added.devourer.client.atmosphere.DogAtmosphere.class, com.groid.cinematics.added.devourer.client.atmosphere.CosmosSkyRenderer.class,
                    com.groid.cinematics.added.devourer.client.overlay.CosmicBossBar.class})
                MinecraftForge.EVENT_BUS.register(c);
        }
    }
}
