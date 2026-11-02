package com.groid.cinematics.memory.delve;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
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

    static synchronized List<Theme> themes() {
        if (themes != null) return themes;
        themes = new ArrayList<>();
        JsonObject root = load("themes.json");
        if (root.has("themes")) for (JsonElement e : root.getAsJsonArray("themes")) {
            JsonObject o = e.getAsJsonObject();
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
            if (fam.isEmpty() || elites.isEmpty()) continue;
            themes.add(new Theme(o.get("id").getAsString(), o.get("name").getAsString(), blocks(o.getAsJsonArray("floor")), blocks(o.getAsJsonArray("wall")),
                    blocks(o.getAsJsonArray("pillar")), blocks(o.getAsJsonArray("ceiling")), block(o.get("light").getAsString()), block(o.get("accent").getAsString()),
                    blocks(o.getAsJsonArray("props")), fam, elites, layouts(o.getAsJsonArray("layouts")), o.get("hole").getAsString(),
                    Hazard.Kind.valueOf(o.get("trap").getAsString().toUpperCase(Locale.ROOT)), strings(o.getAsJsonArray("hazards")), block(o.get("tile").getAsString()),
                    block(o.get("warn").getAsString()), block(o.get("crumble").getAsString()), block(o.get("slick").getAsString())));
        }
        return themes;
    }

    private static List<Blueprint.Layout> layouts(JsonArray a) {
        List<Blueprint.Layout> out = new ArrayList<>();
        for (JsonElement e : a) out.add(Blueprint.Layout.valueOf(e.getAsString().toUpperCase(Locale.ROOT)));
        return out;
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : a) out.add(e.getAsString());
        return out;
    }

    private static Block block(String id) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        if (b == null || !ForgeRegistries.BLOCKS.containsKey(new ResourceLocation(id))) {
            GroidCinematics.LOG.warn("[delve] block {} is not installed; stone bricks instead", id);
            return net.minecraft.world.level.block.Blocks.STONE_BRICKS;
        }
        return b;
    }

    private static List<Block> blocks(JsonArray a) {
        List<Block> out = new ArrayList<>();
        for (JsonElement e : a) out.add(block(e.getAsString()));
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
        for (JsonElement e : root.getAsJsonArray(key)) {
            JsonObject o = e.getAsJsonObject();
            List<Boon.Effect> fx = new ArrayList<>();
            for (JsonElement f : o.getAsJsonArray("fx")) {
                JsonObject x = f.getAsJsonObject();
                fx.add(new Boon.Effect(x.get("t").getAsString(), str(x, "attr"), str(x, "op"), num(x, "v"), str(x, "effect"), (int) num(x, "dur"), (int) num(x, "amp"), num(x, "chance")));
            }
            Boon.Rarity r = o.has("rarity") ? Boon.Rarity.valueOf(o.get("rarity").getAsString().toUpperCase(Locale.ROOT)) : Boon.Rarity.EPIC;
            out.add(new Boon(o.get("id").getAsString(), o.get("name").getAsString(), o.has("family") ? o.get("family").getAsString() : "Curse", r,
                    o.has("max") ? o.get("max").getAsInt() : 1, o.get("desc").getAsString(), fx));
        }
        return out;
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsString() : "";
    }

    private static double num(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsDouble() : 0;
    }
}
