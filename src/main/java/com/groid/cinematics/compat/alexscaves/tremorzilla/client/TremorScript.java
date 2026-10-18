package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The camera and the cues for the Tremorzilla's scenes ({@link TremorBeats}). Nothing here is drawn into the world: what is seen is
 * Alex's Caves' own Tremorzilla doing what the server makes it do (its walk, roars, spines and real beam) and our death pose on its
 * model ({@link TremorActing}). The camera is what makes it huge: low, long-lensed, slow, the ground jumping under each step.
 */
public final class TremorScript implements CineScript {
    private static final int TITLE = 0x7CFF4A, TITLE_EDGE = 0x1E8A12, TITLE_RED = 0xFF5A2A, TITLE_RED_EDGE = 0x7A1408;

    private final TremorBeats.Kind kind;
    private final TremorBeats.Wake w = new TremorBeats.Wake();
    private final TremorBeats.Sea s = new TremorBeats.Sea();
    private final TremorBeats.Ultra u = new TremorBeats.Ultra();
    private final TremorBeats.Death d = new TremorBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private double height = 38, width = 16;
    private int lastStep = Integer.MIN_VALUE;
    /** Shots that stay put in the world while it moves past them: where they were set up. */
    private Vec3 pinned = null;
    private int pinnedAt = -1;

    public TremorScript(TremorBeats.Kind kind) {
        this.kind = kind;
    }

    public TremorBeats.Kind kind() {
        return kind;
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private void track(SceneCtx c, float partial) {
        front = c.front;
        side = c.right;
        if (c.subject() instanceof TremorzillaEntity e && !e.isRemoved()) {
            ent = e;
            base = e.getPosition(partial);
            // its standing size (it is smaller while it swims)
            height = e.getType().getHeight() * TremorBoss.scale();
            width = e.getType().getWidth() * TremorBoss.scale();
        } else if (base == Vec3.ZERO) {
            base = c.anchor;
        }
    }

    /** {@code base + front*f + right*r + up*u} (its right: {@code side}). */
    private Vec3 pt(double f, double r, double up) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, up, 0);
    }

    /** A point off its facing by {@code deg} degrees (positive to its right), {@code dist} out, {@code up} high. */
    private Vec3 off(double deg, double dist, double up) {
        double a = Math.toRadians(deg);
        return base.add(front.scale(Math.cos(a) * dist)).add(side.scale(Math.sin(a) * dist)).add(0, up, 0);
    }

    private @Nullable TremorzillaEntity ent;

    /** Its head: the jaw where the renderer last drew it (its roars and breath included), else where it is at rest. */
    private Vec3 head() {
        Vec3 jaw = ent == null ? null : TremorActing.mouth(ent);
        return jaw != null ? base.add(jaw) : pt(width * 0.35, 0, height * 0.86);
    }

    /** The classic low shot up at it roaring: three-quarters in front, from chest height, the head against the sky. */
    private Shot roarShot(int t, int t0, float time, double sideways) {
        double h = height, k = ramp(time, t0, t0 + 30);
        Vec3 hd = head();
        Vec3 eye = pt(0.95 * h - 0.1 * h * k, sideways * h, 0.3 * h);
        return new Shot(eye, hd.add(0, -0.06 * h, 0), 58 - 6 * (float) k, (float) (-4 * (1 - k)), t == t0).asFree();
    }

    private Vec3 chest() {
        return pt(width * 0.3, 0, height * 0.55);
    }

    /** A camera's hand: small, slow drift, so a held shot breathes. */
    private static Vec3 hand(float time, double amt) {
        return new Vec3(Math.sin(time * 0.07) * amt, Math.sin(time * 0.05 + 1.3) * amt * 0.6, Math.cos(time * 0.06 + 0.4) * amt);
    }

    /** A spot fixed in the world for the shot that starts at {@code t0}: set from where it is then. */
    private Vec3 pin(int t0, Vec3 at) {
        if (pinnedAt != t0 || pinned == null) {
            pinnedAt = t0;
            pinned = at;
        }
        return pinned;
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        float partial = c.mc().getFrameTime();
        track(c, partial);
        float time = c.time(partial);
        int t = c.t();
        return switch (kind) {
            case WAKE -> wakeShot(t, time);
            case SEA -> seaShot(t, time, c);
            case ULTRA -> ultraShot(t, time);
            case DEATH -> deathShot(t, time);
        };
    }

    private Shot wakeShot(int t, float time) {
        double h = height, wd = width;
        if (t < w.foot) {
            // on the ground in its path: the earth jumping, nothing seen yet but the haze it walks out of
            Vec3 eye = pin(0, pt(1.6 * h, 0.15 * h, 0.8));
            return new Shot(eye.add(hand(time, 0.05)), eye.add(front.scale(-30)).add(0, 2.5, 0), 50, t <= 0).asFree();
        }
        if (t < w.walk) {
            // the foot comes down by the lens: low beside where it walks, looking up its leg
            Vec3 eye = pin(w.foot, pt(0.55 * h, 0.42 * wd + 4, 1.2));
            double k = ramp(time, w.foot, w.walk);
            return new Shot(eye.add(hand(time, 0.04)), base.add(front.scale(wd * 0.2)).add(0, h * (0.12 + 0.3 * k), 0), 82, (float) (-3 * (1 - k)), t == w.foot).asFree();
        }
        if (t < w.stop) {
            // the hero shot: from low on the ground ahead and to its left, tilting up the whole height of it as it walks on
            Vec3 eye = pin(w.walk, pt(0.95 * h, -0.32 * h, 1.0));
            double k = ramp(time, w.walk, w.stop);
            return new Shot(eye.add(hand(time, 0.08)), base.add(0, h * (0.3 + 0.55 * k), 0), 84, t == w.walk).asFree();
        }
        if (t < w.roar) {
            // it stops and looks down at what is in front of it: its face, three-quarters, a little below its eye, pushing in
            double k = ramp(time, w.stop, w.roar);
            Vec3 hd = head();
            return new Shot(hd.add(front.scale(1.0 * h - 0.15 * h * k)).add(side.scale(0.4 * h)).add(0, -0.2 * h, 0), hd.add(front.scale(-0.05 * h)).add(0, -0.08 * h, 0), 50, t == w.stop).asFree();
        }
        if (t < w.roar + 30) return roarShot(t, w.roar, time, -0.35);
        if (t < w.charge) {
            // the roar rolling out: side-on, low, the whole of it against the sky
            double k = ramp(time, w.roar + 26, w.charge);
            return new Shot(pt(0.25 * h, 1.45 * h + 0.15 * h * k, 2.0), base.add(0, 0.55 * h, 0), 62, t == w.roar + 26).asFree();
        }
        if (t < w.prepare) {
            // along its back from the tail to the head, as the spines light
            double k = ramp(time, w.charge, w.prepare);
            Vec3 spine = base.add(front.scale(wd * (-1.1 + 1.5 * k))).add(0, h * (0.45 + 0.38 * k), 0);
            return new Shot(off(150 - 55 * k, 0.8 * h, 0.55 * h + 0.3 * h * k), spine, 58, t == w.charge).asFree();
        }
        Vec3 aim = off(-48, 80, 0);
        if (t < w.sweep) {
            // over its right shoulder: the head draws back and the breath goes out across the land
            double k = ramp(time, w.prepare, w.sweep);
            return new Shot(pt(-0.45 * h, 0.42 * h, 1.05 * h), head().add(aim.subtract(head()).scale(0.15 + 0.3 * k)), 64, t == w.prepare).asFree();
        }
        if (t < w.beamEnd) {
            // far off its left side, low: the beam sweeping the land and the land going up where it touches
            double k = ramp(time, w.sweep, w.beamEnd);
            return new Shot(off(-115, 1.9 * h + 0.2 * h * k, 0.18 * h), off(-55, 0.9 * h, 0.35 * h), 66, t == w.sweep).asFree();
        }
        // it stands in what it did: low and wide, pushing in slowly
        double k = ramp(time, w.beamEnd, w.end);
        return new Shot(off(25, 1.7 * h - 0.25 * h * k, 1.6), base.add(0, 0.58 * h, 0), 66, t == w.beamEnd).asFree();
    }

    private Shot seaShot(int t, float time, SceneCtx c) {
        double h = height, wd = width, sea = c.anchor.y;
        // the camera on the water rides the swell
        double bob = Math.sin(time * 0.09) * 0.25;
        if (t < s.spines) {
            // the still sea, from just over the water, looking out where it will come from
            Vec3 eye = pin(0, new Vec3(c.anchor.x, sea + 1.4, c.anchor.z).add(front.scale(1.1 * h)));
            return new Shot(eye.add(0, bob, 0), eye.add(front.scale(-60)).add(0, 1.5, 0), 48, t <= 0).asFree();
        }
        if (t < s.cut + 50) {
            // the spines break the surface and cut straight at the lens: a long lens on the water
            Vec3 eye = pin(s.spines, new Vec3(c.anchor.x, sea + 1.0, c.anchor.z).add(front.scale(1.1 * h)).add(side.scale(0.08 * h)));
            return new Shot(eye.add(0, bob, 0), new Vec3(base.x, sea + 2.5, base.z), 34, t == s.spines).asFree();
        }
        if (t < s.rise) {
            // alongside, keeping pace: the spines and the spray going by at the water line
            double k = ramp(time, s.cut + 50, s.rise);
            return new Shot(new Vec3(base.x, sea + 1.6 + bob, base.z).add(side.scale(-0.75 * h)).add(front.scale((0.15 + 0.35 * k) * h)), new Vec3(base.x, sea + 3, base.z).add(front.scale(wd * 0.4)),
                    60, t == s.cut + 50).asFree();
        }
        if (t < s.roar) {
            // it stands up out of the sea: from the water in front of it, looking up as it climbs, the sea pouring off
            Vec3 eye = pin(s.rise, new Vec3(base.x, sea + 1.2, base.z).add(front.scale(0.85 * h)).add(side.scale(0.3 * h)));
            double k = ramp(time, s.rise, s.risen);
            return new Shot(eye.add(0, bob, 0), base.add(0, h * (0.25 + 0.6 * k), 0), 74, (float) (2 * Math.sin(time * 0.05)), t == s.rise).asFree();
        }
        if (t < s.roar + 30) {
            Shot r = roarShot(t, s.roar, time, 0.35);
            // from the water: never below the swell
            return new Shot(new Vec3(r.eye().x, Math.max(r.eye().y, sea + 1.4 + bob), r.eye().z), r.lookAt(), r.fov(), r.roll(), r.cut()).asFree();
        }
        if (t < s.charge) {
            // waist deep in the sea, the roar going out over it: wide from the water
            double k = ramp(time, s.roar + 26, s.charge);
            return new Shot(new Vec3(base.x, sea + 1.6 + bob, base.z).add(front.scale(1.5 * h - 0.2 * h * k)).add(side.scale(-0.7 * h)), base.add(0, 0.62 * h, 0), 64, t == s.roar + 26).asFree();
        }
        if (t < s.prepare) {
            double k = ramp(time, s.charge, s.prepare);
            Vec3 spine = base.add(front.scale(wd * (-1.1 + 1.5 * k))).add(0, h * (0.45 + 0.38 * k), 0);
            return new Shot(off(150 - 55 * k, 0.8 * h, 0.55 * h + 0.3 * h * k), spine, 58, t == s.charge).asFree();
        }
        Vec3 aim = new Vec3(off(-38, 100, 0).x, sea + 1.5, off(-38, 100, 0).z);
        if (t < s.beam + 26) {
            // over its shoulder and down its breath, out across the sea
            double k = ramp(time, s.prepare, s.beam + 26);
            return new Shot(pt(-0.45 * h, 0.4 * h, 1.0 * h), head().add(aim.subtract(head()).scale(0.2 + 0.35 * k)), 62, t == s.prepare).asFree();
        }
        if (t < s.beamEnd) {
            // from far over the water to its left: the beam across the sea and the sea boiling where it reaches
            double k = ramp(time, s.beam + 26, s.beamEnd);
            Vec3 eye = off(-100, 2.0 * h + 0.2 * h * k, 0);
            return new Shot(new Vec3(eye.x, sea + 0.25 * h, eye.z), off(-45, 0.9 * h, 0.35 * h), 66, t == s.beam + 26).asFree();
        }
        double k = ramp(time, s.beamEnd, s.end);
        Vec3 eye = off(20, 1.8 * h - 0.25 * h * k, 0);
        return new Shot(new Vec3(eye.x, sea + 1.6 + bob, eye.z), base.add(0, 0.62 * h, 0), 64, t == s.beamEnd).asFree();
    }

    private Shot ultraShot(int t, float time) {
        double h = height, wd = width;
        if (t < u.veins) {
            // the blow that brings it here: thrown back, steaming, from high and far
            double k = ramp(time, 0, u.veins);
            return new Shot(off(-30 + 10 * k, 1.7 * h, 0.95 * h), base.add(0, 0.45 * h, 0), 60, t <= 0).asFree();
        }
        if (t < u.charge) {
            // close on the hide as the red comes through: two hard cuts
            int n = (t - u.veins) / 15;
            Vec3 on = n % 2 == 0 ? base.add(side.scale(wd * 0.5)).add(0, h * 0.5, 0) : base.add(front.scale(-wd * 0.4)).add(0, h * 0.72, 0);
            Vec3 from = n % 2 == 0 ? on.add(side.scale(0.42 * h)).add(front.scale(0.18 * h)) : on.add(front.scale(-0.4 * h)).add(side.scale(0.15 * h)).add(0, 0.1 * h, 0);
            return new Shot(from.add(hand(time, 0.15)), on, 50, (float) (n % 2 == 0 ? 4 : -4), (t - u.veins) % 15 == 0).asFree();
        }
        if (t < u.pulse) {
            // the spines lighting red, from beside and behind, the camera less and less steady
            double k = ramp(time, u.charge, u.pulse);
            Vec3 spine = base.add(front.scale(wd * (-1.0 + 1.4 * k))).add(0, h * (0.45 + 0.38 * k), 0);
            return new Shot(off(140 - 40 * k, 0.75 * h, 0.5 * h + 0.25 * h * k), spine, 58, t == u.charge).asFree();
        }
        if (t < u.roar) {
            // the pulse: from far out, the blast coming at the lens
            double k = ramp(time, u.pulse, u.roar);
            return new Shot(pt(2.2 * h + 0.5 * h * k, 0.7 * h, 0.35 * h), base.add(0, 0.45 * h, 0), 74, (float) (6 * (1 - k)), t == u.pulse).asFree();
        }
        if (t < u.roar + 30) return roarShot(t, u.roar, time, 0.3);
        if (t < u.prepare) {
            // side-on, the whole red length of it
            double k = ramp(time, u.roar + 26, u.prepare);
            return new Shot(pt(0.1 * h, 1.3 * h + 0.2 * h * k, 0.3 * h), base.add(0, 0.5 * h, 0), 64, t == u.roar + 26).asFree();
        }
        if (t < u.beam + 20) {
            // the head drawn back and up, the breath gathering: three-quarters in front, from below its chest
            double k = ramp(time, u.prepare, u.beam + 20);
            Vec3 hd = head();
            return new Shot(pt(0.8 * h, 0.55 * h, 0.35 * h), hd.add(0, 0.3 * h * k, 0), 62, t == u.prepare).asFree();
        }
        // low and wide, all of it: the red breath standing up out of it into the sky
        double k = ramp(time, u.beam + 20, u.end);
        return new Shot(off(-35 + 25 * k, 1.9 * h + 0.25 * h * k, 0.12 * h), base.add(0, h * 0.95, 0), 76, t == u.beam + 20).asFree();
    }

    private Shot deathShot(int t, float time) {
        double h = height, wd = width;
        if (t < d.roar) {
            // the blow lands: close on its chest, the camera knocked
            return new Shot(chest().add(front.scale(0.6 * h)).add(side.scale(-0.2 * h)), chest(), 52, t <= 0).asFree();
        }
        if (t < d.sputter) {
            // its last roar, at the sky: low in front, looking up the length of it
            double k = ramp(time, d.roar, d.sputter);
            return new Shot(pt(1.25 * h - 0.15 * h * k, -0.3 * h, 2.0), base.add(0, h * (0.55 + 0.1 * k), 0), 70, t == d.roar).asFree();
        }
        if (t < d.prepare) {
            // the spines sputtering: close along its back
            return new Shot(off(-150, 0.6 * h, 0.75 * h).add(hand(time, 0.12)), base.add(front.scale(-wd * 0.3)).add(0, 0.7 * h, 0), 52, t == d.sputter).asFree();
        }
        if (t < d.choke + 6) {
            // a last breath, straight up, and it dies in its jaw: low and wide, side-on, the whole of it and the beam above it
            return new Shot(pt(0.3 * h, 1.7 * h, 0.15 * h), base.add(0, h * 0.95, 0), 76, t == d.prepare).asFree();
        }
        if (t < d.knees) {
            // smoke out of its jaw, its head hanging
            return new Shot(pt(0.95 * h, -0.28 * h, 0.5 * h), base.add(0, 0.72 * h, 0), 54, t == d.choke + 6).asFree();
        }
        if (t < d.fall) {
            // its knees go: low on the ground at its feet
            return new Shot(pt(0.6 * h, -0.35 * h, 1.2), base.add(0, 0.22 * h, 0), 74, t == d.knees).asFree();
        }
        if (t < d.still) {
            // the fall, whole: side-on and low, it comes down across the frame towards the lens's left, flat on its face
            Vec3 eye = pin(d.fall, pt(0.45 * h, -1.45 * h, 2.5));
            double k = ramp(time, d.fall, d.ground);
            return new Shot(eye, base.add(front.scale(0.45 * h * k)).add(0, h * (0.5 - 0.38 * k), 0), 72, t == d.fall).asFree();
        }
        // lying still: from in front of its face, low, then rising up and away, slow, the light going out of it
        double k = ramp(time, d.still, d.end);
        Vec3 mid = base.add(front.scale(0.4 * h));
        return new Shot(mid.add(front.scale(0.85 * h + 0.35 * h * k)).add(side.scale(0.35 * h)).add(0, 0.08 * h + 0.9 * h * k, 0), mid.add(0, 0.05 * h, 0), 62, t == d.still).asFree();
    }

    // ------------------------------------------------------------------ cues

    private static String snd(String id) {
        return "alexscaves:tremorzilla_" + id;
    }

    private void title(String key, int col, int edge, int in, int hold, int out) {
        CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor." + key), Component.translatable("cine.groidcinematics.tremor." + key + ".sub"),
                col, edge, in, hold, out, 2.6F));
        CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.3F);
    }

    /** A foot coming down (its walk, counted as the server counts it): the ground jumps under the camera. */
    private void steps(SceneCtx c) {
        if (!(c.subject() instanceof TremorzillaEntity e)) return;
        float phase = e.walkAnimation.position() / TremorBoss.scale() * 0.6F;
        int step = Mth.floor(phase / Mth.PI);
        if (lastStep != Integer.MIN_VALUE && step != lastStep && e.walkAnimation.speed() > 0.2F) {
            CineFx.shake(base, 220, 1.1F, 14);
            CineSound.at(snd("stomp_attack"), base, 14F, 0.55F + c.random(step).nextFloat() * 0.1F);
            CineSound.at("minecraft:entity.generic.explode", base, 6F, 0.35F);
        }
        lastStep = step;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c, 0F);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        steps(c);
        switch (kind) {
            case WAKE -> wakeCues(c, t);
            case SEA -> seaCues(c, t, rnd);
            case ULTRA -> ultraCues(t);
            case DEATH -> deathCues(t);
        }
    }

    private void roarCue(Vec3 at) {
        CineFx.shake(at, 260, 1.5F, 60);
        CineFx.blur(4F);
    }

    private void beamCue(Vec3 at) {
        CineFx.flash(0xC8FF8A, 0.45F, 0.06F);
        CineFx.shake(at, 260, 1.2F, 30);
    }

    private void wakeCues(SceneCtx c, int t) {
        if (t == 0) CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
        if (t < w.foot && t % 22 == 6) CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.45F);
        if (t == w.roar) roarCue(head());
        if (t > w.roar && t < w.roar + TremorBeats.ROAR && t % 3 == 0) CineFx.shake(base, 260, 0.35F, 6);
        if (t == w.beam) beamCue(head());
        if (t > w.beam && t < w.beamEnd && t % 2 == 0) CineFx.shake(base, 260, 0.3F, 6);
        if (t == w.title) title("wake", TITLE, TITLE_EDGE, 20, 70, 30);
    }

    private void seaCues(SceneCtx c, int t, RandomSource rnd) {
        if (t == 0) {
            CineSound.flat("minecraft:ambient.underwater.loop.additions.ultra_rare", 1F, 0.5F);
            CineSound.flat("minecraft:entity.elder_guardian.ambient", 0.6F, 0.4F);
        }
        if (t < s.spines && t % 20 == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.4F);
            CineFx.shake(c.anchor, 300, 0.15F + 0.25F * t / s.spines, 8);
        }
        if (t == s.spines) CineSound.at("minecraft:entity.generic.splash", base, 14F, 0.5F);
        if (t > s.spines && t < s.rise && t % 10 == 0) CineSound.at("minecraft:entity.player.swim", base, 12F, 0.3F + rnd.nextFloat() * 0.1F);
        if (t == s.rise) {
            CineFx.shake(base, 260, 1.4F, 50);
            CineSound.at("minecraft:entity.generic.splash", base, 16F, 0.35F);
            CineSound.at(snd("stomp_attack"), base, 14F, 0.4F);
        }
        if (t > s.rise && t < s.risen + 40 && t % 6 == 0) CineSound.at("minecraft:block.water.ambient", base.add(0, height * 0.4, 0), 12F, 0.5F);
        if (t == s.roar) roarCue(head());
        if (t > s.roar && t < s.roar + TremorBeats.ROAR && t % 3 == 0) CineFx.shake(base, 260, 0.35F, 6);
        if (t == s.beam) beamCue(head());
        if (t > s.beam && t < s.beamEnd && t % 2 == 0) CineFx.shake(base, 260, 0.3F, 6);
        if (t > s.beam && t < s.beamEnd && t % 8 == 0) CineSound.at("minecraft:block.fire.extinguish", off(-38, 80, 0), 16F, 0.4F);
        if (t == s.title) title("wake", TITLE, TITLE_EDGE, 20, 70, 30);
    }

    private void ultraCues(int t) {
        float charge = ramp(t, u.veins, u.pulse);
        CineFx.tint(0x7A1A08, 0.04F + 0.12F * charge);
        if (t == 0) CineFx.shake(base, 200, 0.8F, 20);
        if (t < u.pulse && t % Math.max(6, 18 - (int) (12 * charge)) == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.7F + 0.4F * charge, 0.5F + 0.5F * charge);
            CineFx.shake(base, 160, 0.08F + 0.45F * charge, 8);
        }
        if (t == u.pulse - 14) CineSound.flat("alexscaves:nuclear_siren", 0.8F, 0.9F);
        if (t == u.pulse) {
            CineFx.flash(0xFFFFFF, 1F, 0.05F);
            CineFx.shake(base, 300, 2.2F, 70);
            CineFx.blur(8F);
            CineSound.flat("alexscaves:large_nuclear_explosion", 1F, 0.9F);
        }
        if (t == u.pulse + 20) CineSound.flat("alexscaves:nuclear_explosion_ringing", 0.7F, 1F);
        if (t == u.roar) roarCue(head());
        if (t == u.beam) beamCue(head());
        if (t > u.beam && t < u.beamEnd && t % 2 == 0) CineFx.shake(base, 200, 0.3F, 6);
        if (t == u.beam + 12) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.5F);
        if (t == u.title) title("ultra", TITLE_RED, TITLE_RED_EDGE, 16, 70, 30);
    }

    private void deathCues(int t) {
        if (t == d.blow) {
            CineFx.flash(0xFFFFFF, 0.5F, 0.08F);
            CineFx.shake(base, 200, 1.6F, 20);
            CineFx.blur(5F);
        }
        if (t == d.roar) roarCue(head());
        if (t >= d.sputter && t < d.prepare && t % 9 == 0) CineFx.shake(base, 160, 0.4F, 6);
        if (t == d.beam) beamCue(head());
        if (t == d.choke) CineFx.shake(base, 200, 0.8F, 12);
        if (t == d.knees) CineFx.shake(base, 220, 1.0F, 20);
        if (t == d.ground) {
            CineFx.shake(base, 300, 2.6F, 70);
            CineFx.blur(6F);
        }
        if (t > d.ground && t < d.end && (t - d.ground) % 30 == 15) CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.35F);
        if (t == d.still + 6) title("death", TITLE, TITLE_EDGE, 20, 50, 20);
        // into the dark, for the Drowned Father
        if (t == d.end - 26) CineFx.fade(1F, 0.05F);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        return switch (kind) {
            // the haze it walks out of, thinning once it stands
            case WAKE -> new Fog(0.35F * (1F - ramp(time, w.foot, w.stop)) + 0.08F, 260, 0.62F, 0.6F, 0.55F);
            case SEA -> new Fog(0.22F * (1F - ramp(time, s.rise, s.risen)) + 0.06F, 300, 0.55F, 0.62F, 0.68F);
            case ULTRA -> new Fog(0.2F + 0.15F * ramp(time, u.veins, u.pulse), 240, 0.3F, 0.08F, 0.04F);
            case DEATH -> null;
        };
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        if (kind != TremorBeats.Kind.DEATH) CineFx.fade(0F, 0.1F);
    }
}
