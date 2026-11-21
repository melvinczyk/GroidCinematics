package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/FIGHTS.md: big fights last what the owner asked for at every depth; ordinary foes stay inside their cost's band. */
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

    /** docs/delve/PROGRESSION.md 4.4: the orb tier is a foe boost of x1.0, x1.1, x1.2, and a dungeon's power scales on top; neither gates anything. */
    @Test
    void orbTierAndDungeonPowerBoostFoes() {
        assertEquals(1.0, Rating.tierFoes(0), 1e-9, "Artifact");
        assertEquals(1.1, Rating.tierFoes(1), 1e-9, "Heirloom");
        assertEquals(1.2, Rating.tierFoes(2), 1e-9, "Esoteric");
        assertEquals(1, Rating.tierFoes(null), 1e-9);
        Rating.Boost power = Rating.Boost.NONE.scaled(1.15);
        assertEquals(1.15, power.hp(), 1e-9);
        assertEquals(1.15, power.dmg(), 1e-9);
        assertEquals(Rating.Boost.NONE, Rating.Boost.NONE.scaled(1), "a root dungeon adds nothing");
        Norm.Stats base = Norm.stats(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, null, 6, Rating.Boost.NONE, false);
        Norm.Stats child = Norm.stats(RoomKind.MINIBOSS, Encounters.Tier.MINIBOSS, null, 6, Rating.Boost.NONE.scaled(1.15), false);
        assertEquals(base.health() * 1.15, child.health(), 1.0, "a child dungeon's bosses start 15% harder");
    }

    @Test
    void ordinaryFoesStayInTheirBand() {
        assertEquals(8 * Norm.HP_HIGH, Norm.band(1395, 8 * Norm.HP_LOW, 8 * Norm.HP_HIGH), 1e-9, "a Brainiac met as a foe is not a wall");
        assertEquals(20, Norm.band(20, 3 * Norm.HP_LOW, 3 * Norm.HP_HIGH), 1e-9, "a zombie stays a zombie");
        assertEquals(0, Norm.band(0, 1, 6), 1e-9, "a mob whose attacks never read the attribute is left alone");
    }
}
