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
        int n = allowed.size();
        RoomKind[] kind = new RoomKind[n];
        kind[0] = RoomKind.START;
        kind[1] = floor == FLOORS - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN;
        for (int i = 2; i < n; i++) if (allowed.get(i).equals(List.of(RoomKind.PASSAGE))) kind[i] = RoomKind.PASSAGE;
        List<RoomKind> quiet = new ArrayList<>(List.of(RoomKind.BOON, RoomKind.REST));
        if (r.nextInt(2) == 0) quiet.add(RoomKind.CURSE);
        if (route.rich() || r.nextInt(3) == 0) quiet.add(RoomKind.TREASURE);
        if (floor > 0 || r.nextInt(2) == 0) quiet.add(RoomKind.SHOP);
        if (r.nextInt(4) != 0) quiet.add(RoomKind.EVENT);                                      // an event room most floors: any quiet room's shape will do                          // a merchant from the second floor on, and often on the first
        for (RoomKind q : quiet) {
            int best = -1, score = -1;
            for (int i = 2; i < n; i++) {
                if (kind[i] != null || !(allowed.get(i).contains(q) || (q == RoomKind.SHOP || q == RoomKind.EVENT) && (allowed.get(i).contains(RoomKind.TREASURE) || allowed.get(i).contains(RoomKind.REST) || allowed.get(i).contains(RoomKind.BOON))) || freeFights(kind, allowed) <= 3) continue;
                int s = (dead[i] ? 100 : 0) + dist[i] * 3 + r.nextInt(5);
                if (s > score) {
                    score = s;
                    best = i;
                }
            }
            if (best >= 0) kind[best] = q;
        }
        int elites = floor == 0 ? 0 : floor == FLOORS - 1 ? 2 : 1;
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
                    : allowed.get(i).contains(RoomKind.COMBAT) || allowed.get(i).isEmpty() ? RoomKind.COMBAT : allowed.get(i).get(0);
        }
        List<Part> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new Part(kind[i], reward(kind[i], r), mutator(kind[i], floor, route, r)));
        return out;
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
                yield x < 45 ? Goal.NEST : x < 65 ? Goal.HUNT : Goal.PURGE;
            }
            case ELITE -> cells >= ROOMY && r.nextBoolean() ? Goal.HUNT : Goal.PURGE;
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
            case ELITE, GUARDIAN -> Reward.BOON_RARE;
            case AMBUSH -> r.nextBoolean() ? Reward.BOON_RARE : Reward.FRAGMENTS;
            case COMBAT -> {
                int x = r.nextInt(10);
                yield x < 4 ? Reward.BOON : x < 7 ? Reward.FRAGMENTS : x < 9 ? Reward.HEAL : Reward.VITALITY;
            }
            default -> Reward.NONE;
        };
    }

    @Nullable
    private static Mutator mutator(RoomKind k, int floor, Route route, RandomSource r) {
        if (!k.fights || k == RoomKind.BOSS) return null;
        if (route.mutator() != null) return route.mutator();
        if (floor == 0) return null;
        double chance = k == RoomKind.ELITE ? 0.4 : k == RoomKind.AMBUSH ? 0.35 : 0.2;
        return r.nextDouble() < chance ? Mutator.values()[r.nextInt(Mutator.values().length)] : null;
    }
}
