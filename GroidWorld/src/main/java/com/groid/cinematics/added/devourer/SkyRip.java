package com.groid.cinematics.added.devourer;

import net.minecraft.world.phys.Vec3;

public final class SkyRip {
    public static final float YAW = 1.9f;
    public static final float ELEVATION = 0.72f;

    private SkyRip() {
    }

    public static Vec3 direction() {
        double cosE = Math.cos(0.72f);
        return new Vec3(Math.cos(1.9f) * cosE, Math.sin(0.72f), Math.sin(1.9f) * cosE);
    }
}

