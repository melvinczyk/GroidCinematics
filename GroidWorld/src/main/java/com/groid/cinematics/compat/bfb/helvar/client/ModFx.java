package com.groid.cinematics.compat.bfb.helvar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/**
 * Real particles from the pack's mods for Helvar's scenes, in place of drawn tubes and cones (the user, 2026-10-26: "the FX look like shapes,
 * a cone or a cylinder"): Nether Expansion's soul embers and smoke, Cataclysm's. A type that is missing,
 * or needs data we cannot give it, falls back to a vanilla one.
 */
final class ModFx {
    private static final Map<String, ParticleOptions> CACHE = new HashMap<>();

    private ModFx() {}

    static ParticleOptions type(String id, ParticleOptions fallback) {
        return CACHE.computeIfAbsent(id, k -> ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation(k)) instanceof SimpleParticleType s ? s : fallback);
    }

    static void spawn(String id, ParticleOptions fallback, Vec3 p, Vec3 v) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addAlwaysVisibleParticle(type(id, fallback), true, p.x, p.y, p.z, v.x, v.y, v.z);
    }

    /** A column of soul fire: souls, embers and blue flame streaming up round {@code base}, {@code r} wide, {@code n} a tick. */
    static void soulColumn(Vec3 base, double r, double height, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double an = rnd.nextDouble() * Math.PI * 2, rr = r * Math.sqrt(rnd.nextDouble());
            Vec3 p = base.add(Math.cos(an) * rr, rnd.nextDouble() * height * 0.3, Math.sin(an) * rr);
            Vec3 v = new Vec3(-Math.sin(an) * 0.04, 0.25 + rnd.nextDouble() * 0.35, Math.cos(an) * 0.04);
            switch (i % 4) {
                case 0 -> spawn("minecraft:soul", ParticleTypes.SOUL, p, v.scale(0.5));
                case 1 -> spawn("minecraft:soul_fire_flame", ParticleTypes.SOUL_FIRE_FLAME, p, v);
                case 2 -> spawn("netherexp:small_soul_fire_flame", ParticleTypes.SOUL_FIRE_FLAME, p, v.scale(0.8));
                default -> spawn("minecraft:soul_fire_flame", ParticleTypes.SOUL_FIRE_FLAME, p, v.scale(0.7));
            }
        }
    }

    /** A jet of soul fire bursting up out of the floor at {@code p}. */
    static void soulJet(Vec3 p, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.15, 0.6 + rnd.nextDouble() * 0.6, (rnd.nextDouble() - 0.5) * 0.15);
            spawn(i % 3 == 0 ? "netherexp:small_soul_fire_flame" : i % 3 == 1 ? "minecraft:soul" : "minecraft:soul_fire_flame", ParticleTypes.SOUL_FIRE_FLAME,
                    p.add((rnd.nextDouble() - 0.5) * 0.6, 0.1, (rnd.nextDouble() - 0.5) * 0.6), v);
        }
    }

    /** A ring of soul smoke and embers rolling out along the floor from {@code c}. */
    static void soulRing(Vec3 c, double speed, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double an = i * Math.PI * 2 / n + rnd.nextDouble() * 0.1;
            Vec3 d = new Vec3(Math.cos(an), 0, Math.sin(an));
            spawn(i % 2 == 0 ? "minecraft:soul_fire_flame" : "minecraft:soul", ParticleTypes.SOUL, c.add(d.scale(0.8)).add(0, 0.2, 0),
                    d.scale(speed).add(0, 0.02, 0));
        }
    }

    /** Red fire and smoke welling up round {@code base} (Azazel's coming). */
    static void redColumn(Vec3 base, double r, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double an = rnd.nextDouble() * Math.PI * 2, rr = r * Math.sqrt(rnd.nextDouble());
            Vec3 p = base.add(Math.cos(an) * rr, rnd.nextDouble() * 2, Math.sin(an) * rr);
            Vec3 v = new Vec3(0, 0.2 + rnd.nextDouble() * 0.4, 0);
            spawn(i % 3 == 0 ? "netherexp:red_smoke" : i % 3 == 1 ? "minecraft:flame" : "minecraft:lava", ParticleTypes.FLAME, p, v);
        }
    }
}
