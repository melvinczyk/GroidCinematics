package com.groid.cinematics.lore;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Lore text read straight from our own jar, so server-side events can use the same files the client tooltips do. */
public final class LoreData {
    private static final Map<String, JsonObject> CACHE = new ConcurrentHashMap<>();

    private LoreData() {}

    private static JsonObject file(String name) {
        return CACHE.computeIfAbsent(name, n -> {
            try (var in = LoreData.class.getResourceAsStream("/assets/" + GroidCinematics.MOD_ID + "/lore/" + n);
                 var r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(r).getAsJsonObject();
            } catch (Exception e) {
                GroidCinematics.LOG.warn("Missing lore file {}", n, e);
                return new JsonObject();
            }
        });
    }

    /** All lines for an item id in tooltips.json (empty if none). */
    public static List<String> tooltip(String itemId) {
        var v = file("tooltips.json").get(itemId);
        if (v == null) return List.of();
        if (v.isJsonArray()) {
            var l = new java.util.ArrayList<String>();
            v.getAsJsonArray().forEach(x -> l.add(x.getAsString()));
            return l;
        }
        return List.of(v.getAsString());
    }
}
