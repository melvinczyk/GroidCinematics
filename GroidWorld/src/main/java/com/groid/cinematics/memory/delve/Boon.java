package com.groid.cinematics.memory.delve;

import java.util.List;

/** A boon, a curse or a relic; {@code needs}: a duo boon's two families; {@code unlock}: a Remembrance unlock it waits on (data/groidcinematics/memory/delve/boons.json, relics.json); {@code tags} are what synergies count. Effects are data; {@link Build} applies them. */
public record Boon(String id, String name, String family, Rarity rarity, int max, String desc, List<Effect> fx, List<String> tags, List<String> needs, String unlock, @javax.annotation.Nullable Evolve evolve, boolean evolved) {
    /** A duo boon: offered only while the build holds a boon of every family in {@code needs} (and the Codex unlock). */
    public boolean duo() {
        return !needs.isEmpty();
    }

    /** The Remembrance unlock this boon needs before it can be drafted: its own {@code unlock}, else "codex" for a duo, "legend" for a legendary. */
    public String gate() {
        if (!unlock.isEmpty()) return unlock;
        if (duo()) return "codex";
        return rarity == Rarity.LEGENDARY ? "legend" : "";
    }

    /** A relic that becomes {@code into} when the build holds {@code count} items of {@code tag} (docs/delve/OVERHAUL.md section 5). */
    public record Evolve(String tag, int count, String into) {}

    public boolean relic() {
        return family.equals("Relic");
    }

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
    public record Effect(String t, String attr, String op, double v, String effect, int dur, int amp, double chance, String tag, String when, String on, String act, double r, int cd) {}
}
