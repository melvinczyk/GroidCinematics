package com.groid.cinematics.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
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
 * The Tremorzilla, the Ultimate kaiju of the toxic deep: <b>the Kaiju Rises</b>, <b>Ultra</b> (half health) and <b>the Kaiju
 * Falls</b>. See {@link TremorBeats}. It never speaks: it is revealed. A green storm and lightning, the ground lit from
 * under; its spines charged until they burn; its core running away into a meltdown. Its body is the mod's own, in the mod's
 * own roars; the light around it is radiation green.
 */
public final class TremorScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final int RAD = 0x5CFF3A, HOT = 0xC8FF8A, CORE = 0xEFFFD8, STORM = 0x1E3A14, BOLT = 0xD8FFC0;
    private static final int[] STRIKES = {48, 64, 78, 90, 100, 106, 112};

    private final TremorBeats.Kind kind;
    private final TremorBeats.Wake w = new TremorBeats.Wake();
    private final TremorBeats.Ultra u = new TremorBeats.Ultra();
    private final TremorBeats.Death d = new TremorBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 head = Vec3.ZERO;
    private double height = 20, width = 10;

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

    private void track(SceneCtx c) {
        front = c.front;
        side = c.right;
        base = c.anchor;
        if (c.subject() instanceof TremorzillaEntity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(8, e.getBbHeight());
            width = Math.max(4, e.getBbWidth());
        }
        head = base.add(0, height * 0.9, 0).add(front.scale(width * 0.5));
    }

    private Vec3 pt(double f, double rt, double up) {
        return base.add(front.scale(f)).add(side.scale(rt)).add(0, up, 0);
    }

    private Vec3 orbit(double deg, double r, double up) {
        double a = Math.toRadians(deg);
        return base.add(front.scale(Math.cos(a) * r)).add(side.scale(Math.sin(a) * r)).add(0, up, 0);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        return switch (kind) {
            case WAKE -> wakeShot(t);
            case ULTRA -> ultraShot(t);
            case DEATH -> deathShot(t);
        };
    }

    private Shot wakeShot(int t) {
        double h = height;
        if (t < w.strike) {
            // the empty place under a green storm, from high and far; a slow crane down
            double k = ramp(t, 0, w.strike);
            return new Shot(pt(2.6 * h - 0.5 * h * k, -1.1 * h, 1.4 * h - 0.6 * h * k), base.add(0, 0.2 * h, 0), 64, t <= 0).asFree();
        }
        if (t < w.reveal) {
            // low, circling the spot as the lightning comes down into it
            double k = ramp(t, w.strike, w.reveal);
            return new Shot(orbit(-60 + 100 * k, 1.7 * h, 1.6), base.add(0, 0.35 * h, 0), 70 - 8 * (float) k, (float) (3 * Math.sin(t * 0.13)), t == w.strike).asFree();
        }
        if (t < w.roar) {
            // the flash, and it is there: at its feet, looking up the whole height of it
            double k = ramp(t, w.reveal, w.roar);
            return new Shot(pt(1.1 * h - 0.1 * h * k, 0.45 * h, 1.0), head, 74 - 6 * (float) k, t == w.reveal).asFree();
        }
        int ro = t - w.roar;
        if (ro < 22) {
            // the face as the jaw opens, pushed in hard
            double k = ramp(ro, 0, 22);
            return new Shot(head.add(front.scale(0.75 * h - 0.25 * h * k)).add(side.scale(0.18 * h)).add(0, -0.08 * h, 0), head, 50 - 10 * (float) k, (float) (-4 * (1 - k)), ro == 0).asFree();
        }
        if (ro < TremorBeats.ROAR) {
            // the whole of it against the storm, pulled back as the roar goes on
            double k = ramp(ro, 22, TremorBeats.ROAR);
            return new Shot(pt(2.8 * h + 0.8 * h * k, 1.3 * h - 0.3 * h * k, 0.3 * h + 0.1 * h * k), base.add(0, 0.55 * h, 0), 58 - 4 * (float) k, ro == 22).asFree();
        }
        double k = ramp(t, w.roar + TremorBeats.ROAR, w.end);
        return new Shot(orbit(30 + 60 * k, 2.0 * h + 0.4 * h * k, 0.4 * h + 0.4 * h * k), base.add(0, 0.5 * h, 0), 58, ro == TremorBeats.ROAR).asFree();
    }

    private Shot ultraShot(int t) {
        double h = height;
        if (t < u.charge + 20) {
            // a slow creep at ground level; it stands dead still
            double k = ramp(t, 0, u.charge + 20);
            return new Shot(pt(2.6 * h - 0.3 * h * k, 1.0 * h, 1.0), head.add(0, -0.3 * h, 0), 54, t <= 0).asFree();
        }
        if (t < u.full) {
            // round behind it along the spines as they light, one after another
            double k = ramp(t, u.charge + 20, u.full);
            return new Shot(orbit(150 - 80 * k, 1.8 * h, 0.75 * h), base.add(0, 0.6 * h, 0), 60, t == u.charge + 20).asFree();
        }
        if (t < u.roar) {
            // the push at the head as the charge completes
            double k = ramp(t, u.full, u.roar);
            return new Shot(head.add(front.scale(1.2 * h - 0.4 * h * k)).add(side.scale(-0.3 * h)), head, 52 - 8 * (float) k, t == u.full).asFree();
        }
        int ro = t - u.roar;
        if (ro < 22) {
            // below the jaw, looking up into the roar
            double k = ramp(ro, 0, 22);
            return new Shot(head.add(front.scale(0.6 * h)).add(side.scale(0.12 * h)).add(0, -0.6 * h, 0), head.add(0, 0.05 * h * k, 0), 70 - 12 * (float) k, (float) (-6 * (1 - k)), ro == 0).asFree();
        }
        if (ro < TremorBeats.ROAR) {
            // side-on, the whole burning length of it
            double k = ramp(ro, 22, TremorBeats.ROAR);
            return new Shot(pt(0.1 * h, 1.9 * h + 0.3 * h * k, 0.45 * h), base.add(0, 0.5 * h, 0), 62 - 4 * (float) k, ro == 22).asFree();
        }
        double k = ramp(t, u.roar + TremorBeats.ROAR, u.end);
        return new Shot(orbit(-20 + 40 * k, 2.8 * h + 0.5 * h * k, 0.2 * h + 0.35 * h * k), base.add(0, 0.55 * h, 0), 58, ro == TremorBeats.ROAR).asFree();
    }

    private Shot deathShot(int t) {
        double h = height;
        if (t < 44) {
            // three-quarter front, low: it goes over
            double k = ramp(t, 0, 44);
            return new Shot(pt(1.4 * h - 0.1 * h * k, 0.9 * h - 0.2 * h * k, 0.2 * h), base.add(0, 0.45 * h * (1 - 0.5 * k), 0), 58, t <= 0).asFree();
        }
        if (t < d.core) {
            // close along the fallen body, the light in it gone wrong
            double k = ramp(t, 44, d.core);
            return new Shot(pt(0.9 * h, -0.9 * h + 0.3 * h * k, 0.3 * h), base.add(0, 0.15 * h, 0), 52 - 6 * (float) k, t == 44).asFree();
        }
        if (t < d.melt) {
            // from above, the core running away, the crane rising and rising
            double k = ramp(t, d.core, d.melt);
            RandomSource n = RandomSource.create(t * 13L);
            double j = 0.25 * k;
            return new Shot(pt(0.9 * h, 1.0 * h, 1.2 * h + 0.6 * h * k).add((n.nextFloat() - 0.5) * j, (n.nextFloat() - 0.5) * j, 0), base.add(0, 0.1 * h, 0), 62 + 6 * (float) k, t == d.core).asFree();
        }
        // far out: the meltdown standing over where it fell
        double k = ramp(t, d.melt, d.end);
        return new Shot(pt(4.0 * h + 0.6 * h * k, 1.4 * h, 0.7 * h + 0.5 * h * k), base.add(0, 0.6 * h + 0.5 * h * k, 0), 60, t == d.melt).asFree();
    }

    // ------------------------------------------------------------------ cues

    private static String snd(String id) {
        return "alexscaves:tremorzilla_" + id;
    }

    private void glowMotes(RandomSource rnd, int n, double spread, double up) {
        for (int i = 0; i < n; i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * up, (rnd.nextDouble() - 0.5) * spread);
            Ember.drift(at, new Vec3((rnd.nextDouble() - 0.5) * 0.03, 0.03 + rnd.nextDouble() * 0.05, (rnd.nextDouble() - 0.5) * 0.03),
                    "minecraft:generic_" + rnd.nextInt(8), 40 + rnd.nextInt(30), 0.3F + rnd.nextFloat() * 0.3F, rnd.nextInt(3) == 0 ? HOT : RAD, 0.8F);
        }
    }

    private void burst(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, s = 0.3 + 0.7 * rnd.nextDouble();
            Vec3 v = new Vec3(Math.cos(a) * s, 0.2 + rnd.nextDouble() * 0.6, Math.sin(a) * s).scale(speed);
            Ember.drift(at, v, "minecraft:generic_" + rnd.nextInt(8), 30 + rnd.nextInt(30), 0.4F + rnd.nextFloat() * 0.4F, rnd.nextBoolean() ? rgb : HOT, 1F);
        }
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        switch (kind) {
            case WAKE -> wakeCues(t, rnd);
            case ULTRA -> ultraCues(t, rnd);
            case DEATH -> deathCues(t, rnd);
        }
    }

    private void wakeCues(int t, RandomSource rnd) {
        float storm = ramp(t, 0, 50);
        CineFx.tint(0x2A6A10, 0.06F + 0.1F * storm);
        glowMotes(rnd, 1 + (int) (4 * storm), 2.5 * height, 0.6 * height);
        if (t == 0) {
            CineSound.flat("minecraft:weather.rain", 0.7F, 0.6F);
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
        }
        if (t < w.strike && t % 22 == 6) CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.5F);
        if (t < w.reveal && t % 14 == 2) CineSound.flat("minecraft:block.beacon.ambient", 0.4F + 0.5F * ramp(t, 0, w.reveal), 0.5F);
        for (int s : STRIKES) {
            if (t != s) continue;
            CineFx.flash(BOLT, 0.35F + 0.25F * ramp(t, w.strike, w.reveal), 0.08F);
            CineFx.shake(base, 120, 0.4F, 12);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.6F + rnd.nextFloat() * 0.3F);
            CineSound.at("minecraft:entity.lightning_bolt.impact", base, 6F, 0.6F);
            burst(rnd, base.add(0, 0.5, 0), 30, 0.6, RAD);
        }
        if (t >= w.strike && t < w.reveal && t % 6 == 0) CineFx.shake(base, 100, 0.1F + 0.3F * ramp(t, w.strike, w.reveal), 8);
        if (t == w.reveal) {
            CineFx.flash(CORE, 0.9F, 0.05F);
            CineFx.shake(base, 140, 1.2F, 50);
            CineFx.blur(6F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.35F);
            CineSound.at(snd("stomp"), base, 10F, 0.6F);
            burst(rnd, base.add(0, 1, 0), 140, 1.4, RAD);
        }
        if (t == w.roar) {
            CineSound.at(snd("roar"), head, 12F, 0.85F);
            CineFx.shake(base, 140, 1.2F, 60);
            CineFx.blur(5F);
        }
        if (t > w.roar && t < w.roar + 50 && t % 2 == 0) {
            CineFx.shake(base, 140, 0.25F, 6);
            glowMotes(rnd, 6, 1.5 * height, height);
        }
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor.wake"), Component.translatable("cine.groidcinematics.tremor.wake.sub"),
                    0xE8FFD8, RAD, 20, 70, 36, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.3F);
        }
    }

    private void ultraCues(int t, RandomSource rnd) {
        float charge = ramp(t, u.charge, u.full);
        CineFx.tint(0x2A6A10, 0.08F + 0.1F * charge);
        if (t < u.roar && t % 14 == 4) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.6F + 0.5F * charge, 0.5F + 0.3F * charge);
            CineFx.shake(base, 100, 0.06F + 0.25F * charge, 8);
        }
        if (t == u.charge) CineSound.at(snd("charge_normal"), head, 10F, 0.8F);
        if (t > u.charge && t < u.full && t % 2 == 0) glowMotes(rnd, 2 + (int) (6 * charge), width * 1.2, height);
        if (t == u.full) {
            CineSound.at(snd("charge_complete"), head, 12F, 0.8F);
            CineFx.flash(HOT, 0.45F, 0.06F);
            CineFx.blur(4F);
        }
        if (t == u.roar) {
            CineSound.at(snd("roar"), head, 12F, 0.7F);
            CineFx.shake(base, 150, 1.4F, 60);
            CineFx.flash(RAD, 0.35F, 0.05F);
            burst(rnd, head, 70, 0.9, RAD);
        }
        if (t > u.roar && t < u.roar + TremorBeats.ROAR && t % 2 == 0) CineFx.shake(base, 140, 0.35F, 6);
        if (t == u.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor.ultra"), Component.translatable("cine.groidcinematics.tremor.ultra.sub"),
                    0xFFF6B0, 0xFFE040, 16, 56, 30, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.6F, 0.28F);
        }
    }

    private void deathCues(int t, RandomSource rnd) {
        float melt = ramp(t, d.core, d.melt);
        CineFx.tint(0x2A6A10, 0.06F + 0.14F * melt * (1F - ramp(t, d.melt + 30, d.end)));
        if (t == 0) {
            CineSound.at(snd("death"), base, 12F, 0.8F);
            CineFx.shake(base, 120, 0.5F, 30);
        }
        if (t == 22) {
            // it hits the ground
            CineSound.at(snd("stomp"), base, 12F, 0.5F);
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.4F);
            CineFx.shake(base, 150, 1.1F, 40);
            burst(rnd, base.add(0, 0.5, 0), 60, 0.8, 0x6A6A60);
        }
        if (t >= d.core && t < d.melt) {
            if (t % 3 == 0) glowMotes(rnd, 2 + (int) (8 * melt), width * 1.4, height * 0.5);
            if (t % 10 == 0) CineSound.flat("minecraft:block.beacon.ambient", 0.5F + 0.5F * melt, 0.5F + 0.8F * melt);
            if (t % 5 == 0) CineFx.shake(base, 120, 0.05F + 0.35F * melt, 6);
        }
        if (t == d.melt) {
            CineFx.flash(CORE, 1F, 0.03F);
            CineFx.shake(base, 200, 1.6F, 80);
            CineFx.blur(8F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.25F);
            CineSound.flat("alexscaves:nuclear_explosion", 1F, 0.8F);
            burst(rnd, base.add(0, 1, 0), 200, 1.8, RAD);
        }
        if (t > d.melt && t % 3 == 0) glowMotes(rnd, 6, 2 * height, 1.5 * height);
        if (t == d.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor.death"), Component.translatable("cine.groidcinematics.tremor.death.sub"),
                    0xE8FFD8, RAD, 18, 64, 34, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.6F, 0.3F);
        }
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        switch (kind) {
            case WAKE -> {
                groundGlow(pose, buffers, cam, time, ramp(time, w.strike, w.reveal) * (1F - 0.7F * ramp(time, w.roar, w.end)));
                for (int s : STRIKES) bolt(pose, buffers, cam, time - s, s);
                shock(pose, buffers, cam, time - w.reveal, 2.4F, RAD);
                shock(pose, buffers, cam, time - w.roar, 2.0F, HOT);
            }
            case ULTRA -> {
                float k = ramp(time, u.charge, u.full) * (1F - 0.4F * ramp(time, u.roar + 40, u.end));
                float pulse = 0.8F + 0.2F * Mth.sin(time * 0.7F);
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.55, 0).subtract(front.scale(width * 0.2)), (float) height * 0.9F, 0F, argb(0.3F * k * pulse, RAD));
                flare(pose, buffers, cam, GLOW, head, (float) height * 0.4F, 0F, argb(0.35F * k * pulse, HOT));
                shock(pose, buffers, cam, time - u.roar, 2.4F, 0xFFE040);
            }
            case DEATH -> {
                float k = ramp(time, d.core, d.melt);
                float pulse = 0.7F + 0.3F * Mth.sin(time * (0.3F + 0.9F * k));
                flare(pose, buffers, cam, GLOW, base.add(0, height * 0.2, 0), (float) height * (0.4F + 0.8F * k), 0F, argb(0.45F * k * pulse * (1F - ramp(time, d.melt, d.melt + 6)), RAD));
                meltdown(pose, buffers, cam, time);
                shock(pose, buffers, cam, time - d.melt, 3.2F, CORE);
                shock(pose, buffers, cam, time - d.melt - 8, 2.6F, RAD);
            }
        }
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float rad, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, rad, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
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
        double top = height * 3.5;
        int segs = 14;
        Vec3 off = side.scale((rs.nextDouble() - 0.5) * width).add(front.scale((rs.nextDouble() - 0.5) * width * 0.6));
        Vec3 prev = base.add(off.scale(0.2)).add(0, top, 0);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int s = 1; s <= segs; s++) {
            double f = (double) s / segs;
            Vec3 next = base.add(off.scale(0.2 * (1 - f))).add(0, top * (1 - f), 0)
                    .add((rs.nextDouble() - 0.5) * 2.5 * (1 - f), 0, (rs.nextDouble() - 0.5) * 2.5 * (1 - f));
            Draw.strip(vc, pose, cam, prev, next, 1.6, argb(0.25F * a, RAD), argb(0.25F * a, RAD));
            Draw.strip(vc, pose, cam, prev, next, 0.45, argb(0.95F * a, BOLT), argb(0.95F * a, BOLT));
            prev = next;
        }
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, 1, 0), (float) width * 1.5F, 0F, argb(0.7F * a, BOLT));
    }

    /** The core let go: a column of green light out of the body and a cloud of it standing over the place. */
    private void meltdown(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, d.melt, d.melt + 30) * (1F - ramp(time, d.end - 40, d.end));
        if (k <= 0.01F) return;
        float rise = ramp(time, d.melt, d.end);
        double colH = height * (1 + 2.5 * rise);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 foot = base.add(0, 0.5, 0), top = base.add(0, colH, 0);
        double wd = width * 0.35;
        int bot = argb(0.7F * k, HOT), tp = argb(0.15F * k, RAD);
        Draw.quad(vc, pose, cam, foot.add(side.scale(wd)), foot.subtract(side.scale(wd)), top.subtract(side.scale(wd * 0.6)), top.add(side.scale(wd * 0.6)), bot, bot, tp, tp);
        Draw.quad(vc, pose, cam, foot.add(front.scale(wd)), foot.subtract(front.scale(wd)), top.subtract(front.scale(wd * 0.6)), top.add(front.scale(wd * 0.6)), bot, bot, tp, tp);
        buffers.endBatch(CineRenderTypes.glow());
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.3F);
        flare(pose, buffers, cam, GLOW, top, (float) (height * (0.8 + 1.2 * rise)), 0F, argb(0.5F * k * pulse, RAD));
        flare(pose, buffers, cam, FLARE, top, (float) (height * 0.5 * k), time * 0.01F, argb(0.6F * k, CORE));
        flare(pose, buffers, cam, GLOW, foot, (float) (height * 1.6), 0F, argb(0.35F * k, RAD));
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
            case ULTRA -> 0.3F;
            case DEATH -> 0.25F + 0.2F * ramp(time, d.core, d.melt) * (1F - ramp(time, d.melt + 30, d.end));
        };
        return new Fog(k, 160, ((STORM >> 16) & 255) / 255F, ((STORM >> 8) & 255) / 255F, (STORM & 255) / 255F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
