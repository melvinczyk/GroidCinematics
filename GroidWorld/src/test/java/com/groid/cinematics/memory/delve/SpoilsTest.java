package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The payout economy (docs/delve/ROGUELIKE.md §3): a full clear pays a little over one table, a loss half the bank, Pact and Unquiet multiply. */
class SpoilsTest {
    /** A plausible full run: three floors of five fight rooms, two elites a floor, a guardian on floors 1 and 2, the boss. */
    private static Spoils fullRun() {
        Spoils s = new Spoils();
        for (int f = 0; f < 3; f++) {
            for (int i = 0; i < 5; i++) s.fight();
            s.elite();
            s.elite();
            if (f < 2) s.guardian();
        }
        s.boss();
        return s;
    }

    @Test
    void aFullClearPaysAboutOneAndAHalfTables() {
        Spoils s = fullRun();
        assertEquals(49, s.points());
        int won = s.paid(Spoils.End.WON, 0, false);
        assertTrue(won >= 60 && won <= 80, "a Pact 0 clear should pay 1.5-2 tables of 40: " + won);
    }

    @Test
    void lossPaysNothingWakeKeepsAll() {
        Spoils s = fullRun();
        assertEquals(0, s.paid(Spoils.End.LOST, 0, false), "an unfinished delve pays no materials");
        assertEquals(s.points(), s.paid(Spoils.End.WOKE, 0, false));
        assertTrue(s.paid(Spoils.End.WON, 0, false) > s.paid(Spoils.End.WOKE, 0, false), "pressing on must pay more than waking");
    }

    @Test
    void pactAndUnquietMultiplyButCap() {
        assertEquals(40, Spoils.paid(40, Spoils.End.WOKE, 0, false));
        assertEquals(56, Spoils.paid(40, Spoils.End.WOKE, 2, false));
        assertEquals(80, Spoils.paid(40, Spoils.End.WOKE, 5, false));
        assertEquals(84, Spoils.paid(40, Spoils.End.WOKE, 6, false), "past Pact 5 each still pays, more slowly");
        assertEquals(100, Spoils.paid(40, Spoils.End.WOKE, 10, false), "x2.5 at the top");
        assertEquals(80, Spoils.paid(40, Spoils.End.WOKE, 0, true));
    }

    @Test
    void echoesAreKeptOnALoss() {
        Spoils s = new Spoils();
        s.fight();
        s.elite();
        assertEquals(4, s.echoes(0));
        assertEquals(6, s.echoes(2));
    }

    @Test
    void pactPricesRise() {
        assertEquals(30, Pact.price(3, 30));
        assertEquals(41, Pact.price(4, 30));
        assertEquals(1.0, Pact.budgetMult(2));
        assertEquals(1.25, Pact.budgetMult(3));
    }
}
