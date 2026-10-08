package com.groid.cinematics.cataclysm.ignis.client;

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
final class IgnisReal {
    private static int nextId = -0x6A000000;

    private IgnisReal() {}

    /** Sound effects sit well under his voice: Ignis's scenes play them at this share of the volume the scripts name. */
    private static final float SFX = 0.4F;

    static void at(String id, Vec3 p, float volume, float pitch) {
        com.groid.cinematics.client.CineSound.at(id, p, volume * SFX, pitch);
    }

    static void flat(String id, float volume, float pitch) {
        com.groid.cinematics.client.CineSound.flat(id, volume * SFX, pitch);
    }

    private static void add(ClientLevel level, Entity e) {
        level.putNonPlayerEntity(nextId--, e);
    }

    /**
     * A Flame Strike at {@code p}: its sigil is drawn on the floor for {@code wait} ticks, then the fire erupts; gone after
     * {@code life} ticks.
     */
    static void strike(Vec3 p, float radius, int life, int wait, int delay, boolean soul) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Flame_Strike_Entity e = new Flame_Strike_Entity(level, p.x, p.y, p.z, 0F, life, wait, delay, radius, 0F, 0F, soul, null);
        add(level, e);
    }

    /** A Flame Jet: a column of fire thrown up out of the floor at {@code p}. */
    static void jet(Vec3 p, float yaw, int delay) {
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
    static void ring(Vec3 p, float yaw, float pitch, float scale, int life, int rgb, float alpha, boolean face, int behavior) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new RingParticleOptions((float) Math.toRadians(yaw), (float) Math.toRadians(pitch), life, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha, scale, face, behavior),
                true, p.x, p.y, p.z, 0, 0, 0);
    }

    /** Cataclysm's roar particle (the expanding cone of a bellow): size from {@code from} to {@code to}. */
    static void roar(Vec3 p, int rgb, float alpha, float from, float grow, float to, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new RoarParticleOptions(life, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha, from, grow, to), true, p.x, p.y, p.z, 0, 0, 0);
    }

    /** A ghost of the entity left standing where it is, fading over {@code life} ticks. */
    static void afterImage(Entity e, int rgb, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.addParticle(new AfterImageParticleOptions(e.getId(), rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, false, life), true, e.getX(), e.getY(), e.getZ(), 0, 0, 0);
    }

    /** Particle by Cataclysm's registry (no options). */
    static void spark(Vec3 p, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.SPARK.get(), true, p.x, p.y, p.z, v.x, v.y, v.z);
    }

    static void shockwave(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.SHOCK_WAVE.get(), true, p.x, p.y, p.z, 0, 0, 0);
    }

    static void ignisExplode(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(ModParticle.IGNIS_EXPLODE.get(), true, p.x, p.y, p.z, 0, 0, 0);
    }
}
