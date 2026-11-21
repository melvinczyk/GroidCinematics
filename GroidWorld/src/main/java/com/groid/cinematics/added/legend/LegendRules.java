package com.groid.cinematics.added.legend;

/**
 * GROID (by hand, never overwritten by tools/port_legendary.py): the switches the Legendary Bosses' moves read, fixed at the original's defaults. The
 * mod's config (LBConfig: boss toggles, health and damage profiles, scaling per player and per mod pack) is not ported: a memory boss's numbers are the
 * Memory Duel's (docs/delve/MEMORY_HALL.md). {@code Boss} only names each legend.
 */
public final class LegendRules {
    private LegendRules() {}

    /** A fixed value read the way the original read its config ({@code X.get()}). */
    public record V<T>(T value) {
        public T get() {
            return value;
        }

        public boolean isLoaded() {
            return true;
        }
    }

    public static final class Boss {
        public final String name;
        public final V<Boolean> enabled = new V<>(true);

        Boss(String name) {
            this.name = name;
        }
    }

    public static final Boss HEROBRINE = new Boss("herobrine"), ENTITY_303 = new Boss("entity_303"), NULL = new Boss("null"), NAEUS = new Boss("naeus"),
            NOTCH = new Boss("notch"), BLACKBONE = new Boss("blackbone");

    /** Every hit from a legend leaves a Deep Wound for this many seconds: no healing of any kind. */
    public static final V<Integer> DEEP_WOUND_SECONDS = new V<>(5);
    public static final V<Boolean> NULL_DELETES_ITEMS = new V<>(true);       // Null takes the item in your hand or a piece of armour for a few seconds (NullStash gives it back)
    public static final V<Boolean> NULL_ERASES_BLOCKS = new V<>(true);
    public static final V<Boolean> NOTCH_CREATION_BLOCKS = new V<>(true);
    public static final V<Boolean> NAEUS_DISARMS = new V<>(true);
    public static final V<Boolean> BLACKBONE_CRATER = new V<>(true);
    public static final V<Boolean> BLACKBONE_CUTSCENE = new V<>(false);      // the surfacing cutscene is not ported
    public static final V<Boolean> FLIGHT_LOCK = new V<>(true);
    public static final V<Boolean> SHOW_MOVE_NAMES = new V<>(false);
    public static final V<Boolean> NULL_VOID_DARKNESS = new V<>(true);
    public static final V<Boolean> SPEC = new V<>(true);
}
