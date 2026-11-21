package com.groid.cinematics.trophy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/** A solo trophy's gold particles (ours from {@code TrophyBlock}'s client ticker, Twilight Forest's from its own tick). */
public final class TrophyFx {
    private TrophyFx() {}

    /**
     * A solo trophy's gold, each client tick within 24 blocks of the player: glinting sparks on it, nothing else (no dust motes or ring
     * circling it: they were a nuisance). Twilight Forest's too.
     */
    public static void gold(Level level, BlockPos pos, float[] b) {
        RandomSource rand = level.random;
        var me = Minecraft.getInstance().player;
        if (me == null || me.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 24 * 24) return;
        double cx = pos.getX() + 0.5, cz = pos.getZ() + 0.5, top = b[4] / 16, r = Math.max(b[3] - b[0], b[5] - b[2]) / 32 + 0.18;
        if (rand.nextInt(7) == 0)
            level.addParticle(ParticleTypes.WAX_ON, cx + (rand.nextDouble() - 0.5) * r * 1.6, pos.getY() + rand.nextDouble() * top,
                    cz + (rand.nextDouble() - 0.5) * r * 1.6, 0, 0, 0);
    }
}
