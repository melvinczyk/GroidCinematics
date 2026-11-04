package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Trade-offs, "oaths" in the code (data/groidcinematics/memory/delve/oaths.json, docs/delve/OVERHAUL.md section 7): a trade taken at the entrance for one delve. Bought as the unlock {@code oath_<id>}. */
public final class Oaths {
    public record Oath(String id, String name, String desc, Boon passive, int draft, boolean noShopHeal, boolean nemesis, boolean relics, String icon, String gain, String cost) {}

    private static List<Oath> all;

    private Oaths() {}

    public static synchronized List<Oath> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Oaths.class.getResourceAsStream("/data/groidcinematics/memory/delve/oaths.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("oaths")) {
                    JsonObject o = e.getAsJsonObject();
                    JsonObject boon = new JsonObject();
                    boon.addProperty("id", "oath_" + o.get("id").getAsString());
                    boon.addProperty("name", o.get("name").getAsString());
                    boon.addProperty("family", "Oath");
                    boon.addProperty("desc", o.get("desc").getAsString());
                    boon.add("fx", o.get("fx"));
                    all.add(new Oath(o.get("id").getAsString(), o.get("name").getAsString(), o.get("desc").getAsString(), DelveData.boonOf(boon),
                            o.has("draft") ? o.get("draft").getAsInt() : 3,
                            o.has("no_shop_heal") && o.get("no_shop_heal").getAsBoolean(), o.has("nemesis") && o.get("nemesis").getAsBoolean(), o.has("relics") && o.get("relics").getAsBoolean(), o.get("icon").getAsString(), o.get("gain").getAsString(), o.get("cost").getAsString()));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read oaths.json", e);
            }
        }
        return all;
    }

    public static Oath of(String id) {
        for (Oath o : all()) if (o.id().equals(id)) return o;
        return null;
    }

    /** The oaths open to a player with these unlocks. */
    public static List<Oath> open(Set<String> owned) {
        List<Oath> out = new ArrayList<>();
        for (Oath o : all()) if (owned.contains("oath_" + o.id())) out.add(o);
        return out;
    }
}
