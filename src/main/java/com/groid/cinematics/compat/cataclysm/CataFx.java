package com.groid.cinematics.compat.cataclysm;

import com.github.L_Ender.cataclysm.client.particle.Options.AfterImageParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RoarParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.Flame_Strike_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Flame_Jet_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Cataclysm's own effects, played on the client for the scenes (nothing here touches the server): the Flame Strike (its
 * sigil on the floor and the pillar that erupts from it), the Flame Jet, and its Ring, Roar and After-image particles, with
 * Cataclysm's own textures, the ones Ignis throws in his fights.
 */
public final class CataFx {
    private static int nextId = -0x6A000000;

    private CataFx() {}

    private record Doomed(Entity e, long at) {}
    private static final java.util.List<Doomed> DOOMED = new java.util.ArrayList<>();

    /** Client entities made here that outlive their effect are removed {@code ticks} after they were made. */
    private static void expire(Entity e, int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) DOOMED.add(new Doomed(e, level.getGameTime() + ticks));
    }

    /** Called each client tick: removes what has had its time. */
    public static void sweep() {
        ClientLevel level = Minecraft.getInstance().level;
        if (DOOMED.isEmpty()) return;
        if (level == null) {
            DOOMED.clear();
            return;
        }
        long now = level.getGameTime();
        DOOMED.removeIf(d -> {
            if (now < d.at && !d.e.isRemoved()) return false;
            d.e.discard();
            return true;
        });
    }

    /** Sound effects sit well under a boss's voice: Cataclysm scenes play them at this share of the volume the scripts name. */
    private static final float SFX = 0.4F;

    public static void at(String id, Vec3 p, float volume, float pitch) {
        com.groid.cinematics.cinema.client.CineSound.at(id, p, volume * SFX, pitch);
    }

    public static void flat(String id, float volume, float pitch) {
        com.groid.cinematics.cinema.client.CineSound.flat(id, volume * SFX, pitch);
    }

    /** Puts a client-side picture entity into the world for {@code life} ticks (its damage, if any, is the server's). */
    public static void put(Entity e, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        add(level, e);
        expire(e, life);
    }

    private static void add(ClientLevel level, Entity e) {
        level.putNonPlayerEntity(nextId--, e);
    }

    /**
     * A Flame Strike at {@code p}: its sigil is drawn on the floor for {@code wait} ticks, then the fire erupts; gone after
     * {@code life} ticks.
     */
    public static void strike(Vec3 p, float radius, int life, int wait, int delay, boolean soul) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Flame_Strike_Entity e = new Flame_Strike_Entity(level, p.x, p.y, p.z, 0F, life, wait, delay, radius, 0F, 0F, soul, null);
        add(level, e);
    }

    /** A Flame Jet: a column of fire thrown up out of the floor at {@code p}. */
    public static void jet(Vec3 p, float yaw, int delay) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Flame_Jet_Entity e = new Flame_Jet_Entity(level, p.x, p.y, p.z, yaw, delay, 0F, null);
        add(level, e);
        // the server's 'spike' event: the jet only plays its eruption once told its attack has begun
        e.handleEntityEvent((byte) 4);
    }

    /**
     * Cataclysm's ring particle at {@code p}: {@code pitch} 90 lays it flat on the floor, 0 stands it up facing {@code yaw}
     * (degrees); {@code behavior} 0 steady, 1 growing, 2 shrinking; {@code face} turns it to the camera.
     */
    public static void ring(Vec3 p, float yaw, float pitch, float scale, int life, int rgb, float alpha, boolean face, int behavior) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new RingParticleOptions((float) Math.toRadians(yaw), (float) Math.toRadians(pitch), life, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha, scale, face, behavior),
                true, p.x, p.y, p.z, 0, 0, 0);
    }

    /** Cataclysm's roar particle (the expanding cone of a bellow): size from {@code from} to {@code to}. */
    public static void roar(Vec3 p, int rgb, float alpha, float from, float grow, float to, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new RoarParticleOptions(life, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha, from, grow, to), true, p.x, p.y, p.z, 0, 0, 0);
    }

    /** A ghost of the entity left standing where it is, fading over {@code life} ticks. */
    public static void afterImage(Entity e, int rgb, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new AfterImageParticleOptions(e.getId(), rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, false, life), true, e.getX(), e.getY(), e.getZ(), 0, 0, 0);
    }

    /** Particle by Cataclysm's registry (no options). */
    public static void spark(Vec3 p, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.SPARK.get(), true, p.x, p.y, p.z, v.x, v.y, v.z);
    }

    public static void shockwave(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.SHOCK_WAVE.get(), true, p.x, p.y, p.z, 0, 0, 0);
    }

    public static void ignisExplode(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.IGNIS_EXPLODE.get(), true, p.x, p.y, p.z, 0, 0, 0);
    }

    /** A particle of Cataclysm's by registry name, with a velocity. */
    public static void particle(net.minecraft.core.particles.ParticleOptions p, Vec3 at, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(p, true, at.x, at.y, at.z, v.x, v.y, v.z);
    }

    /** Maledictus's spectral blue flame, drifting. */
    public static void phantomFlame(Vec3 at, Vec3 v) {
        particle(ModParticle.PHANTOM_WING_FLAME.get(), at, v);
    }

    /** Shards of a block flung out from {@code at} (n of them): ice breaking, stone cracking. */
    public static void shards(net.minecraft.world.level.block.state.BlockState state, Vec3 at, int n, double speed, net.minecraft.util.RandomSource rnd) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        var opt = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, state);
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3(rnd.nextGaussian(), Math.abs(rnd.nextGaussian()) * 0.8, rnd.nextGaussian()).normalize().scale(speed * (0.3 + rnd.nextDouble()));
            level.addParticle(opt, true, at.x + (rnd.nextDouble() - 0.5) * 0.8, at.y + rnd.nextDouble() * 0.8, at.z + (rnd.nextDouble() - 0.5) * 0.8, v.x, v.y, v.z);
        }
    }

    /** One shard of a block at {@code at}, moving at {@code v}. */
    public static void shardsAt(net.minecraft.world.level.block.state.BlockState state, Vec3 at, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, state), true, at.x, at.y, at.z, v.x, v.y, v.z);
    }

    /** A Phantom Halberd stabbed down at {@code p} (Maledictus's own spectral spear), client-side; {@code kind} 1-4 its stab, gone after {@code life} ticks. */
    public static void halberd(Vec3 p, float yaw, int delay, int kind, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        // the viewer stands in as its caster (it is only a picture: damage is the server's)
        var e = new com.github.L_Ender.cataclysm.entity.projectile.Phantom_Halberd_Entity(level, p.x, p.y, p.z, yaw, delay, Minecraft.getInstance().player, 0F);
        add(level, e);
        e.setState(1 + Math.floorMod(kind, 4));
        e.handleEntityEvent((byte) 4);
        expire(e, life + delay);
    }

    /** Cataclysm's lightning storm: bolts falling about {@code p} for {@code life} ticks, {@code size} wide. */
    public static void lightning(Vec3 p, int life, float size) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        var e = new com.github.L_Ender.cataclysm.entity.effect.Lightning_Storm_Entity(level, p.x, p.y, p.z, 0F, life, 0F, 0F, Minecraft.getInstance().player, size);
        add(level, e);
        expire(e, life + 40);
    }
}
