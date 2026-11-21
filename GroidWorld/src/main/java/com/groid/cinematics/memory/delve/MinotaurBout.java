package com.groid.cinematics.memory.delve;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.entity.MinotaurAxeEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.worldgen.ArenaBuilder;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import com.groid.cinematics.added.asterion.worldgen.WorldGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * The Labyrinth of Asterion ends with Asterion's own Minotaur, fought where its AI expects to be: its catacomb arena round the Memory dimension's origin (x and z within
 * 61, floor y 54), the plot kept free for it ({@link com.groid.cinematics.memory.Plots}). The arena is built when the boss room is entered, as {@code /groid asterion
 * fight} builds it; the player comes in by the south gate and the Minotaur through the north one. One bout at a time: a second run that gets here meanwhile gets the
 * memory boss instead.
 */
public final class MinotaurBout {
    static final ResourceLocation ID = Asterion.id("minotaur");
    private static final AABB ARENA = new AABB(-ArenaBuilder.RADIUS - 4, ArenaBuilder.FLOOR_Y - 4, -ArenaBuilder.RADIUS - 4, ArenaBuilder.RADIUS + 4, ArenaBuilder.FLOOR_Y + 52,
            ArenaBuilder.RADIUS + 4);
    @Nullable private static UUID holder;

    private MinotaurBout() {}

    /** Builds the arena and brings {@code p} in by the south gate; false when another run holds the arena. */
    public static boolean begin(ServerLevel level, ServerPlayer p) {
        if (holder != null && !holder.equals(p.getUUID()) && level.getServer().getPlayerList().getPlayer(holder) != null) return false;
        holder = p.getUUID();
        sweep(level);
        gate(level, true);
        ArenaBuilder.place(level);
        p.teleportTo(level, 0.5, 55.0, 30.5, 180f, 0f);
        p.fallDistance = 0;
        return true;
    }

    /**
     * Wakes the Minotaur behind the north gate: a little after {@link #begin}, once the player's own chunks hold the arena (a Minotaur made in chunks only the
     * building loaded is saved and reloaded at once, and loses its entrance). It, or null when it could not be made.
     */
    @Nullable
    public static MinotaurEntity wake(ServerLevel level, ServerPlayer p) {
        MinotaurEntity boss = MinotaurEntity.activateCenterBoss(level, p, null, MinotaurArenaEntrances.PLAYER_ENTRANCE);
        if (boss != null) boss.addTag(com.groid.cinematics.memory.MemoryRealm.TAG);
        return boss;
    }

    /** The chunks behind the north gate, where the Minotaur waits for its entrance: kept loaded for the bout, however far the player stands. */
    private static void gate(ServerLevel level, boolean load) {
        for (int cx = -1; cx <= 0; cx++)
            for (int cz = -4; cz <= -2; cz++) level.setChunkForced(cx, cz, load);
    }

    /** Whether {@code at} is in the arena: a fall check must not send the player back to the floor from here. */
    static boolean inside(net.minecraft.world.phys.Vec3 at) {
        return ARENA.contains(at);
    }

    /** The bout is over (won, lost or abandoned): the Minotaur and its axes gone, the arena disarmed and free for the next run. */
    public static void end(ServerLevel level, UUID player) {
        if (holder == null || !holder.equals(player)) return;
        sweep(level);
        gate(level, false);
        WorldGenerator.disarmBossArena();
        holder = null;
    }

    private static void sweep(ServerLevel level) {
        for (Entity e : level.getEntities((Entity) null, ARENA, e -> e instanceof MinotaurEntity || e instanceof MinotaurAxeEntity)) e.discard();
    }
}
