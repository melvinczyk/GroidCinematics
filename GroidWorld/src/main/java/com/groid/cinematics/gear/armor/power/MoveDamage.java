package com.groid.cinematics.gear.armor.power;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.weapon.Weapons;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How hard each move of the boss armors and weapons hits, in the config file {@code groidcinematics-moves.json}: one line per move, its value the
 * share of the wearer's real hit ({@link Powers#realHit}) that <i>every blow of that move</i> deals (80: four fifths of a real hit), or -1 to leave the
 * move's own written numbers (which already scale with the wearer, see {@link Powers#scale}). A move is {@code armor.<set>.<slot>} (slots primary,
 * ultimate, third, fourth; Orion's and the Paladin of Justice's sets are {@code orion} and {@code holy}) or
 * {@code weapon.<item>.<form>.<move>}. The file is written the first time, and any move new to it is added; {@code /groid moves reload} reads it again, and {@code /groid moves set <move> <percent>} changes one while the game runs.
 */
public final class MoveDamage {
    public static final String[] SLOTS = {"primary", "ultimate", "third", "fourth"};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    /**
     * What a move is set to the first time its line is written (everything else is left as written, -1): the share of a real hit <i>each blow</i> deals, set so
     * that one cast on one target comes to about {@link #TOTALS} by cooldown, an ultimate a quarter more, divided over the blows it lands (a beam's 20 ticks,
     * three orbs, one great stomp). A quick move (cooldown under 5 s) is under a real hit, a normal one a little over, a long one several.
     * Weapon moves are a share of the weapon's own real hit ({@link Powers#weaponHit}).
     */
    private static final Map<String, Float> DEFAULTS = new HashMap<>();
    /** Defaults of an earlier version of this table: a value still equal to one is replaced when {@link #VERSION} moves on, one set by hand is kept. */
    private static final Map<String, Float> OLD = Map.ofEntries(Map.entry("armor.paladin.third", 80F), Map.entry("armor.orion.third", 80F), Map.entry("armor.holy.third", 80F),
            Map.entry("weapon.soul_great_sword.0.0", 125F), Map.entry("weapon.soul_great_sword.0.1", 100F),
            Map.entry("weapon.soul_great_sword.1.0", 125F), Map.entry("weapon.soul_great_sword.1.1", 40F),
            Map.entry("weapon.knights_sword.0.0", 125F), Map.entry("weapon.knights_sword.0.1", 150F),
            Map.entry("weapon.knight_sword.0.0", 150F), Map.entry("weapon.knight_sword.0.1", 125F),
            Map.entry("weapon.knight_sword.1.0", 75F), Map.entry("weapon.knight_sword.1.1", 175F),
            Map.entry("weapon.ember.0.0", 100F), Map.entry("weapon.ember.0.1", 150F),
            Map.entry("weapon.roaring_blade_tool.0.0", 75F), Map.entry("weapon.roaring_blade_tool.0.1", 150F),
            Map.entry("armor.tremor.ultimate", 22F), Map.entry("armor.tremor_ash.ultimate", 22F));
    /** Bump when {@link #DEFAULTS} changes: a file from before gets the new numbers for every move still at -1 or its old default. */
    private static final int VERSION = 3;
    /** Per move: percent of a real hit per blow. */
    private static void d(String key, float percent) {
        DEFAULTS.put(key, percent);
    }

    static {
        // tremor: tail swipe, atomic beam (20 ticks of it; its radiation lingers apart, a quarter of a real hit a second for 20 s), quake stomp, atomic bite
        for (String t : new String[]{"tremor", "tremor_ash"}) {
            d("armor." + t + ".primary", 130F); d("armor." + t + ".ultimate", 40F); d("armor." + t + ".third", 300F); d("armor." + t + ".fourth", 300F);
        }
        d("armor.helvar.ultimate", 550F);
        d("armor.ouros.primary", 45F); d("armor.ouros.ultimate", 32F);
        d("armor.sandworm.primary", 15F); d("armor.sandworm.ultimate", 375F); d("armor.sandworm.third", 200F);
        d("armor.twisted.primary", 130F); d("armor.twisted.ultimate", 400F); d("armor.twisted.third", 25F);
        d("armor.roaring.primary", 120F); d("armor.roaring.ultimate", 90F); d("armor.roaring.third", 30F);
        d("armor.kaizo.primary", 8F); d("armor.kaizo.ultimate", 64F); d("armor.kaizo.third", 25F); d("armor.kaizo.fourth", 65F);
        d("armor.dragon.primary", 25F); d("armor.dragon.ultimate", 125F); d("armor.dragon.third", 120F);
        d("armor.lux.primary", 11F); d("armor.lux.ultimate", 450F); d("armor.lux.third", 165F); d("armor.lux.fourth", 180F);
        d("armor.boros.primary", 20F); d("armor.boros.ultimate", 95F);
        d("armor.enforcer.primary", 26F); d("armor.enforcer.ultimate", 22F); d("armor.enforcer.third", 60F);
        d("armor.realm.primary", 130F); d("armor.realm.ultimate", 450F); d("armor.realm.third", 100F);
        d("armor.nameless.primary", 40F); d("armor.nameless.ultimate", 45F);
        d("armor.harbinger.primary", 33F); d("armor.harbinger.ultimate", 22F);
        // the element gems (gear/gem/ElementGems), percent of a real hit per blow: lightning 2 blows (130% to 8 s), fire 1 (200% to 12 s), ice 1 (130% to 8 s), water 1 (200% to 15 s),
        // stone 1 (130% to 8 s), swamp 6 ticks (200% to 15 s), nature 1 (100%), blood 4 ticks (200% to 12 s), wind 12 pulses (200% to 10 s), shadow 3 (200% to 12 s), ender 1 (200% to 15 s)
        d("gem.lightning", 65F); d("gem.fire", 200F); d("gem.ice", 130F); d("gem.water", 200F); d("gem.stone", 130F); d("gem.swamp", 33F);
        d("gem.nature", 100F); d("gem.blood", 50F); d("gem.wind", 16F); d("gem.shadow", 66F); d("gem.ender", 200F);
        d("armor.paladin.primary", 26F); d("armor.holy.primary", 26F); d("armor.orion.primary", 22F);
        for (String l : new String[]{"paladin", "orion", "holy"}) {
            d("armor." + l + ".ultimate", 150F); d("armor." + l + ".third", 250F);
        }
        d("weapon.soul_great_sword.0.0", 45F); d("weapon.soul_great_sword.0.1", 65F);
        d("weapon.soul_great_sword.1.0", 35F); d("weapon.soul_great_sword.1.1", 33F);
        d("weapon.knights_sword.0.0", 60F); d("weapon.knights_sword.0.1", 65F);
        d("weapon.knight_sword.0.0", 130F); d("weapon.knight_sword.0.1", 200F);
        d("weapon.knight_sword.1.0", 40F); d("weapon.knight_sword.1.1", 200F);
        d("weapon.ember.0.0", 40F); d("weapon.ember.0.1", 150F);
        d("weapon.roaring_blade_tool.0.0", 30F); d("weapon.roaring_blade_tool.0.1", 100F);
    }

    /** What one cast on one target comes to, in percent of a real hit, by cooldown in seconds (the table the defaults above were made from). */
    private static final String TOTALS = "90% under 5 s, 130% to 8 s, 200% to 15 s, 300% to 22 s, 450% beyond (an ultimate x1.25)";
    /** Moves whose default has been put in the file once ({@code _defaulted}): a default added later reaches an old file once, and a change to it is kept. */
    private static final java.util.Set<String> DEFAULTED = new java.util.HashSet<>();
    private static final Map<String, Float> SET = new HashMap<>();
    /** Every move and its value as last read or set, -1 for the ones left as written (the order the file lists them). */
    private static final Map<String, Float> ALL = new LinkedHashMap<>();

    private MoveDamage() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-moves.json");
    }

    /** Every move there is, in the order they are listed in the file. */
    private static List<String> keys() {
        List<String> keys = new ArrayList<>();
        for (String set : Powers.ids()) {
            List<String> looks = set.equals("paladin") ? List.of("paladin", "orion", "holy") : set.equals("tremor") ? List.of("tremor", "tremor_ash")
                    : set.equals("paimon") ? List.of("paimon", "paimon_gem") : set.equals("dragon") ? List.of("dragon", "dragon_bone") : List.of(set);
            var power = Powers.get(set);
            for (String look : looks)
                for (int s = 0; s < Powers.SLOTS; s++) if (power != null && power.has(s)) keys.add("armor." + look + "." + SLOTS[s]);
        }
        for (var e : Weapons.all().entrySet())
            for (int f = 0; f < e.getValue().forms(); f++)
                for (int m = 0; m < Weapons.MOVES; m++) keys.add("weapon." + e.getKey().getPath() + "." + f + "." + m);
        for (String g : DEFAULTS.keySet()) if (g.startsWith("gem.")) keys.add(g);   // the element gems
        return keys;
    }

    public static void load() {
        Map<String, Float> now = new LinkedHashMap<>();
        Path file = file();
        JsonObject have = new JsonObject();
        try {
            if (Files.exists(file)) have = GSON.fromJson(Files.readString(file), JsonObject.class);
        } catch (IOException | RuntimeException e) {
            GroidCinematics.LOG.warn("[cine] {} could not be read ({}): moves keep their written numbers", file.getFileName(), e.toString());
            return;
        }
        if (have == null) have = new JsonObject();
        boolean changed = !Files.exists(file) || !have.has("_defaults_v") || have.get("_defaults_v").getAsInt() < VERSION;
        DEFAULTED.clear();
        if (have.has("_defaulted") && have.get("_defaulted").isJsonArray()) have.getAsJsonArray("_defaulted").forEach(j -> DEFAULTED.add(j.getAsString()));
        else if (Files.exists(file))
            // a file from before the weapons had defaults: the armor's were written with it
            for (String k : DEFAULTS.keySet()) if (k.startsWith("armor.")) DEFAULTED.add(k);
        boolean older = !have.has("_defaults_v") || have.get("_defaults_v").getAsInt() < VERSION;
        for (String key : keys()) {
            boolean number = have.has(key) && have.get(key).isJsonPrimitive() && have.get(key).getAsJsonPrimitive().isNumber();
            float v = number ? have.get(key).getAsFloat() : -1F;
            if (DEFAULTS.containsKey(key) && DEFAULTED.add(key)) {
                // its default is new to this file: it replaces "as written", never a value set by hand
                if (v < 0) v = DEFAULTS.get(key);
                changed = true;
            }
            // a table of defaults from before: the numbers still at -1 or at what it set take the new ones, a hand-set number stays
            if (older && DEFAULTS.containsKey(key) && (v < 0 || v == OLD.getOrDefault(key, -2F)) && v != DEFAULTS.get(key)) {
                v = DEFAULTS.get(key);
                changed = true;
            }
            if (!number) changed = true;
            now.put(key, v);
        }
        ALL.clear();
        ALL.putAll(now);
        rebuild();
        if (!changed) return;
        save();
    }

    private static void rebuild() {
        SET.clear();
        ALL.forEach((k, v) -> {
            if (v >= 0) SET.put(k, v);
        });
    }

    private static void save() {
        JsonObject out = new JsonObject();
        out.addProperty("_help", "Per move: -1 leaves the move's own written damage (it scales with the wearer's real hit); 80 makes every blow of that move deal 80% of the "
                + "wearer's real hit (their last few blows, every buff in them), 250 two and a half times it; a weapon's move is a share of that weapon's own real hit. "
                + "armor.<set>.<primary|ultimate|third|fourth>, weapon.<item>.<form>.<move>. /groid moves reload applies changes.");
        ALL.forEach(out::addProperty);
        com.google.gson.JsonArray done = new com.google.gson.JsonArray();
        DEFAULTED.stream().sorted().forEach(done::add);
        out.add("_defaulted", done);
        out.addProperty("_defaults_v", VERSION);
        Path file = file();
        try {
            Files.writeString(file, GSON.toJson(out));
        } catch (IOException e) {
            GroidCinematics.LOG.warn("[cine] {} could not be written: {}", file.getFileName(), e.toString());
        }
    }

    @SubscribeEvent
    public static void starting(ServerStartingEvent e) {
        load();
    }

    /** The share of the wearer's real hit every blow of {@code move} deals, in percent: -1 when the move keeps its written numbers. */
    public static float percent(String move) {
        return move == null || move.isEmpty() ? -1F : SET.getOrDefault(move, -1F);
    }

    private static String show(float v) {
        return v < 0 ? "as written" : (v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v)) + "% of a real hit";
    }

    /** Every move and what it is set to now, in the file's order (-1: as written). */
    public static Map<String, Float> all() {
        return java.util.Collections.unmodifiableMap(ALL);
    }

    /** What a move is set to when its line is first written. */
    public static float defaultOf(String move) {
        return DEFAULTS.getOrDefault(move, -1F);
    }

    /** Sets every move whose key starts with {@code prefix} (empty: all) to {@code percent}; how many there were. */
    public static int setAll(String prefix, float percent) {
        int n = 0;
        for (String k : new ArrayList<>(ALL.keySet())) {
            if (!k.startsWith(prefix)) continue;
            ALL.put(k, percent < 0 ? -1F : percent);
            n++;
        }
        if (n > 0) {
            rebuild();
            save();
        }
        return n;
    }

    /** Sets {@code move} to {@code percent} (-1: as written) now and in the file. False when there is no such move. */
    public static boolean set(String move, float percent) {
        if (!ALL.containsKey(move)) return false;
        ALL.put(move, percent < 0 ? -1F : percent);
        rebuild();
        save();
        return true;
    }

    /**
     * {@code /groid moves}: change what a move does while the game runs. {@code set <move> <percent>} (the moves complete as you type; every blow of that move
     * then deals that percent of the wearer's real hit), {@code clear <move>} (back to its written numbers), {@code list [filter]}, {@code reload} (the file again).
     * Changes are saved to {@code groidcinematics-moves.json} at once.
     */
    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var move = Commands.argument("move", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(ALL.keySet(), b));
        root.then(Commands.literal("moves")
                .then(Commands.literal("reload").executes(ctx -> {
                    load();
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] move damage read again: " + SET.size() + " move(s) set, the rest as written"), true);
                    return SET.size();
                }))
                .then(Commands.literal("set").then(move.then(Commands.argument("percent", FloatArgumentType.floatArg(-1F, 1000000F)).executes(ctx -> {
                    String m = StringArgumentType.getString(ctx, "move");
                    float v = FloatArgumentType.getFloat(ctx, "percent");
                    if (!set(m, v)) {
                        ctx.getSource().sendFailure(Component.literal("[cine] no move '" + m + "' (try /groid moves list)"));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] " + m + ": " + show(v)), true);
                    return 1;
                }))))
                .then(Commands.literal("clear").then(Commands.argument("move", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(ALL.keySet(), b)).executes(ctx -> {
                    String m = StringArgumentType.getString(ctx, "move");
                    if (!set(m, -1F)) {
                        ctx.getSource().sendFailure(Component.literal("[cine] no move '" + m + "' (try /groid moves list)"));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] " + m + ": as written"), true);
                    return 1;
                })))
                .then(Commands.literal("list").executes(ctx -> list(ctx.getSource(), ""))
                        .then(Commands.argument("filter", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("armor", "weapon", "armor.paladin", "armor.orion", "armor.holy"), b))
                                .executes(ctx -> list(ctx.getSource(), StringArgumentType.getString(ctx, "filter"))))));
    }

    private static int list(CommandSourceStack src, String filter) {
        int n = 0;
        for (var e : ALL.entrySet()) {
            if (!e.getKey().startsWith(filter)) continue;
            n++;
            String line = "  " + e.getKey() + "  " + show(e.getValue());
            src.sendSuccess(() -> Component.literal(line), false);
        }
        return n;
    }
}
