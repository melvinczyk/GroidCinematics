package com.groid.cinematics.memory.delve;

/** What a room is for (docs/proposals/MEMORY_DUNGEONS.md §4). */
public enum RoomKind {
    COMBAT("Fight", true), AMBUSH("Ambush", true), ELITE("Elite", true), BOON("Shrine", false), CURSE("Altar", false), REST("Rest", false),
    GUARDIAN("Guardian", true), BOSS("Boss", true);

    public final String label;
    public final boolean fights;

    RoomKind(String label, boolean fights) {
        this.label = label;
        this.fights = fights;
    }
}
