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
 * talking to it, so long as it is short and not a fetch ("bring me food" is a fetch). It only ever trades places: the named stack comes to hand and
 * whatever was in hand takes its slot, whether it was in the pack or elsewhere on the hotbar. Nothing is ever spent, dropped or overwritten.
 */
final class WispSwap {
    private WispSwap() {}

    /** A named kind of thing it will reach for, how to spot the first one it finds, and whether it belongs in the off hand (a totem). */
    private record Alias(String label, java.util.function.Predicate<ItemStack> test, boolean offhand) {}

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
        alias("totem", "totem", s -> s.is(Items.TOTEM_OF_UNDYING), true);               // it goes to the off hand, where it can save them
        alias("sword", "sword", WispSwap::weapon);
        alias("blade", "sword", WispSwap::weapon);
        alias("weapon", "weapon", WispSwap::weapon);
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
        alias(key, label, test, false);
    }

    private static void alias(String key, String label, java.util.function.Predicate<ItemStack> test, boolean offhand) {
        ALIASES.put(key, new Alias(label, test, offhand));
    }

    private static String name(ItemStack s) {
        return s.getHoverName().getString().toLowerCase(Locale.ROOT);
    }

    /** Anything that would serve as a hand weapon: "sword" reaches for a scythe, a spear, a greatsword, whatever is the nearest thing to one. */
    private static boolean weapon(ItemStack s) {
        String n = name(s);
        return n.contains("sword") || n.contains("blade") || n.contains("katana") || n.contains("saber") || n.contains("sabre")
                || n.contains("scythe") || n.contains("glaive") || n.contains("halberd") || n.contains("rapier")
                || n.contains("cleaver") || n.contains("spear") || n.contains("trident") || n.contains("mace");
    }

    /** What a swap request found: the slot to reach into ({@code -1} if the label is known but they carry none), what to call it, and whether it goes to the off hand. */
    record Match(int slot, String label, boolean offhand) {}

    /** The off hand is not a numbered slot: this means it is already wearing it. */
    private static final int WEARING = -2;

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

    /** Words a speech model or a quick typist gives for the things they swap to: "pearl" as "purl", "gapple" as "gaple", "totem" as "toten". */
    private static final Map<String, String> SLIPS = Map.ofEntries(Map.entry("purl", "pearl"), Map.entry("pearls", "pearl"), Map.entry("peril", "pearl"), Map.entry("pearl's", "pearl"), Map.entry("ender pearls", "pearl"),
            Map.entry("gaple", "gapple"), Map.entry("food's", "food"), Map.entry("foot", "food"), Map.entry("fool", "food"),
            Map.entry("toten", "totem"), Map.entry("totum", "totem"), Map.entry("totems", "totem"), Map.entry("potion's", "potion"), Map.entry("potions", "potion"), Map.entry("portion", "potion"), Map.entry("motion", "potion"),
            Map.entry("swords", "sword"), Map.entry("sord", "sword"), Map.entry("soared", "sword"), Map.entry("sheild", "shield"), Map.entry("shields", "shield"), Map.entry("shiled", "shield"), Map.entry("bows", "bow"),
            Map.entry("axes", "axe"), Map.entry("ax", "axe"), Map.entry("picks", "pickaxe"), Map.entry("pickax", "pickaxe"), Map.entry("heal potion", "potion"), Map.entry("healing potion", "potion"), Map.entry("health potion", "potion"),
            Map.entry("bucket's", "bucket"), Map.entry("buckets", "bucket"), Map.entry("rockets", "rocket"), Map.entry("fireworks", "firework"), Map.entry("torches", "torch"));

    /** The alias a slip of one of its words reaches ("sheild" is "shield", "enderpearl" misspelt), or null: one word, or two joined, never a short word nor a real unrelated one. */
    private static Alias fuzzy(List<String> words) {
        String key = String.join(" ", words), joined = norm(key);
        String s = SLIPS.get(key);
        if (s == null) s = SLIPS.get(joined);
        if (s != null) return ALIASES.get(s);
        if (joined.length() < 5) return null;
        Alias best = null;
        int bestD = 99;
        for (var e : ALIASES.entrySet()) {
            String k = norm(e.getKey());
            if (k.length() < 5 || k.charAt(0) != joined.charAt(0)) continue;
            int d = WispBattleTalk.edit(joined, k);
            if (d <= (k.length() >= 8 ? 2 : 1) && d < bestD) {
                bestD = d;
                best = e.getValue();
            }
        }
        return best;
    }

    /** Does this look like a swap, and can it be resolved (to a slot, or to a known thing they simply lack)? */
    static Match match(ServerPlayer p, String text) {
        List<String> words = content(text);
        if (words == null || words.isEmpty()) return null;
        String key = String.join(" ", words);
        Alias a = ALIASES.get(key);
        if (a == null && words.size() > 1) a = ALIASES.get(norm(key));
        if (a == null) a = fuzzy(words);
        if (a != null) {
            if (a.offhand()) {                                                       // a totem belongs in the off hand, where it can save them
                if (a.test().test(p.getInventory().offhand.get(0))) return new Match(WEARING, a.label(), true);
                return new Match(slotFor(p, a.test()), a.label(), true);
            }
            return new Match(slotFor(p, a.test()), a.label(), false);
        }
        if (key.length() < 3) return null;
        // any carried thing whose name or id carries every content word ("wisp pickaxe of doom", "wisp ancient sword")
        for (int i = 0; i < p.getInventory().items.size(); i++) {
            ItemStack s = p.getInventory().items.get(i);
            if (s.isEmpty()) continue;
            String hay = norm(name(s) + " " + net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem()));
            boolean all = true;
            for (String w : words) all &= hay.contains(norm(w));
            if (all) return new Match(i, s.getHoverName().getString(), false);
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

    /** Put it in their hand, trading places with what is there: never spent, never dropped. */
    static List<String> swap(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        Match m = match(p, text);
        if (m == null) return null;
        boolean battle = WispBattle.on(p);
        List<String> out = new ArrayList<>();
        Inventory inv = p.getInventory();
        if (m.offhand()) {                                                      // a totem: traded with whatever is in the off hand
            if (m.slot() == WEARING) {                                          // already wearing it
                out.add(WispLines.say(p, battle ? "battle_swap_held" : "swap_held", "item", m.label()));
                return out;
            }
            if (m.slot() < 0) {
                out.add(WispLines.say(p, "swap_none", "item", m.label()));
                return out;
            }
            ItemStack want = inv.items.get(m.slot());                           // the totem comes to the off hand; the off-hand thing takes its slot
            inv.items.set(m.slot(), inv.offhand.get(0));
            inv.offhand.set(0, want);
        } else {
            if (m.slot() < 0) {
                out.add(WispLines.say(p, "swap_none", "item", m.label()));
                return out;
            }
            if (m.slot() == inv.selected) {                                     // already in hand
                out.add(WispLines.say(p, battle ? "battle_swap_held" : "swap_held", "item", m.label()));
                return out;
            }
            // trade places, always: the named stack comes to hand, the held stack takes its slot exactly. Both survive even if one is empty.
            ItemStack held = inv.items.get(inv.selected);
            inv.items.set(inv.selected, inv.items.get(m.slot()));
            inv.items.set(m.slot(), held);
        }
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        p.containerMenu.broadcastChanges();
        p.stopUsingItem();
        if (w != null) {
            w.emote(Wisp.NOD);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, w.getX(), w.getY() + 0.4, w.getZ(), 8, 0.25, 0.25, 0.25, 0.02);     // the little puff: the thing is already in their hand
        }
        out.add(WispLines.say(p, battle ? "battle_swap_ok" : "swap_ok", "item", m.label()));
        return out;
    }
}
