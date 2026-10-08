package com.groid.cinematics.hadean;

import com.groid.cinematics.scene.VoiceBank;

/**
 * The Hadean Enforcer's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out
 * from his recorded lines ({@code voice/hadean.json}).
 * <p>
 * Lore (the pack owner, 2026-10-08; fits the bible): the Enforcer was Ignis's first sword. When Helvar rose against the Fire King, the
 * Enforcer held the king's gate against the clerk's dead for nine nights and not one passed. Helvar could not break him, so he did not try
 * to kill him; he <i>kept</i> him, chained under a blue candle in the Burning Arena's antechamber, to guard a door no one would open.
 * The Enforcer Altar and the Hadean Echo give the souls of his fallen legion (the Hadean Smashers, Blasters and Flame Guardians, the
 * rotten bodies in the Echo's own words) back to him: that is what wakes him, and what the many shadow arms of his Barrage are. His creed
 * is the mod's own line, "Hope you can be reborn in fire."; his fire is Ignis's red, against Helvar's blue; his name for the clerk is
 * "the clerk" and for Ignis "my king" (the bible: loyalists never say the name).
 */
public final class HadeanBeats {
    public static final String BANK = "hadean";
    /** The altar summon (and any other way he comes into the world), and his end. */
    public static final String WAKE = "hadean_wake", DEATH = "hadean_death";

    private HadeanBeats() {}

    /** A line's length in ticks, with a margin: the next beat waits for it. */
    public static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * <b>The Last Oath</b> (about 64 s; slow, with silences between his lines). He kneels in the antechamber's ash, chained in blue fire, a blue
     * candle burning in front of him, in a hall of giant swords: the graves of his legion.
     * <pre>
     *  vigil    black, then a crane down out of the dark of the hall, past the giant swords, to a small figure on his knees
     *  candle   low behind the blue flame: him a bowed shape behind it
     *  souls    the legion's souls leave their swords and come to him as lights; a red glow begins under the armour
     *  gutter   the candle leans toward him and goes out; a long dark
     *  wake     "The candle has gone out." The head comes up; the eyes light
     *  king     "My king... is it time?" hope; his hand held out
     *  stranger "No. You are not my king's." the eyes dim
     *  gate     "I held the king's gate..." the nine nights: the clerk's dead come in waves and break on a red figure in the gate
     *  kept     "So he did not kill me. He kept me." the chains, the clerk's seal drawn round him
     *  oath     "I swore to stand at my king's side until the fire went out." he strains
     *  stand    "It has not gone out." the chains break, red fire erupts, he rises
     *  fire     "Hope you can be reborn in fire." the title
     * </pre>
     */
    public static final class Wake {
        public final int candle = 140, souls = 232, gutter = 350, out = 392, wake = 452, lift = wake + 22, king, stranger, gate, kept, oath, stand, fire, title, release, end;

        public Wake() {
            king = wake + len("wake_candle", 40) + 30;
            stranger = king + len("wake_king", 87) + 34;
            gate = stranger + len("wake_stranger", 99) + 36;
            kept = gate + len("wake_gate", 114) + 40;
            oath = kept + len("wake_kept", 158) + 36;
            stand = oath + 62;
            fire = oath + len("wake_oath", 105) + 36;
            title = fire + len("wake_fire", 49) + 10;
            release = title + 80;
            end = release + 8;
        }
    }

    /**
     * <b>The Gate Holds</b> (about 40 s). The mod's own death is an upright dissolve in light at deathTime 120 (it removes him, remakes the
     * altar and places the chest); the scene holds its clock until the blast and puts a kneeling death in front of it.
     * <pre>
     *  fall     the blow; the clerk's blue chains come back for him; he sinks to his knees, as he was found
     *  weight   "There... the weight is gone." the chains fall away
     *  souls    his legion steps out of him as lights and stands round him, red, and is let go upward
     *  gate     "Tell my king... the gate held." close on his face
     *  fire     "Reborn... in fire." the King's fire takes him from the inside
     *  blast    the mod's own blast (altar remade, chest placed): one ember lifts
     *  title    the ember climbs the dark; "THE GATE HELD"
     * </pre>
     */
    public static final class Death {
        /** The mod's death clock is held here until the blast (it removes him at 120). */
        public static final int HOLD = 112;
        public final int weight = 78, souls, gate, fire, blast, ember, title, release, end;

        public Death() {
            souls = weight + len("end_weight", 60) + 40;
            gate = souls + 170;
            fire = gate + len("end_gate", 58) + 44;
            blast = fire + len("end_fire", 55) + 50;
            ember = blast + 50;
            title = ember + 130;
            release = title + 90;
            end = release + 8;
        }
    }
}
