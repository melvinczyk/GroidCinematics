package com.groid.cinematics.added.archaion.fx;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: stands in for aaa_particles' emitter description (Archaion plays Effekseer effects with it). The effect names are kept; {@link AAALevel} plays each
 * as a burst of vanilla particles instead, so the port needs no extra mod.
 */
public final class ParticleEmitterInfo {
    public final String effect;
    Vec3 pos = Vec3.ZERO;
    float scale = 1.0f;
    Entity bound;

    public ParticleEmitterInfo(ResourceLocation id) {
        this.effect = id.getPath();
    }

    public ParticleEmitterInfo position(Vec3 p) { this.pos = p; return this; }
    public ParticleEmitterInfo position(double x, double y, double z) { this.pos = new Vec3(x, y, z); return this; }
    public ParticleEmitterInfo scale(float s) { this.scale = s; return this; }
    public ParticleEmitterInfo rotation(float x, float y, float z) { return this; }
    public ParticleEmitterInfo bindOnEntity(Entity e) { this.bound = e; return this; }
}
