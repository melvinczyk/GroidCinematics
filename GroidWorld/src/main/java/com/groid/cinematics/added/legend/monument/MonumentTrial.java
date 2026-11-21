package com.groid.cinematics.added.legend.monument;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * GROID (by hand, never overwritten by tools/port_legendary.py): what a Domain reads of its fight. The original's MonumentTrial also ran the summoning,
 * offerings, progress and rewards; here that is {@link com.groid.cinematics.added.legend.arena.LegendArena} (one fight on a memory plot), which holds one.
 */
public final class MonumentTrial {
    private final ServerLevel level;
    private final BlockPos center;
    private final Legend legend;
    private final UUID id = UUID.randomUUID(), looseId = UUID.randomUUID();

    public MonumentTrial(ServerLevel level, BlockPos center, Legend legend) {
        this.level = level;
        this.center = center;
        this.legend = legend;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos center() {
        return center;
    }

    public Legend legend() {
        return legend;
    }

    public UUID id() {
        return id;
    }

    public UUID looseId() {
        return looseId;
    }

    /** A line to everyone near the Monument (80 blocks, as the original). */
    public void broadcast(Component line) {
        for (ServerPlayer p : level.players())
            if (p.blockPosition().distSqr(center) <= 80 * 80) p.sendSystemMessage(line);
    }
}
