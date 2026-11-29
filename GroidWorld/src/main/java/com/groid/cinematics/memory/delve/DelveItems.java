package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The delve's items (art from the Hungry packs, docs/notices/NOTICE-hungry.txt): Fragments (the currency: heaps dropped by foes and picked up by walking over them, never
 * kept in the inventory), keys (an elite carries one: it opens a treasure vault) and runes (the mark of a boon's school over its pedestal). They exist only in a run:
 * the journal puts the player's own inventory back when it ends.
 */
public final class DelveItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, GroidCinematics.MOD_ID);
    private static final Map<String, RegistryObject<Item>> ALL = new LinkedHashMap<>();

    /** Fragments by value: a splinter, a cluster, a hoard. */
    public static final int[] VALUES = {25, 5, 1};
    private static final String[] FRAGMENTS = {"fragment_hoard", "fragment_cluster", "fragment"};
    private static final String[] KEYS = {"copper", "fire", "golden", "ice", "iron", "mythic", "stone", "wood"};
    private static final String[] RUNES = {"edge", "guard", "step", "spark", "mind", "tide", "curse", "blank"};

    static {
        reg("point", Rarity.RARE);
        reg("fragment", Rarity.COMMON);
        reg("fragment_cluster", Rarity.UNCOMMON);
        reg("fragment_hoard", Rarity.RARE);
        reg("ashes", Rarity.UNCOMMON);                                                    // the Memory Hall's Ashes, as heaps on an arena floor after a win (Hall.spoils)
        for (String k : KEYS) reg("delve_key_" + k, k.equals("mythic") ? Rarity.EPIC : Rarity.UNCOMMON);
        reg("rune_blank", Rarity.UNCOMMON);
        for (String n : icons()) reg(n, Rarity.UNCOMMON);                                  // the school emblems and every boon and curse motif (tools/gen_boon_icons.py)
    }

    private static com.google.gson.JsonObject runeIcons;

    private static synchronized com.google.gson.JsonObject runeIcons() {
        if (runeIcons == null) {
            try (var in = DelveItems.class.getResourceAsStream("/data/groidcinematics/memory/delve/rune_icons.json")) {
                runeIcons = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read rune_icons.json", e);
                runeIcons = new com.google.gson.JsonObject();
            }
        }
        return runeIcons;
    }

    private static java.util.List<String> icons() {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (runeIcons().has("icons")) for (var e : runeIcons().getAsJsonArray("icons")) out.add(e.getAsString());
        return out;
    }

    /** The icon item id (no namespace) of a boon ({@code curse} false) or a curse: its school's stone with the motif of what it does. */
    public static String iconOf(String id, boolean curse, String family) {
        var m = runeIcons().has(curse ? "curses" : "boons") ? runeIcons().getAsJsonObject(curse ? "curses" : "boons") : null;
        if (m != null && m.has(id)) return m.get(id).getAsString();
        return "rune_" + (family == null ? "blank" : family.toLowerCase(java.util.Locale.ROOT));
    }

    public static ItemStack boonIcon(Boon b) {
        return stack(iconOf(b.id(), false, b.family()));
    }

    public static ItemStack curseIcon(String id) {
        return stack(iconOf(id, true, "curse"));
    }

    private DelveItems() {}

    private static void reg(String id, Rarity r) {
        ALL.put(id, ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(64).rarity(r))));
    }

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
    }

    /** The icon of Points, what is kept between runs (an icon only: Points are never an item in the world). */
    public static Item point() {
        return ALL.get("point").get();
    }

    /** The stack of one Fragment item worth {@code value} (25, 5 or 1). */
    public static ItemStack fragment(int value) {
        for (int i = 0; i < VALUES.length; i++) if (VALUES[i] == value) return stack(FRAGMENTS[i]);
        return stack("fragment");
    }

    /** Worth of a Fragment item, 0 if {@code s} is not one. */
    public static int worth(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        if (id == null || !id.getNamespace().equals(GroidCinematics.MOD_ID)) return 0;
        for (int i = 0; i < FRAGMENTS.length; i++) if (id.getPath().equals(FRAGMENTS[i])) return VALUES[i];
        return 0;
    }

    /** The key of a room set (its look: copper for the Copper Works, golden for the Labyrinth...). */
    public static ItemStack key(String theme) {
        String k = switch (theme) {
            case "copper" -> "copper";
            case "asterion", "tomb" -> "golden";
            case "archaion", "magnetic" -> "iron";
            case "frozen" -> "ice";
            case "stone_labyrinth" -> "stone";
            case "toxic", "sanctum" -> "fire";
            default -> "wood";
        };
        return stack("delve_key_" + k);
    }

    public static boolean isKey(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        return id != null && id.getNamespace().equals(GroidCinematics.MOD_ID) && id.getPath().startsWith("delve_key_");
    }

    /** The rune of a boon family ("Edge", "Guard"...); the curse rune for a curse; blank otherwise. */
    public static ItemStack rune(String family) {
        String f = family == null ? "blank" : family.toLowerCase(java.util.Locale.ROOT);
        for (String r : RUNES) if (r.equals(f)) return stack("rune_" + r);
        return stack("rune_blank");
    }

    /** One heap of the Memory Hall's Ashes (picked up by walking over it, never kept: Hall.spoils). */
    public static ItemStack ashes() {
        return stack("ashes");
    }

    public static boolean isAshes(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        return id != null && id.getNamespace().equals(GroidCinematics.MOD_ID) && id.getPath().equals("ashes");
    }

    private static ItemStack stack(String id) {
        RegistryObject<Item> o = ALL.get(id);
        return o == null ? ItemStack.EMPTY : new ItemStack(o.get());
    }
}
