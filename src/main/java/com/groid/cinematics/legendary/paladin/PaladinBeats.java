package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.scene.VoiceBank;

import java.util.Map;

/**
 * The Possessed Paladin's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out
 * from his recorded lines ({@code voice/paladin.json}; the fallback lengths until they are recorded).
 * <p>
 * Lore (the pack owner, 2026-10-14; the bible, §6.2): Orion was the warden of the Collapsed Kingdom, a Builder kingdom so old that no
 * one living remembers its name, and the last of its knights. Helvar, swollen with Azazel's gift and raising an army to take the
 * Nether, came for its warriors, not its land: he tore their souls out and they rose again burning, the Charred Knights of his legion.
 * Orion stood against him, and for it Helvar sealed him in his own armour, to wear it forever, his soul kept from dying: a prison in
 * the shape of a knight.
 * <p>
 * His lines are two voices (the pack owner's G4): <b>Orion</b> the man ({@code o_} lines, the tired old knight telling his story) and
 * the <b>curse</b> speaking through him coldly ({@code c_} lines, the mod's own talk verbatim). At his death the curse is gone and only
 * the man speaks ({@code f_} lines). One line of Helvar's own, in the memory ({@code helvar} bank, {@code p_gate}).
 */
public final class PaladinBeats {
    public static final String WAKE = "paladin_wake";
    public static final String WAKE_SHORT = "paladin_wake_short";
    public static final String PHASE2 = "paladin_phase2";
    public static final String DEATH = "paladin_death";
    /** The voice bank his lines are read from (tools/gen_voice.py paladin). */
    public static final String BANK = "paladin";
    /** Helvar's bank: his one line in the memory. */
    public static final String HELVAR_BANK = "helvar";

    private PaladinBeats() {}

    /** His line lengths in ticks: from the voice bank, or the fallback until the lines are recorded (20 ticks a second). */
    public static int len(String line) {
        return VoiceBank.ticks(BANK, line, FALLBACK.getOrDefault(line, 40));
    }

    /** Helvar's line in the memory. */
    public static int lenHelvar(String line) {
        return VoiceBank.ticks(HELVAR_BANK, line, FALLBACK.getOrDefault("helvar:" + line, 50));
    }

    /** Before the lines are recorded: their spoken length at the pace the scene was cut to. */
    private static final Map<String, Integer> FALLBACK = Map.ofEntries(
            Map.entry("o_gate", 130), Map.entry("o_kingdom", 120), Map.entry("o_warden", 84), Map.entry("o_helvar", 120),
            Map.entry("o_souls", 72), Map.entry("o_burn", 124), Map.entry("o_curse", 140), Map.entry("helvar:p_gate", 66),
            Map.entry("c_slain", 46), Map.entry("c_soul", 52), Map.entry("o_plea", 120), Map.entry("c_shadow", 96),
            Map.entry("c_entered", 26), Map.entry("o_mine", 36), Map.entry("o_king", 92), Map.entry("o_now", 36),
            Map.entry("o_orion", 84), Map.entry("f_i", 20), Map.entry("f_free", 50), Map.entry("f_thanks", 38),
            Map.entry("f_knights", 70), Map.entry("f_rest", 80), Map.entry("f_name", 76));

    /**
     * <b>The Cursed Oath</b>: the player comes on him kneeling asleep on his sword in the crypt. Orion speaks from inside the armour and
     * the gate shows what it kept: a memory in gold — the kingdom's knights in their ranks, their warden at their head; Helvar walking
     * in from the dark; the knights' souls torn out of them one by one and the bodies standing again, charred, his; Orion's charge, and
     * the seal Helvar stamps on him that throws him to his knees — the same kneel the player found him in. Back in the crypt the curse
     * reads the mod's own lines over him, Orion begs to be freed before it wields him, and he rises in the mod's own awakening as the
     * curse takes him. POSSESSED PALADIN / The Cursed Oath.
     */
    public static final class Wake {
        /** Black to the first shot (the fade is over this). */
        public final int fade = 40;
        /** "Another one at the gate..." — Orion, from inside the armour. */
        public final int gate = 130;
        /** The memory opens: a gold flash, the lamps flare, the kingdom's knights stand up in their ranks round their warden. */
        public final int memory = gate + len("o_gate") + 24;
        /** "This was a kingdom of the Builders..." */
        public final int kingdom = memory + 40;
        /** "I was its warden..." — his sword raised, the ranks answering. */
        public final int warden = kingdom + len("o_kingdom") + 24;
        /** Helvar walks in out of the dark (the light goes cold) — "Then Helvar came..." */
        public final int helvar = warden + len("o_warden") + 30;
        /** "He had no use for our land. He wanted my knights." */
        public final int souls = helvar + len("o_helvar") + 20;
        /** The first soul torn out (one knight every {@link #THEFT_STEP} ticks; each body stands again, charred). */
        public final int theft = souls + len("o_souls") + 10;
        /** "He tore out their souls... and they rose again, burning..." */
        public final int burn = theft + 24;
        /** Orion charges him (the mod's jump slash). */
        public final int charge = Math.max(burn + len("o_burn") + 20, theft + THEFT_STEP * KNIGHTS + 20);
        /** Helvar's hand: the seal stamps on Orion's chest and throws him to his knees. */
        public final int sealed = charge + 40;
        /** Helvar: "Keep your gate, warden. Forever." */
        public final int verdict = sealed + 30;
        /** "For standing against him, he sealed me in my own armour..." */
        public final int curse = verdict + lenHelvar("p_gate") + 20;
        /** The memory dissolves, the kneeling warden crossfading into the sleeper (the same kneel). */
        public final int back = curse + len("o_curse") + 20;
        /** A crypt lamp goes out and the curse speaks over him: "One was slain.." */
        public final int slain = back + 60;
        /** The second lamp: "A Soul Trapped.." */
        public final int soul = slain + len("c_slain") + 30;
        /** The seal stamps itself on his breastplate, here and now. */
        public final int seal = soul + len("c_soul") + 30;
        /** "When the curse wakes, it wields me... free me." */
        public final int plea = seal + 46;
        /** He rises: the mod's own awakening (10.2 s), the gold of him going cold as the curse takes the body. */
        public final int rise = plea + len("o_plea") + 26;
        /** The curse answers: "A Shadow will cover the stars once again" — the crypt floods blue, the last lamp dies. */
        public final int shadow = rise + 150;
        /** POSSESSED PALADIN / The Cursed Oath. */
        public final int title = shadow + len("c_shadow") + 10;
        /** Let go (standing, awake: the fight is the player's). */
        public final int release = title + 110;
        public final int end = release + 10;

        /** The knights of the kingdom in the memory, and the ticks between their souls being taken. */
        public static final int KNIGHTS = 8, THEFT_STEP = 16;
    }

    /**
     * The stinger for a Paladin who joins the world already awake (a scroll, an egg, a command — the mod's own summon, not the arena's
     * sleeper): he turns to whoever is there and the title stands. Three to six seconds of weight, no lines (the bible, II.2.1).
     */
    public static final class WakeShort {
        public final int fade = 12;
        /** He turns: the last of the mod's own awakening, the sword brought up. */
        public final int turn = 14;
        public final int title = 120;
        public final int release = 220;
        public final int end = 234;
    }

    /**
     * <b>Orion</b>: his half health is crossed and the mod moves him to his second phase; the scene holds him for it. The seal stamps
     * again ("Entered." — the curse); the gold of his knights flickers round him for a breath, and the man answers ("I am not yours."
     * / "I held this gate for my king..."); he tears the curse's skin off in the mod's own phase clip, wings out, takes his name back
     * (the mod's own talk, verbatim: "Now i fight as.. / ..Orion, The Fractured Omen") and comes on guard with a cut of the blade.
     */
    public static final class Phase {
        /** Hard cut in: the seal stamps. "Entered." (the curse). */
        public final int stamp = 30;
        /** His knights, gold, round him for a breath. */
        public final int flicker = stamp + len("c_entered") + 10;
        /** "I am not yours." (Orion). */
        public final int mine = flicker + 30;
        /** "I held this gate for my king. I will never hold it for you." */
        public final int king = mine + len("o_mine") + 24;
        /** The mod's own second-phase clip (7.38 s): the wings out, the curse's hold torn. */
        public final int morph = king + len("o_king") + 24;
        /** "Now i fight as.." (the mod's line: his name taken back). */
        public final int now = morph + 150;
        /** "..Orion, The Fractured Omen" — the name stands over him. */
        public final int orion = now + len("o_now") + 10;
        /** A cut of the blade (the mod's sword slam), then on guard. */
        public final int cut = orion + 24;
        /** Let go, second phase, the fight on. */
        public final int release = orion + len("o_orion") + 70;
        public final int end = release + 8;
    }

    /**
     * <b>Released</b>: he dies and the mod's own death animation is held at {@link #HOLD} (it removes him at 100) while ours plays.
     * The curse is gone with the body: only Orion speaks, and he is free. His soul rises out of him in his own true skin (the mod's
     * paladin_of_justice) and thanks the warrior; his knights stand out of the dark round him, still charred, still Helvar's, and he
     * asks the warrior to give them the same rest. For a breath they are gold again and kneel to their warden; and the man remembers
     * the kingdom's name. The lamps come back to life and the title stands.
     */
    public static final class Death {
        /** The mod's own death clock held here (it removes him at 100): his wreck lies through our scene. */
        public static final int HOLD = 99;
        /** "I.." (the mod's line, verbatim). */
        public final int iAm = 80;
        /** "..Am Free.." */
        public final int free = iAm + len("f_i") + 30;
        /** "Thank you, warrior." — the soul rises out of the wreck. */
        public final int thanks = free + len("f_free") + 40;
        /** His knights stand out of the dark round him, charred. */
        public final int knights = thanks + len("f_thanks") + 40;
        /** "My knights still march for him... burning." */
        public final int march = knights + 40;
        /** "Find them, warrior. Give them the rest you gave me." */
        public final int rest = march + len("f_knights") + 24;
        /** For a breath they are gold again, and kneel to him. */
        public final int kneel = rest + len("f_rest") + 10;
        /** "I remember its name now... I remember." */
        public final int name = kneel + 60;
        /** The soul column: the lamps of the crypt flare back to life, gold. */
        public final int rise = name + len("f_name") + 30;
        /** RELEASED. */
        public final int title = rise + 80;
        /** Let go: his death clock runs on and the mod removes him in the dark. */
        public final int release = title + 130;
        public final int end = release + 10;
    }
}
