package com.groid.cinematics.added.devourer.taunt;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.groid.cinematics.added.devourer.Dog;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;

public class TauntLibrary
extends SimpleJsonResourceReloadListener {
    private static final String DIRECTORY = "dog_taunts";
    private static final Map<Category, List<String>> LINES = new EnumMap<Category, List<String>>(Category.class);
    private static final Map<Category, List<String>> FALLBACK = new EnumMap<Category, List<String>>(Category.class);

    public TauntLibrary() {
        super(new Gson(), DIRECTORY);
    }

    public static List<String> lines(Category category) {
        List<String> loaded = LINES.get(category);
        return loaded == null || loaded.isEmpty() ? FALLBACK.get(category) : loaded;
    }

    public static String pick(Category category, RandomSource random) {
        List<String> pool = TauntLibrary.lines(category);
        return pool.get(random.nextInt(pool.size()));
    }

    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        EnumMap<Category, List<String>> gathered = new EnumMap<>(Category.class);
        for (Map.Entry<ResourceLocation, JsonElement> entry : new TreeMap<ResourceLocation, JsonElement>(files).entrySet()) {
            ResourceLocation id = entry.getKey();
            Category category = Category.byFileName(id.getPath().substring(id.getPath().lastIndexOf('/') + 1));   // GROID: kept under dog_taunts/devourer/
            if (category == null) {
                Dog.LOGGER.warn("[DoG] ignoring taunt file {}: name must be one of tier1, tier2, tier3, death", id);
                continue;
            }
            try {
                JsonObject json = GsonHelper.convertToJsonObject((JsonElement)entry.getValue(), (String)"taunts");
                if (GsonHelper.getAsBoolean((JsonObject)json, (String)"replace", (boolean)false)) {
                    gathered.remove(category);
                }
                List<String> into = gathered.computeIfAbsent(category, c -> new ArrayList<>());
                for (JsonElement value : GsonHelper.getAsJsonArray((JsonObject)json, (String)"values")) {
                    JsonPrimitive primitive;
                    if (value instanceof JsonPrimitive && (primitive = (JsonPrimitive)value).isString()) {
                        String line = primitive.getAsString();
                        if (line.isBlank()) continue;
                        into.add(line);
                        continue;
                    }
                    Dog.LOGGER.warn("[DoG] taunt file {} has a non-string entry; skipping it", id);
                }
            }
            catch (RuntimeException e2) {
                Dog.LOGGER.error("[DoG] could not read taunt file {}: {}", id, e2.toString());
            }
        }
        LINES.clear();
        LINES.putAll(gathered);
        Dog.LOGGER.debug("[DoG] loaded taunts {}", gathered.entrySet().stream().map(e -> String.valueOf(e.getKey()) + "=" + ((List)e.getValue()).size()).toList());
    }

    static {
        FALLBACK.put(Category.TIER1, List.of("dog.taunt.t1.worm", "dog.taunt.t1.food", "dog.taunt.t1.snack", "dog.taunt.t1.swing"));
        FALLBACK.put(Category.TIER2, List.of("dog.taunt.t2.last", "dog.taunt.t2.tired", "dog.taunt.t2.others", "dog.taunt.t2.giveup", "dog.taunt.t2.staydead", "dog.taunt.t2.stop"));
        FALLBACK.put(Category.TIER3, List.of("dog.taunt.t3.end", "dog.taunt.t3.ridiculous", "dog.taunt.t3.how", "dog.taunt.t3.fool", "dog.taunt.t3.whydie", "dog.taunt.t3.comeback", "dog.taunt.t3.notfood", "dog.taunt.t3.staydown"));
        FALLBACK.put(Category.DEATH, List.of("dog.death.taunt.slop", "dog.death.taunt.delicious", "dog.death.taunt.staydead", "dog.death.taunt.weak", "dog.death.taunt.pathetic"));
    }

    public static enum Category {
        TIER1("tier1"),
        TIER2("tier2"),
        TIER3("tier3"),
        DEATH("death");

        private final String fileName;

        private Category(String fileName) {
            this.fileName = fileName;
        }

        static Category byFileName(String name) {
            for (Category c : Category.values()) {
                if (!c.fileName.equals(name)) continue;
                return c;
            }
            return null;
        }
    }
}

