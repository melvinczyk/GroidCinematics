package com.groid.cinematics.memory.delve;

import com.groid.cinematics.memory.MemoryData;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Monte Carlo over the run's real rules ({@link Plan}, {@link Spoils}, {@link Deeds}, {@link Build#draft}): a player model plays careers, so the economy, the draft's fairness and the long
 * tail are checked by number. Numbers printed here are the ones quoted in docs/delve/OVERHAUL.md section 10.
 */
class EconomySimTest {
    /** A floor as the plan gives it, with nine rooms: fights and quiet rooms. */
    private static List<Plan.Part> floor(int f, Plan.Mods mods, RandomSource r) {
        return floor(f, mods, r, Plan.floors(1));
    }

    private static List<Plan.Part> floor(int f, Plan.Mods mods, RandomSource r, int floors) {
        int n = 11;
        List<List<RoomKind>> allowed = new ArrayList<>();
        boolean[] dead = new boolean[n];
        int[] dist = new int[n];
        for (int i = 0; i < n; i++) {
            allowed.add(List.of(RoomKind.COMBAT, RoomKind.ELITE, RoomKind.AMBUSH, RoomKind.BOON, RoomKind.REST, RoomKind.CURSE, RoomKind.TREASURE));
            dead[i] = i % 3 == 0;
            dist[i] = i / 2;
        }
        return Plan.assign(f, floors, allowed, dead, dist, Plan.FIRST, mods, r);
    }

    /** One run by a player who clears {@code share} of the optional fights, dying per floor at {@code risk}. Answers the bank and how it ended. */
    private record Run(Spoils spoils, Spoils.End end, int floors) {}

    private static Run run(double share, double risk, boolean wakeAfterFirst, RandomSource r) {
        return run(Plan.floors(1), share, risk, wakeAfterFirst, r);
    }

    /** As above over a run of {@code floors} floors (Descent 1 is 3, Descent 2 is 4, Descent 3 is 5). */
    private static Run run(int floors, double share, double risk, boolean wakeAfterFirst, RandomSource r) {
        Spoils s = new Spoils();
        for (int f = 0; f < floors; f++) {
            List<Plan.Part> parts = floor(f, Plan.Mods.NONE, r);
            int fights = 0;
            for (Plan.Part p : parts) if (p.kind().fights && p.kind() != RoomKind.GUARDIAN && p.kind() != RoomKind.BOSS) fights++;
            int quota = Math.min(fights, Math.max(2, (int) Math.ceil(fights * 0.6)));
            int played = quota + (int) Math.round((fights - quota) * share);
            int seen = 0;
            for (Plan.Part p : parts) {
                if (!p.kind().fights || p.kind() == RoomKind.GUARDIAN || p.kind() == RoomKind.BOSS) continue;
                if (seen++ >= played) break;
                s.fight();
                if (p.kind() == RoomKind.ELITE) s.elite();
            }
            if (r.nextDouble() < risk) return new Run(s, Spoils.End.LOST, f + 1);
            if (f < floors - 1) {
                s.guardian();
                if (wakeAfterFirst && f == 0) return new Run(s, Spoils.End.WOKE, f + 1);
            } else s.boss();
        }
        return new Run(s, Spoils.End.WON, floors);
    }

    private static double meanPaid(double share, double risk, boolean wake, int pact, int n, RandomSource r) {
        double t = 0;
        for (int i = 0; i < n; i++) {
            Run x = run(share, risk, wake, r);
            t += x.spoils.paid(x.end, pact, false);
        }
        return t / n;
    }

    /** Descents (docs/delve/PROGRESSION.md 4.1): a longer run banks more, a Wake never beats a clear, and the plan puts the boss only on the last floor of any length. */
    @Test
    void payoutGrowsWithTheDescent() {
        RandomSource r = RandomSource.create(31);
        double prev = 0;
        for (int d = 1; d <= Descents.MAX; d++) {
            int floors = Plan.floors(d);
            assertEquals(2 + d, floors);
            double clear = 0, wake = 0;
            int n = 2000;
            for (int i = 0; i < n; i++) {
                Run x = run(floors, 1, 0, false, r);
                clear += x.spoils.paid(x.end, 0, false);
                Run w = run(floors, 1, 0, true, r);
                wake += w.spoils.paid(w.end, 0, false);
            }
            clear /= n;
            wake /= n;
            System.out.printf("[sim] Descent %d (%d floors): clear %.0f, wake after floor 1 %.0f%n", d, floors, clear, wake);
            assertTrue(clear > prev, "Descent " + d + " must pay more than the one before");
            assertTrue(clear > wake, "a Wake never beats a clear");
            prev = clear;
        }
        for (int d = 1; d <= Descents.MAX; d++)
            for (int f = 0; f < Plan.floors(d); f++) {
                RoomKind second = floor(f, Plan.Mods.NONE, r, Plan.floors(d)).get(1).kind();
                assertEquals(f == Plan.floors(d) - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN, second, "the boss only closes the last floor of Descent " + d);
            }
    }

    @Test
    void payoutFollowsHowYouPlayed() {
        RandomSource r = RandomSource.create(11);
        double thorough = meanPaid(1, 0, false, 0, 2000, r), direct = meanPaid(0, 0, false, 0, 2000, r), waker = meanPaid(1, 0, true, 0, 2000, r);
        System.out.printf("[sim] Pact 0 clear: every room %.0f, quota only %.0f, wake after floor 1 %.0f%n", thorough, direct, waker);
        assertTrue(thorough > direct * 1.15, "clearing optional rooms must pay: " + thorough + " vs " + direct);
        assertTrue(direct > waker * 1.5, "pressing on must beat waking early: " + direct + " vs " + waker);
        assertTrue(waker > 0, "a wake pays");
        assertTrue(thorough >= 30 && thorough <= 110, "a full clear should pay about one to two and a half tables of 40: " + thorough);
    }

    /** The gear audit (2026-11-14): free gear picks a floor's plan guarantees (guardian, miniboss, elites, gear-paying fights); finds and vaults come on top. */
    @Test
    void everyFloorPaysEnoughGearPicks() {
        RandomSource r = RandomSource.create(21);
        double[] picks = new double[Plan.floors(1)];
        int n = 2000;
        for (int i = 0; i < n; i++)
            for (int f = 0; f < Plan.floors(1); f++)
                for (Plan.Part p : floor(f, Plan.Mods.NONE, r)) {
                    if (p.kind() == RoomKind.GUARDIAN || p.kind() == RoomKind.MINIBOSS || p.kind() == RoomKind.ELITE || p.reward() == Reward.GEAR) picks[f]++;
                }
        for (int f = 0; f < Plan.floors(1); f++) {
            picks[f] /= n;
            System.out.printf("[sim] floor %d: %.2f free gear picks from the plan%n", f + 1, picks[f]);
            assertTrue(picks[f] >= 1.0, "floor " + (f + 1) + " pays too little gear: " + picks[f]);
        }
    }

    @Test
    void pushingOnIsARealRiskNotAlwaysCorrect() {
        RandomSource r = RandomSource.create(12);
        // a confident player should press on; one likely to die on each later floor should wake. Break-even is about 55% a floor. Neither is always right.
        double pressSafe = meanPaid(1, 0.05, false, 0, 4000, r), wakeSafe = meanPaid(1, 0.05, true, 0, 4000, r);
        double pressRisky = meanPaid(1, 0.7, false, 0, 8000, r), wakeRisky = meanPaid(1, 0.7, true, 0, 8000, r);
        System.out.printf("[sim] expected spoils: strong player press %.0f wake %.0f; weak player press %.0f wake %.0f%n", pressSafe, wakeSafe, pressRisky, wakeRisky);
        assertTrue(pressSafe > wakeSafe, "a strong player should press on");
        assertTrue(wakeRisky > pressRisky, "a struggling player should wake: the choice must be real");
    }

    @Test
    void pactRewardsButNeverRunsAway() {
        assertEquals(1.0, Pact.spoilsMult(0));
        assertEquals(2.1, Pact.spoilsMult(6), 1e-9);
        assertEquals(2.5, Pact.spoilsMult(10), 1e-9, "the cap");
        double prev = 0;
        for (int i = 0; i <= Pact.MAX; i++) {
            assertTrue(Pact.spoilsMult(i) > prev, "every Pact must pay more");
            prev = Pact.spoilsMult(i);
        }
        assertEquals(Pact.MAX + 1, Pact.NAMES.length);
        assertEquals(Pact.MAX + 1, Pact.DESC.length);
    }

    /** A career: runs, Echoes, deeds. The unlock tree must take dozens of runs, and deeds must keep paying past it. */
    @Test
    void theLongTailLastsAndNeverEndsInADeadEnd() {
        RandomSource r = RandomSource.create(13);
        Remembrance.Record rec = new Remembrance.Record();
        List<Remembrance.Unlock> tree = Remembrance.unlocks();
        int runs = 0, treeDoneAt = -1;
        int[] classes = {0};
        List<Classes.Cls> cls = Classes.all();
        while (runs < 400) {
            runs++;
            int pact = rec.pact;
            double risk = Math.max(0.05, 0.35 - runs * 0.004 + pact * 0.03);                       // a player learning
            Run x = run(0.5, risk, false, r);
            int echoes = x.spoils.echoes(pact);
            rec.ended(echoes, x.end == Spoils.End.WON, pact);
            rec.add("runs", 1);
            if (x.end == Spoils.End.WON) {
                rec.add("clears", 1);
                rec.add("clears.class." + cls.get(classes[0]++ % cls.size()).id(), 1);
                for (int i = 0; i <= pact; i++) rec.add("clears.pact." + i, 1);
            }
            Deeds.settle(rec);
            for (Remembrance.Unlock u : tree) if (rec.canBuy(u)) rec.buy(u);
            if (treeDoneAt < 0 && rec.owned.containsAll(tree.stream().map(Remembrance.Unlock::id).toList())) treeDoneAt = runs;
        }
        System.out.printf("[sim] career: tree finished at run %d; Pact %d at run 400; %d deeds of %d%n", treeDoneAt, rec.pact, rec.deeds.size(), Deeds.all().size());
        assertTrue(treeDoneAt >= 25, "the tree should not finish in under 25 runs: " + treeDoneAt);
        assertTrue(treeDoneAt > 0 && treeDoneAt <= 150, "nor take more than 150: " + treeDoneAt);
        assertTrue(rec.pact >= 6, "a learning player should climb the Pacts: " + rec.pact);
    }

    @Test
    void theDraftOffersDifferentFamiliesAndABuildCanBePursued() {
        RandomSource r = RandomSource.create(14);
        int offers = 0, wide = 0, holdsMine = 0, repeats = 0, mineChances = 0;
        for (int run = 0; run < 400; run++) {
            Build b = new Build();
            Set<String> last = new HashSet<>();
            for (int pick = 0; pick < 12; pick++) {
                List<Boon> offer = b.draft(3, pick % 3 == 0 ? 1 : 0, r);
                if (offer.isEmpty()) break;
                offers++;
                Set<String> fam = new HashSet<>();
                Set<String> ids = new HashSet<>();
                for (Boon x : offer) {
                    fam.add(x.family());
                    ids.add(x.id());
                }
                if (fam.size() >= Math.min(3, offer.size())) wide++;
                if (!java.util.Collections.disjoint(ids, last)) repeats++;
                last = ids;
                if (!b.families().isEmpty()) {
                    mineChances++;
                    for (Boon x : offer) if (b.families().contains(x.family())) {
                        holdsMine++;
                        break;
                    }
                }
                b.add(offer.get(r.nextInt(offer.size())));
            }
        }
        System.out.printf("[sim] draft: %d offers, %.0f%% three families, repeats %d, %.0f%% hold a family you have%n", offers, 100.0 * wide / offers, repeats, 100.0 * holdsMine / Math.max(1, mineChances));
        assertTrue(wide > offers * 0.75, "most offers must span three families: " + wide + "/" + offers);
        assertTrue(holdsMine >= mineChances * 0.99, "a card of a family you hold must always be there");
        assertTrue(repeats < offers * 0.02, "the same cards must not come twice running: " + repeats);
    }

    @Test
    void gemsAndOrbsBackFollowThePact() {
        assertEquals(0, MemoryData.gemCount(29));
        assertEquals(2, MemoryData.gemCount(74));
        assertEquals(0.0, MemoryData.orbBack(2));
        assertEquals(0.10, MemoryData.orbBack(3), 1e-9);
        assertEquals(0.45, MemoryData.orbBack(10), 1e-9, "never an orb for sure: the far-out trip still matters");
    }

    @Test
    void facetsBendThePlanAsTheySay() {
        RandomSource r = RandomSource.create(16);
        int plainElites = 0, warElites = 0, forges = 0, shrines = 0;
        for (int i = 0; i < 400; i++) {
            for (Plan.Part p : floor(1, Plan.Mods.NONE, r)) if (p.kind() == RoomKind.ELITE) plainElites++;
            for (Plan.Part p : floor(1, new Plan.Mods(1, false, false, false, false, false), r)) if (p.kind() == RoomKind.ELITE) warElites++;
            for (Plan.Part p : floor(1, new Plan.Mods(0, true, false, false, false, true), r)) {
                if (p.kind() == RoomKind.SHOP) forges++;
                assertTrue(p.reward() != Reward.BOON_RARE, "Mercantile rooms pay plain boons");
            }
            for (Plan.Part p : floor(1, new Plan.Mods(0, false, false, true, true, false), r)) if (p.kind() == RoomKind.BOON) shrines++;
        }
        assertTrue(warElites > plainElites, "Warlike adds elites");
        assertEquals(400, forges, "Mercantile: a shop every floor");
        assertEquals(0, shrines, "Reliquary: no shrines");
    }

    @Test
    void facetPayoutIsAChoiceNotAnUpgrade() {
        assertEquals(2.0, Facet.DUST_VEINED.payout("dust"));
        assertEquals(0.75, Facet.DUST_VEINED.payout("material"));
        assertEquals(1.4, Facet.DEEP_VEINED.payout("material"));
        assertEquals(0.0, Facet.DEEP_VEINED.payout("dust"));
        assertEquals(1.0, Facet.WARLIKE.payout("dust"));
        assertEquals(3, Facet.SIGIL_MARKED.sigilRolls());
        RandomSource r = RandomSource.create(17);
        Set<Facet> seen = new HashSet<>();
        for (int i = 0; i < 2000; i++) seen.add(Facet.draw(r, true));
        assertEquals(Facet.values().length, seen.size(), "every facet can be drawn");
        for (int i = 0; i < 500; i++) assertTrue(Facet.draw(r, false) != Facet.KEYED, "no Keyed without a set to name");
    }

    @Test
    void deedsAreWellFormedAndPayOnce() {
        assertTrue(Deeds.all().size() >= 25, "deeds.json did not load");
        Set<String> ids = new HashSet<>();
        for (Deeds.Deed d : Deeds.all()) {
            assertTrue(ids.add(d.id()), "duplicate " + d.id());
            assertTrue(d.at() >= 1 && !d.stat().isEmpty(), d.id());
        }
        Remembrance.Record r = new Remembrance.Record();
        r.add("clears", 1);
        int before = r.echoes;
        List<Deeds.Deed> done = Deeds.settle(r);
        assertTrue(done.stream().anyMatch(d -> d.id().equals("first_clear")));
        assertTrue(r.echoes > before);
        int after = r.echoes;
        assertTrue(Deeds.settle(r).isEmpty(), "a deed pays once");
        assertEquals(after, r.echoes);
    }

    @Test
    void oathsAreEachATrade() {
        assertTrue(Oaths.all().size() >= 4);
        Set<String> unlocks = new HashSet<>();
        for (Remembrance.Unlock u : Remembrance.unlocks()) unlocks.add(u.id());
        for (Oaths.Oath o : Oaths.all()) assertTrue(unlocks.contains("oath_" + o.id()), o.id() + ": cannot be bought");
    }

    @Test
    void boonGatesCanBeOpened() {
        Set<String> sources = new HashSet<>();
        for (Remembrance.Unlock u : Remembrance.unlocks()) sources.add(u.id());
        for (Deeds.Deed d : Deeds.all()) if (!d.grant().isEmpty()) sources.add(d.grant());
        for (Boon b : DelveData.boons()) if (!b.unlock().isEmpty()) assertTrue(sources.contains(b.unlock()), b.id() + " waits on " + b.unlock() + ", which nothing grants");
    }

    @Test
    void theCurioPoolIsRealItemsWithTiersAndTags() throws Exception {
        try (var in = EconomySimTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/curios.json")) {
            var root = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var a = root.getAsJsonArray("curios");
            assertTrue(a.size() >= 100, "the pool should span the pack: " + a.size());
            int[] tiers = new int[5];
            Set<String> mods = new HashSet<>();
            for (var e : a) {
                var o = e.getAsJsonObject();
                tiers[o.get("tier").getAsInt()]++;
                mods.add(o.get("id").getAsString().split(":")[0]);
                assertFalse(o.getAsJsonArray("tags").isEmpty(), o + " has no tags");
            }
            for (int t = 0; t < 5; t++) assertTrue(tiers[t] >= 5, "tier " + t + " is thin: " + tiers[t]);
            assertTrue(mods.containsAll(Set.of("artifacts", "oddaccessories", "relics", "morerelics", "aether")), "mods: " + mods);
        }
    }
}
