package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Delve event rooms (data/groidcinematics/memory/delve/events.json, docs/delve/ROGUELIKE.md §10): two or three options, every price stated. Played by {@link Delve}. */
public final class Events {
    /** One verb of a gain or a cost: {@code fragments 20}, {@code boon rare}, {@code heal 0.5}... */
    public record Verb(String t, String arg, double v) {}

    public record Option(String label, String text, String icon, Map<String, Double> cost, double chance, List<Verb> gain, List<Verb> fail) {}

    public record Event(String id, String title, String icon, List<Option> options) {}

    public static final List<String> COSTS = List.of("fragments", "health", "curse", "heart");
    public static final List<String> GAINS = List.of("fragments", "boon", "gear", "heal", "heart", "cleanse", "hurt", "relic");
    private static List<Event> all;

    private Events() {}

    public static synchronized List<Event> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Events.class.getResourceAsStream("/data/groidcinematics/memory/delve/events.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("events")) {
                    JsonObject o = e.getAsJsonObject();
                    List<Option> opts = new ArrayList<>();
                    for (JsonElement oe : o.getAsJsonArray("options")) {
                        JsonObject x = oe.getAsJsonObject();
                        Map<String, Double> cost = new LinkedHashMap<>();
                        if (x.has("cost")) for (var c : x.getAsJsonObject("cost").entrySet()) cost.put(c.getKey(), c.getValue().getAsDouble());
                        opts.add(new Option(x.get("label").getAsString(), x.get("text").getAsString(), x.has("icon") ? x.get("icon").getAsString() : "", cost, x.has("chance") ? x.get("chance").getAsDouble() : 1,
                                verbs(x, "gain"), verbs(x, "fail")));
                    }
                    all.add(new Event(o.get("id").getAsString(), o.get("title").getAsString(), o.get("icon").getAsString(), opts));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read events.json", e);
            }
        }
        return all;
    }

    private static List<Verb> verbs(JsonObject x, String key) {
        List<Verb> out = new ArrayList<>();
        if (!x.has(key)) return out;
        for (JsonElement e : x.getAsJsonArray(key)) {
            for (var en : e.getAsJsonObject().entrySet()) {
                var v = en.getValue().getAsJsonPrimitive();
                out.add(new Verb(en.getKey(), v.isString() ? v.getAsString() : "", v.isNumber() ? v.getAsDouble() : 1));
            }
        }
        return out;
    }
}
