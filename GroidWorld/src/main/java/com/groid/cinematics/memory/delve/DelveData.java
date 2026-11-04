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
    private static List<Boon> boons, curses, relics;

    private DelveData() {}

    private static JsonObject load(String name) {
        try (var in = DelveData.class.getResourceAsStream("/data/groidcinematics/memory/delve/" + name)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            GroidCinematics.LOG.error("[delve] cannot read {}", name, e);
            return new JsonObject();
        }
    }

    static synchronized List<Theme> themes() {
        if (themes != null) return themes;
        themes = new ArrayList<>();
        JsonObject root = load("themes.json");
        if (root.has("themes")) for (JsonElement e : root.getAsJsonArray("themes")) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("requires") && !strings(o.getAsJsonArray("requires")).stream().allMatch(ModList.get()::isLoaded)) continue;   // built of that mod's blocks
            List<Theme.Family> fam = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("families")) {
                JsonObject x = f.getAsJsonObject();
                ResourceLocation id = new ResourceLocation(x.get("entity").getAsString());
                if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) continue;
                fam.add(new Theme.Family(id, Theme.Role.valueOf(x.get("role").getAsString().toUpperCase(Locale.ROOT)), x.get("cost").getAsInt(), x.get("min").getAsInt(), x.get("weight").getAsInt()));
            }
            List<ResourceLocation> elites = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("elites")) {
                ResourceLocation id = new ResourceLocation(f.getAsString());
                if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) elites.add(id);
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
                        x.has("max") ? x.get("max").getAsInt() : 1, kinds, variants));
            }
            ResourceLocation boss = o.has("boss") ? new ResourceLocation(o.get("boss").getAsString()) : null;
            if (boss != null && !ForgeRegistries.ENTITY_TYPES.containsKey(boss)) boss = null;
            if (fam.isEmpty() || elites.isEmpty() || pieces.isEmpty()) continue;
            themes.add(new Theme(o.get("id").getAsString(), o.get("name").getAsString(), pieces, o.get("start").getAsString(), o.get("guardian").getAsString(),
                    o.get("size").getAsInt(), fam, elites, boss, new ResourceLocation(o.get("seal").getAsString()), new ResourceLocation(o.get("bars").getAsString()),
                    o.has("boss_room") ? o.get("boss_room").getAsString() : null));
        }
        return themes;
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

    /** The run's relics (relics.json), the evolved ones among them. */
    static synchronized List<Boon> relics() {
        if (relics == null) relics = read(load("relics.json"), "relics");
        return relics;
    }

    static Boon boon(String id) {
        for (Boon b : boons()) if (b.id().equals(id)) return b;
        for (Boon b : relics()) if (b.id().equals(id)) return b;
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
                    o.has("max") ? o.get("max").getAsInt() : 1, o.get("desc").getAsString(), fx, tags(o), list(o, "needs"), str(o, "unlock"), evolve(o), o.has("evolved") && o.get("evolved").getAsBoolean());
        }
    }

    private static Boon.Evolve evolve(JsonObject o) {
        if (!o.has("evolve")) return null;
        JsonObject e = o.getAsJsonObject("evolve");
        return new Boon.Evolve(e.get("tag").getAsString(), e.get("count").getAsInt(), e.get("into").getAsString());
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
