package com.groid.cinematics.gear.armor.power;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.weapon.Weapons;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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
 * {@code weapon.<item>.<form>.<move>}. The file is written the first time, and any move new to it is added; {@code /groid moves reload} reads it again.
 */
public final class MoveDamage {
    public static final String[] SLOTS = {"primary", "ultimate", "third", "fourth"};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    /** What a move is set to the first time its line is written (everything else is left as written, -1). */
    private static final Map<String, Float> DEFAULTS = Map.of("armor.paladin.third", 80F, "armor.orion.third", 80F, "armor.holy.third", 80F);
    private static final Map<String, Float> SET = new HashMap<>();

    private MoveDamage() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-moves.json");
    }

    /** Every move there is, in the order they are listed in the file. */
    private static List<String> keys() {
        List<String> keys = new ArrayList<>();
        for (String set : Powers.ids()) {
            List<String> looks = set.equals("paladin") ? List.of("paladin", "orion", "holy") : List.of(set);
            var power = Powers.get(set);
            for (String look : looks)
                for (int s = 0; s < Powers.SLOTS; s++) if (power != null && power.has(s)) keys.add("armor." + look + "." + SLOTS[s]);
        }
        for (var e : Weapons.all().entrySet())
            for (int f = 0; f < e.getValue().forms(); f++)
                for (int m = 0; m < Weapons.MOVES; m++) keys.add("weapon." + e.getKey().getPath() + "." + f + "." + m);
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
        boolean changed = !Files.exists(file);
        for (String key : keys()) {
            if (have.has(key) && have.get(key).isJsonPrimitive() && have.get(key).getAsJsonPrimitive().isNumber()) now.put(key, have.get(key).getAsFloat());
            else {
                now.put(key, DEFAULTS.getOrDefault(key, -1F));
                changed = true;
            }
        }
        SET.clear();
        now.forEach((k, v) -> {
            if (v >= 0) SET.put(k, v);
        });
        if (!changed) return;
        JsonObject out = new JsonObject();
        out.addProperty("_help", "Per move: -1 leaves the move's own written damage (it scales with the wearer's real hit); 80 makes every blow of that move deal 80% of the "
                + "wearer's real hit (their last few blows, every buff in them), 250 two and a half times it. armor.<set>.<primary|ultimate|third|fourth>, "
                + "weapon.<item>.<form>.<move>. /groid moves reload applies changes.");
        now.forEach(out::addProperty);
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

    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("moves")
                .then(Commands.literal("reload").executes(ctx -> {
                    load();
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] move damage read again: " + SET.size() + " move(s) set, the rest as written"), true);
                    return SET.size();
                }))
                .then(Commands.literal("list").executes(ctx -> {
                    SET.forEach((k, v) -> ctx.getSource().sendSuccess(() -> Component.literal("  " + k + " = " + v + "%"), false));
                    return SET.size();
                })));
    }
}
