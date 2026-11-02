package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A room set and its mob table (data/groidcinematics/memory/delve/themes.json): authored rooms (structure templates whose jigsaw blocks are the doorways) that
 * {@link Layout} joins into a floor, the start room (its "main" doorway leads to the guardian room), the guardian room, how many rooms a floor has, and who
 * lives there. {@code boss}: the final floor's boss, or null for the orb tier's memory boss.
 */
public record Theme(String id, String name, List<Piece> pieces, String start, String guardian, int rooms, List<Family> families, List<ResourceLocation> elites,
                    @Nullable ResourceLocation boss, ResourceLocation seal, ResourceLocation bars) {
    public enum Role { MELEE, RANGED, SKIRMISHER, BRUTE, FLYER, SUPPORT }

    /** One entry in a set's table: what it costs the director, when it first appears and how often it is drawn. */
    public record Family(ResourceLocation entity, Role role, int cost, int min, int weight) {}

    /** A room template: how often and how many times a floor it is used, and what it may be used for (fights, or a quiet room: shrine, altar, rest, treasure). */
    public record Piece(String id, ResourceLocation template, int weight, int max, List<RoomKind> kinds) {}

    @Nullable
    Piece piece(String id) {
        for (Piece p : pieces) if (p.id().equals(id)) return p;
        return null;
    }
}
