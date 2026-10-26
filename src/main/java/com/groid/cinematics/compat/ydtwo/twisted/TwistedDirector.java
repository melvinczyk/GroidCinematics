package com.groid.cinematics.compat.ydtwo.twisted;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Twisted Warden's intro scene, on the server. A dormant Warden calls its own {@code beginIntroFrom} every tick something stands
 * within its range; {@code mixin.TwistedIntroMixin} hands that call here. The first time a <b>player</b> is the one in range this holds
 * it (still, unhurt, the intro not begun) and plays <b>Out of the Dark</b>; at the release it is let go and its own intro plays (the
 * hand through the ground, the climb out) under the scene, and the hold ends with the scene. Nothing but a player wakes it.
 */
public final class TwistedDirector {
    private static final String HELD = "GroidCineHeld", WOKEN = "GroidTwistedWoken";

    private static final Set<TwistedWardenEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private TwistedDirector() {}

    public static List<TwistedWardenEntity> tracked() {
        return new ArrayList<>(TRACKED);
    }

    /** In a scene of ours (held): the fight leaves it alone. */
    public static boolean held(TwistedWardenEntity m) {
        return m.getPersistentData().contains(HELD);
    }

    /** True: its intro does not start now. */
    public static boolean holdIntro(TwistedWardenEntity m, LivingEntity from) {
        if (!(m.level() instanceof ServerLevel level)) return false;
        if (m.getPersistentData().contains(WOKEN)) return false;
        // the mod asks with nobody named (it resolves who woke it itself): the nearest player it would wake for
        if (from == null) {
            for (Player q : level.players()) {
                if (q.isSpectator() || q.isCreative() || !q.isAlive() || q.distanceToSqr(m) > 30 * 30 || !m.hasLineOfSight(q)) continue;
                if (from == null || q.distanceToSqr(m) < from.distanceToSqr(m)) from = q;
            }
            if (from == null) return true;
        }
        // only ever woken by a player (the mod's own wake lets any creature in)
        if (!(from instanceof Player p) || p.isSpectator()) return true;
        if (!CineConfig.on(CineConfig.TWISTED_WARDEN)) return false;
        if (!held(m) && !inScene(m)) wake(level, m, p);
        return true;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof TwistedWardenEntity m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && held(m)) release(m);
    }

    private static boolean inScene(TwistedWardenEntity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level() && !s.stopped) return true;
        return false;
    }

    private static float faceYaw(TwistedWardenEntity m, LivingEntity at) {
        Vec3 d = at.position().subtract(m.position());
        return d.horizontalDistanceSqr() > 1e-4 ? (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F : m.getYRot();
    }

    /** Out of the Dark, on this Warden, woken by this player (also {@code /groid twisted wake}). */
    public static void wake(ServerLevel level, TwistedWardenEntity m, Player who) {
        TwistedBeats.Wake b = new TwistedBeats.Wake();
        float yaw = faceYaw(m, who);
        hold(m);
        ActiveScene scene = SceneManager.start(level, TwistedBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still under the ground: still, turned to whoever woke it
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                m.setYRot(yaw);
                m.setYBodyRot(yaw);
                m.setYHeadRot(yaw);
            } else if (t == b.release) {
                m.getPersistentData().putBoolean(WOKEN, true);
                m.setNoAi(false);
                Player near = level.getNearestPlayer(m, 96);
                begin(m, near != null ? near : who);
            }
        }, () -> {
            m.getPersistentData().putBoolean(WOKEN, true);
            release(m);
        });
        scene.setSubject(m);
    }

    /** Its own intro, from this player: the call the mixin let through. */
    private static void begin(TwistedWardenEntity m, LivingEntity from) {
        try {
            Method f = TwistedWardenEntity.class.getDeclaredMethod("beginIntroFrom", LivingEntity.class);
            f.setAccessible(true);
            f.invoke(m, from);
        } catch (ReflectiveOperationException ex) {
            GroidCinematics.LOG.warn("[twisted] could not begin its intro: {}", ex.toString());
        }
    }

    private static void hold(TwistedWardenEntity m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(TwistedWardenEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
    }
}
