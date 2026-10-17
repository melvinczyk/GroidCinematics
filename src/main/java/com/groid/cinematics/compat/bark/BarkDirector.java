package com.groid.cinematics.compat.bark;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The bosses' voices in the fight itself (the cutscenes have theirs): a short line when a blow lands on one, now and then while it fights,
 * when a player falls to it, and as it nears its end. Bosses are known by class name, so none of their mods is needed to load this.
 * Lines are {@code voice.<bank>.b_<kind><n>} (tools/gen_voice.py BARKS); it never speaks over a scene, and never twice in a few seconds.
 */
public final class BarkDirector {
    private record Boss(String bank, int hurt, int idle, int kill, int low) {}

    private static final Map<String, Boss> BOSSES = Map.of(
            "Ignis_Entity", new Boss("ignis", 3, 4, 3, 2),
            "UnderworldKnightEntity", new Boss("helvar", 3, 4, 3, 2),
            "Scylla_Entity", new Boss("scylla", 3, 4, 3, 2),
            "Maledictus_Entity", new Boss("maledictus", 3, 4, 3, 2),
            "AzazelEntity", new Boss("azazel", 3, 4, 3, 2),
            "TheObliteratorEntity", new Boss("obliterator", 3, 4, 3, 2),
            "PaimonEntity", new Boss("paimon", 2, 2, 2, 2));

    private static final int HEARD = 48, COOLDOWN = 160, IDLE_MIN = 500, IDLE_RANGE = 500;
    private static final String LAST = "GroidBarkLast", LOW = "GroidBarkLow";

    private static final Set<LivingEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<LivingEntity, long[]> CLOCK = new WeakHashMap<>();   // [0] no bark before, [1] idle due

    private BarkDirector() {}

    private static Boss boss(Object e) {
        for (Class<?> c = e.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            Boss b = BOSSES.get(c.getSimpleName());
            if (b != null) return b;
        }
        return null;
    }

    private static boolean on() {
        return CineConfig.ENABLED.get() && CineConfig.BARKS.get();
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity e) || boss(e) == null) return;
        TRACKED.add(e);
    }

    /** A blow on the boss: now and then a taunt, and the two lines near the end (once each). */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity e = event.getEntity();
        Boss b = boss(e);
        if (b == null || !(e.level() instanceof ServerLevel level) || !on() || !(event.getSource().getEntity() instanceof Player)) return;
        float left = (e.getHealth() - event.getAmount()) / e.getMaxHealth();
        int stage = left < 0.12F ? 2 : left < 0.3F ? 1 : 0;
        int seen = e.getPersistentData().getInt(LOW);
        if (stage > seen && e.isAlive() && left > 0) {
            e.getPersistentData().putInt(LOW, stage);
            say(level, e, b, "b_low" + stage, true);
        } else if (e.getRandom().nextFloat() < 0.3F) {
            say(level, e, b, "b_hurt" + (1 + e.getRandom().nextInt(b.hurt)), false);
        }
    }

    /** A player falls to it (or to what it is fighting beside): it says so. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level) || !on()) return;
        for (LivingEntity e : new ArrayList<>(TRACKED)) {
            Boss b = boss(e);
            if (b == null || e.level() != level || !e.isAlive() || e.distanceToSqr(p) > 40 * 40) continue;
            boolean mine = event.getSource().getEntity() == e || (e instanceof Mob m && m.getTarget() == p);
            if (mine) {
                say(level, e, b, "b_kill" + (1 + e.getRandom().nextInt(b.kill)), true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TRACKED.isEmpty() || !on()) return;
        for (LivingEntity e : new ArrayList<>(TRACKED)) {
            if (e.isRemoved()) {
                TRACKED.remove(e);
                continue;
            }
            if (e.tickCount % 20 != 0 || !e.isAlive() || !(e.level() instanceof ServerLevel level)) continue;
            if (!(e instanceof Mob m) || !(m.getTarget() instanceof Player)) continue;
            long[] clock = CLOCK.computeIfAbsent(e, k -> new long[]{0, level.getGameTime() + 200 + e.getRandom().nextInt(IDLE_RANGE)});
            if (level.getGameTime() < clock[1]) continue;
            Boss b = boss(e);
            if (say(level, e, b, "b_idle" + (1 + e.getRandom().nextInt(b.idle)), false)) clock[1] = level.getGameTime() + IDLE_MIN + e.getRandom().nextInt(IDLE_RANGE);
        }
    }

    private static boolean inScene(ServerLevel level, LivingEntity e) {
        for (ActiveScene s : SceneManager.active()) {
            if (s.stopped || s.level != level) continue;
            if (s.subjectId() == e.getId() || s.anchor.distanceToSqr(e.position()) < 80 * 80) return true;
        }
        return false;
    }

    /**
     * A line the fight itself calls for (Helvar's moves: "Hold still." as he draws souls, "Rise." as his dead climb out): said over the
     * cooldown, and a line not recorded yet is still sent, as a subtitle only (new lines waiting on the user's wording).
     */
    public static boolean cue(LivingEntity e, String line) {
        Boss b = boss(e);
        return b != null && e.level() instanceof ServerLevel level && on() && say(level, e, b, line, true, true);
    }

    private static boolean say(ServerLevel level, LivingEntity e, Boss b, String line, boolean force) {
        return say(level, e, b, line, force, false);
    }

    /** Says a line to everyone near enough: unless it is too soon, a scene is playing, or it is the line it said last. {@code force}: ignores the cooldown. */
    private static boolean say(ServerLevel level, LivingEntity e, Boss b, String line, boolean force, boolean unvoiced) {
        long now = level.getGameTime();
        long[] clock = CLOCK.computeIfAbsent(e, k -> new long[]{0, now + 200 + e.getRandom().nextInt(IDLE_RANGE)});
        if (!e.isAlive() || inScene(level, e) || (!force && now < clock[0]) || (force && now < clock[0] - COOLDOWN + 40)) return false;
        // a line not recorded yet (its voice is not in the jar) is not said, unless the fight calls for it (subtitled only)
        if (!unvoiced && com.groid.cinematics.cinema.scene.VoiceBank.ticks(b.bank, line, -1) <= 0) return false;
        if (!unvoiced && line.equals(e.getPersistentData().getString(LAST))) return false;    // a move's cue is said every time
        e.getPersistentData().putString(LAST, line);
        clock[0] = now + COOLDOWN;
        int sent = 0;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.distanceToSqr(e) > HEARD * HEARD) continue;
            CineNetwork.send(p, new CineNetwork.Bark(b.bank, line));
            sent++;
        }
        return sent > 0;
    }
}
