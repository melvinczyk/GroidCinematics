package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.realm.RealmBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.eeeab.realm.client.RealmArt.*;

/**
 * The Realm Warden: <b>Overload</b>, its second phase. See {@link RealmBeats.Overload}. The blow that breaks it: it reels, shorting
 * out, electricity all over it; its glow stutters; it folds to its knees (its own activation run backwards) and goes dark, still
 * crackling, smoking. Then red comes up out of the ground: the floor cracks red round it (Hadean Breathe's cracks, EEEAB's crimson
 * crack), Cataclysm's strike sigil burns red under it, Travel Optics' red coral bolts erupt in a ring, Alex's Caves' tectonic beam
 * rises through it as a column; its eyes light red; it slowly gets up in its own activation, red where it was blue ({@link RealmLook});
 * the fists come down and the overload bursts out of it (Legendary Monsters' red soul explosion, Cataclysm's EM pulse, the soul
 * shockwave dome). Nothing is said: its machine voice.
 */
public final class RealmOverloadScript implements CineScript, RealmLook.Driver {
    private static final String ART = "eeeabsmobs";
    private static final String LOCK = ART + ":infrared_ray.target_lock", BOOT = ART + ":entity.relicron.active", WAKE = ART + ":entity.relic_annihilator.active",
            WHINE = ART + ":entity.nameless_guardian.accumulating", SERVO = ART + ":entity.nameless_guardian.creak", ZAP = ART + ":entity.relic_observer.attack",
            PULSE_SND = ART + ":entity.relic_observer.electric_pulse", CLANK = "cataclysm:robot_hurt", EMP = "cataclysm:emp_activated";
    private static final int CRACKS = 9;

    private final RealmBeats.Overload w = new RealmBeats.Overload();
    private Vec3 base = Vec3.ZERO;
    private double height = 4.45;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    /** How far down it is: 0 stood, 1 on its knees (folding from {@code kneel}, rising from {@code rise}). */
    private float down(float time) {
        return ramp(time, w.kneel, w.down) * (1F - ramp(time, w.rise + 20, w.rise + 76));
    }

    /** Its head: stood, or bent forward over its knees. */
    private Vec3 head(float time) {
        float d = down(time);
        return pt(Mth.lerp(d, 0.25, 1.7), 0, Mth.lerp(d, height * 0.86, 2.3));
    }

    private Vec3 body(float time) {
        return base.add(front.scale(0.5)).add(0, Mth.lerp(down(time), height * 0.55, 1.7), 0);
    }

    // ------------------------------------------------------------------ its glow

    @Override
    public RealmLook.Glow glow(SceneCtx c, float time) {
        RandomSource r = RandomSource.create(c.seed + (long) (time * 1.5F) * 7919);
        if (time < w.dark) {
            // shorting out: the blue stutters, on less and less
            float on = 1F - ramp(time, 0, w.dark);
            return new RealmLook.Glow(r.nextFloat() < 0.25F + 0.7F * on ? 1F : 0F, 0F);
        }
        if (time < w.eyes) {
            // dark; the red coming up under it shows in its seams now and then
            float under = ramp(time, w.cracks, w.eyes);
            return new RealmLook.Glow(0F, r.nextFloat() < 0.25F * under ? 0.25F + 0.3F * under : 0F);
        }
        if (time < w.burst) {
            float k = ramp(time, w.eyes, w.fists);
            return new RealmLook.Glow(0F, r.nextFloat() < 0.15F * (1F - k) ? 0.2F : 0.45F + 0.55F * k);
        }
        // overloaded: over-bright as it bursts, then steady
        float over = 1F - ramp(time, w.burst, w.burst + 30);
        return new RealmLook.Glow(0F, Math.min(1F, 0.85F + 0.15F * Mth.sin(time * 0.6F) + 0.5F * over));
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        float time = t;
        if (t < w.kneel) {
            // the blow: close, three-quarter, thrown about
            RandomSource rs = RandomSource.create(t * 17L);
            double j = 0.35 * (1 - t / (double) w.kneel);
            Vec3 eye = pt(6.5, 4.5, 2.4).add((rs.nextFloat() - 0.5) * j, (rs.nextFloat() - 0.5) * j, 0);
            return new Shot(eye, body(time), 52, t == 0);
        }
        if (t < w.down + 6) {
            // it folds: low and wide from the side
            double k = ramp(t, w.kneel, w.down + 6);
            return new Shot(pt(3 + 2 * k, 10 - 1 * k, 1.0 + 0.4 * k), body(time), 56, t == w.kneel);
        }
        if (t < w.dark) {
            // knelt and crackling: a slow push in on the bowed head
            double k = ramp(t, w.down + 6, w.dark);
            Vec3 h = head(time);
            return new Shot(h.add(front.scale(6 - 2.2 * k)).add(side.scale(1.4 - 0.8 * k)).add(0, -0.6 + 0.2 * k, 0), h.add(0, -0.3, 0), 48 - 8 * (float) k, t == w.down + 6);
        }
        if (t < w.cracks) {
            // dark: high above it, turning slowly
            double k = ramp(t, w.dark, w.cracks);
            double ang = Math.toRadians(30 + 40 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(6)).add(0, 11 - 1.5 * k, 0), base.add(front.scale(0.6)), 62, t == w.dark);
        }
        if (t < w.geysers) {
            // the cracks crawling out at us along the floor, it knelt behind them
            double k = ramp(t, w.cracks, w.geysers);
            return new Shot(pt(9 - 1.5 * k, -3 + 1 * k, 0.35), base.add(0, 1.4, 0), 50, t == w.cracks);
        }
        if (t < w.column) {
            // the geysers erupting round it: wide, circling
            double k = ramp(t, w.geysers, w.column);
            double ang = Math.toRadians(-40 + 70 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(14 - 2 * k)).add(0, 3.5, 0), base.add(0, 1.8, 0), 62, t == w.geysers);
        }
        if (t < w.eyes) {
            // the column through it: low, looking up its length
            double k = ramp(t, w.column, w.eyes);
            return new Shot(pt(5.5 - 1 * k, 2.5, 0.4), base.add(0, 3.5 + 3 * k, 0), 64, t == w.column);
        }
        if (t < w.rise) {
            // the face: its eyes come on red
            double k = ramp(t, w.eyes, w.rise);
            Vec3 h = head(time);
            return new Shot(h.add(front.scale(4.2 - 1.6 * k)).add(0, -0.2, 0), h, 40 - 10 * (float) k, t == w.eyes);
        }
        if (t < w.fistL - 6) {
            // it slowly gets up: low, drawn back, looking up at it
            double k = ramp(t, w.rise, w.fistL - 6);
            return new Shot(pt(9 + 3 * k, 2.5 - 4 * k, 0.3 + 0.6 * k), base.add(0, 1.8 + 1.6 * k, 0), 56 + 6 * (float) k, t == w.rise);
        }
        if (t < w.burst + 4) {
            // the fists, and the overload bursting out of it
            double k = ramp(t, w.fistL - 6, w.burst + 4);
            Vec3 eye = pt(11 - 1.5 * k, 7 - 2 * k, 1.0);
            double hit = Math.max(0, 1 - Math.min(Math.abs(t - w.fistL), Math.min(Math.abs(t - w.fistR), Math.abs(t - w.burst))) / 7.0);
            RandomSource rs = RandomSource.create(t * 13L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.6 * hit, (rs.nextFloat() - 0.5) * 0.6 * hit, 0);
            return new Shot(eye, base.add(0, height * 0.45, 0), 58 - 6 * (float) hit, t == w.fistL - 6);
        }
        // overloaded: low, looking up the length of it, slowly round, under the title
        double k = ramp(t, w.burst + 4, w.end);
        double ang = Math.toRadians(20 - 44 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(7.5 + 3 * k)).add(0, 0.5 + 1 * k, 0), base.add(0, height * 0.68, 0), 64, t == w.burst + 4);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) drive(e, t);
        cues(t, rnd);
        embers(t, rnd);
    }

    /** Client side: it folds to its knees (its activation run backwards from stood to knelt) and stays down until the server lifts it. */
    private void drive(EntityRealmWarden e, int t) {
        if (t < w.kneel || t >= w.rise) return;
        int total = RealmBeats.activateTicks() - 1;
        float k = ramp(t, w.kneel, w.down);
        if (e.getAnimation() != EntityRealmWarden.ACTIVATE_ANIMATION) e.setAnimation(EntityRealmWarden.ACTIVATE_ANIMATION);
        e.setAnimationTick(Math.round(total * (1F - k)));
    }

    private static String snd(String id) {
        return ART + ":entity.realm_warden." + id;
    }

    private Vec3 onFrame(RandomSource rnd, float time) {
        return body(time).add((rnd.nextFloat() - 0.5) * 2.6, (rnd.nextFloat() - 0.5) * (2.4 - down(time)), (rnd.nextFloat() - 0.5) * 2.6);
    }

    private void sparks(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.3 + rnd.nextDouble());
            Ember.drift(at, new Vec3(Math.cos(a) * v, 0.05 + rnd.nextFloat() * 0.3, Math.sin(a) * v), "minecraft:generic_" + rnd.nextInt(8), 14 + rnd.nextInt(14), 0.16F, rgb, 1F);
        }
    }

    private void smoke(RandomSource rnd, Vec3 at, int n) {
        for (int i = 0; i < n; i++)
            Ember.drift(at.add((rnd.nextFloat() - 0.5) * 0.5, 0, (rnd.nextFloat() - 0.5) * 0.5), new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.04 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.03),
                    "minecraft:generic_" + rnd.nextInt(8), 40 + rnd.nextInt(30), 0.6F, 0x2C2C2C, 0.7F);
    }

    /** Sparks off it as it shorts, smoke while it is down, red motes rising off the cracks once the power comes. */
    private void embers(int t, RandomSource rnd) {
        if (t < w.dark && t % 2 == 0 && rnd.nextFloat() < 0.8F - 0.6F * t / (float) w.dark) sparks(rnd, onFrame(rnd, t), 6, 0.18, rnd.nextBoolean() ? CYAN : PALE);
        if (t > w.down && t < w.rise + 40 && t % 4 == 0) smoke(rnd, onFrame(rnd, t), 1);
        float red = ramp(t, w.cracks, w.geysers) * (1F - ramp(t, w.end - 30, w.end));
        if (red > 0.02F) {
            for (int i = 0; i < 1 + (int) (5 * red); i++) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 1 + rnd.nextDouble() * 9;
                Vec3 at = base.add(Math.cos(a) * d, 0.1, Math.sin(a) * d);
                Ember.drift(at, new Vec3((base.x - at.x) * 0.008, 0.06 + rnd.nextFloat() * 0.1, (base.z - at.z) * 0.008), "minecraft:generic_" + rnd.nextInt(4),
                        30 + rnd.nextInt(20), 0.13F + rnd.nextFloat() * 0.1F, rnd.nextBoolean() ? RED : EMBER, 0.95F);
            }
        }
    }

    private void cues(int t, RandomSource rnd) {
        // ---- the blow: it shorts out
        if (t == 0) {
            CineFx.flash(PALE, 0.5F, 0.08F);
            CineFx.shake(base, 50, 0.9F, 24);
            CineSound.at(snd("hurt1"), base, 6F, 0.7F);
            CineSound.at(CLANK, base, 4F, 0.5F);
            CineSound.at(EMP, base, 4F, 1.3F);
            CineSound.at("minecraft:entity.generic.explode", base, 2F, 1.4F);
        }
        if (t < w.dark && t % 3 == 0 && rnd.nextFloat() < 0.75F) {
            Vec3 at = onFrame(rnd, t);
            CineSound.at(ZAP, at, 1.6F, 0.8F + rnd.nextFloat() * 0.6F);
            if (rnd.nextFloat() < 0.3F) CineSound.at("minecraft:block.fire.extinguish", at, 0.8F, 1.4F);
        }
        if (t < w.dark && t % 10 == 4) CineSound.at(snd("hum"), base, 3F, 1.1F - 0.6F * t / w.dark);
        // ---- it folds to its knees
        if (t == w.kneel) CineSound.at(SERVO, base.add(0, 2, 0), 4F, 0.45F);
        if (t == w.kneel + 8) CineSound.at(SERVO, base.add(0, 2, 0), 3F, 0.4F);
        if (t == w.down) {
            CineFx.shake(base, 60, 0.7F, 16);
            CineSound.at(snd("landing"), base, 6F, 0.7F);
            CineSound.at(snd("shake_ground"), base, 4F, 0.6F);
        }
        // ---- it goes dark
        if (t == w.dark) {
            CineSound.at("minecraft:block.beacon.deactivate", base, 3F, 0.5F);
            CineSound.at(snd("short_hum"), base, 3F, 0.4F);
        }
        if (t > w.dark && t < w.cracks && t % 12 == 0) CineSound.at(ZAP, base.add(0, 1.5, 0), 0.8F, 1.5F);
        // ---- red comes up out of the ground
        if (t == w.cracks) {
            CineSound.at("minecraft:block.respawn_anchor.deplete", base, 3F, 0.5F);
            CineSound.at("minecraft:entity.warden.dig", base, 3F, 0.7F);
            CineFx.shake(base, 60, 0.3F, 30);
        }
        for (int i = 0; i < CRACKS; i++) if (t == crackAt(i)) CineSound.at("minecraft:block.deepslate.break", crackEnd(i, 0.7F), 2F, 0.5F + rnd.nextFloat() * 0.3F);
        if (t > w.cracks && t < w.rise && t % 25 == 0) CineSound.at("minecraft:block.respawn_anchor.ambient", base, 3F, 0.6F);
        for (int i = 0; i < 8; i++) {
            if (t == geyserAt(i)) {
                Vec3 at = ring(i, 7);
                CineSound.at("minecraft:entity.blaze.shoot", at, 2F, 0.45F + rnd.nextFloat() * 0.2F);
                CineSound.at("minecraft:block.respawn_anchor.charge", at, 1.8F, 0.6F);
                CineFx.shake(base, 40, 0.15F, 6);
            }
        }
        if (t == w.column) {
            CineSound.at("minecraft:block.beacon.activate", base, 4F, 0.5F);
            CineSound.at("minecraft:block.conduit.activate", base, 4F, 0.6F);
            CineSound.at(WHINE, base, 5F, 0.6F);
            CineFx.flash(RED, 0.2F, 0.06F);
        }
        if (t > w.column && t < w.rise && t % 10 == 0) CineSound.at("minecraft:block.beacon.ambient", base, 4F, 0.5F + 0.4F * ramp(t, w.column, w.rise));
        // ---- its eyes light red
        if (t == w.eyes) {
            CineSound.at(BOOT, head(t), 5F, 0.6F);
            CineSound.at(LOCK, head(t), 4F, 0.6F);
            CineSound.at("minecraft:entity.warden.sonic_charge", head(t), 3F, 0.5F);
            CineFx.flash(RED, 0.3F, 0.08F);
        }
        // ---- it gets back up (its own activation under these)
        if (t == w.rise) {
            CineFx.shake(base, 60, 0.5F, 30);
            CineSound.at(WAKE, base, 5F, 0.6F);
            CineSound.at("cataclysm:harbinger_mode_change", base, 4F, 0.6F);
        }
        if (t == w.voice) CineSound.at(snd("voice2"), head(t), 8F, 0.8F);
        if (t == w.rise + 8 || t == w.rise + 32 || t == w.fistR + 8) CineSound.at(SERVO, base.add(0, 2, 0), 3F, 0.5F + rnd.nextFloat() * 0.1F);
        if (t == w.fistL || t == w.fistR) {
            CineFx.shake(base, 70, 0.8F, 18);
            CineFx.blur(3F);
            CineSound.at(snd("shake_ground"), base, 6F, 0.8F);
        }
        // ---- the overload bursts out of it
        if (t == w.burst) {
            CineFx.shake(base, 100, 1.4F, 44);
            CineFx.blur(7F);
            CineFx.flash(0xFF6A50, 0.45F, 0.06F);
            CineSound.at(snd("blast"), base, 10F, 0.6F);
            CineSound.at(snd("shock"), base, 10F, 0.7F);
            CineSound.at(EMP, base, 8F, 0.6F);
            CineSound.at("minecraft:entity.warden.sonic_boom", base, 6F, 0.6F);
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.4F);
        }
        if (t > w.burst && t < w.burst + 24 && t % 3 == 0) CineFx.blur(3.5F * (1F - (t - w.burst) / 24F));
        if (t > w.burst && t < w.end && t % 7 == 0) CineSound.at(ZAP, onFrame(rnd, t), 1.6F, 0.6F + rnd.nextFloat() * 0.3F);
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.realm.overload"),
                    Component.translatable("cine.groidcinematics.realm.overload.sub"), ROSE, RED, 16, 60, 26, 3.8F));
            CineSound.sting();
        }
    }

    // ------------------------------------------------------------------ the world

    /** When crack {@code i} starts across the floor, and which way. */
    private int crackAt(int i) {
        return w.cracks + (i * 5) % (CRACKS * 2);
    }

    private Vec3 crackDir(int i) {
        double a = Math.PI * 2 * i / CRACKS + 0.3 * Math.sin(i * 2.7);
        return front.scale(Math.cos(a)).add(side.scale(Math.sin(a)));
    }

    private Vec3 crackEnd(int i, float k) {
        return base.add(crackDir(i).scale(1.5 + 11 * k)).add(0, 0.05, 0);
    }

    private Vec3 ring(int i, double r) {
        double a = Math.PI * 2 * i / 8 + 0.2;
        return base.add(front.scale(Math.cos(a) * r)).add(side.scale(Math.sin(a) * r));
    }

    private int geyserAt(int i) {
        return w.geysers + ((i * 3) % 8) * 3;
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        shorting(pose, buffers, cam, time, c.seed);
        RealmFxClient.palette(true);
        cracks(pose, buffers, cam, time);
        geysers(pose, buffers, cam, time);
        risingColumn(pose, buffers, cam, time);
        eyes(pose, buffers, cam, time);
        burst(pose, buffers, cam, time, c.seed);
        RealmFxClient.palette(false);
    }

    /** Electricity all over it as it shorts out (blue, its last), less and less, gone by the dark. */
    private void shorting(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, long seed) {
        float k = 1F - ramp(time, w.down, w.cracks);
        if (k <= 0.01F) return;
        RandomSource r = RandomSource.create(seed + (long) (time / 2) * 911);
        int n = 2 + (int) (7 * k);
        for (int i = 0; i < n; i++) {
            if (r.nextFloat() > 0.4F + 0.6F * k) continue;
            Vec3 s = onFrame(r, time);
            Vec3 e = r.nextFloat() < 0.35F ? base.add((r.nextDouble() - 0.5) * 7, 0.05, (r.nextDouble() - 0.5) * 7)
                    : s.add((r.nextDouble() - 0.5) * 3, (r.nextDouble() - 0.5) * 3, (r.nextDouble() - 0.5) * 3);
            RealmFxClient.bolt(pose, buffers, cam, s, e, 0.08F, r.nextLong(), k, r.nextFloat() < 0.4F);
        }
        if (time < w.kneel + 6) flare(pose, buffers, cam, E_STAR, body(time), 3F * (1F - time / (w.kneel + 6)), time * 0.2F, argb(0.9F * (1F - time / (w.kneel + 6)), PALE));
    }

    /** The floor cracking red out from under it; a red pool of light; the strike sigil burning red; red arcs up into it. */
    private void cracks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.cracks, w.cracks + 20) * (1F - 0.5F * ramp(time, w.end - 30, w.end));
        if (k <= 0.01F) return;
        Vec3 floor = base.add(0, 0.05, 0);
        float beat = 0.8F + 0.2F * Mth.sin(time * 0.35F);
        decal(pose, buffers, cam, E_GLOW, floor, 7 + 3 * ramp(time, w.geysers, w.rise), 0, argb(0.35F * k * beat, RED));
        for (int i = 0; i < CRACKS; i++) {
            float reveal = ramp(time, crackAt(i), crackAt(i) + 26);
            if (reveal <= 0.01F) continue;
            Vec3 d = crackDir(i);
            Vec3 a = base.add(d.scale(1.2)).add(0, 0.06, 0), b = base.add(d.scale(13)).add(0, 0.06, 0);
            floorStrip(pose, buffers, cam, have(E_CRACK, E_RADIAL), a, b, 1.4, argb(0.95F * k, 0xFFFFFF), reveal);
            floorStrip(pose, buffers, cam, E_GLOW, a, b, 2.6, argb(0.25F * k * beat, RED), reveal);
            decal(pose, buffers, cam, have(CRACK, E_RADIAL), crackEnd(i, reveal * 0.95F), 1.2, i, argb(0.9F * k, 0xFFFFFF));
        }
        decal(pose, buffers, cam, have(CRACK, E_RADIAL), floor.add(0, 0.01, 0), 3.2, 0.4, argb(k, 0xFFFFFF));
        float sig = ramp(time, w.cracks + 14, w.geysers) * (1F - ramp(time, w.end - 40, w.end));
        sigil(pose, buffers, cam, floor.add(0, 0.02, 0), 5.5 + 1.5 * ramp(time, w.rise, w.burst), time * 0.015, sig * beat, true);
        decal(pose, buffers, cam, have(RUNES, E_RING), floor.add(0, 0.03, 0), 9.5, -time * 0.008, argb(0.7F * sig, 0xFF3020));
        // red arcs up out of the cracks into its plating, from the geysers on
        float arcs = ramp(time, w.geysers, w.column) * (1F - ramp(time, w.burst + 20, w.end));
        if (arcs > 0.01F) {
            RandomSource r = RandomSource.create((long) (time / 2) * 577 + 3);
            for (int i = 0; i < 1 + (int) (4 * arcs); i++) {
                double a0 = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 5;
                Vec3 from = base.add(Math.cos(a0) * d, 0.1, Math.sin(a0) * d);
                RealmFxClient.bolt(pose, buffers, cam, from, onFrame(r, time), 0.09F, r.nextLong(), arcs, r.nextFloat() < 0.4F);
            }
        }
    }

    /** Red coral bolts erupting in a ring round it, one after another; a wider ring of them as it overloads. */
    private void geysers(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float out = 1F - ramp(time, w.end - 36, w.end);
        for (int i = 0; i < 8; i++) {
            float since = time - geyserAt(i);
            if (since < 0) continue;
            float up = Math.min(1F, since / 4F);
            double h = (2.6 + 1.1 * Mth.sin(time * 0.23F + i)) * up * (1 + 0.5 * ramp(time, w.rise, w.burst));
            Vec3 at = ring(i, 7);
            geyser(pose, buffers, cam, at, h, out, time, i * 53L, true);
            if (since < 12) {
                dome(pose, buffers, cam, at, 1.0 + since * 0.18, argb(0.5F * (1F - since / 12F), ROSE));
                flare(pose, buffers, cam, have(frame(PILLAR_RED, since / 12F), E_GLOW), at.add(0, 1.6, 0), 2.2F, 0F, argb(1F - since / 12F, 0xFFFFFF));
            }
        }
        float wide = time - w.burst;
        if (wide >= 0) {
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12;
                Vec3 at = base.add(front.scale(Math.cos(a) * 12)).add(side.scale(Math.sin(a) * 12));
                float since = wide - i % 3;
                if (since < 0) continue;
                geyser(pose, buffers, cam, at, 4.2 * Math.min(1F, since / 3F), out * (1F - ramp(since, 30, 60)), time, i * 97L, true);
            }
        }
    }

    /** Alex's Caves' tectonic beam as a column of red power rising up through it; back, wider, as it overloads. */
    private void risingColumn(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = Math.max(ramp(time, w.column, w.column + 10) * (1F - ramp(time, w.eyes - 8, w.eyes)),
                ramp(time, w.burst, w.burst + 3) * (1F - ramp(time, w.burst + 10, w.burst + 40)));
        if (k <= 0.01F) return;
        boolean over = time >= w.burst;
        Vec3 floor = base.add(0, 0.05, 0);
        double h = (over ? 30 : 7 + 9 * ramp(time, w.column, w.eyes)) * Math.min(1F, k * 1.5F);
        double r = over ? 2.2 : 1.6;
        ResourceLocation in = have(BEAM_RED, E_GLOW), outT = have(BEAM_RED_OUT, E_GLOW);
        column(pose, buffers, cam, outT, floor, h, r * 1.35, r * 1.1, argb(0.3F * k, 0xFF3020), argb(0F, 0xFF3020), -time * 0.05F);
        column(pose, buffers, cam, in, floor, h, r, r * 0.8, argb(0.5F * k, 0xFF4A30), argb(0.05F * k, 0xFF4A30), -time * 0.09F);
        flare(pose, buffers, cam, E_GLOW, floor.add(0, 0.6, 0), (float) r * 2.4F, 0F, argb(0.6F * k, RED));
    }

    /** Its eyes coming on red: a star across them on the instant, then two red points. */
    private void eyes(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.eyes, w.eyes + 6) * (1F - ramp(time, w.rise + 30, w.rise + 50));
        if (k <= 0.01F) return;
        Vec3 e = head(time).add(front.scale(0.5));
        float flick = 0.85F + 0.15F * Mth.sin(time * 1.3F);
        for (int s = -1; s <= 1; s += 2) flare(pose, buffers, cam, E_GLOW, e.add(side.scale(0.2 * s)), 0.2F * k * flick, 0F, argb(0.95F * k, RED));
        float star = 1F - ramp(time, w.eyes, w.eyes + 16);
        flare(pose, buffers, cam, have(BFB_STAR, E_STAR), e, 1.6F * star * k, time * 0.02F, argb(0.9F * star, ROSE));
    }

    /** The overload bursting out of it: the red soul explosion, the soul shockwave dome, EM pulses racing out, red lightning outward. */
    private void burst(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, long seed) {
        for (float at : new float[]{w.fistL, w.fistR}) {
            float since = time - at;
            if (since >= 0 && since < 26) decal(pose, buffers, cam, have(PULSE, E_RING), base.add(0, 0.1, 0), 1.5 + since * 0.5, 0, argb(1F - since / 26F, 0xFFFFFF));
        }
        float since = time - w.burst;
        if (since < 0 || since >= 46) return;
        float k = since / 46F, a = 1F - k;
        Vec3 core = base.add(0, height * 0.5, 0);
        flare(pose, buffers, cam, have(frame(SOUL_RED, since / 24F), E_GLOW), core, 4F, 0F, argb(since < 24 ? 1F : 0F, 0xFFFFFF));
        flare(pose, buffers, cam, have(BFB_LIGHT, E_GLOW), core, 3.5F * a, 0F, argb(a * a, 0xFFFFFF));
        flare(pose, buffers, cam, E_GLOW, core, 6F * (0.5F + k), 0F, argb(0.4F * a, RED));
        dome(pose, buffers, cam, base, 3 + since * 0.4, argb(0.45F * a, ROSE));
        dome(pose, buffers, cam, base, 2 + since * 0.28, argb(0.35F * a, RED));
        for (int i = 0; i < 3; i++) {
            float s = since - i * 5;
            if (s >= 0) decal(pose, buffers, cam, have(PULSE, E_RING), base.add(0, 0.1 + i * 0.01, 0), 2 + s * 0.8, i, argb(Math.max(0F, 1F - s / 36F), 0xFFFFFF));
        }
        decal(pose, buffers, cam, E_THUMP, base.add(0, 0.13, 0), 3 + since * 0.6, 0, argb(0.7F * a, RED));
        if (since < 16) {
            RandomSource r = RandomSource.create(seed + (long) (since / 2) * 13);
            for (int i = 0; i < 9; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                Vec3 to = base.add(Math.cos(ang) * (6 + r.nextDouble() * 8), 0.2 + r.nextDouble() * 5, Math.sin(ang) * (6 + r.nextDouble() * 8));
                RealmFxClient.bolt(pose, buffers, cam, core, to, 0.15F, r.nextLong(), 1F - since / 16F, true);
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float dark = ramp(time, w.down, w.dark) * (1F - 0.5F * ramp(time, w.column, w.burst));
        float k = 0.25F + 0.45F * dark;
        float red = ramp(time, w.cracks, w.burst) * 0.06F;
        return new Fog(k, 30, 0.02F + red, 0.015F, 0.02F, 5);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        RealmFxClient.palette(false);
    }
}
