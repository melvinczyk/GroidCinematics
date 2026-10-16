package com.groid.cinematics.compat.cataclysm.leviathan.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Dimensional_Rift_Entity;
import com.github.L_Ender.cataclysm.entity.effect.Abyss_Mark_Entity;
import com.github.L_Ender.cataclysm.entity.effect.Bolt_strike_Entity;
import com.groid.cinematics.compat.cataclysm.CataFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** The Deep's effects for the Leviathan's scenes: Cataclysm's own bolts, marks and rift, the game's own water particles. Client side only. */
final class LeviathanFx {
    /** Sound effects sit under the Deep's voice. */
    private static final float SFX = 0.55F;

    private LeviathanFx() {}

    static void at(String id, Vec3 p, float volume, float pitch) {
        com.groid.cinematics.cinema.client.CineSound.at(id, p, volume * SFX, pitch);
    }

    static void flat(String id, float volume, float pitch) {
        com.groid.cinematics.cinema.client.CineSound.flat(id, volume * SFX, pitch);
    }

    /** One of Cataclysm's lightning bolts coloured {@code rgb}, struck at {@code p} after {@code delay} ticks. */
    static void bolt(Vec3 p, int rgb, int delay) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Bolt_strike_Entity e = new Bolt_strike_Entity(level, p.x, p.y, p.z, 0F, delay, 0F, Minecraft.getInstance().player);
        e.setR(rgb >> 16 & 255);
        e.setG(rgb >> 8 & 255);
        e.setB(rgb & 255);
        CataFx.put(e, delay + 40);
    }

    /** The Leviathan's own sigil, burning into the floor at {@code p}. */
    static void mark(Vec3 p, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        var me = Minecraft.getInstance().player;
        CataFx.put(new Abyss_Mark_Entity(level, p.x, p.y, p.z, life, 0F, 0F, me.getUUID(), me), life + 20);
    }

    /** A tear in the water at {@code p}, open for {@code life} ticks: Cataclysm's own dimensional rift, the Titan's door. */
    static void rift(Vec3 p, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Dimensional_Rift_Entity e = new Dimensional_Rift_Entity(level, p.x, p.y, p.z, Minecraft.getInstance().player);
        e.setLifespan(life);
        CataFx.put(e, life + 20);
    }

    /** The Titan's door: Cataclysm's own abyss portal, open for {@code life} ticks at {@code p}, its face turned {@code yaw} degrees. */
    static void portal(Vec3 p, float yaw, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        var e = new com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Portal_Entity(
                com.github.L_Ender.cataclysm.init.ModEntities.ABYSS_PORTAL.get(), level);
        e.setPos(p.x, p.y, p.z);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setLifespan(life);
        e.setEntrance(true);
        CataFx.put(e, life + 20);
    }

    /** {@code n} of {@code o} spread round a horizontal ring of radius {@code r} about {@code c}, rising at {@code up}. */
    static void ring(ParticleOptions o, Vec3 c, double r, int n, double up, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            particle(o, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), new Vec3((rnd.nextDouble() - 0.5) * 0.02, up * (0.5 + rnd.nextDouble()), (rnd.nextDouble() - 0.5) * 0.02));
        }
    }

    /** A burst of {@code n} of {@code o} flung out of {@code c} at {@code speed}. */
    static void burst(ParticleOptions o, Vec3 c, int n, double speed, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3(rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()).normalize().scale(speed * (0.3 + rnd.nextDouble()));
            particle(o, c, v);
        }
    }

    static void particle(ParticleOptions o, Vec3 at, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(o, true, at.x, at.y, at.z, v.x, v.y, v.z);
    }

    /** Bubbles rising through a column of water {@code r} round {@code c}, {@code n} this tick, from {@code y0} up {@code h}. */
    static void bubbles(Vec3 c, double r, double y0, double h, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = Math.sqrt(rnd.nextDouble()) * r;
            particle(ParticleTypes.BUBBLE, new Vec3(c.x + Math.cos(a) * d, y0 + rnd.nextDouble() * h, c.z + Math.sin(a) * d), new Vec3(0, 0.05 + rnd.nextDouble() * 0.1, 0));
        }
    }
}
