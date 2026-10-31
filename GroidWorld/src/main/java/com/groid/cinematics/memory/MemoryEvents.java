package com.groid.cinematics.memory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The memory realm's hooks into the game: deaths, drops, ticks, logins. */
public final class MemoryEvents {
    private MemoryEvents() {}

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) MemoryRealm.tick(e.getServer());
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide) return;
        if (e.getEntity() instanceof ServerPlayer p) {
            if (MemoryRealm.playerDied(p)) e.setCanceled(true);
        } else if (e.getEntity().getTags().contains(MemoryRealm.TAG)) {
            MemoryRealm.bossDied(e.getEntity());
        }
    }

    /** A memory's boss drops nothing: the reward is the memory's. */
    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        if (e.getEntity().getTags().contains(MemoryRealm.TAG)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void xp(LivingExperienceDropEvent e) {
        if (e.getEntity().getTags().contains(MemoryRealm.TAG)) e.setCanceled(true);
    }

    /** The room is scenery: nothing in the Memory dimension is broken or built on, but torches. */
    @SubscribeEvent
    public static void noBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof net.minecraft.world.level.Level l && l.dimension().equals(MemoryRealm.DIM) && !isTorch(e.getState())) e.setCanceled(true);
    }

    private static boolean isTorch(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(Chalk.MARK.get()) || s.is(net.minecraft.world.level.block.Blocks.TORCH) || s.is(net.minecraft.world.level.block.Blocks.WALL_TORCH);
    }

    @SubscribeEvent
    public static void noPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getLevel() instanceof net.minecraft.world.level.Level l && l.dimension().equals(MemoryRealm.DIM) && !isTorch(e.getPlacedBlock())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) MemoryRealm.loggedOut(p);
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) MemoryRealm.loggedIn(p);
    }
}
