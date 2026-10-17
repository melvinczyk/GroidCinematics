package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Ultimate Tremorzilla: <b>It Rises</b>, <b>Ultra</b> (the transformation, at half health) and <b>Meltdown</b>. See
 * {@link TremorBeats}. It never speaks: it is revealed. A green storm and lightning; its atomic breath thrown straight up
 * into the clouds; green and violet fighting in it until it is black and violet; at the end it stands, roars, its breath
 * sputters out of it, and the core takes it whole. Its body and roars are Alex's Caves' own.
 */
public final class TremorScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final int RAD = 0x5CFF3A, HOT = 0xC8FF8A, CORE = 0xF2FFE8, BOLT = 0xD8FFC0, VIOLET = 0xFF4A1E, LILAC = 0xFFC49A, CINDER = 0xD8A060, CINDER_HOT = 0xFFE0A8;
    private static final int TITLE = 0x7CFF4A, TITLE_EDGE = 0x1E8A12;
    private static final int[] STRIKES = {48, 64, 78, 90, 100, 106, 112};
    private static final int[] ASH_STRIKES = {84, 100, 114, 128};

    private final TremorBeats.Kind kind;
    private final TremorBeats.Wake w = new TremorBeats.Wake();
    private final TremorBeats.Ash a = new TremorBeats.Ash();
    private final TremorBeats.Ultra u = new TremorBeats.Ultra();
    private final TremorBeats.Death d = new TremorBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 head = Vec3.ZERO;
    private double height = 30, width = 15;
    private boolean violet;
    private int subjectId = -1, fromLook = -1;

    public TremorScript(TremorBeats.Kind kind) {
        this.kind = kind;
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    private int fx() {
        return kind == TremorBeats.Kind.ASH ? CINDER : violet ? VIOLET : RAD;
    }

    private int fxHot() {
        return kind == TremorBeats.Kind.ASH ? CINDER_HOT : violet ? LILAC : HOT;
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = c.right;
        if (c.subject() instanceof TremorzillaEntity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(10, e.getBbHeight());
            width = Math.max(5, e.getBbWidth());
            subjectId = e.getId();
            if (fromLook < 0) fromLook = TremorBoss.look(e);
            violet = TremorBoss.ultraLook(e) || kind == TremorBeats.Kind.ULTRA;
        } else if (base == Vec3.ZERO) {
            base = c.anchor;
        }
        head = base.add(0, height * 0.88, 0).add(front.scale(width * 0.45));
    }

    private Vec3 pt(double f, double rt, double up) {
        return base.add(front.scale(f)).add(side.scale(rt)).add(0, up, 0);
    }

    private Vec3 orbit(double deg, double r, double up) {
        double a = Math.toRadians(deg);
        return base.add(front.scale(Math.cos(a) * r)).add(side.scale(Math.sin(a) * r)).add(0, up, 0);
    }

    private static Vec3 jitter(int t, double amt) {
        RandomSource n = RandomSource.create(t * 13L);
        return new Vec3((n.nextFloat() - 0.5) * amt, (n.nextFloat() - 0.5) * amt, (n.nextFloat() - 0.5) * amt);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        return switch (kind) {
            case WAKE -> wakeShot(t);
            case ASH -> ashShot(t);
            case ULTRA -> ultraShot(t);
            case DEATH -> deathShot(t);
        };
    }

    /** Looking up the length of the breath from beside its shoulder, then the whole pillar from far out. */
    private Shot beamShots(int t, int beam, int beamEnd) {
        double h = height;
        int b = t - beam;
        if (b < 26) {
            double k = ramp(b, 0, 26);
            return new Shot(pt(-0.35 * h, 0.55 * h, 0.45 * h).add(jitter(t, 0.5 * (1 - k))), head.add(0, h * (0.6 + 2.4 * k), 0), 74, (float) (6 * (1 - k)), b == 0).asFree();
        }
        double k = ramp(b, 26, beamEnd - beam);
        return new Shot(pt(2.0 * h + 0.4 * h * k, 0.8 * h, 0.3 * h).add(jitter(t, 0.25)), base.add(0, h * (1.0 + 0.5 * k), 0), 74 + 4 * (float) k, b == 26).asFree();
    }

    private Shot wakeShot(int t) {
        double h = height;
        if (t < w.strike) {
            // the empty place under a green storm, from high and far; a slow crane down
            double k = ramp(t, 0, w.strike);
            return new Shot(pt(1.9 * h - 0.4 * h * k, -0.8 * h, 1.0 * h - 0.5 * h * k), base.add(0, 0.2 * h, 0), 64, t <= 0).asFree();
        }
        if (t < w.reveal) {
            // low, circling the spot as the lightning comes down into it
            double k = ramp(t, w.strike, w.reveal);
            return new Shot(orbit(-60 + 100 * k, 1.2 * h, 1.6), base.add(0, 0.35 * h, 0), 70 - 8 * (float) k, (float) (3 * Math.sin(t * 0.13)), t == w.strike).asFree();
        }
        if (t < w.roar) {
            // the flash, and it is there: right at its feet, looking up the whole height of it
            double k = ramp(t, w.reveal, w.roar);
            return new Shot(pt(0.6 * h, 0.25 * h, 1.0).add(jitter(t, 0.4 * (1 - k))), head, 82 - 6 * (float) k, (float) (-8 * (1 - k)), t == w.reveal).asFree();
        }
        int ro = t - w.roar;
        if (ro < 24) {
            // the face as the jaw opens, pushed in hard
            double k = ramp(ro, 0, 24);
            return new Shot(head.add(front.scale(0.5 * h - 0.18 * h * k)).add(side.scale(0.12 * h)).add(0, -0.06 * h, 0), head, 54 - 12 * (float) k, (float) (-4 * (1 - k)), ro == 0).asFree();
        }
        if (t < w.charge) {
            // low and close, the whole height of it over the lens as the roar goes on
            double k = ramp(t, w.roar + 24, w.charge);
            return new Shot(pt(1.1 * h + 0.2 * h * k, 0.5 * h, 0.6), base.add(0, 0.7 * h, 0), 74 - 4 * (float) k, ro == 24).asFree();
        }
        if (t < w.beam) {
            // behind it, along the back: the spines lighting one after another, all the way up
            double k = ramp(t, w.charge, w.beam);
            return new Shot(orbit(160 - 50 * k, 0.9 * h, 0.55 * h + 0.2 * h * k), base.add(0, 0.65 * h, 0), 66, t == w.charge).asFree();
        }
        if (t < w.beamEnd) return beamShots(t, w.beam, w.beamEnd);
        double k = ramp(t, w.beamEnd, w.end);
        return new Shot(orbit(30 + 50 * k, 1.15 * h + 0.2 * h * k, 0.3 * h + 0.15 * h * k), base.add(0, 0.55 * h, 0), 60, t == w.beamEnd).asFree();
    }

    private Shot ashShot(int t) {
        double h = height;
        if (t < a.crack) {
            // a slow wide look at it standing: high and far, easing in as the light starts to come up in the spines
            double k = ramp(t, 0, a.crack);
            return new Shot(pt(2.3 * h - 0.5 * h * k, -0.95 * h, 0.9 * h - 0.35 * h * k), base.add(0, 0.5 * h, 0), 56 + 6 * (float) k, t <= 0).asFree();
        }
        if (t < a.turn - 24) {
            // round it low as the skin starts to crack, the stone-grey coming up through the green
            double k = ramp(t, a.crack, a.turn - 24);
            return new Shot(orbit(-55 + 105 * k, 1.05 * h - 0.2 * h * k, 0.35 * h + 0.1 * h * k).add(jitter(t, 0.1 + 0.4 * k)), base.add(0, 0.6 * h, 0), 64, t == a.crack).asFree();
        }
        if (t < a.turn) {
            // right in on the chest, the crossfade filling the lens
            double k = ramp(t, a.turn - 24, a.turn);
            return new Shot(pt(0.62 * h - 0.2 * h * k, 0.12 * h, 0.58 * h).add(jitter(t, 0.3 + 0.9 * k)), base.add(0, 0.58 * h, 0), 58 - 8 * (float) k, (float) (-3 * k), false).asFree();
        }
        if (t < a.roar) {
            // the flash, and a hard cut to the ground: it is a different thing standing there
            return new Shot(pt(0.95 * h, 0.35 * h, 0.9), base.add(0, 0.85 * h, 0), 86, t == a.turn).asFree();
        }
        int ro = t - a.roar;
        if (ro < 36) {
            // the low hero angle: looking straight up the length of it as it roars, pushing in
            double k = ramp(ro, 0, 36);
            return new Shot(pt(0.95 * h - 0.25 * h * k, 0.3 * h, 0.9), head.add(0, 0.05 * h, 0), 84 - 14 * (float) k, (float) (-5 * (1 - k)), ro == 0).asFree();
        }
        // pulling out wide on the new shape, ash coming down
        double k = ramp(t, a.roar + 36, a.end);
        return new Shot(orbit(25 - 70 * k, 1.2 * h + 0.5 * h * k, 0.3 * h + 0.2 * h * k), base.add(0, 0.55 * h, 0), 60, t == a.roar + 36).asFree();
    }

    /** Ash coming down and rising off it, smoke, and the odd ember: the look of something cooling. */
    private void cinders(RandomSource rnd, int n, double spread, double up, boolean rising) {
        for (int i = 0; i < n; i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * up, (rnd.nextDouble() - 0.5) * spread);
            Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.05, rising ? 0.05 + rnd.nextDouble() * 0.1 : -0.06 - rnd.nextDouble() * 0.08, (rnd.nextDouble() - 0.5) * 0.05);
            boolean smoke = rnd.nextInt(3) != 0;
            Ember.drift(at, v, smoke ? "minecraft:big_smoke_" + rnd.nextInt(12) : "minecraft:flame", 50 + rnd.nextInt(40), smoke ? 0.8F + rnd.nextFloat() * 1.2F : 0.3F, smoke ? 0x5A524A : CINDER, smoke ? 0.55F : 0.9F);
        }
    }

    /** Rock and scales torn off it: dark chunks thrown out and coming down. */
    private void debris(RandomSource rnd, Vec3 at, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, s = (0.4 + 0.6 * rnd.nextDouble()) * speed;
            Vec3 v = new Vec3(Math.cos(ang) * s, 0.15 + rnd.nextDouble() * 0.5 - 0.35 * rnd.nextDouble(), Math.sin(ang) * s);
            Ember.drift(at, v, "minecraft:generic_" + rnd.nextInt(8), 26 + rnd.nextInt(22), 0.45F + rnd.nextFloat() * 0.6F, rnd.nextBoolean() ? 0x3C3732 : 0x6E655B, 1F);
        }
    }

    private void ashCues(int t, RandomSource rnd) {
        float charge = ramp(t, a.charge, a.turn);
        float crack = ramp(t, a.crack, a.turn);
        CineFx.tint(0x3A3A32, 0.08F + 0.16F * charge);
        if (t == 0) {
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
            CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F);
        }
        if (t < a.turn && t % Math.max(8, 22 - (int) (14 * charge)) == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.7F + 0.5F * charge, 0.5F + 0.4F * charge);
            CineFx.shake(base, 140, 0.06F + 0.4F * charge, 8);
        }
        if (t == a.charge) CineSound.at(snd("charge_normal"), head, 12F, 0.7F);
        if (t > a.charge && t < a.turn && t % 3 == 0) cinders(rnd, 2 + (int) (6 * charge), width * 1.2, height, true);
        // the skin cracking: sparks of rock off the chest and smoke, harder as it goes
        if (t >= a.crack && t < a.turn) {
            if ((t - a.crack) % 7 == 0) {
                CineSound.at("minecraft:block.deepslate.break", base.add(0, height * 0.55, 0), 20F, 0.5F + 0.4F * crack);
                CineFx.shake(base, 160, 0.3F + 0.8F * crack, 10);
                debris(rnd, base.add(0, height * (0.4 + 0.3 * rnd.nextDouble()), 0).add(front.scale(width * 0.3)), 14 + (int) (26 * crack), 0.8);
                cinders(rnd, 6, width, height * 0.7, true);
            }
            if (t % 6 == 0) CineFx.flash(CINDER_HOT, 0.05F + 0.12F * crack, 0.2F);
        }
        for (int s : ASH_STRIKES) {
            if (t != s) continue;
            CineFx.flash(BOLT, 0.3F + 0.3F * crack, 0.08F);
            CineFx.shake(base, 180, 0.7F, 14);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.5F + rnd.nextFloat() * 0.3F);
            CineSound.at("minecraft:entity.lightning_bolt.impact", base, 8F, 0.6F);
            debris(rnd, base.add(0, 2, 0), 30, 1.0);
        }
        if (t == a.turn - 8) CineSound.at(snd("charge_complete"), head, 14F, 0.6F);
        if (t == a.turn) {
            CineFx.flash(0xFFF2DC, 1F, 0.035F);
            CineFx.shake(base, 240, 2.0F, 70);
            CineFx.blur(9F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
            CineSound.at(snd("stomp_attack"), base, 16F, 0.5F);
            // the spines let go: steam off the whole length of its back
            for (int i = 0; i < 12; i++) cinders(rnd, 10, width * 0.8, height, true);
            debris(rnd, base.add(0, height * 0.5, 0), 160, 1.5);
            burst(rnd, base.add(0, height * 0.5, 0), 180, 1.8, CINDER);
        }
        if (t == a.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.7F);
            CineFx.shake(base, 220, 1.5F, 60);
        }
        if (t > a.roar && t < a.roar + TremorBeats.ROAR && t % 2 == 0) {
            CineFx.shake(base, 200, 0.35F, 6);
            cinders(rnd, 6, 1.4 * height, height, false);
        }
        if (t > a.turn && t % 3 == 0) cinders(rnd, 3, 1.6 * height, 1.2 * height, false);
    }

    private Shot ultraShot(int t) {
        double h = height;
        if (t < u.charge + 24) {
            // a slow creep at ground level; it stands dead still and the light starts to come up in it
            double k = ramp(t, 0, u.charge + 24);
            return new Shot(pt(1.6 * h - 0.2 * h * k, 0.7 * h, 1.0), head.add(0, -0.25 * h, 0), 62, t <= 0).asFree();
        }
        if (t < u.flicker) {
            // round behind it along the spines as they charge
            double k = ramp(t, u.charge + 24, u.flicker);
            return new Shot(orbit(150 - 70 * k, 1.1 * h, 0.6 * h), base.add(0, 0.6 * h, 0), 62, t == u.charge + 24).asFree();
        }
        if (t < u.turn) {
            // the change fighting in it: hard cuts, faster and faster, between the face and the burning back
            int cut = t < u.flicker + 24 ? 12 : t < u.flicker + 40 ? 8 : 5;
            int n = (t - u.flicker) / cut;
            Vec3 j = jitter(t, 0.15 + 0.5 * ramp(t, u.flicker, u.turn));
            if (n % 2 == 0)
                return new Shot(head.add(front.scale(0.42 * h)).add(side.scale(0.15 * h * (n % 4 == 0 ? 1 : -1))).add(j), head, 50, (float) (n % 4 == 0 ? 6 : -6), (t - u.flicker) % cut == 0).asFree();
            return new Shot(orbit(180 + (n % 4 == 1 ? 35 : -35), 0.75 * h, 0.75 * h).add(j), base.add(0, 0.62 * h, 0), 58, (t - u.flicker) % cut == 0).asFree();
        }
        if (t < u.roar) {
            // white, and then the new thing standing in it: low and wide
            double k = ramp(t, u.turn, u.roar);
            return new Shot(pt(1.6 * h + 0.2 * h * k, 0.6 * h, 0.5).add(jitter(t, 0.6 * (1 - k))), base.add(0, 0.6 * h, 0), 80 - 8 * (float) k, t == u.turn).asFree();
        }
        int ro = t - u.roar;
        if (ro < 24) {
            // below the jaw, looking up into the roar
            double k = ramp(ro, 0, 24);
            return new Shot(head.add(front.scale(0.4 * h)).add(side.scale(0.1 * h)).add(0, -0.45 * h, 0), head.add(0, 0.05 * h * k, 0), 76 - 12 * (float) k, (float) (-6 * (1 - k)), ro == 0).asFree();
        }
        if (t < u.beam) {
            // side-on, the whole black length of it
            double k = ramp(t, u.roar + 24, u.beam);
            return new Shot(pt(0.1 * h, 1.3 * h + 0.2 * h * k, 0.35 * h), base.add(0, 0.5 * h, 0), 64, ro == 24).asFree();
        }
        if (t < u.beamEnd) return beamShots(t, u.beam, u.beamEnd);
        double k = ramp(t, u.beamEnd, u.end);
        return new Shot(orbit(-20 + 50 * k, 1.15 * h + 0.2 * h * k, 0.2 * h + 0.15 * h * k), base.add(0, 0.55 * h, 0), 60, t == u.beamEnd).asFree();
    }

    private Shot deathShot(int t) {
        double h = height;
        if (t < d.roar) {
            // three-quarter, low: it staggers and does not go down
            double k = ramp(t, 0, d.roar);
            return new Shot(pt(1.3 * h - 0.1 * h * k, 0.8 * h, 0.2 * h).add(jitter(t, 0.3)), base.add(0, 0.55 * h, 0), 62, t <= 0).asFree();
        }
        if (t < d.beam) {
            // under the jaw: the last roar, at the sky
            double k = ramp(t, d.roar, d.beam);
            return new Shot(head.add(front.scale(0.35 * h)).add(side.scale(-0.12 * h)).add(0, -0.5 * h, 0), head.add(0, 0.15 * h * k, 0), 74 - 8 * (float) k, (float) (5 * (1 - k)), t == d.roar).asFree();
        }
        if (t < d.beamEnd) return beamShots(t, d.beam, d.beamEnd);
        if (t < d.melt) {
            // circling close as the core runs away and lights it through; the camera can hardly hold still
            double k = ramp(t, d.core, d.melt);
            return new Shot(orbit(40 + 120 * k, 1.1 * h + 0.3 * h * k, 0.3 * h + 0.2 * h * k).add(jitter(t, 0.1 + 1.2 * k)), base.add(0, 0.5 * h, 0), 66 + 6 * (float) k, t == d.core).asFree();
        }
        // far out: the meltdown standing where it stood
        double k = ramp(t, d.melt, d.end);
        return new Shot(pt(2.2 * h + 0.4 * h * k, 0.9 * h, 0.3 * h + 0.3 * h * k).add(jitter(t, 0.8 * (1 - k))), base.add(0, 0.8 * h + 0.5 * h * k, 0), 76, t == d.melt).asFree();
    }

    // ------------------------------------------------------------------ cues

    private static String snd(String id) {
        return "alexscaves:tremorzilla_" + id;
    }

    private void motes(RandomSource rnd, int n, double spread, double up, int rgb) {
        for (int i = 0; i < n; i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * up, (rnd.nextDouble() - 0.5) * spread);
            Ember.drift(at, new Vec3((rnd.nextDouble() - 0.5) * 0.04, 0.04 + rnd.nextDouble() * 0.08, (rnd.nextDouble() - 0.5) * 0.04),
                    "minecraft:generic_" + rnd.nextInt(8), 40 + rnd.nextInt(30), 0.4F + rnd.nextFloat() * 0.4F, rnd.nextInt(3) == 0 ? fxHot() : rgb, 0.85F);
        }
    }

    private void burst(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, s = 0.3 + 0.7 * rnd.nextDouble();
            Vec3 v = new Vec3(Math.cos(a) * s, 0.2 + rnd.nextDouble() * 0.6, Math.sin(a) * s).scale(speed);
            Ember.drift(at, v, "minecraft:generic_" + rnd.nextInt(8), 30 + rnd.nextInt(30), 0.5F + rnd.nextFloat() * 0.5F, rnd.nextBoolean() ? rgb : fxHot(), 1F);
        }
    }

    private void title(String key, int in, int hold, int out) {
        CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor." + key), Component.translatable("cine.groidcinematics.tremor." + key + ".sub"),
                kind == TremorBeats.Kind.WAKE ? TITLE : 0xFF7A3A, kind == TremorBeats.Kind.WAKE ? TITLE_EDGE : 0x7A1E08, in, hold, out, 2.6F));
        CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.3F);
    }

    /** The breath thrown up into the sky: start, its hum while it lasts, and the clouds catching. */
    private void beamCues(int t, int beam, int beamEnd, RandomSource rnd, boolean sputter) {
        if (t == beam) {
            CineSound.at(snd("beam_start"), head, 14F, sputter ? 0.6F : 0.8F);
            CineFx.flash(fxHot(), 0.6F, 0.05F);
            CineFx.shake(base, 200, 1.4F, 60);
            CineFx.blur(6F);
            burst(rnd, head, 90, 1.2, fx());
        }
        if (t > beam && t < beamEnd) {
            if ((t - beam) % 16 == 1) CineSound.at(snd("beam_loop"), head, 12F, sputter ? 0.6F : 0.85F);
            if (t % 2 == 0) CineFx.shake(base, 200, 0.35F, 6);
            Vec3 top = head.add(0, height * 3.2, 0);
            if (t % 3 == 0) burst(rnd, top, 6, 2.5, fx());
            if (sputter && t % 9 == 0) CineSound.flat("minecraft:block.fire.extinguish", 0.6F, 0.5F);
        }
        if (t == beam + 12) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.5F);
        if (t == beamEnd) CineSound.at(snd("beam_end"), head, 12F, 0.8F);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        morph(t);
        CineFx.vignette(0.6F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        switch (kind) {
            case WAKE -> wakeCues(t, rnd);
            case ASH -> ashCues(t, rnd);
            case ULTRA -> ultraCues(t, rnd);
            case DEATH -> deathCues(t, rnd);
        }
    }

    private void wakeCues(int t, RandomSource rnd) {
        float storm = ramp(t, 0, 50);
        CineFx.tint(0x2A6A10, 0.08F + 0.12F * storm);
        motes(rnd, 1 + (int) (5 * storm), 2.0 * height, 0.6 * height, RAD);
        if (t == 0) {
            CineSound.flat("minecraft:weather.rain", 0.8F, 0.6F);
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
        }
        if (t < w.strike && t % 22 == 6) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.45F);
        if (t < w.reveal && t % 14 == 2) CineSound.flat("minecraft:block.beacon.ambient", 0.4F + 0.5F * ramp(t, 0, w.reveal), 0.5F);
        for (int s : STRIKES) {
            if (t != s) continue;
            CineFx.flash(BOLT, 0.35F + 0.3F * ramp(t, w.strike, w.reveal), 0.08F);
            CineFx.shake(base, 160, 0.5F, 12);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.55F + rnd.nextFloat() * 0.3F);
            CineSound.at("minecraft:entity.lightning_bolt.impact", base, 8F, 0.6F);
            burst(rnd, base.add(0, 0.5, 0), 40, 0.8, RAD);
        }
        if (t >= w.strike && t < w.reveal && t % 6 == 0) CineFx.shake(base, 140, 0.15F + 0.35F * ramp(t, w.strike, w.reveal), 8);
        if (t == w.reveal) {
            CineFx.flash(CORE, 1F, 0.04F);
            CineFx.shake(base, 200, 1.6F, 60);
            CineFx.blur(7F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
            CineSound.at(snd("stomp_attack"), base, 14F, 0.6F);
            burst(rnd, base.add(0, 1, 0), 200, 1.8, RAD);
        }
        if (t == w.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.8F);
            CineFx.shake(base, 200, 1.4F, 60);
            CineFx.blur(5F);
        }
        if (t > w.roar && t < w.roar + 50 && t % 2 == 0) {
            CineFx.shake(base, 200, 0.3F, 6);
            motes(rnd, 8, 1.4 * height, height, RAD);
        }
        if (t == w.charge) CineSound.at(snd("charge_normal"), head, 12F, 0.8F);
        if (t == w.beam - 8) CineSound.at(snd("charge_complete"), head, 12F, 0.8F);
        if (t > w.charge && t < w.beam && t % 2 == 0) motes(rnd, 5, width, height, RAD);
        beamCues(t, w.beam, w.beamEnd, rnd, false);
        if (t == w.title) title("wake", 20, 80, 36);
    }

    private void ultraCues(int t, RandomSource rnd) {
        float charge = ramp(t, u.charge, u.turn);
        CineFx.tint(violet ? 0x7A1E08 : 0x2A6A10, 0.1F + 0.12F * charge);
        if (t < u.turn && t % 14 == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.6F + 0.5F * charge, 0.5F + 0.4F * charge);
            CineFx.shake(base, 140, 0.08F + 0.35F * charge, 8);
        }
        if (t == u.charge) CineSound.at(snd("charge_normal"), head, 12F, 0.75F);
        if (t > u.charge && t < u.turn && t % 2 == 0) motes(rnd, 3 + (int) (8 * charge), width * 1.2, height, fx());
        // the change: each flip a crack of light, faster and faster
        if (t >= u.flicker && t < u.turn) {
            int step = t < u.flicker + 24 ? 8 : t < u.flicker + 40 ? 4 : 2;
            if ((t - u.flicker) % step == 0) {
                CineFx.flash(violet ? VIOLET : RAD, 0.12F + 0.25F * ramp(t, u.flicker, u.turn), 0.12F);
                CineSound.at("minecraft:entity.lightning_bolt.impact", head, 6F, 1.2F + rnd.nextFloat() * 0.5F);
            }
            if (t % 10 == 0) CineSound.flat("minecraft:block.beacon.power_select", 0.8F, 0.5F + 1.0F * ramp(t, u.flicker, u.turn));
        }
        if (t == u.turn - 6) CineSound.at(snd("charge_complete"), head, 14F, 0.6F);
        if (t == u.turn) {
            CineFx.flash(0xFFFFFF, 1F, 0.03F);
            CineFx.shake(base, 220, 1.8F, 70);
            CineFx.blur(8F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.7F, 0.6F);
            burst(rnd, base.add(0, height * 0.5, 0), 260, 2.0, VIOLET);
        }
        if (t == u.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.65F);
            CineFx.shake(base, 220, 1.5F, 60);
        }
        if (t > u.roar && t < u.roar + TremorBeats.ROAR && t % 2 == 0) {
            CineFx.shake(base, 200, 0.35F, 6);
            motes(rnd, 6, 1.4 * height, height, VIOLET);
        }
        beamCues(t, u.beam, u.beamEnd, rnd, false);
        if (t == u.title) title("ultra", 16, 70, 30);
    }

    private void deathCues(int t, RandomSource rnd) {
        float melt = ramp(t, d.core, d.melt);
        CineFx.tint(violet ? 0x7A1E08 : 0x2A6A10, 0.08F + 0.18F * melt * (1F - ramp(t, d.melt + 30, d.end)));
        if (t == 0) {
            CineSound.at(snd("death"), base, 16F, 0.75F);
            CineFx.shake(base, 160, 0.7F, 30);
        }
        if (t < d.roar && t % 8 == 0) CineSound.at(snd("stomp"), base, 12F, 0.5F + rnd.nextFloat() * 0.1F);
        if (t == d.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.55F);
            CineFx.shake(base, 200, 1.0F, 50);
        }
        beamCues(t, d.beam, d.beamEnd, rnd, true);
        if (t >= d.core && t < d.melt) {
            if (t % 2 == 0) motes(rnd, 3 + (int) (12 * melt), width * 1.4, height, fx());
            if (t % 10 == 0) CineSound.flat("minecraft:block.beacon.ambient", 0.6F + 0.4F * melt, 0.5F + 1.2F * melt);
            if (t % 4 == 0) CineFx.shake(base, 180, 0.1F + 0.6F * melt, 6);
            if (t % 20 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F + melt);
        }
        if (t == d.melt - 10) CineSound.flat("alexscaves:nuclear_siren", 0.8F, 0.8F);
        if (t == d.melt) {
            CineFx.flash(CORE, 1F, 0.02F);
            CineFx.shake(base, 300, 2.2F, 100);
            CineFx.blur(10F);
            CineSound.flat("alexscaves:nuclear_explosion", 1F, 0.8F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.25F);
            burst(rnd, base.add(0, height * 0.4, 0), 320, 2.6, fx());
        }
        if (t > d.melt && t % 2 == 0) motes(rnd, 10, 2.2 * height, 2 * height, fx());
        if (t == d.title) title("death", 18, 70, 34);
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        morph(time);
        switch (kind) {
            case ASH -> {
                float k = ramp(time, a.crack, a.turn);
                float pulse = 0.8F + 0.2F * Mth.sin(time * (0.4F + 0.9F * k));
                float flash = 1F - Mth.clamp((time - a.turn) / 18F, 0F, 1F);
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.55, 0).subtract(front.scale(width * 0.2)), (float) height * 0.7F, 0F, argb(0.3F * k * pulse, CINDER));
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.6, 0).add(front.scale(width * 0.3)), (float) height * 0.3F, 0F, argb(0.35F * k * pulse, CINDER_HOT));
                if (time >= a.turn) flare(pose, buffers, cam, GLOW, base.add(0, height * 0.5, 0), (float) height * 2.2F, 0F, argb(0.7F * flash, CINDER_HOT));
                for (int s : ASH_STRIKES) bolt(pose, buffers, cam, time - s, s);
                shock(pose, buffers, cam, time - a.turn, 3.2F, CINDER);
                shock(pose, buffers, cam, time - a.roar, 2.4F, CINDER_HOT);
            }
            case WAKE -> {
                groundGlow(pose, buffers, cam, time, ramp(time, w.strike, w.reveal) * (1F - 0.7F * ramp(time, w.roar, w.end)));
                for (int s : STRIKES) bolt(pose, buffers, cam, time - s, s);
                shock(pose, buffers, cam, time - w.reveal, 3.0F, RAD);
                shock(pose, buffers, cam, time - w.roar, 2.4F, HOT);
                skyBeam(pose, buffers, cam, time, w.beam, w.beamEnd, false);
            }
            case ULTRA -> {
                float k = ramp(time, u.charge, u.turn) * (1F - 0.4F * ramp(time, u.roar + 40, u.end));
                float pulse = 0.8F + 0.2F * Mth.sin(time * (0.6F + 1.2F * ramp(time, u.flicker, u.turn)));
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.55, 0).subtract(front.scale(width * 0.2)), (float) height * 0.8F, 0F, argb(0.35F * k * pulse, fx()));
                flare(pose, buffers, cam, GLOW, head, (float) height * 0.35F, 0F, argb(0.4F * k * pulse, fxHot()));
                float turn = 1F - Mth.clamp((time - u.turn) / 20F, 0F, 1F);
                if (time >= u.turn) flare(pose, buffers, cam, GLOW, base.add(0, height * 0.5, 0), (float) height * 2.5F, 0F, argb(0.8F * turn, LILAC));
                shock(pose, buffers, cam, time - u.turn, 3.6F, VIOLET);
                shock(pose, buffers, cam, time - u.roar, 2.6F, LILAC);
                skyBeam(pose, buffers, cam, time, u.beam, u.beamEnd, false);
            }
            case DEATH -> {
                skyBeam(pose, buffers, cam, time, d.beam, d.beamEnd, true);
                float k = ramp(time, d.core, d.melt);
                float pulse = 0.7F + 0.3F * Mth.sin(time * (0.3F + 1.4F * k));
                float alive = 1F - ramp(time, d.melt, d.melt + 4);
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.5, 0), (float) height * (0.3F + 0.9F * k), 0F, argb(0.55F * k * pulse * alive, fx()));
                flare(pose, buffers, cam, FLARE, base.add(0, height * 0.5, 0), (float) height * 0.4F * k, time * 0.05F, argb(0.6F * k * alive, CORE));
                meltdown(pose, buffers, cam, time);
                shock(pose, buffers, cam, time - d.melt, 4.5F, CORE);
                shock(pose, buffers, cam, time - d.melt - 8, 3.4F, fx());
            }
        }
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float rad, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, rad, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    /**
     * Its atomic breath straight up into the storm: a white core in a coloured sheath out of the mouth, a bloom where it
     * leaves the jaw, and the clouds burning in a spreading ring where it hits them. {@code sputter}: the dying one, flickering.
     */
    private void skyBeam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, int beam, int beamEnd, boolean sputter) {
        float on = ramp(time, beam, beam + 6) * (1F - ramp(time, beamEnd - 10, beamEnd));
        if (on <= 0.01F) return;
        if (sputter) on *= (Mth.sin(time * 1.7F) > -0.2F ? 1F : 0.15F) * (0.6F + 0.4F * Mth.sin(time * 0.9F));
        float wob = 1F + 0.08F * Mth.sin(time * 2.1F);
        double r = width * 0.11 * wob * (sputter ? 0.7 : 1);
        Vec3 top = head.add(0, height * 3.6, 0);
        int col = fx();
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        column(vc, pose, cam, head, top, r * 4.0, argb(0.25F * on, col), argb(0.05F * on, col));
        column(vc, pose, cam, head, top, r * 2.0, argb(0.7F * on, col), argb(0.35F * on, col));
        column(vc, pose, cam, head, top, r * 0.8, argb(0.95F * on, CORE), argb(0.8F * on, CORE));
        // the clouds catching: rings spreading out from where it hits them
        for (int i = 0; i < 3; i++) {
            float age = ((time - beam) + i * 14) % 42;
            double rr = r * 4 + age * width * 0.12;
            float a = (1F - age / 42F) * on;
            Draw.ring(vc, pose, cam, top, rr * 0.85, rr, 40, argb(0F, col), argb(0.6F * a, col));
            Draw.ring(vc, pose, cam, top, rr, rr * 1.15, 40, argb(0.6F * a, fxHot()), argb(0F, col));
        }
        buffers.endBatch(CineRenderTypes.glow());
        float pulse = 0.85F + 0.15F * Mth.sin(time * 1.3F);
        flare(pose, buffers, cam, GLOW, head, (float) (width * 0.9), 0F, argb(0.7F * on * pulse, col));
        flare(pose, buffers, cam, FLARE, head, (float) (width * 0.45), time * 0.08F, argb(0.9F * on, CORE));
        flare(pose, buffers, cam, GLOW, top, (float) (height * 1.6), 0F, argb(0.55F * on, col));
    }

    /** A shaft of light from {@code a} to {@code b}: three crossed quads round its line, so it reads from any side. */
    private static void column(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int colA, int colB) {
        Vec3 d = b.subtract(a).normalize();
        Vec3 ref = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 p = d.cross(ref).normalize(), q = d.cross(p).normalize();
        for (int i = 0; i < 3; i++) {
            double ang = Math.PI * i / 3;
            Vec3 s = p.scale(Math.cos(ang) * width / 2).add(q.scale(Math.sin(ang) * width / 2));
            Draw.quad(vc, pose, cam, a.add(s), a.subtract(s), b.subtract(s), b.add(s), colA, colA, colB, colB);
        }
    }

    /** The ground under the storm lit green from beneath, brightening with every strike. */
    private void groundGlow(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float k) {
        if (k <= 0.01F) return;
        float pulse = 0.75F + 0.25F * Mth.sin(time * 0.5F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 at = base.add(0, 0.12, 0);
        Draw.ring(vc, pose, cam, at, 0, width * 1.2, 40, argb(0.6F * k * pulse, HOT), argb(0.25F * k, RAD));
        Draw.ring(vc, pose, cam, at, width * 1.2, width * 2.4, 40, argb(0.25F * k, RAD), argb(0F, RAD));
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, 1, 0), (float) width * 2F * k, 0F, argb(0.4F * k * pulse, RAD));
    }

    /** One lightning strike into the spot, {@code age} ticks old: a jagged white-green line from the clouds, gone in a few ticks. */
    private void bolt(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float age, int seed) {
        if (age < 0 || age > 7) return;
        float a = 1F - age / 7F;
        RandomSource rs = RandomSource.create(seed * 911L);
        double top = height * 3.0;
        int segs = 16;
        Vec3 off = side.scale((rs.nextDouble() - 0.5) * width).add(front.scale((rs.nextDouble() - 0.5) * width * 0.6));
        Vec3 prev = base.add(off.scale(0.2)).add(0, top, 0);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int s = 1; s <= segs; s++) {
            double f = (double) s / segs;
            Vec3 next = base.add(off.scale(0.2 * (1 - f))).add(0, top * (1 - f), 0)
                    .add((rs.nextDouble() - 0.5) * 4 * (1 - f), 0, (rs.nextDouble() - 0.5) * 4 * (1 - f));
            column(vc, pose, cam, prev, next, 2.4, argb(0.25F * a, RAD), argb(0.25F * a, RAD));
            column(vc, pose, cam, prev, next, 0.7, argb(0.95F * a, BOLT), argb(0.95F * a, BOLT));
            prev = next;
        }
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, 1, 0), (float) width * 1.5F, 0F, argb(0.7F * a, BOLT));
    }

    /** The core let go: a column of light where it stood and a cloud of it standing over the place. */
    private void meltdown(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, d.melt, d.melt + 20) * (1F - ramp(time, d.end - 40, d.end));
        if (k <= 0.01F) return;
        float rise = ramp(time, d.melt, d.end);
        double colH = height * (1.2 + 2.8 * rise);
        int col = fx();
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 foot = base.add(0, 0.5, 0), top = base.add(0, colH, 0);
        double wd = width * 0.5;
        column(vc, pose, cam, foot, top, wd * 2.6, argb(0.55F * k, col), argb(0.2F * k, col));
        column(vc, pose, cam, foot, top, wd * 1.2, argb(0.95F * k, fxHot()), argb(0.5F * k, col));
        column(vc, pose, cam, foot, top, wd * 0.4, argb(1F * k, CORE), argb(0.7F * k, CORE));
        buffers.endBatch(CineRenderTypes.glow());
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.3F);
        flare(pose, buffers, cam, GLOW, top, (float) (height * (1.0 + 1.6 * rise)), 0F, argb(0.6F * k * pulse, col));
        flare(pose, buffers, cam, FLARE, top, (float) (height * 0.7 * k), time * 0.01F, argb(0.6F * k, CORE));
        flare(pose, buffers, cam, GLOW, foot, (float) (height * 2.0), 0F, argb(0.4F * k, col));
    }

    /** A ring racing across the ground, {@code k} ticks old. */
    private void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k, float speed, int rgb) {
        if (k < 0 || k >= 44) return;
        double rad = 1 + k * speed * 1.4;
        float a = 1F - k / 44F;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 at = base.add(0, 0.15, 0);
        Draw.ring(vc, pose, cam, at, rad * 0.9, rad, 40, argb(0F, rgb), argb(0.8F * a, rgb));
        Draw.ring(vc, pose, cam, at, rad, rad * 1.1 + 0.4, 40, argb(0.8F * a, rgb), argb(0F, rgb));
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = switch (kind) {
            case WAKE -> 0.15F + 0.3F * ramp(time, 0, 50) * (1F - 0.4F * ramp(time, w.roar, w.end));
            case ASH -> 0.18F + 0.22F * ramp(time, a.crack, a.turn);
            case ULTRA -> 0.3F;
            case DEATH -> 0.25F + 0.2F * ramp(time, d.core, d.melt) * (1F - ramp(time, d.melt + 30, d.end));
        };
        if (kind == TremorBeats.Kind.ASH) return new Fog(k, 220, 0.2F, 0.17F, 0.13F);
        return violet ? new Fog(k, 220, 0.26F, 0.07F, 0.04F) : new Fog(k, 220, 0.12F, 0.23F, 0.08F);
    }

    /** The skin crossfade for this frame: green to charred grey, charred grey to red-veined, red-veined to frozen at the end. */
    private void morph(float time) {
        if (subjectId < 0) return;
        switch (kind) {
            case ASH -> TremorMorph.set(subjectId, 0, 1, ramp(time, a.crack, a.turn) * (0.92F + 0.08F * Mth.sin(time * 0.7F)) + (time >= a.turn ? 1F : 0F));
            case ULTRA -> {
                float p = ramp(time, u.flicker, u.turn);
                // the old skin fights back: the crossfade stutters faster and faster
                float fight = 0.18F * Mth.sin(time * (0.5F + 1.6F * p)) * p * (1F - p) * 4F;
                TremorMorph.set(subjectId, Math.max(fromLook, 0), 2, time >= u.turn ? 1F : p + fight);
            }
            case DEATH -> TremorMorph.set(subjectId, 2, 3, 0.9F * ramp(time, d.core, d.melt));
            default -> {}
        }
    }

    @Override
    public void end(SceneCtx c) {
        if (subjectId >= 0) TremorMorph.clear(subjectId);
        CineFx.vignette(0);
    }
}
