package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import net.minecraft.client.Minecraft;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

/** The Enforcer on our stage: the scene's acting laid on his model in place of his own animation, and the death clock the mod's flare reads. */
public final class HadeanStage {
    /** A script's say over his body: pose the model (his own animation already cleared) and say how far into the mod's dying look he is. */
    public interface Acting {
        void act(SceneCtx c, HadeanEnforcerEntity e, HadeanPoseModel m, float time);

        /** The block light he is lit with this frame (0..15; the world's own if it is brighter), or -1 for the world's alone: his fire is the key light of the dark arena. */
        default int light(SceneCtx c, HadeanEnforcerEntity e, float time) {
            return -1;
        }

        /** The death clock for this frame (the mod's dying flare and fall read it), or -1 to leave it be. */
        default int deathTime(SceneCtx c, HadeanEnforcerEntity e, float time) {
            return -1;
        }
    }

    /** The echo of him being drawn right now (a spectre, not the subject): how to pose it. Set around the draw call, cleared after. */
    @org.jetbrains.annotations.Nullable private static java.util.function.Consumer<HadeanPoseModel> echo;
    @org.jetbrains.annotations.Nullable private static net.minecraft.world.entity.Entity echoActor;

    private HadeanStage() {}

    /** Poses {@code actor} (a client-only copy of him) with {@code pose} for the draw that follows; {@link #endEcho} when it is drawn. */
    public static void echo(net.minecraft.world.entity.Entity actor, java.util.function.Consumer<HadeanPoseModel> pose) {
        echoActor = actor;
        echo = pose;
    }

    public static void endEcho() {
        echoActor = null;
        echo = null;
    }

    static Acting acting(HadeanEnforcerEntity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a)) return null;
        return c.subject() == e ? a : null;
    }

    public static boolean filmed(HadeanEnforcerEntity e) {
        return acting(e) != null;
    }

    static float time() {
        SceneCtx c = ClientScenes.ctx();
        return c == null ? 0 : c.time(Minecraft.getInstance().getFrameTime());
    }

    /** From the model's setupAnim: his own animation cleared, the running scene's performance in its place. */
    static void pose(HadeanPoseModel m, HadeanEnforcerEntity e) {
        if (echo != null && e == echoActor) {
            m.clear();
            echo.accept(m);
            return;
        }
        Acting a = acting(e);
        if (a == null) return;
        m.clear();
        a.act(ClientScenes.ctx(), e, m, time());
    }

    static int light(HadeanEnforcerEntity e) {
        Acting a = acting(e);
        return a == null ? -1 : a.light(ClientScenes.ctx(), e, time());
    }

    static int deathTime(HadeanEnforcerEntity e) {
        Acting a = acting(e);
        return a == null ? -1 : a.deathTime(ClientScenes.ctx(), e, time());
    }
}
