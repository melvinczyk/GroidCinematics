package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Class talents (docs/delve/UPGRADES.md, data/groidcinematics/memory/delve/talents.json, built by tools/gen_talents.py). Every base class has three paths of four talents; a path is a chain.
 * A class earns XP from every run it plays (won or lost), XP becomes a rank (1-10), and each rank is a talent point. Talents cost 1-4 points, so ten points buy one whole path or a spread of the
 * cheap ones. A talent is owned as {@code tal_<id>} in the player's {@link Remembrance.Record}; a variant uses its base class's tree. Respeccing is free (before the first room).
 */
public final class Talents {
    /** One talent; {@code boon} carries its effects for {@link Build}. */
    public record Talent(String id, String cls, String name, String desc, int tier, int cost, String path, String needs, String icon, Boon boon) {
        public String key() {
            return "tal_" + id;
        }
    }

    public static final String XP = "cxp.";
    private static List<Talent> all;
    private static int[] ranks = {};

    private Talents() {}

    public static synchronized List<Talent> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Talents.class.getResourceAsStream("/data/groidcinematics/memory/delve/talents.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                var rk = root.getAsJsonArray("ranks");
                ranks = new int[rk.size()];
                for (int i = 0; i < ranks.length; i++) ranks[i] = rk.get(i).getAsInt();
                for (JsonElement e : root.getAsJsonArray("talents")) {
                    JsonObject o = e.getAsJsonObject();
                    JsonObject b = new JsonObject();
                    b.addProperty("id", "tal_" + o.get("id").getAsString());
                    b.addProperty("name", o.get("name").getAsString());
                    b.addProperty("family", "Class");
                    b.addProperty("desc", o.get("desc").getAsString());
                    b.add("fx", o.get("fx"));
                    all.add(new Talent(o.get("id").getAsString(), o.get("class").getAsString(), o.get("name").getAsString(), o.get("desc").getAsString(), o.get("tier").getAsInt(),
                            o.get("cost").getAsInt(), o.get("path").getAsString(), o.get("needs").getAsString(), o.get("icon").getAsString(), DelveData.boonOf(b)));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read talents.json", e);
            }
        }
        return all;
    }

    public static Talent of(String id) {
        for (Talent t : all()) if (t.id().equals(id)) return t;
        return null;
    }

    /** The talents of a base class, in file order (path by path, tier by tier). */
    public static List<Talent> of(Classes.Cls base) {
        List<Talent> out = new ArrayList<>();
        for (Talent t : all()) if (t.cls().equals(base.base())) out.add(t);
        return out;
    }

    /** The class's paths in order: their names. */
    public static List<String> paths(String cls) {
        List<String> out = new ArrayList<>();
        for (Talent t : all()) if (t.cls().equals(cls) && !out.contains(t.path())) out.add(t.path());
        return out;
    }

    /** XP needed for rank {@code r} (1-based); the last when {@code r} is beyond the table. */
    public static int xpFor(int r) {
        all();
        return ranks.length == 0 ? 0 : ranks[Math.max(0, Math.min(ranks.length, r) - 1)];
    }

    public static int maxRank() {
        all();
        return ranks.length;
    }

    public static int rank(int xp) {
        all();
        int r = 0;
        for (int need : ranks) if (xp >= need) r++;
        return r;
    }

    public static int xp(Remembrance.Record r, String cls) {
        return r.count(XP + cls);
    }

    public static int spent(Remembrance.Record r, String cls) {
        int n = 0;
        for (Talent t : all()) if (t.cls().equals(cls) && r.has(t.key())) n += t.cost();
        return n;
    }

    /** Talent points left to spend on a class. */
    public static int points(Remembrance.Record r, String cls) {
        return rank(xp(r, cls)) - spent(r, cls);
    }

    /** Why {@code t} cannot be bought now ("" when it can). */
    public static String why(Remembrance.Record r, Talent t) {
        if (r.has(t.key())) return "Owned";
        Classes.Cls base = Classes.of(t.cls());
        if (base != null && !base.unlock().isEmpty() && !r.has(base.unlock())) return "Unlock the class first";
        if (!t.needs().isEmpty() && !r.has("tal_" + t.needs())) return "Needs " + of(t.needs()).name();
        int left = points(r, t.cls());
        if (left < t.cost()) return "Needs " + t.cost() + " points (you have " + Math.max(0, left) + ")";
        return "";
    }

    public static boolean buy(Remembrance.Record r, Talent t) {
        if (!why(r, t).isEmpty()) return false;
        r.owned.add(t.key());
        return true;
    }

    /** Gives every point of {@code cls} back; answers how many talents were released. */
    public static int respec(Remembrance.Record r, String cls) {
        int n = 0;
        for (Talent t : all()) if (t.cls().equals(cls) && r.owned.remove(t.key())) n++;
        return n;
    }
}
