package com.groid.cinematics.memory.delve;

/** A bonus on a fight, on its door: Fragments and Spoils for how it is won, never a penalty (docs/delve/OVERHAUL.md section 4). */
public enum Bounty {
    NONE(""), SWIFT("Bonus: clear it fast"), UNTOUCHED("Bonus: take no damage");

    public final String label;

    Bounty(String label) {
        this.label = label;
    }
}
