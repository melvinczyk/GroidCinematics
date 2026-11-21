package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A run's plot in the Memory dimension: one run per plot, a grid near the origin (kept near it so distance-scaled mobs stay modest). A plot is free
 * again as soon as its run ends, and every plot is cleared before it is built on.
 */
final class Plots {
    /** 384 apart: a delve floor may spread delve/Floor.REACH (172) each way from its plot's centre, so 40 blocks of void lie between two runs' floors. */
    static final int SPACING = 768, SIDE = 8, Y = 64;
    private static final Set<Integer> USED = new HashSet<>();

    private Plots() {}

    /** The plot at the origin: never a run's, it is where the delve fights Asterion's Minotaur in its own arena (delve/MinotaurBout). */
    static final int ARENA = SIDE / 2 * SIDE + SIDE / 2;

    /**
     * Hall boss fights get their own plots, far from every run and from each other (docs/delve/MEMORY_HALL.md, "Far arenas"): nothing else of the dimension
     * (the Delve's floors, other fights, the hall) is ever in view of a boss room whose roof is open. Slots FAR + i, 4096 apart from x 24000.
     */
    static final int FAR = 1000, FAR_STEP = 4096, FAR_X = 24000, FAR_SIDE = 4;
    private static final Set<Integer> FAR_USED = new HashSet<>();

    static synchronized int takeFar() {
        for (int i = 0; i < FAR_SIDE * FAR_SIDE; i++) if (FAR_USED.add(i)) return FAR + i;
        return -1;
    }

    /** The lowest free slot, or -1 when all {@code SIDE*SIDE} are taken. */
    static synchronized int take() {
        for (int i = 0; i < SIDE * SIDE; i++) if (i != ARENA && USED.add(i)) return i;
        return -1;
    }

    static synchronized void free(int slot) {
        if (slot >= FAR) FAR_USED.remove(slot - FAR);
        else USED.remove(slot);
    }

    /** The plot's centre (the arena's floor). */
    static BlockPos origin(int slot) {
        if (slot >= FAR) return new BlockPos(FAR_X + (slot - FAR) % FAR_SIDE * FAR_STEP, Y, (slot - FAR) / FAR_SIDE * FAR_STEP);
        int x = (slot % SIDE - SIDE / 2) * SPACING, z = (slot / SIDE - SIDE / 2) * SPACING;
        return new BlockPos(x, Y, z);
    }
}
