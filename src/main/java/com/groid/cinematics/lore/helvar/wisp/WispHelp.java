package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small helpful things it does for a player, beyond warning them: <b>timers and reminders</b> ("remind me in 10 minutes to eat", "set a timer for 90 seconds", "what timers do I
 * have", "cancel my timers"), <b>recipes</b> ("how do I craft an iron pickaxe", "can I make a lantern": what it takes, and what they have of it), and the unprompted
 * <b>nudges</b> that save a bad moment (a tool nearly broken, an empty stomach with no food on them). Timers are kept in the player's data and survive logging out (they go
 * off when the player is next here, if they fell due while away).
 */
public final class WispHelp {
    private static final String TIMERS = "GroidWispTimers";
    private static final int MAX_TIMERS = 6;
    private static final Pattern WHEN = Pattern.compile("\\b(?:in|for|after)\\s+(an?|one|two|three|four|five|six|seven|eight|nine|ten|fifteen|twenty|thirty|forty|forty five|sixty|\\d+(?:\\.\\d+)?)\\s*(seconds?|secs?|s|minutes?|mins?|m|hours?|hrs?|h|days?|ingame days?|minecraft days?)\\b");
    private static final Map<String, Integer> NUM = Map.ofEntries(Map.entry("a", 1), Map.entry("an", 1), Map.entry("one", 1), Map.entry("two", 2), Map.entry("three", 3), Map.entry("four", 4), Map.entry("five", 5),
            Map.entry("six", 6), Map.entry("seven", 7), Map.entry("eight", 8), Map.entry("nine", 9), Map.entry("ten", 10), Map.entry("fifteen", 15), Map.entry("twenty", 20), Map.entry("thirty", 30),
            Map.entry("forty", 40), Map.entry("forty five", 45), Map.entry("sixty", 60));
    private static final Set<String> STOP = Set.of("wisp", "how", "do", "i", "can", "make", "craft", "a", "an", "the", "some", "recipe", "recipes", "for", "to", "what", "need", "needed", "ingredients", "build", "create",
            "me", "my", "you", "does", "it", "take", "is", "are", "of", "need", "needs", "requires", "require", "crafting", "get", "give", "tell", "show", "please", "pls", "would", "could", "will", "new", "i'd", "id");

    private WispHelp() {}

    // ---------------------------------------------------------------- timers

    /** What they asked for in the sentence, or null if they gave no time: the seconds, and the words to say when it is up ("" for a plain timer). */
    static long[] parseWhen(String text, String[] what) {
        String t = text.toLowerCase(Locale.ROOT).replace("’", "'");
        Matcher m = WHEN.matcher(t);
        if (!m.find()) {
            Matcher h = Pattern.compile("\\b(half an hour|an hour and a half)\\b").matcher(t);
            if (!h.find()) return null;
            what[0] = reminderText(t.replace(h.group(), " "));
            return new long[]{h.group().startsWith("half") ? 1800 : 5400};
        }
        String n = m.group(1), u = m.group(2);
        double v = NUM.containsKey(n) ? NUM.get(n) : Double.parseDouble(n);
        double mult = u.startsWith("s") ? 1 : u.startsWith("m") && !u.startsWith("minecraft") ? 60 : u.startsWith("h") ? 3600 : 1200;        // a day is 20 minutes
        what[0] = reminderText(t.substring(0, m.start()) + " " + t.substring(m.end()));
        return new long[]{Math.max(1, Math.min(Math.round(v * mult), 3600L * 24))};
    }

    /** "remind me to eat" -> "eat": what is left of the sentence once the timer words are taken out. */
    private static String reminderText(String s) {
        String t = s.replaceAll("\\b(wisp|please|pls|set|a|an|the|timer|alarm|countdown|remind me|remind|wake me|tell me|ping me|let me know|nudge me|call me|of|for|up)\\b", " ").replaceAll("\\s+", " ").trim();
        t = t.replaceAll("^(to|about|that|when|it'?s time to)\\s+", "").trim();
        return t.length() > 80 ? t.substring(0, 80) : t;
    }

    /** {@code text}: what they said. Sets a timer, lists them or cancels them. */
    static List<String> timer(ServerLevel level, ServerPlayer p, String text) {
        String t = text.toLowerCase(Locale.ROOT);
        long now = clock(p);
        ListTag all = p.getPersistentData().getList(TIMERS, Tag.TAG_COMPOUND);
        if (t.contains("cancel") || t.contains("clear") || t.contains("delete") || t.contains("remove") || t.contains("stop the timer") || t.contains("forget the timer")) {
            int n = all.size();
            p.getPersistentData().remove(TIMERS);
            return List.of(n == 0 ? "No timers to cancel." : n == 1 ? "Cancelled. No more timers." : "Cancelled all " + n + " timers.");
        }
        String[] what = {""};
        long[] when = parseWhen(text, what);
        if (when == null) {
            if (all.isEmpty()) return List.of("No timers running. Say 'remind me in 10 minutes to eat' or 'set a timer for 90 seconds'.");
            List<String> out = new ArrayList<>();
            for (int i = 0; i < all.size(); i++) {
                CompoundTag c = all.getCompound(i);
                long left = Math.max(0, (c.getLong("Due") - now) / 20);
                String w = c.getString("Text");
                out.add((w.isEmpty() ? "Timer" : "'" + w + "'") + ": " + span(left) + " left.");
            }
            return out;
        }
        if (all.size() >= MAX_TIMERS) return List.of("That's " + MAX_TIMERS + " timers already. Say 'cancel my timers' first, or wait for one to go off.");
        CompoundTag c = new CompoundTag();
        c.putLong("Due", now + when[0] * 20);
        c.putString("Text", what[0]);
        all.add(c);
        p.getPersistentData().put(TIMERS, all);
        String w = what[0].isEmpty() ? "" : " to " + what[0];
        return List.of(what[0].isEmpty() ? "Timer set: " + span(when[0]) + "." : "Okay. I'll remind you" + w + " in " + span(when[0]) + ".");
    }

    private static long clock(ServerPlayer p) {
        return p.getServer().overworld().getGameTime();
    }

    static String span(long secs) {
        if (secs < 90) return secs + (secs == 1 ? " second" : " seconds");
        long m = Math.round(secs / 60.0);
        if (m < 90) return m + (m == 1 ? " minute" : " minutes");
        long h = Math.round(secs / 3600.0);
        return h + (h == 1 ? " hour" : " hours");
    }

    /** Once a second: any timer that has fallen due goes off. It always comes for one, however quiet it was asked to be. */
    static void timers(ServerLevel level, ServerPlayer p) {
        ListTag all = p.getPersistentData().getList(TIMERS, Tag.TAG_COMPOUND);
        if (all.isEmpty()) return;
        long now = clock(p);
        for (int i = all.size() - 1; i >= 0; i--) {
            CompoundTag c = all.getCompound(i);
            if (c.getLong("Due") > now) continue;
            String w = c.getString("Text");
            all.remove(i);
            p.getPersistentData().put(TIMERS, all);
            Wisp wisp = Wisps.summonQuick(level, p);
            String line = w.isEmpty() ? "Time's up!" : "Time to " + w + "!";
            level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.get(), SoundSource.NEUTRAL, 1.0F, 1.5F);
            if (wisp != null) wisp.tell(line, true);
            else p.sendSystemMessage(net.minecraft.network.chat.Component.literal("[Wisp] " + line));
            return;                                                                    // one at a time: the next goes off next second
        }
    }

    // ---------------------------------------------------------------- recipes

    /** The item a sentence is about: the registry entry that answers to all its words with the fewest to spare, or null. */
    static Item itemIn(String text) {
        List<String> q = new ArrayList<>();
        for (String t : WispTalk.tokens(text)) if (!STOP.contains(t) && t.length() >= 2) q.add(t);
        if (q.isEmpty()) return null;
        Item best = null;
        int score = Integer.MAX_VALUE;
        for (Item it : ForgeRegistries.ITEMS) {
            if (it == net.minecraft.world.item.Items.AIR || !WispItems.matches(it, q)) continue;
            int x = WispItems.extra(it, q);
            if (x < score) {
                score = x;
                best = it;
            }
        }
        return best;
    }

    /** How to make what they asked about, and how much of it they have. */
    static List<String> recipe(ServerLevel level, ServerPlayer p, String text) {
        Item want = itemIn(text);
        if (want == null) return List.of("Which item? Say 'how do I craft an iron pickaxe'.");
        String name = WispItems.name(want);
        for (CraftingRecipe r : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack out = r.getResultItem(level.registryAccess());
            if (out.isEmpty() || out.getItem() != want) continue;
            Map<String, int[]> need = new LinkedHashMap<>();
            Map<String, Ingredient> by = new LinkedHashMap<>();
            for (Ingredient ing : r.getIngredients()) {
                if (ing.isEmpty()) continue;
                String key = label(ing);
                need.computeIfAbsent(key, k -> new int[1])[0]++;
                by.putIfAbsent(key, ing);
            }
            List<String> parts = new ArrayList<>(), have = new ArrayList<>();
            boolean all = true;
            for (var e : need.entrySet()) {
                int n = e.getValue()[0], got = count(p, by.get(e.getKey()));
                parts.add(n + " " + e.getKey());
                have.add(Math.min(got, n) + "/" + n + " " + e.getKey());
                all &= got >= n;
            }
            String shape = r instanceof net.minecraft.world.item.crafting.ShapedRecipe ? "Crafting table (shaped): " : "Crafting (shapeless): ";
            List<String> reply = new ArrayList<>();
            reply.add(shape + String.join(", ", parts) + (out.getCount() > 1 ? " -> makes " + out.getCount() : "") + ".");
            reply.add(all ? "You have everything for it." : "You have: " + String.join(", ", have) + ".");
            return reply;
        }
        for (var type : List.of(RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            for (AbstractCookingRecipe r : level.getRecipeManager().getAllRecipesFor(type)) {
                if (r.getResultItem(level.registryAccess()).getItem() != want) continue;
                String how = type == RecipeType.SMELTING ? "a furnace" : type == RecipeType.BLASTING ? "a blast furnace" : type == RecipeType.SMOKING ? "a smoker" : "a campfire";
                Ingredient ing = r.getIngredients().get(0);
                return List.of("Cook " + label(ing) + " in " + how + " to get " + name + ".", count(p, ing) > 0 ? "You have " + count(p, ing) + " of it." : "You don't have any on you.");
            }
        }
        return List.of("I don't know a recipe for " + name + ". It may be dropped, found, or made in a machine from a mod.");
    }

    private static String label(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) return "something";
        String n = WispItems.name(items[0].getItem());
        return items.length > 1 ? n + " (or similar)" : n;
    }

    private static int count(ServerPlayer p, Ingredient ing) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && ing.test(s)) n += s.getCount();
        for (ItemStack s : p.getInventory().offhand) if (!s.isEmpty() && ing.test(s)) n += s.getCount();
        return n;
    }

    // ---------------------------------------------------------------- nudges

    /** Every two seconds: a tool about to break, an empty stomach. Each a few minutes apart at most, and switched off by "stop warning me". */
    static void nudges(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return;
        RandomSource r = level.random;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack s = p.getItemBySlot(slot);
            if (s.isEmpty() || !s.isDamageableItem() || s.getMaxDamage() < 60) continue;
            int left = s.getMaxDamage() - s.getDamageValue();
            if (left > Math.max(8, s.getMaxDamage() / 14)) continue;
            String n = s.getHoverName().getString();
            if (Wisps.remarkAs(WispBrain.WARN, p, 0.6, 240, n + " is nearly broken. " + left + " uses left.", "Careful: " + n + " is about to snap. " + left + " uses left.",
                    "Your " + n + " won't last. Swap it, or mend it.")) return;
        }
        int food = p.getFoodData().getFoodLevel();
        if (food <= 6 && p.getFoodData().getSaturationLevel() < 1F) {
            ItemStack meal = ItemStack.EMPTY;
            for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && s.isEdible() && (meal.isEmpty() || s.getItem().getFoodProperties(s, p).getNutrition() > meal.getItem().getFoodProperties(meal, p).getNutrition())) meal = s;
            if (!meal.isEmpty()) Wisps.remarkAs(WispBrain.WARN, p, 0.4, 300, "You're hungry. You've got " + meal.getHoverName().getString() + " in your pack.", "Stomach's rumbling. " + meal.getHoverName().getString() + " would sort that out.");
            else if (food <= 4) Wisps.remarkAs(WispBrain.WARN, p, 0.5, 300, "You're hungry, and there's no food on you at all.", "Running on empty, and your pack has nothing to eat. Find something soon.");
        }
    }
}
