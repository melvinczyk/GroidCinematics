package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.github.alexthe666.citadel.animation.Animation;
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
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Luxtructosaurus' scenes, on the server. Its summon animation (the Ominous Catalyst tossed into a volcano, an egg, a
 * command) is <b>the Bone King Wakes</b>; its first roar in a fight (the one that sets the volcano in it alight) is <b>the
 * Mountain Speaks</b>; its epic-death animation is <b>the Bone King Falls</b>. At the first two the animation is held at its
 * first frame (no AI, unhurt, unseen for the wake) through the first part of our scene, then let go to play as the mod made
 * it. Every time plays the scene (user's choice).
 */
public final class LuxDirector {
    private static final String HELD = "GroidCineHeld";
    private static final Set<LuxtructosaurusEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private LuxDirector() {}

    /** The Luxtructosauruses loaded, for {@link LuxFight}. */
    static java.util.List<LuxtructosaurusEntity> tracked() {
        return new ArrayList<>(TRACKED);
    }

    /** True while one of our scenes holds it (no attacks then). */
    static boolean busy(LuxtructosaurusEntity m) {
        return m.getPersistentData().contains(HELD) || inScene(m);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LuxtructosaurusEntity m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && m.getPersistentData().contains(HELD)) release(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.LUXTRUCTOSAURUS)) return;
        for (LuxtructosaurusEntity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            Animation a = m.getAnimation();
            // MOVE marks a roar of the fight's own: it only ever stands for the roar, never for the fall
            if (m.getPersistentData().contains(HELD) || a == LuxtructosaurusEntity.ANIMATION_ROAR && m.getPersistentData().getBoolean(LuxFight.MOVE) || inScene(m)
                    || m.getAnimationTick() > 3) continue;
            if (a == LuxtructosaurusEntity.ANIMATION_SUMMON && m.isAlive()) startWake(level, m);
            else if (a == LuxtructosaurusEntity.ANIMATION_ROAR && m.isAlive()) startRage(level, m);
            else if (a == LuxtructosaurusEntity.ANIMATION_EPIC_DEATH) startDeath(level, m);
        }
    }

    private static boolean inScene(LuxtructosaurusEntity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static float faceYaw(ServerLevel level, LuxtructosaurusEntity m) {
        Player near = level.getNearestPlayer(m, 96);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    private static void startWake(ServerLevel level, LuxtructosaurusEntity m) {
        LuxBeats.Wake b = new LuxBeats.Wake();
        float yaw = faceYaw(level, m);
        hold(m);
        m.setInvisible(true);
        ActiveScene scene = SceneManager.start(level, LuxBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still under the volcano: its summon back to the start, unseen
                m.setAnimation(LuxtructosaurusEntity.ANIMATION_SUMMON);
                m.setAnimationTick(0);
                freeze(m, yaw);
            } else if (t == b.roar) {
                // out of the ground: the roar that follows the summon, as the mod's fight begins with
                m.setAnimation(LuxtructosaurusEntity.ANIMATION_ROAR);
                m.setAnimationTick(0);
            }
        }, () -> {
            m.setInvisible(false);
            release(m);
        });
        scene.setSubject(m);
    }

    private static void startRage(ServerLevel level, LuxtructosaurusEntity m) {
        LuxBeats.Rage b = new LuxBeats.Rage();
        float yaw = faceYaw(level, m);
        hold(m);
        ActiveScene scene = SceneManager.start(level, LuxBeats.RAGE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                m.setAnimation(LuxtructosaurusEntity.ANIMATION_ROAR);
                m.setAnimationTick(0);
                freeze(m, yaw);
            }
        }, () -> release(m));
        scene.setSubject(m);
    }

    private static void startDeath(ServerLevel level, LuxtructosaurusEntity m) {
        // the fall plays under the scene (no hold: it is already dying); only the scene
        LuxBeats.Death b = new LuxBeats.Death();
        ActiveScene scene = SceneManager.start(level, LuxBeats.DEATH, m.position(), faceYaw(level, m), b.end, null, null);
        scene.setSubject(m);
    }

    private static void freeze(LuxtructosaurusEntity m, float yaw) {
        m.setDeltaMovement(Vec3.ZERO);
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.yBodyRotO = yaw;
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
    }

    private static void hold(LuxtructosaurusEntity m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(LuxtructosaurusEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
    }
}
