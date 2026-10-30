package com.groid.cinematics.compat.alexscaves;

import com.groid.cinematics.compat.alexscaves.lux.LuxBeats;
import com.groid.cinematics.compat.alexscaves.lux.LuxCommands;
import com.groid.cinematics.compat.alexscaves.lux.LuxDirector;
import com.groid.cinematics.compat.alexscaves.lux.client.LuxScript;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorAttacks;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorCommands;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorSpawner;
import com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorBossRenderer;
import com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorRender;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorScript;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.core.command.CineCommand;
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
        com.groid.cinematics.boss.BossScale.listed("alexscaves:tremorzilla");   // its moves scale themselves (TremorBoss.hit, Titans)
        com.groid.cinematics.gear.armor.power.Powers.register("lux", new com.groid.cinematics.compat.alexscaves.lux.LuxPower());
        com.groid.cinematics.gear.armor.power.Powers.register("tremor", new com.groid.cinematics.compat.alexscaves.tremorzilla.TremorPower());
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.lux.LuxFight.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.lux.LuxGround.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.lux.LuxRocks.class);
        CineCommand.branch(LuxCommands::register);
        MinecraftForge.EVENT_BUS.register(TremorBoss.class);
        TremorBoss.registerTitan();
        MinecraftForge.EVENT_BUS.register(TremorAttacks.class);
        MinecraftForge.EVENT_BUS.register(TremorSpawner.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.tremorzilla.TremorEgg.class);
        CineCommand.branch(TremorCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        if (com.groid.cinematics.cinema.dev.AutoShot.mode().startsWith("lux")) {
            com.groid.cinematics.cinema.dev.AutoShot.world = "lux_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
            com.groid.cinematics.cinema.dev.AutoShot.deepFlat = true;
        }
        if (com.groid.cinematics.cinema.dev.AutoShot.mode().startsWith("tremor") || com.groid.cinematics.cinema.dev.AutoShot.mode().equals("dagon")) {
            com.groid.cinematics.cinema.dev.AutoShot.world = "tremor_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
        }
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.lux.client.LuxRedFire.class);
        MinecraftForge.EVENT_BUS.register(TremorRender.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorArmorBeam.class);
        com.groid.cinematics.core.titan.client.TitanBolts.look(com.groid.cinematics.core.titan.client.TitanBolts.TREMOR,
                com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorBossRenderer::bolt);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(LuxBeats.WAKE, () -> new LuxScript(LuxBeats.Kind.WAKE));
            ClientScenes.register(LuxBeats.RAGE, () -> new LuxScript(LuxBeats.Kind.RAGE));
            ClientScenes.register(LuxBeats.DEATH, () -> new LuxScript(LuxBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("alexscaves", "luxtructosaurus"));
            ClientScenes.register(TremorBeats.WAKE, () -> new TremorScript(TremorBeats.Kind.WAKE));
            ClientScenes.register(TremorBeats.SEA, () -> new TremorScript(TremorBeats.Kind.SEA));
            ClientScenes.register(TremorBeats.ULTRA, () -> new TremorScript(TremorBeats.Kind.ULTRA));
            ClientScenes.register(TremorBeats.DEATH, () -> new TremorScript(TremorBeats.Kind.DEATH));
            ClientScenes.register(TremorBeats.AWAKEN, com.groid.cinematics.compat.alexscaves.tremorzilla.client.AwakenScript::new);
            CullingCompat.protect(new ResourceLocation("alexscaves", "tremorzilla"));
            // after Alex's Caves' own (it registers in its client setup; we load after it)
            EntityRenderers.register(ACEntityRegistry.TREMORZILLA.get(), TremorBossRenderer::new);
        }));
    }
}
