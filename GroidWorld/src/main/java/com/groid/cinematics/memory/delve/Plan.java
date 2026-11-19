package com.groid.cinematics.memory.delve;

import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * What the rooms of a floor are for, and the routes offered when it is cleared (docs/delve/FLOW.md). A floor has its entrance and end room, fights spaced along the way
 * on with quiet stops between them, one shrine and one rest (side rooms first), sometimes an altar and a treasure room, an elite and a miniboss from the second floor on,
 * and rooms left empty to walk through. Pure logic: tested without a world.
 */
public final class Plan {
    /** Floors in a run of Descent {@code descent} (docs/delve/PROGRESSION.md section 4.1): 3, 4 or 5. Every reader takes the run's floor count, never a constant. */
    public static int floors(int descent) {
        return Descents.floors(descent);
    }

    /** A way down after a floor: its name, the mutator every fight on the next floor carries, rooms added, and whether it pays more. */
    public record Route(String name, @Nullable Mutator mutator, int extra, boolean rich, boolean deep) {
        public Route(String name, @Nullable Mutator mutator, int extra, boolean rich) {
            this(name, mutator, extra, rich, false);
        }

        public String text() {
            StringBuilder s = new StringBuilder(name);
            if (deep) s.append("\nHarder foes, one more elite\nThe bank keeps ").append(Math.round(Bank.DEEP_SHARE * 100)).append("%");
            if (mutator != null) s.append("\n").append(mutator.label).append(": ").append(mutator.desc);
            if (extra > 0) s.append("\n+").append(extra).append(" rooms");
            if (rich) s.append("\nRicher: a treasure room, double Fragments");
            return s.toString();
        }
    }

    /** One room's part: what it is, what clearing it pays, how it is bent. */
    public record Part(RoomKind kind, Reward reward, @Nullable Mutator mutator) {}

    public static final Route FIRST = new Route("The way in", null, 0, false);

    private Plan() {}

    /**
     * Parts for a floor's rooms. Index 0 is the entrance, 1 the guardian room (the last of the run's {@code floors} floors has its boss); for the others {@code allowed} lists what the room may
     * be, {@code dead} whether it has one doorway, {@code dist} its rooms from the entrance.
     */
    public static List<Part> assign(int floor, int floors, List<List<RoomKind>> allowed, boolean[] dead, int[] dist, Route route, RandomSource r) {
        return assign(floor, floors, allowed, dead, dist, route, Mods.NONE, r);
    }

    /** How an orb's facet bends a floor (docs/delve/OVERHAUL.md section 6). */
    public record Mods(int extraElites, boolean shopEvery, boolean extraRest, boolean noShrine, boolean relicLikely, boolean plainBoons, int nemesis) {
        public static final Mods NONE = new Mods(0, false, false, false, false, false);

        /** {@code nemesis}: 0 no optional boss, 1 one now and then (the default), 2 one for sure. */
        public Mods(int extraElites, boolean shopEvery, boolean extraRest, boolean noShrine, boolean relicLikely, boolean plainBoons) {
            this(extraElites, shopEvery, extraRest, noShrine, relicLikely, plainBoons, 1);
        }
    }

    /** As below, with no spine known: the rooms that are not dead ends, nearest the entrance first. */
    public static List<Part> assign(int floor, int floors, List<List<RoomKind>> allowed, boolean[] dead, int[] dist, Route route, Mods mods, RandomSource r) {
        int[] spine = new int[allowed.size()];
        for (int i = 0; i < spine.length; i++) spine[i] = i >= 2 && !dead[i] ? dist[i] : -1;
        return assign(floor, floors, allowed, dead, dist, spine, route, mods, r);
    }

    /** Of the stops on the way on, about this share is fought: the rest are for walking through (docs/delve/FLOW.md). */
    private static final double SPINE_FIGHTS = 0.45, BRANCH_FIGHTS = 0.45;

    /**
     * What each room is for, paced (docs/delve/FLOW.md). {@code spine}: each room's place along the way on, -1 on a branch. Two fights never stand back to back on the way
     * on; the first stop past the entrance and the last before the end room are quiet; what must be there (shrine, rest) goes to side rooms first; an optional boss only
     * in a dead end; a miniboss on the way on past its middle, and only in a room that was measured to hold one. What is left is left empty, to walk through.
     */
    public static List<Part> assign(int floor, int floors, List<List<RoomKind>> allowed, boolean[] dead, int[] dist, int[] spine, Route route, Mods mods, RandomSource r) {
        int n = allowed.size();
        RoomKind[] kind = new RoomKind[n];
        kind[0] = RoomKind.START;
        kind[1] = floor == floors - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN;
        for (int i = 2; i < n; i++) if (allowed.get(i).equals(List.of(RoomKind.PASSAGE))) kind[i] = RoomKind.PASSAGE;
        List<Integer> way = new ArrayList<>(), side = new ArrayList<>();
        for (int i = 2; i < n; i++) if (kind[i] == null) (spine[i] >= 0 ? way : side).add(i);
        way.sort(java.util.Comparator.comparingInt(i -> spine[i]));
        // the optional boss first (docs/delve/ENCOUNTERS.md): only ever in a dead end, so nothing lies behind it and it can always be left alone
        if (floor > 0 && (mods.nemesis() >= 2 || mods.nemesis() == 1 && r.nextInt(3) == 0)) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                if (kind[i] != null || !dead[i] || dist[i] < 2 || !allowed.get(i).contains(RoomKind.NEMESIS)) continue;
                int s = dist[i] * 3 + r.nextInt(5);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = RoomKind.NEMESIS;
        }
        // a miniboss in one of the set's arenas: now and then on the first floor, every floor after; the furthest one on the way on
        if (floor > 0 || r.nextInt(3) != 0)
            for (int k = way.size() - 1; k >= way.size() / 2; k--) {
                int i = way.get(k);
                if (kind[i] == null && allowed.get(i).contains(RoomKind.MINIBOSS)) {
                    kind[i] = RoomKind.MINIBOSS;
                    break;
                }
            }
        // the fights on the way on, spaced: never two running, none in the first stop, none in the last
        int target = Math.max(way.size() >= 3 ? 2 : way.size() >= 2 ? 1 : 0, (int) Math.round(way.size() * SPINE_FIGHTS)) + mods.extraElites();
        List<Integer> fights = new ArrayList<>();
        boolean lastFought = true;                                                                  // the entrance counts: the first stop is a breath
        for (int k = 0; k < way.size(); k++) {
            int i = way.get(k);
            if (kind[i] != null && kind[i].fights) {
                lastFought = true;
                continue;
            }
            boolean nextIsBig = k + 1 < way.size() && kind[way.get(k + 1)] == RoomKind.MINIBOSS;
            if (!lastFought && !nextIsBig && kind[i] == null && k < way.size() - 1 && fights.size() < target && fightable(allowed.get(i)) && r.nextInt(5) != 0) {
                fights.add(i);
                lastFought = true;
            } else {
                lastFought = false;
            }
        }
        for (int i : side) {                                                                        // some detours are worth the fight: what they pay is theirs
            if (kind[i] != null || !fightable(allowed.get(i)) || r.nextDouble() >= BRANCH_FIGHTS) continue;
            fights.add(i);
        }
        boolean anyBig = false;
        for (int i = 2; i < n; i++) anyBig |= kind[i] == RoomKind.MINIBOSS;
        if (fights.isEmpty() && !anyBig)                                                            // a short floor still has its fight
            for (int i : way.isEmpty() ? side : way)
                if (kind[i] == null && fightable(allowed.get(i))) {
                    fights.add(i);
                    break;
                }
        for (int i : fights) kind[i] = allowed.get(i).contains(RoomKind.AMBUSH) && r.nextInt(4) == 0 && dist[i] >= 2 ? RoomKind.AMBUSH : RoomKind.COMBAT;
        // elites: the furthest fights, from the second floor on
        int elites = (floor == 0 ? 0 : floor == floors - 1 ? 2 : 1) + mods.extraElites();
        for (int e = 0; e < elites; e++) {
            int best = -1, score = -1;
            for (int i : fights) {
                if (kind[i] != RoomKind.COMBAT || !allowed.get(i).contains(RoomKind.ELITE) || dist[i] < 2) continue;
                int s = dist[i] * 4 + r.nextInt(6);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = RoomKind.ELITE;
        }
        // the always-rooms, then the rest in a fresh order each floor: when rooms run short, what goes is different every time
        List<RoomKind> quiet = new ArrayList<>();
        if (!mods.noShrine()) quiet.add(RoomKind.BOON);
        quiet.add(RoomKind.REST);
        quiet.add(RoomKind.SMITH);                                                                  // a blacksmith on every floor (docs/delve/ROGUELIKE.md)
        if (mods.extraRest()) quiet.add(RoomKind.REST);
        if (mods.shopEvery()) quiet.add(RoomKind.SHOP);
        List<RoomKind> maybe = new ArrayList<>();
        if (r.nextInt(2) == 0) maybe.add(RoomKind.CURSE);
        if (route.rich() || r.nextInt(3) == 0) maybe.add(RoomKind.TREASURE);
        if (!mods.shopEvery() && (floor > 0 || r.nextInt(2) == 0)) maybe.add(RoomKind.SHOP);    // a merchant from the second floor on, and often on the first
        if (r.nextInt(4) != 0) maybe.add(RoomKind.EVENT);                                      // an event room most floors
        if (mods.relicLikely() || r.nextInt(10) < 3) maybe.add(RoomKind.RELIQUARY);
        for (int i = maybe.size() - 1; i > 0; i--) java.util.Collections.swap(maybe, i, r.nextInt(i + 1));
        quiet.addAll(maybe);
        for (RoomKind q : quiet) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                List<RoomKind> a = allowed.get(i);
                if (kind[i] != null || !(a.contains(q) || anyQuiet(q) && (a.contains(RoomKind.TREASURE) || a.contains(RoomKind.REST) || a.contains(RoomKind.BOON) || a.contains(RoomKind.EXPLORE)))) continue;
                int s = (spine[i] < 0 ? 200 : 0) + (dead[i] ? 100 : 0) + dist[i] * 3 + r.nextInt(5);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = q;
        }
        for (int i = 2; i < n; i++) if (kind[i] == null) kind[i] = allowed.get(i).contains(RoomKind.HALL) ? RoomKind.HALL : RoomKind.EXPLORE;
        List<Part> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Reward w = reward(kind[i], r);
            if (mods.plainBoons() && w == Reward.BOON_RARE) w = Reward.BOON;
            out.add(new Part(kind[i], w, mutator(kind[i], floor, route, r)));
        }
        return out;
    }

    private static boolean fightable(List<RoomKind> a) {
        return a.contains(RoomKind.COMBAT) || a.isEmpty();
    }

    /** Kinds that need no room of their own: any quiet room's shape will do. */
    private static boolean anyQuiet(RoomKind q) {
        return q == RoomKind.SHOP || q == RoomKind.EVENT || q == RoomKind.RELIQUARY;
    }

    /** Open floor (cells a foe can stand on) a room needs for nests or a hunt, and for an arena trial. */
    public static final int ROOMY = 120, ARENA = 350;

    /**
     * What a fight room asks of the player (docs/delve/FIGHTS.md), by its part and its open floor ({@code cells}); {@code trial}: the floor already has its
     * arena trial (one a floor). Ambushes and guardians are purges; an elite room is a hunt half the time.
     */
    public static Goal goal(RoomKind k, int cells, boolean trial, RandomSource r) {
        return switch (k) {
            case COMBAT -> {
                int x = r.nextInt(100);
                if (cells >= ARENA && !trial && x < 18) yield Goal.TRIAL;
                if (cells < ROOMY) yield Goal.PURGE;
                yield x < 20 ? Goal.NEST : x < 33 ? Goal.HUNT : x < 44 ? Goal.HOLD : x < 54 ? Goal.RITUAL : x < 62 ? Goal.SURGE : x < 70 ? Goal.WARD : Goal.PURGE;
            }
            case ELITE -> cells >= ROOMY && r.nextBoolean() ? Goal.HUNT : Goal.PURGE;
            case MINIBOSS, NEMESIS -> Goal.BOSS;
            default -> Goal.PURGE;
        };
    }

    /** The ways down offered after {@code floor} is cleared: always a plain one, then a perilous and sometimes a long one. */
    public static List<Route> routes(int floor, int floors, RandomSource r) {
        return routes(floor, floors, false, r);
    }

    /** {@code longWay}: the Cartographer unlock, the long way round is always offered. */
    public static List<Route> routes(int floor, int floors, boolean longWay, RandomSource r) {
        List<Route> out = new ArrayList<>();
        out.add(new Route("The stair", null, 0, false));
        Mutator m = Mutator.values()[r.nextInt(Mutator.values().length)];
        out.add(new Route("The perilous way", m, 0, true));
        if (r.nextInt(2) == 0 || floor == 0 || longWay) out.add(new Route("The long way round", null, 3, false));
        if (floor < floors - 1) out.add(new Route("The deep stair", null, 0, false, true));   // depth by choice (docs/delve/GRAND_ROOMS.md §7): risk that pays into the bank
        return out;
    }

    private static Reward reward(RoomKind k, RandomSource r) {
        return switch (k) {
            case ELITE -> r.nextInt(4) == 0 ? Reward.RELIC : Reward.BOON_RARE;
            case GUARDIAN -> Reward.BOON_RARE;
            case MINIBOSS -> r.nextInt(3) == 0 ? Reward.RELIC : Reward.BOON_RARE;
            case NEMESIS -> Reward.RELIC;
            case AMBUSH -> r.nextBoolean() ? Reward.BOON_RARE : Reward.FRAGMENTS;
            case COMBAT -> {
                int x = r.nextInt(20);
                yield x < 7 ? Reward.BOON : x < 11 ? Reward.FRAGMENTS : x < 14 ? Reward.HEAL : x < 16 ? Reward.VITALITY : x < 17 ? Reward.RELIC : Reward.GEAR;
            }
            default -> Reward.NONE;
        };
    }

    @Nullable
    private static Mutator mutator(RoomKind k, int floor, Route route, RandomSource r) {
        if (!k.fights || k == RoomKind.BOSS || k == RoomKind.NEMESIS || k == RoomKind.MINIBOSS) return null;
        if (route.mutator() != null) return route.mutator();
        if (floor == 0) return null;
        double chance = k == RoomKind.ELITE ? 0.4 : k == RoomKind.AMBUSH ? 0.35 : 0.2;
        return r.nextDouble() < chance ? Mutator.values()[r.nextInt(Mutator.values().length)] : null;
    }
}
