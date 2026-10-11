package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * "What's my armor / crit damage / dodge chance / evasion?": every attribute the game has (vanilla, Apothic Attributes, the skill tree, anything else registered) is found by the
 * words of its name, so no stat has to be listed by hand, and read live off the player. It also reads what they wear and hold: its enchantments, Apotheosis rarity and affixes,
 * and what the item itself adds to a stat ("what is my crit damage with this sword?").
 */
final class WispStats {
    private record Stat(Attribute attr, ResourceLocation id, Set<String> words) {}

    private static List<Stat> stats;
    private static final Map<String, String> ALIAS = new LinkedHashMap<>();

    static {
        String[][] a = {{"armor", "generic.armor"}, {"armour", "generic.armor"}, {"toughness", "generic.armor_toughness"}, {"health", "generic.max_health"}, {"hp", "generic.max_health"}, {"hearts", "generic.max_health"},
                {"damage", "generic.attack_damage"}, {"attack", "generic.attack_damage"}, {"strength", "generic.attack_damage"}, {"speed", "generic.movement_speed"}, {"knockback", "generic.attack_knockback"},
                {"luck", "generic.luck"}, {"dodge", "dodge_chance"}, {"crit", "crit_chance"}, {"lifesteal", "life_steal"}, {"reach", "reach_distance"}, {"range", "reach_distance"}};
        for (String[] x : a) ALIAS.put(x[0], x[1]);
    }

    private WispStats() {}

    private static String pretty(ResourceLocation id) {
        String p = id.getPath().replace("generic.", "").replace("player.", "").replace('.', ' ').replace('_', ' ');
        return p.trim();
    }

    private static synchronized List<Stat> stats() {
        if (stats != null) return stats;
        stats = new ArrayList<>();
        for (var e : ForgeRegistries.ATTRIBUTES.getEntries()) {
            ResourceLocation id = e.getKey().location();
            Set<String> w = new java.util.LinkedHashSet<>(WispTalk.tokens(pretty(id)));
            w.removeIf(x -> x.isEmpty());
            if (!w.isEmpty()) stats.add(new Stat(e.getValue(), id, w));
        }
        return stats;
    }

    /** The attribute a sentence asks about, or null. The one whose whole name is in it wins (longest first); a few plain words ("armor", "dodge", "health") stand for the usual one. */
    static Stat resolve(List<String> toks) {
        List<String> m = WispTalk.match(toks);
        Stat best = null;
        int bestN = 0;
        for (Stat s : stats()) {
            int n = 0;
            boolean all = true;
            for (String w : s.words) {
                boolean hit = false;
                for (String t : m) hit |= t.equals(w) || WispTalk.same(t, w);
                if (hit) n++;
                else all = false;
            }
            if (all && n > bestN) {
                best = s;
                bestN = n;
            }
        }
        if (best != null) return best;
        for (String t : m) {
            String path = ALIAS.get(t);
            if (path == null) continue;
            for (Stat s : stats()) if (s.id.getPath().equals(path) || s.id.getPath().endsWith("." + path) || s.id.getPath().equals(path.replace("generic.", ""))) return s;
        }
        return null;
    }

    /** Is this a question about their own stat? ("what's my armor", "how much crit damage do I have", "my dodge chance?") */
    static boolean asks(List<String> toks) {
        boolean mine = false;
        for (String t : toks) mine |= t.equals("my") || t.equals("me") || t.equals("i") || t.equals("im") || t.equals("mine");
        return mine && resolve(toks) != null;
    }

    private static String num(double v) {
        return Math.abs(v - Math.rint(v)) < 0.005 ? String.valueOf((long) Math.rint(v)) : String.format(Locale.ROOT, "%.2f", v);
    }

    /** "5%" for the fractions Apothic Attributes keeps as 0.05; the plain number for everything else (the game's own numbers, not guesses). */
    private static String show(Stat s, double v) {
        String p = s.id.getPath();
        boolean fraction = s.id.getNamespace().equals("attributeslib") && (p.contains("chance") || p.contains("steal") || p.contains("dodge") || p.contains("shred") || p.equals("crit_damage") || p.contains("healing") || p.contains("velocity") || p.contains("draw"));
        if (s.id.getNamespace().equals("minecraft") && p.contains("knockback_resistance")) fraction = true;
        return fraction ? num(v * 100) + "%" : num(v);
    }

    /** What the held or worn item itself adds to this stat (its attribute modifiers, Apotheosis affixes included), or null if nothing. */
    private static String adds(ItemStack st, EquipmentSlot slot, Stat s) {
        double add = 0, base = 0, total = 0;
        for (AttributeModifier mod : st.getAttributeModifiers(slot).get(s.attr)) {
            switch (mod.getOperation()) {
                case ADDITION -> add += mod.getAmount();
                case MULTIPLY_BASE -> base += mod.getAmount();
                default -> total += mod.getAmount();
            }
        }
        List<String> bits = new ArrayList<>();
        if (add != 0) bits.add((add > 0 ? "+" : "") + show(s, add));
        if (base != 0) bits.add((base > 0 ? "+" : "") + num(base * 100) + "%");
        if (total != 0) bits.add((total > 0 ? "+" : "") + num(total * 100) + "% more");
        return bits.isEmpty() ? null : String.join(", ", bits);
    }

    /** The slot a word names ("sword" -> main hand, "helmet" -> head), or null. */
    private static EquipmentSlot slotOf(List<String> toks) {
        for (String t : toks) switch (t) {
            case "helmet", "hat", "head", "cap" -> { return EquipmentSlot.HEAD; }
            case "chestplate", "chest", "armor", "armour", "plate", "tunic" -> { return EquipmentSlot.CHEST; }
            case "leggings", "legs", "pants" -> { return EquipmentSlot.LEGS; }
            case "boots", "shoes", "feet" -> { return EquipmentSlot.FEET; }
            case "shield", "offhand" -> { return EquipmentSlot.OFFHAND; }
            default -> { }
        }
        return null;
    }

    private static boolean mentionsItem(List<String> toks) {
        for (String t : toks) switch (t) {
            case "this", "that", "sword", "axe", "bow", "crossbow", "weapon", "pickaxe", "tool", "mace", "spear", "staff", "wand", "trident", "hammer", "blade", "dagger", "helmet", "chestplate", "leggings", "boots", "shield" -> { return true; }
            default -> { }
        }
        return false;
    }

    private static String name(ItemStack st) {
        return st.getHoverName().getString();
    }

    /** A stat: its value now, its base, and what the item they point at adds. */
    static List<String> report(ServerPlayer p, Stat s, List<String> toks) {
        AttributeInstance inst = p.getAttribute(s.attr);
        String label = pretty(s.id);
        if (inst == null) return List.of("I can't read " + label + " on you. It isn't something you have.");
        double v = inst.getValue(), b = inst.getBaseValue();
        String line = "Your " + label + " is " + show(s, v) + (Math.abs(v - b) > 0.0005 && b != 0 ? " (base " + show(s, b) + ")" : "") + ".";
        List<String> out = new ArrayList<>();
        out.add(line);
        if (mentionsItem(toks)) {
            EquipmentSlot slot = slotOf(toks);
            if (slot == null) slot = EquipmentSlot.MAINHAND;
            ItemStack st = p.getItemBySlot(slot);
            if (st.isEmpty()) out.add("You've nothing in your " + (slot == EquipmentSlot.MAINHAND ? "hand" : slot.getName()) + " right now, so that's without any item.");
            else {
                String a = adds(st, slot, s);
                out.set(0, "With " + name(st) + (slot == EquipmentSlot.MAINHAND ? " in hand" : " on") + ", your " + label + " is " + show(s, v) + ".");
                out.add(a == null ? "The " + name(st) + " itself adds nothing to it." : "The " + name(st) + " itself gives " + a + ".");
            }
        }
        return out;
    }

    /** "What are my stats": the ones that are not at their plain default, the usual first. */
    static List<String> summary(ServerPlayer p) {
        String[] usual = {"generic.max_health", "generic.armor", "generic.armor_toughness", "generic.attack_damage", "generic.attack_speed", "generic.movement_speed", "crit_chance", "crit_damage", "dodge_chance", "evasion", "blocking", "life_steal", "armor_pierce"};
        List<String> bits = new ArrayList<>();
        for (String path : usual)
            for (Stat s : stats()) {
                if (!(s.id.getPath().equals(path) || s.id.getPath().equals(path.replace("generic.", "")))) continue;
                AttributeInstance i = p.getAttribute(s.attr);
                if (i != null) bits.add(pretty(s.id) + " " + show(s, i.getValue()));
            }
        List<String> extra = new ArrayList<>();
        for (Stat s : stats()) {
            AttributeInstance i = p.getAttribute(s.attr);
            if (i == null || usual.length == 0) continue;
            boolean listed = false;
            for (String u : usual) listed |= s.id.getPath().equals(u) || s.id.getPath().equals(u.replace("generic.", ""));
            if (!listed && Math.abs(i.getValue() - i.getAttribute().getDefaultValue()) > 0.0005 && !s.id.getPath().contains("reach") && !s.id.getPath().contains("step")) extra.add(pretty(s.id) + " " + show(s, i.getValue()));
        }
        List<String> out = new ArrayList<>();
        out.add(String.join(", ", bits.subList(0, Math.min(8, bits.size()))) + ".");
        if (bits.size() > 8) out.add(String.join(", ", bits.subList(8, bits.size())) + ".");
        if (!extra.isEmpty()) out.add("Also: " + String.join(", ", extra.subList(0, Math.min(8, extra.size()))) + (extra.size() > 8 ? " and " + (extra.size() - 8) + " more" : "") + ".");
        return out;
    }

    // ---------------------------------------------------------------- what they wear and hold

    private static String romans(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    private static String prettyId(String id) {
        String p = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        p = p.substring(p.lastIndexOf('/') + 1).replace('_', ' ');
        return p;
    }

    /** One item: rarity and affixes (Apotheosis), enchantments, durability, and what it adds to stats. */
    static List<String> describe(ItemStack st, EquipmentSlot slot) {
        List<String> out = new ArrayList<>();
        StringBuilder head = new StringBuilder(name(st));
        CompoundTag tag = st.getTag();
        CompoundTag affix = tag != null && tag.contains("affix_data") ? tag.getCompound("affix_data") : null;
        if (affix != null && affix.contains("rarity")) head.append(" (").append(prettyId(affix.getString("rarity"))).append(")");
        if (st.isDamageableItem()) head.append(", ").append(st.getMaxDamage() - st.getDamageValue()).append("/").append(st.getMaxDamage()).append(" durability");
        out.add(head + ".");
        Map<Enchantment, Integer> ench = EnchantmentHelper.getEnchantments(st);
        if (!ench.isEmpty()) {
            List<String> e = new ArrayList<>();
            for (var x : ench.entrySet()) {
                var key = ForgeRegistries.ENCHANTMENTS.getKey(x.getKey());
                e.add((key == null ? "?" : prettyId(key.toString())) + " " + (x.getValue() > 1 || x.getKey().getMaxLevel() > 1 ? romans(x.getValue()) : "").trim());
            }
            out.add("Enchants: " + String.join(", ", e.subList(0, Math.min(8, e.size()))) + (e.size() > 8 ? " and " + (e.size() - 8) + " more" : "") + ".");
        }
        if (affix != null && affix.contains("affixes")) {
            List<String> a = new ArrayList<>();
            for (String k : affix.getCompound("affixes").getAllKeys()) a.add(prettyId(k));
            if (!a.isEmpty()) out.add("Affixes: " + String.join(", ", a.subList(0, Math.min(8, a.size()))) + (a.size() > 8 ? " and " + (a.size() - 8) + " more" : "") + ".");
        }
        List<String> mods = new ArrayList<>();
        for (var e : st.getAttributeModifiers(slot).entries()) {
            double amt = e.getValue().getAmount();
            var key = ForgeRegistries.ATTRIBUTES.getKey(e.getKey());
            if (key == null || amt == 0) continue;
            String val = switch (e.getValue().getOperation()) {
                case ADDITION -> (amt > 0 ? "+" : "") + num(amt);
                default -> (amt > 0 ? "+" : "") + num(amt * 100) + "%";
            };
            mods.add(val + " " + pretty(key));
        }
        if (!mods.isEmpty()) out.add("It gives " + String.join(", ", mods.subList(0, Math.min(8, mods.size()))) + (mods.size() > 8 ? " and " + (mods.size() - 8) + " more" : "") + ".");
        return out;
    }

    /** "What am I holding / wearing / what enchants are on this": the thing they point at, or all of what they wear. */
    static List<String> gear(ServerPlayer p, List<String> toks) {
        EquipmentSlot slot = slotOf(toks);
        boolean all = false;
        for (String t : toks) all |= t.equals("wearing") || t.equals("gear") || t.equals("equipped") || t.equals("armor") && toks.contains("my") && slot == EquipmentSlot.CHEST && !toks.contains("this") || t.equals("outfit") || t.equals("everything");
        if (slot == null && !all) slot = EquipmentSlot.MAINHAND;
        if (slot != null && !all) {
            ItemStack st = p.getItemBySlot(slot);
            if (st.isEmpty()) return List.of("There's nothing in your " + (slot == EquipmentSlot.MAINHAND ? "hand" : slot.getName()) + ".");
            return describe(st, slot);
        }
        List<String> out = new ArrayList<>();
        Map<String, EquipmentSlot> order = new LinkedHashMap<>();
        order.put("Head", EquipmentSlot.HEAD);
        order.put("Chest", EquipmentSlot.CHEST);
        order.put("Legs", EquipmentSlot.LEGS);
        order.put("Feet", EquipmentSlot.FEET);
        order.put("Hand", EquipmentSlot.MAINHAND);
        order.put("Off-hand", EquipmentSlot.OFFHAND);
        List<String> bits = new ArrayList<>();
        for (var e : order.entrySet()) {
            ItemStack st = p.getItemBySlot(e.getValue());
            if (st.isEmpty()) continue;
            CompoundTag t = st.getTag();
            String rarity = t != null && t.contains("affix_data") && t.getCompound("affix_data").contains("rarity") ? " (" + prettyId(t.getCompound("affix_data").getString("rarity")) + ")" : "";
            bits.add(e.getKey() + ": " + name(st) + rarity + (st.isEnchanted() ? ", enchanted" : ""));
        }
        if (bits.isEmpty()) return List.of("You're wearing nothing and holding nothing. Brave. Or recently dead.");
        for (int i = 0; i < bits.size(); i += 3) out.add(String.join("; ", bits.subList(i, Math.min(bits.size(), i + 3))) + ".");
        out.add("Ask 'what enchants are on this' about what's in your hand, or 'what's my armor' for a stat.");
        return out;
    }
}
