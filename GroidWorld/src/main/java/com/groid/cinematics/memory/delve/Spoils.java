package com.groid.cinematics.memory.delve;

/**
 * What a run has banked toward its payout (docs/delve/ROGUELIKE.md §3) and the Echoes it has earned (§5). Pure numbers, so {@code SpoilsTest}
 * can check the economy: a win pays the bank x1.5, a wake the bank, a loss nothing (a quarter of its Fragments carry to the next delve); Pact and Unquiet multiply.
 */
public final class Spoils {
    public enum End { WON, WOKE, LOST }

    public static final int FIGHT = 1, ELITE = 2, GUARDIAN = 4, FLOOR = 3, BOSS = 8;
    public static final int NEMESIS = 12, E_NEMESIS = 15, MINIBOSS = 3, E_MINIBOSS = 5, E_FIRST = 10;
    public static final int E_FIGHT = 1, E_ELITE = 3, E_GUARDIAN = 5, E_FLOOR = 10, E_BOSS = 25;

    int points, echoes;

    public void fight() {
        points += FIGHT;
        echoes += E_FIGHT;
    }

    public void elite() {
        points += ELITE;
        echoes += E_ELITE;
    }

    public void guardian() {
        points += GUARDIAN + FLOOR;
        echoes += E_GUARDIAN + E_FLOOR;
    }

    public void boss() {
        points += BOSS;
        echoes += E_BOSS;
    }

    /** A Nemesis slain: a fat bank for the risk (docs/delve/OVERHAUL.md section 4). */
    public void nemesis() {
        points += NEMESIS;
        echoes += E_NEMESIS;
    }

    /** A miniboss felled in its arena (docs/delve/ENCOUNTERS.md): between an elite and a guardian. */
    public void miniboss() {
        points += MINIBOSS;
        echoes += E_MINIBOSS;
    }

    /** A variant felled for the first time by this player. */
    public void firstKill() {
        echoes += E_FIRST;
    }

    /** A bounty won (Swift, Untouched). */
    public void bounty() {
        points += 1;
        echoes += 1;
    }

    public int points() {
        return points;
    }

    /** The points paid out: the bank, scaled by how the run ended, the Pact and an Unquiet orb. */
    public static int paid(int points, End end, int pact, boolean unquiet) {
        double m = switch (end) {
            case WON -> 1.5;
            case WOKE -> 1.0;
            case LOST -> 0;                             // decided 2026-11-04: an unfinished delve pays no materials
        };
        return (int) Math.floor(points * m * Pact.spoilsMult(pact) * (unquiet ? 2 : 1));
    }

    /** Echoes kept: all of them, whatever the end, scaled by the Pact. */
    public static int echoes(int echoes, int pact) {
        return (int) Math.round(echoes * Pact.echoMult(pact));
    }

    /** Extra share of the payout from curses taken (Build.spoilsMult), read when the bank is paid. */
    public java.util.function.DoubleSupplier bonus = () -> 0;

    public int paid(End end, int pact, boolean unquiet) {
        return (int) Math.floor(paid(points, end, pact, unquiet) * (1 + Math.max(-0.5, bonus.getAsDouble())));
    }

    public int echoes(int pact) {
        return echoes(echoes, pact);
    }
}
