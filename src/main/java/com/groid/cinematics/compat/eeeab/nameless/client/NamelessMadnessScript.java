package com.groid.cinematics.compat.eeeab.nameless.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.nameless.NamelessBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.eeeab.nameless.client.NamelessArt.*;

/**
 * The Nameless Guardian: <b>its madness</b> (the first). See {@link NamelessBeats.Madness}. The core in its chest overloads: light
 * breaks out through the seams of its plating, its frame shakes, its sparks spray off it; then its own roar, and the light bursts out of
 * it (the roar's own shove throws everyone back).
 */
public final class NamelessMadnessScript implements CineScript {
    private static final String E = "eeeabsmobs:", CREAK = E + "entity.nameless_guardian.creak", WHINE = E + "entity.nameless_guardian.accumulating",
            HURT = E + "entity.nameless_guardian.hurt", AXE = E + "giant_axe_hit";

    private final NamelessBeats.Madness w = new NamelessBeats.Madness();
    private Vec3 base = Vec3.ZERO;
    private double height = 3.74;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof EntityNamelessGuardian e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    private Vec3 core() {
        return pt(0.8, 0, 2.6);
    }

    /** How hard the light is breaking out of it: building to the roar, gone after the blast. */
    private float overload(float time) {
        return Math.max(ramp(time, 0, w.roar) * 0.85F, ramp(time, w.roar + 8, w.blast)) * (1F - ramp(time, w.blast + 4, w.blast + 30));
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        float shakeK = overload(t);
        RandomSource rs = RandomSource.create(t * 17L);
        Vec3 jit = new Vec3((rs.nextFloat() - 0.5) * 0.12 * shakeK, (rs.nextFloat() - 0.5) * 0.12 * shakeK, 0);
        if (t < w.surge) {
            // round its chest as the light breaks out of it
            double k = ramp(t, 0, w.surge);
            double ang = Math.toRadians(-40 + 60 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(6.5 - 1.5 * k)).add(0, 2.1, 0).add(jit), core(), 48, t <= 0);
        }
        if (t < w.roar + 20) {
            // in on the core, white-hot
            double k = ramp(t, w.surge, w.roar + 20);
            Vec3 cc = core();
            return new Shot(cc.add(front.scale(4.2 - 1.6 * k)).add(side.scale(-0.6)).add(0, -0.4, 0).add(jit), cc, 44 - 10 * (float) k, t == w.surge);
        }
        if (t < w.blast + 10) {
            // pulled back fast and low for the roar
            double k = ramp(t, w.roar + 20, w.blast);
            double hit = Math.max(0, 1 - Math.abs(t - w.blast) / 10.0);
            Vec3 eye = pt(6 + 7 * k, 1.2, 0.6 + 0.4 * k).add((rs.nextFloat() - 0.5) * 0.6 * hit, (rs.nextFloat() - 0.5) * 0.6 * hit, 0);
            return new Shot(eye, base.add(0, height * 0.6, 0), 58 + 6 * (float) k, t == w.roar + 20);
        }
        // mad: low, slowly round under the title
        double k = ramp(t, w.blast + 10, w.end);
        double ang = Math.toRadians(25 - 45 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(10 - 1.5 * k)).add(0, 0.6 + 0.8 * k, 0), base.add(0, height * 0.6, 0), 60, t == w.blast + 10);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        float k = overload(t);
        // its sparks spraying off it, more and more
        for (int i = 0; i < (int) (k * 4); i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * 1.8, 1 + rnd.nextDouble() * (height - 1), (rnd.nextDouble() - 0.5) * 1.8);
            Vec3 v = at.subtract(base.add(0, at.y - base.y, 0)).normalize().scale(0.15 + rnd.nextFloat() * 0.2).add(0, 0.05 + rnd.nextFloat() * 0.15, 0);
            Ember.drift(at, v, SPARKS[rnd.nextInt(SPARKS.length)], 14 + rnd.nextInt(10), 0.2F, rnd.nextBoolean() ? BLUE : WHITE, 1F);
        }
        if (t < w.roar && t % 9 == 0) CineFx.shake(base, 30, 0.05F + 0.2F * k, 8);
        if (t == 2) CineSound.at(HURT, core(), 3F, 0.5F);
        if (t == w.crack || t == w.crack + 11 || t == w.surge - 7) {
            CineSound.at(CREAK, base.add(0, 2, 0), 3F, 0.5F + rnd.nextFloat() * 0.2F);
            CineSound.at("minecraft:block.glass.break", core(), 1.2F, 0.5F + rnd.nextFloat() * 0.2F);
        }
        if (t == w.surge) {
            CineSound.at(WHINE, core(), 3F, 2.5F);
            CineSound.at("minecraft:block.beacon.power_select", core(), 3F, 1.5F);
        }
        if (t > w.surge && t < w.roar && t % 6 == 0) CineSound.at("minecraft:block.amethyst_block.resonate", core(), 2F, 0.8F + ramp(t, w.surge, w.roar));
        if (t == w.roar) CineFx.flash(PALE, 0.2F, 0.08F);
        if (t == w.blast) {
            CineFx.shake(base, 90, 1.1F, 36);
            CineFx.blur(6F);
            CineFx.flash(WHITE, 0.6F, 0.05F);
            CineSound.at(AXE, base, 6F, 0.3F);
            CineSound.at("minecraft:entity.generic.explode", base, 4F, 0.5F);
        }
        if (t > w.blast && t < w.blast + 24 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.blast) / 24F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.nameless.madness"),
                    Component.translatable("cine.groidcinematics.nameless.madness.sub"), WHITE, BLUE, 14, 60, 26, 3.8F));
            CineSound.sting();
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        float k = overload(time);
        Vec3 cc = core();
        if (k > 0.01F) {
            float pulse = 0.85F + 0.15F * Mth.sin(time * (0.6F + 1.4F * k));
            flare(pose, buffers, cam, GLOW, cc, (0.6F + 1.2F * k) * pulse, 0F, argb(0.65F * k, BLUE));
            flare(pose, buffers, cam, ORB, cc, (0.2F + 0.35F * k) * pulse, 0F, argb(Math.min(1F, 0.4F + k), WHITE));
            flare(pose, buffers, cam, FLASH, cc, 1.0F + 1.6F * k, time * 0.05F, argb(0.45F * k, PALE));
            rays(pose, buffers, cam, time, k);
            decal(pose, buffers, cam, RADIAL, base.add(0, 0.06, 0), 3 + 3 * k, 0, argb(0.35F * k, DEEP));
            decal(pose, buffers, cam, RING, base.add(0, 0.07, 0), 2.5 + 2.5 * k, time * 0.02, argb(0.6F * k * pulse, BLUE));
        }
        // the roar bursts out of it
        for (int i = 0; i < 4; i++) shock(pose, buffers, cam, base, time - (w.blast + i * 4), 1.1F, i == 0 ? WHITE : BLUE);
        float since = time - w.blast;
        if (since >= 0 && since < 26) {
            float a = 1F - since / 26F;
            column(pose, buffers, cam, base.add(0, 0.05, 0), 6 + since * 0.6, 2.2 + since * 0.12, argb(0.45F * a, BLUE));
            flare(pose, buffers, cam, FLASH, cc, 6F * a, since * 0.04F, argb(0.8F * a, WHITE));
        }
    }

    /** Light breaking out through its seams: rays from its body, flickering, more and longer as it builds. */
    private void rays(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float k) {
        RandomSource r = RandomSource.create((long) (time / 2) * 131 + 7);
        int n = 2 + (int) (10 * k);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < n; i++) {
            Vec3 from = base.add((r.nextDouble() - 0.5) * 1.2, 1.2 + r.nextDouble() * (height - 1.4), (r.nextDouble() - 0.5) * 1.2).add(front.scale(0.3));
            Vec3 dir = from.subtract(base.add(0, from.y - base.y, 0)).normalize().add((r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.3) * 0.6, (r.nextDouble() - 0.5) * 0.6).normalize();
            Vec3 to = from.add(dir.scale(0.6 + r.nextDouble() * 1.6 * k));
            com.groid.cinematics.compat.eeeab.realm.client.RealmFxClient.ribbon(g, pose, cam, from, to, 0.08 + 0.1 * k, argb(0.75F * k, WHITE), argb(0F, BLUE));
            com.groid.cinematics.compat.eeeab.realm.client.RealmFxClient.ribbon(g, pose, cam, from, to, 0.35 + 0.3 * k, argb(0.22F * k, BLUE), argb(0F, BLUE));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        return new Fog(0.35F, 40, 0.05F, 0.06F, 0.08F, 8);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
