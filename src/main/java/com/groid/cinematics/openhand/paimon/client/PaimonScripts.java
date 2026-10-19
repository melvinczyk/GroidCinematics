package com.groid.cinematics.openhand.paimon.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.openhand.paimon.PaimonBeats;
import com.groid.cinematics.openhand.paimon.PaimonScenes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Paimon's three scenes, the client half ({@link PaimonScenes}), voiced ({@link PaimonBeats}): his lines, sound, ash and light, his own clips (the server plays
 * them), how his body is drawn ({@link PaimonLook}), and a title card. Shots are laid out from the scene's front (toward whoever came).
 */
public final class PaimonScripts {
    private static final int RED = 0xFF4A3A, DEEP = 0x5A0008, GOLD = 0xFFC860;

    private PaimonScripts() {}

    public static void register() {
        ClientScenes.register(PaimonScenes.DOOR, Door::new);
        ClientScenes.register(PaimonScenes.ASH, Ash::new);
        ClientScenes.register(PaimonScenes.REBIRTH, Rebirth::new);
    }

    static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    /** A point in the scene's frame: {@code f} toward the viewer, {@code r} to their right, {@code u} up, from the anchor. */
    static Vec3 at(SceneCtx c, double f, double r, double u) {
        return c.anchor.add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    private static void title(String key, int c1, int c2) {
        CineHud.title(new CineHud.Title(Component.translatable(key), Component.translatable(key + ".sub"), c1, c2, 16, 60, 26, 4.2F));
    }

    private static final Component NAME = Component.translatable("entity.groidcinematics.paimon.true");
    private static final Component ECHO = Component.translatable("entity.groidcinematics.paimon");

    static void line(String line, Component who) {
        CineSound.line(PaimonBeats.BANK, line, Vec3.ZERO, who, RED, 2);
    }

    /** Up to where he hangs through the Summoning (the server holds him there, {@link PaimonScenes#ALOFT}). */
    static final double UP = PaimonScenes.ALOFT, MID = UP + 1.8, FACE = UP + 3.2;
    private static final float[] SOOT = {0.07F, 0.06F, 0.06F};

    static net.minecraft.client.multiplayer.ClientLevel level() {
        return net.minecraft.client.Minecraft.getInstance().level;
    }

    /** A point on a circle about the anchor, {@code deg} from the scene's front, {@code r} out, {@code u} up. */
    static Vec3 round(SceneCtx c, double deg, double r, double u) {
        return c.anchor.add(c.front.yRot((float) Math.toRadians(deg)).scale(r)).add(0, u, 0);
    }

    /** Ash in the room: grey and white flakes drifting down over everything, and soot hanging in the air. */
    static void ashSnow(SceneCtx c, int rate) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < rate; i++) {
            Vec3 p = c.anchor.add((r.nextDouble() - 0.5) * 30, 1 + r.nextDouble() * 11, (r.nextDouble() - 0.5) * 30);
            level.addParticle(r.nextBoolean() ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, p.x, p.y, p.z, 0, 0, 0);
            if (r.nextInt(3) == 0) level.addParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 0, -0.01, 0);
        }
    }

    /**
     * The ash turning about a centre {@code u} up: smoke and soot on a ring of {@code rIn}..{@code rOut}, carried round ({@code spin}) and drawn in ({@code pull}).
     */
    static void storm(SceneCtx c, int rate, double rIn, double rOut, double u, double spin, double pull) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        Vec3 mid = c.anchor.add(0, u, 0);
        for (int i = 0; i < rate; i++) {
            double ang = r.nextDouble() * Math.PI * 2, rad = rIn + r.nextDouble() * (rOut - rIn);
            Vec3 p = mid.add(Math.cos(ang) * rad, (r.nextDouble() - 0.5) * (2 + rad), Math.sin(ang) * rad);
            Vec3 in = mid.subtract(p);
            Vec3 tan = new Vec3(-Math.sin(ang), 0, Math.cos(ang));
            Vec3 v = tan.scale(spin).add(in.scale(pull));
            var type = switch (r.nextInt(6)) {
                case 0, 1 -> ParticleTypes.LARGE_SMOKE;
                case 2 -> ParticleTypes.SQUID_INK;
                case 3 -> ParticleTypes.SMOKE;
                default -> r.nextInt(4) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.LARGE_SMOKE;
            };
            level.addParticle(type, p.x, p.y, p.z, v.x, v.y, v.z);
        }
    }

    /** Ash flung out from a point: smoke, soot and embers thrown in every direction. */
    static void burst(Vec3 at, int n, double speed) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.5, r.nextGaussian()).normalize().scale(speed * (0.4 + r.nextDouble() * 0.8));
            var type = i % 5 == 0 ? ParticleTypes.SQUID_INK : i % 7 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE;
            level.addParticle(type, at.x, at.y + (r.nextDouble() - 0.3) * 3, at.z, d.x, d.y, d.z);
        }
    }

    /** Ash coming off a body: smoke and flakes rising out of the shape of him (about {@code u}, {@code tall} high). */
    static void shed(Vec3 base, double tall, int rate, double rise) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < rate; i++) {
            Vec3 p = base.add((r.nextDouble() - 0.5) * 1.6, r.nextDouble() * tall, (r.nextDouble() - 0.5) * 1.6);
            level.addParticle(r.nextInt(3) == 0 ? ParticleTypes.SQUID_INK : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z,
                    (r.nextDouble() - 0.5) * 0.05, rise * (0.5 + r.nextDouble()), (r.nextDouble() - 0.5) * 0.05);
            if (r.nextInt(4) == 0) level.addParticle(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    /** The colours of gem dust (what he is made of): violet, rose, ice blue, white. */
    static final int[] DUST = {0xB57CFF, 0xFF8FD8, 0x8FD8FF, 0xE8DCFF, 0xC9A0FF};

    /** Gem dust thrown out from a point: glittering motes in its colours, flung {@code speed} a tick in every direction (flatter than up). */
    static void gemBurst(Vec3 at, int n, double speed, double flat) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * flat, r.nextGaussian()).normalize().scale(speed * (0.3 + r.nextDouble() * 0.9));
            String sprite = i % 3 == 0 ? "minecraft:glitter_" + r.nextInt(8) : i % 3 == 1 ? "minecraft:spark_" + (r.nextInt(8)) : "minecraft:generic_" + r.nextInt(4);
            com.groid.cinematics.cinema.fx.Ember.drift(at.add(r.nextGaussian() * 0.4, r.nextGaussian() * 0.6, r.nextGaussian() * 0.4), d, sprite,
                    30 + r.nextInt(50), 0.12F + r.nextFloat() * 0.22F, DUST[r.nextInt(DUST.length)], 0.95F);
        }
    }

    /** Gem dust coming down over the hall: motes falling from {@code high} up to the floor, {@code spread} about the anchor. */
    static void gemRain(SceneCtx c, int n, double high, double spread) {
        var level = level();
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < n; i++) {
            double x = (r.nextDouble() - 0.5) * spread, z = (r.nextDouble() - 0.5) * spread;
            Vec3 p = c.anchor.add(x, high * (0.5 + r.nextDouble() * 0.5), z);
            Vec3 down = c.anchor.add(x + (r.nextDouble() - 0.5) * 2, 0.1, z + (r.nextDouble() - 0.5) * 2);
            com.groid.cinematics.cinema.fx.Ember.converge(p, down, r.nextBoolean() ? "minecraft:glitter_" + r.nextInt(8) : "minecraft:generic_" + r.nextInt(3),
                    50 + r.nextInt(50), 0.08F + r.nextFloat() * 0.12F, DUST[r.nextInt(DUST.length)], 0.85F);
            if (r.nextInt(3) == 0) level.addParticle(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    static float[] mix(float[] a, float[] b, float k, float alpha) {
        return new float[]{Mth.lerp(k, a[0], b[0]), Mth.lerp(k, a[1], b[1]), Mth.lerp(k, a[2], b[2]), alpha};
    }

    /**
     * The Summoning: the room goes dark and the ash comes down; it turns into a storm, draws into a column and shapes of him in it, and closes on him: curled in the
     * air, black as soot; he throws himself open and the ash is blown off the walls. Then he speaks, hovering; his roar, the title, and he comes down.
     */
    static final class Door implements CineScript {
        final PaimonBeats.Door b = new PaimonBeats.Door();
        PaimonLook.Look look;

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.call) {                                              // the hall, the light going out of it
                float k = ramp(t, 0, b.call);
                return new Shot(at(c, Mth.lerp(k, 17, 14), 7, Mth.lerp(k, 6, 5)), at(c, 0, 0, 3), 66, t == 0);
            }
            if (t < b.swirl) {                                             // low in the storm, going round with it
                float k = (t - b.call) / (float) (b.swirl - b.call);
                return new Shot(round(c, Mth.lerp(k, -40, 25), 11, 1.4), at(c, 0, 0, Mth.lerp(k, 3.5, 4.5)), 62, t == b.call);
            }
            if (t < b.form) {                                              // the column: closing in on it, spiralling
                float k = ramp(t, b.swirl, b.form);
                return new Shot(round(c, Mth.lerp(k, 60, 150), Mth.lerp(k, 9, 6), Mth.lerp(k, 2, 4)), at(c, 0, 0, MID), Mth.lerp(k, 60, 50), t == b.swirl);
            }
            if (t < b.bloom) {                                             // close on him curled in the air, black as soot
                float k = ramp(t, b.form, b.bloom);
                return new Shot(at(c, Mth.lerp(k, 5.8, 4.8), 1.6, MID + 0.4), at(c, 0, 0, MID + 0.6), 46, t == b.form);
            }
            if (t < b.dust) {                                              // cut wide and low on the bloom
                float k = ramp(t, b.bloom, b.dust);
                return new Shot(at(c, Mth.lerp(k, 10, 11.5), -3, 0.8), at(c, 0, 0, MID + 0.8), 66, t == b.bloom);
            }
            if (t < b.ash) {                                               // a slow push up at him
                float k = ramp(t, b.dust, b.ash);
                return new Shot(at(c, Mth.lerp(k, 9, 7), 2.5, 1.1), at(c, 0, 0, MID + 1.2), 54, t == b.dust);
            }
            if (t < b.name) {                                              // round his side, the wings
                float k = ramp(t, b.ash, b.name);
                return new Shot(round(c, Mth.lerp(k, 75, 45), 7.5, MID + 0.5), at(c, 0, 0, MID + 0.8), 50, t == b.ash);
            }
            if (t < b.power) {                                             // his face
                float k = ramp(t, b.name, b.power);
                return new Shot(at(c, Mth.lerp(k, 4.4, 3.7), 0.3, FACE - 0.1), at(c, 0, 0, FACE), 38, t == b.name);
            }
            if (t < b.show) {                                              // low and wide: his hand up, the halo opening behind him, the spears in it
                float k = ramp(t, b.power, b.show);
                return new Shot(at(c, Mth.lerp(k, 9.5, 12.5), -3.5, Mth.lerp(k, 1.2, 0.8)), at(c, 0, 0, Mth.lerp(k, FACE, FACE + 2.2)), Mth.lerp(k, 58, 72), t == b.power);
            }
            if (t < b.beam - 10) {                                         // the spears come down: from beside you, the floor before you and him over it
                float k = ramp(t, b.show, b.beam - 10);
                return new Shot(at(c, Mth.lerp(k, 13.5, 12.5), 5.5, 2.2), at(c, 3.5, 0, Mth.lerp(k, 4.5, 3)), 72, t == b.show);
            }
            if (t < b.pillar) {                                            // from the side: the beam from his hand to the floor
                float k = ramp(t, b.beam - 10, b.pillar);
                return new Shot(round(c, Mth.lerp(k, 80, 70), 13, 2.2), at(c, 3, 0, Mth.lerp(k, MID + 1, 2.5)), 64, t == b.beam - 10);
            }
            if (t < b.never) {                                             // the pillar: thrown back by it, the whole hall lit
                float k = ramp(t, b.pillar, b.pillar + 16);
                return new Shot(at(c, Mth.lerp(k, 12, 17), -2.5, Mth.lerp(k, 1.0, 1.6)), at(c, 4, 0, Mth.lerp(k, 4, 7)), Mth.lerp(k, 66, 80), t == b.pillar);
            }
            if (t < b.take) {                                              // over his shoulder, down at whoever came, in the smoke
                float k = ramp(t, b.never, b.take);
                return new Shot(at(c, -4.6, 2.8, Mth.lerp(k, FACE + 1.4, FACE + 1.0)), at(c, 12, 0, 1.6), 54, t == b.never);
            }
            if (t < b.none) {                                              // in on his eyes
                float k = ramp(t, b.take, b.none);
                return new Shot(at(c, Mth.lerp(k, 5.6, 3.2), 0, FACE), at(c, 0, 0, FACE - 0.05), Mth.lerp(k, 34, 24), t == b.take);
            }
            if (t < b.title) {                                             // low and wide for his roar
                return new Shot(at(c, 12, 0.6, 0.5), at(c, 0, 0, MID + 1.2), 68, t == b.none);
            }
            float k = ramp(t, b.title, b.end);                             // high and wide as he comes down
            return new Shot(at(c, Mth.lerp(k, 14, 15.5), 4, Mth.lerp(k, 6.5, 4.5)), at(c, 0, 0, Mth.lerp(k, MID, 2.4)), 62, t == b.title);
        }

        /** Seven shapes of him in the storm, spiralling in to where he hangs and closing on him as he forms. */
        List<PaimonLook.Shape> shapes(SceneCtx c, float partial) {
            float tt = c.time(partial);
            if (tt < b.swirl || tt > b.form + 4) return List.of();
            List<PaimonLook.Shape> out = new ArrayList<>();
            float k = ramp(tt, b.swirl, b.form);
            for (int i = 0; i < 7; i++) {
                double ang = i * Math.PI * 2 / 7 + k * Math.PI * 3;
                double rad = 7.5 * (1 - k) * (1 - k);
                float a = ramp(tt, b.swirl + i * 4, b.swirl + i * 4 + 24) * 0.42F * (1 - ramp(tt, b.form - 4, b.form + 4));
                Vec3 off = new Vec3(Math.cos(ang) * rad, Math.sin(ang * 2 + i) * 1.2 * (1 - k), Math.sin(ang) * rad);
                out.add(new PaimonLook.Shape(off, (float) Math.toDegrees(ang) + 90, 1.25F - 0.25F * k, SOOT[0], SOOT[1], SOOT[2], a));
            }
            return out;
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor, mid = a.add(0, MID, 0);
            if (look == null && c.subject() != null) {                    // as soon as his body is here (it can come a tick after the scene)
                look = new PaimonLook.Look() {
                    @Override
                    public float[] body(float partial) {
                        float tt = c.time(partial);
                        if (tt >= b.bloom + 6) return null;
                        float alpha = ramp(tt, b.form - 12, b.form + 8);
                        return mix(SOOT, new float[]{1, 1, 1}, ramp(tt, b.form, b.bloom + 6), alpha);
                    }

                    @Override
                    public List<PaimonLook.Shape> shapes(float partial) {
                        return Door.this.shapes(c, partial);
                    }
                };
                PaimonLook.set(c.subject().getId(), look);
            }
            CineFx.vignette(t < b.bloom ? 0.7F : 0.5F);
            CineFx.tint(0x000000, t < b.bloom ? 0.22F * ramp(t, 0, 30) : 0.05F);
            // the ash
            if (t < b.call) ashSnow(c, 3 + t / 6);
            else if (t < b.swirl) {
                ashSnow(c, 6);
                storm(c, 14, 5, 12, 3, 0.35, 0.015);
            } else if (t < b.form) {
                float k = ramp(t, b.swirl, b.form);
                ashSnow(c, 3);
                storm(c, 18 + (int) (14 * k), Mth.lerp(k, 3, 0.8), Mth.lerp(k, 9, 3.5), MID, Mth.lerp(k, 0.4, 0.6), Mth.lerp(k, 0.03, 0.09));
            } else if (t < b.bloom) {
                shed(a.add(0, UP, 0), 3.6, 4, 0.03);                       // still smoking, soot crawling on him
                ashSnow(c, 2);
            } else if (t < b.none) {
                ashSnow(c, 1);
                if (t % 2 == 0) shed(a.add(0, UP, 0), 3.6, 1, 0.05);
                if (t >= b.pillar && t < b.take) gemRain(c, 6, 14, 26);       // what the pillar threw up, coming down
            }
            // the sound and the light
            if (t == 0) {
                CineSound.at("minecraft:block.beacon.deactivate", a, 3F, 0.5F);
                CineSound.at("groidcinematics:paimon.summon", a, 3F, 0.5F);
                CineSound.at("minecraft:ambient.soul_sand_valley.mood", a, 3F, 0.6F);
            }
            if (t == 16) CineSound.at("minecraft:ambient.basalt_deltas.additions", a, 3F, 0.5F);
            if (t == b.call) line("s_call", NAME);
            if (t == b.swirl) {
                CineSound.at("minecraft:item.elytra.flying", a, 3F, 0.55F);
                CineSound.at("groidcinematics:paimon.storm", a, 3F, 0.5F);
            }
            if (t >= b.swirl && t < b.form && (t - b.swirl) % 10 == 0) CineFx.shake(a, 40, 0.15F + 0.5F * ramp(t, b.swirl, b.form), 12);
            if (t == b.form) {                                             // the ash closes on him
                CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.6F);
                CineSound.at("minecraft:entity.warden.emerge", a, 2F, 0.5F);
                CineFx.flash(DEEP, 0.5F, 0.04F);
                CineFx.shake(a, 40, 0.9F, 16);
                storm(c, 80, 0.5, 2.5, MID, 0.2, 0.2);
            }
            if (t == b.bloom) {                                            // he throws himself open
                CineSound.at("minecraft:entity.wither.spawn", a, 2.5F, 0.55F);
                CineSound.at("groidcinematics:paimon.halo", a, 3F, 0.6F);
                CineSound.at("minecraft:entity.generic.explode", a, 3F, 0.5F);
                CineFx.flash(RED, 0.55F, 0.035F);
                CineFx.shake(a, 48, 1.2F, 26);
                burst(mid, 260, 1.4);
            }
            if (t == b.dust) line("s_dust", NAME);
            if (t == b.ash) line("s_ash", NAME);
            if (t == b.name) {
                line("s_name", NAME);
                CineFx.flash(RED, 0.3F, 0.04F);
                CineSound.at("groidcinematics:paimon.halo", a, 2F, 0.6F);
            }
            if (t == b.power) {
                line("s_power", NAME);
                CineSound.at("groidcinematics:paimon.cast", a, 2.5F, 0.6F);
            }
            show(c, t);
            if (t == b.never) line("s_never", NAME);
            if (t == b.take) {
                line("s_take", NAME);
                CineSound.at("groidcinematics:paimon.soul", a, 1.5F, 0.5F);
            }
            if (t == b.none) line("s_none", NAME);
            if (t == b.roar) {
                CineFx.shake(a, 48, 1.1F, 24);
                CineFx.flash(RED, 0.35F, 0.04F);
                burst(mid, 120, 1.0);
            }
            if (t == b.title) {
                CineSound.sting();
                CineSound.at("groidcinematics:paimon.verdict", a, 2.5F, 0.8F);
                title("cine.groidcinematics.paimon.door", RED, DEEP);
            }
            if (t == b.end - 6) {
                CineSound.at("minecraft:entity.generic.explode", a, 2F, 0.6F);
                CineFx.shake(a, 30, 0.6F, 10);
                burst(a.add(0, 0.3, 0), 60, 0.6);
            }
        }

        /** His working (the server draws his effects, {@code PaimonScenes.Show}): the sound and the weight of it. */
        void show(SceneCtx c, int t) {
            Vec3 a = c.anchor, mark = at(c, 5.5, 0, 0.1);
            if (t == b.power + 6) {
                CineSound.at("groidcinematics:paimon.halo", a, 3F, 0.5F);
                CineSound.at("minecraft:block.beacon.activate", a, 2.5F, 0.5F);
                CineFx.flash(GOLD, 0.25F, 0.05F);
            }
            for (int i = 0; i < PaimonBeats.Door.SPEARS; i++) {
                if (t == b.power + 14 + i * 4) CineSound.at("groidcinematics:paimon.blade_draw", a.add(0, FACE, 0), 2F, 0.7F + 0.06F * i);
                if (t == b.launch(i)) CineSound.at("groidcinematics:paimon.spear", a.add(0, FACE, 0), 2.5F, 0.85F + 0.05F * i);
                if (t == b.strike(i)) {
                    Vec3 hit = at(c, 5.5 - Math.abs(i - 2) * 0.8, (i - 2) * 2.8, 0.2);
                    CineSound.at("groidcinematics:paimon.impact", hit, 3F, 0.8F + 0.05F * i);
                    CineSound.at("minecraft:entity.generic.explode", hit, 2F, 0.7F + 0.08F * i);
                    CineFx.shake(hit, 40, 0.45F, 10);
                    CineFx.flash(RED, 0.18F, 0.06F);
                    gemBurst(hit, 70, 0.55, 0.9);
                    burst(hit, 30, 0.5);
                }
            }
            if (t == b.beam - 10) CineSound.at("groidcinematics:paimon.beam_charge", a.add(0, FACE, 0), 3F, 0.7F);
            if (t == b.beam) {
                CineSound.at("groidcinematics:paimon.beam", mark, 3F, 0.7F);
                CineFx.shake(mark, 40, 0.3F, 22);
            }
            if (t > b.beam && t < b.pillar && t % 3 == 0) gemBurst(mark, 10, 0.25, 0.4);
            if (t == b.pillar) {
                CineSound.at("groidcinematics:paimon.edict", mark, 4F, 0.6F);
                CineSound.at("minecraft:entity.warden.sonic_boom", mark, 3F, 0.5F);
                CineSound.at("minecraft:entity.lightning_bolt.thunder", mark, 3F, 0.6F);
                CineSound.at("minecraft:entity.generic.explode", mark, 4F, 0.45F);
                CineFx.flash(0xFFE0B0, 0.75F, 0.03F);
                CineFx.shake(mark, 64, 1.4F, 34);
                gemBurst(mark, 420, 1.1, 0.7);
                burst(mark, 160, 1.3);
            }
            if (t > b.pillar && t < b.pillar + 40 && t % 2 == 0) gemBurst(mark.add(0, 2 + (t - b.pillar) * 0.3, 0), 14, 0.35, 1.5);
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float tt = c.time(partial);
            float far = tt < b.bloom ? Mth.lerp(ramp(tt, 0, b.call), 48, 13) : Mth.lerp(ramp(tt, b.bloom, b.bloom + 30), 13, 34);
            return new Fog(ramp(tt, 0, 24), Mth.lerp(ramp(tt, b.title, b.end), far, 60), 0.085F, 0.07F, 0.066F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
            CineFx.tint(0, 0);
            if (look != null) PaimonLook.clear(look);
        }
    }

    /**
     * His last fall, into the Chariot's Descent: he reels and goes down in a fury; the dust he is made of will not hold him: he is pulled up off the floor,
     * arms wide, the light of gem dust cracking out of him and swelling while he cries to his master; and he bursts, the dust of him thrown through the whole
     * hall in a white flash, a pillar and a ring of light. It comes down over everything, glittering; out of it, faint, "He comes."; the dark falls.
     */
    static final class Ash implements CineScript {
        final PaimonBeats.Ash b = new PaimonBeats.Ash();
        PaimonLook.Look look;
        static final float[] GLOW = {0.86F, 0.62F, 1F};

        /** Where his body is: lifted between {@code crack} and the burst (the server lifts him, {@link PaimonScenes#LIFT}). */
        double lift(float t) {
            if (t < b.crack) return 0;
            float k = Math.min(1F, (t - b.crack) / (float) (b.door - b.crack + 20));
            return PaimonScenes.LIFT * k * (2 - k);
        }

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.fall) {                                              // close and low as he reels
                float k = ramp(t, 0, b.fall);
                return new Shot(at(c, Mth.lerp(k, 6.5, 6.0), 1.8, 1.3), at(c, 0, 0, 2.4), 48, t == 0);
            }
            if (t < b.crack) {                                             // down with him, close on his fury
                float k = ramp(t, b.fall, b.crack);
                return new Shot(at(c, Mth.lerp(k, 4.8, 3.9), -1.2, 1.0), at(c, 0, 0, Mth.lerp(k, 1.9, 1.5)), Mth.lerp(k, 46, 40), t == b.fall);
            }
            if (t < b.door) {                                              // low, looking up as the dust pulls him off the floor
                float k = ramp(t, b.crack, b.door);
                return new Shot(round(c, Mth.lerp(k, -30, 10), Mth.lerp(k, 7, 8), 0.5), at(c, 0, 0, 2 + lift(t) + 0.8), Mth.lerp(k, 56, 60), t == b.crack);
            }
            if (t < b.burst) {                                             // in on him, swelling, shaking, the light through every crack
                float k = ramp(t, b.door, b.burst);
                return new Shot(at(c, Mth.lerp(k, 7.5, 5.5), 0.8, 2.6 + lift(t)), at(c, 0, 0, 3 + lift(t)), Mth.lerp(k, 50, 42), t == b.door);
            }
            if (t < b.burst + 30) {                                        // the burst: thrown far back with it
                float k = ramp(t, b.burst, b.burst + 14);
                return new Shot(at(c, Mth.lerp(k, 7, 19), 3, Mth.lerp(k, 3, 5.5)), at(c, 0, 0, 4), Mth.lerp(k, 60, 82), t == b.burst);
            }
            if (t < b.come) {                                              // high over the hall, the dust coming down on all of it
                float k = ramp(t, b.burst + 30, b.come);
                return new Shot(round(c, Mth.lerp(k, 20, 50), 14, Mth.lerp(k, 9, 11)), at(c, 0, 0, Mth.lerp(k, 2, 1)), 74, t == b.burst + 30);
            }
            float k = ramp(t, b.come, b.end);                              // up into the dark where he was
            return new Shot(at(c, 8, 2, 1.5), at(c, 0, 0, Mth.lerp(k, 6, 16)), 70, t == b.come);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor, mid = a.add(0, 2.2 + lift(t), 0);
            if (look == null && c.subject() != null) {                    // as soon as his body is here (it can come a tick after the scene)
                look = new PaimonLook.Look() {
                    @Override
                    public float[] body(float partial) {
                        float tt = c.time(partial);
                        if (tt < b.fall) return null;
                        // the heat goes out of him; then the light of the dust comes up through him, flickering, until he is all light
                        float cool = ramp(tt, b.fall, b.crack);
                        float lit = ramp(tt, b.crack, b.burst);
                        float flick = lit * (0.75F + 0.25F * Mth.sin(tt * (0.6F + lit * 1.4F)));
                        float[] col = mix(mix(new float[]{1, 1, 1}, SOOT, cool * 0.7F, 1), GLOW, flick, 1);
                        return col;
                    }

                    @Override
                    public List<PaimonLook.Shape> shapes(float partial) {
                        float tt = c.time(partial);
                        if (tt < b.crack || tt >= b.burst) return List.of();
                        List<PaimonLook.Shape> out = new ArrayList<>();
                        float swell = ramp(tt, b.crack, b.burst);
                        for (int i = 0; i < 3; i++) {                      // the light swelling out of him: copies of him, larger, pulsing
                            float pulse = 0.5F + 0.5F * Mth.sin(tt * 0.9F + i * 2.1F);
                            out.add(new PaimonLook.Shape(Vec3.ZERO, 0, 1.02F + (0.06F + 0.1F * i) * swell * (0.7F + 0.3F * pulse),
                                    GLOW[0], GLOW[1], GLOW[2], (0.32F - 0.08F * i) * swell * (0.6F + 0.4F * pulse)));
                        }
                        return out;
                    }
                };
                PaimonLook.set(c.subject().getId(), look);
            }
            CineFx.vignette(0.55F);
            if (t == 0) {
                CineSound.at("groidcinematics:paimon.soul", a, 3F, 0.55F);
                CineSound.at("groidcinematics:paimon.mob_hurt", a, 3F, 0.5F);
                CineFx.shake(a, 40, 0.8F, 30);
                CineFx.flash(RED, 0.4F, 0.03F);
            }
            // he falls in a fury
            if (t == b.fall) {
                line("a_fall", NAME);
                CineSound.at("minecraft:entity.ravager.roar", a, 2.5F, 0.5F);
                CineSound.at("minecraft:entity.generic.explode", a, 1.5F, 0.6F);
                CineFx.shake(a, 40, 0.6F, 14);
                burst(a.add(0, 0.3, 0), 50, 0.5);
            }
            if (t >= b.fall && t < b.crack) shed(a, 1.4, 2, 0.05);
            // the dust will not hold him: cracking with light, pulled up off the floor
            if (t == b.crack) {
                line("a_crack", NAME);
                CineSound.at("minecraft:block.amethyst_block.break", mid, 3F, 0.5F);
                CineSound.at("minecraft:block.glass.break", mid, 2.5F, 0.5F);
                CineSound.at("minecraft:block.beacon.power_select", mid, 2.5F, 0.5F);
                CineFx.flash(0xC9A0FF, 0.35F, 0.05F);
            }
            if (t >= b.crack && t < b.burst) {
                float k = ramp(t, b.crack, b.burst);
                if (t % 3 == 0) CineSound.at("minecraft:block.amethyst_block.break", mid, 1.5F, 0.6F + 0.8F * k);
                if (t % 7 == 0) CineSound.at("minecraft:block.amethyst_cluster.break", mid, 1.5F, 0.5F + 0.5F * k);
                if ((t - b.crack) % 10 == 0) CineFx.shake(a, 40, 0.15F + 0.9F * k, 12);
                gemBurst(mid, 3 + (int) (14 * k), 0.08 + 0.2 * k, 1.2);            // dust leaking out of the cracks
                storm(c, (int) (8 * k), 1, 5, 2.2 + lift(t), 0.25, 0.06);         // and the room's ash pulled in to him
            }
            if (t == b.door) {
                line("a_door", NAME);
                CineSound.at("minecraft:block.beacon.activate", mid, 3F, 0.6F);
                CineSound.at("minecraft:entity.warden.sonic_charge", mid, 3F, 0.5F);
                CineSound.at("groidcinematics:paimon.storm", mid, 3F, 0.6F);
            }
            if (t == b.burst - 12) CineSound.at("minecraft:entity.wither.ambient", mid, 3F, 0.4F);
            if (t == b.burst - 6) CineFx.tint(0xFFFFFF, 0.25F);
            // he bursts
            if (t == b.burst) {
                CineSound.at("minecraft:entity.generic.explode", mid, 5F, 0.4F);
                CineSound.at("minecraft:entity.dragon_fireball.explode", mid, 5F, 0.5F);
                CineSound.at("minecraft:entity.warden.sonic_boom", mid, 4F, 0.45F);
                CineSound.at("minecraft:entity.lightning_bolt.thunder", mid, 4F, 0.5F);
                CineSound.at("minecraft:entity.wither.death", mid, 3F, 0.6F);
                CineSound.at("groidcinematics:paimon.mob_death", mid, 4F, 0.5F);
                CineSound.at("minecraft:block.amethyst_cluster.break", mid, 4F, 0.4F);
                CineFx.flash(0xFFFFFF, 0.9F, 0.06F);
                CineFx.tint(0xB57CFF, 0.12F);
                CineFx.shake(a, 64, 2F, 50);
                gemBurst(mid, 1400, 1.6, 0.6);
                gemBurst(mid, 400, 0.6, 1.0);
                burst(mid, 300, 1.6);
            }
            if (t > b.burst && t < b.burst + 16) gemBurst(mid, 80, 1.0 + 0.04 * (t - b.burst), 0.5);
            if (t == b.burst + 8) CineSound.at("minecraft:entity.generic.explode", a, 3F, 0.6F);
            if (t == b.burst + 22) {
                CineSound.at("minecraft:block.amethyst_block.chime", a, 3F, 0.5F);
                CineFx.tint(0, 0);
            }
            // the dust coming down over everything
            if (t > b.burst + 6 && t < b.end) gemRain(c, t < b.come ? 30 : 12, 18, 40);
            if (t > b.burst + 20 && t < b.come && t % 5 == 0) CineSound.at("minecraft:block.amethyst_block.chime", a.add(0, 6, 0), 1.2F, 0.5F + 0.1F * ((t / 5) % 6));
            if (t == b.come) {
                line("a_come", NAME);
                CineSound.at("minecraft:entity.warden.heartbeat", a, 2F, 0.4F);
            }
            if (t == b.come + 16) CineFx.fade(1, 0.04F);                  // the dark comes down: the Descent begins out of it
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float tt = c.time(partial);
            float far = tt < b.burst ? Mth.lerp(ramp(tt, b.fall, b.burst), 40, 22) : Mth.lerp(ramp(tt, b.burst, b.burst + 20), 60, 34);
            return new Fog(ramp(tt, 0, 30), far, 0.06F, 0.04F, 0.08F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
            CineFx.tint(0, 0);
            CineFx.fade(0, 0.03F);
            if (look != null) PaimonLook.clear(look);
        }
    }

    /** An altar answers: the pillar is open and an Echo of him rises on the dais. */
    static final class Rebirth implements CineScript {
        final PaimonBeats.Rebirth b = new PaimonBeats.Rebirth();

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.call) {
                float k = ramp(t, 0, b.call);
                return new Shot(at(c, Mth.lerp(k, 20, 15), 8, Mth.lerp(k, 10, 6)), at(c, 0, 0, 2), 60, t == 0);
            }
            if (t < b.shadow) {
                float k = ramp(t, b.call, b.shadow);
                return new Shot(at(c, Mth.lerp(k, 10, 8.5), -2.5, 1.6), at(c, 0, 0, 2.8), 56, t == b.call);
            }
            float k = ramp(t, b.shadow, b.end);
            return new Shot(at(c, Mth.lerp(k, 4.6, 3.6), 0.6, 3.2), at(c, 0, 0, 3.3), 42, t == b.shadow);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.35F);
            if (t == 0) CineSound.at("minecraft:block.bell.use", a, 3F, 0.45F);
            if (t == 30) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.85F);
            if (t == b.call) {
                CineFx.flash(GOLD, 0.3F, 0.05F);
                line("r_call", ECHO);
            }
            if (t == b.shadow) line("r_shadow", ECHO);
            if (t == b.title) title("cine.groidcinematics.paimon.rebirth", GOLD, DEEP);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }
}
