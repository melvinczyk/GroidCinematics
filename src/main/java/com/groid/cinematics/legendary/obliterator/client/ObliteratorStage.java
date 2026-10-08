package com.groid.cinematics.legendary.obliterator.client;

import net.minecraft.world.entity.Entity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;

/**
 * The Obliterator's own animations, played for the camera: on this client's copy of the boss only (never on the server, whose
 * state is what the goals and the damage run on), so a gesture is a gesture and not an attack. The boss is held through a scene
 * in its spawn state, so its idle is off and a gesture is all that moves it.
 */
final class ObliteratorStage {
    private ObliteratorStage() {}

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
