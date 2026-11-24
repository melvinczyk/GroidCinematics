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
        if (e.phase == TickEvent.Phase.END) {
            MemoryRealm.tick(e.getServer());
            Duel.tick(e.getServer());
            Hall.tick(e.getServer());
        }
    }

    /** The Memory Hall's shrines and Flame: a right-click on their stone. */
    @SubscribeEvent
    public static void used(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && Hall.use(p, e.getPos())) {
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }

    /** The Memory Hall's smith: a right-click opens the Marks shop. */
    @SubscribeEvent
    public static void talked(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        if (SmithShop.interact(e.getEntity(), e.getTarget())) {
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void joined(net.minecraftforge.event.entity.EntityJoinLevelEvent e) {
        Duel.join(e);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide) return;
        if (e.getEntity() instanceof ServerPlayer p) {
            if (MemoryRealm.playerDied(p) || Hall.playerDied(p)) e.setCanceled(true);
        } else if (e.getEntity().getTags().contains(MemoryRealm.TAG) && !com.groid.cinematics.added.exomech.ExoBoot.endsItself(e.getEntity())) {   // the Exo Mechs: one mech down is not the fight won
            MemoryRealm.bossDied(e.getEntity());
            Hall.bossDied(e.getEntity());
        }
    }

    /** A memory's boss drops nothing: the reward is the memory's. */
    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        if (!e.getEntity().getTags().contains(MemoryRealm.TAG)) return;
        Hall.loot(e.getEntity(), e.getDrops());                             // a memory boss's first win: its own loot goes to the player
        e.setCanceled(true);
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

    /** Attuning (docs/delve/OVERHAUL.md section 6): an orb and eight gem dust at an anvil make a new facet. What it will be is decided before you pay, shown in the result. */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void attune(net.minecraftforge.event.AnvilUpdateEvent e) {
        if (!(e.getLeft().getItem() instanceof MemoryOrb) || e.getLeft().getCount() != 1 || e.getRight().getCount() < 8) return;
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(e.getRight().getItem());
        if (id == null || !id.toString().equals("apotheosis:gem_dust")) return;
        var out = e.getLeft().copy();
        long seed = e.getLeft().getOrCreateTag().hashCode() * 31L + e.getPlayer().getUUID().getLeastSignificantBits() + e.getPlayer().experienceLevel;
        com.groid.cinematics.memory.delve.Facet.attune(out, net.minecraft.util.RandomSource.create(seed));
        e.setOutput(out);
        e.setMaterialCost(8);
        e.setCost(5);
    }
}
