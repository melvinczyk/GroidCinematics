package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutTest {
    private static Layout.Conn c(int x, int y, int z, Direction f) {
        return new Layout.Conn(new BlockPos(x, y, z), f, false);
    }

    private static final Set<RoomKind> FIGHT = Set.of(RoomKind.COMBAT, RoomKind.EXPLORE), BIG = Set.of(RoomKind.HALL, RoomKind.COMBAT, RoomKind.MINIBOSS, RoomKind.NEMESIS, RoomKind.EXPLORE),
            CONN = Set.of(RoomKind.PASSAGE);
    private static final Layout.Shape HALL = new Layout.Shape("hall", new Vec3i(33, 21, 33), List.of(c(0, 0, 16, Direction.WEST), c(16, 0, 32, Direction.SOUTH), c(16, 0, 0, Direction.NORTH), c(32, 0, 16, Direction.EAST)), 0, 0, false, FIGHT, 10);
    private static final Layout.Shape ARENA = new Layout.Shape("arena", new Vec3i(61, 32, 61), List.of(new Layout.Conn(new BlockPos(30, 0, 0), Direction.NORTH, true)), 0, 0, false, Set.of(), 40);
    private static final List<Layout.Shape> POOL = List.of(
            new Layout.Shape("cross", new Vec3i(45, 23, 45), List.of(c(44, 0, 22, Direction.EAST), c(0, 0, 22, Direction.WEST), c(22, 0, 0, Direction.NORTH), c(22, 0, 44, Direction.SOUTH)), 12, 2, false, BIG, 30),
            new Layout.Shape("barracks", new Vec3i(37, 13, 37), List.of(c(18, 2, 0, Direction.NORTH), c(18, 2, 36, Direction.SOUTH), c(36, 2, 18, Direction.EAST)), 12, 3, false, FIGHT, 8),
            new Layout.Shape("store", new Vec3i(17, 9, 15), List.of(c(8, 0, 0, Direction.NORTH)), 8, 3, false, Set.of(RoomKind.EXPLORE, RoomKind.TREASURE), 5),
            new Layout.Shape("arm", new Vec3i(37, 16, 37), List.of(c(18, 0, 0, Direction.NORTH)), 8, 1, false, BIG, 30),
            new Layout.Shape("corridor", new Vec3i(7, 6, 31), List.of(c(3, 0, 0, Direction.NORTH), c(3, 0, 30, Direction.SOUTH)), 12, 6, true, CONN, 3),
            new Layout.Shape("bend", new Vec3i(21, 6, 21), List.of(c(10, 0, 0, Direction.NORTH), c(20, 0, 10, Direction.EAST)), 12, 4, true, CONN, 3),
            new Layout.Shape("fork", new Vec3i(21, 6, 21), List.of(c(10, 0, 0, Direction.NORTH), c(20, 0, 10, Direction.EAST), c(0, 0, 10, Direction.WEST)), 8, 3, true, CONN, 3),
            new Layout.Shape("ramp", new Vec3i(9, 14, 25), List.of(c(4, 0, 0, Direction.NORTH), c(4, 9, 24, Direction.SOUTH)), 6, 2, true, CONN, 3));

    @Test void floorsWalkFromEntranceToEndWithBranches() {
        BlockPos o = new BlockPos(0, 64, 0);
        BoundingBox bounds = new BoundingBox(-Floor.REACH, 64 - Floor.BELOW, -Floor.REACH, Floor.REACH, 64 + Floor.ABOVE, Floor.REACH);
        int total = 0, branches = 0, passages = 0;
        for (long seed = 0; seed < 150; seed++) {
            RandomSource r = RandomSource.create(seed);
            Flow.Script s = Flow.script(Flow.Style.DEFAULT, 10, (int) (seed % 3), true, true, r);
            Layout l = Layout.flow(HALL, ARENA, POOL, s, o, bounds, r);
            assertNotNull(l, "seed " + seed);
            assertEquals("hall", l.rooms.get(0).shape.id());
            assertEquals("arena", l.rooms.get(1).shape.id());
            total += l.rooms.size();
            for (int i = 0; i < l.rooms.size(); i++) {
                Layout.Placed a = l.rooms.get(i);
                BoundingBox b = a.box;
                if (a.order < 0 && !a.shape.passage()) branches++;
                if (a.shape.passage()) passages++;
                assertTrue(b.minX() >= bounds.minX() && b.maxX() <= bounds.maxX() && b.minY() >= bounds.minY() && b.maxY() <= bounds.maxY(), "out of the plot, seed " + seed);
                for (int j = i + 1; j < l.rooms.size(); j++) assertFalse(b.intersects(l.rooms.get(j).box), "rooms " + i + " and " + j + " overlap, seed " + seed);
            }
            for (Layout.Stitch st : l.stitches)
                for (BoundingBox b : st.boxes()) for (Layout.Placed p : l.rooms) assertFalse(b.intersects(p.box), "a corridor runs through " + p.shape.id() + ", seed " + seed);
            // the spine is a walk: each room joins the next, and the end room has the one door
            int doorsToEnd = 0;
            for (Layout.Placed p : l.rooms) for (int t : p.link) if (t == 1) doorsToEnd++;
            assertEquals(1, doorsToEnd, "the end room has one way in, seed " + seed);
            boolean[] seen = new boolean[l.rooms.size()];
            ArrayDeque<Integer> q = new ArrayDeque<>(List.of(0));
            seen[0] = true;
            while (!q.isEmpty()) for (int to : l.rooms.get(q.poll()).link) if (to >= 0 && !seen[to]) {
                seen[to] = true;
                q.add(to);
            }
            for (boolean b : seen) assertTrue(b, "a room cannot be reached, seed " + seed);
        }
        assertTrue(total / 150.0 >= 14, "floors come out too small: " + total / 150.0 + " rooms on average");
        assertTrue(branches / 150.0 >= 2, "too few side rooms: " + branches / 150.0);
        assertTrue(passages / 150.0 >= 5, "too few connectors: " + passages / 150.0);
    }

    /** A loop's corridor runs from one spare doorway to another: straight, with a jog, or round one corner, and ends where it should. */
    @Test void loopsAreWalkableCorridors() {
        BlockPos o = new BlockPos(0, 64, 0);
        BoundingBox bounds = new BoundingBox(-Floor.REACH, 64 - Floor.BELOW, -Floor.REACH, Floor.REACH, 64 + Floor.ABOVE, Floor.REACH);
        int loops = 0;
        for (long seed = 0; seed < 150; seed++) {
            RandomSource r = RandomSource.create(seed);
            Layout l = Layout.flow(HALL, ARENA, POOL, new Flow.Script(List.of(Flow.Beat.HALL, Flow.Beat.ROOM, Flow.Beat.QUIET, Flow.Beat.ROOM), 1, 2, 3, 1, 3, false), o, bounds, r);
            assertNotNull(l);
            for (Layout.Stitch st : l.stitches) {
                loops++;
                for (int i = 1; i < st.path().size(); i++) {
                    BlockPos a = st.path().get(i - 1), b = st.path().get(i);
                    assertEquals(1, Math.abs(a.getX() - b.getX()) + Math.abs(a.getZ() - b.getZ()), "a gap in a corridor");
                    assertTrue(Math.abs(a.getY() - b.getY()) <= 1, "a corridor climbs more than a step");
                }
            }
        }
        assertTrue(loops >= 40, "too few loops: " + loops);
    }

    /** A huge room (Raldbthar's size) in the pool stands on every floor, not one in a few. */
    @Test void aHugeRoomStandsOnEveryFloor() {
        Layout.Shape huge = new Layout.Shape("huge", new Vec3i(85, 41, 64), List.of(c(0, 0, 32, Direction.WEST), c(84, 0, 32, Direction.EAST), c(42, 0, 0, Direction.NORTH)), 2, 1, false, BIG, 20);
        List<Layout.Shape> pool = new java.util.ArrayList<>(POOL);
        pool.add(huge);
        BlockPos o = new BlockPos(0, 64, 0);
        BoundingBox bounds = new BoundingBox(-Floor.REACH, 64 - Floor.BELOW, -Floor.REACH, Floor.REACH, 64 + Floor.ABOVE, Floor.REACH);
        int with = 0;
        for (long seed = 0; seed < 60; seed++) {
            RandomSource r = RandomSource.create(seed);
            Flow.Script s = Flow.withGrand(Flow.script(Flow.Style.DEFAULT, 10, (int) (seed % 3), true, true, r), pool);
            assertTrue(s.beats().contains(Flow.Beat.GRAND), "seed " + seed);
            Layout l = Layout.flow(HALL, ARENA, pool, s, o, bounds, r);
            assertNotNull(l, "seed " + seed);
            if (l.rooms.stream().anyMatch(p -> p.shape.id().equals("huge"))) with++;
        }
        assertTrue(with >= 57, "the huge room stood on only " + with + " of 60 floors");
        assertFalse(Flow.withGrand(Flow.script(Flow.Style.DEFAULT, 10, 0, true, true, RandomSource.create(1)), POOL).beats().contains(Flow.Beat.GRAND), "no huge room, no grand beat");
    }
}
