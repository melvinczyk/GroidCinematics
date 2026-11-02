package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Buys a room's enemies from the theme's table with a threat budget (docs/proposals/MEMORY_DUNGEONS.md §3): by role, so a fight has a shape (a brute with
 * skirmishers and a shooter), never the same mix twice within a few rooms, with a variant and now and then an affix on the pieces.
 */
final class Director {
    enum Variant { NONE, HOLLOW, BULWARK, VEILED }

    enum Affix { SWIFT, TOUGH, BRUTAL, GLOWING }

    /** One enemy to spawn. */
    record Spawn(ResourceLocation entity, Theme.Role role, Variant variant, List<Affix> affixes, boolean elite, boolean guardian) {}

    private static final int REMEMBER = 4;
    private final Deque<String> recent = new ArrayDeque<>();

    /** The waves of a fight at {@code depth} (0-17): a normal room, an elite's (one elite and escorts) or a guardian's (escorts, then the guardian). */
    List<List<Spawn>> waves(Theme t, int depth, boolean elite, boolean guardian, boolean unquiet, RandomSource r) {
        double budget = (6 + depth * 1.6) * (unquiet ? 1.3 : 1.0);
        List<List<Spawn>> out = new ArrayList<>();
        List<Spawn> escorts = null;
        String sig = "";
        for (int tries = 0; tries < 6; tries++) {
            escorts = buy(t, depth, elite || guardian ? budget * 0.5 : budget, r);
            sig = signature(escorts);
            if (!recent.contains(sig)) break;
        }
        recent.addLast(sig);
        while (recent.size() > REMEMBER) recent.removeFirst();
        if (elite) {
            out.add(withElite(t, escorts, depth, r, 2, false));
        } else if (guardian) {
            out.add(escorts);
            List<Spawn> g = new ArrayList<>();
            g.add(elite(t, depth, r, 3, true));
            out.add(g);
        } else if (escorts.size() >= 8) {
            int half = escorts.size() / 2;
            out.add(new ArrayList<>(escorts.subList(0, half)));
            out.add(new ArrayList<>(escorts.subList(half, escorts.size())));
        } else {
            out.add(escorts);
        }
        return out;
    }

    private List<Spawn> withElite(Theme t, List<Spawn> escorts, int depth, RandomSource r, int affixes, boolean guardian) {
        List<Spawn> l = new ArrayList<>();
        l.add(elite(t, depth, r, affixes, guardian));
        l.addAll(escorts);
        return l;
    }

    private Spawn elite(Theme t, int depth, RandomSource r, int affixes, boolean guardian) {
        ResourceLocation id = t.elites().get(r.nextInt(t.elites().size()));
        List<Affix> all = new ArrayList<>(List.of(Affix.values()));
        List<Affix> picked = new ArrayList<>();
        for (int i = 0; i < affixes && !all.isEmpty(); i++) picked.add(all.remove(r.nextInt(all.size())));
        return new Spawn(id, Theme.Role.BRUTE, Variant.NONE, picked, true, guardian);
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
                if (f.min() > depth / 2 + (depth >= 12 ? 1 : 0) || f.cost() > left) continue;
                int c = count.getOrDefault(f.role(), 0), weight = f.weight();
                if (c >= 3) weight /= 4;
                else if (c >= 2) weight /= 2;
                if (wantRanged && count.getOrDefault(Theme.Role.RANGED, 0) == 0 && f.role() == Theme.Role.RANGED) weight *= 3;
                if (!out.isEmpty() && out.get(out.size() - 1).entity().equals(f.entity())) weight = Math.max(1, weight * 2 / 3);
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
            out.add(new Spawn(f.entity(), f.role(), variant(depth, r), List.of(), false, false));
        }
        return out;
    }

    private static Variant variant(int depth, RandomSource r) {
        if (r.nextDouble() >= 0.2 + depth * 0.02) return Variant.NONE;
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
