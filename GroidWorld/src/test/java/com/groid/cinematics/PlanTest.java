package com.groid.cinematics;

import com.groid.cinematics.memory.delve.Goal;
import com.groid.cinematics.memory.delve.Plan;
import com.groid.cinematics.memory.delve.RoomKind;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanTest {
    private static final List<RoomKind> FIGHT = List.of(RoomKind.COMBAT, RoomKind.ELITE, RoomKind.AMBUSH), QUIET = List.of(RoomKind.TREASURE, RoomKind.REST, RoomKind.BOON, RoomKind.CURSE);

    /** Plans floors of every size for many seeds and checks each floor's rules hold. */
    @Test void floorRulesHold() {
        for (long seed = 0; seed < 400; seed++) {
            RandomSource rnd = RandomSource.create(seed);
            for (int floor = 0; floor < Plan.floors(1); floor++) {
                int n = 6 + rnd.nextInt(9);
                List<List<RoomKind>> allowed = new ArrayList<>();
                boolean[] dead = new boolean[n];
                int[] dist = new int[n];
                for (int i = 0; i < n; i++) {
                    dead[i] = i >= 2 && rnd.nextInt(4) == 0;
                    dist[i] = i < 2 ? i : 1 + rnd.nextInt(5);
                    allowed.add(i < 2 ? List.of() : dead[i] ? QUIET : FIGHT);
                }
                Plan.Route route = Plan.routes(floor, Plan.floors(1), rnd).get(rnd.nextInt(2));
                List<Plan.Part> parts = Plan.assign(floor, Plan.floors(1), allowed, dead, dist, route, rnd);
                assertEquals(n, parts.size());
                assertEquals(RoomKind.START, parts.get(0).kind());
                assertEquals(floor == Plan.floors(1) - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN, parts.get(1).kind(), "seed " + seed);
                int fights = 0;
                for (int i = 2; i < n; i++) {
                    Plan.Part p = parts.get(i);
                    if (p.kind() == RoomKind.EXPLORE || p.kind() == RoomKind.HALL) continue;              // anything may stand empty
                    assertTrue(allowed.get(i).contains(p.kind()) || (p.kind() == RoomKind.SHOP || p.kind() == RoomKind.SMITH || p.kind() == RoomKind.EVENT || p.kind() == RoomKind.RELIQUARY) && (allowed.get(i).contains(RoomKind.TREASURE) || allowed.get(i).contains(RoomKind.REST) || allowed.get(i).contains(RoomKind.BOON)), "seed " + seed + " room " + i + " is " + p.kind() + " but may be " + allowed.get(i));
                    if (p.kind() == RoomKind.ELITE) assertTrue(floor > 0 && dist[i] >= 2, "an elite on the first floor or by the entrance, seed " + seed);
                    if (p.kind().fights) fights++;
                    if (p.mutator() != null) assertTrue(p.kind().fights);
                    if (route.mutator() != null && p.kind().fights) assertEquals(route.mutator(), p.mutator());
                }
                boolean canFight = false;
                for (int i = 2; i < n; i++) canFight |= allowed.get(i).contains(RoomKind.COMBAT);
                if (canFight) assertTrue(fights >= 1, "no fight on the floor, seed " + seed);
            }
        }
    }

    /** Every cleared floor offers a plain way down and a perilous one with a mutator, and before the last a deep stair. */
    @Test void routesOfferAChoice() {
        for (long seed = 0; seed < 200; seed++) {
            List<Plan.Route> r = Plan.routes((int) (seed % 3), Plan.floors(1), RandomSource.create(seed));
            int floor = (int) (seed % 3);
            assertTrue(r.size() >= 2 && r.size() <= 4);
            assertTrue(r.get(0).mutator() == null && r.get(1).mutator() != null && r.get(1).rich());
            assertEquals(floor < Plan.floors(1) - 1, r.stream().anyMatch(Plan.Route::deep), "the deep stair is offered before the last floor only");
        }
    }

    /** Small rooms are plain purges; an arena trial needs an arena's floor and comes once a floor; ambushes and guardians are purges. */
    @Test void goalsFitTheRoom() {
        RandomSource rnd = RandomSource.create(7);
        int[] seen = new int[Goal.values().length];
        for (int i = 0; i < 4000; i++) {
            int cells = rnd.nextInt(900);
            boolean trial = rnd.nextBoolean();
            Goal g = Plan.goal(RoomKind.COMBAT, cells, trial, rnd);
            seen[g.ordinal()]++;
            if (cells < Plan.ROOMY) assertEquals(Goal.PURGE, g);
            if (g == Goal.TRIAL) assertTrue(cells >= Plan.ARENA && !trial);
            assertEquals(Goal.PURGE, Plan.goal(RoomKind.AMBUSH, cells, trial, rnd));
            assertEquals(Goal.PURGE, Plan.goal(RoomKind.GUARDIAN, cells, trial, rnd));
            Goal e = Plan.goal(RoomKind.ELITE, cells, trial, rnd);
            assertTrue(e == Goal.PURGE || e == Goal.HUNT && cells >= Plan.ROOMY);
        }
        for (Goal g : Goal.values()) if (g != Goal.BOSS) assertTrue(seen[g.ordinal()] > 50, g + " is too rare");
        assertEquals(0, seen[Goal.BOSS.ordinal()], "a boss is the run's business, never a room's draw");
    }
}
