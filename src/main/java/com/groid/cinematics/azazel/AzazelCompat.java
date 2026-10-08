package com.groid.cinematics.azazel;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** Cult of Azazel (only loaded with it installed). So far: the Divine Chariot, Azazel's mind in the Nether. */
public final class AzazelCompat {
    private AzazelCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(AzazelDirector.class);
        com.groid.cinematics.command.CineCommand.branch(AzazelCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.azazel.client.AzazelClient.init(modBus));
    }
}
