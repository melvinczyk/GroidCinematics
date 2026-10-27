package com.groid.cinematics.trophy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** A solo trophy's gold particles (ours from {@code TrophyBlock}'s client ticker, Twilight Forest's from its own tick). */
public final class TrophyFx {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1F, 0.78F, 0.2F), 0.8F);
    private static final DustParticleOptions GOLD_BIG = new DustParticleOptions(new Vector3f(1F, 0.9F, 0.45F), 1.3F);

    private TrophyFx() {}

    /**
     * A solo trophy's gold, each client tick within 24 blocks of the player: a slow ring of motes circling it at two heights, motes
     * drifting up off it, glinting sparks, and a bright one over its crown now and then. Twilight Forest's too.
     */
    public static void gold(Level level, BlockPos pos, float[] b) {
        RandomSource rand = level.random;
        long time = level.getGameTime();
        var me = Minecraft.getInstance().player;
        if (me == null || me.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 24 * 24) return;
        double cx = pos.getX() + 0.5, cz = pos.getZ() + 0.5, top = b[4] / 16, r = Math.max(b[3] - b[0], b[5] - b[2]) / 32 + 0.18;
        if (time % 2 == 0) {                                                                             // the ring: two motes, opposite
            double a = time * 0.09 + pos.asLong() % 7;
            for (int k = 0; k < 2; k++) {
                double t = a + k * Math.PI, y = pos.getY() + top * (k == 0 ? 0.3 : 0.75);
                level.addParticle(GOLD, cx + Math.cos(t) * r, y + Math.sin(a * 2) * 0.05, cz + Math.sin(t) * r, 0, 0.004, 0);
            }
        }
        if (rand.nextInt(3) == 0)                                                                         // motes drifting up off it
            level.addParticle(GOLD, pos.getX() + (b[0] + rand.nextDouble() * (b[3] - b[0])) / 16, pos.getY() + rand.nextDouble() * top,
                    pos.getZ() + (b[2] + rand.nextDouble() * (b[5] - b[2])) / 16, 0, 0.015 + rand.nextDouble() * 0.02, 0);
        if (rand.nextInt(7) == 0)                                                                         // a glinting spark on it
            level.addParticle(ParticleTypes.WAX_ON, cx + (rand.nextDouble() - 0.5) * r * 1.6, pos.getY() + rand.nextDouble() * top,
                    cz + (rand.nextDouble() - 0.5) * r * 1.6, 0, 0, 0);
        if (rand.nextInt(14) == 0)                                                                        // and a bright one over its crown
            level.addParticle(GOLD_BIG, cx + (rand.nextDouble() - 0.5) * 0.6, pos.getY() + top + 0.08, cz + (rand.nextDouble() - 0.5) * 0.6, 0, 0.01, 0);
    }
}
