package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Paimon's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out from his recorded lines
 * ({@code voice/paimon.json}, {@code tools/gen_voice.py paimon}). Lore: the bible, 6.3 (the pack owner, 2026-10-17): he is the ash of gem dust, the world's
 * power that Azazel pressed into stone and that every broken piece of gear gives back; the first of Azazel's hand, the last door to his mind.
 */
public final class PaimonBeats {
    public static final String BANK = "paimon";

    private PaimonBeats() {}

    static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * <b>The Door</b> (about 60 s). Before the Mansion's doors.
     * <pre>
     *  ash      wide on the doors; ash comes down like snow and gathers on the ground
     *  rise     he rises out of it, a shape of ash, his eyes last
     *  dust     "Every blade thou hast broken..." low, a slow push, the ash still drawing in
     *  ash      "He gathered the dust of the world..." up at him from his feet
     *  name     "I am Paimon." his face, a red flash
     *  echo     "His altars call my shape..." side on, the halo
     *  apex     "Thou hast felled the Apex..." over his shoulder, at whoever came
     *  take     "I will take it back..." pushed in on his eyes
     *  none     "None pass." wide, the doors behind him; the awakening; the title
     * </pre>
     */
    public static final class Door {
        public final int rise = 50, dust = 96, ash, name, echo, apex, take, none, wake, title, end;

        public Door() {
            ash = dust + len("d_dust", 120) + 14;
            name = ash + len("d_ash", 100) + 18;
            echo = name + len("d_name", 80) + 16;
            apex = echo + len("d_echo", 100) + 14;
            take = apex + len("d_apex", 90) + 10;
            none = take + len("d_take", 70) + 22;
            wake = none + 6;
            title = none + len("d_none", 50) + 6;
            end = title + 76;
        }
    }

    /**
     * <b>Ash</b> (about 30 s). His last fall, where he fell; he is gone before it ends.
     * <pre>
     *  fall     "Ash... falls..." close, as he goes down
     *  made     "But ash is what he made me from." a slow orbit out
     *  sing     "When an altar sings..." high, the ash blowing off him
     *  go       "Go, then..." the doors behind him are heard to open; the title
     * </pre>
     */
    public static final class Ash {
        public final int fall = 24, made, sing, go, open, title, end;

        public Ash() {
            made = fall + len("a_fall", 50) + 12;
            sing = made + len("a_made", 50) + 16;
            go = sing + len("a_sing", 70) + 16;
            open = go + len("a_go", 70) + 4;
            title = open + 12;
            end = title + 80;
        }
    }

    /** <b>Rebirth</b> (about 18 s): a full-strength altar's pillar opens and an Echo of him rises. "Thou hast called..." "Only a shadow of me..." */
    public static final class Rebirth {
        public final int call = 56, shadow, title, end;

        public Rebirth() {
            shadow = call + len("r_call", 50) + 12;
            title = shadow + len("r_shadow", 50) + 6;
            end = title + 70;
        }
    }
}
