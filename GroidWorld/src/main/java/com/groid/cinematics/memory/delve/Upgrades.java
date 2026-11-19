package com.groid.cinematics.memory.delve;

import java.util.List;
import java.util.Set;

/**
 * The Hall's ranked upgrades (docs/delve/UPGRADES.md): lines of small permanent bonuses bought rank by rank on the Upgrades tab (ids {@code <line>_1} .. {@code <line>_n} in remembrance.json,
 * each needing the one before). They are plain attribute bonuses {@link Build#apply} puts on the player in a delve and takes off again at its end; the long tail of the Echo economy.
 */
public final class Upgrades {
    /** One line: {@code per} added to {@code attr} (operation {@code op}) for every rank owned, {@code max} ranks. */
    public record Line(String id, String attr, String op, double per, int max) {}

    public static final List<Line> LINES = List.of(
            new Line("hardy", "minecraft:generic.max_health", "add", 2.0, 4),
            new Line("edge", "minecraft:generic.attack_damage", "multiply_base", 0.02, 4),
            new Line("swift", "minecraft:generic.movement_speed", "multiply_base", 0.02, 3),
            new Line("resolve", "minecraft:generic.armor", "add", 1.0, 4));

    private Upgrades() {}

    /** Ranks owned of line {@code id}: the highest {@code id_n} held. */
    public static int rank(Set<String> owned, String id) {
        int n = 0;
        while (owned.contains(id + "_" + (n + 1))) n++;
        return n;
    }
}
