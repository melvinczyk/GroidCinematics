package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;

/**
 * The Obliterator's own animations, played for the camera: on this client's copy of the boss only (never on the server, whose
 * state is what the goals and the damage run on), so a gesture is a gesture and not an attack. The boss is held through a scene
 * in its spawn state, so its idle is off and a gesture is all that moves it.
 */
final class ObliteratorStage {
    /** A scene that poses the boss: called as it is posed, with the scene's time in ticks (partial tick included). */
    interface Acting {
        void act(SceneCtx c, TheObliteratorEntity e, ObliteratorPoseModel m, float time);
    }

    private ObliteratorStage() {}

    /** From the model's setupAnim: the running scene's performance on top of the boss's own animation. */
    static void pose(ObliteratorPoseModel m, TheObliteratorEntity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a) || c.subject() != e) return;
        a.act(c, e, m, c.time(Minecraft.getInstance().getFrameTime()));
    }

    /**
     * {@code name} (its own animation name: "roar_teleport", "p2", "ultimate", "ambush"...) from {@code elapsed} ticks in, the
     * rest stopped. A scene joined late (or caught up after lag) puts the gesture where it would be.
     */
    static void play(Entity e, String name, int elapsed) {
        if (!(e instanceof TheObliteratorEntity m)) return;
        var state = m.getAnimationState(name.intern());
        if (state.isStarted() && current(m) == name.intern()) return;
        m.stopAllAnimationStates();
        state.start(m.tickCount - Math.max(0, elapsed));
        CURRENT.put(m, name.intern());
    }

    /** Nothing playing: its spawn pose is left to hold. */
    static void rest(Entity e) {
        if (e instanceof TheObliteratorEntity m && CURRENT.remove(m) != null) m.stopAllAnimationStates();
    }

    private static final java.util.Map<TheObliteratorEntity, String> CURRENT = new java.util.WeakHashMap<>();

    private static String current(TheObliteratorEntity m) {
        return CURRENT.get(m);
    }

    /** Forgets what this scene played (it is over). */
    static void forget() {
        CURRENT.clear();
    }
}
