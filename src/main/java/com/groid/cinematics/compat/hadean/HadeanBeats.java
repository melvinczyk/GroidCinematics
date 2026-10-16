package com.groid.cinematics.compat.hadean;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The Hadean Enforcer's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out
 * from his recorded lines ({@code voice/hadean.json}).
 * <p>
 * Lore (the pack owner, 2026-10-08; fits the bible): the Enforcer was Ignis's first sword. When Helvar rose against the Fire King, the
 * Enforcer held the king's gate against the clerk's dead for nine nights and not one passed. Helvar could not break him, so he did not try
 * to kill him; he <i>kept</i> him, chained under a Treacherous Candle of his Sanctum (Jaden's Nether Expansion) in the Burning Arena's antechamber, to guard a door no one would open.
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
     * <b>The Last Oath</b> (about 90 s; slow, with silences between his lines, each line one short thought). He kneels in the antechamber's ash,
     * chained in blue fire, a Treacherous Candle (Jaden's Nether Expansion) burning in front of him, in a hall of giant swords: the graves of his
     * legion.
     * <pre>
     *  vigil    black, then a crane down out of the dark of the hall, past the giant swords, to a small figure on his knees
     *  candle   low behind the blue flame: him a bowed shape behind it
     *  souls    the legion's souls leave their swords and come to him as lights; a red glow begins under the armour
     *  gutter   the candle leans toward him and goes out; a long dark
     *  wake     "The candle has gone out." The head comes up; the eyes light
     *  king     "My king. Is it time?" hope; his hand held out
     *  stranger "No. You are not my king." the eyes dim; "Nor the clerk's."
     *  siege    "The clerk sent his dead against my king's gate." his echo, in red, takes the gate: the nine nights, FIGHT frames long
     *           ("Nine nights, they came." / "Not one of them passed.") slash, kick, sweeps, an uppercut, the guard, the slam
     *  kept     "The clerk could not break me. So he kept me." the chains, the clerk's seal drawn round him
     *  sanctum  "Chained in his Sanctum. Under a treacherous candle." the candles of the Sanctum light in a ring; "It holds my king down."
     *  oath     "I swore to stand at my king's side. Until the fire went out." he strains
     *  stand    "It has not gone out." the chains break, the candles snuff, red fire erupts, he rises
     *  challenge "Draw your weapon, stranger." he turns the sword on you; his legion stands up behind him
     *  fire     "Hope you can be reborn in fire." the eyes, then the whole arena in his fire; the title
     * </pre>
     */
    public static final class Wake {
        /** The nine nights, in ticks: the echo's fight is choreographed to this length ({@code HadeanEchoFight}). */
        public static final int FIGHT = 340;
        public final int candle = 140, souls = 232, gutter = 350, out = 392, wake = 452, lift = wake + 22, king, stranger, clerk, gate, nights, held,
                kept, broke, sanctum, hold, oath, fireout, notout, stand, challenge, fire, title, release, end;

        public Wake() {
            king = wake + len("wake_candle", 40) + 34;
            stranger = king + len("wake_king", 40) + 38;
            clerk = stranger + len("wake_stranger", 50) + 14;
            gate = clerk + len("wake_clerk", 30) + 44;
            nights = Math.max(gate + len("wake_siege", 70) + 16, gate + 112);
            held = Math.max(nights + len("wake_nights", 50) + 40, gate + 236);
            kept = gate + FIGHT + 26;
            broke = kept;
            int keptLine = broke + len("wake_broke", 50) + 12;
            sanctum = keptLine + len("wake_kept", 36) + 34;
            hold = sanctum + len("wake_sanctum", 100) + 14;
            oath = hold + len("wake_hold", 70) + 40;
            fireout = oath + len("wake_oath", 60) + 10;
            notout = fireout + len("wake_fireout", 40) + 16;
            stand = notout - 8;
            challenge = Math.max(stand + 84, notout + len("wake_notout", 40) + 24);
            fire = challenge + len("wake_challenge", 50) + 40;
            title = fire + len("wake_fire", 49) + 10;
            release = title + 80;
            end = release + 8;
            keptAt = keptLine;
        }

        /** The tick of "So he kept me." */
        public final int keptAt;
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
