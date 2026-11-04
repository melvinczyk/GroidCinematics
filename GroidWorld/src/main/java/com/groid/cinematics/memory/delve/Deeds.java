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
 * Deeds (data/groidcinematics/memory/delve/deeds.json, docs/delve/OVERHAUL.md section 7): long goals, each a counter in the player's {@link Remembrance.Record} reaching a number. The
 * reward is Echoes and, for some, a grant: an unlock id that opens a relic pool.
 */
public final class Deeds {
    public record Deed(String id, String name, String desc, String stat, int at, int echoes, String grant, String icon) {}

    private static List<Deed> all;

    private Deeds() {}

    public static synchronized List<Deed> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Deeds.class.getResourceAsStream("/data/groidcinematics/memory/delve/deeds.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("deeds")) {
                    JsonObject o = e.getAsJsonObject();
                    all.add(new Deed(o.get("id").getAsString(), o.get("name").getAsString(), o.get("desc").getAsString(), o.get("stat").getAsString(), o.get("at").getAsInt(),
                            o.get("echoes").getAsInt(), o.has("grant") ? o.get("grant").getAsString() : "", o.get("icon").getAsString()));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read deeds.json", e);
            }
        }
        return all;
    }

    /** Pays every deed {@code r}'s counters have now reached and it has not been paid for; answers them. Pure, so a test can run a career. */
    public static List<Deed> settle(Remembrance.Record r) {
        List<Deed> done = new ArrayList<>();
        for (Deed d : all()) {
            if (r.deeds.contains(d.id()) || r.count(d.stat()) < d.at()) continue;
            r.deeds.add(d.id());
            r.echoes += d.echoes();
            if (!d.grant().isEmpty()) r.owned.add(d.grant());
            done.add(d);
        }
        return done;
    }
}
