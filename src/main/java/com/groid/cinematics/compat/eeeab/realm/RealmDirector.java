package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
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
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Realm Warden's scene, on the server. A dormant Warden (its ruin's) wakes when someone comes within its range, in its ACTIVATE
 * animation: that start is <b>the Warden Wakes</b>. One that comes into the world already awake (egg, command, a re-formed one) plays
 * the same scene when a player first comes near. Through the first part it is held dormant (no AI, unhurt, inactive, turned to whoever
 * woke it); at the release its own activation plays, and it is let go when the scene ends.
 */
public final class RealmDirector {
    private static final String HELD = "GroidCineHeld";
    private static final String PENDING = "GroidRealmPending";
    private static final double NEAR = 40;
    private static final Set<EntityRealmWarden> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private RealmDirector() {}

    public static List<EntityRealmWarden> tracked() {
        return new ArrayList<>(TRACKED);
    }

    /** In a scene of ours (held): the fight leaves it alone. */
    public static boolean held(EntityRealmWarden m) {
        return m.getPersistentData().contains(HELD);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof EntityRealmWarden m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && held(m)) release(m);
        if (!event.loadedFromDisk() && m.isAlwaysActive()) m.getPersistentData().putBoolean(PENDING, true);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        boolean on = CineConfig.on(CineConfig.REALM_WARDEN);
        for (EntityRealmWarden m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (!on || held(m) || inScene(m) || !m.isAlive()) continue;
            if (m.getAnimation() == EntityRealmWarden.ACTIVATE_ANIMATION && m.getAnimationTick() <= 3) {
                m.getPersistentData().remove(PENDING);
                wake(level, m);
            } else if (m.getPersistentData().contains(PENDING) && level.getNearestPlayer(m.getX(), m.getY(), m.getZ(), NEAR, p -> !p.isSpectator()) != null) {
                m.getPersistentData().remove(PENDING);
                wake(level, m);
            }
        }
    }

    private static boolean inScene(EntityRealmWarden m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static float faceYaw(ServerLevel level, EntityRealmWarden m) {
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    /** The Warden Wakes, on this Warden (also {@code /groid realm wake}). */
    public static void wake(ServerLevel level, EntityRealmWarden m) {
        RealmBeats.Wake b = new RealmBeats.Wake();
        float yaw = faceYaw(level, m);
        hold(m);
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        ActiveScene scene = SceneManager.start(level, RealmBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still dead: dark, still, turned to whoever it will wake on
                if (m.isActive()) m.setActive(false);
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                m.setYRot(yaw);
                m.yRotO = yaw;
                m.setYBodyRot(yaw);
                m.yBodyRotO = yaw;
                m.setYHeadRot(yaw);
                m.yHeadRotO = yaw;
            } else if (t == b.release) {
                m.playAnimation(EntityRealmWarden.ACTIVATE_ANIMATION);
            }
            // after the release its activation plays out as the mod made it; it stays held (no AI, unhurt) until the scene ends
        }, () -> release(m));
        scene.setSubject(m);
    }

    private static void hold(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (!m.isActive()) m.setActive(true);
    }
}
