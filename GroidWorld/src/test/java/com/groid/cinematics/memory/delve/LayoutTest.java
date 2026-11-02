package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutTest {
    /** Rooms shaped like the Ancient Keep's: a hub with a main doorway, a guardian arena, crossroads, halls, a shaft up, a dead end. */
    private static Layout.Conn c(int x, int y, int z, Direction f) {
        return new Layout.Conn(new BlockPos(x, y, z), f, false);
    }

    private static final Layout.Shape HALL = new Layout.Shape("hall", new Vec3i(33, 21, 44), List.of(c(0, 0, 22, Direction.WEST), new Layout.Conn(new BlockPos(14, 0, 43), Direction.SOUTH, true),
            c(16, 0, 0, Direction.NORTH), c(32, 0, 22, Direction.EAST)), 0, 0);
    private static final Layout.Shape ARENA = new Layout.Shape("arena", new Vec3i(61, 32, 61), List.of(new Layout.Conn(new BlockPos(28, 0, 0), Direction.NORTH, true)), 0, 0);
    private static final List<Layout.Shape> POOL = List.of(
            new Layout.Shape("cross", new Vec3i(45, 23, 45), List.of(c(44, 0, 22, Direction.EAST), c(0, 13, 22, Direction.WEST), c(22, 13, 0, Direction.NORTH), c(22, 13, 44, Direction.SOUTH)), 12, 1),
            new Layout.Shape("barracks", new Vec3i(37, 13, 37), List.of(c(18, 2, 0, Direction.NORTH), c(18, 2, 36, Direction.SOUTH), c(36, 2, 18, Direction.EAST)), 12, 2),
            new Layout.Shape("tram", new Vec3i(32, 13, 39), List.of(c(14, 3, 0, Direction.NORTH), c(14, 3, 38, Direction.SOUTH), c(31, 3, 19, Direction.EAST)), 10, 2),
            new Layout.Shape("water", new Vec3i(25, 32, 41), List.of(c(12, 19, 0, Direction.NORTH), c(12, 19, 40, Direction.SOUTH)), 9, 1),
            new Layout.Shape("up", new Vec3i(30, 27, 23), List.of(c(29, 0, 11, Direction.EAST), c(5, 26, 11, Direction.UP)), 6, 1),
            new Layout.Shape("down", new Vec3i(31, 12, 31), List.of(c(6, 0, 15, Direction.DOWN), c(30, 0, 15, Direction.EAST)), 6, 1),
            new Layout.Shape("storage", new Vec3i(47, 17, 34), List.of(c(23, 0, 0, Direction.NORTH)), 8, 2));

    @Test void floorsAreJoinedAndNeverOverlap() {
        BlockPos o = new BlockPos(0, 64, 0);
        BoundingBox bounds = new BoundingBox(-118, 24, -118, 118, 164, 118);
        int total = 0;
        for (long seed = 0; seed < 120; seed++) {
            Layout l = Layout.grow(HALL, ARENA, POOL, 9, o, bounds, RandomSource.create(seed));
            assertNotNull(l, "seed " + seed);
            assertEquals("hall", l.rooms.get(0).shape.id());
            assertEquals("arena", l.rooms.get(1).shape.id());
            total += l.rooms.size();
            for (int i = 0; i < l.rooms.size(); i++) {
                Layout.Placed a = l.rooms.get(i);
                BoundingBox b = a.box;
                assertTrue(b.minX() >= bounds.minX() && b.maxX() <= bounds.maxX() && b.minY() >= bounds.minY() && b.maxY() <= bounds.maxY(), "out of the plot, seed " + seed);
                for (int j = i + 1; j < l.rooms.size(); j++) assertFalse(b.intersects(l.rooms.get(j).box), "rooms " + i + " and " + j + " overlap, seed " + seed);
                for (int d = 0; d < a.link.length; d++) {
                    int to = a.link[d];
                    if (to < 0) continue;
                    Layout.Placed t = l.rooms.get(to);
                    int back = -1;
                    for (int e = 0; e < t.link.length; e++) if (t.link[e] == i && t.door(e).equals(a.door(d).relative(a.facing(d)))) back = e;
                    assertTrue(back >= 0, "door " + d + " of room " + i + " does not meet a door of room " + to + ", seed " + seed);
                    assertEquals(a.facing(d).getOpposite(), t.facing(back));
                }
            }
            boolean[] seen = new boolean[l.rooms.size()];
            ArrayDeque<Integer> q = new ArrayDeque<>(List.of(0));
            seen[0] = true;
            while (!q.isEmpty()) for (int to : l.rooms.get(q.poll()).link) if (to >= 0 && !seen[to]) {
                seen[to] = true;
                q.add(to);
            }
            for (boolean s : seen) assertTrue(s, "a room cannot be reached, seed " + seed);
        }
        assertTrue(total / 120.0 >= 9, "floors come out too small: " + total / 120.0 + " rooms on average");
    }
}
