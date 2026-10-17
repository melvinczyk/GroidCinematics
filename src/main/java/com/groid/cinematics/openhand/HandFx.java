package com.groid.cinematics.openhand;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The look of the Open Hand's workings (server-sent particles, one place so the red and the gold stay the same everywhere): a dark crimson
 * for the cult's fire and warnings, gold for what Azazel gilds. Never the blue of Helvar's soul fire, never vanilla's orange flame alone.
 */
public final class HandFx {
    public static final ParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(0.72F, 0.04F, 0.07F), 1.5F);
    public static final ParticleOptions DEEP = new DustParticleOptions(new Vector3f(0.34F, 0.0F, 0.04F), 1.8F);
    public static final ParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.74F, 0.18F), 1.3F);

    private HandFx() {}

    /** A ring on the ground (a warning: something lands here), {@code points} dust motes round {@code r}. */
    public static void ring(ServerLevel level, Vec3 c, double r, int points, ParticleOptions p) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            level.sendParticles(p, c.x + Math.cos(a) * r, c.y + 0.12, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    /** A disc of dust inside a ring (the whole area a blow will cover). */
    public static void fill(ServerLevel level, Vec3 c, double r, int count, ParticleOptions p) {
        for (int i = 0; i < count; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = Math.sqrt(level.random.nextDouble()) * r;
            level.sendParticles(p, c.x + Math.cos(a) * d, c.y + 0.1, c.z + Math.sin(a) * d, 1, 0, 0.02, 0, 0);
        }
    }

    /** A thin line of dust (a cast's aim). */
    public static void line(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions p) {
        Vec3 d = to.subtract(from);
        int n = Math.max(2, (int) (d.length() * 2));
        for (int i = 0; i <= n; i++) {
            Vec3 at = from.add(d.scale(i / (double) n));
            level.sendParticles(p, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    /** A fan on the ground (a sweep's reach): its two edges and its arc, from {@code c} along {@code dir} out to {@code r}, {@code half} radians either side. */
    public static void fan(ServerLevel level, Vec3 c, Vec3 dir, double r, double half, ParticleOptions p) {
        double yaw = Math.atan2(dir.z, dir.x);
        for (double a : new double[]{yaw - half, yaw + half}) line(level, c, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), p);
        int n = Math.max(6, (int) (r * half * 3));
        for (int i = 0; i <= n; i++) {
            double a = yaw - half + 2 * half * i / n;
            for (double k : new double[]{0.55, 1.0}) level.sendParticles(p, c.x + Math.cos(a) * r * k, c.y, c.z + Math.sin(a) * r * k, 1, 0, 0, 0, 0);
        }
    }

    /** Fire standing up out of the ground (the strike itself): red flame with embers in a tall column. */
    public static void column(ServerLevel level, Vec3 c, double r, double height) {
        for (int i = 0; i < 26; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = Math.sqrt(level.random.nextDouble()) * r;
            double y = level.random.nextDouble() * height;
            level.sendParticles(ParticleTypes.FLAME, c.x + Math.cos(a) * d, c.y + y, c.z + Math.sin(a) * d, 1, 0.05, 0.1, 0.05, 0.04);
            if (i % 2 == 0) level.sendParticles(CRIMSON, c.x + Math.cos(a) * d, c.y + y, c.z + Math.sin(a) * d, 1, 0.1, 0.2, 0.1, 0);
            if (i % 4 == 0) level.sendParticles(ParticleTypes.LAVA, c.x + Math.cos(a) * d, c.y + y * 0.4, c.z + Math.sin(a) * d, 1, 0, 0, 0, 0);
        }
        level.sendParticles(GOLD, c.x, c.y + 0.4, c.z, 8, r * 0.5, 0.3, r * 0.5, 0);
    }

    public static void sound(ServerLevel level, BlockPos at, SoundEvent s, float vol, float pitch) {
        level.playSound(null, at, s, SoundSource.HOSTILE, vol, pitch);
    }

    /** The bell of the rite (a heavy, low note). */
    public static void bell(ServerLevel level, BlockPos at, float vol, float pitch) {
        level.playSound(null, at, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, vol, pitch);
        level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, vol * 0.7F, pitch * 0.9F);
    }
}
