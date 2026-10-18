package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Paimon's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out from his recorded lines
 * ({@code voice/paimon.json}, {@code tools/gen_voice.py paimon}; his voice cloned from Dung Eater, Elden Ring, the owner's pick). Lore: the bible, 6.3 (the pack owner, 2026-10-17): he is the ash of gem dust, the world's
 * power that Azazel pressed into stone and that every broken piece of gear gives back; the first of Azazel's hand, the last door to his mind.
 */
public final class PaimonBeats {
    public static final String BANK = "paimon";

    private PaimonBeats() {}

    static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * <b>The Summoning</b> (about 60 s). The rite that calls the Chariot (or the Mansion's door) is answered by him. His body
     * plays {@code ash_form} from {@code curl} (5 s: curled in ash, the bloom at 3.4-3.75 s), then {@code hover}; he is held three blocks up and set down at the end.
     * <pre>
     *  dark     the light goes out of the room; ash comes down thick and starts to turn
     *  call     "Thou speakest his name into the dark..." unseen, from everywhere; the ash a storm
     *  swirl    the storm draws into a column over the rite, shapes of him in it
     *  form     it collapses into him: curled in the air, black as soot, wrapped in his wings
     *  bloom    he throws himself open: wings, arms, the halo lit; the ash blown off the walls
     *  dust     "Every blade thou hast broken..." low, slow, a push up at him
     *  ash      "He burned that dust..."
     *  name     "I am Paimon..." his face, a red flash
     *  heavy    "Thou art heavy with his power..." over his shoulder, at whoever came
     *  take     "I will take it back..." in on his eyes
     *  none     "Kneel. Or be scattered." his roar; the title; he comes down to fight
     * </pre>
     */
    public static final class Door {
        public final int dark = 0, call = 34, swirl, curl, form, bloom, hover, dust, ash, name, heavy, take, none, roar, title, land, end;

        public Door() {
            swirl = call + len("s_call", 100) + 4;
            form = swirl + 56;
            curl = form - 30;                                                // ash_form starts (curled), seen only in the ash's shapes until form
            bloom = curl + 69;                                               // 3.45 s into ash_form
            hover = curl + 100;
            dust = hover + 6;
            ash = dust + len("s_dust", 150) + 10;
            name = ash + len("s_ash", 100) + 14;
            heavy = name + len("s_name", 90) + 12;
            take = heavy + len("s_heavy", 90) + 10;
            none = take + len("s_take", 100) + 16;
            roar = none + len("s_none", 40) - 6;
            title = roar + 8;
            land = title + 30;
            end = title + 70;
        }
    }

    /**
     * <b>Ash</b> (about 25 s). His last fall, where he fell; it runs straight into the Chariot's Descent.
     * <pre>
     *  stagger  struck through, he reels; the light starts to go
     *  fall     "Not... to thee..." down, close; he begins to come apart
     *  ash      "Strike, then. Ash does not die..." the ash pouring up off him
     *  door     "But the door is open now..." the ash pulled away to where the Chariot will come
     *  come     "He comes." he is gone; the ash goes up; the dark falls for the Descent
     * </pre>
     */
    public static final class Ash {
        public final int stagger = 0, fall = 22, ash, door, come, gone, end;

        public Ash() {
            ash = fall + len("a_fall", 50) + 10;
            door = ash + len("a_ash", 80) + 12;
            come = door + len("a_door", 80) + 14;
            gone = come + 14;
            end = come + len("a_come", 30) + 40;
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
