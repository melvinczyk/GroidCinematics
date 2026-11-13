package com.groid.cinematics.boss;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.command.BossStats;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A boss's numbers as the pack gives them, put back. They come in three layers, each applied once when the boss first loads and never again, so a
 * boss summoned before a datapack or config edit keeps the old numbers: AttributeSetter's base values, Auto Leveling's level (and the bonus it
 * multiplies in), and the permanent potion effects of Configurable Mob Potion Effects (config/configurablemobpotioneffects/permanenteffects.txt).
 * All three mods are reached by reflection and optional. A miniboss keeps its level: it is rolled per spawn and grows with distance.
 * <p>
 * {@code /groid bosses fixstats}: re-apply to every loaded boss (a report first, then healed to full); {@code heal [targets]}, {@code ratio [targets]} (a selector fixes just those bosses) (keep each
 * boss's damage ratio), {@code dry} (report only), {@code effects [dry]} (the potion layer only), {@code auto [on|off]} (fix each boss as it loads,
 * once per fix run: an epoch bumped by every real run), {@code watch} (the self-resetting bosses being watched, {@code groid:stat_resetters}).
 * Ported from the pack's fix_boss_stats.js.
 */
public final class BossFix {
    private static final String STAMP = "GroidFixEpoch", BASE = "GroidFixBase";
    /** Applied duration of a permanent effect: not Integer.MAX_VALUE, which some mods add to and overflow. */
    private static final int FX_DURATION = 2_000_000_000;
    /** An effect longer than this (ticks) is a permanent stamp, never something a fight did: 30 minutes. */
    private static final int FX_PERMANENT = 20 * 60 * 30;
    private static final Set<LivingEntity> WATCH = Collections.newSetFromMap(new WeakHashMap<>());
    private static Effects effects;
    private static boolean warned;

    public enum Heal { FULL, RATIO, NONE }

    public record Result(float before, float after, boolean levelled, List<String> fx) {}

    private BossFix() {}

    // ------------------------------------------------------------------ one boss

    /** After an abandoned fight: the pack's numbers back, every effect the fight put on it gone, full health, and nobody's target any more. */
    public static void restore(LivingEntity e) {
        BossFights.quietly(() -> {
            List<MobEffectInstance> keep = new ArrayList<>();
            for (MobEffectInstance fx : e.getActiveEffects()) if (fx.getDuration() > FX_PERMANENT) keep.add(new MobEffectInstance(fx));
            e.removeAllEffects();
            keep.forEach(e::addEffect);
            fix(e, Heal.FULL);
            e.setAbsorptionAmount(0);
            e.clearFire();
            e.setLastHurtByMob(null);
            e.setLastHurtByPlayer(null);
            if (e instanceof Mob m) m.setTarget(null);
            e.setHealth(e.getMaxHealth());
        });
    }

    public static Result fix(LivingEntity e, Heal heal) {
        if (com.groid.cinematics.memory.delve.Norm.normalized(e) || com.groid.cinematics.memory.Duel.isBoss(e))   // its numbers are the delve's or the duel's: the pack's would undo them
            return new Result(e.getMaxHealth(), e.getMaxHealth(), false, List.of());
        float before = e.getMaxHealth(), hp = e.getHealth();
        boolean[] lv = {false};
        List<String> fx = new ArrayList<>();
        BossFights.quietly(() -> {
            BossStats.reapply(e);                                                                      // AttributeSetter's values, Auto Leveling's bonus
            com.groid.cinematics.memory.delve.Levels.strip(e);                                         // none in the memory realm
            if (!e.getType().is(BossRoster.MINIBOSSES) && !com.groid.cinematics.memory.delve.Levels.barred(e)) lv[0] = level(e);
            fx.addAll(effects(e, false));
            float after = e.getMaxHealth();
            if (heal == Heal.FULL) e.setHealth(after);
            else if (heal == Heal.RATIO && before > 0 && after != before) e.setHealth(Math.max(1, Math.min(after, hp / before * after)));
        });
        record(e);
        return new Result(before, e.getMaxHealth(), lv[0], fx);
    }

    /** The level the boss's Auto Leveling settings pin (a boss's starting level is its level), stamped and its bonus applied; true when it changed. */
    private static boolean level(LivingEntity e) {
        try {
            Class<?> events = Class.forName("daripher.autoleveling.event.MobsLevelingEvents");
            Object settings = Class.forName("daripher.autoleveling.data.EntitiesLevelingSettingsReloader")
                    .getMethod("getSettingsForEntity", net.minecraft.world.entity.EntityType.class).invoke(null, e.getType());
            if (settings == null) return false;
            int want = (int) settings.getClass().getMethod("startingLevel").invoke(settings);
            int max = (int) settings.getClass().getMethod("maxLevel").invoke(settings);
            if (max > 0 && want > max) want = max;
            int have = (int) events.getMethod("getLevel", LivingEntity.class).invoke(null, e);
            if (have != want) events.getMethod("setLevel", LivingEntity.class, int.class).invoke(null, e, want);
            events.getMethod("applyAttributeBonuses", LivingEntity.class).invoke(null, e);
            return have != want;
        } catch (ClassNotFoundException none) {
            return false;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            if (!warned) GroidCinematics.LOG.warn("[bosses] could not set an Auto Leveling level ({}); levels left alone", ex.toString());
            warned = true;
            return false;
        }
    }

    // ------------------------------------------------------------------ the potion layer

    /** permanenteffects.txt: per entity id, effect id -> level (1 = level I); {@code roster} every effect the file governs. */
    private record Effects(Map<String, Map<String, Integer>> byEntity, Set<String> roster, String error) {}

    private static Effects effectsConfig() {
        if (effects != null) return effects;
        Path f = FMLPaths.CONFIGDIR.get().resolve("configurablemobpotioneffects").resolve("permanenteffects.txt");
        Map<String, Map<String, Integer>> by = new HashMap<>();
        Set<String> roster = new HashSet<>();
        if (!Files.exists(f)) return effects = new Effects(by, roster, "no " + f.getFileName());
        try {
            boolean first = true;
            for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                int sep = line.indexOf("' : '");
                if (sep < 0) continue;
                if (!first && !line.matches(".*lvl:[1-9].*")) continue;                                  // nearly every line sets nothing
                String ent = line.substring(line.indexOf('\'') + 1, sep), body = line.substring(sep + 5);
                int end = body.lastIndexOf('\'');
                if (end >= 0) body = body.substring(0, end);
                for (String piece : body.split("\\|")) {
                    int c = piece.indexOf(',');
                    if (c < 0) continue;
                    String eff = piece.substring(0, c);
                    if (first) roster.add(eff);                                                       // every line carries the whole roster
                    int lvl = 0;
                    for (String kv : piece.substring(c + 1).split(",")) if (kv.startsWith("lvl:")) lvl = Integer.parseInt(kv.substring(4).trim());
                    if (lvl >= 1) by.computeIfAbsent(ent, k -> new HashMap<>()).merge(eff, lvl, Math::max);
                }
                first = false;
            }
            return effects = new Effects(by, roster, null);
        } catch (Exception ex) {
            return effects = new Effects(by, roster, "unreadable: " + ex);
        }
    }

    /** Bring one boss's permanent effects in line with the config; what changed, as "+id lvl:N" / "-id lvl:N". */
    private static List<String> effects(LivingEntity e, boolean dry) {
        Effects cfg = effectsConfig();
        List<String> out = new ArrayList<>();
        if (cfg.error != null) return out;
        Map<String, Integer> want = cfg.byEntity.getOrDefault(BossRoster.id(e.getType()), Map.of());
        for (MobEffectInstance fx : new ArrayList<>(e.getActiveEffects())) {
            if (fx.getDuration() <= FX_PERMANENT) continue;
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(fx.getEffect());
            if (id == null || !cfg.roster.contains(id.toString())) continue;
            int lvl = fx.getAmplifier() + 1;
            if (want.getOrDefault(id.toString(), 0) == lvl) continue;
            out.add("-" + id + " lvl:" + lvl);
            if (!dry) e.removeEffect(fx.getEffect());
        }
        for (var w : want.entrySet()) {
            MobEffect eff = BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.tryParse(w.getKey()));
            if (eff == null) continue;
            MobEffectInstance cur = e.getEffect(eff);
            if (cur != null && cur.getDuration() > FX_PERMANENT && cur.getAmplifier() + 1 == w.getValue()) continue;
            out.add("+" + w.getKey() + " lvl:" + w.getValue());
            if (!dry) e.addEffect(new MobEffectInstance(eff, FX_DURATION, w.getValue() - 1, false, false, false));
        }
        return out;
    }

    // ------------------------------------------------------------------ auto: each boss fixed as it loads; the watchdog for self-resetting bosses

    /** {epoch, auto}, saved with the world. The epoch is bumped by every real fix run, so every boss in the world is stale again. */
    static final class State extends SavedData {
        int epoch = 1;
        boolean auto;

        static State of(MinecraftServer s) {
            return s.overworld().getDataStorage().computeIfAbsent(State::load, State::new, "groidcinematics_bossfix");
        }

        static State load(CompoundTag t) {
            State s = new State();
            s.epoch = Math.max(1, t.getInt("epoch"));
            s.auto = t.getBoolean("auto");
            return s;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putInt("epoch", epoch);
            t.putBoolean("auto", auto);
            return t;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void join(EntityJoinLevelEvent ev) {
        if (!(ev.getLevel() instanceof ServerLevel level) || !(ev.getEntity() instanceof LivingEntity e) || !BossRoster.tracked(e.getType())) return;
        if (e.getType().is(BossRoster.RESETTERS)) WATCH.add(e);
        // just summoned: healed on the next tick, this boss only (the dragon by any way it comes: the crystals, a scroll, /summon; it otherwise wakes at 4000)
        if (!ev.loadedFromDisk() && (!BossRoster.summon(e) || e.getType() == net.minecraft.world.entity.EntityType.ENDER_DRAGON)) FRESH.put(e, Heal.FULL);
        State st = State.of(level.getServer());
        if (!st.auto || e.getPersistentData().getInt(STAMP) == st.epoch) return;
        FRESH.putIfAbsent(e, Heal.RATIO);                                                             // a boss loading mid-fight keeps what was taken off it
    }

    /** Bosses that just came into the world (not from disk): fixed and healed once, after their own setup has run. */
    private static final Map<LivingEntity, Heal> FRESH = new java.util.LinkedHashMap<>();

    @SubscribeEvent
    public static void fresh(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END || FRESH.isEmpty()) return;
        Map<LivingEntity, Heal> now = new java.util.LinkedHashMap<>(FRESH);
        FRESH.clear();
        for (var en : now.entrySet()) {                                                               // after the other mods' own setup of the boss has run
            LivingEntity e = en.getKey();
            if (!e.isAlive() || e.isRemoved()) continue;
            Heal heal = en.getValue() == Heal.FULL && BossFights.live(e) != null ? Heal.RATIO : en.getValue();
            Result r = fix(e, heal);
            State st = State.of(ev.getServer());
            e.getPersistentData().putInt(STAMP, st.epoch);
            if (r.after != r.before || !r.fx.isEmpty())
                GroidCinematics.LOG.info("[bosses] auto fix: {} {} -> {} hp {}", BossRoster.id(e.getType()), Math.round(r.before), Math.round(r.after), String.join(" ", r.fx));
        }
    }

    private static void record(LivingEntity e) {
        var a = e.getAttribute(Attributes.MAX_HEALTH);
        if (a != null) e.getPersistentData().putDouble(BASE, a.getBaseValue());
    }

    /** Bosses that overwrite their own stats after loading: when the base health moves, the pack's numbers go back on. */
    @SubscribeEvent
    public static void watchdog(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END || ev.getServer().getTickCount() % 20 != 0 || WATCH.isEmpty() || !State.of(ev.getServer()).auto) return;
        for (LivingEntity e : new ArrayList<>(WATCH)) {
            if (e.isRemoved() || !e.isAlive()) {
                WATCH.remove(e);
                continue;
            }
            var a = e.getAttribute(Attributes.MAX_HEALTH);
            CompoundTag t = e.getPersistentData();
            if (a == null || t.contains(BASE) && Math.abs(a.getBaseValue() - t.getDouble(BASE)) < 0.5) continue;
            boolean known = t.contains(BASE), calm = BossFights.live(e) == null && !BossFights.ending(e);
            Result r = fix(e, known && calm ? Heal.FULL : Heal.RATIO);
            GroidCinematics.LOG.info("[bosses] reset caught: {} {} -> {} hp{}", BossRoster.id(e.getType()), Math.round(r.before), Math.round(r.after),
                    known && calm ? " (healed, not in a fight)" : " (damage ratio kept)");
        }
    }

    // ------------------------------------------------------------------ /groid bosses fixstats

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("fixstats")
                .executes(c -> run(c.getSource(), Heal.FULL, true, true, null))
                .then(Commands.literal("heal").executes(c -> run(c.getSource(), Heal.FULL, false, true, null))
                        .then(Commands.argument("targets", EntityArgument.entities()).executes(c -> run(c.getSource(), Heal.FULL, false, true, EntityArgument.getEntities(c, "targets")))))
                .then(Commands.literal("ratio").executes(c -> run(c.getSource(), Heal.RATIO, false, true, null))
                        .then(Commands.argument("targets", EntityArgument.entities()).executes(c -> run(c.getSource(), Heal.RATIO, false, true, EntityArgument.getEntities(c, "targets")))))
                .then(Commands.literal("dry").executes(c -> run(c.getSource(), Heal.NONE, true, false, null)))
                .then(Commands.literal("effects").executes(c -> fx(c.getSource(), false)).then(Commands.literal("dry").executes(c -> fx(c.getSource(), true))))
                .then(Commands.literal("auto").executes(c -> auto(c.getSource(), null))
                        .then(Commands.literal("on").executes(c -> auto(c.getSource(), true)))
                        .then(Commands.literal("off").executes(c -> auto(c.getSource(), false))))
                .then(Commands.literal("watch").executes(c -> {
                    List<String> l = new ArrayList<>();
                    for (LivingEntity e : WATCH) if (!e.isRemoved()) l.add(BossRoster.id(e.getType()) + " @ " + e.blockPosition().toShortString());
                    c.getSource().sendSuccess(() -> Component.literal("[bosses] watching " + l.size() + " self-resetting boss(es)" + (l.isEmpty() ? "" : ": " + String.join(", ", l))), false);
                    return l.size();
                }));
    }

    private static List<LivingEntity> loaded(MinecraftServer s) {
        List<LivingEntity> out = new ArrayList<>();
        for (ServerLevel lv : s.getAllLevels())
            for (Entity e : lv.getAllEntities()) if (e instanceof LivingEntity l && l.isAlive() && BossRoster.tracked(l.getType())) out.add(l);
        return out;
    }

    /** A report of what would change ({@code report}), then the fix itself unless {@code heal} is NONE. */
    private static int run(CommandSourceStack src, Heal heal, boolean report, boolean apply, java.util.Collection<? extends Entity> only) {
        effects = null;                                                                               // a config edit counts from this run
        List<LivingEntity> bosses = new ArrayList<>(only == null ? loaded(src.getServer()) : List.of());
        if (only != null) for (Entity t : only) if (t instanceof LivingEntity l && l.isAlive() && BossRoster.tracked(l.getType())) bosses.add(l);
        if (report) {
            int stale = 0;
            for (LivingEntity e : bosses) {
                List<String> fx = effects(e, true);
                if (!fx.isEmpty()) stale++;
                if (!fx.isEmpty()) src.sendSuccess(() -> Component.literal(" " + BossRoster.id(e.getType()) + " " + String.join(" ", fx)), false);
            }
            int st = stale;
            src.sendSuccess(() -> Component.literal("[bosses] " + bosses.size() + " loaded boss(es); " + st + " with effects to change" + (apply ? "; fixing:" : " (dry run)")), false);
        }
        if (!apply) return bosses.size();
        State state = State.of(src.getServer());
        if (only == null) {                                                                           // a targeted fix leaves every other boss stale
            state.epoch++;
            state.setDirty();
        }
        int changed = 0;
        for (LivingEntity e : bosses) {
            float hp = e.getHealth();
            Result r = fix(e, heal);
            e.getPersistentData().putInt(STAMP, state.epoch);
            boolean healed = Math.round(e.getHealth()) != Math.round(hp);
            if (Math.round(r.before) != Math.round(r.after) || r.levelled || !r.fx.isEmpty() || healed) {                     // a boss only healed is named too
                changed++;
                src.sendSuccess(() -> Component.literal(" " + BossRoster.id(e.getType()) + " " + Math.round(r.before) + " -> " + Math.round(r.after) + " hp"
                        + (healed ? ", healed " + Math.round(hp) + " -> " + Math.round(e.getHealth()) : "")
                        + (r.levelled ? ", level set" : "") + (r.fx.isEmpty() ? "" : ", " + String.join(" ", r.fx))), false);
            }
        }
        int n = changed;
        src.sendSuccess(() -> Component.literal("[bosses] fixed " + bosses.size() + " boss(es), " + n + " changed, " + (heal == Heal.FULL ? "healed to full" : heal == Heal.RATIO ? "damage ratio kept" : "health untouched")
                + "; epoch " + state.epoch + (state.auto ? " (auto fixes the rest as they load)" : " (bosses in unloaded chunks: /groid bosses fixstats auto on)")), true);
        return bosses.size();
    }

    private static int fx(CommandSourceStack src, boolean dry) {
        effects = null;
        Effects cfg = effectsConfig();
        if (cfg.error != null) {
            src.sendFailure(Component.literal("[bosses] permanenteffects.txt: " + cfg.error));
            return 0;
        }
        int n = 0;
        for (LivingEntity e : loaded(src.getServer())) {
            List<String> l = new ArrayList<>();
            BossFights.quietly(() -> l.addAll(effects(e, dry)));
            if (l.isEmpty()) continue;
            n++;
            src.sendSuccess(() -> Component.literal(" " + BossRoster.id(e.getType()) + " " + String.join(" ", l)), false);
        }
        int m = n;
        src.sendSuccess(() -> Component.literal("[bosses] " + m + " boss(es) " + (dry ? "would change" : "changed") + " (" + cfg.byEntity.size() + " entities set in the config)"), true);
        return n;
    }

    private static int auto(CommandSourceStack src, Boolean on) {
        State s = State.of(src.getServer());
        if (on != null) {
            s.auto = on;
            s.setDirty();
        }
        src.sendSuccess(() -> Component.literal("[bosses] auto fix is " + (s.auto ? "ON: every boss is fixed as it loads (epoch " + s.epoch + "), and self-resetting bosses are watched" : "OFF")), on != null);
        return s.auto ? 1 : 0;
    }
}
