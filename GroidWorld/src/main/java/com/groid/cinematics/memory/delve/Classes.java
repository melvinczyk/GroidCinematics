package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Delve classes (data/groidcinematics/memory/delve/classes.json, docs/delve/ROGUELIKE.md §10): a starting kit, a passive (a {@link Boon} of family
 * "Class" that {@link Build} always applies) and a family the boon draft leans toward. The Warrior is free; the rest are Remembrance unlocks
 * {@code class_<id>}.
 */
public final class Classes {
    public record Art(String id, String name, int cd, String desc) {}

    public record Cls(String id, String name, String lean, String desc, Map<String, String> armour, List<String> items, Boon passive, List<Art> arts) {
        /** The Remembrance unlock that opens this class ("" for the Warrior). */
        public String unlock() {
            return id.equals(WARRIOR) ? "" : "class_" + id;
        }
    }

    public static final String WARRIOR = "warrior";
    private static List<Cls> all;

    private Classes() {}

    public static synchronized List<Cls> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Classes.class.getResourceAsStream("/data/groidcinematics/memory/delve/classes.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("classes")) {
                    JsonObject o = e.getAsJsonObject();
                    JsonObject kit = o.getAsJsonObject("kit");
                    Map<String, String> armour = new LinkedHashMap<>();
                    for (String s : List.of("head", "chest", "legs", "feet", "offhand")) if (kit.has(s)) armour.put(s, kit.get(s).getAsString());
                    List<String> items = new ArrayList<>();
                    for (JsonElement i : kit.getAsJsonArray("items")) items.add(i.getAsString());
                    JsonObject boon = new JsonObject();
                    boon.addProperty("id", "class_" + o.get("id").getAsString());
                    boon.addProperty("name", o.get("name").getAsString());
                    boon.addProperty("family", "Class");
                    boon.addProperty("desc", o.get("desc").getAsString());
                    boon.add("fx", o.get("fx"));
                    all.add(new Cls(o.get("id").getAsString(), o.get("name").getAsString(), o.get("lean").getAsString(), o.get("desc").getAsString(), armour, items,
                            DelveData.boonOf(boon), arts(o)));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read classes.json", e);
            }
        }
        return all;
    }

    private static List<Art> arts(JsonObject o) {
        List<Art> out = new ArrayList<>();
        if (o.has("arts")) for (JsonElement e : o.getAsJsonArray("arts")) {
            JsonObject a = e.getAsJsonObject();
            out.add(new Art(a.get("id").getAsString(), a.get("name").getAsString(), a.get("cd").getAsInt(), a.get("desc").getAsString()));
        }
        return out;
    }

    /** The Arts of {@code c} open to a player with these unlocks: the first always, the second by its deed. */
    public static List<Art> openArts(Cls c, java.util.Set<String> owned) {
        List<Art> out = new ArrayList<>();
        for (int i = 0; i < c.arts().size(); i++) if (i == 0 || owned.contains("art2_" + c.id())) out.add(c.arts().get(i));
        return out;
    }

    public static Cls of(String id) {
        for (Cls c : all()) if (c.id().equals(id)) return c;
        return all().isEmpty() ? null : all().get(0);
    }

    /** The classes open to a player with these unlocks. */
    public static List<Cls> open(java.util.Set<String> owned) {
        List<Cls> out = new ArrayList<>();
        for (Cls c : all()) if (c.unlock().isEmpty() || owned.contains(c.unlock())) out.add(c);
        return out;
    }

    /** Clears the run kit and gives {@code c}'s. Only run items are touched: the Journal already holds the player's own. */
    public static void equip(ServerPlayer p, Cls c) {
        p.getInventory().clearContent();
        for (Map.Entry<String, String> e : c.armour().entrySet()) {
            ItemStack s = stack(e.getValue());
            if (s.isEmpty()) continue;
            EquipmentSlot slot = switch (e.getKey()) {
                case "head" -> EquipmentSlot.HEAD;
                case "chest" -> EquipmentSlot.CHEST;
                case "legs" -> EquipmentSlot.LEGS;
                case "feet" -> EquipmentSlot.FEET;
                default -> EquipmentSlot.OFFHAND;
            };
            p.setItemSlot(slot, s);
        }
        int slot = 0;
        for (String i : c.items()) {
            ItemStack s = stack(i);
            if (!s.isEmpty() && slot < 9) p.getInventory().setItem(slot++, s);
        }
        p.getInventory().selected = 0;
        p.inventoryMenu.broadcastChanges();
    }

    /** {@code mod:item} or {@code mod:item*count}; empty when not installed. */
    static ItemStack stack(String spec) {
        String[] a = spec.split("\\*");
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(a[0]));
        if (it == null || !ForgeRegistries.ITEMS.containsKey(new ResourceLocation(a[0]))) return ItemStack.EMPTY;
        return new ItemStack(it, a.length > 1 ? Integer.parseInt(a[1]) : 1);
    }
}
