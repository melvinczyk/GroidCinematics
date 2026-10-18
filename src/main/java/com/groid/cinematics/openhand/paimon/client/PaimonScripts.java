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
            if (t < b.heavy) {                                             // his face
                float k = ramp(t, b.name, b.heavy);
                return new Shot(at(c, Mth.lerp(k, 4.4, 3.7), 0.3, FACE - 0.1), at(c, 0, 0, FACE), 38, t == b.name);
            }
            if (t < b.take) {                                              // over his shoulder, down at whoever came
                float k = ramp(t, b.heavy, b.take);
                return new Shot(at(c, -4.6, 2.8, Mth.lerp(k, FACE + 1.4, FACE + 1.0)), at(c, 12, 0, 1.6), 54, t == b.heavy);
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
            if (t == b.heavy) line("s_heavy", NAME);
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
     * His last fall, into the Chariot's Descent: he reels and goes down, the heat goes out of him, and he comes apart: the ash pours up off him, the shapes of
     * him go with it, and the dark comes down; the Descent begins out of it.
     */
    static final class Ash implements CineScript {
        final PaimonBeats.Ash b = new PaimonBeats.Ash();
        PaimonLook.Look look;

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.fall) {                                              // close and low as he reels
                float k = ramp(t, 0, b.fall);
                return new Shot(at(c, Mth.lerp(k, 6.5, 6.0), 1.8, 1.3), at(c, 0, 0, 2.4), 48, t == 0);
            }
            if (t < b.ash) {                                               // down with him
                float k = ramp(t, b.fall, b.ash);
                return new Shot(at(c, Mth.lerp(k, 4.8, 4.2), -1.2, 0.9), at(c, 0, 0, Mth.lerp(k, 1.8, 1.0)), 44, t == b.fall);
            }
            if (t < b.door) {                                              // round him as the ash pours up
                float k = (t - b.ash) / (float) (b.door - b.ash);
                return new Shot(round(c, Mth.lerp(k, -20, 40), 6, Mth.lerp(k, 1.4, 3)), at(c, 0, 0, Mth.lerp(k, 1.2, 3)), 52, t == b.ash);
            }
            if (t < b.come) {                                              // pulled back and up with it
                float k = ramp(t, b.door, b.come);
                return new Shot(at(c, Mth.lerp(k, 10, 14), 2, Mth.lerp(k, 4, 9)), at(c, 0, 0, Mth.lerp(k, 3, 8)), 60, t == b.door);
            }
            float k = ramp(t, b.come, b.end);                              // up into the dark where it went
            return new Shot(at(c, 8, 2, 1.5), at(c, 0, 0, Mth.lerp(k, 10, 18)), 70, t == b.come);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            if (look == null && c.subject() != null) {                    // as soon as his body is here (it can come a tick after the scene)
                look = new PaimonLook.Look() {
                    @Override
                    public float[] body(float partial) {
                        float tt = c.time(partial);
                        if (tt < b.fall) return null;
                        float cool = ramp(tt, b.fall, b.door);
                        return mix(new float[]{1, 1, 1}, SOOT, cool, 1 - 0.45F * ramp(tt, b.ash, b.come) - 0.55F * ramp(tt, b.come, b.gone));
                    }

                    @Override
                    public List<PaimonLook.Shape> shapes(float partial) {
                        float tt = c.time(partial);
                        if (tt < b.ash || tt > b.gone) return List.of();
                        List<PaimonLook.Shape> out = new ArrayList<>();
                        for (int i = 0; i < 3; i++) {                      // shapes of him rising off him and coming apart
                            float k = ((tt - b.ash) / 40F + i / 3F) % 1F;
                            out.add(new PaimonLook.Shape(new Vec3(Math.sin(i * 2.1) * k * 1.5, k * 5, Math.cos(i * 2.1) * k * 1.5), 0, 1 + k * 0.3F,
                                    SOOT[0], SOOT[1], SOOT[2], 0.35F * (1 - k) * (1 - ramp(tt, b.come, b.gone))));
                        }
                        return out;
                    }
                };
                PaimonLook.set(c.subject().getId(), look);
            }
            CineFx.vignette(0.55F);
            if (t == 0) {
                CineSound.at("groidcinematics:paimon.soul", a, 3F, 0.55F);
                CineFx.shake(a, 40, 0.8F, 30);
                CineFx.flash(RED, 0.4F, 0.03F);
            }
            if (t >= b.fall && t < b.gone) shed(a, t < b.ash ? 1.2 : 2.4, t < b.ash ? 2 : t < b.door ? 7 : 12, t < b.door ? 0.06 : 0.12);
            if (t >= b.door && t < b.come) storm(c, 10, 1, 4, 6, 0.3, -0.02);
            if (t == b.fall) {
                line("a_fall", NAME);
                CineSound.at("minecraft:block.beacon.deactivate", a, 2F, 0.6F);
            }
            if (t == b.ash) {
                line("a_ash", NAME);
                CineSound.at("minecraft:block.fire.extinguish", a, 2F, 0.5F);
            }
            if (t == b.door) {
                line("a_door", NAME);
                CineSound.at("minecraft:block.iron_door.open", a, 2F, 0.45F);
                CineSound.at("minecraft:item.elytra.flying", a, 2.5F, 0.6F);
            }
            if (t == b.come) {
                line("a_come", NAME);
                CineSound.at("minecraft:entity.warden.sonic_boom", a, 2F, 0.4F);
                CineFx.shake(a, 48, 1.0F, 24);
                burst(a.add(0, 2, 0), 200, 1.2);
            }
            if (t == b.come + 16) CineFx.fade(1, 0.04F);                  // the dark comes down: the Descent begins out of it
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float tt = c.time(partial);
            return new Fog(ramp(tt, 0, 30), Mth.lerp(ramp(tt, b.fall, b.come), 40, 16), 0.04F, 0.03F, 0.03F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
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
