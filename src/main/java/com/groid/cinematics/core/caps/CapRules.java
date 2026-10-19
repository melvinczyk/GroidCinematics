package com.groid.cinematics.core.caps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Which bosses are capped and by how much: {@code config/groidcinematics-damagecaps.json}, one entry per entity id, so a new apex boss is a new entry (in game:
 * {@code /groid config} > Boss fights > Add a boss; or in the file), never a new jar. The file is written the first time with {@link CapBosses} as its
 * starting list and is never reset after that: remove a boss and it stays removed. A hand edit is picked up within a few seconds; an edit in the screen at once.
 */
public final class CapRules {
    /**
     * @param enabled            this boss's caps are on
     * @param maxPerHit          the most health one blow can take (0: no limit)
     * @param window             the invulnerability window is on: in any {@code windowTicks} ticks the boss loses at most {@code maxPerWindow}
     * @param windowTicks        how long the window is (20 ticks = 1 second); off if the window is
     * @param maxPerWindow       the most health the boss can lose inside one window (0: no limit)
     */
    public record Rule(String name, boolean enabled, double maxPerHit, boolean window, int windowTicks, double maxPerWindow) {
        public Rule with(String field, Object v) {
            return switch (field) {
                case "enabled" -> new Rule(name, (Boolean) v, maxPerHit, window, windowTicks, maxPerWindow);
                case "max_per_hit" -> new Rule(name, enabled, (Double) v, window, windowTicks, maxPerWindow);
                case "invulnerability_window" -> new Rule(name, enabled, maxPerHit, (Boolean) v, windowTicks, maxPerWindow);
                case "window_ticks" -> new Rule(name, enabled, maxPerHit, window, (Integer) v, maxPerWindow);
                case "max_per_window" -> new Rule(name, enabled, maxPerHit, window, windowTicks, (Double) v);
                default -> throw new IllegalArgumentException(field);
            };
        }
    }

    public static final String[] FIELDS = {"enabled", "max_per_hit", "invulnerability_window", "window_ticks", "max_per_window"};
    /** What a boss added by hand starts with. */
    public static final Rule NEW = new Rule("", true, 1000, true, 20, 1000);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final long CHECK_NANOS = 3_000_000_000L;
    private static volatile Map<ResourceLocation, Rule> rules = Map.of();
    /** Ids of {@link CapBosses} already offered to this file: one added to the list later is put in once, and stays removed if removed. */
    private static final java.util.Set<String> seeded = new java.util.LinkedHashSet<>();
    private static boolean loadedOnce;
    private static long lastCheck, lastModified = -1;

    private CapRules() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-damagecaps.json");
    }

    private static void check() {
        long now = System.nanoTime();
        if (loadedOnce && now - lastCheck < CHECK_NANOS) return;
        lastCheck = now;
        try {
            long m = Files.exists(file()) ? Files.getLastModifiedTime(file()).toMillis() : -1;
            if (!loadedOnce || m != lastModified) load();
        } catch (IOException | RuntimeException e) {
            loadedOnce = true;
        }
    }

    /** This entity's rule, or null if it is not capped. */
    public static Rule rule(ResourceLocation id) {
        check();
        return id == null ? null : rules.get(id);
    }

    public static boolean has(ResourceLocation id) {
        check();
        return id != null && rules.containsKey(id);
    }

    /** Every capped entity and its rule, in the file's order. */
    public static Map<ResourceLocation, Rule> all() {
        check();
        return rules;
    }

    public static synchronized void load() {
        loadedOnce = true;
        Path file = file();
        Map<ResourceLocation, Rule> now = new LinkedHashMap<>();
        try {
            if (!Files.exists(file)) {
                seeded.clear();
                for (CapBosses.Boss b : CapBosses.ALL) {
                    now.put(new ResourceLocation(b.id()), new Rule(b.label(), true, b.hit(), true, 20, b.perSecond()));
                    seeded.add(b.id());
                }
                rules = Collections.unmodifiableMap(now);
                save();
                return;
            }
            JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
            JsonObject bosses = root == null || !root.has("bosses") ? new JsonObject() : root.getAsJsonObject("bosses");
            for (var e : bosses.entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                if (id == null || !e.getValue().isJsonObject()) continue;
                JsonObject o = e.getValue().getAsJsonObject();
                now.put(id, new Rule(o.has("name") ? o.get("name").getAsString() : id.toString(),
                        !o.has("enabled") || o.get("enabled").getAsBoolean(),
                        o.has("max_per_hit") ? Math.max(0, o.get("max_per_hit").getAsDouble()) : NEW.maxPerHit(),
                        !o.has("invulnerability_window") || o.get("invulnerability_window").getAsBoolean(),
                        o.has("window_ticks") ? Math.max(1, o.get("window_ticks").getAsInt()) : NEW.windowTicks(),
                        o.has("max_per_window") ? Math.max(0, o.get("max_per_window").getAsDouble()) : NEW.maxPerWindow()));
            }
            seeded.clear();
            if (root != null && root.has("seeded")) root.getAsJsonArray("seeded").forEach(x -> seeded.add(x.getAsString()));
            else for (CapBosses.Boss b : CapBosses.ALL) if (!b.id().equals("groidcinematics:paimon")) seeded.add(b.id());   // a file from before the list was tracked
            boolean added = false;
            for (CapBosses.Boss b : CapBosses.ALL) {
                if (!seeded.add(b.id())) continue;
                added = true;
                ResourceLocation id = new ResourceLocation(b.id());
                if (!now.containsKey(id)) now.put(id, new Rule(b.label(), true, b.hit(), true, 20, b.perSecond()));
            }
            rules = Collections.unmodifiableMap(now);
            if (added) save();
            else lastModified = Files.getLastModifiedTime(file).toMillis();
        } catch (IOException | RuntimeException e) {
            GroidCinematics.LOG.warn("[caps] {} could not be read ({}): the caps in force stay as they were", file.getFileName(), e.toString());
        }
    }

    private static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("_help", "One entry per capped boss, by entity id (add one by hand or in /groid config > Boss fights > Add a boss). max_per_hit: the most health one blow "
                + "can take after armor, Resistance and protection (0: no limit). invulnerability_window: while true, the boss loses at most max_per_window health in any "
                + "window_ticks ticks (20 ticks = 1 second; false: only the per-hit cap). enabled: false turns this boss's caps off. Edits here apply within seconds.");
        JsonObject bosses = new JsonObject();
        rules.forEach((id, r) -> {
            JsonObject o = new JsonObject();
            o.addProperty("name", r.name());
            o.addProperty("enabled", r.enabled());
            o.addProperty("max_per_hit", r.maxPerHit());
            o.addProperty("invulnerability_window", r.window());
            o.addProperty("window_ticks", r.windowTicks());
            o.addProperty("max_per_window", r.maxPerWindow());
            bosses.add(id.toString(), o);
        });
        root.add("bosses", bosses);
        com.google.gson.JsonArray seen = new com.google.gson.JsonArray();
        seeded.forEach(seen::add);
        root.add("seeded", seen);
        try {
            Files.writeString(file(), GSON.toJson(root));
            lastModified = Files.getLastModifiedTime(file()).toMillis();
        } catch (IOException e) {
            GroidCinematics.LOG.warn("[caps] {} could not be written: {}", file().getFileName(), e.toString());
        }
    }

    /** Caps a new boss with the starting numbers. Null on success, else why not. */
    public static synchronized String add(String idText) {
        ResourceLocation id = ResourceLocation.tryParse(idText.trim().toLowerCase(java.util.Locale.ROOT));
        if (id == null) return "Not an entity id (like mod:boss_name)";
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) return "No entity '" + id + "' in this pack";
        check();
        if (rules.containsKey(id)) return id + " is already capped";
        Map<ResourceLocation, Rule> now = new LinkedHashMap<>(rules);
        now.put(id, new Rule(id.toString(), NEW.enabled(), NEW.maxPerHit(), NEW.window(), NEW.windowTicks(), NEW.maxPerWindow()));
        rules = Collections.unmodifiableMap(now);
        save();
        return null;
    }

    public static synchronized boolean remove(ResourceLocation id) {
        check();
        if (!rules.containsKey(id)) return false;
        Map<ResourceLocation, Rule> now = new LinkedHashMap<>(rules);
        now.remove(id);
        rules = Collections.unmodifiableMap(now);
        save();
        return true;
    }

    /** Sets one field of one boss now and in the file. False if there is no such boss. */
    public static synchronized boolean set(ResourceLocation id, String field, Object value) {
        check();
        Rule r = rules.get(id);
        if (r == null) return false;
        Map<ResourceLocation, Rule> now = new LinkedHashMap<>(rules);
        now.put(id, r.with(field, value));
        rules = Collections.unmodifiableMap(now);
        save();
        return true;
    }
}
