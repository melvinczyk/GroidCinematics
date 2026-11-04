package com.groid.cinematics.memory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The memory's tables (data/groidcinematics/memory/trials.json and rewards.json), read from the jar once. */
public final class MemoryData {
    public record Trial(ResourceLocation boss, double health, double damage) {}

    private static JsonObject trials, rewards;

    private MemoryData() {}

    private static JsonObject load(String name) {
        try (var in = MemoryData.class.getResourceAsStream("/data/groidcinematics/memory/" + name)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            GroidCinematics.LOG.error("[memory] cannot read {}", name, e);
            return new JsonObject();
        }
    }

    /** A trial boss for {@code tier} that is installed, or null. */
    public static Trial trial(OrbTier tier, RandomSource rnd) {
        if (trials == null) trials = load("trials.json");
        List<Trial> ok = new ArrayList<>();
        JsonArray a = trials.has(tier.id) ? trials.getAsJsonArray(tier.id) : new JsonArray();
        for (JsonElement e : a) {
            JsonObject o = e.getAsJsonObject();
            ResourceLocation id = new ResourceLocation(o.get("boss").getAsString());
            if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) ok.add(new Trial(id, o.get("health").getAsDouble(), o.get("damage").getAsDouble()));
        }
        return ok.isEmpty() ? null : ok.get(rnd.nextInt(ok.size()));
    }

    /** The reward for a clear: items that are installed only; the Unquiet orb doubles counts and rolls the first entry again. */
    static List<ItemStack> reward(OrbTier tier, boolean unquiet, RandomSource rnd) {
        if (rewards == null) rewards = load("rewards.json");
        List<ItemStack> out = new ArrayList<>();
        JsonArray a = rewards.has(tier.id) ? rewards.getAsJsonArray(tier.id) : new JsonArray();
        for (int i = 0; i < a.size(); i++) {
            int rolls = unquiet && i == 0 ? 2 : 1;
            for (int r = 0; r < rolls; r++) roll(a.get(i).getAsJsonObject(), unquiet, rnd, out);
        }
        return out;
    }

    /**
     * A delve's payout: the tier's table read as a 40-point run, scaled by {@code scale} (paid points / 40; Unquiet is already in the points). A
     * chance entry gets one roll per whole 40 points (at least one).
     */
    static List<ItemStack> reward(OrbTier tier, double scale, RandomSource rnd) {
        if (rewards == null) rewards = load("rewards.json");
        List<ItemStack> out = new ArrayList<>();
        JsonArray a = rewards.has(tier.id) ? rewards.getAsJsonArray(tier.id) : new JsonArray();
        for (JsonElement e : a) {
            JsonObject o = e.getAsJsonObject();
            ResourceLocation id = new ResourceLocation(o.get("item").getAsString());
            Item it = ForgeRegistries.ITEMS.getValue(id);
            if (it == null || !ForgeRegistries.ITEMS.containsKey(id)) continue;
            int min = o.get("min").getAsInt(), max = o.get("max").getAsInt();
            double chance = o.get("chance").getAsDouble();
            int n;
            if (chance >= 1.0) n = (int) Math.round((min + rnd.nextInt(max - min + 1)) * scale);
            else {
                n = 0;
                for (int r = 0, rolls = Math.max(1, (int) scale); r < rolls; r++) if (rnd.nextDouble() < chance) n += min + rnd.nextInt(max - min + 1);
            }
            while (n > 0) {
                int c = Math.min(n, new ItemStack(it).getMaxStackSize());
                out.add(new ItemStack(it, c));
                n -= c;
            }
        }
        return out;
    }

    private static void roll(JsonObject o, boolean unquiet, RandomSource rnd, List<ItemStack> out) {
        ResourceLocation id = new ResourceLocation(o.get("item").getAsString());
        Item it = ForgeRegistries.ITEMS.getValue(id);
        if (it == null || !ForgeRegistries.ITEMS.containsKey(id)) {
            GroidCinematics.LOG.warn("[memory] reward item {} is not installed; skipped", id);
            return;
        }
        if (rnd.nextDouble() >= o.get("chance").getAsDouble()) return;
        int min = o.get("min").getAsInt(), max = o.get("max").getAsInt();
        int n = (min + rnd.nextInt(max - min + 1)) * (unquiet ? 2 : 1);
        while (n > 0) {
            int c = Math.min(n, new ItemStack(it).getMaxStackSize());
            out.add(new ItemStack(it, c));
            n -= c;
        }
    }
}
