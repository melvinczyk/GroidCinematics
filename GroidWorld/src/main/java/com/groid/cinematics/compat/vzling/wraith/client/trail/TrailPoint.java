package com.groid.cinematics.compat.vzling.wraith.client.trail;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public final class TrailPoint {
    private final Vec3 pos;
    private final Vec3 offset;
    private Vector4f color = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private float progressFactor;

    private TrailPoint(Vec3 pos, Vec3 offset) {
        this.pos = pos;
        this.offset = offset;
    }

    public static TrailPoint fixed(Vec3 from, Vec3 to) {
        return new TrailPoint(from.add(to).scale(0.5D), to.subtract(from).scale(0.5D));
    }

    public TrailPoint color(float r, float g, float b, float a) {
        this.color = new Vector4f(r, g, b, a);
        return this;
    }

    public Vec3 pos() {
        return this.pos;
    }

    public Vec3 offset() {
        return this.offset;
    }

    public Vector4f color() {
        return this.color;
    }

    public float progressFactor() {
        return this.progressFactor;
    }

    public void setColor(Vector4f color) {
        this.color = color;
    }

    public void setProgressFactor(float progressFactor) {
        this.progressFactor = progressFactor;
    }
}
