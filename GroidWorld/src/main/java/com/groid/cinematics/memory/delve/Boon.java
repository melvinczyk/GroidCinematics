package com.groid.cinematics.memory.delve;

import java.util.List;

/** A boon, a curse or a relic (data/groidcinematics/memory/delve/boons.json, relics.json); {@code tags} are what synergies count. Effects are data; {@link Build} applies them. */
public record Boon(String id, String name, String family, Rarity rarity, int max, String desc, List<Effect> fx, List<String> tags) {
    public enum Rarity {
        COMMON(60, "white"), RARE(28, "aqua"), EPIC(9, "light_purple"), LEGENDARY(3, "gold");

        public final int weight;
        public final String color;

        Rarity(int weight, String color) {
            this.weight = weight;
            this.color = color;
        }
    }

    /** {@code t}: the effect type; the other fields are the ones that type uses. {@code tag}: strength x the items held with that tag; {@code when}: the condition a damage effect needs. */
    public record Effect(String t, String attr, String op, double v, String effect, int dur, int amp, double chance, String tag, String when) {}
}
