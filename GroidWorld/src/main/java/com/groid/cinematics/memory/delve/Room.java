package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * One room of a delve, built from a {@link Theme}'s palette in code: a walled box of {@code half} blocks each way from the plot's origin with an obstacle
 * {@link Shape}, ceiling lights, props, the entrance at the south and (after a clear) up to three doors in the north wall. Only one room exists at a time.
 */
final class Room {
    enum Shape { HALL, PILLARS, CROSS, RING, PIT }

    final BlockPos o;
    final int half, height;
    final Shape shape;
    final Theme theme;
    final AABB bounds;
    final List<BlockPos> spawns = new ArrayList<>();
    private final int[][] dy;
    private final boolean[][] solid;

    private Room(BlockPos o, Theme theme, Shape shape, int half, int height) {
        this.o = o;
        this.theme = theme;
        this.shape = shape;
        this.half = half;
        this.height = height;
        int n = 2 * half + 1;
        dy = new int[n][n];
        solid = new boolean[n][n];
        bounds = new AABB(o.getX() - half - 4, o.getY() - 6, o.getZ() - half - 4, o.getX() + half + 5, o.getY() + height + 4, o.getZ() + half + 5);
    }

    /** Where the player appears. */
    BlockPos start() {
        return o.offset(0, 1, half - 2);
    }

    BlockPos center() {
        return o.offset(0, dy[half][half] + 1, 0);
    }

    /** The x offset of door {@code i} of {@code n}. */
    int doorX(int i, int n) {
        return n == 1 ? 0 : n == 2 ? (i == 0 ? -4 : 4) : (i - 1) * 8;
    }

    /** The standing place of pedestal {@code i} of {@code n} (a flat row near the north wall in every shape). */
    BlockPos pedestal(int i, int n) {
        return o.offset((int) Math.round((i - (n - 1) / 2.0) * 4), 1, -half + 5);
    }

    static Room build(ServerLevel lv, BlockPos o, Theme t, Shape shape, int half, int height, boolean dark, RandomSource r) {
        Room rm = new Room(o, t, shape, half, height);
        rm.shape(r);
        BlockState ceilingLight = t.light().defaultBlockState();
        for (int dx = -half - 3; dx <= half + 3; dx++)
            for (int dz = -half - 3; dz <= half + 3; dz++) {
                int ax = Math.abs(dx), az = Math.abs(dz);
                if (ax <= half && az <= half) {
                    int f = rm.dy[dx + half][dz + half];
                    for (int y = f - 3; y <= f; y++) set(lv, o.offset(dx, y, dz), Theme.pick(t.floor(), r));
                    if (rm.solid[dx + half][dz + half]) {
                        BlockState p = rm.shape == Shape.CROSS ? Theme.pick(t.wall(), r) : Theme.pick(t.pillar(), r);
                        for (int y = f + 1; y <= height; y++) set(lv, o.offset(dx, y, dz), p);
                    }
                    boolean lamp = !dark && ax % 5 == 0 && az % 5 == 0;
                    set(lv, o.offset(dx, height + 1, dz), lamp ? ceilingLight : Theme.pick(t.ceiling(), r));
                    set(lv, o.offset(dx, height + 2, dz), Theme.pick(t.ceiling(), r));
                } else if (ax <= half + 3 && az <= half + 3) {
                    boolean face = (ax == half + 1 && az <= half) || (az == half + 1 && ax <= half);
                    int along = ax == half + 1 ? dz : dx;
                    for (int y = -4; y <= height + 2; y++) {
                        boolean lamp = !dark && face && y == 3 && Math.floorMod(along, 6) == 0;
                        set(lv, o.offset(dx, y, dz), lamp ? ceilingLight : Theme.pick(t.wall(), r));
                    }
                }
            }
        if (dark) set(lv, rm.o.offset(0, height + 1, half - 2), ceilingLight);
        rm.props(lv, r);
        rm.collectSpawns();
        return rm;
    }

    private void shape(RandomSource r) {
        for (int dx = -half; dx <= half; dx++)
            for (int dz = -half; dz <= half; dz++) {
                int ax = Math.abs(dx), az = Math.abs(dz), i = dx + half, j = dz + half;
                double d = Math.sqrt(dx * dx + dz * dz);
                switch (shape) {
                    case PILLARS -> solid[i][j] = Math.floorMod(dx + half - 4, 6) == 0 && Math.floorMod(dz + half - 4, 6) == 0 && dz > -half + 5 && dz < half - 3 && (ax >= 3 || az >= 3);
                    case CROSS -> solid[i][j] = ax >= 4 && az >= 4 && ax <= half - 2 && az <= half - 2;
                    case RING -> {
                        if (d <= 4) dy[i][j] = 1;
                        solid[i][j] = half >= 10 && ax == 8 && az == 8;
                    }
                    case PIT -> dy[i][j] = d <= 6 ? -3 : d <= 7.5 ? -1 : 0;
                    default -> { }
                }
            }
    }

    private void props(ServerLevel lv, RandomSource r) {
        if (theme.props().isEmpty()) return;
        for (int n = half * half / 10; n > 0; n--) {
            int dx = r.nextInt(2 * half - 1) - half + 1, dz = r.nextInt(2 * half - 1) - half + 1;
            if (solid[dx + half][dz + half] || dy[dx + half][dz + half] != 0 || dz < -half + 3 || Math.abs(dx) + Math.abs(dz - (half - 2)) < 4) continue;
            BlockState s = Theme.pick(theme.props(), r);
            if (s.getBlock() instanceof CandleBlock) s = s.setValue(CandleBlock.LIT, true);
            set(lv, o.offset(dx, 1, dz), s);
            solid[dx + half][dz + half] = true;                         // taken: nothing spawns on it
        }
    }

    private void collectSpawns() {
        for (int dx = -half + 1; dx <= half - 1; dx++)
            for (int dz = -half + 1; dz <= half - 1; dz++) {
                if (solid[dx + half][dz + half]) continue;
                if (Math.abs(dx) + Math.abs(dz - (half - 2)) < 8) continue;
                spawns.add(o.offset(dx, dy[dx + half][dz + half] + 1, dz));
            }
    }

    /** Opens {@code n} doors in the north wall: a framed recess two deep, walked into to choose. */
    void carveDoors(ServerLevel lv, int n) {
        BlockState air = Blocks.AIR.defaultBlockState(), frame = theme.accent().defaultBlockState(), light = theme.light().defaultBlockState();
        for (int i = 0; i < n; i++) {
            int x = doorX(i, n);
            for (int dx = x - 1; dx <= x + 1; dx++)
                for (int y = 1; y <= 3; y++)
                    for (int dz = -half - 2; dz <= -half - 1; dz++) set(lv, o.offset(dx, y, dz), air);
            for (int y = 1; y <= 4; y++) {
                set(lv, o.offset(x - 2, y, -half - 1), frame);
                set(lv, o.offset(x + 2, y, -half - 1), frame);
            }
            for (int dx = x - 2; dx <= x + 2; dx++) set(lv, o.offset(dx, 4, -half - 1), frame);
            set(lv, o.offset(x, 2, -half - 3), light);
        }
    }

    /** Every block and non-player entity of the room's volume, gone. */
    void clear(ServerLevel lv) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = (int) bounds.minX; x <= bounds.maxX; x++)
            for (int z = (int) bounds.minZ; z <= bounds.maxZ; z++)
                for (int y = (int) bounds.minY; y <= bounds.maxY; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (!lv.getBlockState(p).isAir()) set(lv, p, air);
                }
        for (Entity e : lv.getEntities((Entity) null, bounds, x -> !(x instanceof Player))) e.discard();
    }

    static void set(ServerLevel lv, BlockPos p, BlockState s) {
        lv.setBlock(p, s, 2 | 16);                                      // no neighbour updates: it is scenery
    }
}
