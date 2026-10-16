package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;

import java.util.function.Consumer;

/**
 * The Possessed Paladin on our stage: the scene's acting laid on his model in place of his own animation, and the echo hook that poses
 * the client-only copies of him the scenes draw (his freed soul in his true skin, and the knights of the kingdom kneeling out of the
 * dark). Client side only.
 */
public final class PaladinStage {
    /** A script's say over his body: pose the model (his own animation already cleared). */
    public interface Acting {
        void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time);

        /** The block light he is lit with this frame (0..15; the world's own if it is brighter), or -1 for the world's alone: the crypt's lamps are his key light. */
        default int light(SceneCtx c, PossessedPaladinEntity e, float time) {
            return -1;
        }

        /** Not drawn at all this frame (his memory-self is on the stage in his place). */
        default boolean hidden(SceneCtx c, PossessedPaladinEntity e, float time) {
            return false;
        }
    }

    /** An echo being drawn right now (a spectre, not the subject): how to pose it. Set around the draw call, cleared after. */
    private static Consumer<PaladinPoseModel> echo;
    private static Entity echoActor;

    private PaladinStage() {}

    /** Poses {@code actor} (a client-only copy of him) with {@code pose} for the draw that follows; {@link #endEcho} when it is drawn. */
    public static void echo(Entity actor, Consumer<PaladinPoseModel> pose) {
        echoActor = actor;
        echo = pose;
    }

    public static void endEcho() {
        echoActor = null;
        echo = null;
    }

    static Acting acting(PossessedPaladinEntity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a)) return null;
        return c.subject() == e ? a : null;
    }

    public static boolean filmed(PossessedPaladinEntity e) {
        return acting(e) != null;
    }

    static float time() {
        SceneCtx c = ClientScenes.ctx();
        return c == null ? 0 : c.time(Minecraft.getInstance().getFrameTime());
    }

    /** From the model's setupAnim: his own animation cleared, the running scene's performance in its place. */
    static void pose(PaladinPoseModel m, PossessedPaladinEntity e) {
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

    static boolean hidden(PossessedPaladinEntity e) {
        Acting a = acting(e);
        return a != null && a.hidden(ClientScenes.ctx(), e, time());
    }

    static int light(PossessedPaladinEntity e) {
        Acting a = acting(e);
        return a == null ? -1 : a.light(ClientScenes.ctx(), e, time());
    }
}
