package com.groid.cinematics.compat.cataclysm.monstrosity;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.NewNetherite_Monstrosity.Netherite_Monstrosity_Entity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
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
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Netherite Monstrosity's scenes, on the server. <b>The Charter</b>: when it starts to wake (its attack state 2, the
 * AWAKE animation, begun by the first blow it takes or by Cataclysm's own spawn), it is held at that animation's first frame
 * (no AI, unhurt, its clock reset every tick) through our scene, then let go to wake as Cataclysm made it. Every waking plays
 * the scene (user's choice), a re-formed one included.
 */
public final class MonstrosityDirector {
    private static final String HELD = "GroidCineHeld";
    /** Attack state of the AWAKE animation. */
    public static final int AWAKE = 2;
    private static final Set<Netherite_Monstrosity_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** Freshly spawned already awake (Cataclysm's spawner, egg, command, dispenser): never enter AWAKE themselves; entity -> join tick. */
    private static final java.util.Map<Netherite_Monstrosity_Entity, Long> FRESH = new WeakHashMap<>();

    private MonstrosityDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Netherite_Monstrosity_Entity m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        if (!event.loadedFromDisk()) FRESH.put(m, event.getLevel().getGameTime());
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && m.getPersistentData().contains(HELD)) release(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.MONSTROSITY)) return;
        for (Netherite_Monstrosity_Entity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            Long born = FRESH.get(m);
            if (born != null) {
                if (level.getGameTime() - born > 100 || m.getAttackState() != 0 && m.getAttackState() != AWAKE) FRESH.remove(m);
                else if (m.isAlive() && m.getIsAwaken() && m.getAttackState() == 0 && !m.getPersistentData().contains(HELD) && !inScene(m)) {
                    // spawned awake: put it back to sleep at the start of its waking, and play the Charter
                    FRESH.remove(m);
                    m.setAttackState(AWAKE);
                    m.attackTicks = 0;
                    startCharter(level, m);
                    continue;
                }
            }
            if (m.isAlive() && m.getAttackState() == AWAKE && m.attackTicks <= 3 && !m.getPersistentData().contains(HELD) && !inScene(m)) startCharter(level, m);
        }
    }

    private static boolean inScene(Netherite_Monstrosity_Entity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    /** Called by the dev command: wake this one with the scene. */
    public static void wake(Netherite_Monstrosity_Entity m) {
        m.setIsAwaken(true);
        m.setAttackState(AWAKE);
    }

    private static void startCharter(ServerLevel level, Netherite_Monstrosity_Entity m) {
        MonstrosityBeats.Charter b = new MonstrosityBeats.Charter();
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        final float faceYaw = yaw;
        hold(m);
        ActiveScene scene = SceneManager.start(level, MonstrosityBeats.CHARTER, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still dormant: its waking clock back to the start, turned to whoever it will wake on
                m.setAttackState(AWAKE);
                m.attackTicks = 0;
                m.setDeltaMovement(Vec3.ZERO);
                m.setYRot(faceYaw);
                m.yRotO = faceYaw;
                m.setYBodyRot(faceYaw);
                m.yBodyRotO = faceYaw;
                m.setYHeadRot(faceYaw);
                m.yHeadRotO = faceYaw;
            } else if (m.getPersistentData().contains(HELD)) {
                release(m);
            }
        }, () -> release(m));
        scene.setSubject(m);
    }

    private static void hold(Netherite_Monstrosity_Entity m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(Netherite_Monstrosity_Entity m) {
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
