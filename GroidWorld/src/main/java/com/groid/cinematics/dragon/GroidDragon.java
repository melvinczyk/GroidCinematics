package com.groid.cinematics.dragon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * The Ender Dragon remade (config {@code minecraft.dragon}). The real vanilla dragon stays (the End's fight, portal, egg, Better End
 * Island's summoning and the Obliterator waking at its death all keep working); it is drawn as the bbv dragon and flown by
 * {@link DragonBrain}. Docs: {@code docs/DRAGON.md}.
 */
public final class GroidDragon {
    private GroidDragon() {}

    public static void init(IEventBus modBus) {
        DragonPhase.register();
        com.groid.cinematics.core.command.CineCommand.branch(DragonCommands::command);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onJoin);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onLeave);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onTick);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onTrack);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, GroidDragon::onDeath);   // a death that holds
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.dragon.client.DragonClient.init(modBus));
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getEntity() instanceof EnderDragon d && e.getLevel() instanceof ServerLevel level && level.dimension() == Level.END && DragonBrain.enabled()) {
            boolean fresh = !e.loadedFromDisk();
            level.getServer().execute(() -> {
                if (d.isAlive() && d.level() == level) DragonBrain.adopt(d, level, fresh);
            });
        }
    }

    private static void onLeave(EntityLeaveLevelEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !e.getLevel().isClientSide()) DragonBrain.forget(d);
    }

    /** Before the dragon's own tick: keep it in our phase (the game puts a dragon struck hard on the ground back in the air its own way). */
    private static void onTick(LivingEvent.LivingTickEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !d.level().isClientSide) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) b.watch();
        }
    }

    private static void onTrack(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof EnderDragon d && e.getEntity() instanceof ServerPlayer p) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) DragonNet.anim(p, d, b.grounded, b.eyes);
        }
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !d.level().isClientSide) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) b.crystals.release();
        }
    }
}
