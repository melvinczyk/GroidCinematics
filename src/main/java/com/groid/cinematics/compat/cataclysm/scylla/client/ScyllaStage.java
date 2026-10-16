package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Puts the running scene's performance (if it acts) on the Scylla it is about, and on any client-only Scylla (a spirit) it casts. */
public final class ScyllaStage {
    /** A scene that poses her: called as each cast Scylla is posed, with the scene's time in ticks (partial tick included). */
    public interface Acting {
        void act(SceneCtx c, Scylla_Entity e, ScyllaPoseModel m, float time);
    }

    private static final Set<Entity> CAST = Collections.newSetFromMap(new WeakHashMap<>());

    private ScyllaStage() {}

    /** Also pose this client-only Scylla (a spirit drawn by the scene) with the scene's performance. */
    public static void cast(Entity e) {
        CAST.add(e);
    }

    public static void clear() {
        CAST.clear();
    }

    static void pose(ScyllaPoseModel m, Scylla_Entity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a)) return;
        if (c.subject() != e && !CAST.contains(e)) return;
        a.act(c, e, m, c.time(Minecraft.getInstance().getFrameTime()));
    }
}
