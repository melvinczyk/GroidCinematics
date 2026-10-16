package com.groid.cinematics.alexscaves;

import com.groid.cinematics.alexscaves.lux.LuxBeats;
import com.groid.cinematics.alexscaves.lux.LuxCommands;
import com.groid.cinematics.alexscaves.lux.LuxDirector;
import com.groid.cinematics.alexscaves.lux.client.LuxScript;
import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.CullingCompat;
import com.groid.cinematics.command.CineCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Alex's Caves (only loaded with it installed). So far: the Luxtructosaurus, Titan of the Primordial Caves. */
public final class AlexCavesCompat {
    private AlexCavesCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(LuxDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.alexscaves.lux.LuxFight.class);
        CineCommand.branch(LuxCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        if (com.groid.cinematics.client.dev.AutoShot.mode().startsWith("lux")) {
            com.groid.cinematics.client.dev.AutoShot.world = "lux_flat";
            com.groid.cinematics.client.dev.AutoShot.flat = true;
            com.groid.cinematics.client.dev.AutoShot.deepFlat = true;
        }
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(LuxBeats.WAKE, () -> new LuxScript(LuxBeats.Kind.WAKE));
            ClientScenes.register(LuxBeats.RAGE, () -> new LuxScript(LuxBeats.Kind.RAGE));
            ClientScenes.register(LuxBeats.DEATH, () -> new LuxScript(LuxBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("alexscaves", "luxtructosaurus"));
        }));
    }
}
