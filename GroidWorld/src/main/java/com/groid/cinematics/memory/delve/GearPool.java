package com.groid.cinematics.memory.delve;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Gear for a run's shops and vaults: weapons and armour from every mod in the pack, by tier (tools/gen_delve_gear.py reads the pack's own dumps), made into
 * Apotheosis loot (affixes, sockets) at a chosen rarity when Apotheosis is there. Run gear only: the journal returns the player's own gear at the end.
 */
public final class GearPool {
    /** One entry of gear.json. */
    private record Entry(Item item, int tier, String kind, @Nullable EquipmentSlot slot) {}

    private static List<Entry> all;
    private static Method make, rarityOf;
    private static Object rarities;
    private static boolean tried;

    private GearPool() {}

    private static synchronized List<Entry> all() {
        if (all != null) return all;
        all = new ArrayList<>();
        try (var in = GearPool.class.getResourceAsStream("/data/groidcinematics/memory/delve/gear.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            add(root.getAsJsonArray("weapons"), false);
            add(root.getAsJsonArray("armor"), true);
        } catch (Exception e) {
            GroidCinematics.LOG.error("[delve] cannot read gear.json", e);
        }
        GroidCinematics.LOG.info("[delve] gear pool: {} items from the mods that are loaded", all.size());
        return all;
    }

    private static void add(JsonArray a, boolean armor) {
        for (JsonElement e : a) {
            JsonObject o = e.getAsJsonObject();
            ResourceLocation id = ResourceLocation.tryParse(o.get("id").getAsString());
            Item item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
            if (item == null || !ForgeRegistries.ITEMS.containsKey(id)) continue;                       // its mod is not loaded
            EquipmentSlot slot = !armor ? null : switch (o.get("slot").getAsString()) {
                case "head" -> EquipmentSlot.HEAD;
                case "chest" -> EquipmentSlot.CHEST;
                case "legs" -> EquipmentSlot.LEGS;
                default -> EquipmentSlot.FEET;
            };
            all.add(new Entry(item, o.get("tier").getAsInt(), armor ? "armor" : o.get("kind").getAsString(), slot));
        }
    }

    /** The tier of the pool item {@code id} (a namespaced item id), or -1 when it is not in the pool. */
    public static int tierOf(String id) {
        Entry e = entry(id);
        return e == null ? -1 : e.tier;
    }

    /** "melee", "ranged" or "armor" for the pool item {@code id}, "" when it is not in the pool. */
    public static String kindOf(String id) {
        Entry e = entry(id);
        return e == null ? "" : e.kind;
    }

    @Nullable
    private static Entry entry(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Item it = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
        if (it == null) return null;
        for (Entry e : all()) if (e.item == it) return e;
        return null;
    }

    /** A random item of {@code kind} ("melee", "ranged", "armor") at {@code tier} or the nearest tier that has one; empty if the pool has none. */
    public static ItemStack roll(String kind, int tier, RandomSource r) {
        for (int d = 0; d < 4; d++)
            for (int t : d == 0 ? new int[]{tier} : new int[]{tier - d, tier + d}) {
                List<Entry> l = new ArrayList<>();
                for (Entry e : all()) if (e.kind.equals(kind) && e.tier == t) l.add(e);
                if (!l.isEmpty()) return new ItemStack(l.get(r.nextInt(l.size())).item);
            }
        return ItemStack.EMPTY;
    }

    /** {@code s} as Apotheosis loot of {@code rarity} ("common" to "ancient"), or as it is when Apotheosis is missing or does not take the item. */
    public static ItemStack affix(ItemStack s, String rarity, RandomSource r) {
        if (s.isEmpty()) return s;
        try {
            if (!tried) {
                tried = true;
                Class<?> reg = Class.forName("dev.shadowsoffire.apotheosis.adventure.loot.RarityRegistry");
                Class<?> lr = Class.forName("dev.shadowsoffire.apotheosis.adventure.loot.LootRarity");
                rarities = reg.getField("INSTANCE").get(null);
                rarityOf = reg.getMethod("getValue", ResourceLocation.class);
                make = Class.forName("dev.shadowsoffire.apotheosis.adventure.loot.LootController").getMethod("createLootItem", ItemStack.class, lr, RandomSource.class);
            }
            if (make == null) return s;
            Object lr = rarityOf.invoke(rarities, new ResourceLocation("apotheosis", rarity));
            if (lr == null) return s;
            Object out = make.invoke(null, s, lr, r);
            return out instanceof ItemStack o && !o.isEmpty() ? o : s;
        } catch (Throwable t) {
            GroidCinematics.LOG.warn("[delve] Apotheosis loot unavailable ({}): gear stays plain", t.toString());
            make = null;
            return s;
        }
    }
}
