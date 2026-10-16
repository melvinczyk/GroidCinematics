package com.groid.cinematics.compat.cataclysm.scylla;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Scylla's four scenes laid out in ticks, from her recorded lines' lengths ({@code voice/scylla.json}): the same numbers on the
 * server (which holds her) and every client (which films them).
 * <ul>
 * <li><b>The Tide Wakes</b>: her first waking (Cataclysm's spawn animation, state {@link #SPAWN}).</li>
 * <li><b>The Tide Rises</b>: two thirds of her health (her own Enchant 1, state {@link #ENCHANT_1}).</li>
 * <li><b>The Deep Stirs</b>: one third (Enchant 2, state {@link #ENCHANT_2}); the Leviathan answers her wounds.</li>
 * <li><b>Tide Stilled</b>: her death (state {@link #DEATH}); her debt to Helvar paid.</li>
 * </ul>
 */
public final class ScyllaBeats {
    public static final String BANK = "scylla";
    public static final String WAKE = "scylla_wake", TIDE = "scylla_tide", DEEP = "scylla_deep", DEATH = "scylla_death";
    /** Dev: the pose lab (see ScyllaLabScript): a scene that never ends on a held Scylla. */
    public static final String LAB = "scylla_lab";
    /** Cataclysm's attack states for her: asleep, the waking animation, the two phase changes, her death. */
    public static final int SLEEP = 23, SPAWN = 24, ENCHANT_1 = 21, ENCHANT_2 = 22, DEATH_STATE = 12;
    /** Lengths of her own animations (ticks): the waking, the phase changes. */
    public static final int SPAWN_TICKS = 40, ENCHANT_1_TICKS = 55, ENCHANT_2_TICKS = 68;

    private ScyllaBeats() {}

    public static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * The Tide Wakes. In the dark water the Leviathan's pull whispers (it told Captain Cornelia that Scylla would fall); her
     * last log entry; lanterns of a fleet on the horizon, and the storm that sinks it; then the guardian herself, who knows the
     * clerk is dead, and that her debt did not die with him.
     */
    public static final class Wake {
        /** The transformation: the storm gathers on her anchor, then she unfolds out of it (her own spawn animation). */
        public static final int TRANSFORM = 130;
        public final int whisper = 40, log, tide, helvar, paid, captain, sunk, rise, stir, release, title, end;

        public Wake() {
            log = whisper + len("whisper_fall", 60) + 12;
            tide = log + 150;
            helvar = tide + len("wake_tide", 60) + 20;
            paid = helvar + len("wake_helvar", 80) + 20;
            captain = paid + len("wake_paid", 80) + 30;
            sunk = captain + len("wake_captain", 160) - 50;
            rise = captain + len("wake_captain", 160) + 20;
            stir = rise + len("wake_rise", 40) + 10;
            release = stir + TRANSFORM;
            title = release + SPAWN_TICKS + 6;
            end = title + 90;
        }
    }

    /** The Tide Rises: her Enchant 1, held at its start while she speaks, then let run. */
    public static final class Tide {
        public final int one = 16, two, release, title, end;

        public Tide() {
            two = one + len("tide_one", 60) + 20;
            release = two + len("tide_two", 50) + 10;
            title = release + 14;
            end = release + ENCHANT_1_TICKS + 30;
        }
    }

    /** The Deep Stirs: her Enchant 2; the water goes black from the bottom up; the Leviathan answers her wounds. */
    public static final class Deep {
        public final int no = 16, crack, hold, release, title, end;

        public Deep() {
            crack = no + len("deep_no", 50) + 30;
            hold = crack + len("deep_crack", 90) + 24;
            release = hold + len("deep_hold", 70) + 10;
            title = release + 16;
            end = release + ENCHANT_2_TICKS + 30;
        }
    }

    /** Tide Stilled: she sinks; the debt is paid; the last request. Her death clock is held back until {@code release}. */
    public static final class Death {
        /** Her death clock (Cataclysm's {@code deathtimer()}), and how long from our release to her removal. */
        public static final int REMOVED_AT = 160, FADE = 36;
        public final int ledger, sea, title, release, end;

        public Death() {
            ledger = 60;
            sea = ledger + len("end_ledger", 80) + 30;
            title = sea + len("end_sea", 70) + 16;
            release = title + 40;
            end = release + FADE + 20;
        }
    }
}
