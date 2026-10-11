package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where players live, as the Wisp sees it: a base is a place with {@link #MIN} or more chests, barrels or shulker boxes that players have put down
 * within {@link #SPAN} blocks of each other (the Wisp's own record of placed storage, {@link WispOwned}; a chest since broken does not count).
 * Worked out from the world, not from a list anyone keeps, and refreshed every 30 minutes (bases change slowly).
 */
public final class WispBases {
    public static final int MIN = 6, SPAN = 48, RADIUS = 56;
    private static final long EVERY = 20L * 60 * 30;
    private static final Map<ResourceKey<Level>, List<BlockPos>> CACHE = new HashMap<>();
    private static final Map<ResourceKey<Level>, Long> AT = new HashMap<>();

    private WispBases() {}

    /** The centres of the bases in this dimension (cached; at most 30 minutes old). */
    public static synchronized List<BlockPos> all(ServerLevel level) {
        long now = level.getGameTime();
        Long at = AT.get(level.dimension());
        if (at != null && now - at < EVERY && now >= at) return CACHE.get(level.dimension());
        List<BlockPos> storage = new ArrayList<>();
        for (BlockPos p : WispOwned.get(level).placedIn(level))
            if (!level.hasChunkAt(p) || WispItems.storage(level.getBlockState(p))) storage.add(p);          // an unloaded chunk: assume it stands
        Map<Long, List<BlockPos>> cells = new HashMap<>();
        for (BlockPos p : storage) cells.computeIfAbsent(((long) (p.getX() >> 4) << 32) ^ ((p.getZ() >> 4) & 0xFFFFFFFFL), k -> new ArrayList<>()).add(p);
        List<BlockPos> bases = new ArrayList<>();
        for (BlockPos seed : storage) {
            List<BlockPos> in = new ArrayList<>();
            int cx = seed.getX() >> 4, cz = seed.getZ() >> 4, reach = SPAN / 16 + 1;
            for (int dx = -reach; dx <= reach; dx++)
                for (int dz = -reach; dz <= reach; dz++)
                    for (BlockPos q : cells.getOrDefault((((long) (cx + dx)) << 32) ^ ((cz + dz) & 0xFFFFFFFFL), List.of()))
                        if (Math.abs(q.getX() - seed.getX()) <= SPAN / 2 && Math.abs(q.getZ() - seed.getZ()) <= SPAN / 2 && Math.abs(q.getY() - seed.getY()) <= 24) in.add(q);
            if (in.size() < MIN) continue;
            long x = 0, y = 0, z = 0;
            for (BlockPos q : in) { x += q.getX(); y += q.getY(); z += q.getZ(); }
            BlockPos c = new BlockPos((int) (x / in.size()), (int) (y / in.size()), (int) (z / in.size()));
            boolean merged = false;
            for (BlockPos b : bases) if (Math.abs(b.getX() - c.getX()) < SPAN && Math.abs(b.getZ() - c.getZ()) < SPAN) { merged = true; break; }
            if (!merged) bases.add(c);
        }
        CACHE.put(level.dimension(), bases);
        AT.put(level.dimension(), now);
        return bases;
    }

    /** The nearest base to {@code at} within {@code r} blocks (across), or null. */
    public static BlockPos nearest(ServerLevel level, BlockPos at, int r) {
        BlockPos best = null;
        double bd = (double) r * r;
        for (BlockPos b : all(level)) {
            double d = (b.getX() - at.getX()) * (double) (b.getX() - at.getX()) + (b.getZ() - at.getZ()) * (double) (b.getZ() - at.getZ());
            if (d < bd) { bd = d; best = b; }
        }
        return best;
    }

    /** Is {@code at} in or about a base (within {@link #RADIUS} blocks of its centre)? */
    public static boolean near(ServerLevel level, BlockPos at) {
        return nearest(level, at, RADIUS) != null;
    }
}
