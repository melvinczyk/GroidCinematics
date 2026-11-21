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
 * Buys a room's enemies from the theme's table with a threat budget (docs/delve/ENGINE.md §3, docs/delve/FIGHTS.md): by role, so a fight has a
 * shape (a brute with skirmishers and a shooter), never the same mix twice within a few rooms, with a variant now and then, and elites with traits. A fight is
 * cut into waves by role: the quick ones first, shooters next, brutes last.
 */
final class Director {
    enum Variant { NONE, HOLLOW, BULWARK, VEILED, BOMBER, MENDER, ANCHOR, CALLER, CONJURER, HEXER;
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
    /** The run's orb: its tier and where it was found (docs/delve/ROGUELIKE.md): the foes' boost. */
    com.groid.cinematics.memory.OrbTier orbTier;
    int foundBlocks;
    /** The dungeon's power in the tree (Descents): 1.00 for a root. */
    double power = 1;

    int pactLevel;

    /** The orb's rating and the Pact as health and damage multipliers on every foe (docs/delve/ROGUELIKE.md). */
    Rating.Boost boost() {
        return Rating.boost(orbTier, foundBlocks, pactLevel).scaled(power);
    }
    /** Guardians' extra trait at Pact 10, and the Dread's pressure: each hunter owed adds to the next fight's budget. */
    int guardianBonus;
    double dread;
    /** The shape of the fight last drawn. */
    Squad squad = Squad.MIXED;
    /** The authored squad last drawn (docs/delve/ENCOUNTERS.md), or null; and the room it is for: SMALL, MEDIUM, LARGE or VERTICAL ({@link #sizeOf}). */
    @Nullable Encounters.Squad named;
    String room = "MEDIUM";
    /** The room's open floor: a great hall holds a great fight (docs/delve/BONDS.md section 2). */
    int cells = 0;

    /** A room's size class from its open floor: under 120 cells small, under 350 medium, else large; vertical when a third of it is up high. */
    static String sizeOf(int low, int high) {
        int cells = low + high;
        if (high * 3 >= cells && cells >= 120) return "VERTICAL";
        return cells < Plan.ROOMY ? "SMALL" : cells < Plan.ARENA ? "MEDIUM" : "LARGE";
    }

    /**
     * A fight's worth of foes at {@code depth} (2026-11-12: was 6 + 1.6 a depth, two or three foes a room; the owner asked for real fights; 2026-11-13: 19 + 2.3 a depth, raised again for more). A normal room
     * now buys six to nine of the cheap ones on the first floor, more and dearer deeper down; {@link #sizeMult} scales it to the room.
     */
    static double budget(int depth, boolean unquiet) {
        return (24 + depth * 2.8) * (unquiet ? 1.3 : 1.0);
    }

    /** Past a large room's floor the fight keeps growing: +1 per 600 open cells, up to three times a plain fight in all (it multiplies {@link #sizeMult}'s 1.45, so this is the extra). */
    static double hall(int cells) {
        return cells <= Plan.ARENA ? 1 : Math.min(3.0 / 1.45, 1 + (cells - Plan.ARENA) / 600.0 / 1.45);
    }

    /** More foes for more floor: a small room a little over half, a great hall nearly half again. */
    static double sizeMult(@Nullable String room) {
        return room == null ? 1 : switch (room) {
            case "SMALL" -> 0.6;
            case "LARGE" -> 1.45;
            case "VERTICAL" -> 1.3;
            default -> 1;
        };
    }

    /** One foe of {@code role} from the table (a set piece's shooters), or any when the set has none of that role. */
    @Nullable
    Spawn ofRole(Theme t, int depth, Theme.Role role, RandomSource r) {
        List<Theme.Family> pool = new ArrayList<>();
        for (Theme.Family f : t.families()) if (f.role() == role && f.min() <= unlock(depth) && f.weight() > 0) pool.add(f);
        if (pool.isEmpty()) return one(t, depth, 4, r);
        Theme.Family f = pool.get(r.nextInt(pool.size()));
        return new Spawn(f.entity(), f.role(), knack(f.role(), depth, r), List.of(), false, false, false);
    }

    /**
     * A purge's waves at {@code depth} (0-17): a normal room's (two or three waves when there are enough foes), an elite's (escorts, then the elite with the
     * rest) or a guardian's (escorts, then the guardian alone). {@code scale} raises the budget (an arena trial's later rounds).
     */
    List<List<Spawn>> purge(Theme t, int depth, boolean elite, boolean guardian, boolean unquiet, double scale, RandomSource r) {
        squad = squad(depth, r);
        double budget = budget(depth, unquiet) * scale * 1.15 * budgetMult * (1 + dread) * (squad == Squad.SWARM ? 1.2 : 1) * sizeMult(room) * hall(cells);                                  // waves overlap: a little more in all than one wave held
        named = null;
        List<Spawn> escorts = r.nextInt(10) < 6 ? authored(t, depth, elite || guardian ? budget * 0.55 : budget, elite, r) : null;
        if (escorts == null) escorts = fresh(t, depth, elite || guardian ? budget * 0.55 : budget, r);
        else squad = Squad.MIXED;
        List<Spawn> bonded = guardian ? List.of() : Bonds.pairs(t, depth, cells, r);                    // bonds (docs/delve/BONDS.md): pairs that fight as one machine, on top of the squad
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
            out.addAll(split(escorts, escorts.size() >= 13 ? 4 : escorts.size() >= 8 ? 3 : escorts.size() >= 4 ? 2 : 1));
        }
        if (!bonded.isEmpty()) {                                                                      // both of a pair spring in the same wave, the first: the fight's backbone
            if (out.isEmpty()) out.add(new ArrayList<>());
            out.get(0).addAll(bonded);
        }
        return out;
    }

    /**
     * A fight from the set's authored squads (docs/delve/ENCOUNTERS.md): one that suits the room (and an elite room, when {@code elite}) and whose roles the
     * set can fill at this depth, its slots filled from the table, cut to the budget. Null when none fits (the budget buy is used instead).
     */
    @Nullable
    List<Spawn> authored(Theme t, int depth, double budget, boolean elite, RandomSource r) {
        List<Encounters.Squad> fit = new ArrayList<>(), stale = new ArrayList<>();
        for (Encounters.Squad s : Encounters.roster(t.id()).squads()) {
            if (s.elite() != elite && s.elite()) continue;
            if (!s.rooms().isEmpty() && !s.rooms().contains(room)) continue;
            boolean ok = true;
            for (Encounters.Slot sl : s.slots()) if (sl.min() > 0 && pool(t, depth, sl.role()).isEmpty()) ok = false;   // an optional slot the set cannot fill is left empty
            if (ok) (recent.contains("squad:" + s.name()) ? stale : fit).add(s);
        }
        if (fit.isEmpty()) fit = stale;                                                            // all drawn lately: one of them again rather than none
        if (fit.isEmpty()) return null;
        Encounters.Squad s = fit.get(r.nextInt(fit.size()));
        List<Spawn> out = new ArrayList<>();
        double left = budget;
        for (int pass = 0; pass < 2; pass++)                                                       // the minimum of every slot first, then more while the budget lasts
            for (Encounters.Slot sl : s.slots()) {
                int want = pass == 0 ? sl.min() : sl.max() - sl.min();
                for (int i = 0; i < want; i++) {
                    List<Theme.Family> pool = pool(t, depth, sl.role());
                    if (pool.isEmpty()) break;
                    Theme.Family f = pool.get(r.nextInt(pool.size()));
                    if (pass > 0 && f.cost() > left) break;
                    left -= f.cost();
                    out.add(new Spawn(f.entity(), sl.role(), knack(sl.role(), depth, r), List.of(), false, false, false));
                }
            }
        if (out.isEmpty()) return null;
        out.sort(Comparator.comparingInt(x -> order(x.role())));
        named = s;
        recent.addLast("squad:" + s.name());
        while (recent.size() > REMEMBER) recent.removeFirst();
        return out;
    }

    /** The table's families that can play {@code role} at this depth: those listed under it, or for a knack role any that can be given the knack. */
    private static List<Theme.Family> pool(Theme t, int depth, Theme.Role role) {
        List<Theme.Family> out = new ArrayList<>();
        for (Theme.Family f : t.families()) if (f.min() <= unlock(depth) && f.role() == role) out.add(f);
        if (out.isEmpty() && (role == Theme.Role.SUPPORT || role == Theme.Role.DEFENDER || role == Theme.Role.SUMMONER || role == Theme.Role.DISRUPTOR))
            for (Theme.Family f : t.families()) if (f.min() <= unlock(depth) && f.cost() <= 5 && (f.role() == Theme.Role.MELEE || f.role() == Theme.Role.RANGED)) out.add(f);
        return out;
    }

    /** A knack role always carries its knack; the rest are drawn as before. */
    static Variant knack(Theme.Role role, int depth, RandomSource r) {
        return switch (role) {
            case SUPPORT -> Variant.MENDER;
            case DEFENDER -> Variant.ANCHOR;
            case SUMMONER -> Variant.CONJURER;
            case DISRUPTOR -> Variant.HEXER;
            default -> variant(depth, role, r);
        };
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
        return new Spawn(f.entity(), f.role(), knack(f.role(), depth, r), List.of(), false, false, false);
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
            case MELEE, SKIRMISHER, FLYER, DISRUPTOR -> 0;
            case RANGED, SUPPORT, DEFENDER, SUMMONER -> 1;
            case BRUTE -> 2;
        };
    }

    static int eliteTraits(int depth) {
        return depth < 6 ? 1 : 2;
    }

    static int guardianTraits(int depth) {
        return depth < 12 ? 2 : 3;
    }

    @Nullable private ResourceLocation lastElite;

    private Spawn elite(Theme t, int depth, RandomSource r, int traits, boolean guardian, boolean leader, boolean alone) {
        ResourceLocation id = t.elites().get(r.nextInt(t.elites().size()));
        if (id.equals(lastElite) && t.elites().size() > 1) id = t.elites().get((t.elites().indexOf(id) + 1 + r.nextInt(t.elites().size() - 1)) % t.elites().size());   // never the same elite twice running
        lastElite = id;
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
            out.add(new Spawn(f.entity(), f.role(), knack(f.role(), depth, r), List.of(), false, false, false));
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
                case DEFENDER -> Variant.ANCHOR;
                case SUMMONER -> Variant.CONJURER;
                case DISRUPTOR -> Variant.HEXER;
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
