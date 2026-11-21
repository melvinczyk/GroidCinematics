package com.groid.cinematics.added.asterion.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** GROID: Asterion's maze structure protection (safe rooms the hunter must not enter) is not ported. */
public final class MazeNbtStructures {
    private MazeNbtStructures() {}
    public static boolean protectedHunterArea(ServerLevel level, BlockPos pos) { return false; }
}
