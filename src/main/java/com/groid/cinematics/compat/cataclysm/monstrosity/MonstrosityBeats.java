package com.groid.cinematics.compat.cataclysm.monstrosity;

import com.github.L_Ender.cataclysm.client.animation.Netherite_Monstrosity_Animation;
import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The Netherite Monstrosity's scenes in ticks, the same numbers on the server (which holds it) and every client (which films
 * it). It never speaks: a Builder Ward has only its charter.
 */
public final class MonstrosityBeats {
    public static final String CHARTER = "monstrosity_charter";
    /** Helvar's recorded lines: his order to the Ward is one of them. */
    public static final String BANK = "helvar", ORDER = "ward_rise";

    private MonstrosityBeats() {}

    /** Its own waking animation's length, from Cataclysm's definition. */
    public static int awakeTicks() {
        return Math.round(Netherite_Monstrosity_Animation.AWAKE.lengthInSeconds() * 20F);
    }

    /**
     * The Charter: the Ward has stood dormant over Ignis's seal since the Usurpation, and something has come near the
     * gate. Black; a heartbeat under the floor (Ignis's, pulling at the chains); the Builders' rune circle draws itself
     * on the ground; the camera cranes round the hunched machine; its charter writes itself in the air before it in
     * amber, HOLD THE GATE; the King strains under the floor, fire through the cracks, the words tremble; Helvar's pale
     * blue overwrites them, HOLD THE KING, and the fire dies; the circle spins up, the eye lights on the threat; Helvar's voice
     * gives the order ("Rise, Ward of the Nether. Do your duty, and protect the gate."); it roars awake, its own animation
     * playing out under the title.
     */
    public static final class Charter {
        public final int circle = 24, crane = 40, script = 124, tug = 176, rewrite = 206, sense = 244, voice, release, title, end;

        public Charter() {
            // the eye lights, then Helvar's voice from nowhere; it wakes when he has said it
            voice = sense + 16;
            release = voice + VoiceBank.ticks(BANK, ORDER, 80) + 10;
            title = release + awakeTicks() + 6;
            end = title + 84;
        }
    }
}
