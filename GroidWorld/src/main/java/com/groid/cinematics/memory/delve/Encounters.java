package com.groid.cinematics.memory.delve;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Who a set's big fights are with (data/groidcinematics/memory/delve/encounters.json, docs/delve/ENCOUNTERS.md): its elements, its boss and miniboss
 * <b>variants</b> (a mob already in the pack, re-skinned and given a kit of moves and phases that {@link BossKit} runs on top of its own fight) and each set's
 * <b>roster</b>: minibosses (the arenas mid-floor), guardians (the floor's end), bosses (the last floor), optional bosses, and the authored squads its normal
 * fights are drawn from. A variant whose base mob is not installed is left out; a set with no roster entry falls back to its themes.json elites and boss.
 */
public final class Encounters {
    /** How big a fight a variant is made for: it sets its health, its bar and what it pays. */
    public enum Tier { MINIBOSS, BOSS }

    /** A boss move ({@link BossKit}): each is telegraphed on the floor in the set's element before it lands. */
    public enum Move {
        /** A ring grows out from the boss: jump it. */
        NOVA,
        /** One to three lines toward you erupt in turn: step off them. */
        LANCE,
        /** Circles fall round you one after another: keep moving. */
        BARRAGE,
        /** The ground round the boss heaves: get out of reach. */
        SLAM,
        /** Patches of bad ground stay a while (frost slows, acid burns, the field pulls): fight round them. */
        FIELD,
        /** It drags you in, then slams: run before the pull ends. */
        PULL,
        /** It roots itself and calls for aid: hurt it enough while it chants and it staggers instead. */
        RITE,
        /** The whole room is struck but for a few safe circles: get into one. */
        STORM,
        /** It marks a line and charges down it. */
        CHARGE
    }

    /**
     * A threshold of a variant's fight: at {@code at} health it says {@code say}, learns {@code moves}, acts every {@code every} ticks (0: as before), calls
     * {@code adds} foes, raises a {@code ward} (untouchable until its wardstones are struck apart, then staggered) and sets the room's {@code hazard} going.
     */
    public record Phase(float at, String say, List<Move> moves, int every, int adds, boolean ward, boolean hazard, double speed) {}

    /** {@code entity}: what is made: a variant type of ours ({@link VariantTypes}: its own id and skin) or a pack mob as it is, given a kit. */
    public record Variant(String id, String name, String title, ResourceLocation entity, Tier tier, String element, double health,
                          double damage, double speed, double armor, List<Move> moves, int every, List<Phase> phases, List<ResourceLocation> adds, boolean bar, boolean hard,
                          boolean headliner) {}

    /** One slot of a squad: {@code min}-{@code max} foes of a role. */
    public record Slot(Theme.Role role, int min, int max) {}

    /**
     * An authored fight shape: what it is called (said as the fight begins), the room sizes it suits (SMALL, MEDIUM, LARGE, VERTICAL; empty: any) and its
     * slots. {@code elite}: built round an elite (only drawn for an elite room).
     */
    public record Squad(String name, String say, List<String> rooms, List<Slot> slots, boolean elite) {}

    /**
     * A form (docs/delve/ENCOUNTERS.md, "Forms"): one of an element's four variations a miniboss, guardian or optional boss may take, so the same foe is not the
     * same fight twice. Its {@code prefix} goes before the name; its moves and phase join the kit; its multipliers tilt the stats ({@code every} the move gap).
     */
    public record Form(String id, String prefix, List<Move> moves, @Nullable Phase phase, double health, double damage, double speed, double armor, double every) {}

    public record Roster(String element, List<String> minibosses, List<String> guardians, List<String> bosses, List<String> nemeses, List<Squad> squads) {
        static final Roster NONE = new Roster("plain", List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private static Map<String, Element> elements;
    private static Map<String, Variant> variants;
    private static Map<String, Roster> rosters;
    private static Map<String, List<Form>> forms;

    private Encounters() {}

    public static synchronized Element element(String id) {
        load();
        return elements.getOrDefault(id, Element.PLAIN);
    }

    @Nullable
    public static synchronized Variant variant(String id) {
        load();
        return variants.get(id);
    }

    /** A set's roster. Plain data: read without the game's registries, so the director's tests can use it. */
    public static synchronized Roster roster(String theme) {
        loadRosters();
        return rosters.getOrDefault(theme, Roster.NONE);
    }

    /** An element's forms. Plain data, read without the registries. */
    public static synchronized List<Form> forms(String element) {
        loadForms();
        return forms.getOrDefault(element, List.of());
    }

    @Nullable
    public static Form form(String element, @Nullable String id) {
        if (id == null) return null;
        for (Form f : forms(element)) if (f.id().equals(id)) return f;
        return null;
    }

    /** {@code v} in form {@code f}: the prefix on its name, the form's moves and phase added to its kit, its stats tilted. {@code v} itself when {@code f} is null. */
    public static Variant formed(Variant v, @Nullable Form f) {
        if (f == null) return v;
        List<Move> moves = new ArrayList<>(v.moves());
        for (Move m : f.moves()) if (!moves.contains(m)) moves.add(m);
        List<Phase> phases = new ArrayList<>(v.phases());
        if (f.phase() != null) phases.add(f.phase());
        phases.sort((a, b) -> Float.compare(b.at(), a.at()));
        return new Variant(v.id(), f.prefix() + " " + v.name(), v.title(), v.entity(), v.tier(), v.element(), v.health() * f.health(), v.damage() * f.damage(),
                v.speed() * f.speed(), v.armor() + f.armor(), moves, Math.max(30, (int) Math.round(v.every() * f.every())), phases, v.adds(), v.bar(), v.hard(), v.headliner());
    }

    /** A form of {@code v}'s element not in {@code used} whose moves {@code room} can hold (any when the room is of no known size), or null. */
    @Nullable
    static Form pickForm(Variant v, Arena.Space room, java.util.Set<String> used, RandomSource r) {
        net.minecraft.world.entity.EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(v.entity());
        List<Form> ok = new ArrayList<>();
        for (Form f : forms(v.element())) {
            if (used.contains(f.id())) continue;
            List<Move> moves = new ArrayList<>(formed(v, f).moves());
            for (Phase p : formed(v, f).phases()) moves.addAll(p.moves());
            if (t == null || room.clear() == 0 || Arena.fits(v.tier(), t.getWidth(), t.getHeight(), moves, room)) ok.add(f);
        }
        return ok.isEmpty() ? null : ok.get(r.nextInt(ok.size()));
    }

    static synchronized Map<String, Variant> variants() {
        load();
        return variants;
    }

    static synchronized Map<String, Roster> rosters() {
        loadRosters();
        return rosters;
    }

    /**
     * One installed variant from {@code ids} that the run may hold, or null (docs/delve/ENCOUNTERS.md, "Which bosses"): never a Mythic (tier 5) boss, a tier 4
     * one only in a {@code hard} run (and there, more often than not, when the pool has one), whatever the data says: the tier is the Groid Tags' (a variant
     * type of ours goes by its base's).
     */
    @Nullable
    static Variant pick(List<String> ids, boolean hard, RandomSource r) {
        List<Variant> ok = new ArrayList<>(), tough = new ArrayList<>();
        for (String id : ids) {
            Variant v = variant(id);
            if (v == null) continue;
            int tier = tier(v.entity());
            if (tier >= 5 || (tier == 4 || v.hard()) && !hard) continue;
            (tier == 4 || v.hard() ? tough : ok).add(v);
        }
        if (!tough.isEmpty() && (ok.isEmpty() || r.nextInt(5) < 3)) return tough.get(r.nextInt(tough.size()));
        return ok.isEmpty() ? null : ok.get(r.nextInt(ok.size()));
    }

    /** As {@link #pick(List, boolean, RandomSource)}, among the variants whose body and moves {@code room} can hold; with a room of no known size, any. */
    @Nullable
    static Variant pick(List<String> ids, boolean hard, Arena.Space room, RandomSource r) {
        List<String> ok = new ArrayList<>();
        for (String id : ids) {
            Variant v = variant(id);
            if (v == null) continue;
            net.minecraft.world.entity.EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(v.entity());
            List<Move> moves = new ArrayList<>(v.moves());
            for (Phase f : v.phases()) moves.addAll(f.moves());
            if (t == null || room.clear() == 0 || Arena.fits(v.tier(), t.getWidth(), t.getHeight(), moves, room)) ok.add(id);
        }
        return pick(ok, hard, r);
    }

    /** The Dungeon Guardian of a set (id {@code guardian_<set>}): Zaevorath's clone, the keeper of floor 5 (docs/delve/PROGRESSION.md). */
    public static boolean keeper(String id) {
        return id.startsWith("guardian_");
    }

    /** A mob's Groid tier (0 none), a variant type of ours by its base's. */
    static int tier(ResourceLocation entity) {
        ResourceLocation base = VariantTypes.base(entity);
        net.minecraft.world.entity.EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(base != null ? base : entity);
        return t == null ? 0 : com.groid.cinematics.boss.BossRoster.tier(t);
    }

    private static JsonObject root() {
        try (var in = Encounters.class.getResourceAsStream("/data/groidcinematics/memory/delve/encounters.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            GroidCinematics.LOG.error("[delve] cannot read encounters.json", e);
            return new JsonObject();
        }
    }

    private static void loadRosters() {
        if (rosters != null) return;
        rosters = new HashMap<>();
        JsonObject root = root();
        if (root.has("rosters")) for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("rosters").entrySet()) rosters.put(e.getKey(), roster(e.getValue().getAsJsonObject()));
    }

    private static void loadForms() {
        if (forms != null) return;
        forms = new HashMap<>();
        JsonObject root = root();
        if (root.has("forms")) for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("forms").entrySet()) {
            List<Form> list = new ArrayList<>();
            for (JsonElement f : e.getValue().getAsJsonArray()) list.add(form(f.getAsJsonObject()));
            forms.put(e.getKey(), list);
        }
    }

    static Form form(JsonObject o) {
        return new Form(o.get("id").getAsString(), o.get("prefix").getAsString(), moves(o), o.has("phase") ? phase(o.getAsJsonObject("phase")) : null,
                dbl(o, "health", 1), dbl(o, "damage", 1), dbl(o, "speed", 1), dbl(o, "armor", 0), dbl(o, "every", 1));
    }

    private static Phase phase(JsonObject x) {
        return new Phase(x.get("at").getAsFloat(), str(x, "say", ""), moves(x), num(x, "every", 0), num(x, "adds", 0), bool(x, "ward"), bool(x, "hazard"), dbl(x, "speed", 0));
    }

    private static void load() {
        if (variants != null) return;
        elements = new HashMap<>();
        variants = new LinkedHashMap<>();
        JsonObject root = root();
        if (root.has("elements")) for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("elements").entrySet()) elements.put(e.getKey(), element(e.getKey(), e.getValue().getAsJsonObject()));
        if (root.has("variants")) for (JsonElement e : root.getAsJsonArray("variants")) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("requires") && !strings(o.getAsJsonArray("requires")).stream().allMatch(ModList.get()::isLoaded)) continue;
            ResourceLocation base = new ResourceLocation(o.get("entity").getAsString());
            if (!ForgeRegistries.ENTITY_TYPES.containsKey(base)) continue;
            Variant v = variant(o, base);
            variants.put(v.id(), v);
        }
    }

    static Variant variant(JsonObject o, ResourceLocation base) {
        List<Phase> phases = new ArrayList<>();
        if (o.has("phases")) for (JsonElement f : o.getAsJsonArray("phases")) {
            phases.add(phase(f.getAsJsonObject()));
        }
        phases.sort((a, b) -> Float.compare(b.at(), a.at()));
        List<ResourceLocation> adds = new ArrayList<>();
        if (o.has("adds")) for (String s : strings(o.getAsJsonArray("adds"))) {
            ResourceLocation id = new ResourceLocation(s);
            if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) adds.add(id);
        }
        return new Variant(o.get("id").getAsString(), o.get("name").getAsString(), str(o, "title", ""), base, Tier.valueOf(str(o, "tier", "miniboss").toUpperCase(Locale.ROOT)),
                str(o, "element", "plain"), dbl(o, "health", 1), dbl(o, "damage", 1),
                dbl(o, "speed", 1), dbl(o, "armor", 0), moves(o), num(o, "every", 80), phases, adds, !o.has("bar") || o.get("bar").getAsBoolean(), bool(o, "hard"),
                bool(o, "headliner"));
    }

    static Roster roster(JsonObject o) {
        List<Squad> squads = new ArrayList<>();
        if (o.has("squads")) for (JsonElement f : o.getAsJsonArray("squads")) {
            JsonObject x = f.getAsJsonObject();
            List<Slot> slots = new ArrayList<>();
            for (JsonElement s : x.getAsJsonArray("slots")) {
                JsonObject y = s.getAsJsonObject();
                slots.add(new Slot(Theme.Role.valueOf(y.get("role").getAsString().toUpperCase(Locale.ROOT)), num(y, "min", 1), num(y, "max", num(y, "min", 1))));
            }
            squads.add(new Squad(x.get("name").getAsString(), str(x, "say", ""), x.has("rooms") ? strings(x.getAsJsonArray("rooms")) : List.of(), slots, bool(x, "elite")));
        }
        return new Roster(str(o, "element", "plain"), list(o, "minibosses"), list(o, "guardians"), list(o, "bosses"), list(o, "nemeses"), squads);
    }

    private static Element element(String id, JsonObject o) {
        JsonObject p = o.has("particles") ? o.getAsJsonObject("particles") : new JsonObject(), s = o.has("sounds") ? o.getAsJsonObject("sounds") : new JsonObject();
        Element d = Element.PLAIN;
        return new Element(id, Element.particle(str(p, "telegraph", null), d.telegraph()), Element.particle(str(p, "burst", null), d.burst()),
                Element.particle(str(p, "linger", null), d.linger()), Element.particle(str(p, "aura", null), ParticleTypes.SMOKE),
                Element.sound(str(s, "charge", null), d.charge()), Element.sound(str(s, "impact", null), d.impact()), Element.sound(str(s, "roar", null), d.roar()),
                Element.sound(str(s, "summon", null), d.summon()), Element.sound(str(s, "hazard", null), SoundEvents.FIRE_AMBIENT), Element.effect(str(o, "effect", null)),
                num(o, "effect_ticks", 60), num(o, "effect_amp", 0), num(o, "freeze", 0), Integer.parseInt(str(o, "color", "#ff8a3d").replace("#", ""), 16),
                net.minecraft.world.BossEvent.BossBarColor.byName(str(o, "bar", "red")), Element.block(str(o, "ward", null)));
    }

    private static List<Move> moves(JsonObject o) {
        List<Move> out = new ArrayList<>();
        if (o.has("moves")) for (String s : strings(o.getAsJsonArray("moves"))) out.add(Move.valueOf(s.toUpperCase(Locale.ROOT)));
        return out;
    }

    private static List<String> list(JsonObject o, String k) {
        return o.has(k) ? strings(o.getAsJsonArray(k)) : List.of();
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : a) out.add(e.getAsString());
        return out;
    }

    private static String str(JsonObject o, String k, String d) {
        return o.has(k) ? o.get(k).getAsString() : d;
    }

    private static int num(JsonObject o, String k, int d) {
        return o.has(k) ? o.get(k).getAsInt() : d;
    }

    private static double dbl(JsonObject o, String k, double d) {
        return o.has(k) ? o.get(k).getAsDouble() : d;
    }

    private static boolean bool(JsonObject o, String k) {
        return o.has(k) && o.get(k).getAsBoolean();
    }
}
