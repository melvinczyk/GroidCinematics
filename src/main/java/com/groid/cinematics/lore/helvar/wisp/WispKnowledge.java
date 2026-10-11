package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What the Wisp knows about the game, read from the game itself, so it is right for every mod in the pack: what a mob drops (its loot table, rolled), what
 * drops an item and which chests have it, where a mob spawns (biomes, and structures like the fortress), what an enchantment does, what an item is used for,
 * how tough a mob is. "What does a blaze drop", "what drops ender pearls", "where do axolotls spawn", "what does mending do", "what is slime used for",
 * "how much health does the warden have", "how do I get netherite".
 */
final class WispKnowledge {
    private WispKnowledge() {}

    private static final int ROLLS = 40, REVERSE_ROLLS = 12, CHEST_ROLLS = 8;

    static List<String> answer(ServerLevel level, ServerPlayer p, String text) {
        for (WispAsk.Question q : WispAsk.read(text)) {
            List<String> out = answer(level, p, q.ask(), q.what());
            if (out != null) return out;
        }
        return null;
    }

    private static List<String> answer(ServerLevel level, ServerPlayer p, WispAsk.Ask ask, String what) {
        switch (ask) {
            case DROPS -> {
                EntityType<?> e = entity(what);
                return e == null ? null : drops(level, p, e);
            }
            case SPAWN -> {
                EntityType<?> e = entity(what);
                return e == null ? null : spawns(level, e);
            }
            case MOB -> {
                EntityType<?> e = entity(what);
                return e == null ? null : mob(e);
            }
            case ENCHANT -> {
                Enchantment en = enchantment(what);
                return en == null ? null : enchant(en);
            }
            case USES -> {
                Item it = item(what);
                return it == null ? null : uses(level, it);
            }
            case SOURCE, HOWGET -> {
                Item it = item(what);
                if (it == null) {                                                  // "where do I find a blaze" is about the mob
                    EntityType<?> mob = entity(what);
                    return mob == null ? null : spawns(level, mob);
                }
                return sources(level, p, it, ask == WispAsk.Ask.HOWGET);
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- names

    private static String unplural(String w) {
        return switch (w) {
            case "endermen" -> "enderman";
            case "wolves" -> "wolf";
            case "silverfish", "sheep", "fish", "cod", "salmon" -> w;
            case "piglins" -> "piglin";
            default -> w.endsWith("ies") ? w.substring(0, w.length() - 3) + "y" : w.endsWith("es") && (w.endsWith("ches") || w.endsWith("shes") || w.endsWith("xes")) ? w.substring(0, w.length() - 2)
                    : w.endsWith("s") && !w.endsWith("ss") && w.length() > 3 ? w.substring(0, w.length() - 1) : w;
        };
    }

    private static String words(String s) {
        StringBuilder b = new StringBuilder();
        for (String w : s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim().split("\\s+")) if (!w.isEmpty()) b.append(b.length() == 0 ? "" : " ").append(unplural(w));
        return b.toString();
    }

    /** The mob a phrase names: its name in the game ("Wither Skeleton"), or its id ("wither_skeleton"); the shortest such name wins. */
    static EntityType<?> entity(String phrase) {
        String q = words(phrase);
        if (q.isEmpty()) return null;
        EntityType<?> best = null;
        int bestLen = Integer.MAX_VALUE;
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES) {
            if (!DefaultAttributes.hasSupplier(type)) continue;                  // living things only
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            String name = words(type.getDescription().getString()), path = words(id.getPath().replace('_', ' '));
            boolean exact = name.equals(q) || path.equals(q);
            if (exact || (" " + name + " ").contains(" " + q + " ") || (" " + path + " ").contains(" " + q + " ")) {
                int len = exact ? -1 : name.length();
                if (id.getNamespace().equals("minecraft")) len -= 1;              // a tie goes to the vanilla one
                if (len < bestLen) {
                    bestLen = len;
                    best = type;
                }
            }
        }
        return best;
    }

    static Item item(String phrase) {
        String q = words(phrase).replaceAll("^(?:a|an|some|the|my|more) ", "");
        if (q.isEmpty()) return null;
        Item best = null;
        int bestLen = Integer.MAX_VALUE;
        for (Item it : ForgeRegistries.ITEMS) {
            if (it == net.minecraft.world.item.Items.AIR) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(it);
            String name = words(WispItems.name(it)), path = words(id.getPath().replace('_', ' '));
            boolean exact = name.equals(q) || path.equals(q);
            if (exact || (" " + name).contains(" " + q)) {                       // a whole word, or the start of one ("slime" is a Slimeball before a Slime Block)
                int len = exact ? -1 : name.length() + (name.startsWith(q) ? 0 : 3) + ((" " + name + " ").contains(" " + q + " ") ? 0 : -2);
                if (id.getNamespace().equals("minecraft")) len -= 1;
                if (len < bestLen) {
                    bestLen = len;
                    best = it;
                }
            }
        }
        return best;
    }

    static Enchantment enchantment(String phrase) {
        String q = words(phrase).replaceAll(" (?:enchant|enchantment|book)$", "");
        for (Enchantment e : ForgeRegistries.ENCHANTMENTS) {
            String name = words(Component.translatable(e.getDescriptionId()).getString()), path = words(ForgeRegistries.ENCHANTMENTS.getKey(e).getPath().replace('_', ' '));
            if (name.equals(q) || path.equals(q)) return e;
        }
        return null;
    }

    private static String name(EntityType<?> t) {
        return t.getDescription().getString();
    }

    private static String often(int hits, int rolls) {
        double f = hits / (double) rolls;
        return f > 0.95 ? "always" : f > 0.6 ? "usually" : f > 0.25 ? "sometimes" : "rarely";
    }

    // ---------------------------------------------------------------- loot

    private record Drop(Item item, int hits, int min, int max) {}

    /** What killing one gives, from {@code rolls} rolls of its loot table as if {@code p} killed it. */
    private static List<Drop> roll(ServerLevel level, ServerPlayer p, EntityType<?> type, int rolls) {
        List<Drop> out = new ArrayList<>();
        Entity e;
        try {
            e = type.create(level);
        } catch (Throwable t) {
            return out;
        }
        if (e == null) return out;
        try {
            e.setPos(p.getX(), p.getY(), p.getZ());
            LootTable table = level.getServer().getLootData().getLootTable(type.getDefaultLootTable());
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, e).withParameter(LootContextParams.ORIGIN, p.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(p)).withOptionalParameter(LootContextParams.KILLER_ENTITY, p)
                    .withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, p).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, p).withLuck(p.getLuck()).create(LootContextParamSets.ENTITY);
            Map<Item, int[]> seen = new LinkedHashMap<>();                        // hits, min, max
            for (int i = 0; i < rolls; i++) {
                Map<Item, Integer> once = new HashMap<>();
                for (ItemStack s : table.getRandomItems(params)) if (!s.isEmpty()) once.merge(s.getItem(), s.getCount(), Integer::sum);
                for (var x : once.entrySet()) {
                    int[] h = seen.computeIfAbsent(x.getKey(), k -> new int[]{0, Integer.MAX_VALUE, 0});
                    h[0]++;
                    h[1] = Math.min(h[1], x.getValue());
                    h[2] = Math.max(h[2], x.getValue());
                }
            }
            for (var x : seen.entrySet()) out.add(new Drop(x.getKey(), x.getValue()[0], x.getValue()[1], x.getValue()[2]));
        } catch (Throwable ignored) {
        } finally {
            e.discard();
        }
        out.sort((a, b) -> b.hits - a.hits);
        return out;
    }

    private static List<String> drops(ServerLevel level, ServerPlayer p, EntityType<?> type) {
        List<Drop> d = roll(level, p, type, ROLLS);
        if (d.isEmpty()) return WispMind.L(name(type) + " doesn't drop anything I know of. Just experience, if that.");
        List<String> bits = new ArrayList<>();
        for (Drop x : d.subList(0, Math.min(5, d.size())))
            bits.add(WispItems.name(x.item) + (x.max > 1 ? " (" + (x.min == x.max ? x.min : x.min + "-" + x.max) + ")" : "") + (x.hits < ROLLS ? ", " + often(x.hits, ROLLS) : ""));
        return WispMind.L(name(type) + " drops: " + String.join("; ", bits) + ".", d.size() > 5 ? "And a few rarer things. Looting helps." : null);
    }

    private static Map<Item, List<String>> byMob, byChest;
    private static Map<Item, List<String>> mobAcc, chestAcc;
    private static java.util.Iterator<EntityType<?>> mobsLeft;
    private static java.util.Iterator<ResourceLocation> chestsLeft;
    private static long startAt = -1;
    /** Server-thread time it may spend on this per tick (ns): it never shows as lag. */
    private static final long BUDGET = 3_000_000L;

    /**
     * Every mob's drops and every chest's loot, item by item, so "what drops X" can be answered. Rolled a little each tick (a few milliseconds at most), starting a
     * minute after the server is up and finished well before anyone asks; loot can only be rolled on the server thread, so it never runs all at once.
     */
    static void warm(net.minecraft.server.MinecraftServer server) {
        if (byMob != null) return;
        ServerLevel level = server.overworld();
        if (startAt < 0) startAt = level.getGameTime() + 20 * 60;
        if (level.getGameTime() < startAt) return;
        if (mobsLeft == null) {
            mobAcc = new HashMap<>();
            chestAcc = new HashMap<>();
            mobsLeft = new ArrayList<>(ForgeRegistries.ENTITY_TYPES.getValues()).iterator();
            chestsLeft = new ArrayList<>(server.getLootData().getKeys(LootDataType.TABLE)).iterator();
        }
        ServerPlayer killer = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        long until = System.nanoTime() + BUDGET;
        while (System.nanoTime() < until && mobsLeft.hasNext()) {
            EntityType<?> type = mobsLeft.next();
            if (!DefaultAttributes.hasSupplier(type) || type.getCategory() == MobCategory.MISC && !ForgeRegistries.ENTITY_TYPES.getKey(type).getPath().contains("golem")) continue;
            for (Drop d : roll(level, killer, type, REVERSE_ROLLS)) mobAcc.computeIfAbsent(d.item, k -> new ArrayList<>()).add(name(type));
        }
        while (System.nanoTime() < until && !mobsLeft.hasNext() && chestsLeft.hasNext()) {
            ResourceLocation id = chestsLeft.next();
            if (!id.getPath().startsWith("chests/")) continue;
            try {
                LootTable table = server.getLootData().getLootTable(id);
                LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, killer.position()).withOptionalParameter(LootContextParams.THIS_ENTITY, killer).create(LootContextParamSets.CHEST);
                String where = id.getPath().substring(7).replace("/", " ").replace('_', ' ');
                java.util.Set<Item> got = new java.util.HashSet<>();
                for (int i = 0; i < CHEST_ROLLS; i++) for (ItemStack st : table.getRandomItems(params)) if (!st.isEmpty()) got.add(st.getItem());
                for (Item it : got) chestAcc.computeIfAbsent(it, k -> new ArrayList<>()).add(where);
            } catch (Throwable ignored) {
            }
        }
        if (!mobsLeft.hasNext() && !chestsLeft.hasNext()) {
            byMob = mobAcc;
            byChest = chestAcc;
            mobAcc = chestAcc = null;
        }
    }

    private static String some(List<String> l, int n) {
        List<String> u = new ArrayList<>(new java.util.LinkedHashSet<>(l));
        if (u.size() <= n) return String.join(", ", u);
        return String.join(", ", u.subList(0, n)) + " and " + (u.size() - n) + " more";
    }

    private static List<String> sources(ServerLevel level, ServerPlayer p, Item it, boolean how) {
        String name = WispItems.name(it);
        List<String> out = new ArrayList<>();
        if (how) {
            List<String> recipe = WispHelp.recipe(level, p, "how do i craft " + name);
            if (recipe != null && !recipe.isEmpty() && !recipe.get(0).startsWith("Which item") && !recipe.get(0).contains("may be dropped")) out.addAll(recipe.subList(0, Math.min(2, recipe.size())));
        }
        if (byMob == null) {                                                          // still learning (the first minutes after the server starts)
            out.add("I'm still learning what drops what. Ask me again in a minute.");
            return out;
        }
        List<String> mobs = byMob.getOrDefault(it, List.of()), chests = byChest.getOrDefault(it, List.of());
        if (!mobs.isEmpty()) out.add(name + " drops from: " + some(mobs, 4) + ".");
        if (!chests.isEmpty()) out.add("Found in chests: " + some(chests, 3) + ".");
        if (out.isEmpty()) {
            if (it instanceof net.minecraft.world.item.BlockItem) return WispMind.L(name + " is a block. Find it in the world and mine it, or craft it if there's a recipe.");
            return WispMind.L("I don't know where " + name + " comes from. Maybe a machine, a trade, or a mod's own way.");
        }
        return out;
    }

    // ---------------------------------------------------------------- spawning

    private static String biomeName(ResourceLocation id) {
        String key = "biome." + id.getNamespace() + "." + id.getPath();
        String s = Component.translatable(key).getString();
        return s.equals(key) ? id.getPath().replace('_', ' ') : s;
    }

    private static List<String> spawns(ServerLevel level, EntityType<?> type) {
        List<String> biomes = new ArrayList<>(), structures = new ArrayList<>();
        var reg = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (var e : reg.entrySet()) {
            MobSpawnSettings s = e.getValue().getMobSettings();
            boolean in = false;
            for (MobCategory c : MobCategory.values()) for (MobSpawnSettings.SpawnerData d : s.getMobs(c).unwrap()) in |= d.type == type;
            if (in) biomes.add(biomeName(e.getKey().location()));
        }
        var sreg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (var e : sreg.entrySet()) {
            Structure st = e.getValue();
            boolean in = false;
            for (var o : st.spawnOverrides().values()) for (MobSpawnSettings.SpawnerData d : o.spawns().unwrap()) in |= d.type == type;
            if (in) structures.add(e.getKey().location().getPath().replace('_', ' '));
        }
        String n = name(type);
        if (biomes.isEmpty() && structures.isEmpty()) return WispMind.L(n + " doesn't spawn on its own anywhere I can see. It's made, summoned, or comes with a structure or an event.");
        List<String> out = new ArrayList<>();
        if (!biomes.isEmpty()) out.add(n + " spawns in " + (biomes.size() > 6 ? biomes.size() + " biomes, like " + some(biomes, 4) : some(biomes, 6)) + ".");
        if (!structures.isEmpty()) out.add((biomes.isEmpty() ? n + " spawns in: " : "And in: ") + some(structures, 4) + ".");
        if (type.getCategory() == MobCategory.MONSTER) out.add("In the dark, like most monsters.");
        return out;
    }

    // ---------------------------------------------------------------- mobs, enchantments, uses

    private static List<String> mob(EntityType<?> type) {
        var sup = DefaultAttributes.getSupplier((EntityType<? extends net.minecraft.world.entity.LivingEntity>) type);
        double hp = sup.hasAttribute(Attributes.MAX_HEALTH) ? sup.getBaseValue(Attributes.MAX_HEALTH) : 0, dmg = sup.hasAttribute(Attributes.ATTACK_DAMAGE) ? sup.getBaseValue(Attributes.ATTACK_DAMAGE) : 0,
                armor = sup.hasAttribute(Attributes.ARMOR) ? sup.getBaseValue(Attributes.ARMOR) : 0;
        String kind = switch (type.getCategory()) {
            case MONSTER -> "hostile";
            case CREATURE, AMBIENT, WATER_AMBIENT, AXOLOTLS -> "harmless, mostly";
            case WATER_CREATURE, UNDERGROUND_WATER_CREATURE -> "a water creature";
            default -> "neither here nor there";
        };
        String n = name(type);
        String line = n + ": " + fmt(hp) + " health (" + fmt(hp / 2) + " hearts)" + (dmg > 0 ? ", hits for about " + fmt(dmg) + " on Normal" : "") + (armor > 0 ? ", " + fmt(armor) + " armour" : "") + ". It's " + kind + ".";
        return WispMind.L(line, hp >= 200 ? "That's boss numbers. Bring friends. And food." : hp >= 60 ? "Tough. Don't fight it hungry." : null);
    }

    private static String fmt(double v) {
        return v == Math.floor(v) ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    private static List<String> enchant(Enchantment e) {
        String n = Component.translatable(e.getDescriptionId()).getString(), key = e.getDescriptionId() + ".desc";
        String desc = Component.translatable(key).getString();
        List<String> out = new ArrayList<>();
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(e);
        String known = id != null && id.getNamespace().equals("minecraft") ? VANILLA.get(id.getPath()) : null;
        out.add(!desc.equals(key) ? n + ": " + desc : known != null ? n + ": " + known : n + " goes on " + e.category.name().toLowerCase(Locale.ROOT).replace('_', ' ') + " items.");
        out.add("Up to level " + e.getMaxLevel() + "." + (e.isCurse() ? " It's a curse. Don't." : "") + (e.isTreasureOnly() ? " You won't get it at a table: books from loot or trades only." : ""));
        return out;
    }

    /** What the vanilla enchantments do, for a server with no description mod. */
    private static final Map<String, String> VANILLA = Map.ofEntries(Map.entry("protection", "less damage from almost everything."), Map.entry("fire_protection", "less fire damage, and you burn for less time."),
            Map.entry("feather_falling", "less fall damage."), Map.entry("blast_protection", "less damage and knockback from explosions."), Map.entry("projectile_protection", "less damage from arrows and other projectiles."),
            Map.entry("respiration", "you can hold your breath longer underwater."), Map.entry("aqua_affinity", "you mine at normal speed underwater."), Map.entry("thorns", "whatever hits you gets hurt back."),
            Map.entry("depth_strider", "you walk faster underwater."), Map.entry("frost_walker", "water freezes into ice under your feet."), Map.entry("binding_curse", "it won't come off until you die."),
            Map.entry("soul_speed", "you run faster on soul sand and soul soil."), Map.entry("swift_sneak", "you sneak faster."), Map.entry("sharpness", "more melee damage."), Map.entry("smite", "more damage to the undead. His, mostly."),
            Map.entry("bane_of_arthropods", "more damage to spiders, bees and other bugs."), Map.entry("knockback", "hits knock things further back."), Map.entry("fire_aspect", "hits set things on fire."),
            Map.entry("looting", "more drops from mobs you kill."), Map.entry("sweeping", "stronger sweeping attacks."), Map.entry("efficiency", "you mine faster."), Map.entry("silk_touch", "blocks drop themselves, not what's in them."),
            Map.entry("unbreaking", "it lasts longer."), Map.entry("fortune", "more drops from ores and crops."), Map.entry("power", "more arrow damage."), Map.entry("punch", "arrows knock things further back."),
            Map.entry("flame", "arrows set things on fire."), Map.entry("infinity", "one arrow in your pack lasts forever."), Map.entry("luck_of_the_sea", "better fishing loot."), Map.entry("lure", "fish bite sooner."),
            Map.entry("loyalty", "your thrown trident comes back."), Map.entry("impaling", "more trident damage to sea creatures."), Map.entry("riptide", "throwing the trident in water or rain launches you with it."),
            Map.entry("channeling", "a thrown trident calls lightning in a storm."), Map.entry("multishot", "your crossbow fires three arrows at once."), Map.entry("quick_charge", "your crossbow loads faster."),
            Map.entry("piercing", "arrows go through several targets."), Map.entry("mending", "experience you pick up repairs it."), Map.entry("vanishing_curse", "it disappears when you die."));

    private static List<String> uses(ServerLevel level, Item it) {
        ItemStack probe = new ItemStack(it);
        java.util.LinkedHashSet<String> made = new java.util.LinkedHashSet<>();
        for (Recipe<?> r : level.getRecipeManager().getRecipes()) {
            boolean uses = false;
            for (Ingredient in : r.getIngredients()) if (!in.isEmpty() && in.test(probe)) {
                uses = true;
                break;
            }
            if (!uses) continue;
            ItemStack out = r.getResultItem(level.registryAccess());
            if (!out.isEmpty() && out.getItem() != it) made.add(out.getHoverName().getString());
        }
        String n = WispItems.name(it);
        if (made.isEmpty()) return WispMind.L("I don't know of any recipe that uses " + n + ". It might be for a machine, a trade, or just for keeping.");
        return WispMind.L(n + " goes into " + made.size() + (made.size() == 1 ? " recipe: " : " recipes, like: ") + some(new ArrayList<>(made), 5) + ".");
    }
}
