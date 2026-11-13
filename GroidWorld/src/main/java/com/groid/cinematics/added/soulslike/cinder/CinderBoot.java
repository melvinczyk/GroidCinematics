package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.client.CinderClientEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * GROID: switches on the Cinder bosses of Souls Like Bosses 1.1.2 (the Abyss Watchers, Soul of Cinder, Lothric and the Time Eraser, Melkor's rewrite; "Souls Like Bosses"
 * by Johann, docs/notices/NOTICE-soulslike.txt). His mod registered itself by annotation; here {@code SoulsLikeBoot.init} calls this, so nothing of it loads without GeckoLib.
 * The Nightlord, the Bonfire and the boss souls of 1.1.2 are not ported.
 */
public final class CinderBoot {
    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        CinderConfig.defineMob(builder);
        CinderConfig.defineItems(builder);
        SPEC = builder.build();
        CinderConfig.loaded(SPEC::isLoaded);
    }

    private CinderBoot() {}

    public static void init(IEventBus modBus) {
        CinderModItems.TABS.register(modBus);               // before the item register: its static init adds the weapons to it
        CinderRegistry.BLOCKS.register(modBus);
        CinderRegistry.ENTITIES.register(modBus);
        CinderRegistry.ITEMS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, "groidcinematics-cinder.toml");
        modBus.register(CinderModEvents.class);
        MinecraftForge.EVENT_BUS.register(CinderArenas.class);
        MinecraftForge.EVENT_BUS.register(CinderBossEvents.class);
        MinecraftForge.EVENT_BUS.register(ArenaProtection.class);
        MinecraftForge.EVENT_BUS.register(CinderItemAbilities.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.register(CinderClientEvents.class));
    }
}
