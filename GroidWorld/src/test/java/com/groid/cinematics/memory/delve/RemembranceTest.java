package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Permanent progression (docs/delve/ROGUELIKE.md §5): unlocks load, chain, cost Echoes, and Pacts open one at a time by winning. */
class RemembranceTest {
    @Test
    void unlocksLoadAndTheirChainsResolve() {
        List<Remembrance.Unlock> all = Remembrance.unlocks();
        assertTrue(all.size() >= 10, "remembrance.json did not load");
        Set<String> ids = new HashSet<>();
        for (Remembrance.Unlock u : all) assertTrue(ids.add(u.id()), "duplicate " + u.id());
        for (Remembrance.Unlock u : all) assertTrue(u.needs().isEmpty() || ids.contains(u.needs()), u.id() + " needs an unknown " + u.needs());
        int total = all.stream().mapToInt(Remembrance.Unlock::cost).sum();
        assertTrue(total >= 1200 && total <= 6000, "the whole tree (with the ranked Hall lines, the long tail) should take a few dozen runs: " + total);
    }

    @Test
    void buyingNeedsEchoesAndThePrerequisite() {
        Remembrance.Record r = new Remembrance.Record();
        Remembrance.Unlock coin = find("old_coin"), purse = find("purse");
        assertFalse(r.buy(coin));
        r.echoes = 200;
        assertFalse(r.buy(purse), "purse needs old_coin");
        assertTrue(r.buy(coin));
        assertFalse(r.buy(coin), "bought twice");
        assertTrue(r.buy(purse));
        assertEquals(200 - coin.cost() - purse.cost(), r.echoes);
    }

    @Test
    void altarOffersCheapestAffordableFirst() {
        Remembrance.Record r = new Remembrance.Record();
        r.echoes = 60;
        List<Remembrance.Unlock> o = r.offers(Remembrance.unlocks(), 3);
        assertFalse(o.isEmpty());
        for (Remembrance.Unlock u : o) assertTrue(u.cost() <= 60 && u.needs().isEmpty());
        for (int i = 1; i < o.size(); i++) assertTrue(o.get(i - 1).cost() <= o.get(i).cost());
    }

    @Test
    void pactsOpenOneAtATimeAndOnlyByWinning() {
        Remembrance.Record r = new Remembrance.Record();
        r.ended(30, false, 0);
        assertEquals(0, r.pact);
        assertEquals(30, r.echoes, "a loss still banks Echoes");
        r.ended(50, true, 0);
        assertEquals(1, r.pact);
        r.ended(50, true, 0);
        assertEquals(1, r.pact, "winning below your highest Pact opens nothing");
        r.ended(50, true, 1);
        assertEquals(2, r.pact);
        for (int i = 0; i < 10; i++) r.ended(0, true, r.pact);
        assertEquals(Pact.MAX, r.pact);
        assertEquals(14, r.runs);
    }

    private static Remembrance.Unlock find(String id) {
        return Remembrance.unlocks().stream().filter(u -> u.id().equals(id)).findFirst().orElseThrow();
    }
}
