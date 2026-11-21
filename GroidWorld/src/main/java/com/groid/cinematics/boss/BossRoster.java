package com.groid.cinematics.boss;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which mobs are bosses, and how hard: the pack's datapack (Groid Tags), nothing written here. Entity tags {@code groid:bosses_tier1..5} give a
 * boss its tier, {@code groid:minibosses} the minibosses (tier 0). More tags say how a boss behaves: {@code groid:boss_phases} (a form that
 * dies into the next one, its fight carried on: the Grave Construct's first phase; tracked, but never a boss of its own), {@code groid:scripted_death}
 * (never fires a death, watched instead: Skor), {@code groid:stat_resetters} (overwrite their own stats after loading, watched by {@link BossFix})
 * and {@code groid:boss_untracked} (in a boss tag for the other mods' sake, but no fight of theirs is kept). Display names and the
 * progression gates are {@code data/<ns>/groid_bosses/*.json}: {@code {"names": {id: name}, "gates": {id: {"requires": [ids], "mode": "all|any"}}}}.
 */
public final class BossRoster {
    public static final TagKey<EntityType<?>> MINIBOSSES = tag("minibosses"), PHASES = tag("boss_phases"), SCRIPTED = tag("scripted_death"),
            RESETTERS = tag("stat_resetters"), UNTRACKED = tag("boss_untracked");
    private static final List<TagKey<EntityType<?>>> TIERS = List.of(tag("bosses_tier1"), tag("bosses_tier2"), tag("bosses_tier3"), tag("bosses_tier4"),
            tag("bosses_tier5"));
    /** Tier labels and colours ({@link BossRules}). */
    public static final String[] LABEL = BossRules.LABEL;
    public static final int[] COLOR = BossRules.COLOR;

    /** A gate: a boss that cannot be hurt by players until the bosses it names have been killed (all of them, or any one). */
    public record Gate(List<String> requires, boolean any) {}

    /** The tier kept for a form that only dies into the next one: tracked, but in no boss list. */
    private static final int PHASE = -2;
    private static final Map<EntityType<?>, Integer> TIER = new IdentityHashMap<>();
    private static Map<String, String> names = Map.of();
    private static Map<String, Gate> gates = Map.of();

    private BossRoster() {}

    private static TagKey<EntityType<?>> tag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groid", path));
    }

    /** Rebuilt whenever tags load (server start, /reload); a type in no tier tag is not a boss. */
    @SubscribeEvent
    public static void tags(TagsUpdatedEvent e) {
        if (e.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) return;
        TIER.clear();
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            if (t.is(UNTRACKED)) continue;
            int tier = t.is(PHASES) ? PHASE : -1;
            if (t.is(MINIBOSSES)) tier = 0;
            for (int i = 0; i < TIERS.size(); i++) if (t.is(TIERS.get(i))) tier = i + 1;
            if (tier != -1) TIER.put(t, tier);
        }
        if (TIER.isEmpty()) GroidCinematics.LOG.warn("[bosses] no mob is in groid:minibosses or groid:bosses_tier1..5: is the Groid Tags datapack loaded? No boss fight will be tracked.");
        else GroidCinematics.LOG.info("[bosses] {} bosses and minibosses from the groid tags", TIER.size());
    }

    @SubscribeEvent
    public static void listeners(AddReloadListenerEvent e) {
        e.addListener(new Data());
    }

    public static boolean tracked(EntityType<?> t) {
        return TIER.containsKey(t);
    }

    /**
     * A mob a player raised with Summoner Scrolls (a Wither from a scroll, say): their ally, not a boss, so it is never a fight, a kill or
     * the fight HUD. The mod tags every summon, its own and other mods' mobs alike, so this needs nothing of it. A memory's boss ({@code MemoryRealm.TAG}) is
     * never a fight either: it is non-canon and leaves no trace in the ledger.
     */
    public static boolean summon(net.minecraft.world.entity.Entity e) {
        return e.getTags().contains("summonerscrolls.summon") || e.getTags().contains(com.groid.cinematics.memory.MemoryRealm.TAG);
    }

    /** 1..5 for a boss, 0 for a miniboss, -1 for anything else (a boss's earlier form included). */
    public static int tier(EntityType<?> t) {
        return Math.max(-1, TIER.getOrDefault(t, -1));
    }

    public static int tier(String id) {
        EntityType<?> t = type(id);
        return t == null ? -1 : tier(t);
    }

    public static boolean mini(String id) {
        return tier(id) == 0;
    }

    @Nullable
    public static EntityType<?> type(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(rl).orElse(null);
    }

    public static String id(EntityType<?> t) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(t).toString();
    }

    /** Every boss and miniboss id, bosses by tier then minibosses. */
    public static List<String> ids() {
        List<String> out = new ArrayList<>();
        for (var e : TIER.entrySet()) if (e.getValue() != PHASE) out.add(id(e.getKey()));
        out.sort((a, b) -> {
            int ta = tier(a), tb = tier(b);
            if ((ta == 0) != (tb == 0)) return ta == 0 ? 1 : -1;
            return ta != tb ? Integer.compare(ta, tb) : a.compareTo(b);
        });
        return out;
    }

    public static Set<EntityType<?>> types() {
        return Collections.unmodifiableSet(TIER.keySet());
    }

    /** The name the datapack gives it, else the game's own name for the type. */
    public static String name(String id) {
        String n = names.get(id);
        if (n != null) return n;
        EntityType<?> t = type(id);
        return t != null ? t.getDescription().getString() : id;
    }

    public static Map<String, Gate> gates() {
        return gates;
    }

    /** {@code data/<ns>/groid_bosses/*.json}, merged; a later pack wins a name or gate it repeats. */
    private static final class Data extends SimpleJsonResourceReloadListener {
        Data() {
            super(new com.google.gson.Gson(), "groid_bosses");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
            Map<String, String> n = new LinkedHashMap<>();
            Map<String, Gate> g = new LinkedHashMap<>();
            for (var f : files.entrySet()) {
                try {
                    JsonObject o = f.getValue().getAsJsonObject();
                    if (o.has("names")) for (var e : o.getAsJsonObject("names").entrySet()) n.put(e.getKey(), e.getValue().getAsString());
                    if (o.has("gates")) for (var e : o.getAsJsonObject("gates").entrySet()) {
                        JsonObject r = e.getValue().getAsJsonObject();
                        List<String> req = new ArrayList<>();
                        for (JsonElement x : r.getAsJsonArray("requires")) req.add(x.getAsString());
                        g.put(e.getKey(), new Gate(List.copyOf(req), r.has("mode") && r.get("mode").getAsString().equals("any")));
                    }
                } catch (Exception ex) {
                    GroidCinematics.LOG.warn("[bosses] {} is not a valid groid_bosses file: {}", f.getKey(), ex.toString());
                }
            }
            names = Map.copyOf(n);
            gates = Map.copyOf(g);
            GroidCinematics.LOG.info("[bosses] {} boss names and {} gates from groid_bosses", n.size(), g.size());
        }
    }
}
