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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One room of a delve, drawn from a {@link Blueprint} in a {@link Theme}'s blocks: floors at several heights, cover and pillars, chasms with their fluid,
 * bridges, ceiling lights, the entrance at the south and (after a clear) up to three doors in the north wall. Only one room exists at a time.
 */
final class Room {
    final BlockPos o;
    final int half, height;
    final Theme theme;
    final Blueprint bp;
    final AABB bounds;
    final List<BlockPos> low = new ArrayList<>(), high = new ArrayList<>();
    private final boolean dark;

    private Room(BlockPos o, Theme theme, Blueprint bp, int height, boolean dark) {
        this.o = o;
        this.theme = theme;
        this.bp = bp;
        this.half = bp.half;
        this.height = height;
        this.dark = dark;
        int deep = bp.minFloor() - (bp.holes ? 14 : 6);
        bounds = new AABB(o.getX() - half - 4, o.getY() + deep, o.getZ() - half - 4, o.getX() + half + 5, o.getY() + height + 4, o.getZ() + half + 5);
    }

    BlockPos start() {
        return o.offset(0, 1, half - 2);
    }

    /** The floor block at ({@code dx}, {@code dz}). */
    BlockPos floorAt(int dx, int dz) {
        return o.offset(dx, bp.f(dx, dz), dz);
    }

    /** Where the middle of the room can be stood on: the nearest walkable cell to the centre. */
    BlockPos center() {
        for (int d = 0; d < half; d++)
            for (int x = -d; x <= d; x++)
                for (int z = -d; z <= d; z++)
                    if (Math.max(Math.abs(x), Math.abs(z)) == d && bp.walkable(x, z) && bp.f(x, z) != Blueprint.HOLE) return floorAt(x, z).above();
        return start();
    }

    /** The x offset of door {@code i} of {@code n}. */
    int doorX(int i, int n) {
        return n == 1 ? 0 : n == 2 ? (i == 0 ? -4 : 4) : (i - 1) * 8;
    }

    /** The standing place of pedestal {@code i} of {@code n}: the flat door band, in every layout. */
    BlockPos pedestal(int i, int n) {
        return o.offset((int) Math.round((i - (n - 1) / 2.0) * 4), 1, -half + 5);
    }

    /** The lowest y a player can stand at before they have fallen out of the room. */
    double fallY() {
        return o.getY() + bp.minFloor() - 2.5;
    }

    static Room build(ServerLevel lv, BlockPos o, Theme t, Blueprint bp, int height, boolean dark, RandomSource r) {
        Room rm = new Room(o, t, bp, height, dark);
        int half = bp.half, minF = bp.minFloor(), holeBottom = minF - 6, wallBottom = bp.holes ? holeBottom - 3 : minF - 4;
        BlockState lamp = t.light().defaultBlockState();
        for (int dx = -half - 3; dx <= half + 3; dx++)
            for (int dz = -half - 3; dz <= half + 3; dz++) {
                int ax = Math.abs(dx), az = Math.abs(dz);
                if (ax <= half && az <= half) {
                    int f = bp.f(dx, dz), tp = bp.t(dx, dz);
                    if (f == Blueprint.HOLE) {
                        if (!t.hole().equals("void")) {
                            set(lv, o.offset(dx, holeBottom - 1, dz), Theme.pick(t.wall(), r));
                            set(lv, o.offset(dx, holeBottom, dz), Theme.pick(t.wall(), r));
                            set(lv, o.offset(dx, holeBottom + 1, dz), (t.hole().equals("lava") ? Blocks.LAVA : Blocks.WATER).defaultBlockState());
                        }
                    } else {
                        Blueprint.Mat m = bp.m(dx, dz);
                        boolean thin = m == Blueprint.Mat.BRIDGE || m == Blueprint.Mat.CRUMBLE;
                        for (int y = f - (thin ? 1 : 3); y < f; y++) set(lv, o.offset(dx, y, dz), Theme.pick(t.floor(), r));
                        set(lv, o.offset(dx, f, dz), topBlock(t, m, r));
                        if (tp > 0) {
                            BlockState col = tp == Blueprint.FULL ? Theme.pick(t.pillar(), r) : Theme.pick(t.wall(), r);
                            for (int y = f + 1; y <= (tp == Blueprint.FULL ? height : Math.min(height, f + tp)); y++) set(lv, o.offset(dx, y, dz), col);
                        }
                    }
                    set(lv, o.offset(dx, height + 1, dz), !dark && ax % 5 == 0 && az % 5 == 0 ? lamp : Theme.pick(t.ceiling(), r));
                    set(lv, o.offset(dx, height + 2, dz), Theme.pick(t.ceiling(), r));
                } else if (ax <= half + 3 && az <= half + 3) {
                    boolean face = (ax == half + 1 && az <= half) || (az == half + 1 && ax <= half);
                    int along = ax == half + 1 ? dz : dx;
                    for (int y = wallBottom; y <= height + 2; y++) set(lv, o.offset(dx, y, dz), !dark && face && y == 3 && Math.floorMod(along, 5) == 0 ? lamp : Theme.pick(t.wall(), r));
                }
            }
        if (dark) set(lv, o.offset(0, height + 1, half - 2), lamp);
        Set<Long> taken = rm.props(lv, r);
        List<int[]> lo = new ArrayList<>(), hi = new ArrayList<>();
        bp.spawns(lo, hi);
        for (int[] c : lo) if (!taken.contains(key(c[0], c[1]))) rm.low.add(rm.floorAt(c[0], c[1]).above());
        for (int[] c : hi) if (!taken.contains(key(c[0], c[1]))) rm.high.add(rm.floorAt(c[0], c[1]).above());
        return rm;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private static BlockState topBlock(Theme t, Blueprint.Mat m, RandomSource r) {
        return switch (m) {
            case ACCENT -> t.accent().defaultBlockState();
            case BRIDGE -> Theme.pick(t.pillar(), r);
            case CRUMBLE -> t.crumble().defaultBlockState();
            case SLICK -> t.slick().defaultBlockState();
            case TRAP -> t.tile().defaultBlockState();
            default -> Theme.pick(t.floor(), r);
        };
    }

    private Set<Long> props(ServerLevel lv, RandomSource r) {
        Set<Long> taken = new HashSet<>();
        if (theme.props().isEmpty()) return taken;
        for (int n = half * half / 8; n > 0; n--) {
            int dx = r.nextInt(2 * half - 1) - half + 1, dz = r.nextInt(2 * half - 1) - half + 1;
            if (!bp.walkable(dx, dz) || bp.m(dx, dz) != Blueprint.Mat.FLOOR || bp.doorBand(dx, dz) || bp.entryPad(dx, dz) || Math.abs(dx) + Math.abs(dz) < 4) continue;
            BlockState s = Theme.pick(theme.props(), r);
            if (s.getBlock() instanceof CandleBlock) s = s.setValue(CandleBlock.LIT, true);
            set(lv, floorAt(dx, dz).above(), s);
            taken.add(key(dx, dz));
        }
        return taken;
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
