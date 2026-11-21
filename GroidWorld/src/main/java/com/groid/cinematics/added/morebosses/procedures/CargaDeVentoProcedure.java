package com.groid.cinematics.added.morebosses.procedures;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;

/**
 * GROID: the Wind Burst's landing on a block: an explosion that breaks nothing and a sphere of 600 particles, radius 3. The decompiled original (a
 * frame lambda over a shape switch, with a "minecraft:sga_n" particle id that never existed, so it drew end rods) did not compile; this is what it did.
 */
public class CargaDeVentoProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z) {
        if (world instanceof Level level && !level.isClientSide()) level.explode((Entity) null, x, y, z, 3.0F, ExplosionInteraction.NONE);
        sphere(world, x, y, z);
    }

    static void sphere(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel srv)) return;
        int count = 600;
        double ga = Math.PI * (3.0D - Math.sqrt(5.0D));
        for (int i = 0; i < count; ++i) {
            double f = ((double) i + 0.5D) / (double) count;
            double yy = 1.0D - 2.0D * f;
            double r = Math.sqrt(Math.max(0.0D, 1.0D - yy * yy));
            double th = ga * (double) i;
            srv.sendParticles(ParticleTypes.END_ROD, x + Math.cos(th) * r * 3.0D, y + yy * 3.0D, z + Math.sin(th) * r * 3.0D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
