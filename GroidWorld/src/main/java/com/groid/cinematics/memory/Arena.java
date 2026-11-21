package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The trial room: a stone-brick disc ringed by a wall that goes up to an invisible ceiling, built on entry and cleared on exit. */
final class Arena {
    static final int R = 22, WALL_TOP = 36;

    private Arena() {}

    static AABB bounds(BlockPos o) {
        return new AABB(o.getX() - R - 2, o.getY() - 16, o.getZ() - R - 2, o.getX() + R + 3, o.getY() + WALL_TOP + 3, o.getZ() + R + 3);
    }

    static void build(ServerLevel level, BlockPos o) {
        build(level, o, "");
    }

    /** The ring; {@code terrain} "sand": its floor sand nine deep over sandstone (the Sand Maw swims in it); "water": a pool 15 across and 14 deep in a stone shore. */
    static void build(ServerLevel level, BlockPos o, String terrain) {
        clear(level, o);
        if (terrain.equals("sand") || terrain.equals("water")) {
            BlockState sand = Blocks.SAND.defaultBlockState(), stone = Blocks.SANDSTONE.defaultBlockState(), water = Blocks.WATER.defaultBlockState();
            BlockState shore = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), bed = Blocks.DEEPSLATE_TILES.defaultBlockState();
            int pool = 15, deep = 14;
            for (int dx = -R; dx <= R; dx++)
                for (int dz = -R; dz <= R; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > R) continue;
                    if (terrain.equals("sand")) {
                        for (int y = -9; y <= 0; y++) set(level, o.offset(dx, y, dz), y == -9 ? stone : sand);
                    } else if (d <= pool) {
                        for (int y = -deep; y <= 0; y++) set(level, o.offset(dx, y, dz), y == -deep ? bed : water);
                    } else if (d <= pool + 1.5) {
                        for (int y = -deep; y < 0; y++) set(level, o.offset(dx, y, dz), bed);   // the basin's wall
                    }
                }
            BlockState wall = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), barrier = Blocks.BARRIER.defaultBlockState(), lamp = Blocks.SEA_LANTERN.defaultBlockState();
            for (int dx = -R - 1; dx <= R + 1; dx++)
                for (int dz = -R - 1; dz <= R + 1; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d <= R) {
                        if (terrain.equals("water") && d > pool) set(level, o.offset(dx, 0, dz), d > R - 1.5 && ((dx + dz) & 3) == 0 ? lamp : shore);
                        set(level, o.offset(dx, WALL_TOP + 1, dz), barrier);
                    } else if (d <= R + 1.5) {
                        for (int y = terrain.equals("sand") ? -9 : 0; y <= WALL_TOP; y++) set(level, o.offset(dx, y, dz), y <= 6 ? (y == 3 && (dx + dz) % 7 == 0 ? lamp : wall) : barrier);
                    }
                }
            return;
        }
        BlockState floor = Blocks.STONE_BRICKS.defaultBlockState(), edge = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState wall = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), barrier = Blocks.BARRIER.defaultBlockState(), lamp = Blocks.SEA_LANTERN.defaultBlockState();
        for (int dx = -R - 1; dx <= R + 1; dx++)
            for (int dz = -R - 1; dz <= R + 1; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= R) {
                    set(level, o.offset(dx, 0, dz), d > R - 1.5 && ((dx + dz) & 3) == 0 ? lamp : d > R - 1.5 ? edge : floor);     // the dimension is dark: lanterns in the rim
                    set(level, o.offset(dx, WALL_TOP + 1, dz), barrier);
                } else if (d <= R + 1.5) {
                    for (int y = 0; y <= WALL_TOP; y++) set(level, o.offset(dx, y, dz), y <= 6 ? (y == 3 && (dx + dz) % 7 == 0 ? lamp : wall) : barrier);
                }
            }
    }

    static void clear(ServerLevel level, BlockPos o) {
        clearBox(level, bounds(o));
    }

    /** Everything in {@code b} but players: blocks to air, entities removed. */
    static void clearBox(ServerLevel level, AABB b) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = (int) b.minX; x <= b.maxX; x++)
            for (int z = (int) b.minZ; z <= b.maxZ; z++)
                for (int y = (int) b.minY; y <= b.maxY; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (!level.getBlockState(p).isAir()) set(level, p, air);
                }
        for (Entity e : level.getEntities((Entity) null, b, x -> !(x instanceof Player))) e.discard();
    }

    private static void set(ServerLevel level, BlockPos p, BlockState s) {
        level.setBlock(p, s, 2 | 16);                                   // no neighbour updates: it is only scenery
    }
}
