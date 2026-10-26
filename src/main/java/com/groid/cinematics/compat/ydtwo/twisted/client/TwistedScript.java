package com.groid.cinematics.compat.ydtwo.twisted.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedBeats;
import com.yd2.entity.boss.TwistedWardenEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.Nullable;

/**
 * The Twisted Warden: <b>Out of the Dark</b>. See {@link TwistedBeats}. A stretch of ground like any other, then it is not: the ground trembles,
 * cracks run out from one spot and souls rise out of them whispering, the tremors build, the ground humps and bursts, and the Warden climbs out
 * in its own intro (the mod's own sounds and debris under ours). It never speaks. All of it is drawn with other mods' art
 * ({@link TwistedFxClient}): Hadean Breathe's cracks, Legendary Monsters' and Block Factory's souls, Block Factory's shockwaves.
 */
public final class TwistedScript implements CineScript {
    private static final String WIND = "ydtwo:twisted_warden.soul_wind", WHISPER = "ydtwo:twisted_warden.soul_whispers", ECHO = "ydtwo:twisted_warden.soul_echoes",
            HEART = "minecraft:entity.warden.heartbeat", ROAR = "minecraft:entity.warden.roar", EMERGE = "minecraft:entity.warden.emerge", DIG = "minecraft:entity.warden.dig",
            TENDRILS = "minecraft:entity.warden.tendril_clicks", RUMBLE = "minecraft:entity.warden.sniff";

    private final TwistedBeats.Wake w = new TwistedBeats.Wake();
    private Vec3 base = Vec3.ZERO, front = new Vec3(0, 0, 1), side = new Vec3(-1, 0, 0);
    private double height = 12;

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof TwistedWardenEntity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(6, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    /** It is under the ground until it climbs out: not drawn until its own intro begins. */
    @Override
    public boolean hides(SceneCtx c, net.minecraft.world.entity.Entity e) {
        return e == c.subject() && c.t() < w.release + 2;
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.cracks) {
            // across the ground, low, creeping in on a place like any other
            double k = ramp(t, 0, w.cracks);
            return new Shot(pt(26 - 6 * k, 3 + 3 * k, 1.1), base.add(0, 0.4, 0), 52, t <= 0);
        }
        if (t < w.souls) {
            // on the floor, sweeping round the cracks as they run out
            double k = ramp(t, w.cracks, w.souls);
            double ang = Math.toRadians(40 - 80 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(12 - 3 * k)).add(0, 0.5, 0), base.add(0, 0.6, 0), 56, t == w.cracks);
        }
        if (t < w.heave) {
            // straight down on it as the souls come up, the tremors rolling
            double k = ramp(t, w.souls, w.heave);
            return new Shot(base.add(side.scale(1.5)).add(front.scale(3)).add(0, 17 - 4 * k, 0), base, 62, (float) (k * 14), t == w.souls, true);
        }
        if (t < w.release) {
            // drawn back and low as the ground humps and bursts: the lens thrown by it
            double k = ramp(t, w.heave, w.release);
            Vec3 eye = pt(15 + 3 * k, 5 - 3 * k, 1.0 + 0.8 * k);
            double hit = Math.max(0, 1 - Math.abs(t - w.burst) / 8.0);
            RandomSource rs = RandomSource.create(t * 23L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.6 * hit, (rs.nextFloat() - 0.5) * 0.6 * hit, 0);
            return new Shot(eye, base.add(0, 1.0 + 1.5 * hit, 0), 58 - 8 * (float) hit, t == w.heave);
        }
        if (t < w.body) {
            // its hand through the ground, from the floor
            double k = ramp(t, w.release, w.body);
            return new Shot(pt(13 - 2 * k, 4 - 3 * k, 0.6), base.add(side.scale(-1)).add(0, 1.5 + 3 * k, 0), 56, t == w.release);
        }
        if (t < w.stood) {
            // the rest of it coming up: pulled back and the lens tilted up the length of it
            double k = ramp(t, w.body, w.stood);
            return new Shot(pt(16 + 3 * k, 6 * (1 - k) - 2, 1.0 + 1.5 * k), base.add(0, height * (0.25 + 0.45 * k), 0), 58 + 6 * (float) k, t == w.body);
        }
        // stood: low, looking up the length of it under the title, slowly round
        double k = ramp(t, w.stood, w.end);
        double ang = Math.toRadians(-16 + 36 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(17 + 3 * k)).add(0, 1 + 1.5 * k, 0), base.add(0, height * 0.62, 0), 64, t == w.stood);
    }

    // ------------------------------------------------------------------ cues

    /** How hard the ground is moving: up through the scene to the burst, then as it climbs. */
    private float tremor(float time) {
        float up = ramp(time, w.trembles, w.burst) * (1F - ramp(time, w.burst + 2, w.release));
        float climb = ramp(time, w.release, w.release + 10) * (1F - ramp(time, w.stood, w.stood + 24));
        return Math.max(up, climb * 0.8F);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (t == 0) CineFx.fade(0F, 0.04F);
        float k = tremor(t);
        if (k > 0.02F && t % 3 == 0) CineFx.shake(base, 60, 0.03F + 0.22F * k, 4);
        if (t >= 8 && t < w.burst && t % 36 == 8) CineSound.at(WHISPER, pt(2, 0, 0), 3F, 0.8F + 0.3F * ramp(t, 0, w.burst));
        if (t >= w.trembles && t < w.burst && t % 28 == 4) CineSound.at(RUMBLE, base, 2F + 3F * k, 0.5F);
        if (t >= w.trembles && t < w.burst && t % 22 == 0) CineSound.at(HEART, base, 2F + 3F * k, 0.55F + 0.3F * k);
        if (t == w.cracks) CineSound.at(DIG, base, 4F, 0.6F);
        if (t == w.souls) CineSound.at(ECHO, base, 5F, 0.8F);
        if (t > w.souls && t < w.burst && t % 12 == 0) CineSound.at(TENDRILS, base.add(rnd.nextInt(7) - 3, 0, rnd.nextInt(7) - 3), 2.5F, 0.7F + rnd.nextFloat() * 0.3F);
        if (t == w.heave) {
            CineSound.at(WIND, base, 6F, 0.7F);
            CineFx.blur(3F);
        }
        if (t == w.burst) {
            CineSound.at(EMERGE, base, 8F, 0.7F);
            CineSound.at(ROAR, base, 6F, 0.5F);
            CineFx.shake(base, 80, 1.0F, 30);
            CineFx.flash(TwistedFxClient.PALE, 0.5F, 0.07F);
            CineFx.blur(6F);
        }
        if (t == w.hand || t == w.hand + 14) CineSound.at(DIG, base, 6F, 0.55F);
        if (t == w.body) {
            CineSound.at(EMERGE, base.add(0, 3, 0), 8F, 0.6F);
            CineFx.shake(base, 80, 0.7F, 40);
        }
        if (t == w.stood) {
            CineSound.at(ROAR, base.add(0, height * 0.6, 0), 9F, 0.7F);
            CineSound.at(WIND, base, 6F, 0.8F);
            CineFx.shake(base, 90, 0.9F, 26);
            CineFx.flash(TwistedFxClient.TEAL, 0.25F, 0.08F);
        }
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.twisted.wake"), Component.translatable("cine.groidcinematics.twisted.wake.sub"),
                    TwistedFxClient.PALE, TwistedFxClient.TEAL, 18, 70, 30, 3.8F));
            CineSound.sting();
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        // cracks running out from the spot, a few more as the scene goes
        if (time > w.trembles && time < w.release + 40) {
            float grow = ramp(time, w.trembles, w.heave), fadeOut = 1F - ramp(time, w.release + 10, w.release + 40);
            for (int i = 0; i < 6; i++) {
                double ang = i * 1.05 + 0.4;
                double r = (2 + 7 * grow) * (0.55 + 0.1 * i);
                Vec3 at = base.add(Math.cos(ang) * r * 0.55, 0.06, Math.sin(ang) * r * 0.55);
                TwistedFxClient.decal(pose, buffers, cam, TwistedFxClient.have(TwistedFxClient.crack(i % 3), TwistedFxClient.radial()), at, 1.5 + 4 * grow, ang * 1.7,
                        TwistedFxClient.argb(0.9F * grow * fadeOut, i % 2 == 0 ? TwistedFxClient.PALE : TwistedFxClient.TEAL));
            }
        }
        // souls rising out of them
        if (time > w.cracks - 10 && time < w.release + 60) {
            float in = ramp(time, w.cracks - 10, w.souls) * (1F - ramp(time, w.release + 20, w.release + 60));
            for (int i = 0; i < 18; i++) {
                RandomSource r = RandomSource.create(i * 977L);
                double ang = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 7;
                float life = ((time * (0.012F + 0.008F * r.nextFloat())) + r.nextFloat()) % 1F;
                Vec3 p = base.add(Math.cos(ang) * d, 0.3 + life * (5 + 7 * r.nextFloat()), Math.sin(ang) * d);
                TwistedFxClient.flare(pose, buffers, cam, TwistedFxClient.ghost(life), p, 0.7F + 0.8F * r.nextFloat(), (float) ang,
                        TwistedFxClient.argb(Math.min(1F, 3F * life) * (1F - life) * in, i % 3 == 0 ? TwistedFxClient.PALE : TwistedFxClient.TEAL));
            }
        }
        // the ground pulsing as it heaves, the burst
        if (time > w.heave && time < w.burst) {
            float k = ramp(time, w.heave, w.burst);
            TwistedFxClient.decal(pose, buffers, cam, TwistedFxClient.shock(), base.add(0, 0.1, 0), 2 + 4 * k, 0, TwistedFxClient.argb(0.5F * k * (0.6F + 0.4F * Mth.sin(time * 1.3F)), TwistedFxClient.TEAL));
        }
        if (time >= w.burst - 1 && time < w.burst + 26) {
            float k = (time - w.burst) / 26F;
            for (int i = 0; i < 3; i++) {
                float kk = Mth.clamp(k * (1.2F - 0.2F * i) - i * 0.06F, 0F, 1F);
                if (kk <= 0F || kk >= 1F) continue;
                TwistedFxClient.decal(pose, buffers, cam, TwistedFxClient.shock(), base.add(0, 0.12 + i * 0.01, 0), 1 + 13 * kk, 0, TwistedFxClient.argb(0.9F * (1F - kk), i == 0 ? 0xCFEAFF : TwistedFxClient.TEAL));
            }
            TwistedFxClient.flare(pose, buffers, cam, TwistedFxClient.soul(k), base.add(0, 2.5, 0), 7F, 0F, TwistedFxClient.argb(1F - k, 0xCFEAFF));
        }
        // its stand: rings where it comes up
        if (time >= w.stood - 4 && time < w.stood + 20) {
            float k = (time - (w.stood - 4)) / 24F;
            TwistedFxClient.decal(pose, buffers, cam, TwistedFxClient.shock(), base.add(0, 0.12, 0), 1 + 16 * k, 0, TwistedFxClient.argb(0.8F * (1F - k), TwistedFxClient.PALE));
        }
    }
}
