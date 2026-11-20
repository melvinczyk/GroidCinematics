package com.groid.cinematics.memory.delve;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The delve's tables, read from the jar once: themes, boons, curses. */
final class DelveData {
    private static List<Theme> themes;
    private static List<Boon> boons, curses;

    private DelveData() {}

    private static JsonObject load(String name) {
        try (var in = DelveData.class.getResourceAsStream("/data/groidcinematics/memory/delve/" + name)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            GroidCinematics.LOG.error("[delve] cannot read {}", name, e);
            return new JsonObject();
        }
    }

    private static List<Descents.Node> tree;

    /** The dungeon tree (opens_from, power, Descents) of every set in themes.json, whether or not its mods are loaded. */
    static synchronized List<Descents.Node> tree() {
        if (tree == null) tree = Descents.tree(load("themes.json"));
        return tree;
    }

    static synchronized List<Theme> themes() {
        if (themes != null) return themes;
        themes = new ArrayList<>();
        JsonObject root = load("themes.json");
        if (root.has("themes")) for (JsonElement e : root.getAsJsonArray("themes")) {
            JsonObject o = e.getAsJsonObject();
            boolean forced = o.get("id").getAsString().equals(System.getProperty("groidcine.delvetheme"));   // dev: a set asked for by name is built even if a mod of its foes is not in the dev client
            if (!forced && o.has("requires") && !strings(o.getAsJsonArray("requires")).stream().allMatch(ModList.get()::isLoaded)) continue;   // built of that mod's blocks
            List<Theme.Family> fam = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("families")) {
                JsonObject x = f.getAsJsonObject();
                ResourceLocation id = new ResourceLocation(x.get("entity").getAsString());
                if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                    com.groid.cinematics.GroidCinematics.LOG.warn("[delve] set {}: mob {} is not registered, left out", o.get("id").getAsString(), id);
                    continue;
                }
                fam.add(new Theme.Family(id, Theme.Role.valueOf(x.get("role").getAsString().toUpperCase(Locale.ROOT)), x.get("cost").getAsInt(), x.get("min").getAsInt(), x.get("weight").getAsInt()));
            }
            List<ResourceLocation> elites = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("elites")) {
                ResourceLocation id = new ResourceLocation(f.getAsString());
                if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) elites.add(id);
                else com.groid.cinematics.GroidCinematics.LOG.warn("[delve] set {}: elite {} is not registered, left out", o.get("id").getAsString(), id);
            }
            List<Theme.Piece> pieces = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("rooms")) {
                JsonObject x = f.getAsJsonObject();
                if (x.has("requires") && !strings(x.getAsJsonArray("requires")).stream().allMatch(ModList.get()::isLoaded)) continue;   // a room built of a mod's blocks (Trials Chambers): left out without it
                List<RoomKind> kinds = new ArrayList<>();
                if (x.has("kinds")) for (String k : strings(x.getAsJsonArray("kinds"))) kinds.add(RoomKind.valueOf(k.toUpperCase(Locale.ROOT)));
                List<ResourceLocation> variants = new ArrayList<>();
                if (x.has("variants")) for (String v : strings(x.getAsJsonArray("variants"))) variants.add(new ResourceLocation(v));
                pieces.add(new Theme.Piece(x.get("id").getAsString(), new ResourceLocation(x.get("template").getAsString()), x.has("weight") ? x.get("weight").getAsInt() : 10,
                        x.has("max") ? x.get("max").getAsInt() : 1, kinds, variants, Arena.space(x.get("template").getAsString()), x.has("descent") ? x.get("descent").getAsInt() : 1));
            }
            ResourceLocation boss = o.has("boss") ? new ResourceLocation(o.get("boss").getAsString()) : null;
            if (boss != null && !ForgeRegistries.ENTITY_TYPES.containsKey(boss)) {
                com.groid.cinematics.GroidCinematics.LOG.warn("[delve] set {}: boss {} is not registered, left out", o.get("id").getAsString(), boss);
                boss = null;
            }
            if (fam.isEmpty() || elites.isEmpty() || pieces.isEmpty()) continue;
            if (o.has("keeper_room")) {                                                         // the Dungeon Guardian's arena: a piece of the set that no floor draws by weight (docs/delve/KEEPERS.md)
                String tpl = o.get("keeper_room").getAsString(), pid = tpl.substring(tpl.lastIndexOf('/') + 1);
                if (pieces.stream().noneMatch(q -> q.id().equals(pid)))
                    pieces.add(new Theme.Piece(pid, new ResourceLocation(tpl), 0, 0, List.of(), List.of(), Arena.space(tpl), 1));
                Theme.keeperRoom(o.get("id").getAsString(), pid);
            }
            themes.add(new Theme(o.get("id").getAsString(), o.get("name").getAsString(), pieces, o.get("start").getAsString(), o.get("guardian").getAsString(),
                    o.get("size").getAsInt(), fam, elites, boss, new ResourceLocation(o.get("seal").getAsString()), new ResourceLocation(o.get("bars").getAsString()),
                    o.has("boss_room") ? o.get("boss_room").getAsString() : null, style(o), corridor(o)));
        }
        return themes;
    }

    /** A set's way of building floors (themes.json "flow"), or the default. */
    static Flow.Style style(JsonObject o) {
        if (!o.has("flow")) return Flow.Style.DEFAULT;
        JsonObject f = o.getAsJsonObject("flow");
        Flow.Style d = Flow.Style.DEFAULT;
        return new Flow.Style(f.has("link_min") ? f.get("link_min").getAsInt() : d.linkMin(), f.has("link_max") ? f.get("link_max").getAsInt() : d.linkMax(),
                f.has("branch_share") ? f.get("branch_share").getAsDouble() : d.branchShare(), f.has("branch_link") ? f.get("branch_link").getAsInt() : d.branchLink(),
                f.has("loops") ? f.get("loops").getAsInt() : d.loops(), f.has("hall_every") ? f.get("hall_every").getAsInt() : d.hallEvery());
    }

    private static Theme.Corridor corridor(JsonObject o) {
        if (!o.has("corridor")) return Theme.Corridor.PLAIN;
        JsonObject c = o.getAsJsonObject("corridor");
        Theme.Cave cave = null;
        if (c.has("cave")) {
            JsonObject v = c.getAsJsonObject("cave");
            cave = new Theme.Cave(new ResourceLocation(v.get("rough").getAsString()), new ResourceLocation(v.get("lamp").getAsString()),
                    v.has("growth") ? new ResourceLocation(v.get("growth").getAsString()) : null, v.has("pipe") ? new ResourceLocation(v.get("pipe").getAsString()) : null);
        }
        return new Theme.Corridor(new ResourceLocation(c.get("wall").getAsString()), new ResourceLocation(c.get("floor").getAsString()), new ResourceLocation(c.get("post").getAsString()),
                new ResourceLocation(c.get("light").getAsString()), new ResourceLocation(c.get("stairs").getAsString()), cave);
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : a) out.add(e.getAsString());
        return out;
    }

    static synchronized List<Boon> boons() {
        if (boons == null) readBoons();
        return boons;
    }

    static synchronized List<Boon> curses() {
        if (curses == null) readBoons();
        return curses;
    }

    static Boon boon(String id) {
        for (Boon b : boons()) if (b.id().equals(id)) return b;
        for (Boon b : curses()) if (b.id().equals(id)) return b;
        return null;
    }

    private static void readBoons() {
        JsonObject root = load("boons.json");
        boons = read(root, "boons");
        curses = read(root, "curses");
    }
    private static List<Boon> read(JsonObject root, String key) {
        List<Boon> out = new ArrayList<>();
        if (!root.has(key)) return out;
        for (JsonElement e : root.getAsJsonArray(key)) out.add(boonOf(e.getAsJsonObject()));
        return out;
    }

    /** One boon, curse, relic or class passive from its JSON record. */
    static Boon boonOf(JsonObject o) {
        {
            List<Boon.Effect> fx = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("fx")) {
                JsonObject x = f.getAsJsonObject();
                fx.add(new Boon.Effect(x.get("t").getAsString(), str(x, "attr"), str(x, "op"), num(x, "v"), str(x, "effect"), (int) num(x, "dur"), (int) num(x, "amp"), num(x, "chance"), str(x, "tag"), str(x, "when"), str(x, "on"), str(x, "act"), num(x, "r"), (int) num(x, "cd")));
            }
            Boon.Rarity r = o.has("rarity") ? Boon.Rarity.valueOf(o.get("rarity").getAsString().toUpperCase(Locale.ROOT)) : Boon.Rarity.EPIC;
            return new Boon(o.get("id").getAsString(), o.get("name").getAsString(), o.has("family") ? o.get("family").getAsString() : "Curse", r,
                    o.has("max") ? o.get("max").getAsInt() : 1, o.get("desc").getAsString(), fx, tags(o), list(o, "needs"), str(o, "unlock"));
        }
    }

    private static List<String> tags(JsonObject o) {
        return list(o, "tags");
    }

    private static List<String> list(JsonObject o, String k) {
        List<String> t = new ArrayList<>();
        if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) t.add(e.getAsString());
        return t;
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsString() : "";
    }

    private static double num(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsDouble() : 0;
    }
}
