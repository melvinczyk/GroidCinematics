package com.groid.cinematics.added.soulslike.nightlord.attack;

public record DamageWindow(double startSeconds, double endSeconds, double damage, double reach, Integer phase, boolean radial) {
    public DamageWindow(double startSeconds, double endSeconds, double damage, double reach) {
        this(startSeconds, endSeconds, damage, reach, null, false);
    }

    public DamageWindow(double startSeconds, double endSeconds, double damage, double reach, Integer phase) {
        this(startSeconds, endSeconds, damage, reach, phase, false);
    }

    public static DamageWindow radial(double startSeconds, double endSeconds, double damage, double radius, Integer phase) {
        return new DamageWindow(startSeconds, endSeconds, damage, radius, phase, true);
    }

    public boolean isActive(double animationTimeSeconds, int currentPhase) {
        if (this.phase != null && this.phase != currentPhase) {
            return false;
        }
        return animationTimeSeconds >= this.startSeconds && animationTimeSeconds <= this.endSeconds;
    }
}

