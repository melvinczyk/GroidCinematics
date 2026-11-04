package com.groid.cinematics.memory.delve;

import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * What the rooms of a floor are for, and the routes offered when it is cleared (docs/proposals/MEMORY_DUNGEONS.md §13). A floor has its entrance and guardian,
 * one shrine and one rest (in rooms that allow them, dead ends first), sometimes an altar and a treasure room, an elite away from the entrance from the second
 * floor on, now and then an ambush, and fights in the rest. Pure logic: tested without a world.
 */
public final class Plan {
    public static final int FLOORS = 3;

    /** A way down after a floor: its name, the mutator every fight on the next floor carries, rooms added, and whether it pays more. */
    public record Route(String name, @Nullable Mutator mutator, int extra, boolean rich) {
        public String text() {
            StringBuilder s = new StringBuilder(name);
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
     * Parts for a floor's rooms. Index 0 is the entrance, 1 the guardian room (the last floor's boss); for the others {@code allowed} lists what the room may
     * be, {@code dead} whether it has one doorway, {@code dist} its rooms from the entrance.
     */
    public static List<Part> assign(int floor, List<List<RoomKind>> allowed, boolean[] dead, int[] dist, Route route, RandomSource r) {
        return assign(floor, allowed, dead, dist, route, Mods.NONE, r);
    }

    /** How an orb's facet bends a floor (docs/delve/OVERHAUL.md section 6). */
    public record Mods(int extraElites, boolean shopEvery, boolean extraRest, boolean noShrine, boolean relicLikely, boolean plainBoons, int nemesis) {
        public static final Mods NONE = new Mods(0, false, false, false, false, false);

        /** {@code nemesis}: 0 no optional boss, 1 one now and then (the default), 2 one for sure. */
        public Mods(int extraElites, boolean shopEvery, boolean extraRest, boolean noShrine, boolean relicLikely, boolean plainBoons) {
            this(extraElites, shopEvery, extraRest, noShrine, relicLikely, plainBoons, 1);
        }
    }

    /** As above, bent by {@code mods}. */
    public static List<Part> assign(int floor, List<List<RoomKind>> allowed, boolean[] dead, int[] dist, Route route, Mods mods, RandomSource r) {
        int n = allowed.size();
        RoomKind[] kind = new RoomKind[n];
        kind[0] = RoomKind.START;
        kind[1] = floor == FLOORS - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN;
        for (int i = 2; i < n; i++) if (allowed.get(i).equals(List.of(RoomKind.PASSAGE))) kind[i] = RoomKind.PASSAGE;
        // the optional boss first (docs/delve/ENCOUNTERS.md): only ever in a dead end, so nothing lies behind it and it can always be left alone
        if (floor > 0 && (mods.nemesis() >= 2 || mods.nemesis() == 1 && r.nextInt(3) == 0) && freeFights(kind, allowed) > 3) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                if (kind[i] != null || !dead[i] || dist[i] < 2) continue;
                List<RoomKind> a = allowed.get(i);
                int s = a.contains(RoomKind.NEMESIS) ? 200 : a.contains(RoomKind.MINIBOSS) ? 100 : -1;
                if (s < 0) continue;
                s += dist[i] * 3 + r.nextInt(5);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = RoomKind.NEMESIS;
        }
        // the always-rooms first, then the rest in a fresh order each floor: when rooms run short, what goes is different every time
        List<RoomKind> quiet = new ArrayList<>();
        if (!mods.noShrine()) quiet.add(RoomKind.BOON);
        quiet.add(RoomKind.REST);
        if (mods.extraRest()) quiet.add(RoomKind.REST);
        if (mods.shopEvery()) {
            quiet.add(RoomKind.SHOP);
        }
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
                if (kind[i] != null || !(allowed.get(i).contains(q) || anyQuiet(q) && (allowed.get(i).contains(RoomKind.TREASURE) || allowed.get(i).contains(RoomKind.REST) || allowed.get(i).contains(RoomKind.BOON))) || freeFights(kind, allowed) <= 3) continue;
                int s = (dead[i] ? 100 : 0) + dist[i] * 3 + r.nextInt(5);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = q;
        }
        // a miniboss in one of the set's arenas: now and then on the first floor, every floor after
        if ((floor > 0 || r.nextBoolean()) && freeFights(kind, allowed) > 3) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                if (kind[i] != null || !allowed.get(i).contains(RoomKind.MINIBOSS) || dist[i] < 2) continue;
                int s = dist[i] * 4 + r.nextInt(6);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = RoomKind.MINIBOSS;
        }
        int elites = (floor == 0 ? 0 : floor == FLOORS - 1 ? 2 : 1) + mods.extraElites();
        for (int e = 0; e < elites; e++) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                if (kind[i] != null || !allowed.get(i).contains(RoomKind.ELITE) || dist[i] < 2) continue;
                int s = dist[i] * 4 + r.nextInt(6);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = RoomKind.ELITE;
        }
        for (int i = 2; i < n; i++) {
            if (kind[i] != null) continue;
            kind[i] = allowed.get(i).contains(RoomKind.AMBUSH) && r.nextInt(4) == 0 && dist[i] >= 2 ? RoomKind.AMBUSH
                    : allowed.get(i).contains(RoomKind.COMBAT) || allowed.get(i).isEmpty() ? RoomKind.COMBAT
                    : allowed.get(i).get(0) == RoomKind.NEMESIS ? RoomKind.ELITE : allowed.get(i).get(0);
        }
        List<Part> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Reward w = reward(kind[i], r);
            if (mods.plainBoons() && w == Reward.BOON_RARE) w = Reward.BOON;
            out.add(new Part(kind[i], w, mutator(kind[i], floor, route, r)));
        }
        return out;
    }

    /** Kinds that need no room of their own: any quiet room's shape will do. */
    private static boolean anyQuiet(RoomKind q) {
        return q == RoomKind.SHOP || q == RoomKind.EVENT || q == RoomKind.RELIQUARY;
    }

    private static int freeFights(RoomKind[] kind, List<List<RoomKind>> allowed) {
        int free = 0;
        for (int i = 2; i < kind.length; i++) if (kind[i] == null && (allowed.get(i).contains(RoomKind.COMBAT) || allowed.get(i).isEmpty())) free++;
        return free;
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
                yield x < 22 ? Goal.NEST : x < 36 ? Goal.HUNT : x < 48 ? Goal.HOLD : x < 60 ? Goal.RITUAL : x < 70 ? Goal.WARD : Goal.PURGE;
            }
            case ELITE -> cells >= ROOMY && r.nextBoolean() ? Goal.HUNT : Goal.PURGE;
            case MINIBOSS, NEMESIS -> Goal.BOSS;
            default -> Goal.PURGE;
        };
    }

    /** The ways down offered after {@code floor} is cleared: always a plain one, then a perilous and sometimes a long one. */
    public static List<Route> routes(int floor, RandomSource r) {
        return routes(floor, false, r);
    }

    /** {@code longWay}: the Cartographer unlock, the long way round is always offered. */
    public static List<Route> routes(int floor, boolean longWay, RandomSource r) {
        List<Route> out = new ArrayList<>();
        out.add(new Route("The stair", null, 0, false));
        Mutator m = Mutator.values()[r.nextInt(Mutator.values().length)];
        out.add(new Route("The perilous way", m, 0, true));
        if (r.nextInt(2) == 0 || floor == 0 || longWay) out.add(new Route("The long way round", null, 3, false));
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
                yield x < 8 ? Reward.BOON : x < 13 ? Reward.FRAGMENTS : x < 16 ? Reward.HEAL : x < 18 ? Reward.VITALITY : Reward.RELIC;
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
