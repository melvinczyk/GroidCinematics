package com.groid.cinematics.added.asterion.physics;

import java.util.function.BiFunction;
import net.minecraft.world.phys.Vec3;

public final class CinematicMotion {
    private CinematicMotion() {
    }

    public static double impulse(double age, double kick, double frequency, double damping) {
        if (age < 0.0 || age > 120.0 || !Double.isFinite(age)) {
            return 0.0;
        }
        return kick * Math.exp(-Math.max(0.0, damping) * age) * Math.sin(age * frequency);
    }

}

