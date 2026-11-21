package com.groid.cinematics.compat.azazel;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** Cult of Azazel (only loaded with it installed). The Divine Chariot (Azazel's mind in the Nether) and the True Azazel (his body, in the Maze). */
public final class AzazelCompat {
    private AzazelCompat() {}

    public static void init(IEventBus modBus) {
        AzazelFx.ENTITIES.register(modBus);
        // their own blows are config numbers, never their attack (the mod leaves it at the game's 2): read against their biggest (launch 8, charge 30)
        com.groid.cinematics.boss.BossScale.register("netherman:azazel", 8F, com.groid.cinematics.boss.BossScale.ALL);
        com.groid.cinematics.boss.BossScale.register("netherman:azazel_human", 30F, com.groid.cinematics.boss.BossScale.ALL);
        MinecraftForge.EVENT_BUS.register(AzazelDirector.class);
        MinecraftForge.EVENT_BUS.register(AzazelTrueDirector.class);
        MinecraftForge.EVENT_BUS.register(MansionSeal.class);
        MinecraftForge.EVENT_BUS.register(AzazelFight.class);
        MinecraftForge.EVENT_BUS.register(AzazelDamage.class);
        MinecraftForge.EVENT_BUS.register(AzazelTrial.class);
        MinecraftForge.EVENT_BUS.register(AzazelWrath.class);
        modBus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent e) -> e.put(AzazelFx.MIRROR.get(), com.benji.netherman.entity.AzazelEntity.createAttributes().build()));
        modBus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent e) -> e.put(AzazelFx.GEM_COPY.get(), GemCopy.attributes().build()));
        MinecraftForge.EVENT_BUS.register(SkyWheel.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.azazel.client.SkyWheelRenderer.class));
        com.groid.cinematics.core.command.CineCommand.branch(AzazelCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.azazel.client.AzazelClient.init(modBus));
    }
}
