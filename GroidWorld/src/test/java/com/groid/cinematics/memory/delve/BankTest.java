package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Fragment bank's rules ({@link Bank}): a quarter of every run kept, Points untouched, no buy below zero or twice. */
class BankTest {
    @Test
    void aQuarterOfEveryRunIsBanked() {
        assertEquals(0, Bank.carry(0));
        assertEquals(0, Bank.carry(3));
        assertEquals(2, Bank.carry(10));
        assertEquals(25, Bank.carry(103));
        assertEquals(0, Bank.carry(-5));
        assertEquals(37, Bank.afterRun(12, 100));               // adds up across runs
        assertEquals(25, Bank.afterRun(-4, 100));               // a bad bank never subtracts
    }

    @Test
    void theRestIsGone() {
        int run = 400, kept = Bank.carry(run);
        assertEquals(100, kept);
        assertEquals(300, run - kept);
    }

    @Test
    void buysNeedTheWholePrice() {
        for (Bank.Offer o : Bank.Offer.values()) {
            if (o == Bank.Offer.PURSE) continue;
            assertFalse(Bank.affords(o.price - 1, o));
            assertEquals(0, Bank.cost(o.price - 1, o));
            assertTrue(Bank.affords(o.price, o));
            assertEquals(o.price, Bank.cost(o.price, o));
        }
    }

    @Test
    void thePurseTakesWhatIsThereUpToItsPrice() {
        assertFalse(Bank.affords(0, Bank.Offer.PURSE));
        assertEquals(7, Bank.cost(7, Bank.Offer.PURSE));
        assertEquals(Bank.Offer.PURSE.price, Bank.cost(500, Bank.Offer.PURSE));
    }

    @Test
    void buyingEverythingNeverOverdraws() {
        int bank = 120;
        for (Bank.Offer o : Bank.Offer.values()) bank -= Bank.cost(bank, o);
        assertTrue(bank >= 0);
        assertEquals(0, bank);                                   // 30 + 45, relic unaffordable at 45, purse takes the last 45
    }

    @Test
    void theDeepStairBanksMore() {
        assertEquals(35, Bank.carry(100, true));
        assertEquals(25, Bank.carry(100, false));
        assertEquals(0, Bank.carry(-10, true));
        assertEquals(45, Bank.afterRun(10, 100, true));
        assertTrue(Bank.carry(1000, true) > Bank.carry(1000));
    }
}
