package com.groid.cinematics.memory.delve;

/**
 * What a foe suffers beyond the game's own effects (docs/delve/OVERHAUL.md section 5): Shock and Bleed stacks, and when it last reacted. Burning, chilled (slowness) and poisoned are
 * the game's. Kept per foe in the run's {@link Build}, gone with the run.
 */
final class Status {
    static final int MAX = 5, LASTS = 100, REACT_GAP = 40;
    int shock, bleed, shockUntil, bleedUntil, reactAt;

    /** Pure: {@code n} more stacks of Bleed at {@code now}, capped, its clock renewed. */
    void addBleed(int n, int now) {
        bleed = Math.min(MAX, (now > bleedUntil ? 0 : bleed) + n);
        bleedUntil = now + LASTS;
    }

    void addShock(int n, int now) {
        shock = Math.min(MAX, (now > shockUntil ? 0 : shock) + n);
        shockUntil = now + LASTS;
    }

    boolean shocked(int now) {
        return shock > 0 && now <= shockUntil;
    }

    boolean bleeding(int now) {
        return bleed > 0 && now <= bleedUntil;
    }
}
