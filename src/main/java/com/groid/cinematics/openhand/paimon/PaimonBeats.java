package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Where Paimon's lines fall in his scenes. Laid out from the recorded lengths ({@link VoiceBank}, tools/gen_voice.py), on the server and every client alike,
 * so a retaken line moves everything after it. Ticks are scene ticks.
 */
public final class PaimonBeats {
    public static final String BANK = "paimon";
    /** Breath between his lines. */
    public static final int GAP = 18;
    public static final String[] INTRO = {"s_call", "s_hand"}, TALE = {"d_ash", "d_gems", "d_hand", "d_keep", "d_kneel"}, ECHO = {"e_rise", "e_true"}, FALL = {"a_fall", "a_door", "a_return"};

    private PaimonBeats() {}

    public static int ticks(String line) {
        return VoiceBank.ticks(BANK, line, 90);
    }

    /** Start tick of line {@code i} when the first begins at {@code from}. */
    public static int start(int from, String[] lines, int i) {
        int t = from;
        for (int k = 0; k < i; k++) t += ticks(lines[k]) + GAP;
        return t;
    }

    /** The tick after the last line has been said. */
    public static int end(int from, String[] lines) {
        return start(from, lines, lines.length) - GAP;
    }

    // ------------------------------------------------------------------ each scene's clock (server and client read the same)

    /** The Teacher's rite answered by his hand: the intro in the dark, he rises, he tells what he is. */
    public static final int SUMMON_FROM = 40;
    public static int summonRise() {
        return end(SUMMON_FROM, INTRO) + 30;
    }

    public static int summonTale() {
        return summonRise() + 80;
    }

    public static int summonLength() {
        return end(summonTale(), TALE) + 130;
    }

    /** At the Mansion's door: he is raised before it already, and speaks. */
    public static final int DOOR_RISE = 10, DOOR_TALE = 90;
    public static int doorLength() {
        return end(DOOR_TALE, TALE) + 130;
    }

    /** An altar answers: the pillar opens, a spirit lent from far off steps out. */
    public static final int REBIRTH_RISE = 40, REBIRTH_ECHO = 120;
    public static int rebirthLength() {
        return end(REBIRTH_ECHO, ECHO) + 80;
    }

    /** His last fall. */
    public static final int ASH_FROM = 24;
    public static int ashLength() {
        return end(ASH_FROM, FALL) + 100;
    }
}
