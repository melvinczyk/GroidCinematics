package com.groid.cinematics.added.lab.iron;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class CameraShakeData {
    public final Level level;
    public final int duration;
    public final Vec3 origin;
    public final float radius;

    public CameraShakeData(Level level, int duration, Vec3 origin, float radius) {
        this.level = level; this.duration = duration; this.origin = origin; this.radius = radius;
    }
}
