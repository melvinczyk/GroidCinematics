package com.groid.cinematics.compat.benstitans;

import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

/** Ben's Titans (only loaded with it installed): Dagonzilla, the Mythic Titan of the deep ocean. */
public final class BenstitansCompat {
    private BenstitansCompat() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(DagonBoss.class);
        MinecraftForge.EVENT_BUS.register(DagonAttacks.class);
        DagonBoss.registerTitan();
        MinecraftForge.EVENT_BUS.register(DagonSpawner.class);
        CineCommand.branch(DagonCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.benstitans.client.DagonRender.class);
            com.groid.cinematics.compat.benstitans.client.DagonBolts.register();
        });
    }
}
