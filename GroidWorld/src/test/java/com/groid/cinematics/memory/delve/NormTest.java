package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/NORMALIZE.md: big fights last what the owner asked for at every depth; ordinary foes stay inside their cost's band. */
class NormTest {
    @Test
    void bigFightsLastTheirTime() {
        for (int d = 0; d <= 17; d++) {
            double mini = Norm.table(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, d).health() / Norm.dps(d);
            assertTrue(mini >= 45 && mini <= 75, "a miniboss lasts 45-75 s at depth " + d);
            assertTrue(Norm.table(RoomKind.GUARDIAN, Encounters.Tier.MINIBOSS, d).health() > Norm.table(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, d).health());
            assertTrue(Norm.table(RoomKind.NEMESIS, Encounters.Tier.BOSS, d).health() > Norm.table(RoomKind.GUARDIAN, Encounters.Tier.MINIBOSS, d).health());
            if (d > 0) assertTrue(Norm.table(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, d).damage() > Norm.table(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, d - 1).damage());
        }
        assertEquals(600, Norm.table(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, 0).health(), 1e-9);
    }

    @Test
    void boostAndUnquietRaiseTheNumbers() {
        Norm.Stats plain = Norm.stats(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, null, 6, Rating.Boost.NONE, false);
        Norm.Stats hard = Norm.stats(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, null, 6, Rating.boost(10, 5), true);
        assertTrue(hard.health() > plain.health() * 1.5 && hard.damage() > plain.damage() * 1.4);
    }

    @Test
    void ordinaryFoesStayInTheirBand() {
        assertEquals(8 * Norm.HP_HIGH, Norm.band(1395, 8 * Norm.HP_LOW, 8 * Norm.HP_HIGH), 1e-9, "a Brainiac met as a foe is not a wall");
        assertEquals(20, Norm.band(20, 3 * Norm.HP_LOW, 3 * Norm.HP_HIGH), 1e-9, "a zombie stays a zombie");
        assertEquals(0, Norm.band(0, 1, 6), 1e-9, "a mob whose attacks never read the attribute is left alone");
    }
}
