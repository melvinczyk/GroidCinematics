package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What the Wisp knows of this pack's world: the gear a player wears and holds ({@code qa/wisp_items.txt}), the mobs that come near ({@code qa/wisp_mobs.txt}) and the dimension
 * they are in ({@code qa/wisp_dims.txt}). Each is a list of groups, a group being some id fragments ({@code ~}) and the lines it says ({@code n:} neutral, {@code s:} when it is annoyed,
 * {@code k:} when it adores them, {@code e:} on entering, {@code i:} idling, {@code w:} a warning). It speaks of each thing once in a long while, never in a fight, through
 * {@link Wisps#remarkAs}, so the player can switch it off with "stop commenting".
 */
final class WispKnow {
    private static final class Group {
        String id, when = "any";
        final List<String> subs = new ArrayList<>(), n = new ArrayList<>(), s = new ArrayList<>(), k = new ArrayList<>(), e = new ArrayList<>(), i = new ArrayList<>(), w = new ArrayList<>();

        boolean matches(String key) {
            for (String x : subs) if (key.contains(x)) return true;
            return false;
        }

        String line(int temper, RandomSource r, List<String> fallback) {
            List<String> pick = temper < 0 && !s.isEmpty() && r.nextInt(10) < 8 ? s : temper > 0 && !k.isEmpty() && r.nextInt(10) < 6 ? k : !n.isEmpty() ? n : fallback;
            return pick.isEmpty() ? null : pick.get(r.nextInt(pick.size()));
        }
    }

    private static final List<Group> ITEMS = new ArrayList<>(), MOBS = new ArrayList<>(), DIMS = new ArrayList<>();
    private static final String SEEN_ITEM = "GroidWispKnowItem_", SEEN_MOB = "GroidWispKnowMob_";

    static {
        load("/assets/groidcinematics/qa/wisp_items.txt", ITEMS);
        load("/assets/groidcinematics/qa/wisp_items_relics.txt", ITEMS);
        load("/assets/groidcinematics/qa/wisp_items_pack.txt", ITEMS);
        load("/assets/groidcinematics/qa/wisp_mobs.txt", MOBS);
        load("/assets/groidcinematics/qa/wisp_mobs_pack.txt", MOBS);
        load("/assets/groidcinematics/qa/wisp_dims.txt", DIMS);
    }

    private WispKnow() {}

    private static void load(String file, List<Group> into) {
        try (InputStream in = WispKnow.class.getResourceAsStream(file)) {
            if (in == null) return;
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            Group g = null;
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("=")) {
                    g = new Group();
                    g.id = line.substring(1).trim();
                    into.add(g);
                } else if (g == null) continue;
                else if (line.startsWith("@")) g.when = line.substring(1).trim().toLowerCase(Locale.ROOT);
                else if (line.startsWith("~")) g.subs.add(line.substring(1).trim().toLowerCase(Locale.ROOT));
                else if (line.startsWith("n:")) g.n.add(line.substring(2).trim());
                else if (line.startsWith("s:")) g.s.add(line.substring(2).trim());
                else if (line.startsWith("k:")) g.k.add(line.substring(2).trim());
                else if (line.startsWith("e:")) g.e.add(line.substring(2).trim());
                else if (line.startsWith("i:")) g.i.add(line.substring(2).trim());
                else if (line.startsWith("w:")) g.w.add(line.substring(2).trim());
            }
            into.removeIf(x -> x.subs.isEmpty());
        } catch (java.io.IOException ignored) {
        }
    }

    private static int temper(ServerPlayer p, long now) {
        return switch (WispFeelings.tier(p, now)) {
            case ADORES, FRIENDLY -> 1;
            case COOL, HURT, FED_UP -> -1;
            default -> 0;
        };
    }

    private static String key(ItemStack st) {
        var id = ForgeRegistries.ITEMS.getKey(st.getItem());
        return id == null ? "" : id.toString().toLowerCase(Locale.ROOT);
    }

    // ---------------------------------------------------------------- what they wear and hold

    /** Every two seconds per player: if they wear or hold something it has a thing to say about and has not said it lately, it says it. */
    static void tick(ServerLevel level, ServerPlayer p) {
        if (ITEMS.isEmpty() && MOBS.isEmpty() || p.isCreative() || p.isSpectator() || WispFights.inFight(p, level.getGameTime())) return;
        long now = level.getGameTime();
        if (!ITEMS.isEmpty() && items(level, p, now)) return;
        if (!MOBS.isEmpty()) mobs(level, p, now);
    }

    private static boolean items(ServerLevel level, ServerPlayer p, long now) {
        List<ItemStack> worn = new ArrayList<>(), held = new ArrayList<>();
        for (ItemStack a : p.getArmorSlots()) if (!a.isEmpty()) worn.add(a);
        if (ModList.get().isLoaded("curios")) worn.addAll(WispCurios.worn(p));
        if (!p.getMainHandItem().isEmpty()) held.add(p.getMainHandItem());
        if (!p.getOffhandItem().isEmpty()) held.add(p.getOffhandItem());
        var d = p.getPersistentData();
        for (Group g : ITEMS) {
            if (now < d.getLong(SEEN_ITEM + g.id)) continue;
            boolean hit = false;
            if (!g.when.equals("hold")) for (ItemStack st : worn) hit |= g.matches(key(st));
            if (!hit && !g.when.equals("wear")) for (ItemStack st : held) hit |= g.matches(key(st));
            if (!hit) continue;
            String line = g.line(temper(p, now), level.random, g.n);
            if (line == null) continue;
            if (Wisps.remarkAs(WispBrain.QUIPS, p, 0.3, 90, line.replace("{me}", WispRecall.call(p)))) {
                more(level, p, g, line);
                d.putLong(SEEN_ITEM + g.id, now + 20L * 60 * 90);                       // an hour and a half of game time before it says it again
                return true;
            }
            return false;                                                               // not a good moment: try again shortly
        }
        return false;
    }

    // ---------------------------------------------------------------- what comes near

    private static void mobs(ServerLevel level, ServerPlayer p, long now) {
        var d = p.getPersistentData();
        LivingEntity nearest = null;
        Group found = null;
        double best = 1e9;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(22), e -> e != p && e.isAlive() && !(e instanceof Wisp) && !(e instanceof ServerPlayer))) {
            var id = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
            if (id == null) continue;
            String k = id.toString().toLowerCase(Locale.ROOT);
            for (Group g : MOBS) {
                if (now < d.getLong(SEEN_MOB + g.id) || !g.matches(k)) continue;
                double dist = e.distanceToSqr(p);
                if (dist < best) {
                    best = dist;
                    nearest = e;
                    found = g;
                }
                break;
            }
        }
        if (found == null) return;
        String line = found.line(temper(p, now), level.random, found.n);
        if (line != null && Wisps.remarkAs(WispBrain.QUIPS, p, 0.4, 45, line.replace("{me}", WispRecall.call(p)))) {
            more(level, p, found, line);
            d.putLong(SEEN_MOB + found.id, now + 20L * 60 * 12);
        }
    }

    /** It does not skim: after the first fact it goes on with up to two more from the same group, in turn, each given its time on screen. */
    private static void more(ServerLevel level, ServerPlayer p, Group g, String said) {
        Wisp w = Wisps.existing(level, p);
        if (w == null || g.n.size() < 2) return;
        List<String> rest = new ArrayList<>(g.n);
        rest.remove(said);
        java.util.Collections.shuffle(rest, new java.util.Random(level.random.nextLong()));
        for (int i = 0; i < Math.min(2, rest.size()); i++) w.tell(rest.get(i).replace("{me}", WispRecall.call(p)), false);
    }

    /** A tip about this kind of mob (by registry id) from what it knows of it, or null. Used when it tells them how they died. */
    static String tipFor(String entityId, int temper, RandomSource r) {
        String k = entityId.toLowerCase(Locale.ROOT);
        for (Group g : MOBS) if (g.matches(k)) return g.line(temper, r, g.n);
        return null;
    }

    // ---------------------------------------------------------------- where they are

    private static Group dim(ServerLevel level) {
        String id = level.dimension().location().toString().toLowerCase(Locale.ROOT);
        for (Group g : DIMS) if (g.matches(id)) return g;
        return null;
    }

    /** They have just arrived: its line for the place, or null if it has none. */
    static String entering(ServerLevel level, RandomSource r) {
        Group g = dim(level);
        return g == null || g.e.isEmpty() ? null : g.e.get(r.nextInt(g.e.size()));
    }

    /** An idle remark that fits the dimension (or a tip about its dangers), or null. */
    static String idle(ServerLevel level, RandomSource r) {
        Group g = dim(level);
        if (g == null || g.i.isEmpty() && g.w.isEmpty()) return null;
        if (!g.w.isEmpty() && r.nextInt(4) == 0) return g.w.get(r.nextInt(g.w.size()));
        return g.i.isEmpty() ? null : g.i.get(r.nextInt(g.i.size()));
    }

    /** A readable name for the dimension they are in, for {dim} in lines. */
    static String dimName(ServerLevel level) {
        var id = level.dimension().location();
        String path = id.getPath();
        return path.equals("overworld") ? "the Overworld" : path.equals("the_nether") ? "the Nether" : path.equals("the_end") ? "the End" : path.replace('_', ' ');
    }
}
