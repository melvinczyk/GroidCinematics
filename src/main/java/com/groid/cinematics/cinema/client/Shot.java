package com.groid.cinematics.cinema.client;

import net.minecraft.world.phys.Vec3;

/**
 * A camera position for one tick. {@code cut}: jump there instead of easing (a new shot); {@code free}: placed in the open on
 * purpose (an overhead, a crane over the walls), never moved off walls.
 */
public record Shot(Vec3 eye, Vec3 lookAt, float fov, float roll, boolean cut, boolean free) {
    public Shot(Vec3 eye, Vec3 lookAt, float fov, float roll, boolean cut) {
        this(eye, lookAt, fov, roll, cut, false);
    }

    public Shot(Vec3 eye, Vec3 lookAt, float fov, boolean cut) {
        this(eye, lookAt, fov, 0, cut, false);
    }

    public Shot withCut(boolean c) {
        return new Shot(eye, lookAt, fov, roll, c, free);
    }

    public Shot asFree() {
        return new Shot(eye, lookAt, fov, roll, cut, true);
    }
}
