package com.groid.cinematics.eeeab;

import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.CullingCompat;
import com.groid.cinematics.command.CineCommand;
import com.groid.cinematics.eeeab.immortal.ImmortalBeats;
import com.groid.cinematics.eeeab.immortal.ImmortalCommands;
import com.groid.cinematics.eeeab.immortal.ImmortalDirector;
import com.groid.cinematics.eeeab.immortal.client.ImmortalScript;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** EEEAB's Mobs (only loaded with it installed). So far: the Immortal, the Builders' Great Ward of the Overworld. */
public final class EeeabCompat {
    private EeeabCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(ImmortalDirector.class);
        com.groid.cinematics.armor.power.Powers.register("nameless", new NamelessPower());
        com.groid.cinematics.armor.power.Powers.register("realm", new RealmPower());
        CineCommand.branch(ImmortalCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(ImmortalBeats.WAKE, () -> new ImmortalScript(ImmortalBeats.Kind.WAKE));
            ClientScenes.register(ImmortalBeats.STAGE, () -> new ImmortalScript(ImmortalBeats.Kind.STAGE));
            ClientScenes.register(ImmortalBeats.DEATH, () -> new ImmortalScript(ImmortalBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("eeeabsmobs", "immortal"));
        }));
    }
}
