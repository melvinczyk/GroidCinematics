package com.groid.cinematics.memory.delve;

/** What a cleared fight room pays; shown on its door. */
public enum Reward {
    BOON("Boon"), BOON_RARE("Rare boon"), FRAGMENTS("Fragments"), HEAL("Healing"), VITALITY("Vitality"), RELIC("Relic"), NONE("");

    public final String label;

    Reward(String label) {
        this.label = label;
    }
}
