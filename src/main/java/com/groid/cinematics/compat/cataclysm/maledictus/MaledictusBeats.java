package com.groid.cinematics.compat.cataclysm.maledictus;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Maledictus's scenes in ticks, the same numbers on the server (which holds the tombstone and walks him) and every client
 * (which films it). Lore: a Builder spirit Helvar sealed in the Frosted Prison, who remembers only him; his own name is scratched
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
     * he kept: HELVAR. He tears it out as a roar ({@code helvar}); the ice bursts, spectral halberds stab down, and he comes out
     * of the stone ({@code emerge}) in the roar, hanging in the air. He searches the hall for the one he called ({@code scan}),
     * sinks to the floor ({@code down}, {@code settle}) and finds you instead: not him ({@code notyou}). He walks to you
     * ({@code walk}, {@code near}) and the death on your hands ({@code dead}: three sentences). He turns his back and goes
     * back to the stone ({@code away}, {@code atStone}): the debt ({@code debt}, its second sentence {@code spin}, where he
     * turns on you). He strides back ({@code stride}) with his challenge ({@code rise}, {@code point}), springs back and calls
     * for the dead ({@code leap}, {@code come}, {@code witness}); his name ({@code title}).
     */
    public static final class Rise {
        public final int cold, scratch, helvar, emerge, scan, down, settle, notyou, walk, dead, near, away, debt, atStone, spin,
                rise, stride, point, leap, land, come, witness, title, release, end;
        /** The sentence breaks inside the long lines (ticks into the line). */
        public static final int DEAD_2 = 53, DEAD_3 = 92, DEBT_2 = 86, RISE_2 = 60, COME_2 = 28;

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
            scan = emerge + 30;
            notyou = helvar + len("mal_helvar", 40) + 52;
            down = emerge + 34;
            settle = notyou - 6;
            walk = notyou + 26;
            dead = notyou + len("mal_notyou", 40) + 44;
            near = dead;
            away = dead + len("mal_dead", 150) - 18;
            debt = dead + len("mal_dead", 150) + 30;
            atStone = debt + DEBT_2 - 6;
            spin = debt + DEBT_2 - 2;
            rise = debt + len("mal_debt", 110) + 26;
            stride = rise - 14;
            point = rise + RISE_2;
            come = rise + len("mal_rise", 90) + 38;
            leap = come - 20;
            land = come - 3;
            witness = come + COME_2;
            title = come + len("mal_come", 70) + 16;
            release = title + 36;
            end = title + 110;
        }
    }

    /**
     * His end: the long cold done. He sinks to his knees on the halberd ("Brother... I kept my oath to you."), reaches for
     * what is not there, bows over it ("I only wish... I remembered my name."); the runes of the one name he kept break into
     * sparks; he falls and the frost takes him.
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
