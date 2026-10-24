package com.groid.cinematics.cinema.client;

import net.minecraft.world.phys.Vec3;

/**
 * A camera position for one tick. {@code cut}: jump there instead of easing (a new shot); {@code free}: placed in the open on
 * purpose (an overhead, a crane over the walls), never moved off walls; {@code exact}: the camera is exactly here, never eased
 * after it (a whip, a spiral: the script's own path is the motion), and a script with {@link CineScript#frameShot} places it every frame.
 */
public record Shot(Vec3 eye, Vec3 lookAt, float fov, float roll, boolean cut, boolean free, boolean exact) {
    public Shot(Vec3 eye, Vec3 lookAt, float fov, float roll, boolean cut, boolean free) {
        this(eye, lookAt, fov, roll, cut, free, false);
    }

    public Shot(Vec3 eye, Vec3 lookAt, float fov, float roll, boolean cut) {
        this(eye, lookAt, fov, roll, cut, false, false);
    }

    public Shot(Vec3 eye, Vec3 lookAt, float fov, boolean cut) {
        this(eye, lookAt, fov, 0, cut, false, false);
    }

    public Shot withCut(boolean c) {
        return new Shot(eye, lookAt, fov, roll, c, free, exact);
    }

    public Shot asFree() {
        return new Shot(eye, lookAt, fov, roll, cut, true, exact);
    }

    /** Free and exact: the camera goes precisely where the script says, every frame. */
    public Shot asExact() {
        return new Shot(eye, lookAt, fov, roll, cut, true, true);
    }
}
