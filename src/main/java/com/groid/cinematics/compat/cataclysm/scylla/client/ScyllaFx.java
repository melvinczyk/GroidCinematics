package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.client.particle.Options.RainFogParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.Abyss_Mark_Entity;
import com.github.L_Ender.cataclysm.entity.effect.Bolt_strike_Entity;
import com.github.L_Ender.cataclysm.init.ModParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The sea's effects for Scylla's scenes: Cataclysm's own bolts, abyss marks and rain-fog, the game's own water particles. Client
 * side only; the entities are pictures (their damage is the server's), removed when their time is up ({@link #sweep}).
 */
final class ScyllaFx {
    private static int nextId = -0x6B000000;
    private record Doomed(Entity e, long at) {}
    private static final List<Doomed> DOOMED = new ArrayList<>();

    private ScyllaFx() {}

    /** Removes the effect entities whose time is up (called every scene tick). */
    static void sweep() {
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

    private static void add(ClientLevel level, Entity e, int life) {
        level.putNonPlayerEntity(nextId--, e);
        DOOMED.add(new Doomed(e, level.getGameTime() + life));
    }

    /** One of Cataclysm's lightning bolts coloured {@code rgb}, struck down at {@code p} after {@code delay} ticks. */
    static void bolt(Vec3 p, int rgb, int delay) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Bolt_strike_Entity e = new Bolt_strike_Entity(level, p.x, p.y, p.z, 0F, delay, 0F, Minecraft.getInstance().player);
        e.setR(rgb >> 16 & 255);
        e.setG(rgb >> 8 & 255);
        e.setB(rgb & 255);
        add(level, e, delay + 40);
    }

    /** The Leviathan's own mark (the sigil it brands what it wants with), burning into the floor at {@code p}. */
    static void mark(Vec3 p, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Abyss_Mark_Entity e = new Abyss_Mark_Entity(level, p.x, p.y, p.z, life, 0F, 0F, Minecraft.getInstance().player.getUUID(), Minecraft.getInstance().player);
        add(level, e, life + 20);
    }

    /**
     * One of Cataclysm's tidal waves rolling from {@code p} the way {@code yaw} (degrees) points, gone after {@code life} ticks:
     * a wall of water with its own rise, crest and fall.
     */
    static void wave(Vec3 p, float yaw, int life) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        com.github.L_Ender.cataclysm.entity.effect.Wave_Entity e = new com.github.L_Ender.cataclysm.entity.effect.Wave_Entity(level, Minecraft.getInstance().player, life, 0F);
        e.setPos(p.x, p.y, p.z);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setState(1);
        add(level, e, life + 10);
    }

    /** A wave from {@code from} rolling at {@code to}. */
    static void waveAt(Vec3 from, Vec3 to, int life) {
        Vec3 d = to.subtract(from);
        wave(from, (float) (Math.toDegrees(Math.atan2(-d.x, d.z))), life);
    }

    static void particle(ParticleOptions o, Vec3 at, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(o, true, at.x, at.y, at.z, v.x, v.y, v.z);
    }

    /** Cataclysm's drifting rain-fog (the haze of a storm over water), {@code size} its scale. */
    static void fog(Vec3 at, float size) {
        particle(new RainFogParticleOptions(size), at, Vec3.ZERO);
    }

    static void rainCloud(Vec3 at) {
        particle(ModParticle.RAIN_CLOUD.get(), at, Vec3.ZERO);
    }

    /** A burst of spray at {@code p} (n droplets). */
    static void spray(Vec3 p, int n, double spread, double up, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * spread, up * (0.5 + rnd.nextDouble()), (rnd.nextDouble() - 0.5) * spread);
            particle(ParticleTypes.SPLASH, p.add((rnd.nextDouble() - 0.5), 0, (rnd.nextDouble() - 0.5)), v);
            if (i % 3 == 0) particle(ParticleTypes.BUBBLE_POP, p.add(0, 0.3, 0), v.scale(0.6));
        }
    }

    /** Rain falling over a disc of radius {@code r} round {@code c}, {@code n} drops this tick. */
    static void rain(Vec3 c, double r, double top, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = Math.sqrt(rnd.nextDouble()) * r;
            particle(ParticleTypes.RAIN, c.add(Math.cos(a) * d, top + rnd.nextDouble() * 3, Math.sin(a) * d), new Vec3(0, -0.5, 0));
        }
    }
}
