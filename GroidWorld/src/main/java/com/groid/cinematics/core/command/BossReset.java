package com.groid.cinematics.core.command;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.scene.SceneManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * {@code /groid reset [boss]}: puts loaded bosses back in their dormant state, so their cutscenes play again for the next player
 * (a fight abandoned when its player left). Each boss compat registers a resetter; a boss in an unloaded chunk is not reached.
 * A boss remembers where it first stood, with the way it faced ({@link #noteOrigin}), and is put back there: bosses that spawn in
 * their own structure, in a pose, wake in the same place and attitude.
 */
public final class BossReset {
    @FunctionalInterface
    public interface Resetter {
        /** Resets every loaded boss of this kind; returns how many. */
        int reset();
    }

    private static final String ORIGIN = "GroidCineOrigin", SNAP = "snap", ACTIVE = "GroidCineActive";
    /** A boss left alone this long (world ticks, which stand still while its chunk is unloaded) is put back by itself: ten minutes. */
    public static final long IDLE = 20L * 60 * 10;

    private record Kind(String name, Class<? extends Entity> type, Predicate<Entity> one) {}

    private static final List<Kind> KINDS = new ArrayList<>();
    /** The loaded bosses of every registered kind. */
    private static final Set<Entity> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean listening;
    private static final Map<String, Resetter> ALL = new TreeMap<>();

    private BossReset() {}

    public static void register(String name, Resetter r) {
        ALL.put(name, r);
    }

    /**
     * A boss kind that can be reset one at a time ({@code one}: its director's own reset, true when it did): it is watched from the moment it
     * loads, its state at that moment kept, and it goes back to exactly that when reset by hand or after {@link #IDLE} unhit.
     */
    @SuppressWarnings("unchecked")
    public static <T extends Entity> void register(String name, Resetter all, Class<T> type, Predicate<T> one) {
        ALL.put(name, all);
        KINDS.add(new Kind(name, type, e -> one.test((T) e)));
        if (!listening) {
            listening = true;
            MinecraftForge.EVENT_BUS.register(BossReset.class);
        }
    }

    @javax.annotation.Nullable
    private static Kind kindOf(Entity e) {
        for (Kind k : KINDS) if (k.type.isInstance(e)) return k;
        return null;
    }

    /** Whether bosses put themselves back after {@link #IDLE} unhit (saved with the world; on unless switched off). */
    public static final class Auto extends SavedData {
        boolean on = true;

        static Auto load(CompoundTag t) {
            Auto a = new Auto();
            a.on = !t.contains("on") || t.getBoolean("on");
            return a;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("on", on);
            return t;
        }
    }

    private static Auto auto(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Auto::load, Auto::new, "groidcine_autoreset");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onJoin(EntityJoinLevelEvent ev) {
        Entity e = ev.getEntity();
        if (ev.getLevel().isClientSide || kindOf(e) == null) return;
        noteOrigin(e);   // before any director has touched it: this is how it was summoned or generated
        CompoundTag tag = e.getPersistentData();
        if (!tag.contains(ACTIVE)) tag.putLong(ACTIVE, ev.getLevel().getGameTime());
        WATCHED.add(e);
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent ev) {
        Entity e = ev.getEntity();
        if (!e.level().isClientSide && WATCHED.contains(e)) e.getPersistentData().putLong(ACTIVE, e.level().getGameTime());
    }

    private static final String SETTLED = "GroidCineSettled";

    private static boolean inScene(Entity e) {
        for (var s : SceneManager.active()) if (s.subjectId() == e.getId() && s.level == e.level()) return true;
        return false;
    }

    /**
     * A boss is not always what it will be the moment it joins: a structure's boss is put to sleep or on its throne a moment later by its own mod.
     * So once it has run for two seconds with nothing having touched it (no target, no hit, no scene), what it is then is what is kept; one a scene
     * or a fight has already taken hold of keeps the state it joined in.
     */
    private static void settle(Entity e) {
        CompoundTag tag = e.getPersistentData();
        tag.putBoolean(SETTLED, true);
        boolean quiet = !(e instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null)
                && !(e instanceof net.minecraft.world.entity.LivingEntity l && (l.hurtTime > 0 || l.getLastHurtByMob() != null)) && !inScene(e);
        if (!quiet) return;
        long active = tag.getLong(ACTIVE);
        tag.remove(ORIGIN);
        noteOrigin(e);
        tag.putLong(ACTIVE, active);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END || !(ev.level instanceof ServerLevel level) || WATCHED.isEmpty() || level.getGameTime() % 10 != 0) return;
        for (Entity e : new ArrayList<>(WATCHED))
            if (e.level() == level && !e.isRemoved() && e.tickCount >= 40 && !e.getPersistentData().getBoolean(SETTLED)) settle(e);
        if (level.getGameTime() % 20 != 0 || !auto(level.getServer()).on) return;
        long now = level.getGameTime();
        for (Entity e : new ArrayList<>(WATCHED)) {
            if (e.isRemoved()) {
                WATCHED.remove(e);
                continue;
            }
            if (e.level() != level || !e.isAlive() || now - e.getPersistentData().getLong(ACTIVE) <= IDLE || inScene(e)) continue;
            Kind k = kindOf(e);
            if (k != null && resetOne(k, e)) GroidCinematics.LOG.info("[cine] {} unhit for {} min: reset at {}", k.name, IDLE / 1200, e.blockPosition().toShortString());
        }
    }

    /**
     * The pack builds a boss's numbers in layers that are applied once when it first loads and then left alone (AttributeSetter's base values,
     * Auto Leveling's multiplier, the permanent potion effects: kubejs/server_scripts/fix_boss_stats.js), so a reset must never wind them
     * back. These are the parts of a saved boss that are those numbers, or the state of a fight, and so are not put back from the snapshot.
     */
    private static final String[] STATS = {"Attributes", "Health", "HealF", "AbsorptionAmount", "ActiveEffects", "ForgeData", "DeathTime", "HurtTime", "HurtByTimestamp"};
    /** A potion effect this long (ticks) is one the pack gave the boss to keep (it uses 2 000 000 000), never a fight's. */
    private static final int PERMANENT = 1_000_000;

    /**
     * The boss's own reset, then it is put back exactly as it first loaded (where it stood and which way, its pose and state), its stats
     * and permanent effects as the pack has them, and its health full; the clock for the next ten minutes starts over.
     */
    private static boolean resetOne(Kind k, Entity e) {
        List<net.minecraft.world.effect.MobEffectInstance> permanent = new ArrayList<>();
        if (e instanceof net.minecraft.world.entity.LivingEntity l)
            for (var fx : l.getActiveEffects()) if (fx.getDuration() > PERMANENT) permanent.add(new net.minecraft.world.effect.MobEffectInstance(fx));
        if (!k.one.test(e)) return false;
        restore(e);
        if (e instanceof net.minecraft.world.entity.LivingEntity l) {
            for (var fx : permanent) if (!l.hasEffect(fx.getEffect())) l.addEffect(fx);   // the directors clear every effect; these are the pack's
            BossStats.reapply(l);
            l.setAbsorptionAmount(0F);
            l.setHealth(l.getMaxHealth());
        }
        e.getPersistentData().putLong(ACTIVE, e.level().getGameTime());
        return true;
    }

    /** A boss of a registered kind put back as it first loaded (its own reset, stats, full health); false when it is not one, or its reset refused. */
    public static boolean resetKnown(Entity e) {
        Kind k = kindOf(e);
        return k != null && resetOne(k, e);
    }

    /** Its state as it first loaded put back (where it stood and which way it faced, sleep, pose, the mod's own flags), but not its stats or effects. */
    private static void restore(Entity e) {
        CompoundTag tag = e.getPersistentData();
        CompoundTag o = tag.getCompound(ORIGIN);
        if (o.isEmpty() || !o.getString("dim").equals(e.level().dimension().location().toString())) return;
        CompoundTag snap = o.getCompound(SNAP).copy();
        if (!snap.isEmpty()) {
            for (String key : STATS) snap.remove(key);
            // Legendary Monsters' bosses keep a "home" in posX/posY/posZ and go to it once awake; a structure bakes in the coordinates it was authored
            // at, which the mod itself only corrects at the first wake. Where the boss really stood is its home.
            if (snap.contains("posX") && snap.contains("posY") && snap.contains("posZ") && snap.getList("Pos", 6).size() == 3) {
                var pos = snap.getList("Pos", 6);
                snap.putInt("posX", (int) Math.floor(pos.getDouble(0)));
                snap.putInt("posY", (int) Math.floor(pos.getDouble(1)));
                snap.putInt("posZ", (int) Math.floor(pos.getDouble(2)));
            }
            e.load(snap);
        } else home(e);
        e.setDeltaMovement(Vec3.ZERO);
    }

    /** Written once, while the boss is still dormant: where it stands and which way it faces. */
    public static void noteOrigin(Entity e) {
        CompoundTag tag = e.getPersistentData();
        if (tag.contains(ORIGIN)) return;
        CompoundTag o = new CompoundTag();
        o.putDouble("x", e.getX());
        o.putDouble("y", e.getY());
        o.putDouble("z", e.getZ());
        o.putFloat("yaw", e.getYRot());
        o.putString("dim", e.level().dimension().location().toString());
        CompoundTag snap = new CompoundTag();   // all of it, for the exact reset: not the removed/passenger bits a load must not replay
        e.saveWithoutId(snap);
        snap.remove("Passengers");
        o.put(SNAP, snap);
        tag.put(ORIGIN, o);
    }

    /** Stops every scene whose subject is this entity (its end callback undoes the hold). */
    public static void stopScenes(Entity e) {
        for (var s : new java.util.ArrayList<>(com.groid.cine.scene.SceneManager.active()))
            if (s.subjectId() == e.getId() && s.level == e.level()) s.stop();
    }

    /** Back where it was first found, facing as it did. False when it never noted one (or it is in another dimension). */
    public static boolean home(Entity e) {
        CompoundTag o = e.getPersistentData().getCompound(ORIGIN);
        if (o.isEmpty() || !o.getString("dim").equals(e.level().dimension().location().toString())) return false;
        float yaw = o.getFloat("yaw");
        e.moveTo(o.getDouble("x"), o.getDouble("y"), o.getDouble("z"), yaw, 0);
        e.setDeltaMovement(Vec3.ZERO);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYHeadRot(yaw);
        if (e instanceof LivingEntity l) {
            l.setYBodyRot(yaw);
            l.yBodyRotO = yaw;
            l.yHeadRotO = yaw;
        }
        return true;
    }

    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("reset")
                .executes(ctx -> run(ctx.getSource(), null))
                .then(Commands.literal("auto")
                        .executes(ctx -> setAuto(ctx.getSource(), null))
                        .then(Commands.literal("on").executes(ctx -> setAuto(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setAuto(ctx.getSource(), false))))
                .then(Commands.argument("boss", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ALL.keySet(), b))
                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "boss")))));
    }

    /** {@code /groid reset auto [on|off]}: whether idle bosses put themselves back (no argument: flips it). */
    private static int setAuto(CommandSourceStack src, Boolean to) {
        Auto a = auto(src.getServer());
        a.on = to == null ? !a.on : to;
        a.setDirty();
        boolean on = a.on;
        src.sendSuccess(() -> Component.literal("[cine] bosses " + (on ? "now reset themselves" : "no longer reset themselves") + " after " + IDLE / 1200 + " minutes unhit"
                + " (a boss in an unloaded chunk counts the same, in world time)"), true);
        return on ? 1 : 0;
    }

    private static int run(CommandSourceStack src, String only) {
        int total = 0;
        StringBuilder sb = new StringBuilder();
        for (var en : ALL.entrySet()) {
            if (only != null && !en.getKey().equals(only)) continue;
            int n = 0;
            boolean typed = false;
            for (Kind k : KINDS) {
                if (!k.name.equals(en.getKey())) continue;
                typed = true;
                for (Entity e : new ArrayList<>(WATCHED)) if (!e.isRemoved() && e.isAlive() && k.type.isInstance(e) && resetOne(k, e)) n++;
            }
            if (!typed) n = en.getValue().reset();
            total += n;
            if (n > 0) sb.append(' ').append(en.getKey()).append('x').append(n);
        }
        if (only != null && !ALL.containsKey(only)) {
            src.sendFailure(Component.literal("[cine] no boss '" + only + "'; known: " + String.join(", ", ALL.keySet())));
            return 0;
        }
        int t = total;
        src.sendSuccess(() -> Component.literal("[cine] reset " + t + " boss(es) to how they first loaded" + (t > 0 ? ":" + sb : " (none loaded)")), true);
        return total;
    }
}
