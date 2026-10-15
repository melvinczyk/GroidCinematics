package com.groid.cinematics.cataclysm;

import com.groid.cinematics.cataclysm.ignis.IgnisDirector;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** L_Ender's Cataclysm's bosses (only loaded with Cataclysm installed). So far: Ignis, the Netherite Monstrosity. */
public final class CataclysmCompat {
    private CataclysmCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(IgnisDirector.class);
        com.groid.cinematics.armor.power.Powers.register("harbinger", new com.groid.cinematics.cataclysm.harbinger.HarbingerPower());
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.monstrosity.MonstrosityDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.harbinger.HarbingerDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.scylla.ScyllaDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.remnant.RemnantDirector.class);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.remnant.RemnantCommands::register);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.scylla.ScyllaCommands::register);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.maledictus.MaledictusDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.cataclysm.leviathan.LeviathanDirector.class);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.leviathan.LeviathanCommands::register);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.ignis.IgnisCommands::register);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.maledictus.MaledictusCommands::register);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.monstrosity.MonstrosityCommands::register);
        com.groid.cinematics.command.CineCommand.branch(com.groid.cinematics.cataclysm.harbinger.HarbingerCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CataclysmClient.init(modBus));
    }
}
