package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.scene.VoiceBank;

/**
 * Helvar's three scenes laid out in ticks from his recorded lines ({@code voice/helvar.json}), the same numbers on the server
 * (which holds him to them) and every client (which films them). A retaken line moves every beat after it.
 */
public final class HelvarBeats {
    public static final String BANK = "helvar";
    public static final String INTRO = "helvar_intro", FALL = "helvar_fall", DEATH = "helvar_death", FINAL = "helvar_final", VILLAIN = "helvar_villain", WATCHER = "helvar_watcher", TABLEAU = "helvar_tableau";

    /** The War Tableau (a still life for panoramas, {@code /groidcine helvar tableau}): how long it holds before it clears itself (ticks). */
    public static final int TABLEAU_HOLD = 20 * 60 * 20;

    private HelvarBeats() {}

    public static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback);
    }

    /**
     * The Ledger: you walk into his hall. He tells it all from his throne; then his own intro (Block Factory's
     * {@code intro_animation}, with its own camera) plays whole: the dead challenger, the thrown sword, the leap, his blade
     * levelled at you.
     * <pre>
     *  open     the dark hall; up the aisle to his throne, high in the apse; his candles catching
     *  harvest  a captive soul writhing in his hand, his ledger open beside him. "Hold still." "A farmer of the river
     *           village. My army took his village three nights ago." The soul torn into the page: "Entered."
     *  count    turning its pages: "Orion, the Paladin. Mine." "The Champion of the Lich Prison. Mine." "Scylla of the sea..."
     *  you      he looks down the hall and knows you. "So. You are the one who carries my scrolls... the one my army was sent to find."
     *  tell     who he is; his teacher Azazel (red eyes open above the hall); his gift (his fist); Ignis in chains and the
     *           warden of his cage (visions in the hall below him); his kingdom (his dead stand up along the aisle)
     *  walkin   his own intro from its start: a dead challenger walks up the aisle through his dead. "Another one."
     *  throw    the thrown sword; the skeleton cut down: "Entered."; the leap down from the throne; the landing
     *  rise     his rise and his flourish: "You want my throne? Then take it..."; the blade levelled in your face:
     *           "...and be entered with the rest."
     *  title    HELVAR, The Undying Knight, Lord of the Nether
     * </pre>
     */
    public static final class Intro {
        /** Block Factory's intro (seconds): the throw, the skeleton cut down, the leap, the landing, the blade level, its end. */
        public static final float THROW = 10.375F, KILL = 10.5F, LEAP = 10.67F, LAND = 11.7F, LEVELLED = 17.0F, END = 18.8F;
        public final int open = 0, hold, farmer, pull, entered, orion, champion, scylla, you, iam, azazel, gift, ignis, warden, kingdom,
                walkin, another, throwT, land, entered2, throne, levelled, rest, title, end;

        public Intro() {
            hold = 70;
            farmer = hold + len("hold", 24) + 16;
            pull = farmer + len("farmer", 110) + 4;
            entered = pull + 34;
            orion = entered + len("entered", 20) + 26;
            champion = orion + len("orion", 50) + 12;
            scylla = champion + len("champion", 56) + 12;
            you = scylla + len("scylla", 120) + 24;
            iam = you + len("you", 70) + 18;
            azazel = iam + len("iam", 130) + 16;
            gift = azazel + len("azazel", 140) + 14;
            ignis = gift + len("gift", 110) + 18;
            warden = ignis + len("ignis", 150) + 14;
            kingdom = warden + len("warden", 100) + 16;
            walkin = kingdom + len("kingdom", 80) + 20;
            another = walkin + 146;
            throwT = walkin + (int) (THROW * 20);
            land = walkin + (int) (LAND * 20);
            entered2 = walkin + (int) (KILL * 20) + 4;
            levelled = walkin + (int) (LEVELLED * 20);
            throne = levelled - len("throne", 80) - 4;
            rest = levelled + 2;
            title = Math.max(walkin + (int) (END * 20), rest + len("rest", 50) + 4);
            end = title + 90;
        }

        /** Block Factory's intro animation's time (s) at scene tick t: held at its start (on his throne) until the dead man
         *  walks in, then whole, then held at its end. */
        public float clip(float t) {
            return t < walkin ? 0 : Math.min(END, (t - walkin) / 20F);
        }
    }

    /**
     * The Villain: the pack's opening, played on its own ({@code /groidcine helvar villain}); no fight, no hall, no bar.
     * <pre>
     *  dark    black; far off, a lone shape on a throne, only his visor lit; nothing else in the world; the camera creeping in
     *  warn    "Mortal. Do not stand in the way of the gods... and what they are owed."
     *  push    the camera drives in to his face
     *  claim   his visor close: "Your name will be written in my ledger, mortal... along with all the rest."
     *  ledger  his head bows; the ledger unrolls in his hand, the names writing, yours last
     *  whip    the camera is torn back, fast, across the dark
     *  far     him, small in the black, the ledger a point of light; then black
     * </pre>
     */
    public static final class Villain {
        /** warn/warn2/warn3: three short sentences with a silence between each; claim/claim2: two. */
        public final int open = 0, warn, warn2, warn3, push, claim, claim2, ledger, whip, far, fade, end;

        public Villain() {
            warn = 100;
            warn2 = warn + len("v_warn1", 24) + 75;
            warn3 = warn2 + len("v_warn2", 60) + 60;
            push = warn3 + len("v_warn3", 44) - 24;
            claim = push + 46;
            claim2 = claim + len("v_claim1", 70) + 64;
            ledger = claim2 + len("v_claim2", 44) + 14;
            whip = ledger + 130;
            far = whip + 14;
            fade = far + 50;
            end = fade + 40;
        }
    }

    /**
     * The Watcher: the opening for a pack whose Hadean Enforcer is dead ({@code /groidcine helvar watcher}); the Villain's stage, but
     * he knows. Round his throne, the candles of his Sanctum; one, the Enforcer's, is cold.
     * <pre>
     *  kill    the Hadean Enforcer, chained in blue fire under his candle, struck down by the player's blow: the chains snap, the candle
     *          goes out, he falls and goes up in embers; the camera draws back and up, the other candles catching one by one, to him
     *  dead    his visor lights: "The Enforcer is dead."
     *  gate    "Nine nights he held the gate."
     *  cold    "My candles went cold for a moment." every flame dips and returns
     *  wisps   "Even my defective wisps went to your side." they lift from his throne, sputtering, and leave towards you
     *  allow   his visor close: "I allowed it to happen."
     *  see     "I see everything. Still." the camera rises from his face; the closed eye of his seal opens in the black above him
     *  fade    black
     * </pre>
     */
    public static final class Watcher {
        public final int open = 0, kill = 22, snap = 30, down = 58, dead, gate, cold, coldEnd, wisps, allow, see, eye, fade, end;

        public Watcher() {
            dead = 68;
            gate = dead + len("w_dead", 48) + 10;
            cold = gate + len("w_gate", 50) + 8;
            coldEnd = cold + len("w_cold", 56) + 4;
            wisps = coldEnd + 4;
            allow = wisps + len("w_wisps", 72) + 8;
            see = allow + len("w_allow", 32) + 14;
            eye = see - 10;
            fade = see + len("w_see", 56) + 18;
            end = fade + 16;
        }
    }

    /**
     * Not Yet: his first life ends (Block Factory's fake death). He falls to his knee; the candles gutter; silence. "Not
     * yet." Every soul in the hall bends towards him and pours into his armour; "O souls... become my flames once more."; he
     * rises, transformed, in a column of soul fire; "I told you. Nothing that comes to me ever leaves." His second life.
     */
    public static final class Fall {
        public final int fall = 0, silence = 120, notyet, pull, souls, rise, stand, title, end;

        public Fall() {
            notyet = silence + 30;
            pull = notyet + len("notyet", 24) + 16;
            souls = pull + 40;
            rise = souls + len("souls", 76) + 10;
            stand = rise + 40;
            title = stand + len("nothing", 70) + 12;
            end = title + 70;
        }
    }

    /**
     * Entered: his death (Block Factory's revenge_to_death, held at its end). He drops; his sword is planted; the candles go
     * out one by one back towards the door. "So. This is what they felt." "Master Azazel... you swore the door would hold." From
     * far below, many voices: "Rise." He lifts his head towards it, and does not answer; he comes apart into souls that sink
     * into the floor. And he is not dead: the souls rise out of the floor and gather, and he stands again, an Echo of himself, the
     * same body (no drops, no end: Block Factory's death is only let go when the Echo falls). {@code fin}: the Echo's own death,
     * wordless: the candles go out, he comes apart, HELVAR, Entered.
     */
    public static final class Death {
        /** His death state's length in Block Factory (he is removed when it is over): held until our release. */
        public static final int STATE = 155;
        public final boolean fin;
        public final int fall = 0, felt, teacher, dark, rise, answer, sink, gather, stand, title, release, end;

        public Death() {
            this(false);
        }

        public Death(boolean fin) {
            this.fin = fin;
            if (fin) {
                felt = 40;
                teacher = felt + 30;
                dark = teacher + 30;
                rise = dark + 20;
                answer = rise + 20;
                sink = answer + 10;
                gather = stand = sink;
                title = sink + 40;
                release = title + 40;
                end = release + 30;
            } else {
                felt = 70;
                teacher = felt + len("felt", 50) + 22;
                dark = teacher + len("master", 66) + 16;
                rise = dark + 30;
                answer = rise + VoiceBank.ticks("azazel", "h_rise", 50) + 20;
                sink = answer + 30;
                gather = sink + 60;
                stand = gather + 70;
                title = stand + 10;
                release = title + 50;
                end = release + 30;
            }
        }
    }
}
