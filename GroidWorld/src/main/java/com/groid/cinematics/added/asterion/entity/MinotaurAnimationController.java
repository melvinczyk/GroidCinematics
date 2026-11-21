package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationProcessor;

public final class MinotaurAnimationController
extends AnimationController<MinotaurEntity> {
    private double requestedTick = Double.NaN;
    private boolean loopSample;

    public MinotaurAnimationController(MinotaurEntity boss, AnimationController.AnimationStateHandler<MinotaurEntity> handler) {
        super(boss, "movement", 0, handler);
    }

    public void entryBlend(boolean entry, MinotaurEntity.AnimationState pose) {
        this.transitionLength(entry && (pose == MinotaurEntity.AnimationState.LEAP || pose == MinotaurEntity.AnimationState.LAND) ? 2 : (entry ? 6 : 4));
    }

    public void samplePose(double seconds, double age, boolean loop) {
        this.requestedTick = seconds < 0.0 ? Double.NaN : seconds * 20.0;
        this.loopSample = loop;
    }

    protected double adjustTick(double tick) {
        double adjusted = super.adjustTick(tick);
        AnimationProcessor.QueuedAnimation current = this.getCurrentAnimation();
        return this.getAnimationState() == AnimationController.State.RUNNING && Double.isFinite(this.requestedTick) && current != null ? MinotaurAnimationController.sampleSeconds(this.requestedTick, current.animation().length(), this.loopSample) : adjusted;
    }

    public static double sampleSeconds(double requested, double length, boolean loop) {
        if (length <= 0.0) {
            return 0.0;
        }
        return loop ? (requested % length + length) % length : MathCompat.clamp(requested, 0.0, Math.max(0.0, length - 1.0E-5));
    }
}

