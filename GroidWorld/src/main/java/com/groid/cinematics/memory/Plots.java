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

    /** The lowest free slot, or -1 when all {@code SIDE*SIDE} are taken. */
    static synchronized int take() {
        for (int i = 0; i < SIDE * SIDE; i++) if (i != ARENA && USED.add(i)) return i;
        return -1;
    }

    static synchronized void free(int slot) {
        USED.remove(slot);
    }

    /** The plot's centre (the arena's floor). */
    static BlockPos origin(int slot) {
        int x = (slot % SIDE - SIDE / 2) * SPACING, z = (slot / SIDE - SIDE / 2) * SPACING;
        return new BlockPos(x, Y, z);
    }
}
