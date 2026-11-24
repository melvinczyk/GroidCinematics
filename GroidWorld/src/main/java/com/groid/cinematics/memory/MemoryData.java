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

    private static JsonObject tierOf(OrbTier tier) {
        if (rewards == null) rewards = load("rewards.json");
        return rewards.has(tier.id) ? rewards.getAsJsonObject(tier.id) : new JsonObject();
    }

    /** The first item of an entry that is installed, or null. */
    private static Item item(JsonObject o) {
        for (JsonElement e : o.getAsJsonArray("items")) {
            ResourceLocation id = new ResourceLocation(e.getAsString());
            if (ForgeRegistries.ITEMS.containsKey(id)) return ForgeRegistries.ITEMS.getValue(id);
        }
        return null;
    }

    /** The reward for a clear of a Trial or the Labyrinth: the table at Pact 0; the Unquiet orb doubles counts and rolls the first entry again. */
    static List<ItemStack> reward(OrbTier tier, boolean unquiet, RandomSource rnd) {
        List<ItemStack> out = new ArrayList<>();
        JsonArray a = tierOf(tier).has("table") ? tierOf(tier).getAsJsonArray("table") : new JsonArray();
        for (int i = 0; i < a.size(); i++) {
            JsonObject o = a.get(i).getAsJsonObject();
            if (o.has("minPact") || o.has("minRating")) continue;
            int rolls = unquiet && i == 0 ? 2 : 1;
            for (int r = 0; r < rolls; r++) roll(o, unquiet, rnd, out);
        }
        return out;
    }

    /**
     * A delve's payout (docs/delve/OVERHAUL.md section 9): the tier's table read as a 40-point run, scaled by {@code scale} (paid points / 40; Unquiet is already in the points), entries gated by
     * {@code pact}, bent by the orb's {@code facet}. A chance entry gets one roll per whole 40 points (at least one).
     */
    static List<ItemStack> reward(OrbTier tier, double scale, int pact, int rating, @javax.annotation.Nullable com.groid.cinematics.memory.delve.Facet facet, RandomSource rnd) {
        List<ItemStack> out = new ArrayList<>();
        JsonArray a = tierOf(tier).has("table") ? tierOf(tier).getAsJsonArray("table") : new JsonArray();
        for (JsonElement e : a) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("minPact") && pact < o.get("minPact").getAsInt()) continue;
            if (o.has("minRating") && rating < o.get("minRating").getAsInt()) continue;   // a rating band: orbs found farther out pay more of their rung
            Item it = item(o);
            if (it == null) continue;
            String cat = o.get("cat").getAsString();
            double bent = facet == null ? 1 : facet.payout(cat);
            int min = o.get("min").getAsInt(), max = o.get("max").getAsInt();
            double chance = o.get("chance").getAsDouble();
            int n;
            if (chance >= 1.0) n = (int) Math.round((min + rnd.nextInt(max - min + 1)) * scale * bent);
            else {
                n = 0;
                int rolls = Math.max(1, (int) scale) * (facet != null && cat.equals("sigil") ? facet.sigilRolls() : 1);
                for (int r = 0; r < rolls; r++) if (rnd.nextDouble() < chance) n += min + rnd.nextInt(max - min + 1);
            }
            while (n > 0) {
                int c = Math.min(n, new ItemStack(it).getMaxStackSize());
                out.add(new ItemStack(it, c));
                n -= c;
            }
        }
        return out;
    }

    /**
     * A Memory Hall boss's first win (docs/ENDGAME.md section 2): the orb's {@code boss} table, socket items (Reinforced Gem Slate, the Sigil of Elevation from the hardest).
     * Unquiet doubles the counts.
     */
    static List<ItemStack> bossReward(OrbTier tier, boolean unquiet, RandomSource rnd) {
        List<ItemStack> out = new ArrayList<>();
        JsonObject t = tierOf(tier);
        if (!t.has("boss")) return out;
        for (JsonElement e : t.getAsJsonArray("boss")) roll(e.getAsJsonObject(), unquiet, rnd, out);
        return out;
    }

    /** Pure: how many gems a bank of {@code paid} points buys. */
    public static int gemCount(int paid) {
        return paid / 30;
    }

    /** Pure: the chance a clear gives an orb back (Pact 3 and above: 10%, 5% more a Pact). */
    public static double orbBack(int pact) {
        return pact < 3 ? 0 : 0.10 + 0.05 * (pact - 3);
    }

    private static final String[] GEMS = {"core/ballast", "core/brawlers", "core/breach", "core/combatant", "core/guardian", "core/lightning", "core/lunar", "core/samurai", "core/slipstream", "core/solar",
            "core/splendor", "core/tyrannical", "core/warlord", "overworld/earth", "overworld/royalty", "the_nether/blood_lord", "the_nether/inferno", "the_end/endersurge", "the_end/mageslayer"};
    private static final String[] RISE = {"rare", "epic", "mythic", "ancient"};

    /**
     * {@code n} Apotheosis gems at the tier's rarity ({@code up}: a step higher), a socket's worth of progress in the overworld. Built from the tags 7.3.5 reads ({@code gem},
     * {@code affix_data.rarity}): skipped when Apotheosis is not installed.
     */
    static List<ItemStack> gems(OrbTier tier, int n, boolean up, RandomSource rnd) {
        List<ItemStack> out = new ArrayList<>();
        ResourceLocation id = new ResourceLocation("apotheosis", "gem");
        if (n <= 0 || !ForgeRegistries.ITEMS.containsKey(id)) return out;
        String rarity = tierOf(tier).has("gem") ? tierOf(tier).get("gem").getAsString() : "rare";
        if (up) for (int i = 0; i < RISE.length - 1; i++) if (RISE[i].equals(rarity)) {
            rarity = RISE[i + 1];
            break;
        }
        for (int i = 0; i < n; i++) {
            ItemStack s = new ItemStack(ForgeRegistries.ITEMS.getValue(id));
            s.getOrCreateTag().putString("gem", "apotheosis:" + GEMS[rnd.nextInt(GEMS.length)]);
            net.minecraft.nbt.CompoundTag af = new net.minecraft.nbt.CompoundTag();
            af.putString("rarity", "apotheosis:" + rarity);
            s.getOrCreateTag().put("affix_data", af);
            out.add(s);
        }
        return out;
    }

    private static void roll(JsonObject o, boolean unquiet, RandomSource rnd, List<ItemStack> out) {
        Item it = item(o);
        if (it == null) return;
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
