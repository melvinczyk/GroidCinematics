package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Buys a room's enemies from the theme's table with a threat budget (docs/proposals/MEMORY_DUNGEONS.md §3, docs/delve/FIGHTS.md): by role, so a fight has a
 * shape (a brute with skirmishers and a shooter), never the same mix twice within a few rooms, with a variant now and then, and elites with traits. A fight is
 * cut into waves by role: the quick ones first, shooters next, brutes last.
 */
final class Director {
    enum Variant { NONE, HOLLOW, BULWARK, VEILED, BOMBER, MENDER, ANCHOR, CALLER;
        /** A foe's knack: what it does, shown by its name and its particles (docs/delve/OVERHAUL.md section 4). */
        boolean knack() {
            return ordinal() >= BOMBER.ordinal();
        }
    }

    /** A fight's shape, named when it begins: the roles the budget leans to. MIXED: no lean. */
    enum Squad {
        MIXED(""), PHALANX("A phalanx: brutes in front, shooters behind."), SWARM("A swarm: many and cheap."), SNIPERS("Snipers: find them."), HUNTERS("Hunters: quick and from every side.");

        final String say;

        Squad(String say) {
            this.say = say;
        }

        int lean(Theme.Family f) {
            return switch (this) {
                case MIXED -> 1;
                case PHALANX -> f.role() == Theme.Role.BRUTE || f.role() == Theme.Role.RANGED ? 4 : 1;
                case SWARM -> f.cost() <= 4 ? 4 : 1;
                case SNIPERS -> f.role() == Theme.Role.RANGED ? 5 : 1;
                case HUNTERS -> f.role() == Theme.Role.SKIRMISHER || f.role() == Theme.Role.FLYER ? 4 : 1;
            };
        }
    }

    /** One enemy to spawn. {@code leader}: a hunt's marked foe. */
    record Spawn(ResourceLocation entity, Theme.Role role, Variant variant, List<Trait> traits, boolean elite, boolean guardian, boolean leader) {}

    private static final int REMEMBER = 4;
    private final Deque<String> recent = new ArrayDeque<>();
    /** The run's Pact (docs/delve/ROGUELIKE.md §4): traits added to every elite, a budget multiplier. */
    int bonusTraits;
    double budgetMult = 1;
    /** The run's orb: its tier and where it was found (docs/delve/RATING.md): the foes' Auto Leveling level. */
    com.groid.cinematics.memory.OrbTier orbTier;
    int foundBlocks;

    int pactLevel;

    int mobLevel(int depth) {
        return orbTier == null ? 0 : Rating.level(orbTier, foundBlocks, depth, pactLevel);
    }
    /** Guardians' extra trait at Pact 10, and the Dread's pressure: each hunter owed adds to the next fight's budget. */
    int guardianBonus;
    double dread;
    /** The shape of the fight last drawn. */
    Squad squad = Squad.MIXED;

    static double budget(int depth, boolean unquiet) {
        return (6 + depth * 1.6) * (unquiet ? 1.3 : 1.0);
    }

    /**
     * A purge's waves at {@code depth} (0-17): a normal room's (two or three waves when there are enough foes), an elite's (escorts, then the elite with the
     * rest) or a guardian's (escorts, then the guardian alone). {@code scale} raises the budget (an arena trial's later rounds).
     */
    List<List<Spawn>> purge(Theme t, int depth, boolean elite, boolean guardian, boolean unquiet, double scale, RandomSource r) {
        squad = squad(depth, r);
        double budget = budget(depth, unquiet) * scale * 1.15 * budgetMult * (1 + dread) * (squad == Squad.SWARM ? 1.2 : 1);                                  // waves overlap: a little more in all than one wave held
        List<Spawn> escorts = fresh(t, depth, elite || guardian ? budget * 0.55 : budget, r);
        List<List<Spawn>> out = new ArrayList<>();
        if (guardian) {
            out.addAll(split(escorts, escorts.size() >= 6 ? 2 : 1));
            out.add(new ArrayList<>(List.of(elite(t, depth, r, guardianTraits(depth) + bonusTraits + guardianBonus, true, false, true))));
        } else if (elite) {
            List<List<Spawn>> w = split(escorts, 2);
            while (w.size() < 2) w.add(new ArrayList<>());
            w.get(1).add(0, elite(t, depth, r, eliteTraits(depth) + bonusTraits, false, false, false));
            for (List<Spawn> l : w) if (!l.isEmpty()) out.add(l);
        } else {
            out.addAll(split(escorts, escorts.size() >= 9 ? 3 : escorts.size() >= 5 ? 2 : 1));
        }
        return out;
    }

    /** Pure enough: a fight's shape; from depth 4 about two in five lean, rising a little. */
    static Squad squad(int depth, RandomSource r) {
        if (depth < 4 || r.nextDouble() >= 0.35 + depth * 0.01) return Squad.MIXED;
        Squad[] s = {Squad.PHALANX, Squad.SWARM, Squad.SNIPERS, Squad.HUNTERS};
        return s[r.nextInt(s.length)];
    }

    /** A boss's escort for a phase: cheap foes worth {@code budget}. */
    List<Spawn> adds(Theme t, int depth, double budget, RandomSource r) {
        Squad was = squad;
        squad = Squad.MIXED;
        List<Spawn> l = buy(t, depth, budget, r);
        squad = was;
        return l;
    }

    /** A hunter for the Dread: an elite with its traits, come for you. */
    Spawn hunter(Theme t, int depth, RandomSource r) {
        return elite(t, depth, r, eliteTraits(depth) + bonusTraits, false, false, false);
    }

    /** A hunt's opening: the marked leader and its first escort. */
    List<Spawn> hunt(Theme t, int depth, boolean unquiet, RandomSource r) {
        List<Spawn> l = new ArrayList<>();
        l.add(elite(t, depth, r, eliteTraits(depth) + (depth >= 12 ? 1 : 0) + bonusTraits, false, true, false));
        l.addAll(fresh(t, depth, budget(depth, unquiet) * 0.45, r));
        return l;
    }

    /** Foes worth {@code budget}, in role order (quick ones first). */
    List<Spawn> escorts(Theme t, int depth, double budget, RandomSource r) {
        List<Spawn> l = buy(t, depth, budget, r);
        l.sort(Comparator.comparingInt(s -> order(s.role())));
        return l;
    }

    /** One foe from the table, no dearer than {@code maxCost} (a nest's brood, a summoner's call, a hunt's new escort). */
    @Nullable
    Spawn one(Theme t, int depth, int maxCost, RandomSource r) {
        List<Theme.Family> pool = new ArrayList<>();
        int total = 0;
        for (Theme.Family f : t.families())
            if (f.min() <= unlock(depth) && f.cost() <= maxCost && f.weight() > 0) {
                pool.add(f);
                total += f.weight();
            }
        if (pool.isEmpty()) {
            Theme.Family cheap = null;
            for (Theme.Family f : t.families()) if (cheap == null || f.cost() < cheap.cost()) cheap = f;
            return cheap == null ? null : new Spawn(cheap.entity(), cheap.role(), Variant.NONE, List.of(), false, false, false);
        }
        int x = r.nextInt(total), i = 0;
        while ((x -= pool.get(i).weight()) >= 0) i++;
        Theme.Family f = pool.get(i);
        return new Spawn(f.entity(), f.role(), variant(depth, f.role(), r), List.of(), false, false, false);
    }

    /** Escorts not drawn in the last few rooms. */
    private List<Spawn> fresh(Theme t, int depth, double budget, RandomSource r) {
        List<Spawn> escorts = null;
        String sig = "";
        for (int tries = 0; tries < 6; tries++) {
            escorts = escorts(t, depth, budget, r);
            sig = signature(escorts);
            if (!recent.contains(sig)) break;
        }
        recent.addLast(sig);
        while (recent.size() > REMEMBER) recent.removeFirst();
        return escorts;
    }

    /** {@code l} (in role order) cut into {@code n} waves. */
    static List<List<Spawn>> split(List<Spawn> l, int n) {
        List<List<Spawn>> out = new ArrayList<>();
        if (l.isEmpty()) return out;
        n = Math.max(1, Math.min(n, l.size()));
        int at = 0;
        for (int w = 0; w < n; w++) {
            int size = (l.size() - at) / (n - w);
            out.add(new ArrayList<>(l.subList(at, at + size)));
            at += size;
        }
        return out;
    }

    private static int order(Theme.Role role) {
        return switch (role) {
            case MELEE, SKIRMISHER, FLYER -> 0;
            case RANGED, SUPPORT -> 1;
            case BRUTE -> 2;
        };
    }

    static int eliteTraits(int depth) {
        return depth < 6 ? 1 : 2;
    }

    static int guardianTraits(int depth) {
        return depth < 12 ? 2 : 3;
    }

    private Spawn elite(Theme t, int depth, RandomSource r, int traits, boolean guardian, boolean leader, boolean alone) {
        ResourceLocation id = t.elites().get(r.nextInt(t.elites().size()));
        return new Spawn(id, Theme.Role.BRUTE, Variant.NONE, traits(traits, alone, r), true, guardian, leader);
    }

    /** {@code n} different traits; Warding is left out for a foe that fights alone (nothing stands near it to ward it). */
    static List<Trait> traits(int n, boolean alone, RandomSource r) {
        List<Trait> all = new ArrayList<>(List.of(Trait.values()));
        if (alone) all.remove(Trait.WARDING);
        List<Trait> picked = new ArrayList<>();
        for (int i = 0; i < n && !all.isEmpty(); i++) picked.add(all.remove(r.nextInt(all.size())));
        return picked;
    }

    private static int unlock(int depth) {
        return depth / 2 + (depth >= 12 ? 1 : 0);
    }

    private List<Spawn> buy(Theme t, int depth, double budget, RandomSource r) {
        List<Spawn> out = new ArrayList<>();
        Map<Theme.Role, Integer> count = new EnumMap<>(Theme.Role.class);
        double left = budget;
        boolean wantRanged = budget >= 8;
        for (int guard = 0; guard < 40 && left >= 1; guard++) {
            List<Theme.Family> pool = new ArrayList<>();
            List<Integer> w = new ArrayList<>();
            int total = 0;
            for (Theme.Family f : t.families()) {
                if (f.min() > unlock(depth) || f.cost() > left) continue;
                int c = count.getOrDefault(f.role(), 0), weight = f.weight();
                if (c >= 3) weight /= 4;
                else if (c >= 2) weight /= 2;
                if (wantRanged && count.getOrDefault(Theme.Role.RANGED, 0) == 0 && f.role() == Theme.Role.RANGED) weight *= 3;
                if (!out.isEmpty() && out.get(out.size() - 1).entity().equals(f.entity())) weight = Math.max(1, weight * 2 / 3);
                weight *= squad.lean(f);
                if (weight <= 0) continue;
                pool.add(f);
                w.add(weight);
                total += weight;
            }
            if (pool.isEmpty()) break;
            int x = r.nextInt(total), i = 0;
            while ((x -= w.get(i)) >= 0) i++;
            Theme.Family f = pool.get(i);
            left -= f.cost();
            count.merge(f.role(), 1, Integer::sum);
            out.add(new Spawn(f.entity(), f.role(), variant(depth, f.role(), r), List.of(), false, false, false));
        }
        return out;
    }

    /** A foe's variant: a plain body change, or from depth 3 a knack that suits its role. */
    static Variant variant(int depth, Theme.Role role, RandomSource r) {
        if (r.nextDouble() >= 0.2 + depth * 0.02) return Variant.NONE;
        if (depth >= 3 && r.nextDouble() < 0.5) {
            return switch (role) {
                case MELEE -> r.nextBoolean() ? Variant.BOMBER : Variant.CALLER;
                case SKIRMISHER -> Variant.BOMBER;
                case FLYER -> Variant.CALLER;
                case BRUTE -> Variant.ANCHOR;
                case RANGED, SUPPORT -> Variant.MENDER;
            };
        }
        Variant[] v = {Variant.HOLLOW, Variant.BULWARK, Variant.VEILED};
        return v[r.nextInt(v.length)];
    }

    private static String signature(List<Spawn> l) {
        List<String> ids = new ArrayList<>();
        for (Spawn s : l) ids.add(s.entity().getPath());
        java.util.Collections.sort(ids);
        return String.join(",", ids);
    }
}
