package com.groid.cinematics.alexscaves;

import com.groid.cinematics.alexscaves.lux.LuxBeats;
import com.groid.cinematics.alexscaves.lux.LuxCommands;
import com.groid.cinematics.alexscaves.lux.LuxDirector;
import com.groid.cinematics.alexscaves.lux.client.LuxScript;
import com.groid.cinematics.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.alexscaves.tremorzilla.TremorBoss;
import com.groid.cinematics.alexscaves.tremorzilla.TremorCommands;
import com.groid.cinematics.alexscaves.tremorzilla.TremorSpawner;
import com.groid.cinematics.alexscaves.tremorzilla.client.TremorBossRenderer;
import com.groid.cinematics.alexscaves.tremorzilla.client.TremorRender;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import com.groid.cinematics.alexscaves.tremorzilla.client.TremorScript;
import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.CullingCompat;
import com.groid.cinematics.command.CineCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Alex's Caves (only loaded with it installed). The Luxtructosaurus, Titan of the Primordial Caves; the Tremorzilla, an apex boss. */
public final class AlexCavesCompat {
    private AlexCavesCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(LuxDirector.class);
        com.groid.cinematics.armor.power.Powers.register("lux", new com.groid.cinematics.alexscaves.lux.LuxPower());
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.alexscaves.lux.LuxFight.class);
        CineCommand.branch(LuxCommands::register);
        MinecraftForge.EVENT_BUS.register(TremorBoss.class);
        MinecraftForge.EVENT_BUS.register(TremorSpawner.class);
        CineCommand.branch(TremorCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        if (com.groid.cinematics.client.dev.AutoShot.mode().startsWith("lux")) {
            com.groid.cinematics.client.dev.AutoShot.world = "lux_flat";
            com.groid.cinematics.client.dev.AutoShot.flat = true;
            com.groid.cinematics.client.dev.AutoShot.deepFlat = true;
        }
        if (com.groid.cinematics.client.dev.AutoShot.mode().startsWith("tremor")) {
            com.groid.cinematics.client.dev.AutoShot.world = "tremor_flat";
            com.groid.cinematics.client.dev.AutoShot.flat = true;
        }
        MinecraftForge.EVENT_BUS.register(TremorRender.class);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(LuxBeats.WAKE, () -> new LuxScript(LuxBeats.Kind.WAKE));
            ClientScenes.register(LuxBeats.RAGE, () -> new LuxScript(LuxBeats.Kind.RAGE));
            ClientScenes.register(LuxBeats.DEATH, () -> new LuxScript(LuxBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("alexscaves", "luxtructosaurus"));
            ClientScenes.register(TremorBeats.WAKE, () -> new TremorScript(TremorBeats.Kind.WAKE));
            ClientScenes.register(TremorBeats.ULTRA, () -> new TremorScript(TremorBeats.Kind.ULTRA));
            ClientScenes.register(TremorBeats.DEATH, () -> new TremorScript(TremorBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("alexscaves", "tremorzilla"));
            // after Alex's Caves' own (it registers in its client setup; we load after it)
            EntityRenderers.register(ACEntityRegistry.TREMORZILLA.get(), TremorBossRenderer::new);
        }));
    }
}
