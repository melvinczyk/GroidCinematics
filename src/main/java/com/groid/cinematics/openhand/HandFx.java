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

    // Every working of the cult is drawn as geometry (client/HandVfx, one HandCast packet per shape), never particles. The ParticleOptions arguments are kept
    // so callers did not change; they choose nothing now.

    /** A ring on the ground (a warning: something lands here): an engraved sigil of radius {@code r}. */
    public static void ring(ServerLevel level, Vec3 c, double r, int points, ParticleOptions p) {
        HandCast.sendNear(level, HandCast.SIGIL, c, c, r, 10);
    }

    /** The whole area a blow will cover: a sigil filling it. */
    public static void fill(ServerLevel level, Vec3 c, double r, int count, ParticleOptions p) {
        HandCast.sendNear(level, HandCast.SIGIL, c, c, r, 10);
    }

    /** A line on the ground (a cast's aim, a lunge's path). */
    public static void line(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions p) {
        HandCast.sendNear(level, p == CRIMSON || p == DEEP ? HandCast.BEAM : HandCast.LINE, from, to, p == CRIMSON || p == DEEP ? 0.6 : 1.2, p == CRIMSON || p == DEEP ? 8 : 10);
    }

    /** A sweep's reach on the ground, from {@code c} along {@code dir} out to {@code r}. */
    public static void fan(ServerLevel level, Vec3 c, Vec3 dir, double r, double half, ParticleOptions p) {
        HandCast.sendNear(level, HandCast.HORIZON, c, c.add(dir), r, 10);
    }

    /** The strike itself standing up out of the ground: a column of crimson light. */
    public static void column(ServerLevel level, Vec3 c, double r, double height) {
        HandCast.sendNear(level, HandCast.PILLAR, c, c, Math.max(0.6, r), 22);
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
