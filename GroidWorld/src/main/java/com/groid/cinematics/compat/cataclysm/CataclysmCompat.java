package com.groid.cinematics.compat.cataclysm;

import com.groid.cinematics.compat.cataclysm.ignis.IgnisDirector;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** L_Ender's Cataclysm's bosses (only loaded with Cataclysm installed). So far: Ignis, the Netherite Monstrosity. */
public final class CataclysmCompat {
    private CataclysmCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(IgnisDirector.class);
        CataScale.register();
        com.groid.cinematics.gear.armor.power.Powers.register("harbinger", new com.groid.cinematics.compat.cataclysm.harbinger.HarbingerPower());
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.monstrosity.MonstrosityDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.harbinger.HarbingerDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.scylla.ScyllaDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.remnant.RemnantDirector.class);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.remnant.RemnantCommands::register);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.scylla.ScyllaCommands::register);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.maledictus.MaledictusDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanDirector.class);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanCommands::register);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.ignis.IgnisCommands::register);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.maledictus.MaledictusCommands::register);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.monstrosity.MonstrosityCommands::register);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.compat.cataclysm.harbinger.HarbingerCommands::register);
        com.groid.cinematics.core.command.BossReset.register("harbinger", com.groid.cinematics.compat.cataclysm.harbinger.HarbingerDirector::resetAll,
                com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity.class, com.groid.cinematics.compat.cataclysm.harbinger.HarbingerDirector::reset);
        com.groid.cinematics.core.command.BossReset.register("remnant", com.groid.cinematics.compat.cataclysm.remnant.RemnantDirector::resetAll,
                com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Ancient_Remnant.Ancient_Remnant_Entity.class, com.groid.cinematics.compat.cataclysm.remnant.RemnantDirector::reset);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CataclysmClient.init(modBus));
    }
}
