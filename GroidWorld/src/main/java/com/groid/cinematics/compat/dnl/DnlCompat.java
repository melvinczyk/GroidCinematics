package com.groid.cinematics.compat.dnl;

import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** Dungeon Now Loading (only loaded with it installed). So far: the Fairkeepers, Boros and Ouros. */
public final class DnlCompat {
    private DnlCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(FairkeeperDirector.class);
        com.groid.cinematics.gear.armor.power.Powers.register("ouros", new FairkeeperPowers.Ouros());
        com.groid.cinematics.gear.armor.power.Powers.register("boros", new FairkeeperPowers.Boros());
        CineCommand.branch(FairkeeperCommands::register);
        com.groid.cinematics.core.command.BossReset.register("fairkeepers", FairkeeperDirector::resetAll, dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperSerpentCallerEntity.class, FairkeeperDirector::reset);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DnlClient.init(modBus));
    }
}
