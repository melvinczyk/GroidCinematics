package com.groid.cinematics.added.archaion.fx;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** GROID: plays Archaion's named effects as vanilla particle bursts (see {@link ParticleEmitterInfo}). */
public final class AAALevel {
    private AAALevel() {}

    public static void addParticle(Level level, ParticleEmitterInfo info) { play(level, info); }

    public static void addParticle(Level level, boolean force, ParticleEmitterInfo info) { play(level, info); }

    private static void play(Level level, ParticleEmitterInfo info) {
        Vec3 at = info.bound != null ? info.bound.position().add(info.pos).add(0.0, info.bound.getBbHeight() * 0.5, 0.0) : info.pos;
        float s = Math.max(0.1f, info.scale);
        String e = info.effect;
        ParticleOptions main;
        ParticleOptions extra = null;
        double spread = 0.35 * s;
        int count = Math.min(60, Math.max(3, (int) (10 * s)));
        if (e.startsWith("echo_blast") || e.equals("echo_spin") || e.equals("lod_archaic_summon")) { main = ParticleTypes.SCULK_SOUL; extra = ParticleTypes.SONIC_BOOM; if (!e.equals("echo_blast")) extra = null; }
        else if (e.equals("echo_star")) { main = ParticleTypes.END_ROD; count = 2; spread = 0.1; }
        else if (e.startsWith("lod_boom_ground") || e.equals("lod_smash_initial")) { main = ParticleTypes.CAMPFIRE_COSY_SMOKE; extra = ParticleTypes.EXPLOSION; spread = 0.8 * s; count = Math.min(40, count + 10); }
        else if (e.startsWith("lod_boom") || e.equals("haunter_boom")) { main = ParticleTypes.LARGE_SMOKE; extra = ParticleTypes.EXPLOSION; }
        else if (e.startsWith("lod_falling_block_indicator")) { main = ParticleTypes.CRIT; count = 6; spread = 0.5; }
        else if (e.startsWith("lod_falling_block")) { main = ParticleTypes.POOF; }
        else if (e.equals("lod_aura")) { main = ParticleTypes.SOUL_FIRE_FLAME; count = 4; }
        else if (e.equals("lod_smoking")) { main = ParticleTypes.LARGE_SMOKE; count = 4; }
        else if (e.equals("lod_feed_charge")) { main = ParticleTypes.ENCHANT; count = 12; }
        else if (e.startsWith("teleporter")) { main = ParticleTypes.REVERSE_PORTAL; count = 24; }
        else if (e.equals("grimoray_spell_poison")) { main = ParticleTypes.WITCH; count = 4; spread = 0.2; }
        else if (e.equals("grimoray_spell_harming")) { main = ParticleTypes.DAMAGE_INDICATOR; count = 3; spread = 0.2; }
        else if (e.startsWith("grimoray_spell_healing")) { main = ParticleTypes.HAPPY_VILLAGER; count = 6; spread = 0.4; }
        else { main = ParticleTypes.POOF; }
        burst(level, main, at, count, spread);
        if (extra != null) burst(level, extra, at, 1, 0.0);
    }

    private static void burst(Level level, ParticleOptions p, Vec3 at, int count, double spread) {
        if (level instanceof ServerLevel sl) sl.sendParticles(p, at.x, at.y, at.z, count, spread, spread * 0.6, spread, 0.02);
        else for (int i = 0; i < count; i++) level.addParticle(p, at.x + (level.random.nextDouble() - 0.5) * spread * 2, at.y + (level.random.nextDouble() - 0.5) * spread, at.z + (level.random.nextDouble() - 0.5) * spread * 2, 0, 0.02, 0);
    }
}
