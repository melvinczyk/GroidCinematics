package com.groid.cinematics.added.abyssal;

import com.groid.cinematics.added.abyssal.command.TideSourcerCommands;
import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.event.ModEvents;
import com.groid.cinematics.added.abyssal.init.BlockEntityInit;
import com.groid.cinematics.added.abyssal.init.BlockInit;
import com.groid.cinematics.added.abyssal.init.CreativeTabInit;
import com.groid.cinematics.added.abyssal.init.EntityInit;
import com.groid.cinematics.added.abyssal.init.ItemInit;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * GROID: switches on the ported Abyssal Corrupter ("Abyssal Corrupter" by EdDYON, ported with his permission; its model by Black Star Glitters; docs/notices/NOTICE-abyssal.txt).
 * His {@code @Mod} class registered everything; here it is registered from {@code HandMobs.init}, which runs only with GeckoLib installed, so nothing of his is class-loaded
 * without it. His summoning altar is registered but has no recipe: he is a memory boss, never summoned in the world.
 */
public final class AbyssalBoot {
    /** Whether the Abyssal Corrupter is registered (GeckoLib is installed). */
    public static boolean active;

    private AbyssalBoot() {}

    public static void init(IEventBus modBus) {
        active = true;
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AbyssalConfig.COMMON_SPEC, "groidcinematics-abyssal.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, AbyssalConfig.CLIENT_SPEC, "groidcinematics-abyssal-client.toml");
        BlockInit.BLOCKS.register(modBus);
        BlockEntityInit.BLOCK_ENTITY_TYPES.register(modBus);
        EntityInit.ENTITY_TYPES.register(modBus);
        ItemInit.ITEMS.register(modBus);
        CreativeTabInit.CREATIVE_MODE_TABS.register(modBus);
        modBus.register(ModEvents.ModEventBusEvents.class);
        MinecraftForge.EVENT_BUS.register(ModEvents.ForgeGameEvents.class);
        CineCommand.branch(TideSourcerCommands::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(ModEvents.ClientModEvents.class);
            MinecraftForge.EVENT_BUS.register(ModEvents.ClientForgeEvents.class);
        }
    }
}
