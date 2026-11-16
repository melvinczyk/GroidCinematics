package com.groid.cinematics.added.lab.iron;
import org.joml.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class FogParticleOptions extends DustParticleOptions {
    public FogParticleOptions(Vector3f color, float scale) { super(color, Math.min(4.0f, scale)); }
}
