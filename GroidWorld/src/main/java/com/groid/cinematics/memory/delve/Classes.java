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
    public record Cls(String id, String name, String lean, String desc, Map<String, String> armour, List<String> items, Boon passive, Boon mastery, String icon, String parent, List<String> curios, List<String> evolve, List<Branch> alts) {
        /** The Remembrance unlock that opens this class ("" for the Warrior). */
        public String unlock() {
            if (!parent.isEmpty()) return "mastery_" + parent + "_2";                // a variant opens with its class's second mastery
            return id.equals(WARRIOR) ? "" : "class_" + id;
        }

        /** The weapon path {@code i}: 0 is the class's own, then its two alternatives. */
        public List<String> path(int i) {
            return i <= 0 || i > alts.size() ? evolve : alts.get(i - 1).evolve();
        }

        /** How many paths a player with these unlocks may choose from: the class's own, one more, and a third after the class's first trial. */
        public int paths(java.util.Set<String> owned) {
            return Math.min(1 + alts.size(), owned.contains("trial_" + base() + "_1") ? 3 : 2);
        }

        /** The class whose mastery and clear counts this one earns: itself, or the class it varies. */
        public String base() {
            return parent.isEmpty() ? id : parent;
        }
    }

    /** One alternative weapon path: its two forms. */
    public record Branch(String name, List<String> evolve) {}

    public static final String WARRIOR = "warrior";
    private static List<Cls> all;

    private Classes() {}

    public static synchronized List<Cls> all() {
        if (all == null) {
            all = new ArrayList<>();
            try (var in = Classes.class.getResourceAsStream("/data/groidcinematics/memory/delve/classes.json")) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                Map<String, com.google.gson.JsonArray> branches = new LinkedHashMap<>();
                for (JsonElement e : root.getAsJsonArray("classes")) if (e.getAsJsonObject().has("branches")) branches.put(e.getAsJsonObject().get("id").getAsString(), e.getAsJsonObject().getAsJsonArray("branches"));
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
                    Boon mastery = null;
                    if (o.has("mastery")) {
                        JsonObject m = new JsonObject();
                        m.addProperty("id", "mastery_" + o.get("id").getAsString());
                        m.addProperty("name", o.get("name").getAsString() + " mastery");
                        m.addProperty("family", "Class");
                        m.addProperty("desc", "mastery");
                        m.add("fx", o.get("mastery"));
                        mastery = DelveData.boonOf(m);
                    }
                    List<Branch> alts = new ArrayList<>();
                    com.google.gson.JsonArray ba = branches.get(o.has("parent") ? o.get("parent").getAsString() : o.get("id").getAsString());
                    if (ba != null) for (JsonElement b : ba) alts.add(new Branch(b.getAsJsonObject().get("name").getAsString(), strings(b.getAsJsonObject(), "evolve")));
                    all.add(new Cls(o.get("id").getAsString(), o.get("name").getAsString(), o.get("lean").getAsString(), o.get("desc").getAsString(), armour, items,
                            DelveData.boonOf(boon), mastery, o.get("icon").getAsString(), o.has("parent") ? o.get("parent").getAsString() : "", strings(kit, "curios"), strings(o, "evolve"), alts));
                }
            } catch (Exception e) {
                GroidCinematics.LOG.error("[delve] cannot read classes.json", e);
            }
        }
        return all;
    }

    private static List<String> strings(JsonObject o, String k) {
        List<String> out = new ArrayList<>();
        if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) out.add(e.getAsString());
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

    /** NBT flag on every stack a class kit hands out: a class change takes back exactly these, never the run's own gear. */
    public static final String KIT_TAG = "groid_kit";

    /** Takes the previous kit back and gives {@code c}'s. Only kit stacks are touched (gear picks, shop buys, boon items and the rest of the run's gear stay). */
    public static void equip(ServerPlayer p, Cls c) {
        equip(p, c, "");
    }

    /** As above; {@code sig}: a namespaced item id to carry as the signature weapon instead of the kit's (the armory), "" the kit's. */
    public static void equip(ServerPlayer p, Cls c, String sig) {
        takeKit(p);
        var inv = p.getInventory();
        for (Map.Entry<String, String> e : c.armour().entrySet()) {
            ItemStack s = kit(stack(e.getValue()));
            if (s.isEmpty()) continue;
            EquipmentSlot slot = switch (e.getKey()) {
                case "head" -> EquipmentSlot.HEAD;
                case "chest" -> EquipmentSlot.CHEST;
                case "legs" -> EquipmentSlot.LEGS;
                case "feet" -> EquipmentSlot.FEET;
                default -> EquipmentSlot.OFFHAND;
            };
            ItemStack worn = p.getItemBySlot(slot);
            if (!worn.isEmpty()) {                                                          // never two sets: whatever stands in the slot goes to the pack, the class's piece is worn
                p.setItemSlot(slot, ItemStack.EMPTY);
                give(p, worn);
            }
            p.setItemSlot(slot, s);
        }
        boolean first = true;
        for (String i : c.items()) {
            ItemStack s = kit(stack(first && !sig.isEmpty() ? sig : i));
            if (s.isEmpty() && first && !sig.isEmpty()) s = kit(stack(i));                  // an armory weapon whose mod is gone: the kit's own, never an empty first slot
            first = false;
            if (!s.isEmpty()) give(p, s);
        }
        inv.selected = 0;
        for (String k : c.curios()) {                                                   // real accessories, worn from the start: their tags count for synergies
            ItemStack s = kit(stack(k));
            if (!s.isEmpty() && !CurioPool.equip(p, s)) give(p, s);
        }
        p.inventoryMenu.broadcastChanges();
    }

    private static ItemStack kit(ItemStack s) {
        if (!s.isEmpty()) s.getOrCreateTag().putBoolean(KIT_TAG, true);
        return s;
    }

    private static boolean isKit(ItemStack s) {
        return !s.isEmpty() && s.hasTag() && s.getTag().getBoolean(KIT_TAG);
    }

    /** Hotbar first (so the signature weapon sits in slot 1 on a fresh run), then the rest of the pack, then at the player's feet: never lost. */
    private static void give(ServerPlayer p, ItemStack s) {
        var inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).isEmpty()) {
                inv.setItem(i, s);
                return;
            }
        }
        if (!inv.add(s)) p.drop(s, false);
    }

    /** Removes the stacks a kit gave (inventory, armour, offhand, worn curios). */
    static void takeKit(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (isKit(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
        CurioPool.removeKit(p);
    }

    /** The default signature weapon's id (no count). */
    public static String signature(Cls c) {
        return c.items().isEmpty() ? "" : c.items().get(0).split("\\*")[0];
    }

    /** Weapons from the armory the player may start with in place of {@code c}'s own: low-tier ones of the same kind, found in earlier runs. */
    public static List<String> armoryFor(Cls c, java.util.Set<String> armory) {
        String own = signature(c), kind = GearPool.kindOf(own);
        List<String> out = new ArrayList<>();
        for (String id : armory) {
            int tier = GearPool.tierOf(id);
            if (!id.equals(own) && tier >= 1 && tier <= 2 && GearPool.kindOf(id).equals(kind) && !stack(id).isEmpty()) out.add(id);
        }
        return out;
    }

    /**
     * A guardian has fallen: the signature weapon {@code from} becomes the next form on the chosen path (docs/delve/ROGUELIKE.md, delve/ROGUELIKE.md), made Apotheosis loot of a rarity that grows with
     * the step (a step higher after the class's second trial). Only if the player still carries the weapon it replaces. Answers the new stack, or empty.
     */
    public static ItemStack evolve(ServerPlayer p, Cls c, int path, int step, String from, boolean boost, net.minecraft.util.RandomSource r) {
        List<String> forms = c == null ? List.of() : c.path(path);
        if (step >= forms.size()) return ItemStack.EMPTY;
        ItemStack next = stack(forms.get(step));
        if (next.isEmpty()) return ItemStack.EMPTY;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            ResourceLocation id = s.isEmpty() ? null : ForgeRegistries.ITEMS.getKey(s.getItem());
            if (id == null || !id.toString().equals(from)) continue;
            String[] rar = boost ? new String[]{"epic", "mythic"} : new String[]{"rare", "epic"};
            ItemStack up = GearPool.affix(next, rar[Math.min(step, 1)], r);
            inv.setItem(i, up);
            p.inventoryMenu.broadcastChanges();
            return up;
        }
        return ItemStack.EMPTY;
    }

    /**
     * Armour progression: the class's worn kit tempers with its weapon. Each guardian ({@code step} 0, 1, ...) lifts every worn kit piece to a rarer Apotheosis form
     * (rare, then epic; one rank higher after the class's second trial), so the set a class starts with is the set it ends in.
     */
    public static void temper(ServerPlayer p, int step, boolean boost, net.minecraft.util.RandomSource r) {
        String[] rar = boost ? new String[]{"epic", "mythic"} : new String[]{"rare", "epic"};
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = p.getItemBySlot(slot);
            if (!isKit(s)) continue;
            ItemStack up = GearPool.affix(s.copy(), rar[Math.min(step, 1)], r);
            if (up != s) p.setItemSlot(slot, kit(up));
        }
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
