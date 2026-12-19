package com.groid.cine.perform;

import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * How a scripted actor's GeckoLib controller plays the clip its script asks for, shared by the game's actor entity and the simulator's
 * ({@link com.groid.cine.sim.geo.GeoSim}) so both play exactly the same animation. A new clip blends in from the last (the controller's
 * transition); the same clip asked for again ({@code request} changed) starts over. A controller fallen to STOPPED with a clip still
 * asked for (GeckoLib now and then, on a clip change with its queue spent) is built again, or the actor freezes in its rest pose.
 * <p>
 * A cold start (the actor's first clip, or its first after not being drawn: GeckoLib only animates what it draws) plays at once: blended,
 * it would swing in from the rig's rest pose, or from wherever it was last drawn, and start its clip a blend late (the simulator found the
 * ghost's wings flicking 36 px as he came out of the photo), and on a {@link ClipController} picks the clip up {@code into} ticks in, where
 * the script has it (or the clip played again from its start after every shot that left the actor out).
 */
public final class ClipDriver {
    /** Longer than this (ticks) between two drawings: not drawn in between. */
    public static final double GAP = 2;
    private final int blend;
    private int played = -1;
    private String playedClip = "";
    private double drawn = Double.NEGATIVE_INFINITY;

    /** {@code blend}: the controller's transition (ticks), as it was made with. */
    public ClipDriver(int blend) { this.blend = blend; }

    /**
     * Plays {@code clip} (the animation's name without {@code prefix}; empty: none). {@code request} counts the times the script has asked
     * for a clip (a new count with the same clip starts it over). {@code into}: how far into the clip the script is now (ticks; used on a
     * cold start). {@code stuck} hears a controller found stopped.
     */
    public <T extends software.bernie.geckolib.core.animatable.GeoAnimatable> PlayState drive(AnimationState<T> event, String clip, int request, double into,
                                                                                         String prefix, @Nullable Consumer<String> stuck) {
        if (clip.isEmpty()) return PlayState.STOP;
        AnimationController<T> ctrl = event.getController();
        double now = event.getAnimationTick();
        boolean cold = played == -1 || now - drawn > GAP;
        drawn = now;
        if (ctrl.getAnimationState() == AnimationController.State.STOPPED) {
            if (played == request && stuck != null) stuck.accept(clip);
            ctrl.forceAnimationReset();
        }
        if (played != request) {
            ctrl.transitionLength(cold ? 0 : blend);
            if (clip.equals(playedClip) || cold) ctrl.forceAnimationReset();
            if (cold && into > 0 && ctrl instanceof ClipController<T> c) c.seek(into);
            played = request;
            playedClip = clip;
        }
        return event.setAndContinue(RawAnimation.begin().thenPlay(prefix + clip));
    }
}
