package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cine.scene.VoiceBank;

/**
 * Helvar's three scenes laid out in ticks from his recorded lines ({@code voice/helvar.json}), the same numbers on the server
 * (which holds him to them) and every client (which films them). A retaken line moves every beat after it.
 */
public final class HelvarBeats {
    public static final String BANK = "helvar";
    public static final String INTRO = "helvar_intro", FALL = "helvar_fall", DEATH = "helvar_death", FINAL = "helvar_final", VILLAIN = "helvar_villain", WATCHER = "helvar_watcher", PALADIN = "helvar_paladin", TABLEAU = "helvar_tableau";

    /** The War Tableau (a still life for panoramas, {@code /groid helvar tableau}): how long it holds before it clears itself (ticks). */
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
     *  count    turning its pages: "Orion, the Paladin. The Hadean Enforcer. ...They are not in my ledger anymore." "The Champion of the Lich Prison. Mine." "Scylla of the sea..."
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
        public final int open = 0, hold, farmer, pull, entered, orion, champion, scylla, there, candles, name, you, iam, azazel, gift, ignis, warden, kingdom,
                walkin, another, throwT, land, entered2, throne, levelled, rest, title, end;

        /** Ticks of silence added between his opening lines: a bank's length stops where the voice drops, but its tail runs on
         *  10-25 ticks more, so the bare gaps ran his sentences together (the user, 2026-10-26). */
        static final int BREATH = 22;

        public Intro() {
            hold = 70;
            farmer = hold + len("hold", 24) + 16 + BREATH;
            pull = farmer + len("farmer", 110) + 4;
            entered = pull + 34;
            orion = entered + len("entered", 20) + 26 + BREATH;
            // the player killed Orion and the Hadean Enforcer: their names go out of the book as he says so
            champion = orion + len("x_freed", 100) + 14 + BREATH;
            // (the Champion's and Scylla's lines cut, 2026-10-26: the intro ran long and repeated itself; their names stay on the page)
            scylla = champion;
            // he looks up from the page: he knew you were coming, and how (his candles, his dead)
            there = scylla + 20 + BREATH;
            candles = there + len("i_there", 70) + 16 + BREATH;
            name = candles + len("i_candles", 110) + 12 + BREATH;
            you = name + len("i_name", 150) + 18 + BREATH;
            iam = you + len("you", 70) + 18 + BREATH;
            azazel = iam + len("iam", 130) + 16 + BREATH;
            gift = azazel + len("azazel", 140) + 14 + BREATH;
            ignis = gift + len("gift", 110) + 18 + BREATH;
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
     * The Villain: the pack's opening, played on its own ({@code /groid helvar villain}); no fight, no hall, no bar.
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
     * The Watcher: the opening for a pack whose Hadean Enforcer is dead ({@code /groid helvar watcher}); the Villain's stage, but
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
     * The Paladin's End: the opening for a pack whose Possessed Paladin is dead ({@code /groid helvar paladin}); the Watcher's stage.
     * First his memory, played out from his throne: the paladin who held his castle against him, killed and sealed in his own armour.
     * Then he knows.
     * <pre>
     *  grab    seated, he holds the paladin up by the throat in his true armour (paladin_of_justice); the paladin kicks and claws
     *  castle  "Your castle is mine, paladin."
     *  armour  "Now wear your armour. Forever."
     *  seal    his seal stamps on the paladin's breastplate: he convulses and goes slack
     *  turn    the man goes out of the armour: the possessed armour hangs in his place
     *  drop    the hand opens; the armour falls to its knees before the throne
     *  back    the memory goes out; the camera draws back across the dark; his head bowed
     *  killed  his visor lights: "You killed the paladin."
     *  page    "His page in my ledger is empty now."
     *  name    driven in to the visor: "I will write your name on it."
     *  next    his head turns on you: "You are next."  then black, once the line is out
     * </pre>
     */
    public static final class Paladin {
        public final int open = 0, castle = 64, armour, seal, turn, drop, back, killed, page, name, next, fade, end;

        public Paladin() {
            armour = castle + len("w_castle", 50) + 24;
            seal = armour + len("w_armour", 60) + 6;
            turn = seal + 22;
            drop = turn + 44;
            back = drop + 36;
            killed = back + 60;
            page = killed + len("w_killed", 40) + 16;
            name = page + len("w_page", 60) + 14;
            next = name + len("w_name", 56) + 28;
            fade = next + len("w_next", 30) + 30;
            end = fade + 40;
        }
    }

    /**
     * Not Yet: his first life ends (Block Factory's fake death). He falls to his knee; the candles gutter; silence. "Not
     * yet." Every soul in the hall bends towards him and pours into his armour; "O souls... become my flames once more."; he
     * rises, transformed, in a column of soul fire; "I told you. Nothing that comes to me ever leaves." His second life.
     */
    public static final class Fall {
        public final int fall = 0, silence = 120, notyet, pull, souls, release, spew, swell, breath, rise, stand, title, end;

        public Fall() {
            notyet = silence + 30;
            pull = notyet + len("notyet", 24) + 16;
            souls = pull + 40;
            // his ledger, let go (the user, 2026-10-26): it rises over him and opens, "Every soul I have ever taken... come back to me.";
            // every soul in it spews out, hundreds, and they wind round him tighter and tighter, the hall shaking harder (swell);
            // then a held breath, everything cut but his heart; then he rises, changed
            release = souls + len("souls", 76) + 8;
            spew = release + len("x_release", 60) + 2;
            swell = spew + 50;
            breath = swell + 70;
            rise = breath + 16;
            stand = rise + 66;                                  // helvar.getup: 3.2 s off the floor into his crouch
            title = stand + len("nothing", 70) + 12;
            end = title + 70;
        }
    }

    /**
     * His death, twice (docs/HELVAR_ENDGAME.md). Block Factory's {@code dead} state is held through both.
     * <p><b>The Echo rises</b> ({@code fin} false, {@link #DEATH}): he drops; the candles go out; "So. This is what they felt."
     * "Master Azazel... you swore the door would hold." His body sinks into the floor. Black. From below, Azazel: "Rise." The ground
     * shakes; souls burst up out of it and gather into a great ball over his place; it bursts, and he stands in it, spectral: "Nothing
     * that comes to me ever leaves. Not even me." HELVAR, The Echo. The same body is revived on the release (never let die).
     * <p><b>Entered</b> ({@code fin} true, {@link #FINAL}): the Echo on his knee. "No... This was supposed to be MY kingdom!" "I wrote
     * every name in that book... and not one of them was ever mine." Light cracks through him and he bursts into souls. A vision of the
     * Overworld at dawn: the kept go home (villagers walk back, the Charred and the Kept fall and their souls go up). Back in the dark
     * hall, Azazel himself (the Chariot, animated) unfurling over the place he died: "What a fool." "He held my gate... and called it his
     * kingdom." "I gave him the craft to hold the Nether. He thought it made him a king." Then to you: "And you... you opened my door."
     * "Come down to me. Kneel... or give it back." Gone in red fire. HELVAR, Entered;
     * Block Factory's death is let through on the release.
     */
    public static final class Death {
        /** His death state's length in Block Factory (he is removed when it is over): held until our release. */
        public static final int STATE = 155;
        public final boolean fin;
        public final int fall = 0;
        // the Echo rises
        public final int felt, teacher, sink, dark, rise, still, eyes2, shake, pillars, erupt, ball, burst, face, speak;
        // Entered
        public final int rage, ledger, crack, vision, vision2, back, omen, eyes, hush, azazel, fool, gate, craft, you, come, gone;
        public final int title, release, end;

        public Death() {
            this(false);
        }

        public Death(boolean fin) {
            this.fin = fin;
            if (!fin) {
                felt = 70;
                teacher = felt + len("felt", 50) + 22;
                sink = teacher + len("master", 66) + 12;
                dark = sink + 50;
                rise = dark + 60;                                   // a long black: nothing at all, then the voice
                // he is dead, as far as you know (the user, 2026-10-26): a dead silence after the voice; then, in the black where he went down,
                // his eyes open; the castle shakes, harder and harder; pillars of souls burst up all through the hall, souls exploding; then the
                // souls stream into the ball over his circle, and it goes up in a huge explosion and a pillar of soul fire, and he stands in it
                still = rise + VoiceBank.ticks("azazel", "h_rise", 40) + 50;
                eyes2 = still;
                shake = eyes2 + 56;
                pillars = shake + 50;
                erupt = pillars + 70;
                ball = erupt + 24;
                burst = ball + 80;
                face = burst + 54;                                  // the lurch into his face
                speak = face + 18;
                title = speak + len("x_rise", 80) + 14;
                release = title + 50;
                end = release + 20;
                rage = ledger = crack = vision = vision2 = back = omen = eyes = hush = azazel = fool = gate = craft = you = come = gone = end;
            } else {
                rage = 40;
                ledger = rage + len("x_kingdom", 60) + 18;
                crack = ledger + len("x_ledger", 90) + 6;
                burst = crack + 40;
                vision = burst + 34;
                vision2 = vision;                                   // no walk home: straight to the fallen
                back = vision2 + 240;                               // a small valley, a short march (the user, 2026-10-26)
                // something huge is coming (the user, 2026-10-26: "it needs some delay"): the floor glows red and shakes harder, a drone
                // swells under slow heartbeats, two red eyes open high in the dark; then a breath of nothing at all; then he comes
                omen = back + 20;
                eyes = omen + 110;
                hush = omen + 150;
                azazel = hush + 20;                                 // he comes: a cocoon of red light over the place, unfurling
                fool = azazel + 100;
                // his voice rings on after each line (echoes, a great empty place): room for it before the next
                gate = fool + VoiceBank.ticks("azazel", "h_fool", 30) + 40;
                craft = gate + VoiceBank.ticks("azazel", "h_gate", 70) + 40;
                you = craft + VoiceBank.ticks("azazel", "h_craft", 110) + 50;   // he turns to you
                come = you + VoiceBank.ticks("azazel", "h_you", 60) + 36;
                gone = come + VoiceBank.ticks("azazel", "h_come", 80) + 60;
                // he goes in a burst of golden dust (the user, 2026-10-26: "he just disappears"); it hangs in the hall and settles before the title
                title = gone + 90;
                release = title + 40;
                end = release + 30;
                felt = teacher = sink = dark = rise = still = eyes2 = shake = pillars = erupt = ball = face = speak = 0;
            }
        }
    }
}
