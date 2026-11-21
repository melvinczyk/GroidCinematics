package com.groid.cinematics.memory.delve;

/** A rule bent for one room; shown on its door. Mob side is applied by {@link Spawner}, player side by {@link Delve}. */
public enum Mutator {
    DARKNESS("Darkness", "The lights are out; the dark things glow."),
    FRENZY("Frenzy", "They are faster; the room pays double Fragments."),
    LOW_GRAVITY("Low gravity", "You are light on your feet."),
    GLASS("Glass", "They hit harder.");

    public final String label, desc;

    Mutator(String label, String desc) {
        this.label = label;
        this.desc = desc;
    }
}
