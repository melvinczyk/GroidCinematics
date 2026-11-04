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
        boolean passage = false;
        if (room.has("kinds")) {
            passage = room.getAsJsonArray("kinds").size() == 1 && room.getAsJsonArray("kinds").get(0).getAsString().equalsIgnoreCase("passage");
        }
        int weight = room.has("weight") ? room.get("weight").getAsInt() : 1;
        int max = room.has("max") ? room.get("max").getAsInt() : 1;
        return new Layout.Shape(id, new Vec3i(size.getInt(0), size.getInt(1), size.getInt(2)), conns, weight, max, passage);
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
            long rooms = 0;
            for (long seed = 0; seed < 40; seed++) {
                String end = boss != null && seed % 2 == 1 ? boss : guardian;
                Layout l = Layout.grow(shapes.get(start), shapes.get(end), pool, size, o, bounds, RandomSource.create(seed));
                assertNotNull(l, set + " seed " + seed + ": no floor");
                rooms += l.rooms.size();
                check(l, set + " seed " + seed);
            }
            assertTrue(rooms / 40.0 >= size * 0.6, set + ": floors come out too small: " + rooms / 40.0);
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
        Layout.Placed s = l.rooms.get(0);
        boolean wayOn = false;
        for (int d = 0; d < s.link.length; d++) if (s.link[d] >= 0 && !s.shape.conns().get(d).main()) wayOn = true;
        assertTrue(wayOn, where + ": the start's only way out is its barred main door");
        assertEquals(1, s.link[mainDoor(s)], where + ": the main door does not reach the guardian");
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
                for (int e = 0; e < t.link.length; e++) if (t.link[e] == i && t.door(e).equals(p.door(d).relative(p.facing(d))) && t.facing(e) == p.facing(d).getOpposite()) meets = true;
                assertTrue(meets, where + ": a door of " + p.shape.id() + " does not meet its neighbour " + t.shape.id());
            }
            if (p.shape.passage()) assertTrue(links >= 2, where + ": passage " + p.shape.id() + " leads nowhere");
        }
    }

    private static int mainDoor(Layout.Placed s) {
        for (int d = 0; d < s.link.length; d++) if (s.shape.conns().get(d).main()) return d;
        return -1;
    }
}
