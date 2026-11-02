package com.groid.cinematics.added.asterion.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion built gates and a lock at the arena's entrances for its sealed boss encounter; the ported arena has none of that, so these do nothing. */
public final class MinotaurArenaEntrances {
    public static final Direction BOSS_ENTRANCE = Direction.NORTH;
    public static final Direction PLAYER_ENTRANCE = Direction.SOUTH;
    public static final BlockPos OMEGA_LOCK_POSITION = new BlockPos(0, 56, -60);
    private MinotaurArenaEntrances() {}
    public static void build(ServerLevel level) {}
    public static void breakLintel(ServerLevel level, Direction facing, float height) {}
    public static void clearBossEntryPath(ServerLevel level, float width, float height, boolean force) {}
    public static BlockPos door(Direction facing) { return new BlockPos(0, 54, facing == BOSS_ENTRANCE ? -40 : 41); }
    public static BlockPos gate(Direction facing) { return new BlockPos(0, 54, facing == BOSS_ENTRANCE ? -61 : 62); }
    public static boolean isGate(BlockPos pos) { return false; }
}
