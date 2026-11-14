package com.groid.cinematics.memory.delve;

/** What a room of a floor is for (docs/proposals/MEMORY_DUNGEONS.md §4). */
public enum RoomKind {
    START("Entrance", false), COMBAT("Fight", true), AMBUSH("Ambush", true), ELITE("Elite", true), BOON("Shrine", false), CURSE("Altar", false), REST("Rest", false),
    TREASURE("Treasure", false), EVENT("Event", false), SHOP("Shop", false), SMITH("Blacksmith", false), RELIQUARY("Relic room", false), NEMESIS("Optional boss", true), GUARDIAN("Guardian", true), BOSS("Boss", true),
    /** A set's miniboss arena (docs/delve/ENCOUNTERS.md): one named foe of the set's roster with its own moves, sometimes with aid. */
    MINIBOSS("Miniboss", true),
    /** A connector between rooms (a corridor, a stair, a tunnel): walked through, never fought in, not counted in a floor's size. */
    PASSAGE("Passage", false),
    /** A landmark of the walk (docs/delve/FLOW.md): a great hall, a court, a cavern. Nothing waits in it. */
    HALL("Hall", false),
    /** A room to look round in: nothing waits there, sometimes a small find. */
    EXPLORE("Quiet room", false);

    public final String label;
    public final boolean fights;

    RoomKind(String label, boolean fights) {
        this.label = label;
        this.fights = fights;
    }
}
