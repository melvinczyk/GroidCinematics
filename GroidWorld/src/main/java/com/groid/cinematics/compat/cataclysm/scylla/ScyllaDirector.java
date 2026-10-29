package com.groid.cinematics.compat.cataclysm.scylla;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.groid.cinematics.CineConfig;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Scylla's scenes, on the server (see {@link ScyllaBeats}). Each is her own animation held at its first tick while ours plays
 * (no AI, unhurt, her clock reset every tick), then let go to run as Cataclysm made it. Whatever holds her is written on her
 * ({@code GroidCineHeld}) and undone when the scene ends; if the server stops or her chunk unloads mid-scene, it is undone when
 * she is next loaded. Every waking and every phase plays the scene, a re-formed one included (user's choice).
 */
public final class ScyllaDirector {
    private static final String HELD = "GroidCineHeld", DONE = "GroidCineDone";
    private static final Set<Scylla_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** Freshly spawned already awake (Cataclysm's spawner, egg, command, dispenser, the Entity Respawner): they never sleep or wake themselves. entity -> join tick. */
    private static final Map<Scylla_Entity, Long> FRESH = new WeakHashMap<>();

    private ScyllaDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Scylla_Entity m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        if (!event.loadedFromDisk()) FRESH.put(m, event.getLevel().getGameTime());
        if (event.loadedFromDisk() && m.getPersistentData().contains(HELD)) release(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.SCYLLA)) return;
        for (Scylla_Entity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (inScene(m)) continue;
            if (m.isDeadOrDying()) {
                if (m.deathTime <= 3 && com.groid.cinematics.boss.BossFights.fell(m) && !done(m, "death")) startDeath(level, m);
                continue;
            }
            Long born = FRESH.get(m);
            if (born != null) {
                int st = m.getAttackState();
                if (level.getGameTime() - born > 100 || st != 0 && st != ScyllaBeats.SPAWN) FRESH.remove(m);
                else if (m.getAct() && st == 0 && !m.getPersistentData().contains(HELD)) {
                    // spawned awake: put her back at the start of her waking, and play the scene
                    FRESH.remove(m);
                    m.setAttackState(ScyllaBeats.SPAWN);
                    m.attackTicks = 0;
                    startWake(level, m);
                    continue;
                }
            }
            if (m.isAlive() && m.getAttackState() == ScyllaBeats.SPAWN && m.attackTicks <= 3 && !m.getPersistentData().contains(HELD)) startWake(level, m);
            else if (m.getAttackState() == ScyllaBeats.ENCHANT_1 && m.attackTicks <= 3 && !done(m, "tide")) startPhase(level, m, ScyllaBeats.TIDE, "tide");
            else if (m.getAttackState() == ScyllaBeats.ENCHANT_2 && m.attackTicks <= 3 && !done(m, "deep")) startPhase(level, m, ScyllaBeats.DEEP, "deep");
        }
    }

    private static boolean inScene(Scylla_Entity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static boolean done(Scylla_Entity m, String what) {
        return m.getPersistentData().getCompound(DONE).getBoolean(what);
    }

    private static void markDone(Scylla_Entity m, String what) {
        CompoundTag d = m.getPersistentData().getCompound(DONE);
        d.putBoolean(what, true);
        m.getPersistentData().put(DONE, d);
    }

    /** Called by the dev command: wake this one with the scene. */
    public static void wake(Scylla_Entity m) {
        m.setAct(true);
        m.setAttackState(ScyllaBeats.SPAWN);
        m.attackTicks = 0;
    }

    private static float yawToPlayer(ServerLevel level, Scylla_Entity m) {
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    private static void face(Scylla_Entity m, float yaw) {
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.yBodyRotO = yaw;
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
    }

    // ------------------------------------------------------------------ the Tide Wakes

    private static void startWake(ServerLevel level, Scylla_Entity m) {
        ScyllaBeats.Wake b = new ScyllaBeats.Wake();
        final float yaw = yawToPlayer(level, m);
        hold(m);
        ActiveScene scene = SceneManager.start(level, ScyllaBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            m.setDeltaMovement(Vec3.ZERO);
            face(m, yaw);
            if (t < b.release) {
                // still asleep: her waking clock back to the start, turned to whoever she will wake on
                m.setAttackState(ScyllaBeats.SPAWN);
                m.attackTicks = 0;
            } else {
                // her own waking plays (the client sees it from this tick), and she stands in it, eyes lit, until the scene is over:
                // no AI, so the fight does not start under the title. The release is the scene's end.
                if (t == b.release) m.attackTicks = 0;
                m.setEye(true);
            }
        }, () -> release(m));
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ the Tide Rises, the Deep Stirs

    private static void startPhase(ServerLevel level, Scylla_Entity m, String key, String what) {
        markDone(m, what);
        boolean tide = key.equals(ScyllaBeats.TIDE);
        ScyllaBeats.Tide tb = tide ? new ScyllaBeats.Tide() : null;
        ScyllaBeats.Deep db = tide ? null : new ScyllaBeats.Deep();
        int release = tide ? tb.release : db.release, end = tide ? tb.end : db.end;
        int state = tide ? ScyllaBeats.ENCHANT_1 : ScyllaBeats.ENCHANT_2;
        final float yaw = yawToPlayer(level, m);
        hold(m);
        ActiveScene scene = SceneManager.start(level, key, m.position(), yaw, end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            m.setDeltaMovement(Vec3.ZERO);
            if (t < release) {
                m.setAttackState(state);
                m.attackTicks = 0;
                face(m, yaw);
            } else if (m.getPersistentData().contains(HELD)) {
                release(m);
            }
        }, () -> release(m));
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ Tide Stilled

    private static void startDeath(ServerLevel level, Scylla_Entity m) {
        markDone(m, "death");
        ScyllaBeats.Death b = new ScyllaBeats.Death();
        ActiveScene scene = SceneManager.start(level, ScyllaBeats.DEATH, m.position(), yawToPlayer(level, m), b.end, (s, t) -> {
            if (m.isRemoved()) return;
            // she lies there through the scene: her death clock held back
            if (t < b.release) m.deathTime = Math.min(m.deathTime, ScyllaBeats.Death.REMOVED_AT - ScyllaBeats.Death.FADE - 1);
        }, null);
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ holding her

    private static void hold(Scylla_Entity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", m.isNoAi());
            was.putBoolean("Invulnerable", m.isInvulnerable());
            tag.put(HELD, was);
        }
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(Scylla_Entity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (m.getTarget() == null && m.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(m, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
    }
}
