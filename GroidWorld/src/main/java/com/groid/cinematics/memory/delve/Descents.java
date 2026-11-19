package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The dungeon tree and the Descents of one dungeon (docs/delve/PROGRESSION.md sections 4 and 7). Pure logic: the tree is read from {@code themes.json}
 * ({@code opens_from}, {@code power}, {@code descents}), and what a player has beaten lives in their {@link Remembrance.Record} counters, so nothing else persists:
 * <ul>
 *   <li>{@code cleared.<set>.<descent>}: clears of that Descent. The first clear of Descent 1 is the floor 3 keystone kill: it <b>attunes</b> the dungeon
 *       (you may choose it and its Descent) and opens its children and Descent 2. Each clear opens the next Descent.</li>
 *   <li>{@code keeper.<set>}: kills of Zaevorath; one <b>masters</b> the dungeon and opens Endless.</li>
 *   <li>{@code endless.<set>}: the deepest Endless floor reached.</li>
 * </ul>
 */
public final class Descents {
    /** Descents a dungeon can have, before Endless. */
    public static final int MAX = 3;
    /** The Portal puts this share of its weight on dungeons you have not beaten, while any exist. */
    public static final double PORTAL_UNBEATEN = 0.6;

    /** One Descent of a dungeon: its floors and the boss on each ({@code miniboss, lesser, final, harder, headliner, keeper}). */
    public record Descent(int floors, List<String> ladder) {}

    /** A dungeon in the tree: its parent (null for a root), the power that scales its foes, and its Descents (index 0 is Descent 1). */
    public record Node(String id, @Nullable String parent, double power, List<Descent> descents) {
        public int maxDescent() {
            return descents.size();
        }
    }

    private Descents() {}

    /** The floors of a Descent with no table of its own: 3, 4, 5. */
    public static int floors(int descent) {
        return 2 + Math.max(1, Math.min(MAX, descent));
    }

    /** The floors of {@code descent} of {@code n}, or the default when the dungeon has no such Descent listed. */
    public static int floors(@Nullable Node n, int descent) {
        if (n == null || descent < 1 || descent > n.descents().size()) return floors(descent);
        return n.descents().get(descent - 1).floors();
    }

    // ---- the tree ----

    /** The shipped tree (themes.json). */
    public static List<Node> tree() {
        return DelveData.tree();
    }

    /** The tree from a parsed {@code themes.json}: every set, whether or not its mods are loaded. */
    public static List<Node> tree(JsonObject root) {
        List<Node> out = new ArrayList<>();
        if (!root.has("themes")) return out;
        for (JsonElement e : root.getAsJsonArray("themes")) {
            JsonObject o = e.getAsJsonObject();
            List<Descent> ds = new ArrayList<>();
            if (o.has("descents")) for (JsonElement d : o.getAsJsonArray("descents")) {
                JsonObject x = d.getAsJsonObject();
                List<String> ladder = new ArrayList<>();
                if (x.has("ladder")) for (JsonElement l : x.getAsJsonArray("ladder")) ladder.add(l.getAsString());
                ds.add(new Descent(x.get("floors").getAsInt(), List.copyOf(ladder)));
            }
            if (ds.isEmpty()) ds.add(new Descent(floors(1), List.of()));
            out.add(new Node(o.get("id").getAsString(), o.has("opens_from") ? o.get("opens_from").getAsString() : null, o.has("power") ? o.get("power").getAsDouble() : 1,
                    List.copyOf(ds)));
        }
        return out;
    }

    @Nullable
    public static Node node(List<Node> tree, String id) {
        for (Node n : tree) if (n.id().equals(id)) return n;
        return null;
    }

    /** Sets that no keystone opens: open from the start. */
    public static List<Node> roots(List<Node> tree) {
        List<Node> out = new ArrayList<>();
        for (Node n : tree) if (n.parent() == null) out.add(n);
        return out;
    }

    /** The tree has no unknown parent and no loop (every set leads up to a root). */
    public static boolean sound(List<Node> tree) {
        for (Node n : tree) {
            Node at = n;
            int steps = 0;
            while (at.parent() != null) {
                at = node(tree, at.parent());
                if (at == null || ++steps > tree.size()) return false;
            }
        }
        return true;
    }

    // ---- what a player has beaten ----

    public static String clearedKey(String set, int descent) {
        return "cleared." + set + "." + descent;
    }

    public static String keeperKey(String set) {
        return "keeper." + set;
    }

    public static String endlessKey(String set) {
        return "endless." + set;
    }

    public static boolean cleared(Remembrance.Record r, String set, int descent) {
        return r.count(clearedKey(set, descent)) > 0;
    }

    /** The floor 3 boss of the dungeon was beaten: it may be chosen at its gate, and it opens Descent 2 and its children. */
    public static boolean attuned(Remembrance.Record r, String set) {
        return cleared(r, set, 1);
    }

    /** Zaevorath was killed: Endless is open. */
    public static boolean mastered(Remembrance.Record r, String set) {
        return r.count(keeperKey(set)) > 0;
    }

    public static boolean endlessOpen(Remembrance.Record r, String set) {
        return mastered(r, set);
    }

    /** A dungeon is open when it is a root or its parent is attuned. */
    public static boolean open(List<Node> tree, Remembrance.Record r, String set) {
        Node n = node(tree, set);
        return n != null && (n.parent() == null || attuned(r, n.parent()));
    }

    /** The highest Descent of {@code set} the player may enter: each clear opens the next, to the dungeon's own limit. 0 when the dungeon is not open. */
    public static int highest(List<Node> tree, Remembrance.Record r, String set) {
        Node n = node(tree, set);
        if (n == null || !open(tree, r, set)) return 0;
        int d = 1;
        while (d < n.maxDescent() && cleared(r, set, d)) d++;
        return d;
    }

    // ---- recording a run ----

    /** The last boss of this Descent is Zaevorath (its ladder ends in {@code keeper}); until he is built, the last boss of that Descent stands in for him. */
    public static boolean keeperRun(@Nullable Node n, int descent) {
        if (n == null || descent < 1 || descent > n.descents().size()) return false;
        List<String> l = n.descents().get(descent - 1).ladder();
        return !l.isEmpty() && "keeper".equals(l.get(l.size() - 1));
    }

    /** A kill of the floor 3 boss, a Descent's last boss, or Zaevorath: updates the counters. Returns what it unlocked, for the player's message. */
    public static List<String> record(List<Node> tree, Remembrance.Record r, String set, int descent, boolean cleared, boolean keeper) {
        List<String> news = new ArrayList<>();
        boolean wasAttuned = attuned(r, set), wasMastered = mastered(r, set);
        int before = highest(tree, r, set);
        if (cleared) r.add(clearedKey(set, descent), 1);
        if (keeper) r.add(keeperKey(set), 1);
        Node n = node(tree, set);
        if (!wasAttuned && attuned(r, set)) {
            news.add(n == null ? set : n.id() + " is attuned");
            for (Node c : tree) if (set.equals(c.parent())) news.add(c.id() + " opens");
        }
        if (highest(tree, r, set) > before) news.add("Descent " + highest(tree, r, set) + " opens");
        if (!wasMastered && mastered(r, set)) news.add("Endless opens");
        return news;
    }

    /** A run reached floor {@code floor} (1-based) of Endless in {@code set}: keeps the best. */
    public static void endless(Remembrance.Record r, String set, int floor) {
        int best = r.count(endlessKey(set));
        if (floor > best) r.add(endlessKey(set), floor - best);
    }

    /** Dev: opens {@code set} (attunes every parent above it) and its Descents up to {@code descent}, marking each earlier one cleared. */
    public static void unlock(List<Node> tree, Remembrance.Record r, String set, int descent) {
        Node n = node(tree, set);
        if (n == null) return;
        if (n.parent() != null) unlock(tree, r, n.parent(), 2);                                  // a parent is attuned (its Descent 1 cleared) for the child to open
        for (int d = 1; d < descent && d < n.maxDescent(); d++) if (!cleared(r, set, d)) r.add(clearedKey(set, d), 1);
    }

    // ---- the Portal ----

    /**
     * The Portal's pick (decided 2026-11-19): {@code owned} are the dungeons the player may enter (open, and built here). {@link #PORTAL_UNBEATEN} of the weight
     * goes on those not yet beaten (split evenly) while any exist, the rest on those beaten, completed ones included; with only one kind, all of it goes there.
     */
    @Nullable
    public static String portalPick(List<String> owned, Remembrance.Record r, RandomSource rnd) {
        if (owned.isEmpty()) return null;
        List<String> fresh = new ArrayList<>(), beaten = new ArrayList<>();
        for (String s : owned) (attuned(r, s) ? beaten : fresh).add(s);
        List<String> from = fresh.isEmpty() ? beaten : beaten.isEmpty() ? fresh : rnd.nextDouble() < PORTAL_UNBEATEN ? fresh : beaten;
        return from.get(rnd.nextInt(from.size()));
    }
}
