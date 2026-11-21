package com.groid.cinematics.added.lab.iron;
import org.joml.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class SparkParticleOptions extends DustParticleOptions {
    public SparkParticleOptions(Vector3f color) { super(color, 0.6f); }
}
