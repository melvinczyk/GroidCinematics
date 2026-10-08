package com.groid.cinematics.legendary;

import com.groid.cinematics.command.CineCommand;
import com.groid.cinematics.legendary.obliterator.ObliteratorCommands;
import net.minecraftforge.eventbus.api.IEventBus;

/** Legendary Monsters (only loaded with it installed). So far: the Obliterator, tyrant of the End's sea of nothing. */
public final class LegendaryCompat {
    private LegendaryCompat() {}

    public static void init(IEventBus modBus) {
        if (System.getProperty("groidcine.debug") != null) net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ObliteratorCommands.class);
        CineCommand.branch(ObliteratorCommands::register);
    }
}
