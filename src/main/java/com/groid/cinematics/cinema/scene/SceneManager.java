package com.groid.cinematics.cinema.scene;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The server's scenes. Starting one sends it to every player in range; players who walk into range later are sent it too,
 * from its original start (they join it mid-way). Viewers are frozen by their client, so the server keeps them from harm
 * until it ends. A scene ends on its own clock or when its director stops it; the director's {@code onEnd} always runs,
 * the server shutting down included, so a boss held still is always let go.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class SceneManager {
    private static final List<ActiveScene> SCENES = new ArrayList<>();
    private static int nextId = 1;

    private SceneManager() {}

    public static ActiveScene start(ServerLevel level, String key, Vec3 anchor, float yaw, int duration,
                                    @Nullable ActiveScene.Ticker ticker, @Nullable Runnable onEnd) {
        ActiveScene s = new ActiveScene(nextId++, key, level, anchor, yaw, duration, ticker, onEnd);
        SCENES.add(s);
        GroidCinematics.LOG.info("[cine] scene {} '{}' at {} for {} ticks", s.id, key, anchor, duration);
        admit(s);
        return s;
    }

    public static List<ActiveScene> active() {
        return SCENES;
    }

    /** A scene whose key starts with {@code prefix} is playing (the opening keeps the boss directors out of its way). */
    public static boolean anyActive(String prefix) {
        for (ActiveScene s : SCENES) if (!s.stopped && s.key.startsWith(prefix)) return true;
        return false;
    }

    @Nullable
    public static ActiveScene find(String key, Vec3 near, double within) {
        for (ActiveScene s : SCENES) {
            if (!s.stopped && s.key.equals(key) && s.anchor.distanceToSqr(near) <= within * within) return s;
        }
        return null;
    }

    public static boolean watching(ServerPlayer p) {
        for (ActiveScene s : SCENES) if (!s.stopped && s.level == p.level() && s.watching(p)) return true;
        return false;
    }

    private static void admit(ActiveScene s) {
        double r = CineConfig.RANGE.get();
        for (ServerPlayer p : s.level.players()) {
            if (p.isSpectator() || s.viewers.contains(p.getUUID())) continue;
            if (p.position().distanceToSqr(s.anchor) > r * r) continue;
            s.viewers.add(p.getUUID());
            CineNetwork.send(p, s.startMessage());
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || SCENES.isEmpty()) return;
        for (ActiveScene s : new ArrayList<>(SCENES)) {
            if (s.level != level) continue;
            int t = s.tick();
            if (!s.stopped && s.ticker != null) {
                try {
                    s.ticker.tick(s, t);
                } catch (Throwable e) {
                    GroidCinematics.LOG.error("[cine] scene '{}' failed at tick {}; ending it", s.key, t, e);
                    s.stopped = true;
                }
            }
            if (s.stopped || t >= s.duration()) end(s);
            else if (t % 5 == 0) admit(s);
        }
    }

    private static void end(ActiveScene s) {
        SCENES.remove(s);
        s.stopped = true;
        for (ServerPlayer p : s.level.players()) {
            if (s.viewers.contains(p.getUUID())) CineNetwork.send(p, new CineNetwork.Stop(s.id));
        }
        if (s.onEnd != null) {
            try {
                s.onEnd.run();
            } catch (Throwable e) {
                GroidCinematics.LOG.error("[cine] scene '{}' end hook failed", s.key, e);
            }
        }
        GroidCinematics.LOG.info("[cine] scene {} '{}' over at tick {}", s.id, s.key, s.tick());
    }

    /** No harm to anyone watching: they cannot move or answer back. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (!SCENES.isEmpty() && event.getEntity() instanceof ServerPlayer p && watching(p)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) {
        for (ActiveScene s : new ArrayList<>(SCENES)) end(s);
    }
}
