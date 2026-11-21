package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.army.Units;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.unusual.block_factorys_bosses.configuration.ServerConfiguration;
import net.unusual.block_factorys_bosses.entity.boss.AbstractBossEntity;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import net.unusual.block_factorys_bosses.util.BossHandling;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Helvar's scenes, on the server: when each starts, and Helvar held to its beats. Block Factory's own cinematics are never
 * let start: ours play in their place, and his state machine is driven past them by hand.
 * <ul>
 * <li><b>The Ledger of the Kept</b> (intro): Helvar waits in his hall (boss phase -1). Block Factory would wake him when a
 *     player comes within 16 blocks; we start first, at {@link #WAKE} blocks, and if it ever beats us (a teleport) we take
 *     it over. Through the scene his state is parked (its private {@code state}/{@code timer} set by reflection, no
 *     animation sent) so his own intro never runs; at the end he is phase 0, idle, on you.</li>
 * <li><b>Not Yet</b>: his first life ends (phase 1, {@code fake_dead}). Held there while ours plays, then made what his own
 *     resurrection would have made him: phase 2, transformed, healed, his health gates reset.</li>
 * <li><b>Entered</b>: his death ({@code dead}): its timer held until our release, so he dies (and drops) on our beat.</li>
 * </ul>
 * Every fight plays every scene. Entity Respawner re-forms him where he died with none of his saved state (and his base 250
 * health): a re-formed Helvar is put back on the dais he was first found on ({@link HelvarThrones}), given his configured
 * health, and set waiting, so the next challenger walks into the whole thing again.
 */
public final class HelvarDirector {
    private static final String HELD = "GroidCineHeld";
    /** Blocks (horizontal) at which he wakes for us: more than Block Factory's 16, so ours starts first. */
    private static final double WAKE = 24;
    private static final Set<UnderworldKnightEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<UnderworldKnightEntity> FRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static Field stateField, timerField, bossEventField;

    private HelvarDirector() {}

    // ------------------------------------------------------------------ his state machine, by hand

    private static Field field(Class<?> c, String name) throws NoSuchFieldException {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /** Parks him in {@code name} without sending its animation, its timer at {@code timer}. */
    static void park(UnderworldKnightEntity h, String name, int timer) {
        try {
            if (stateField == null) {
                stateField = field(AbstractBossEntity.class, "state");
                timerField = field(AbstractBossEntity.class, "timer");
            }
            AbstractBossEntity.State s = h.getStates().get(name);
            if (s != null && h.getState() != s) stateField.set(h, s);
            timerField.setInt(h, timer);
        } catch (ReflectiveOperationException e) {
            GroidCinematics.LOG.error("[cine] Helvar: cannot reach his state machine", e);
        }
    }

    static void clampTimer(UnderworldKnightEntity h, int max) {
        try {
            if (timerField == null) timerField = field(AbstractBossEntity.class, "timer");
            if (timerField.getInt(h) > max) timerField.setInt(h, max);
        } catch (ReflectiveOperationException e) {
            GroidCinematics.LOG.error("[cine] Helvar: cannot reach his timer", e);
        }
    }

    private static void setFlag(UnderworldKnightEntity h, String name, boolean v) {
        try {
            field(UnderworldKnightEntity.class, name).setBoolean(h, v);
        } catch (ReflectiveOperationException e) {
            GroidCinematics.LOG.warn("[cine] Helvar: no field {}", name);
        }
    }

    @Nullable
    static ServerBossEvent bossEvent(UnderworldKnightEntity h) {
        try {
            if (bossEventField == null) bossEventField = field(AbstractBossEntity.class, "bossEvent");
            return (ServerBossEvent) bossEventField.get(h);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ tracking him

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof UnderworldKnightEntity h) || !(event.getLevel() instanceof ServerLevel)) return;
        if (h.getPersistentData().getBoolean(HelvarVillain.TAG)) {
            // the opening's own Helvar: a prop for one scene, none of the fight's logic (gone if it was saved mid-scene)
            if (event.loadedFromDisk()) h.discard();
            return;
        }
        TRACKED.add(h);
        if (event.loadedFromDisk()) {
            if (h.getPersistentData().contains(HELD)) release(h, true);
        } else {
            FRESH.add(h);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        if (!CineConfig.on(CineConfig.HELVAR)) return;
        for (UnderworldKnightEntity h : new ArrayList<>(TRACKED)) {
            if (h.level() != level) continue;
            if (h.isRemoved()) {
                TRACKED.remove(h);
                HelvarFight.end(level, h);
                continue;
            }
            if (FRESH.remove(h)) settle(level, h);
            if (inScene(h)) continue;
            int phase = h.getBossPhase();
            String state = h.getState().name();
            if (phase == -1) {
                if (level.getGameTime() % 40 == 0) HelvarThrones.get(level).note(h);
                com.groid.cinematics.core.command.BossReset.noteOrigin(h);
                if (state.equals("intro") || challenger(level, h) != null) startIntro(level, h, challenger(level, h));
            } else if (phase == 1 && state.equals("fake_dead") && h.getTimer() <= 4) {
                startFall(level, h);
            } else if (state.equals("dead") && h.getTimer() <= 4) {
                startDeath(level, h);
            } else if ((phase == 0 || phase == 2 || phase == 3) && !state.equals("intro") && !state.equals("fake_dead") && !state.equals("dead")) {
                HelvarFight.tick(level, h);
            }
        }
    }

    /** A Helvar just made (re-formed by Entity Respawner, an egg, a summon): put on his dais if he has one, waiting. */
    private static void settle(ServerLevel level, UnderworldKnightEntity h) {
        if (h.getBossPhase() != 0 || h.getEntityData().get(AbstractBossEntity.DATA_BATTLE_TIME) > 0) return;
        boolean reformed = h.getTags().contains("create-from-soul-entity");
        HelvarThrones.Throne t = HelvarThrones.get(level).nearest(h.position(), 200);
        if (t != null) {
            Vec3 at = Vec3.atBottomCenterOf(t.pos());
            h.moveTo(at.x, at.y, at.z, t.facing().toYRot(), 0);
            h.getEntityData().set(UnderworldKnightEntity.DATA_HOME, Optional.of(t.pos()));
            h.getEntityData().set(UnderworldKnightEntity.DATA_HOME_FACING, Optional.of(t.facing()));
            face(h, t.facing().toYRot());
        }
        if (reformed) {
            // re-formed with none of his saved state: his configured strength back (his spawn would have set it)
            var hp = h.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) hp.setBaseValue(ServerConfiguration.KNIGHT_HEALTH.get());
            var armor = h.getAttribute(Attributes.ARMOR);
            if (armor != null) armor.setBaseValue(ServerConfiguration.KNIGHT_ARMOR.get());
            var atk = h.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) atk.setBaseValue(ServerConfiguration.KNIGHT_ATK.get());
            h.setHealth(h.getMaxHealth());
        }
        h.setBossPhase(-1);
        GroidCinematics.LOG.info("[cine] Helvar {} at {}: waiting{}", reformed ? "re-formed" : "made", h.blockPosition().toShortString(),
                t != null ? " on his dais" : "");
    }

    @Nullable
    private static Player challenger(ServerLevel level, UnderworldKnightEntity h) {
        Player best = null;
        double bd = Double.MAX_VALUE;
        for (Player p : level.players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            double dy = p.getY() - h.getY();
            if (dy < -6 || dy > 20) continue;
            double d = p.position().subtract(h.position()).horizontalDistance();
            if (d <= WAKE && d < bd) {
                bd = d;
                best = p;
            }
        }
        return best;
    }

    private static boolean inScene(UnderworldKnightEntity h) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == h.getId() && s.level == h.level()) return true;
        return false;
    }

    public static float frontYawOf(UnderworldKnightEntity h) {
        return frontYaw(h);
    }

    /** The way his hall faces (the dais towards the door), else his body. */
    static float frontYaw(UnderworldKnightEntity h) {
        Optional<Direction> d = h.getEntityData().get(UnderworldKnightEntity.DATA_HOME_FACING);
        return d.map(Direction::toYRot).orElse(h.getYRot());
    }

    private static float yawTo(Entity from, @Nullable Entity to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from.position());
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ the Ledger of the Kept

    /** Starts the intro now (dev: {@code /groid helvar intro}); he is put in his waiting phase first. */
    public static void begin(ServerLevel level, UnderworldKnightEntity h) {
        if (inScene(h)) return;
        h.setBossPhase(-1);
        park(h, "idle", 0);
        startIntro(level, h, level.getNearestPlayer(h, 64));
    }

    private static void startIntro(ServerLevel level, UnderworldKnightEntity h, @Nullable Player who) {
        HelvarFight.end(level, h);
        HelvarBeats.Intro b = new HelvarBeats.Intro();
        float yaw = frontYaw(h);
        Vec3 at = h.position();
        hold(h, "intro");
        // his own intro, if it beat us to it: its animation stopped on every client (they fall back to his waiting pose)
        h.stopTriggeredAnimation("main_controller", "intro");
        park(h, "intro", -100000);
        ActiveScene scene = SceneManager.start(level, HelvarBeats.INTRO, at, yaw, b.end, (s, t) -> {
            if (!h.isAlive() || h.isRemoved()) {
                s.stop();
                return;
            }
            park(h, "intro", -100000);
            h.setDeltaMovement(Vec3.ZERO);
            h.setPos(at.x, at.y, at.z);
            face(h, yaw);
            if (t == b.title) {
                // his phase begins under his name: his bar (his music waits for the fight: no music under a scene)
                h.setBossPhase(0);
            }
        }, () -> {
            boolean done = h.getBossPhase() == 0;
            release(h, false);
            if (!done) {
                // stopped early (the server going down, a /groid scene stop): he waits again
                h.setBossPhase(-1);
                park(h, "idle", 0);
            } else {
                h.setState("idle");
                Player p = level.getNearestPlayer(h, 48);
                if (p instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) h.setTarget(sp);
            }
        });
        scene.setSubject(h);
        GroidCinematics.LOG.info("[cine] Helvar wakes for {}", who == null ? "nobody" : who.getName().getString());
    }

    // ------------------------------------------------------------------ Not Yet

    /** Dev: ends his first life now (as if he had been brought to nothing). */
    public static void fell(UnderworldKnightEntity h) {
        if (h.getBossPhase() <= 0) {
            h.setBossPhase(0);
            h.shouldCancelDeath();
        }
    }

    private static void startFall(ServerLevel level, UnderworldKnightEntity h) {
        HelvarFight.end(level, h);
        HelvarBeats.Fall b = new HelvarBeats.Fall();
        Player near = level.getNearestPlayer(h, 64);
        float yaw = yawTo(h, near, h.getYRot());
        Vec3 at = h.position();
        hold(h, "fall");
        ActiveScene scene = SceneManager.start(level, HelvarBeats.FALL, at, yaw, b.end, (s, t) -> {
            if (!h.isAlive() || h.isRemoved()) {
                s.stop();
                return;
            }
            // held in his own collapse until the souls lift him (his fake death's timer never runs out)
            if (h.getState().name().equals("fake_dead")) clampTimer(h, 80);
            h.setDeltaMovement(Vec3.ZERO);
            h.setPos(at.x, h.getY(), at.z);
            face(h, yaw);
            if (t == b.rise + 20) {
                h.getEntityData().set(UnderworldKnightEntity.DATA_TRANSFORMED, true);
                ServerBossEvent bar = bossEvent(h);
                if (bar != null) BossHandling.updateBossType(bar, 7);
                // he has risen: let go of his collapse (its animation holds the last frame, lying, under ours until stopped)
                h.setState("idle");
            }
        }, () -> {
            release(h, false);
            // what his own resurrection leaves him as
            h.getEntityData().set(UnderworldKnightEntity.DATA_TRANSFORMED, true);
            ServerBossEvent bar = bossEvent(h);
            if (bar != null) BossHandling.updateBossType(bar, 7);
            h.setBossPhase(2);
            setFlag(h, "hpGate75", true);
            setFlag(h, "hpGate50", true);
            setFlag(h, "hpGate25", true);
            h.setImmuneStacks(1);
            h.setHealth(h.getMaxHealth());
            h.setState("idle");
            Player p = level.getNearestPlayer(h, 48);
            if (p instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) h.setTarget(sp);
        });
        scene.setSubject(h);
    }

    // ------------------------------------------------------------------ Entered

    /** Dev: his death now. */
    public static void kill(UnderworldKnightEntity h) {
        h.setBossPhase(3);
        h.shouldCancelDeath();
    }

    private static void startDeath(ServerLevel level, UnderworldKnightEntity h) {
        HelvarFight.end(level, h);
        // the first time he dies he is not dead: after "Rise" the same body stands again as the Echo, and only the Echo's fall is his death
        boolean fin = h.getPersistentData().getBoolean(HelvarFight.ECHO);
        HelvarBeats.Death b = new HelvarBeats.Death(fin);
        Player near = level.getNearestPlayer(h, 64);
        float yaw = yawTo(h, near, h.getYRot());
        Vec3 at = h.position();
        hold(h, "death");
        ActiveScene scene = SceneManager.start(level, fin ? HelvarBeats.FINAL : HelvarBeats.DEATH, at, yaw, b.end, (s, t) -> {
            if (h.isRemoved()) return;
            h.setDeltaMovement(Vec3.ZERO);
            if (t < b.release) {
                clampTimer(h, HelvarBeats.Death.STATE - 1);
                face(h, yaw);
            } else if (t == b.release && !fin) {
                echo(level, h);
            } else if (t == b.release) {
                // for the world he is dead from here on; a re-formed arena Helvar sets nothing (the flag is written once)
                com.groid.cinematics.openhand.OpenHand.helvarEntered(level.getServer());
                // let him go: his own state ends on the next ticks, and he dies (his drops, his advancements)
                h.setInvulnerable(h.getPersistentData().getCompound(HELD).getBoolean("Invulnerable"));
                h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, false);
                h.getPersistentData().remove(HELD);
            }
        }, () -> {
            // he is Entered: each player there has a moment with their wisp
            if (fin) com.groid.cinematics.wisp.WispFarewell.startNear(level, at, 64);
            if (h.isRemoved()) return;
            release(h, false);
            Player p = level.getNearestPlayer(h, 48);
            if (!fin && h.getPersistentData().getBoolean(HelvarFight.ECHO) && p instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) h.setTarget(sp);
        });
        scene.setSubject(h);
    }

    /** After "Rise": the same body, never dead, stands again as the Echo (full life, his second form's gates spent, the fight's Echo tier on). */
    private static void echo(ServerLevel level, UnderworldKnightEntity h) {
        CompoundTag tag = h.getPersistentData();
        h.setInvulnerable(tag.getCompound(HELD).getBoolean("Invulnerable"));
        h.setNoAi(tag.getCompound(HELD).getBoolean("NoAI"));
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, false);
        tag.remove(HELD);
        tag.putBoolean(HelvarFight.ECHO, true);
        Units.team(h, HelvarFight.ECHO_TEAM);
        h.stopTriggeredAnimation("main_controller", "dead");
        h.setBossPhase(2);
        setFlag(h, "hpGate75", true);
        setFlag(h, "hpGate50", true);
        setFlag(h, "hpGate25", true);
        h.setImmuneStacks(1);
        h.setHealth(h.getMaxHealth());
        h.setState("idle");
        GroidCinematics.LOG.info("[cine] Helvar rises as the Echo");
    }

    // ------------------------------------------------------------------ holding him

    static void face(Entity e, float yaw) {
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYHeadRot(yaw);
        e.setYBodyRot(yaw);
        if (e instanceof net.minecraft.world.entity.LivingEntity l) {
            l.yBodyRotO = yaw;
            l.yHeadRotO = yaw;
        }
    }

    /** No AI, no harm, his cinematic flag (Block Factory's own: nothing hurts him, he is always drawn); written on him. */
    private static void hold(UnderworldKnightEntity h, String scene) {
        CompoundTag tag = h.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", h.isNoAi());
            was.putBoolean("Invulnerable", h.isInvulnerable());
            was.putString("Scene", scene);
            tag.put(HELD, was);
        }
        h.setNoAi(true);
        h.setInvulnerable(true);
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, true);
        h.setTarget(null);
    }

    private static void release(UnderworldKnightEntity h, boolean reloaded) {
        CompoundTag tag = h.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        h.setNoAi(was.getBoolean("NoAI"));
        h.setInvulnerable(was.getBoolean("Invulnerable"));
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, false);
        tag.remove(HELD);
        if (reloaded && was.getString("Scene").equals("intro")) {
            // saved mid-intro: he waits again
            h.setBossPhase(-1);
            park(h, "idle", 0);
        }
    }

    /** Every loaded Helvar back in his hall: waiting (phase -1) on his dais, whole, his gates and Echo undone, the Ledger ready to play again. */
    public static int resetAll() {
        int n = 0;
        for (UnderworldKnightEntity h : new ArrayList<>(TRACKED)) if (reset(h)) n++;
        return n;
    }

    public static boolean reset(UnderworldKnightEntity h) {
        if (h.isRemoved() || !(h.level() instanceof ServerLevel level) || h.getPersistentData().getBoolean(HelvarVillain.TAG)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(h);
        HelvarFight.end(level, h);
        CompoundTag tag = h.getPersistentData();
        h.setNoAi(false);
        h.setInvulnerable(false);
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, false);
        tag.remove(HELD);
        tag.remove(HelvarFight.ECHO);
        var sb = level.getScoreboard();
        var team = sb.getPlayersTeam(h.getStringUUID());
        if (team != null) sb.removePlayerFromTeam(h.getStringUUID(), team);
        h.stopTriggeredAnimation("main_controller", "dead");
        setFlag(h, "hpGate75", false);
        setFlag(h, "hpGate50", false);
        setFlag(h, "hpGate25", false);
        h.getEntityData().set(UnderworldKnightEntity.DATA_TRANSFORMED, false);
        h.getEntityData().set(AbstractBossEntity.DATA_BATTLE_TIME, 0);
        h.setImmuneStacks(h.getEntityData().get(UnderworldKnightEntity.DATA_IMMUNE_MAX));
        h.setTarget(null);
        h.removeAllEffects();
        h.setHealth(h.getMaxHealth());
        h.setBossPhase(-1);
        park(h, "idle", 0);
        HelvarThrones.Throne t = HelvarThrones.get(level).nearest(h.position(), 200);
        if (t != null) {
            Vec3 at = Vec3.atBottomCenterOf(t.pos());
            h.moveTo(at.x, at.y, at.z, t.facing().toYRot(), 0);
            h.setDeltaMovement(Vec3.ZERO);
            face(h, t.facing().toYRot());
        } else {
            com.groid.cinematics.core.command.BossReset.home(h);
        }
        GroidCinematics.LOG.info("[cine] Helvar reset at {}", h.blockPosition().toShortString());
        return true;
    }
}
