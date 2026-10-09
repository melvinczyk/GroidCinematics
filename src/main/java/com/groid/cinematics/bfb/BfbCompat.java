package com.groid.cinematics.bfb;

import com.groid.cinematics.bfb.helvar.HelvarCommands;
import com.groid.cinematics.bfb.helvar.HelvarDirector;
import com.groid.cinematics.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** Block Factory's Bosses (only loaded with it installed). Helvar, the Underworld Knight; and two of his host's bodies (bfb.host). */
public final class BfbCompat {
    private BfbCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(HelvarDirector.class);
        com.groid.cinematics.bfb.host.HostGeo.init(modBus);
        CineCommand.branch(HelvarCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BfbClient.init(modBus));
    }
}
