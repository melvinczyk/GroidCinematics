package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public final class MagicManager {
    private MagicManager() {}

    public static void spawnParticles(Level level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed, boolean force) {
        if (level instanceof ServerLevel sl) {
            for (var p : sl.players()) sl.sendParticles(p, particle, force, x, y, z, count, dx, dy, dz, speed);
        } else {
            for (int i = 0; i < count; i++) level.addParticle(particle, force, x, y, z, dx, dy, dz);
        }
    }
}
