package com.groid.cinematics.memory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.caps.CapRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The Memory Duel (docs/delve/MEMORY_HALL.md): one player against one memory boss, the same fight every time. The boss's health, damage and armor are fixed (every
 * modifier on them taken off: no Auto Leveling, depth, Pact, Unquiet or trait; then its own authored numbers, or its base times its table's multipliers); the
 * player's own stats are clamped to a ceiling while it lasts, and a blow on the boss is capped as a backstop for what attributes miss. Nobody's summons come in.
 * All numbers are {@code config/groidcinematics-duel.json}, read at the start of every duel.
 */
public final class Duel {
    private static final UUID CLAMP = UUID.fromString("3e8c1f5a-9b27-4d60-a1e4-7c0d52b8f913");
    private static final UUID FIXED = UUID.fromString("b4a6d2c9-1f73-4e85-9a0b-6c3e7d1f2a58");
    private static final Attribute[] FIXED_STATS = {Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** A boss's authored numbers; a field below 0 is left at its base. */
    record Stats(double health, double damage, double armor, double toughness) {}

    /** The file's contents. */
    record Rules(Map<ResourceLocation, Double> ceiling, double maxPerHit, double maxPerSecond, Map<ResourceLocation, Stats> bosses) {}

    private record Session(UUID player, UUID boss) {}

    private static final Map<UUID, Session> BY_PLAYER = new HashMap<>();
    private static final Set<UUID> BOSSES = ConcurrentHashMap.newKeySet();
    private static Rules rules = defaults();
    private static int clock;
    /** Checks in a row a duel's boss could not be found: a boss just summoned on a fresh plot is not visible for a moment (its chunk still loading). */
    private static final Map<UUID, Integer> UNSEEN = new HashMap<>();

    private Duel() {}

    // ---- the file ----

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-duel.json");
    }

    private static Rules defaults() {
        Map<ResourceLocation, Double> c = new LinkedHashMap<>();
        c.put(new ResourceLocation("minecraft", "generic.max_health"), 60.0);
        c.put(new ResourceLocation("minecraft", "generic.armor"), 24.0);
        c.put(new ResourceLocation("minecraft", "generic.armor_toughness"), 12.0);
        c.put(new ResourceLocation("minecraft", "generic.attack_damage"), 24.0);
        c.put(new ResourceLocation("attributeslib", "crit_chance"), 0.5);
        c.put(new ResourceLocation("attributeslib", "crit_damage"), 2.0);
        c.put(new ResourceLocation("attributeslib", "life_steal"), 0.1);
        c.put(new ResourceLocation("attributeslib", "overheal"), 0.0);
        c.put(new ResourceLocation("attributeslib", "ghost_health"), 0.0);
        c.put(new ResourceLocation("attributeslib", "current_hp_damage"), 0.0);
        c.put(new ResourceLocation("attributeslib", "armor_pierce"), 10.0);
        c.put(new ResourceLocation("attributeslib", "armor_shred"), 0.25);
        c.put(new ResourceLocation("attributeslib", "prot_pierce"), 10.0);
        c.put(new ResourceLocation("attributeslib", "prot_shred"), 0.25);
        c.put(new ResourceLocation("attributeslib", "dodge_chance"), 0.25);
        c.put(new ResourceLocation("attributeslib", "fire_damage"), 4.0);
        c.put(new ResourceLocation("attributeslib", "cold_damage"), 4.0);
        return new Rules(c, 40, 80, Map.of());
    }

    /** Reads the file (writing it with the defaults the first time); a file that cannot be read leaves the rules as they were. */
    static synchronized Rules load() {
        Path f = file();
        try {
            if (!Files.exists(f)) {
                rules = defaults();
                save(f, rules);
                return rules;
            }
            JsonObject root = GSON.fromJson(Files.readString(f), JsonObject.class);
            Rules d = defaults();
            Map<ResourceLocation, Double> ceiling = new LinkedHashMap<>();
            if (root.has("player_ceiling")) for (var e : root.getAsJsonObject("player_ceiling").entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                if (id != null) ceiling.put(id, e.getValue().getAsDouble());
            }
            Map<ResourceLocation, Stats> bosses = new LinkedHashMap<>();
            if (root.has("bosses")) for (var e : root.getAsJsonObject("bosses").entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                if (id == null || !e.getValue().isJsonObject()) continue;
                JsonObject o = e.getValue().getAsJsonObject();
                bosses.put(id, new Stats(num(o, "health"), num(o, "damage"), num(o, "armor"), num(o, "toughness")));
            }
            rules = new Rules(ceiling,
                    root.has("boss_max_per_hit") ? Math.max(0, root.get("boss_max_per_hit").getAsDouble()) : d.maxPerHit(),
                    root.has("boss_max_per_second") ? Math.max(0, root.get("boss_max_per_second").getAsDouble()) : d.maxPerSecond(),
                    bosses);
        } catch (Exception e) {
            GroidCinematics.LOG.warn("[duel] {} could not be read ({}): the duel rules stay as they were", f.getFileName(), e.toString());
        }
        return rules;
    }

    private static double num(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsDouble() : -1;
    }

    private static void save(Path f, Rules r) {
        JsonObject root = new JsonObject();
        root.addProperty("_help", "The Memory Duel (docs/delve/MEMORY_HALL.md), read at the start of every duel. player_ceiling: attribute id -> the most the player has of it in a duel "
                + "(their own stats above it are brought down to it; 0 takes it all; leave an attribute out to leave it alone). boss_max_per_hit / boss_max_per_second: the most "
                + "health the boss loses to one blow / in one second (0: no limit). bosses: entity id -> "
                + "{health, damage, armor, toughness}, the boss's fixed numbers (a field left out keeps the boss's base times its table's multiplier).");
        JsonObject c = new JsonObject();
        r.ceiling().forEach((k, v) -> c.addProperty(k.toString(), v));
        root.add("player_ceiling", c);
        root.addProperty("boss_max_per_hit", r.maxPerHit());
        root.addProperty("boss_max_per_second", r.maxPerSecond());
        JsonObject b = new JsonObject();
        JsonObject ex = new JsonObject();
        ex.addProperty("health", 600);
        ex.addProperty("damage", 14);
        ex.addProperty("armor", 10);
        b.add("_example:boss_id", ex);
        root.add("bosses", b);
        try {
            Files.createDirectories(f.getParent());
            Files.writeString(f, GSON.toJson(root));
        } catch (Exception e) {
            GroidCinematics.LOG.warn("[duel] {} could not be written ({})", f.getFileName(), e.toString());
        }
    }

    // ---- the duel ----

    /**
     * Starts a duel: {@code boss} is fixed ({@code health}/{@code damage}: its table's multipliers, {@code armor} its table's extra armor, used when the file
     * names no numbers for it), the player is clamped, their summons sent off.
     */
    public static void begin(ServerPlayer p, LivingEntity boss, double health, double damage, double armor) {
        Rules r = load();
        end(p);
        fix(boss, r, health, damage, armor);
        BY_PLAYER.put(p.getUUID(), new Session(p.getUUID(), boss.getUUID()));
        BOSSES.add(boss.getUUID());
        clamp(p, r);
        if (p.level() instanceof ServerLevel level) {
            for (Entity e : level.getEntities((Entity) null, p.getBoundingBox().inflate(96), e -> e instanceof OwnableEntity o && p.getUUID().equals(o.getOwnerUUID())))
                e.discard();
        }
        GroidCinematics.LOG.info("[duel] {} against {}: {} health, {} damage", p.getGameProfile().getName(), ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()),
                Math.round(boss.getMaxHealth()), boss.getAttribute(Attributes.ATTACK_DAMAGE) == null ? "-" : Math.round(boss.getAttributeValue(Attributes.ATTACK_DAMAGE)));
    }

    /** Ends {@code p}'s duel, if any: the clamp comes off. */
    public static void end(ServerPlayer p) {
        Session s = BY_PLAYER.remove(p.getUUID());
        if (s != null) { BOSSES.remove(s.boss()); UNSEEN.remove(s.boss()); }
        unclamp(p);
    }

    public static boolean in(ServerPlayer p) {
        return BY_PLAYER.containsKey(p.getUUID());
    }

    /** True for a boss in a duel (the damage-cap mixin's cheap check). */
    public static boolean isBoss(LivingEntity e) {
        return !BOSSES.isEmpty() && BOSSES.contains(e.getUUID());
    }

    /** The duel's backstop as a cap rule, or null when {@code e} is not a duel's boss or the backstop is off. */
    public static CapRules.Rule rule(LivingEntity e) {
        if (!isBoss(e)) return null;
        Rules r = rules;
        if (r.maxPerHit() <= 0 && r.maxPerSecond() <= 0) return null;
        return new CapRules.Rule("duel", true, r.maxPerHit(), r.maxPerSecond() > 0, 20, r.maxPerSecond());
    }

    private static void fix(LivingEntity boss, Rules r, double health, double damage, double armor) {
        Stats s = r.bosses().get(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()));
        boss.getPersistentData().remove("LEVEL");                                                     // Auto Leveling's level: its bonus is one of the modifiers below
        for (Attribute a : FIXED_STATS) {
            AttributeInstance in = boss.getAttribute(a);
            if (in == null) continue;
            for (AttributeModifier m : new ArrayList<>(in.getModifiers())) in.removeModifier(m.getId());
        }
        set(boss, Attributes.MAX_HEALTH, s == null ? -1 : s.health(), health, AttributeModifier.Operation.MULTIPLY_TOTAL);
        set(boss, Attributes.ATTACK_DAMAGE, s == null ? -1 : s.damage(), damage, AttributeModifier.Operation.MULTIPLY_TOTAL);
        set(boss, Attributes.ARMOR, s == null ? -1 : s.armor(), armor, AttributeModifier.Operation.ADDITION);
        set(boss, Attributes.ARMOR_TOUGHNESS, s == null ? -1 : s.toughness(), 0, AttributeModifier.Operation.ADDITION);
        com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> boss.setHealth(boss.getMaxHealth()));
    }

    /** {@code fixed} at or above 0: the base becomes it. Otherwise the base stays and {@code table} goes on top (a multiplier, or extra armor). */
    private static void set(LivingEntity boss, Attribute a, double fixed, double table, AttributeModifier.Operation op) {
        AttributeInstance in = boss.getAttribute(a);
        if (in == null) return;
        if (fixed >= 0) {
            in.setBaseValue(fixed);
            return;
        }
        double amount = op == AttributeModifier.Operation.MULTIPLY_TOTAL ? table - 1 : table;
        if (amount != 0) in.addPermanentModifier(new AttributeModifier(FIXED, "memory duel", amount, op));
    }

    private static void clamp(ServerPlayer p, Rules r) {
        for (var e : r.ceiling().entrySet()) {
            Attribute a = ForgeRegistries.ATTRIBUTES.getValue(e.getKey());
            AttributeInstance in = a == null ? null : p.getAttribute(a);
            if (in == null) continue;
            if (in.getModifier(CLAMP) != null) in.removeModifier(CLAMP);
            double amount = DuelMath.clamp(in.getValue(), e.getValue());
            if (amount != 0) in.addTransientModifier(new AttributeModifier(CLAMP, "memory duel ceiling", amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void unclamp(ServerPlayer p) {
        for (Attribute a : ForgeRegistries.ATTRIBUTES) {
            AttributeInstance in = p.getAttributes().hasAttribute(a) ? p.getAttribute(a) : null;
            if (in != null && in.getModifier(CLAMP) != null) in.removeModifier(CLAMP);
        }
    }

    /** Twice a second: the clamp follows the player's gear; a duel whose player left the realm or whose boss is gone ends. */
    static void tick(MinecraftServer server) {
        if (BY_PLAYER.isEmpty() || ++clock % 10 != 0) return;
        ServerLevel mem = server.getLevel(MemoryRealm.DIM);
        for (Session s : new ArrayList<>(BY_PLAYER.values())) {
            ServerPlayer p = server.getPlayerList().getPlayer(s.player());
            Entity boss = mem == null ? null : mem.getEntity(s.boss());
            if (p == null) {
                BOSSES.remove(s.boss());
                BY_PLAYER.remove(s.player());
            } else if (!p.level().dimension().equals(MemoryRealm.DIM) || boss != null && !boss.isAlive() || boss == null && UNSEEN.merge(s.boss(), 1, Integer::sum) > 20) {
                UNSEEN.remove(s.boss());
                end(p);
            } else {
                if (boss != null) UNSEEN.remove(s.boss());
                clamp(p, rules);
            }
        }
    }

    /** Nothing a duelist owns joins the realm while the duel lasts: no pets, no summons. */
    static void join(EntityJoinLevelEvent e) {
        if (BY_PLAYER.isEmpty() || e.getLevel().isClientSide || !e.getLevel().dimension().equals(MemoryRealm.DIM)) return;
        if (e.getEntity() instanceof OwnableEntity o && o.getOwnerUUID() != null && BY_PLAYER.containsKey(o.getOwnerUUID())) e.setCanceled(true);
    }
}
