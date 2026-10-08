package com.groid.cinematics.cataclysm.maledictus;

import com.groid.cinematics.scene.VoiceBank;

/**
 * Maledictus's scenes in ticks, the same numbers on the server (which holds the tombstone and him) and every client (which
 * films it). Lore: a Builder spirit Helvar sealed in the Frosted Prison, who remembers only him; his own name is scratched
 * out of every tablet.
 */
public final class MaledictusBeats {
    public static final String BANK = "maledictus";
    /** The Rising at a Cursed Tombstone; the same scene without the tombstone (he joined the world some other way). */
    public static final String RISE = "maledictus_rise", RISE_SHORT = "maledictus_rise_short", DEATH = "maledictus_death";

    private MaledictusBeats() {}

    /** A line's length, and a margin: nothing is cut off by the next. */
    static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * The Rising: the Cursed Tombstone is lit; snow on the wind and a heartbeat in the frost ({@code cold}: "So many winters...
     * so cold."); a name in runes appears over the stone and is scratched out ({@code scratch}), and under it the one name
     * he kept: HELVAR. He tears it out as a roar ({@code helvar}); the ice bursts, spectral halberds stab down, and he rises
     * ({@code emerge}). He looks at you: not him ({@code notyou}); the oath-breaker is dead by your hand ({@code dead});
     * a debt of blood ({@code debt}); his challenge ({@code rise}); the call to battle ({@code come}); his name ({@code title}).
     */
    public static final class Rise {
        public final int cold, scratch, helvar, emerge, notyou, dead, debt, descend, land, rise, come, title, release, end;

        public Rise(boolean full) {
            if (full) {
                cold = 50;
                scratch = cold + len("mal_cold", 60) + 16;
                helvar = scratch + 90;
            } else {
                cold = scratch = -4000;
                helvar = 24;
            }
            emerge = helvar + 8;
            notyou = helvar + len("mal_helvar", 40) + 30;
            dead = notyou + len("mal_notyou", 40) + 26;
            debt = dead + len("mal_dead", 150) + 26;
            // he comes down out of the air as he speaks of the debt, and lands on the last of it
            descend = debt + 24;
            land = descend + 64;
            rise = debt + len("mal_debt", 110) + 26;
            come = rise + len("mal_rise", 90) + 22;
            title = come + len("mal_come", 70) + 16;
            release = title + 36;
            end = title + 110;
        }
    }

    /**
     * His end: the long cold done. He falls; "Oath-brother... I kept my word to you." and "I only wish... I remembered my
     * name."; the runes of the one name he kept break into sparks; the frost takes him.
     */
    public static final class Death {
        /** His death animation's length less a margin: held here, on the ground. */
        public static final int HOLD = 36;
        public final int end1, end2, title, release, end;

        public Death() {
            end1 = 50;
            end2 = end1 + len("mal_end1", 70) + 24;
            title = end2 + len("mal_end2", 70) + 26;
            release = title + 40;
            end = release + 56;
        }
    }
}
