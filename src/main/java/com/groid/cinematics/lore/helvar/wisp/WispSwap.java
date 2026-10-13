package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The quick-swap ("wisp enderpearl", "wisp food", "switch to my sword"): it puts what they named into their hand. A bare noun is enough while they are
 * talking to it, so long as it is short and not a fetch ("bring me food" is a fetch). If the hotbar already holds it, it just selects it; otherwise it
 * trades the held stack for it out of the pack.
 */
final class WispSwap {
    private WispSwap() {}

    /** A named kind of thing it will reach for, and how to spot the first one it finds. */
    private record Alias(String label, java.util.function.Predicate<ItemStack> test) {}

    private static final Map<String, Alias> ALIASES = new LinkedHashMap<>();

    static {
        alias("food", "food", ItemStack::isEdible);
        alias("eat", "food", ItemStack::isEdible);
        alias("snack", "food", ItemStack::isEdible);
        alias("enderpearl", "ender pearl", s -> s.is(Items.ENDER_PEARL));
        alias("ender pearl", "ender pearl", s -> s.is(Items.ENDER_PEARL));
        alias("pearl", "ender pearl", s -> s.is(Items.ENDER_PEARL));
        alias("water", "water bucket", s -> s.is(Items.WATER_BUCKET));
        alias("water bucket", "water bucket", s -> s.is(Items.WATER_BUCKET));
        alias("gapple", "golden apple", s -> s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE));
        alias("golden apple", "golden apple", s -> s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE));
        alias("totem", "totem", s -> s.is(Items.TOTEM_OF_UNDYING));
        alias("sword", "sword", s -> name(s).contains("sword") || name(s).contains("blade") || name(s).contains("katana") || name(s).contains("saber"));
        alias("blade", "sword", s -> name(s).contains("sword") || name(s).contains("blade"));
        alias("pickaxe", "pickaxe", s -> name(s).contains("pickaxe") || name(s).contains("pick"));
        alias("pick", "pickaxe", s -> name(s).contains("pickaxe") || name(s).contains("pick"));
        alias("axe", "axe", s -> (name(s).contains("axe") && !name(s).contains("pickaxe")) || name(s).contains("hatchet"));
        alias("shovel", "shovel", s -> name(s).contains("shovel") || name(s).contains("spade"));
        alias("hoe", "hoe", s -> name(s).contains("hoe"));
        alias("bow", "bow", s -> s.is(Items.BOW) || s.is(Items.CROSSBOW) || name(s).contains("bow"));
        alias("shield", "shield", s -> s.is(Items.SHIELD) || name(s).contains("shield"));
        alias("torch", "torch", s -> s.is(Items.TORCH) || s.is(Items.SOUL_TORCH) || name(s).contains("torch"));
        alias("potion", "potion", s -> name(s).contains("potion") || name(s).contains("potion"));
        alias("arrow", "arrows", s -> s.is(Items.ARROW) || s.is(Items.SPECTRAL_ARROW) || name(s).contains("arrow"));
        alias("arrows", "arrows", s -> s.is(Items.ARROW) || s.is(Items.SPECTRAL_ARROW) || name(s).contains("arrow"));
        alias("block", "blocks", s -> s.getItem() instanceof BlockItem);
        alias("blocks", "blocks", s -> s.getItem() instanceof BlockItem);
        alias("bucket", "bucket", s -> name(s).contains("bucket"));
        alias("rocket", "firework", s -> name(s).contains("rocket") || name(s).contains("firework"));
        alias("firework", "firework", s -> name(s).contains("firework") || name(s).contains("rocket"));
    }

    private static void alias(String key, String label, java.util.function.Predicate<ItemStack> test) {
        ALIASES.put(key, new Alias(label, test));
    }

    private static String name(ItemStack s) {
        return s.getHoverName().getString().toLowerCase(Locale.ROOT);
    }

    /** What a swap request found: the slot to reach into ({@code -1} if the label is known but they carry none), and what to call it. */
    record Match(int slot, String label) {}

    /** Words that mean "put it in my hand" rather than "fetch me it". */
    private static final List<String> VERBS = List.of("switch", "swap", "equip", "wield", "hold", "hotbar", "select", "pull", "ready");
    private static final List<String> FILLER = List.of("wisp", "wispy", "the", "a", "an", "my", "me", "to", "into", "some", "please", "pls", "plz", "your", "you", "hand", "item", "one");
    private static final List<String> FETCH = List.of("bring", "get", "fetch", "give", "grab", "find", "need", "want", "hand me");
    private static final List<String> ASK = List.of("what", "which", "where", "when", "why", "who", "how", "is", "are", "does", "do", "can", "should");

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    /** The content words of a swap request, or null if the sentence is plainly something else (a fetch, a question, or too long). */
    private static List<String> content(String text) {
        List<String> t = WispTalk.tokens(text);
        for (String k : t) if (FETCH.contains(k) || ASK.contains(k)) return null;
        List<String> out = new ArrayList<>();
        for (String k : t) if (!FILLER.contains(k) && !VERBS.contains(k)) out.add(k);
        return out.size() > 3 ? null : out;
    }

    /** Does this look like a swap, and can it be resolved (to a slot, or to a known thing they simply lack)? */
    static Match match(ServerPlayer p, String text) {
        List<String> words = content(text);
        if (words == null || words.isEmpty()) return null;
        String key = String.join(" ", words);
        Alias a = ALIASES.get(key);
        if (a == null && words.size() > 1) a = ALIASES.get(norm(key));
        if (a != null) return new Match(slotFor(p, a.test()), a.label());
        if (key.length() < 3) return null;
        // any carried thing whose name or id carries every content word ("wisp pickaxe of doom", "wisp ancient sword")
        for (int i = 0; i < p.getInventory().items.size(); i++) {
            ItemStack s = p.getInventory().items.get(i);
            if (s.isEmpty()) continue;
            String hay = norm(name(s) + " " + net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem()));
            boolean all = true;
            for (String w : words) all &= hay.contains(norm(w));
            if (all) return new Match(i, s.getHoverName().getString());
        }
        return null;
    }

    /** May this sentence be a swap, at all? (Short, and either a swap verb or a bare thing they carry or a known alias.) */
    static boolean asks(ServerPlayer p, String text) {
        List<String> raw = WispTalk.tokens(text);
        int words = 0;
        for (String k : raw) if (!"wisp".equals(k) && !"wispy".equals(k)) words++;
        if (words > 4) return false;
        return match(p, text) != null;
    }

    private static int slotFor(ServerPlayer p, java.util.function.Predicate<ItemStack> test) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.items.size(); i++) if (test.test(inv.items.get(i))) return i;
        return -1;
    }

    /** Put it in their hand (selecting a hotbar slot, or trading the held stack for a pack one). */
    static List<String> swap(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        Match m = match(p, text);
        if (m == null) return null;
        List<String> out = new ArrayList<>();
        if (m.slot() < 0) {
            out.add(WispLines.say(p, "swap_none", "item", m.label()));
            return out;
        }
        Inventory inv = p.getInventory();
        if (m.slot() == inv.selected) {                                          // already in hand
            out.add(WispLines.say(p, "swap_held", "item", m.label()));
            return out;
        }
        if (m.slot() < 9) {                                                       // hotbar: just take it out
            inv.selected = m.slot();
        } else {                                                                 // pack: trade places with what they hold
            ItemStack held = inv.items.get(inv.selected);
            inv.items.set(inv.selected, inv.items.get(m.slot()));
            inv.items.set(m.slot(), held);
        }
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        p.containerMenu.broadcastChanges();
        p.stopUsingItem();
        if (w != null) w.emote(Wisp.NOD);
        out.add(WispLines.say(p, "swap_ok", "item", m.label()));
        return out;
    }
}
