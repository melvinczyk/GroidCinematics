/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class EncounterRules {
    public static final int PAIR = -2;

    private EncounterRules() {
    }

    public static Result advanceWrath(int phase, int first, int solo, float[] hp) {
        Result result = EncounterRules.nextWrath(phase, first, solo, hp);
        for (int i = 0; i < 8; ++i) {
            Result next = EncounterRules.nextWrath(result.phase(), first, result.solo(), hp);
            if (next.equals(result)) {
                return result;
            }
            result = next;
        }
        return result;
    }

    private static Result nextWrath(int phase, int first, int solo, float[] hp) {
        int alive = 0;
        int lowest = -1;
        for (int i = 0; i < 3; ++i) {
            if (!(hp[i] > 0.0f)) continue;
            alive |= 1 << i;
            if (lowest >= 0 && !(hp[i] < hp[lowest])) continue;
            lowest = i;
        }
        if (Integer.bitCount(alive) < 2) {
            return EncounterRules.advance(phase, first, solo, hp);
        }
        if ((phase == 4 || phase == 6) && (solo < 0 || hp[solo] <= 0.0f) || phase == 3 && Integer.bitCount(alive) < 3) {
            return new Result(5, alive, -2);
        }
        if (phase == 5) {
            return hp[lowest] <= 0.4f ? new Result(6, 1 << lowest, lowest) : new Result(5, alive, -2);
        }
        return EncounterRules.advance(phase, first, solo, hp);
    }

    public static Result advance(int phase, int first, int solo, float[] hp) {
        int i;
        int alive = 0;
        int count = 0;
        int lowest = -1;
        int highest = -1;
        for (i = 0; i < 3; ++i) {
            if (!(hp[i] > 0.0f)) continue;
            alive |= 1 << i;
            ++count;
            if (lowest < 0 || hp[i] < hp[lowest]) {
                lowest = i;
            }
            if (highest >= 0 && !(hp[i] > hp[highest])) continue;
            highest = i;
        }
        if (count == 0) {
            return new Result(8, 0, -1);
        }
        if (count == 1) {
            return new Result(7, alive, lowest);
        }
        if (phase == 1) {
            return hp[first] <= 0.7f ? new Result(2, alive & ~(1 << first), -1) : new Result(1, 1 << first, -1);
        }
        if (phase == 2) {
            for (i = 0; i < 3; ++i) {
                if (i == first || !(hp[i] <= 0.7f)) continue;
                return new Result(3, alive, -1);
            }
            return new Result(2, alive & ~(1 << first), -1);
        }
        if (phase == 4 || phase == 6) {
            if (solo >= 0 && hp[solo] > 0.0f) {
                return new Result(phase, 1 << solo, solo);
            }
            return EncounterRules.fifth(alive, highest, hp);
        }
        if (phase == 3) {
            if (count < 3) {
                return EncounterRules.fifth(alive, highest, hp);
            }
            return hp[lowest] <= 0.4f ? new Result(4, 1 << lowest, lowest) : new Result(3, alive, -1);
        }
        if (phase == 5) {
            if (solo == -1) {
                return EncounterRules.fifth(alive, highest, hp);
            }
            if (solo >= 0 && hp[solo] > 0.7f) {
                return new Result(5, 1 << solo, solo);
            }
            if (solo != -2) {
                return new Result(5, alive, -2);
            }
            return hp[lowest] <= 0.4f ? new Result(6, 1 << lowest, lowest) : new Result(5, alive, -2);
        }
        return new Result(phase, alive, solo);
    }

    private static Result fifth(int alive, int highest, float[] hp) {
        return hp[highest] > 0.7f ? new Result(5, 1 << highest, highest) : new Result(5, alive, -2);
    }

    public record Result(int phase, int activeMask, int solo) {
    }
}

