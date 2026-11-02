package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.attack.HitShape;

public record DamageWindow(double startSeconds, double endSeconds, double damage, double reach, HitShape shape, Integer phase, boolean repeating) {
    public static DamageWindow at(double atSeconds, double damage, double reach, HitShape shape) {
        return new DamageWindow(atSeconds, atSeconds + 0.05, damage, reach, shape, null, false);
    }

    public static DamageWindow span(double startSeconds, double endSeconds, double damage, double reach, HitShape shape) {
        return new DamageWindow(startSeconds, endSeconds, damage, reach, shape, null, false);
    }

    public static DamageWindow spanRepeating(double startSeconds, double endSeconds, double damage, double reach, HitShape shape) {
        return new DamageWindow(startSeconds, endSeconds, damage, reach, shape, null, true);
    }

    public DamageWindow onlyInPhase(int p) {
        return new DamageWindow(this.startSeconds, this.endSeconds, this.damage, this.reach, this.shape, p, this.repeating);
    }

    public boolean isActive(double animationTimeSeconds, int currentPhase) {
        if (this.phase != null && this.phase != currentPhase) {
            return false;
        }
        return animationTimeSeconds >= this.startSeconds && animationTimeSeconds <= this.endSeconds;
    }
}

