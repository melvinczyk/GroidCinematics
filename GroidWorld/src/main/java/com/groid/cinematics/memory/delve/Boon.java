package com.groid.cinematics.memory.delve;

import java.util.List;

/** A boon or a curse (data/groidcinematics/memory/delve/boons.json). Effects are data; {@link Build} applies them. */
public record Boon(String id, String name, String family, Rarity rarity, int max, String desc, List<Effect> fx) {
    public enum Rarity {
        COMMON(60, "white"), RARE(28, "aqua"), EPIC(9, "light_purple"), LEGENDARY(3, "gold");

        public final int weight;
        public final String color;

        Rarity(int weight, String color) {
            this.weight = weight;
            this.color = color;
        }
    }

    /** {@code t}: the effect type; the other fields are the ones that type uses. */
    public record Effect(String t, String attr, String op, double v, String effect, int dur, int amp, double chance) {}
}
