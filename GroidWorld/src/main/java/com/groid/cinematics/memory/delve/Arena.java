package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Whether a room can hold a fight (docs/delve/FLOW.md). A room's {@link Space} is measured from its collision geometry by {@code tools/room_meta.py}: a big room full of
 * columns scores low, a smaller open one high, so a boss goes by what is really free and not by the box. {@link #fits} sets a foe's body and moves against it.
 */
public final class Arena {
    /**
     * What a room holds. {@code clear}: the side of its largest square of level floor with nothing in it; {@code head}: the air over that square; {@code floor}: cells a
     * player can stand on; {@code spot}: the middle of that square, feet height, in the template's frame, where a boss is brought in.
     */
    public record Space(int clear, int head, int floor, BlockPos spot) {
        static final Space UNKNOWN = new Space(0, 0, 0, BlockPos.ZERO);
    }

    /** The least a room of each sort must offer, whatever the foe. The tests hold every set to these. */
    public static final int MINIBOSS_CLEAR = 17, MINIBOSS_HEAD = 7, ROOM_CLEAR = 24, ROOM_HEAD = 8, BOSS_CLEAR = 36, BOSS_HEAD = 12;
    /** Below this a room is too cramped to fight in at all: it stays quiet. */
    public static final int FIGHT_CLEAR = 5, FIGHT_FLOOR = 140;

    private static Map<String, Space> spaces;

    private Arena() {}

    /** A template's measured space, or {@link Space#UNKNOWN}. */
    public static synchronized Space space(String template) {
        if (spaces == null) load();
        return spaces.getOrDefault(template, Space.UNKNOWN);
    }

    private static void load() {
        spaces = new HashMap<>();
        try (var in = Arena.class.getResourceAsStream("/data/groidcinematics/memory/delve/room_meta.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                spaces.put(e.getKey(), new Space(o.get("clear").getAsInt(), o.get("head").getAsInt(), o.get("floor").getAsInt(),
                        new BlockPos(o.get("sx").getAsInt(), o.get("sy").getAsInt(), o.get("sz").getAsInt())));
            }
        } catch (Exception e) {
            GroidCinematics.LOG.error("[delve] cannot read room_meta.json", e);
        }
    }

    /** The clear floor a foe needs: room to circle a body {@code width} wide, more for a tall one, more again for moves that fill a room. */
    public static int needClear(Encounters.Tier tier, double width, List<Encounters.Move> moves) {
        int need = (int) Math.ceil(width * 5) + 6;
        if (moves.contains(Encounters.Move.CHARGE) || moves.contains(Encounters.Move.STORM)) need += 3;
        if (moves.contains(Encounters.Move.FIELD) || moves.contains(Encounters.Move.BARRAGE)) need += 2;
        return Math.max(tier == Encounters.Tier.BOSS ? ROOM_CLEAR : MINIBOSS_CLEAR, need);
    }

    /** The air a foe needs over the floor: its height and a jump. */
    public static int needHead(Encounters.Tier tier, double height) {
        return Math.max(tier == Encounters.Tier.BOSS ? ROOM_HEAD : MINIBOSS_HEAD, (int) Math.ceil(height) + 3);
    }

    /** Whether a foe of this tier, body and moves can fight in {@code room}. */
    public static boolean fits(Encounters.Tier tier, double width, double height, List<Encounters.Move> moves, Space room) {
        return room.clear() >= needClear(tier, width, moves) && room.head() >= needHead(tier, height);
    }
}
