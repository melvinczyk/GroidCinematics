package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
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
 * The Ultimate Tremorzilla's two scenes, see {@link TremorBeats}. It never speaks: it is revealed.
 * <p>
 * <b>It Rises</b>: the ground shakes, splits in green light out from one spot, its spines break the surface and it climbs
 * out of the earth (the renderer sinks the model by {@link #rise}); it roars, its spines light from tail to
 * head, and it throws its breath level across the land until the horizon goes up.
 * <p>
 * <b>Ultra</b>: bowed and steaming, red cracking through the grey hide, the light gathering in its chest, the nuclear pulse
 * in a dome; then red-veined, the roar, and a red breath into the sky. Its body and roars are Alex's Caves' own.
 */
public final class TremorScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final int RAD = 0x5CFF3A, HOT = 0xC8FF8A, CORE = 0xF2FFE8, EMBER = 0xFF3A14, EMBER_HOT = 0xFFA060, DUST = 0x8A7A5A;
    private static final int TITLE = 0x7CFF4A, TITLE_EDGE = 0x1E8A12, TITLE_RED = 0xFF5A2A, TITLE_RED_EDGE = 0x7A1408;
    /** The cracks out from where it rises: one seed per crack. */
    private static final int CRACKS = 9;

    private final TremorBeats.Kind kind;
    private final TremorBeats.Wake w = new TremorBeats.Wake();
    private final TremorBeats.Ash a = new TremorBeats.Ash();
    private final TremorBeats.Ultra u = new TremorBeats.Ultra();
    private Vec3 base = Vec3.ZERO;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 head = Vec3.ZERO;
    private double height = 30, width = 15;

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

    private boolean red() {
        return kind == TremorBeats.Kind.ULTRA;
    }

    private int fx() {
        return red() ? EMBER : RAD;
    }

    private int fxHot() {
        return red() ? EMBER_HOT : HOT;
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = c.right;
        if (c.subject() instanceof TremorzillaEntity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(10, e.getBbHeight());
            width = Math.max(5, e.getBbWidth());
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

    /** How far out of the ground it has climbed, 0 to 1 (the renderer sinks the model by the rest). */
    float rise(float time) {
        return kind == TremorBeats.Kind.WAKE ? ramp(time, w.breach, w.risen) : 1F;
    }

    /** Where the level breath comes down: far out ahead of it, on the ground. */
    private Vec3 blastAt() {
        return pt(7.5 * height, -0.6 * height, 0);
    }

    private Vec3 chest() {
        return base.add(0, height * 0.55, 0).add(front.scale(width * 0.3));
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        return kind == TremorBeats.Kind.WAKE ? wakeShot(t) : ultraShot(t);
    }

    private Shot wakeShot(int t) {
        double h = height;
        if (t < w.fissure) {
            // flat on the ground, far out: a still place, and the ground starting to jump
            double k = ramp(t, 0, w.fissure);
            return new Shot(pt(2.4 * h - 0.3 * h * k, 0.3 * h, 0.7).add(jitter(t, 0.08 + 0.25 * k)), base.add(0, 0.1 * h, 0), 58, t <= 0).asFree();
        }
        if (t < w.breach) {
            // high over the spot, looking down as the cracks run out of it
            double k = ramp(t, w.fissure, w.breach);
            return new Shot(orbit(30 + 40 * k, 0.9 * h, 1.4 * h - 0.3 * h * k).add(jitter(t, 0.3 * k)), base, 62, t == w.fissure).asFree();
        }
        if (t < w.breach + 40) {
            // at the edge of the hole: the spines breaking out, right over the lens
            double k = ramp(t, w.breach, w.breach + 40);
            float up = rise(t);
            return new Shot(pt(0.75 * h, 0.35 * h, 1.2).add(jitter(t, 0.9 - 0.4 * k)), base.add(0, h * Math.max(0.15, up), 0), 80, (float) (-6 * (1 - k)), t == w.breach).asFree();
        }
        if (t < w.risen) {
            // the wide hero shot from the ground: the whole of it climbing out of the earth
            double k = ramp(t, w.breach + 40, w.risen);
            return new Shot(pt(2.3 * h - 0.3 * h * k, -0.45 * h, 1.6).add(jitter(t, 0.5 * (1 - k))), base.add(0, h * (0.35 + 0.25 * rise(t)), 0), 68, t == w.breach + 40).asFree();
        }
        if (t < w.roar) {
            // risen: a foot comes down by the lens, and up the whole height of it
            return new Shot(pt(0.55 * h, 0.3 * h, 1.0).add(jitter(t, 0.5)), head, 84, -4F, t == w.risen).asFree();
        }
        int ro = t - w.roar;
        if (ro < 26) {
            // the face as the jaw opens, pushed in hard
            double k = ramp(ro, 0, 26);
            return new Shot(head.add(front.scale(0.5 * h - 0.2 * h * k)).add(side.scale(0.12 * h)).add(0, -0.06 * h, 0).add(jitter(t, 0.2)), head, 54 - 14 * (float) k, (float) (-4 * (1 - k)), ro == 0).asFree();
        }
        if (t < w.charge) {
            // backing away low along the ground as the roar goes on, the dust blowing past
            double k = ramp(t, w.roar + 26, w.charge);
            return new Shot(pt(1.0 * h + 0.6 * h * k, 0.5 * h - 0.2 * h * k, 0.8).add(jitter(t, 0.3)), base.add(0, 0.65 * h, 0), 74, (float) (3 * Math.sin(t * 0.1)), ro == 26).asFree();
        }
        if (t < w.beam) {
            // along its back from the tail to the head, keeping pace with the light running up the spines
            double k = ramp(t, w.charge, w.beam);
            Vec3 spine = base.add(front.scale(width * (-0.9 + 1.3 * k))).add(0, height * (0.45 + 0.4 * k), 0);
            return new Shot(orbit(165 - 55 * k, 0.75 * h, 0.55 * h + 0.3 * h * k), spine, 60, t == w.charge).asFree();
        }
        Vec3 blast = blastAt();
        if (t < w.blast) {
            // side-on: the breath leaving the jaw, level, across the land
            double k = ramp(t, w.beam, w.blast);
            return new Shot(pt(0.9 * h, 1.4 * h, 0.55 * h).add(jitter(t, 0.6 * (1 - k))), head.add(blast.subtract(head).scale(0.18 + 0.1 * k)), 72, t == w.beam).asFree();
        }
        if (t < w.beamEnd + 20) {
            // over its shoulder and down the length of it: the horizon going up
            double k = ramp(t, w.blast, w.beamEnd + 20);
            return new Shot(pt(-0.55 * h, 0.4 * h, 1.05 * h).add(jitter(t, 0.15 + 0.6 * (1 - ramp(t, w.blast, w.blast + 20)))), blast.add(0, h * (0.4 + 1.2 * k), 0), 58, t == w.blast).asFree();
        }
        // far and low: it standing, the cloud standing over the horizon past it
        double k = ramp(t, w.beamEnd + 20, w.end);
        return new Shot(pt(1.6 * h + 0.5 * h * k, -1.4 * h, 0.25 * h), base.add(front.scale(1.5 * h)).add(0, 0.6 * h, 0), 70, t == w.beamEnd + 20).asFree();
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
        if (t < a.beam) {
            double k = ramp(t, a.roar + 36, a.beam);
            return new Shot(orbit(25 - 40 * k, 1.2 * h + 0.3 * h * k, 0.3 * h + 0.1 * h * k), base.add(0, 0.55 * h, 0), 60, t == a.roar + 36).asFree();
        }
        if (t < a.beamEnd) return beamShots(t, a.beam, a.beamEnd);
        double k = ramp(t, a.beamEnd, a.end);
        return new Shot(orbit(-15 - 30 * k, 1.5 * h + 0.2 * h * k, 0.4 * h + 0.15 * h * k), base.add(0, 0.55 * h, 0), 60, t == a.beamEnd).asFree();
    }

    /** Ash coming down and rising off it, smoke, and the odd ember: the look of something cooling. */
    private void cinders(RandomSource rnd, int n, double spread, double up, boolean rising) {
        for (int i = 0; i < n; i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * up, (rnd.nextDouble() - 0.5) * spread);
            Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.05, rising ? 0.05 + rnd.nextDouble() * 0.1 : -0.06 - rnd.nextDouble() * 0.08, (rnd.nextDouble() - 0.5) * 0.05);
            boolean smoke = rnd.nextInt(3) != 0;
            Ember.drift(at, v, smoke ? "minecraft:big_smoke_" + rnd.nextInt(12) : "minecraft:flame", 50 + rnd.nextInt(40), smoke ? 0.8F + rnd.nextFloat() * 1.2F : 0.3F, smoke ? 0x3A2A55 : CINDER, smoke ? 0.55F : 0.9F);
        }
    }

    /** Rock and scales torn off it: dark chunks thrown out and coming down. */
    private void debris(RandomSource rnd, Vec3 at, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, s = (0.4 + 0.6 * rnd.nextDouble()) * speed;
            Vec3 v = new Vec3(Math.cos(ang) * s, 0.15 + rnd.nextDouble() * 0.5 - 0.35 * rnd.nextDouble(), Math.sin(ang) * s);
            Ember.drift(at, v, "minecraft:generic_" + rnd.nextInt(8), 26 + rnd.nextInt(22), 0.45F + rnd.nextFloat() * 0.6F, rnd.nextBoolean() ? 0x2C2040 : 0x5A4580, 1F);
        }
    }

    private void ashCues(int t, RandomSource rnd) {
        float charge = ramp(t, a.charge, a.turn);
        float crack = ramp(t, a.crack, a.turn);
        CineFx.tint(0x2A1048, 0.08F + 0.16F * charge);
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
        beamCues(t, a.beam, a.beamEnd, rnd, false);
    }

    private Shot ultraShot(int t) {
        double h = height;
        if (t < u.veins) {
            // high and far: hurt, bowed, alone in the steam
            double k = ramp(t, 0, u.veins);
            return new Shot(orbit(-35 + 15 * k, 1.8 * h, 1.1 * h), base.add(0, 0.4 * h, 0), 60, t <= 0).asFree();
        }
        if (t < u.core) {
            // close on the hide as it cracks: hard cuts, the cracks spreading, the camera less and less steady
            int cut = 17, n = (t - u.veins) / cut;
            double k = ramp(t, u.veins, u.core);
            Vec3 j = jitter(t, 0.1 + 0.6 * k);
            Vec3 on = switch (n % 4) {
                case 0 -> base.add(side.scale(width * 0.5)).add(0, h * 0.45, 0);
                case 1 -> base.add(front.scale(-width * 0.4)).add(0, h * 0.75, 0);
                case 2 -> base.add(side.scale(-width * 0.5)).add(front.scale(width * 0.2)).add(0, h * 0.6, 0);
                default -> head;
            };
            Vec3 from = switch (n % 4) {
                case 0 -> on.add(side.scale(0.45 * h)).add(front.scale(0.2 * h));
                case 1 -> on.add(front.scale(-0.4 * h)).add(side.scale(0.15 * h)).add(0, 0.1 * h, 0);
                case 2 -> on.add(side.scale(-0.4 * h)).add(front.scale(0.2 * h)).add(0, -0.1 * h, 0);
                default -> on.add(front.scale(0.4 * h)).add(side.scale(-0.12 * h));
            };
            float drift = (t - u.veins) % cut / (float) cut;
            return new Shot(from.add(on.subtract(from).scale(0.08 * drift)).add(j), on, 52, (float) (n % 2 == 0 ? 5 : -5), (t - u.veins) % cut == 0).asFree();
        }
        if (t < u.pulse) {
            // straight in at the chest as the light gathers in it, slower than the heartbeat
            double k = ramp(t, u.core, u.pulse);
            Vec3 ch = chest();
            return new Shot(ch.add(front.scale(1.1 * h - 0.55 * h * k)).add(side.scale(0.1 * h)).add(0, -0.2 * h, 0).add(jitter(t, 0.1 + 0.4 * k)), ch, 66 - 22 * (float) k, t == u.core).asFree();
        }
        if (t < u.pulse + 18) {
            // the pulse: thrown far out, the dome coming at the lens
            double k = ramp(t, u.pulse, u.pulse + 18);
            return new Shot(pt(3.0 * h + 0.6 * h * k, 1.0 * h, 0.5 * h).add(jitter(t, 2.0 * (1 - k) + 0.3)), base.add(0, 0.5 * h, 0), 80, (float) (8 * (1 - k)), t == u.pulse).asFree();
        }
        if (t < u.roar) {
            // the white falling away: low, the red thing standing in the ruin
            double k = ramp(t, u.pulse + 18, u.roar);
            return new Shot(pt(1.7 * h - 0.2 * h * k, 0.55 * h, 0.8).add(jitter(t, 0.4 * (1 - k))), base.add(0, 0.6 * h, 0), 76, t == u.pulse + 18).asFree();
        }
        int ro = t - u.roar;
        if (ro < 24) {
            // below the jaw, looking up into the roar
            double k = ramp(ro, 0, 24);
            return new Shot(head.add(front.scale(0.4 * h)).add(side.scale(0.1 * h)).add(0, -0.45 * h, 0), head.add(0, 0.05 * h * k, 0), 76 - 12 * (float) k, (float) (-6 * (1 - k)), ro == 0).asFree();
        }
        if (t < u.beam) {
            // side-on, the whole red length of it
            double k = ramp(t, u.roar + 24, u.beam);
            return new Shot(pt(0.1 * h, 1.3 * h + 0.2 * h * k, 0.35 * h), base.add(0, 0.5 * h, 0), 64, ro == 24).asFree();
        }
        if (t < u.beamEnd) {
            int b = t - u.beam;
            if (b < 26) {
                // looking up the breath from beside its shoulder
                double k = ramp(b, 0, 26);
                return new Shot(pt(-0.35 * h, 0.55 * h, 0.45 * h).add(jitter(t, 0.5 * (1 - k))), head.add(0, h * (0.6 + 2.4 * k), 0), 74, (float) (6 * (1 - k)), b == 0).asFree();
            }
            double k = ramp(b, 26, u.beamEnd - u.beam);
            return new Shot(pt(2.0 * h + 0.4 * h * k, 0.8 * h, 0.3 * h).add(jitter(t, 0.25)), base.add(0, h * (1.0 + 0.5 * k), 0), 74 + 4 * (float) k, b == 26).asFree();
        }
        double k = ramp(t, u.beamEnd, u.end);
        return new Shot(orbit(-20 + 50 * k, 1.15 * h + 0.2 * h * k, 0.2 * h + 0.15 * h * k), base.add(0, 0.55 * h, 0), 60, t == u.beamEnd).asFree();
    }

    // ------------------------------------------------------------------ cues

    private static String snd(String id) {
        return "alexscaves:tremorzilla_" + id;
    }

    private void motes(RandomSource rnd, Vec3 at, int n, double spread, double up, int rgb) {
        for (int i = 0; i < n; i++) {
            Vec3 p = at.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * up, (rnd.nextDouble() - 0.5) * spread);
            Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.04, 0.04 + rnd.nextDouble() * 0.08, (rnd.nextDouble() - 0.5) * 0.04),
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

    private void title(String key, int col, int edge, int in, int hold, int out) {
        CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor." + key), Component.translatable("cine.groidcinematics.tremor." + key + ".sub"),
                col, edge, in, hold, out, 2.6F));
        CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.3F);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        morph(t);
        CineFx.vignette(0.6F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        if (kind == TremorBeats.Kind.WAKE) wakeCues(t, rnd);
        else ultraCues(t, rnd);
    }

    private void wakeCues(int t, RandomSource rnd) {
        float quake = ramp(t, 0, w.breach) * (1F - ramp(t, w.risen, w.risen + 30));
        CineFx.tint(0x2A6A10, 0.06F + 0.1F * ramp(t, w.fissure, w.breach));
        if (t == 0) CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
        // the ground jumping, harder and closer together
        if (t < w.risen && t % Math.max(4, 18 - t / 8) == 0) {
            CineFx.shake(base, 200, 0.15F + 0.9F * quake, 10);
            CineSound.at(snd("stomp"), base, 10F, 0.5F + rnd.nextFloat() * 0.1F);
        }
        if (t < w.breach && t % 22 == 6) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.45F);
        if (t == w.fissure) {
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.4F);
            CineSound.at("minecraft:block.deepslate.break", base, 10F, 0.5F);
        }
        if (t > w.fissure && t < w.breach && t % 6 == 0) CineSound.at("minecraft:block.stone.break", base, 8F, 0.4F + rnd.nextFloat() * 0.3F);
        if (t > w.fissure && t < w.risen && t % 2 == 0) motes(rnd, base, 2 + (int) (6 * quake), 1.6 * width, 0.4 * height, RAD);
        if (t == w.breach) {
            CineFx.flash(CORE, 0.7F, 0.05F);
            CineFx.shake(base, 220, 1.8F, 60);
            CineFx.blur(6F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
            CineSound.at(snd("stomp_attack"), base, 16F, 0.5F);
            CineSound.at(snd("roar"), base, 10F, 0.4F);
            burst(rnd, base.add(0, 1, 0), 160, 1.6, RAD);
        }
        if (t > w.breach && t < w.risen && t % 10 == 0) CineSound.at("minecraft:block.gravel.break", base, 12F, 0.3F);
        if (t == w.risen) {
            CineSound.at(snd("stomp_attack"), base, 16F, 0.6F);
            CineFx.shake(base, 200, 1.2F, 20);
        }
        if (t == w.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.8F);
            CineFx.shake(base, 200, 1.4F, 60);
            CineFx.blur(5F);
        }
        if (t > w.roar && t < w.roar + 50 && t % 2 == 0) {
            CineFx.shake(base, 200, 0.3F, 6);
            motes(rnd, base, 8, 1.4 * height, height, RAD);
        }
        if (t == w.charge) CineSound.at(snd("charge_normal"), head, 14F, 0.8F);
        if (t == w.beam - 8) CineSound.at(snd("charge_complete"), head, 14F, 0.8F);
        if (t > w.charge && t < w.beam && t % 2 == 0) motes(rnd, base, 5, width, height, RAD);
        if (t == w.beam) {
            CineSound.at(snd("beam_start"), head, 16F, 0.8F);
            CineFx.flash(HOT, 0.5F, 0.06F);
            CineFx.shake(base, 200, 1.2F, 40);
            burst(rnd, head, 60, 1.2, RAD);
        }
        if (t > w.beam && t < w.beamEnd && (t - w.beam) % 16 == 1) CineSound.at(snd("beam_loop"), head, 14F, 0.85F);
        if (t > w.beam && t < w.beamEnd && t % 2 == 0) CineFx.shake(base, 200, 0.3F, 6);
        if (t == w.blast) {
            // the horizon goes up
            CineFx.flash(CORE, 0.9F, 0.025F);
            CineFx.blur(8F);
            CineSound.flat("alexscaves:nuclear_explosion", 1F, 0.8F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
        }
        if (t == w.blast + 30) {
            CineFx.shake(base, 400, 1.6F, 60);
            CineSound.flat("alexscaves:nuclear_explosion_rumble", 1F, 0.8F);
        }
        if (t == w.beamEnd) CineSound.at(snd("beam_end"), head, 12F, 0.8F);
        if (t == w.title) title("wake", TITLE, TITLE_EDGE, 20, 80, 36);
    }

    private void ultraCues(int t, RandomSource rnd) {
        float charge = ramp(t, u.veins, u.pulse);
        float after = ramp(t, u.pulse, u.pulse + 40);
        CineFx.tint(0x7A1A08, 0.06F + 0.14F * charge);
        if (t == 0) {
            CineSound.at(snd("hurt"), head, 14F, 0.5F);
            CineFx.shake(base, 160, 0.6F, 20);
        }
        if (t < u.pulse && t % 6 == 0) CineSound.at("minecraft:block.fire.extinguish", base.add(0, height * 0.6, 0), 8F, 0.5F + rnd.nextFloat() * 0.2F);
        if (t < u.pulse && t % Math.max(6, 18 - (int) (12 * charge)) == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.7F + 0.4F * charge, 0.5F + 0.5F * charge);
            CineFx.shake(base, 140, 0.08F + 0.45F * charge, 8);
        }
        if (t == u.veins) CineSound.at(snd("charge_normal"), head, 14F, 0.6F);
        if (t >= u.veins && t < u.core && (t - u.veins) % 17 == 0) {
            CineSound.at("minecraft:block.basalt.break", head, 10F, 0.5F);
            CineFx.flash(EMBER, 0.15F + 0.2F * charge, 0.1F);
        }
        if (t > u.veins && t < u.pulse && t % 2 == 0) motes(rnd, base, 3 + (int) (8 * charge), width * 1.2, height, EMBER);
        if (t >= u.core && t < u.pulse && t % 10 == 0) CineSound.flat("minecraft:block.beacon.power_select", 0.8F, 0.5F + 1.2F * ramp(t, u.core, u.pulse));
        if (t == u.pulse - 14) CineSound.flat("alexscaves:nuclear_siren", 0.8F, 0.9F);
        if (t == u.pulse - 6) CineSound.at(snd("charge_complete"), head, 16F, 0.6F);
        if (t == u.pulse) {
            CineFx.flash(0xFFFFFF, 1F, 0.06F);
            CineFx.shake(base, 300, 2.4F, 80);
            CineFx.blur(10F);
            CineSound.flat("alexscaves:large_nuclear_explosion", 1F, 0.9F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.25F);
            burst(rnd, base.add(0, height * 0.5, 0), 300, 2.6, EMBER);
        }
        if (t == u.pulse + 20) CineSound.flat("alexscaves:nuclear_explosion_ringing", 0.8F, 1F);
        if (t > u.pulse && t < u.roar && t % 2 == 0) motes(rnd, base, (int) (10 * (1 - after) + 3), 2.4 * height, height, EMBER);
        if (t == u.roar) {
            CineSound.at(snd("roar"), head, 16F, 0.6F);
            CineFx.shake(base, 220, 1.5F, 60);
        }
        if (t > u.roar && t < u.roar + TremorBeats.ROAR && t % 2 == 0) {
            CineFx.shake(base, 200, 0.35F, 6);
            motes(rnd, base, 6, 1.4 * height, height, EMBER);
        }
        if (t == u.beam) {
            CineSound.at(snd("beam_start"), head, 16F, 0.7F);
            CineFx.flash(EMBER_HOT, 0.6F, 0.05F);
            CineFx.shake(base, 200, 1.4F, 60);
            CineFx.blur(6F);
            burst(rnd, head, 90, 1.2, EMBER);
        }
        if (t > u.beam && t < u.beamEnd) {
            if ((t - u.beam) % 16 == 1) CineSound.at(snd("beam_loop"), head, 12F, 0.75F);
            if (t % 2 == 0) CineFx.shake(base, 200, 0.35F, 6);
            if (t % 3 == 0) burst(rnd, head.add(0, height * 3.2, 0), 6, 2.5, EMBER);
        }
        if (t == u.beam + 12) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.5F);
        if (t == u.beamEnd) CineSound.at(snd("beam_end"), head, 12F, 0.8F);
        if (t == u.title) title("ultra", TITLE_RED, TITLE_RED_EDGE, 16, 70, 30);
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        if (kind == TremorBeats.Kind.WAKE) {
            float crack = ramp(time, w.fissure, w.breach) * (1F - 0.8F * ramp(time, w.risen, w.end));
            cracks(pose, buffers, cam, time, crack);
            shock(pose, buffers, cam, base, time - w.breach, 3.0F, RAD);
            shock(pose, buffers, cam, base, time - w.roar, 2.4F, HOT);
            levelBeam(pose, buffers, cam, time);
            horizon(pose, buffers, cam, time);
        } else {
            veins(pose, buffers, cam, time);
            dome(pose, buffers, cam, time);
            shock(pose, buffers, cam, base, time - u.pulse, 5.0F, EMBER_HOT);
            shock(pose, buffers, cam, base, time - u.roar, 2.6F, EMBER);
            skyBeam(pose, buffers, cam, time, u.beam, u.beamEnd);
        }
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float rad, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, rad, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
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

    /** The ground splitting: jagged green cracks running out from where it will come up, lit from under, and the hole glowing. */
    private void cracks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float k) {
        if (k <= 0.01F) return;
        float pulse = 0.75F + 0.25F * Mth.sin(time * 0.6F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < CRACKS; i++) {
            RandomSource rs = RandomSource.create(i * 7919L + 3);
            double a = Math.PI * 2 * i / CRACKS + rs.nextDouble() * 0.5;
            double len = width * (1.4 + rs.nextDouble() * 1.4) * Math.min(1, k * 1.3);
            int segs = 10;
            Vec3 prev = base.add(0, 0.08, 0);
            for (int s = 1; s <= segs; s++) {
                double f = (double) s / segs;
                double wob = (rs.nextDouble() - 0.5) * 0.6;
                Vec3 next = base.add(Math.cos(a + wob * 0.4) * len * f, 0.08, Math.sin(a + wob * 0.4) * len * f);
                double wd = width * 0.08 * (1.2 - f);
                column(vc, pose, cam, prev, next, wd * 3, argb(0.25F * k * pulse, RAD), argb(0.1F * k, RAD));
                column(vc, pose, cam, prev, next, wd, argb(0.95F * k, HOT), argb(0.6F * k, RAD));
                prev = next;
            }
        }
        Vec3 at = base.add(0, 0.12, 0);
        Draw.ring(vc, pose, cam, at, 0, width * 0.7, 32, argb(0.7F * k * pulse, HOT), argb(0.3F * k, RAD));
        Draw.ring(vc, pose, cam, at, width * 0.7, width * 2.2, 32, argb(0.3F * k, RAD), argb(0F, RAD));
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, 1, 0), (float) width * 2F * k, 0F, argb(0.45F * k * pulse, RAD));
    }

    /** Its breath thrown level from the jaw across the land, dipping to the ground far out ahead. */
    private void levelBeam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float on = ramp(time, w.beam, w.beam + 5) * (1F - ramp(time, w.beamEnd - 10, w.beamEnd));
        if (on <= 0.01F) return;
        // it reaches out over the first few ticks, then holds
        float reach = ramp(time, w.beam, w.blast);
        Vec3 end = head.add(blastAt().subtract(head).scale(Math.max(0.02, reach)));
        double r = width * 0.12 * (1F + 0.08F * Mth.sin(time * 2.1F));
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        column(vc, pose, cam, head, end, r * 4.0, argb(0.25F * on, RAD), argb(0.15F * on, RAD));
        column(vc, pose, cam, head, end, r * 2.0, argb(0.75F * on, RAD), argb(0.5F * on, RAD));
        column(vc, pose, cam, head, end, r * 0.8, argb(0.95F * on, CORE), argb(0.85F * on, CORE));
        buffers.endBatch(CineRenderTypes.glow());
        float pulse = 0.85F + 0.15F * Mth.sin(time * 1.3F);
        flare(pose, buffers, cam, GLOW, head, (float) (width * 0.9), 0F, argb(0.7F * on * pulse, RAD));
        flare(pose, buffers, cam, FLARE, head, (float) (width * 0.45), time * 0.08F, argb(0.9F * on, CORE));
        flare(pose, buffers, cam, GLOW, end, (float) (width * 1.2), 0F, argb(0.8F * on, HOT));
    }

    /** Where the breath came down: a white flash, a ring racing out over the land, and the cloud climbing over the horizon. */
    private void horizon(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float age = time - w.blast;
        if (age < 0) return;
        Vec3 at = blastAt();
        double h = height;
        float flash = 1F - Mth.clamp(age / 24F, 0F, 1F);
        flare(pose, buffers, cam, GLOW, at.add(0, h * 0.3, 0), (float) (h * 9.0), 0F, argb(0.9F * flash, CORE));
        float k = ramp(age, 0, 70) * (1F - ramp(time, w.end - 20, w.end));
        if (k <= 0.01F) return;
        double stem = h * (0.6 + 3.4 * ramp(age, 0, 80));
        Vec3 cap = at.add(0, stem, 0);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        column(vc, pose, cam, at, cap, h * 1.2, argb(0.6F * k, HOT), argb(0.4F * k, RAD));
        column(vc, pose, cam, at, cap, h * 0.5, argb(0.9F * k, CORE), argb(0.5F * k, HOT));
        buffers.endBatch(CineRenderTypes.glow());
        // the mushroom: a glowing cap, and a dark cloud round it
        flare(pose, buffers, cam, GLOW, cap, (float) (h * (2.0 + 3.0 * k)), 0F, argb(0.8F * k, HOT));
        flare(pose, buffers, cam, FLARE, cap, (float) (h * 2.6 * k), time * 0.01F, argb(0.6F * k, CORE));
        flare(pose, buffers, cam, GLOW, at.add(0, h * 0.4, 0), (float) (h * 5.0 * k), 0F, argb(0.5F * k, DUST));
        shock(pose, buffers, cam, at, age, 14.0F, HOT);
        shock(pose, buffers, cam, at, age - 6, 10.0F, RAD);
    }

    /** Red cracks spreading over its hide: hot points on the body, more and brighter as the core takes hold, flickering. */
    private void veins(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, u.veins, u.pulse) * (1F - 0.85F * ramp(time, u.pulse, u.pulse + 30));
        if (k > 0.01F) {
            int n = (int) (60 * k);
            for (int i = 0; i < n; i++) {
                RandomSource rs = RandomSource.create(i * 104729L);
                Vec3 p = base.add(front.scale((rs.nextDouble() - 0.4) * width * 0.8)).add(side.scale((rs.nextDouble() - 0.5) * width * 0.45))
                        .add(0, height * (0.25 + 0.65 * rs.nextDouble()), 0);
                float flick = 0.6F + 0.4F * Mth.sin(time * (0.4F + rs.nextFloat()) + i);
                flare(pose, buffers, cam, GLOW, p, (float) (width * (0.22 + 0.2 * rs.nextDouble())), 0F, argb(0.95F * flick, i % 3 == 0 ? EMBER_HOT : EMBER));
            }
        }
        // the light gathering in its chest
        float core = ramp(time, u.core, u.pulse) * (1F - ramp(time, u.pulse, u.pulse + 4));
        float beat = 0.7F + 0.3F * Mth.sin(time * (0.4F + 1.6F * core));
        flare(pose, buffers, cam, GLOW, chest(), (float) height * (0.2F + 0.8F * core), 0F, argb(0.7F * core * beat, EMBER));
        flare(pose, buffers, cam, FLARE, chest(), (float) height * 0.5F * core, time * 0.05F, argb(0.8F * core, CORE));
    }

    /** The nuclear pulse: a dome of red light swelling out over the ground from it, rings stacked into a half sphere. */
    private void dome(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float age = time - u.pulse;
        if (age < 0 || age > 50) return;
        double rad = width * 0.5 + age * height * 0.14;
        float a = 1F - age / 50F;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        int bands = 9;
        for (int i = 0; i < bands; i++) {
            double lat = Math.PI / 2 * i / bands, lat2 = Math.PI / 2 * (i + 1) / bands;
            double r1 = rad * Math.cos(lat), r2 = rad * Math.cos(lat2);
            Vec3 at = base.add(0, rad * Math.sin(lat), 0);
            // a band of the dome's skin: brightest at its rim, fading up
            float k = a * (1F - 0.6F * i / bands);
            Draw.ring(vc, pose, cam, at, r2, r1, 48, argb(0.15F * k, EMBER), argb(0.5F * k, EMBER_HOT));
        }
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, height * 0.5, 0), (float) (rad * 1.4), 0F, argb(0.6F * Mth.clamp(1F - age / 8F, 0F, 1F), 0xFFFFFF));
    }

    /** Its breath straight up into the sky: a white core in a red sheath, a bloom where it leaves the jaw, the clouds catching. */
    private void skyBeam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, int beam, int beamEnd) {
        float on = ramp(time, beam, beam + 6) * (1F - ramp(time, beamEnd - 10, beamEnd));
        if (on <= 0.01F) return;
        float wob = 1F + 0.08F * Mth.sin(time * 2.1F);
        double r = width * 0.11 * wob;
        Vec3 top = head.add(0, height * 3.6, 0);
        int col = fx();
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        column(vc, pose, cam, head, top, r * 4.0, argb(0.25F * on, col), argb(0.05F * on, col));
        column(vc, pose, cam, head, top, r * 2.0, argb(0.7F * on, col), argb(0.35F * on, col));
        column(vc, pose, cam, head, top, r * 0.8, argb(0.95F * on, CORE), argb(0.8F * on, CORE));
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

    /** A ring racing across the ground from {@code at}, {@code k} ticks old. */
    private void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float k, float speed, int rgb) {
        if (k < 0 || k >= 44) return;
        double rad = 1 + k * speed * 1.4;
        float a = 1F - k / 44F;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 p = at.add(0, 0.15, 0);
        Draw.ring(vc, pose, cam, p, rad * 0.9, rad, 40, argb(0F, rgb), argb(0.8F * a, rgb));
        Draw.ring(vc, pose, cam, p, rad, rad * 1.1 + 0.4, 40, argb(0.8F * a, rgb), argb(0F, rgb));
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        if (kind == TremorBeats.Kind.WAKE) {
            // dust thrown up as it climbs, thinning once it stands
            float k = 0.12F + 0.35F * ramp(time, w.fissure, w.breach + 20) * (1F - 0.6F * ramp(time, w.risen, w.end));
            return new Fog(k, 220, 0.32F, 0.3F, 0.2F);
        }
        float k = 0.25F + 0.2F * ramp(time, u.veins, u.pulse) * (1F - 0.5F * ramp(time, u.pulse + 30, u.end));
        return new Fog(k, 220, 0.3F, 0.08F, 0.04F);
    }

    @Override
    public void end(SceneCtx c) {
        if (subjectId >= 0) TremorMorph.clear(subjectId);
        CineFx.vignette(0);
    }
}
