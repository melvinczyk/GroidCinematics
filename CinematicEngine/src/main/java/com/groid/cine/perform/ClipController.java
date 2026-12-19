package com.groid.cine.perform;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;

/**
 * A GeckoLib controller that can start its next clip part way through ({@link #seek}): a scripted actor shown again after a stretch off
 * screen (GeckoLib animates only what it draws) picks its clip up where the script has it, instead of playing it again from the start.
 */
public class ClipController<T extends GeoAnimatable> extends AnimationController<T> {
    private double seek;

    public ClipController(T animatable, String name, int transition, AnimationStateHandler<T> handler) {
        super(animatable, name, transition, handler);
    }

    /** The next clip to start (or the one now starting) begins {@code ticks} in. */
    public void seek(double ticks) { this.seek = Math.max(0, ticks); }

    @Override
    protected double adjustTick(double tick) {
        boolean reset = shouldResetTick;
        double adjusted = super.adjustTick(tick);
        if (reset && seek > 0 && animationState == State.RUNNING) {
            tickOffset -= seek / Math.max(1e-6, animationSpeedModifier.apply(animatable));
            adjusted = seek;
            seek = 0;
        }
        return adjusted;
    }
}
