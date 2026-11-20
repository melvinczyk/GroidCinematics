package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A room set and its mob table (data/groidcinematics/memory/delve/themes.json): authored rooms (structure templates whose jigsaw blocks are the doorways) that
 * {@link Layout} joins into a floor, the start room (its "main" doorway leads to the guardian room), the guardian room, how many rooms a floor has, and who
 * lives there. {@code boss}: the final floor's boss, or null for the orb tier's memory boss. {@code bossRoom}: the room the last floor ends in instead of the
 * guardian room, or null.
 */
public record Theme(String id, String name, List<Piece> pieces, String start, String guardian, int rooms, List<Family> families, List<ResourceLocation> elites,
                    @Nullable ResourceLocation boss, ResourceLocation seal, ResourceLocation bars, @Nullable String bossRoom, Flow.Style flow, Corridor corridor) {
    /** A set's stone for the corridors that close loops (docs/delve/FLOW.md): walls, floor, the posts and lights along them, the steps of a flight. */
    /**
     * A loop's corridor. {@code cave} (null for a built one): a tunnel through rock instead of a hall: its walls bulge in, its roof drops, its floor is
     * rough, lit by {@code cave.lamp} set in the rock, {@code cave.growth} on its walls, {@code cave.pipe} run along its roof (docs/delve/GRAND_ROOMS.md, "Toxic").
     */
    public record Corridor(ResourceLocation wall, ResourceLocation floor, ResourceLocation post, ResourceLocation light, ResourceLocation stairs, @javax.annotation.Nullable Cave cave) {
        static final Corridor PLAIN = new Corridor(new ResourceLocation("stone_bricks"), new ResourceLocation("stone_bricks"), new ResourceLocation("chiseled_stone_bricks"),
                new ResourceLocation("lantern"), new ResourceLocation("stone_brick_stairs"), null);
    }

    public record Cave(ResourceLocation rough, ResourceLocation lamp, @javax.annotation.Nullable ResourceLocation growth, @javax.annotation.Nullable ResourceLocation pipe) {}

    public Theme(String id, String name, List<Piece> pieces, String start, String guardian, int rooms, List<Family> families, List<ResourceLocation> elites,
                 @Nullable ResourceLocation boss, ResourceLocation seal, ResourceLocation bars, @Nullable String bossRoom) {
        this(id, name, pieces, start, guardian, rooms, families, elites, boss, seal, bars, bossRoom, Flow.Style.DEFAULT, Corridor.PLAIN);
    }

    /**
     * What a foe does in a fight (docs/delve/ENCOUNTERS.md). The last four are given a knack that does the job whatever the mob does by itself: a support mends,
     * a defender shields those near it, a summoner calls more, a disruptor snares you.
     */
    public enum Role { MELEE, RANGED, SKIRMISHER, BRUTE, FLYER, SUPPORT, DEFENDER, SUMMONER, DISRUPTOR }

    /** One entry in a set's table: what it costs the director, when it first appears and how often it is drawn. */
    public record Family(ResourceLocation entity, Role role, int cost, int min, int weight) {}

    /**
     * A room template: how often and how many times a floor it is used, and what it may be used for (fights, or a quiet room: shrine, altar, rest, treasure).
     * {@code variants}: other templates of the same room (same size and doorways, other cover, traps and props), one drawn each time the room is placed.
     */
    public record Piece(String id, ResourceLocation template, int weight, int max, List<RoomKind> kinds, List<ResourceLocation> variants, Arena.Space space, int descent) {
        /** A room used from the first Descent up. */
        public Piece(String id, ResourceLocation template, int weight, int max, List<RoomKind> kinds, List<ResourceLocation> variants, Arena.Space space) {
            this(id, template, weight, max, kinds, variants, space, 1);
        }
    }

    /** This set as it is built in Descent {@code d}: a room with a higher {@code descent} number is not used (docs/delve/PROGRESSION.md section 4.1). */
    public Theme forDescent(int d) {
        List<Piece> keep = pieces.stream().filter(p -> p.descent() <= d).toList();
        return keep.size() == pieces.size() ? this : new Theme(id, name, keep, start, guardian, rooms, families, elites, boss, seal, bars, bossRoom, flow, corridor);
    }

    /** The arena of each set's Dungeon Guardian (themes.json {@code keeper_room}: a piece of the set, weight 0), filled as the sets load. */
    private static final java.util.Map<String, String> KEEPER_ROOMS = new java.util.concurrent.ConcurrentHashMap<>();

    static void keeperRoom(String set, @Nullable String piece) {
        if (piece != null) KEEPER_ROOMS.put(set, piece);
    }

    @Nullable
    static String keeperRoom(String set) {
        return KEEPER_ROOMS.get(set);
    }

    @Nullable
    Piece piece(String id) {
        for (Piece p : pieces) if (p.id().equals(id)) return p;
        return null;
    }
}
