package com.groid.cinematics.compat.eeeab.immortal;

import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss;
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
 * The Immortal's scenes, on the server. It sleeps until it is right-clicked, which plays its SPAWN animation: that start is
 * <b>the Ward Wakes</b>. The stage change (its SWITCH_STAGE animation) is <b>the Land Held</b>, its DIE animation
 * <b>the Land Taken</b>. At each the animation is held at its first frame (no AI, unhurt, its clock reset every tick)
 * through the first part of our scene, then let go to play as the mod made it. Every time plays the scene (user's choice),
 * a re-formed one included.
 */
public final class ImmortalDirector {
    private static final String HELD = "GroidCineHeld";
    private static final Set<EntityImmortalBoss> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private ImmortalDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof EntityImmortalBoss m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && m.getPersistentData().contains(HELD)) release(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.IMMORTAL)) return;
        for (EntityImmortalBoss m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (!m.isActive()) com.groid.cinematics.core.command.BossReset.noteOrigin(m);
            Animation a = m.getAnimation();
            if (m.getPersistentData().contains(HELD) || inScene(m) || m.getAnimationTick() > 3) continue;
            if (a == EntityImmortalBoss.SPAWN_ANIMATION) startWake(level, m);
            else if (a == EntityImmortalBoss.SWITCH_STAGE_ANIMATION && m.isAlive()) startStage(level, m);
            else if (a == EntityImmortalBoss.DIE_ANIMATION) startDeath(level, m);
        }
    }

    private static boolean inScene(EntityImmortalBoss m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static float faceYaw(ServerLevel level, EntityImmortalBoss m) {
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    private static void startWake(ServerLevel level, EntityImmortalBoss m) {
        ImmortalBeats.Wake b = new ImmortalBeats.Wake();
        run(level, m, ImmortalBeats.WAKE, EntityImmortalBoss.SPAWN_ANIMATION, b.release, b.end);
    }

    private static void startStage(ServerLevel level, EntityImmortalBoss m) {
        ImmortalBeats.Stage b = new ImmortalBeats.Stage();
        run(level, m, ImmortalBeats.STAGE, EntityImmortalBoss.SWITCH_STAGE_ANIMATION, b.release, b.end);
    }

    private static void startDeath(ServerLevel level, EntityImmortalBoss m) {
        // the fall plays under the scene (no hold: it is already dying); only the scene
        ImmortalBeats.Death b = new ImmortalBeats.Death();
        float yaw = faceYaw(level, m);
        ActiveScene scene = SceneManager.start(level, ImmortalBeats.DEATH, m.position(), yaw, b.end, null, null);
        scene.setSubject(m);
    }

    private static void run(ServerLevel level, EntityImmortalBoss m, String key, Animation anim, int release, int end) {
        float yaw = faceYaw(level, m);
        hold(m);
        ActiveScene scene = SceneManager.start(level, key, m.position(), yaw, end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < release) {
                // still dormant: its animation back to the start, turned to whoever it will wake on
                m.setAnimation(anim);
                m.setAnimationTick(0);
                m.setDeltaMovement(Vec3.ZERO);
                m.setYRot(yaw);
                m.yRotO = yaw;
                m.setYBodyRot(yaw);
                m.yBodyRotO = yaw;
                m.setYHeadRot(yaw);
                m.yHeadRotO = yaw;
            }
            // after the release its animation plays out as the mod made it; it stays held (no AI, unhurt) until the scene ends
        }, () -> release(m));
        scene.setSubject(m);
    }

    private static void hold(EntityImmortalBoss m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(EntityImmortalBoss m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
    }

    /** Every loaded Immortal back asleep, stage one, where it first stood. */
    public static int resetAll() {
        int n = 0;
        for (EntityImmortalBoss m : new ArrayList<>(TRACKED)) if (reset(m)) n++;
        return n;
    }

    private static boolean reset(EntityImmortalBoss m) {
        if (m.isRemoved() || !m.isAlive() || !(m.level() instanceof ServerLevel)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(m);
        release(m);
        m.getPersistentData().remove(HELD);
        m.setNoAi(false);
        m.setInvulnerable(false);
        m.setTarget(null);
        m.removeAllEffects();
        try {
            var f = EntityImmortalBoss.class.getDeclaredField("DATA_STAGE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            var acc = (net.minecraft.network.syncher.EntityDataAccessor<Byte>) f.get(null);
            m.getEntityData().set(acc, (byte) 0);
        } catch (ReflectiveOperationException ex) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[cine] immortal reset: {}", ex.toString());
        }
        m.setAnimation(com.eeeab.animate.server.animation.AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        m.setHealth(m.getMaxHealth());
        m.setActive(false);
        com.groid.cinematics.core.command.BossReset.home(m);
        com.groid.cinematics.GroidCinematics.LOG.info("[cine] immortal reset at {}", m.blockPosition());
        return true;
    }
}
