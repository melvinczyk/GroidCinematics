package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Real floors, from every set's real templates: every door faces its box's outside, the start always has a way on besides its barred main door, every
 * room is reached, no passage ends in nothing. Inside a room (walls, sills, ladders) is the static walk's job: {@code tools/door_audit.py}.
 */
class DelveFloorsTest {
    private static final Map<String, Direction> FACES = Map.of("north", Direction.NORTH, "south", Direction.SOUTH, "west", Direction.WEST, "east", Direction.EAST,
            "up", Direction.UP, "down", Direction.DOWN);

    private static InputStream res(String path) {
        InputStream in = DelveFloorsTest.class.getResourceAsStream(path);
        assertNotNull(in, path);
        return in;
    }

    private static Layout.Shape shape(JsonObject room) throws IOException {
        String template = room.get("template").getAsString();
        String id = room.get("id").getAsString();
        CompoundTag nbt = NbtIo.readCompressed(res("/data/" + template.replace(":", "/structures/") + ".nbt"));
        ListTag size = nbt.getList("size", Tag.TAG_INT);
        ListTag palette = nbt.getList("palette", Tag.TAG_COMPOUND);
        List<Layout.Conn> conns = new ArrayList<>();
        ListTag blocks = nbt.getList("blocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag b = blocks.getCompound(i);
            CompoundTag state = palette.getCompound(b.getInt("state"));
            if (!state.getString("Name").equals("minecraft:jigsaw")) continue;
            ListTag p = b.getList("pos", Tag.TAG_INT);
            Direction f = FACES.get(state.getCompound("Properties").getString("orientation").split("_")[0]);
            conns.add(new Layout.Conn(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)), f, b.getCompound("nbt").getString("pool").contains("main_path")));
        }
        java.util.Set<RoomKind> kinds = java.util.EnumSet.noneOf(RoomKind.class);
        if (room.has("kinds")) for (JsonElement k : room.getAsJsonArray("kinds")) kinds.add(RoomKind.valueOf(k.getAsString().toUpperCase(java.util.Locale.ROOT)));
        boolean passage = kinds.size() == 1 && kinds.contains(RoomKind.PASSAGE);
        int weight = room.has("weight") ? room.get("weight").getAsInt() : 1;
        int max = room.has("max") ? room.get("max").getAsInt() : 1;
        return new Layout.Shape(id, new Vec3i(size.getInt(0), size.getInt(1), size.getInt(2)), conns, weight, max, passage, kinds, 0);
    }

    @Test
    void everySetLaysOutFloorsAPlayerCanWalk() throws IOException {
        JsonObject root = JsonParser.parseReader(new InputStreamReader(res("/data/groidcinematics/memory/delve/themes.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        BlockPos o = new BlockPos(0, 64, 0);
        BoundingBox bounds = new BoundingBox(-Floor.REACH, 64 - Floor.BELOW, -Floor.REACH, Floor.REACH, 64 + Floor.ABOVE, Floor.REACH);      // as Floor.build
        for (JsonElement te : root.getAsJsonArray("themes")) {
            JsonObject t = te.getAsJsonObject();
            String set = t.get("id").getAsString(), start = t.get("start").getAsString(), guardian = t.get("guardian").getAsString();
            String boss = t.has("boss_room") ? t.get("boss_room").getAsString() : null;
            Map<String, Layout.Shape> shapes = new HashMap<>();
            List<Layout.Shape> pool = new ArrayList<>();
            for (JsonElement re : t.getAsJsonArray("rooms")) {
                Layout.Shape s = shape(re.getAsJsonObject());
                shapes.put(s.id(), s);
                for (Layout.Conn c : s.conns()) assertTrue(onFace(s, c), set + "/" + s.id() + ": door at " + c.pos() + " looking " + c.facing() + " is not on the box's face");
                if (!s.id().equals(start) && !s.id().equals(guardian) && !s.id().equals(boss)) pool.add(s);
            }
            int size = t.has("size") ? t.get("size").getAsInt() : 9;
            Flow.Style style = DelveData.style(t);
            long smiths = 0, rooms = 0, main = 0, passages = 0, branches = 0, stitches = 0, spineStops = 0, grandFloors = 0, grands = 0;
            boolean hasGrand = pool.stream().anyMatch(Flow::grand);
            for (long seed = 0; seed < 40; seed++) {
                String end = boss != null && seed % 2 == 1 ? boss : guardian;
                RandomSource r = RandomSource.create(seed);
                int floor = (int) (seed % 3);
                Layout l = Layout.flow(shapes.get(start), shapes.get(end), pool, Flow.withGrand(Flow.script(style, size, floor, floor > 0, floor > 0, r), pool), o, bounds, r);   // as Floor.place
                assertNotNull(l, set + " seed " + seed + ": no floor");
                long g = l.rooms.stream().filter(p -> Flow.grand(p.shape)).count();
                grands += g;
                if (g > 0) grandFloors++;
                if (l.rooms.stream().anyMatch(p -> p.shape.kinds().contains(RoomKind.SMITH))) smiths++;
                rooms += l.rooms.size();
                stitches += l.stitches.size();
                for (Layout.Placed p : l.rooms) {
                    if (p.shape.passage()) passages++;
                    else if (p.order < 0) branches++;
                    else spineStops++;
                }
                check(l, set + " seed " + seed);
            }
            System.out.printf("[flow] %s: %.1f rooms a floor: %.1f stops on the way, %.1f connectors, %.1f side rooms, %.1f loops; huge rooms on %d of 40 floors, %.1f a floor%n", set, rooms / 40.0, spineStops / 40.0, passages / 40.0, branches / 40.0, stitches / 40.0, grandFloors, grands / 40.0);
            assertEquals(40, smiths, set + ": a floor without its blacksmith's shop (" + smiths + " of 40 have one)");
            assertTrue(hasGrand, set + ": no room of Raldbthar's size (Flow.GRAND_AREA): every set needs its huge rooms");
            assertTrue(grandFloors >= 36, set + ": a huge room on only " + grandFloors + " of 40 floors");
            assertTrue(spineStops / 40.0 >= 4, set + ": the way on is too short: " + spineStops / 40.0);
            assertTrue(passages / 40.0 >= 3, set + ": too few connectors: " + passages / 40.0);
            assertTrue(branches / 40.0 >= 1.5, set + ": too few side rooms: " + branches / 40.0);
        }
    }

    private static boolean onFace(Layout.Shape s, Layout.Conn c) {
        BlockPos p = c.pos();
        Vec3i z = s.size();
        return switch (c.facing()) {
            case NORTH -> p.getZ() == 0;
            case SOUTH -> p.getZ() == z.getZ() - 1;
            case WEST -> p.getX() == 0;
            case EAST -> p.getX() == z.getX() - 1;
            case DOWN -> p.getY() == 0;
            case UP -> p.getY() == z.getY() - 1;
        };
    }

    private static void check(Layout l, String where) {
        int into = 0;
        for (Layout.Placed p : l.rooms) for (int t : p.link) if (t == 1) into++;
        assertEquals(1, into, where + ": the end room must have one way in");
        boolean[] seen = new boolean[l.rooms.size()];
        ArrayDeque<Integer> q = new ArrayDeque<>(List.of(0));
        seen[0] = true;
        while (!q.isEmpty()) {
            int at = q.poll();
            for (int to : l.rooms.get(at).link) if (to >= 0 && !seen[to]) {
                seen[to] = true;
                q.add(to);
            }
        }
        for (int i = 0; i < seen.length; i++) {
            Layout.Placed p = l.rooms.get(i);
            assertTrue(seen[i], where + ": room " + p.shape.id() + " cannot be reached");
            int links = 0;
            for (int d = 0; d < p.link.length; d++) {
                int to = p.link[d];
                if (to < 0) continue;
                links++;
                Layout.Placed t = l.rooms.get(to);
                boolean meets = false;
                for (int e = 0; e < t.link.length; e++) if (t.link[e] == i) {
                    boolean touching = t.door(e).equals(p.door(d).relative(p.facing(d))) && t.facing(e) == p.facing(d).getOpposite();
                    boolean stitched = false;
                    for (Layout.Stitch st : l.stitches) stitched |= st.path().get(0).equals(p.door(d).relative(p.facing(d))) || st.path().get(st.path().size() - 1).equals(p.door(d).relative(p.facing(d)));
                    if (touching || stitched) meets = true;
                }
                assertTrue(meets, where + ": a door of " + p.shape.id() + " does not meet its neighbour " + t.shape.id());
            }
            if (p.shape.passage()) assertTrue(links >= 2, where + ": passage " + p.shape.id() + " leads nowhere");
        }
    }

}
