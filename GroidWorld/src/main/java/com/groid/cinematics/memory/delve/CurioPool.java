package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The delve's relics are the pack's own: artifacts and relics from every mod with curios, gathered by tools/gen_delve_curios.py (curios.json) for what suits a
 * run, rated by tier and tagged for synergies. They are worn in their own Curios slot, so their own effects do the work; the tags make boons and the rest of the build
 * count them. Run gear only: the journal returns the player's own curios at the end.
 */
public final class CurioPool {
    private CurioPool() {}

    /** One entry of curios.json. */
    record Entry(Item item, int tier, List<String> tags) {}

    private static Map<Item, Entry> all;

    private static synchronized Map<Item, Entry> all() {
        if (all != null) return all;
        all = new HashMap<>();
        try (var in = CurioPool.class.getResourceAsStream("/data/groidcinematics/memory/delve/curios.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (JsonElement e : root.getAsJsonArray("curios")) {
                JsonObject o = e.getAsJsonObject();
                ResourceLocation id = ResourceLocation.tryParse(o.get("id").getAsString());
                if (id == null || !ForgeRegistries.ITEMS.containsKey(id)) continue;                  // its mod is not loaded
                List<String> tags = new ArrayList<>();
                for (JsonElement t : o.getAsJsonArray("tags")) tags.add(t.getAsString());
                Item item = ForgeRegistries.ITEMS.getValue(id);
                all.put(item, new Entry(item, o.get("tier").getAsInt(), tags));
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[delve] cannot read curios.json", ex);
        }
        GroidCinematics.LOG.info("[delve] curio pool: {} items from the mods that are loaded", all.size());
        return all;
    }

    /** The synergy tags of a curio in the pool (none for anything else). */
    public static Set<String> tags(ItemStack s) {
        Entry e = s.isEmpty() ? null : all().get(s.getItem());
        return e == null ? Set.of() : Set.copyOf(e.tags);
    }

    public static int tierOf(ItemStack s) {
        Entry e = s.isEmpty() ? null : all().get(s.getItem());
        return e == null ? 1 : e.tier;
    }

    /**
     * A curio the player does not hold, near {@code want} (a rarity index: 0 common to 3 epic; tier 4 is the rare chance of one more step on an epic roll). Empty when the pool has
     * nothing left: a pack without those mods, or every one taken.
     */
    public static ItemStack roll(int want, ServerPlayer p, RandomSource r) {
        if (want >= 3 && r.nextInt(5) == 0) want = 4;
        List<Entry> pool = new ArrayList<>();
        List<ItemStack> worn = worn(p);
        for (Entry e : all().values()) {
            boolean has = p.getInventory().countItem(e.item) > 0;
            for (ItemStack w : worn) has |= w.getItem() == e.item;
            if (!has) pool.add(e);
        }
        int total = 0;
        int[] w = new int[pool.size()];
        for (int i = 0; i < w.length; i++) total += w[i] = Math.abs(pool.get(i).tier - want) == 0 ? 6 : Math.abs(pool.get(i).tier - want) == 1 ? 2 : 0;
        if (total <= 0) return ItemStack.EMPTY;
        int n = r.nextInt(total);
        for (int i = 0; i < w.length; i++) if ((n -= w[i]) < 0) return new ItemStack(pool.get(i).item);
        return ItemStack.EMPTY;
    }

    // ---- Curios (compile only: nothing here loads unless it is installed) ----

    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    /** What the player wears in Curios slots. */
    public static List<ItemStack> worn(Player p) {
        List<ItemStack> out = new ArrayList<>();
        if (!CURIOS) return out;
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> {
            var inv = h.getEquippedCurios();
            for (int i = 0; i < inv.getSlots(); i++) if (!inv.getStackInSlot(i).isEmpty()) out.add(inv.getStackInSlot(i));
        });
        return out;
    }

    /** Puts {@code s} in a free Curios slot that takes it; false when there is none (the caller gives it to the inventory). */
    public static boolean equip(Player p, ItemStack s) {
        if (!CURIOS) return false;
        return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).map(h -> {
            for (var e : h.getCurios().entrySet()) {
                var stacks = e.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    if (!stacks.getStackInSlot(i).isEmpty()) continue;
                    if (!top.theillusivec4.curios.api.CuriosApi.isStackValid(new top.theillusivec4.curios.api.SlotContext(e.getKey(), p, i, false, true), s)) continue;
                    stacks.setStackInSlot(i, s);
                    return true;
                }
            }
            return false;
        }).orElse(false);
    }

    /** Takes off the worn curios a class kit gave (tagged {@link Classes#KIT_TAG}); every other curio stays. */
    public static void removeKit(Player p) {
        if (!CURIOS) return;
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> {
            for (var e : h.getCurios().entrySet()) {
                var stacks = e.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack s = stacks.getStackInSlot(i);
                    if (!s.isEmpty() && s.hasTag() && s.getTag().getBoolean(Classes.KIT_TAG)) stacks.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        });
    }
}
