package com.groid.cinematics.added.lab.iron;
import org.joml.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;

/** GROID: Iron's blastwave ring as a coloured dust burst (Groid World has no ring particle of its own here). */
public class BlastwaveParticleOptions extends DustParticleOptions {
    public BlastwaveParticleOptions(Vector3f color, float scale) { super(color, Math.min(4.0f, Math.max(0.5f, scale / 6.0f))); }
}
