package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.scene.VoiceBank;

import java.util.Map;

/**
 * The Possessed Paladin's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out
 * from his recorded lines ({@code voice/paladin.json}; the fallback lengths until they are recorded).
 * <p>
 * Lore (the pack owner, 2026-10-12; fits the bible): Orion was the warden of the Collapsed Kingdom and its last faithful knight. When
 * Helvar wrote the kingdom's dead into his ledger, he wrote the entry in Orion's own name, and the curse came on him for refusing it:
 * his soul belongs to the book now. His knights died in the collapse and became the Haunted, Fractured, Beheaded and Resurrected
 * Knights that still walk the kingdom — souls stolen into Helvar's service. He fights to keep from being written in again, and to
 * keep his warriors out of the clerk's hand.
 * <p>
 * His lines are two voices (the pack owner's G4): the <b>curse</b> speaks through him coldly (the ledger read aloud: {@code c_}
 * lines, the mod's own talk 1–3 and 4–5 verbatim), and <b>Orion</b> the man pushes back ({@code o_} lines). At his death the curse
 * is gone and only the man speaks ({@code f_} lines): the mod's own "I.. / ..Am Free.." and the thanks to the warrior who freed him.
 */
public final class PaladinBeats {
    public static final String WAKE = "paladin_wake";
    public static final String WAKE_SHORT = "paladin_wake_short";
    public static final String PHASE2 = "paladin_phase2";
    public static final String DEATH = "paladin_death";
    /** The voice bank his lines are read from (tools/gen_voice.py paladin). */
    public static final String BANK = "paladin";

    private PaladinBeats() {}

    /** His line lengths in ticks: from the voice bank, or the fallback until the lines are recorded (20 ticks a second). */
    public static int len(String line) {
        return VoiceBank.ticks(BANK, line, FALLBACK.getOrDefault(line, 40));
    }

    /** Before the lines are recorded: their spoken length at the pace the scene was cut to. */
    private static final Map<String, Integer> FALLBACK = Map.ofEntries(
            Map.entry("c_slain", 46), Map.entry("c_soul", 52), Map.entry("o_plea", 88), Map.entry("c_shadow", 96),
            Map.entry("c_entered", 26), Map.entry("o_mine", 36), Map.entry("o_strike", 46), Map.entry("o_now", 36),
            Map.entry("o_orion", 84), Map.entry("f_i", 20), Map.entry("f_free", 50), Map.entry("f_thanks", 38),
            Map.entry("f_knights", 66), Map.entry("f_name", 88));

    /**
     * <b>The Cursed Oath</b>: the player comes on him asleep in the crypt of the Collapsed Kingdom, a knight of his still kneeling at
     * his post beside him. The crypt lamps go out one by one, an ink stroke in the air, and the curse reads its entries over him
     * (the mod's own talk 1–3); the ledger's seal stamps itself on his breastplate. The man inside pushes one plea out against it,
     * and rises — the curse floods the crypt blue and muzzles him, and the title stands over him.
     */
    public static final class Wake {
        /** Black to the first shot (the fade is over this). */
        public final int fade = 40;
        /** The first crypt lamp goes out (ink stroke), and the curse speaks over the sleeping man: "One was slain.." */
        public final int slain = 190;
        /** The second lamp: "A Soul Trapped.." */
        public final int soul = slain + len("c_slain") + 50;
        /** The ledger's seal stamps itself on his breastplate (a full turn of the sigil). */
        public final int seal = soul + len("c_soul") + 50;
        /** Orion pushes a plea out against the curse: "My soul was written, warrior... free it from the clerk." */
        public final int plea = seal + 150;
        /** He rises: the mod's own awaken clip (7.71s), the seal straining on him. */
        public final int rise = plea + len("o_plea") + 50;
        /** The curse answers: "A Shadow will cover the stars once again" — the fog floods the crypt blue and the lamps die. */
        public final int shadow = rise + 150;
        /** POSSESSED PALADIN / The Cursed Oath. */
        public final int title = shadow + len("c_shadow") + 20;
        /** Let go (standing, awake: the fight is the player's). */
        public final int release = title + 130;
        public final int end = release + 10;
    }

    /**
     * The stinger for a Paladin who joins the world already awake (a scroll, an egg, a command — the mod's own summon, not the arena's
     * sleeper): he turns to whoever is there and the title stands. Three to six seconds of weight, no lines (the bible, II.2.1).
     */
    public static final class WakeShort {
        public final int fade = 12;
        /** He turns: the mod's own awaken clip run short (the first third of it). */
        public final int turn = 14;
        public final int title = 130;
        public final int release = 230;
        public final int end = 244;
    }

    /**
     * <b>Orion</b>: his half health is crossed and the mod moves him to his second phase; the scene holds him for it. The ledger's
     * seal stamps again and the curse claims the entry ("Entered."); Orion answers it piece by piece ("I am not yours." / "Then
     * strike me from it.") and tears the curse's second skin off in the mod's own phase clip — wings out, the bar renamed
     * (the mod's own talk 4–5, verbatim: "Now i fight as.. / ..Orion, The Fractured Omen").
     */
    public static final class Phase {
        /** Hard cut in: the seal stamps. */
        public final int stamp = 40;
        /** "Entered." (the curse, cold). */
        public final int entered = stamp;
        /** "I am not yours." (Orion). */
        public final int mine = entered + len("c_entered") + 50;
        /** "Then strike me from it." */
        public final int strike = mine + len("o_mine") + 50;
        /** The mod's own second-phase clip (7.38s): the wings out, the curse's hold torn. */
        public final int morph = strike + len("o_strike") + 40;
        /** "Now i fight as.." (the mod's line: his name taken back). */
        public final int now = morph + 170;
        /** "..Orion, The Fractured Omen" — the name stands over him. */
        public final int orion = now + len("o_now") + 20;
        /** Let go, second phase, the fight on. */
        public final int release = orion + len("o_orion") + 110;
        public final int end = release + 8;
    }

    /**
     * <b>Released</b>: he dies and the mod's own death animation is held at {@link #HOLD} (it removes him at 100) while ours plays.
     * The curse is gone with the body: only Orion speaks, and he is free. His soul rises out of him in his own true skin (the mod's
     * paladin_of_justice), thanks the warrior, and asks the one thing left: his knights are still in Helvar's book, and the clerk
     * is writing the living now. The ledger strikes out: NO ENTRY. The lamps come back to life and the title stands.
     */
    public static final class Death {
        /** The mod's own death clock held here (it removes him at 100): his wreck lies through our scene. */
        public static final int HOLD = 99;
        /** He lifts his head from the fall and looks at the player. */
        public final int look = 90;
        /** "I.." (the mod's line, verbatim). */
        public final int iAm = look + 30;
        /** "..Am Free.." */
        public final int free = iAm + len("f_i") + 36;
        /** "Thank you, warrior." — the soul starts rising out of the wreck. */
        public final int thanks = free + len("f_free") + 50;
        /** "My knights are still in his book. Every one." — the knights of the kingdom kneel out of the dark. */
        public final int knights = thanks + len("f_thanks") + 70;
        /** "He is writing the living now. Before he reaches your name." */
        public final int name = knights + len("f_knights") + 50;
        /** The ledger: the knights' entries struck out in ink, and under the player's name — NO ENTRY. */
        public final int strike = name + len("f_name") + 30;
        /** The soul column: the lamps of the crypt flare back to life, gold. */
        public final int rise = strike + 110;
        /** RELEASED. */
        public final int title = rise + 90;
        /** Let go: his death clock runs on and the mod removes him in the dark. */
        public final int release = title + 140;
        public final int end = release + 10;
    }
}
