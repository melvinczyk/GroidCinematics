package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The Delve's permanent progression (docs/delve/ROGUELIKE.md §5): per player, Echoes earned by every run, the unlocks bought with them at the
 * Remembrance altar, and the highest Pact earned. Unlocks are data ({@code data/groidcinematics/memory/delve/remembrance.json}). Stored in the
 * overworld's data ({@code groid_remembrance}); never changes overworld power.
 */
public final class Remembrance extends SavedData {
    private static final String NAME = "groid_remembrance";

    /** A permanent unlock: {@code needs} another unlock first. */
    public record Unlock(String id, String name, String path, int cost, String needs, String desc, String icon) {}

    /** One player's record. Pure, so {@code RemembranceTest} can check buying. */
    public static final class Record {
        public int echoes, pact, runs, wins, bestPact = -1;
        /** The Fragment bank: a quarter of what every run ends holding, kept across runs, spent at the starting shop (Bank). */
        public int carried;
        /** The boons ever taken (the codex) and the last runs, newest first (at most {@link #HISTORY}). */
        public final Set<String> found = new LinkedHashSet<>();
        public final List<String> history = new ArrayList<>();
        public String cls = Classes.WARRIOR;
        /** The weapons ever taken in a run (the armory) and the signature weapon chosen per class (docs/delve/ROGUELIKE.md). */
        public final Set<String> armory = new LinkedHashSet<>();
        public final Map<String, String> sig = new HashMap<>();
        public static final int HISTORY = 12;

        public void log(String line) {
            history.add(0, line);
            while (history.size() > HISTORY) history.remove(history.size() - 1);
        }
        public final Set<String> owned = new LinkedHashSet<>();
        /** Deeds paid, and the counters they read (docs/delve/OVERHAUL.md section 7). */
        public final Set<String> deeds = new LinkedHashSet<>();
        public final Map<String, Integer> counts = new HashMap<>();
        /** The oath taken ("" none). */
        public String oath = "";

        public int count(String stat) {
            return counts.getOrDefault(stat, 0);
        }

        public void add(String stat, int n) {
            if (n != 0) counts.merge(stat, n, Integer::sum);
        }

        public boolean has(String id) {
            return owned.contains(id);
        }

        public boolean canBuy(Unlock u) {
            return !has(u.id()) && echoes >= u.cost() && (u.needs().isEmpty() || has(u.needs()));
        }

        public boolean buy(Unlock u) {
            if (!canBuy(u)) return false;
            echoes -= u.cost();
            owned.add(u.id());
            return true;
        }

        /** A run ended: Echoes banked; a win at the highest Pact earned opens the next. */
        public void ended(int echoesEarned, boolean won, int pactPlayed) {
            runs++;
            echoes += Math.max(0, echoesEarned);
            if (won) {
                wins++;
                bestPact = Math.max(bestPact, pactPlayed);
                if (pactPlayed >= pact) pact = Math.min(Pact.MAX, pactPlayed + 1);
            }
        }

        /** Unlocks offered at the altar: affordable and open, cheapest first, at most {@code n}. */
        public List<Unlock> offers(List<Unlock> all, int n) {
            List<Unlock> out = new ArrayList<>();
            for (Unlock u : all) if (canBuy(u)) out.add(u);
            out.sort(Comparator.comparingInt(Unlock::cost));
            return out.size() > n ? new ArrayList<>(out.subList(0, n)) : out;
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putInt("echoes", echoes);
            t.putInt("pact", pact);
            t.putInt("runs", runs);
            t.putInt("wins", wins);
            t.putInt("carried", carried);
            t.putInt("best", bestPact);
            ListTag l = new ListTag();
            for (String s : owned) l.add(StringTag.valueOf(s));
            t.put("owned", l);
            ListTag f = new ListTag();
            for (String s : found) f.add(StringTag.valueOf(s));
            t.put("found", f);
            ListTag h = new ListTag();
            for (String s : history) h.add(StringTag.valueOf(s));
            t.put("history", h);
            t.putString("cls", cls);
            ListTag ar = new ListTag();
            for (String s : armory) ar.add(StringTag.valueOf(s));
            t.put("armory", ar);
            CompoundTag sg = new CompoundTag();
            sig.forEach(sg::putString);
            t.put("sig", sg);
            t.putString("oath", oath);
            ListTag dd = new ListTag();
            for (String s : deeds) dd.add(StringTag.valueOf(s));
            t.put("deeds", dd);
            CompoundTag cn = new CompoundTag();
            counts.forEach(cn::putInt);
            t.put("counts", cn);
            return t;
        }

        static Record load(CompoundTag t) {
            Record r = new Record();
            r.echoes = t.getInt("echoes");
            r.pact = t.getInt("pact");
            r.runs = t.getInt("runs");
            r.wins = t.getInt("wins");
            r.carried = t.getInt("carried");
            r.bestPact = t.contains("best") ? t.getInt("best") : -1;
            for (Tag s : t.getList("owned", Tag.TAG_STRING)) r.owned.add(s.getAsString());
            for (Tag s : t.getList("found", Tag.TAG_STRING)) r.found.add(s.getAsString());
            for (Tag s : t.getList("history", Tag.TAG_STRING)) r.history.add(s.getAsString());
            if (t.contains("cls")) r.cls = t.getString("cls");
            for (Tag s : t.getList("armory", Tag.TAG_STRING)) r.armory.add(s.getAsString());
            CompoundTag sg = t.getCompound("sig");
            for (String k : sg.getAllKeys()) r.sig.put(k, sg.getString(k));
            r.oath = t.getString("oath");
            for (Tag s : t.getList("deeds", Tag.TAG_STRING)) r.deeds.add(s.getAsString());
            CompoundTag cn = t.getCompound("counts");
            for (String k : cn.getAllKeys()) r.counts.put(k, cn.getInt(k));
            return r;
        }
    }

    private final Map<UUID, Record> players = new HashMap<>();
    private static List<Unlock> unlocks;

    public static Remembrance get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Remembrance::load, Remembrance::new, NAME);
    }

    public static Record of(MinecraftServer server, UUID player) {
        return get(server).players.computeIfAbsent(player, k -> new Record());
    }

    /** Marks the data changed after a {@link Record} was altered. */
    public static void changed(MinecraftServer server) {
        get(server).setDirty();
    }

    private static Remembrance load(CompoundTag tag) {
        Remembrance r = new Remembrance();
        CompoundTag p = tag.getCompound("players");
        for (String k : p.getAllKeys()) {
            try {
                r.players.put(UUID.fromString(k), Record.load(p.getCompound(k)));
            } catch (IllegalArgumentException ignored) {
                // not a player key
            }
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag p = new CompoundTag();
        players.forEach((k, v) -> p.put(k.toString(), v.save()));
        tag.put("players", p);
        return tag;
    }

    public static synchronized List<Unlock> unlocks() {
        if (unlocks == null) {
            unlocks = new ArrayList<>();
            try (var in = Remembrance.class.getResourceAsStream("/data/groidcinematics/memory/delve/remembrance.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("unlocks")) {
                    JsonObject o = e.getAsJsonObject();
                    unlocks.add(new Unlock(o.get("id").getAsString(), o.get("name").getAsString(), o.get("path").getAsString(), o.get("cost").getAsInt(),
                            o.has("needs") ? o.get("needs").getAsString() : "", o.get("desc").getAsString(), o.get("icon").getAsString()));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read remembrance.json", e);
            }
        }
        return unlocks;
    }
}
