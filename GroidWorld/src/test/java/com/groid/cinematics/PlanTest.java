package com.groid.cinematics;

import com.groid.cinematics.memory.delve.Plan;
import com.groid.cinematics.memory.delve.RoomKind;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanTest {
    /** Walks a delve taking a random door each time and checks the pacing rules hold for every seed. */
    @Test void pacingRulesHold() {
        for (long seed = 0; seed < 500; seed++) {
            RandomSource rnd = RandomSource.create(seed);
            Plan plan = new Plan(rnd);
            RoomKind last = RoomKind.COMBAT;
            for (int floor = 0; floor < Plan.FLOORS; floor++) {
                boolean shrine = false;
                for (int room = 0; room < Plan.ROOMS; room++) {
                    List<Plan.Offer> o = plan.offers(floor, room);
                    if (room == Plan.ROOMS - 1) {
                        assertEquals(1, o.size());
                        assertEquals(floor == Plan.FLOORS - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN, o.get(0).kind());
                    } else {
                        assertTrue(o.size() >= 2 && o.size() <= 3, "doors");
                        if (room == 0) for (var x : o) assertTrue(x.kind().fights && x.mutator() == null, "first room is a plain fight");
                        if (room == Plan.ROOMS - 2) assertTrue(o.stream().anyMatch(x -> x.kind() == RoomKind.REST), "rest before the guardian");
                        if (room < 2) for (var x : o) assertFalse(x.kind() == RoomKind.ELITE, "no early elite");
                        assertTrue(o.stream().map(Plan.Offer::kind).distinct().count() >= Math.min(o.size(), 2) || o.stream().allMatch(x -> x.kind() == RoomKind.COMBAT), "variety");
                        for (var x : o) if (x.kind() == RoomKind.BOON) shrine = true;
                    }
                    var pick = o.get(rnd.nextInt(o.size()));
                    if (last == RoomKind.ELITE) assertTrue(o.stream().noneMatch(x -> x.kind() == RoomKind.ELITE), "no elite twice in a row");
                    plan.took(pick);
                    last = pick.kind();
                }
                assertTrue(shrine, "a shrine is offered every floor (seed " + seed + ")");
            }
        }
    }
}
