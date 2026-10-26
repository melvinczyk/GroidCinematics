package com.groid.cinematics.compat.eeeab.nameless.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.nameless.NamelessBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.eeeab.nameless.client.NamelessArt.*;

/**
 * The Nameless Guardian: <b>its death</b>. See {@link NamelessBeats.Death}. Over its own death: the light going out of its plating
 * while the core in its chest builds white; the blast (its own, at 50) and ours over it, rings racing out, a column of light; then the
 * smoke rolling off what is left (its axe and its core, its own drops, in the ash), its sparks dying, its rune ring flickering out.
 */
public final class NamelessDeathScript implements CineScript {
    private static final String E = "eeeabsmobs:", CREAK = E + "entity.nameless_guardian.creak", WHINE_END = E + "entity.nameless_guardian.accumulating_end",
            AXE = E + "giant_axe_hit";

    private final NamelessBeats.Death w = new NamelessBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private double height = 3.74;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private boolean fixed;

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        if (!fixed) base = c.anchor;
        // where it fell (it is gone after the blast: the scene stays where it was)
        if (c.subject() instanceof EntityNamelessGuardian e && !e.isRemoved() && c.t() < w.blast) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
            fixed = true;
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    private Vec3 core() {
        return pt(0.8, 0, 2.6);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.build) {
            // its last: three-quarter, at its height
            double k = ramp(t, 0, w.build);
            double ang = Math.toRadians(35 - 15 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(8 - k)).add(0, 2.2, 0), base.add(0, 2.2, 0), 52, t <= 0);
        }
        if (t < w.blast - 4) {
            // in on the core, building white
            double k = ramp(t, w.build, w.blast - 4);
            Vec3 cc = core();
            return new Shot(cc.add(front.scale(7 - 1.5 * k)).add(side.scale(2)).add(0, -0.6, 0), cc, 48 - 6 * (float) k, t == w.build);
        }
        if (t < w.settle) {
            // thrown back by the blast, wide and low
            double k = ramp(t, w.blast - 4, w.settle);
            double hit = Math.max(0, 1 - Math.abs(t - w.blast) / 12.0);
            RandomSource rs = RandomSource.create(t * 19L);
            Vec3 eye = pt(8 + 6 * k, -2, 1.0 + 0.8 * k).add((rs.nextFloat() - 0.5) * 0.8 * hit, (rs.nextFloat() - 0.5) * 0.8 * hit, 0);
            return new Shot(eye, base.add(0, 2.5 - 1.2 * k, 0), 60, t == w.blast - 4);
        }
        // the smoke clearing on what is left: down to the floor, on the ash where it stood
        double k = ramp(t, w.settle, w.end);
        double ang = Math.toRadians(-20 + 50 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(9 - 4 * k)).add(0, 3.2 - 2.4 * k, 0), base.add(0, 0.5, 0), 56 - 6 * (float) k, t == w.settle);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (t == 2) CineSound.at(CREAK, base.add(0, 2, 0), 3F, 0.45F);
        if (t == w.build + 10) CineSound.at(CREAK, base.add(0, 2, 0), 3F, 0.4F);
        if (t > w.build && t < w.blast && t % 5 == 0) CineSound.at("minecraft:block.amethyst_block.resonate", core(), 2F, 0.8F + ramp(t, w.build, w.blast) * 1.2F);
        if (t == w.blast - 6) CineSound.at(WHINE_END, core(), 3F, 2.8F);
        if (t == w.blast) {
            CineFx.flash(WHITE, 0.85F, 0.035F);
            CineFx.shake(base, 90, 1.3F, 40);
            CineFx.blur(7F);
            CineSound.at(AXE, base, 6F, 0.25F);
            CineSound.at("minecraft:entity.generic.explode", base, 5F, 0.45F);
            CineSound.at("minecraft:block.beacon.deactivate", base, 4F, 0.5F);
            // its sparks thrown out of it
            for (int i = 0; i < 40; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                Vec3 v = new Vec3(Math.cos(a) * (0.2 + rnd.nextFloat() * 0.5), 0.1 + rnd.nextFloat() * 0.5, Math.sin(a) * (0.2 + rnd.nextFloat() * 0.5));
                Ember.drift(core(), v, SPARKS[rnd.nextInt(SPARKS.length)], 30 + rnd.nextInt(30), 0.25F, rnd.nextBoolean() ? BLUE : WHITE, 1F);
            }
        }
        if (t > w.blast && t < w.blast + 24 && t % 3 == 0) CineFx.blur(3.5F * (1F - (t - w.blast) / 24F));
        // smoke rolling up off where it stood, thinning
        if (t >= w.blast) {
            float k = 1F - ramp(t, w.blast, w.end);
            for (int i = 0; i < 1 + (int) (3 * k); i++) {
                Vec3 at = base.add((rnd.nextDouble() - 0.5) * 3, 0.2 + rnd.nextDouble() * 1.5, (rnd.nextDouble() - 0.5) * 3);
                Ember.drift(at, new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.04 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.03), "minecraft:big_smoke_" + rnd.nextInt(12),
                        50 + rnd.nextInt(40), 0.9F + rnd.nextFloat() * 0.8F, ASH, 0.45F * k + 0.1F);
            }
            // its last sparks, here and there in the ash
            if (t < w.dark && rnd.nextInt(3) == 0) {
                Vec3 at = base.add((rnd.nextDouble() - 0.5) * 4, 0.15, (rnd.nextDouble() - 0.5) * 4);
                Ember.drift(at, new Vec3(0, 0.03 + rnd.nextFloat() * 0.05, 0), SPARKS[rnd.nextInt(SPARKS.length)], 14 + rnd.nextInt(10), 0.15F, BLUE, 1F);
                if (rnd.nextInt(4) == 0) CineSound.at("minecraft:block.fire.extinguish", at, 0.6F, 1.5F + rnd.nextFloat() * 0.4F);
            }
        }
        if (t == w.dark) CineSound.at("minecraft:block.beacon.deactivate", base, 2F, 0.7F);
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.nameless.death"),
                    Component.translatable("cine.groidcinematics.nameless.death.sub"), PALE, BLUE, 20, 70, 34, 3.8F));
            CineSound.sting();
        }
        if (t == w.end - 30) CineFx.fade(1F, 0.04F);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        Vec3 cc = core();
        // the core building white in its chest
        float build = ramp(time, 6, w.blast) * (1F - ramp(time, w.blast, w.blast + 3));
        if (build > 0.01F) {
            float pulse = 0.8F + 0.2F * Mth.sin(time * (0.5F + 2F * build));
            flare(pose, buffers, cam, GLOW, cc, (0.5F + 1.3F * build) * pulse, 0F, argb(0.7F * build, BLUE));
            flare(pose, buffers, cam, ORB, cc, (0.2F + 0.4F * build) * pulse, 0F, argb(Math.min(1F, 0.3F + build), WHITE));
            flare(pose, buffers, cam, FLASH, cc, 0.9F + 1.5F * build, time * 0.06F, argb(0.5F * build, PALE));
        }
        // the blast
        float since = time - w.blast;
        if (since >= 0 && since < 30) {
            float a = 1F - since / 30F;
            flare(pose, buffers, cam, GLOW, cc, 4F + since * 0.5F, 0F, argb(0.8F * a, BLUE));
            flare(pose, buffers, cam, FLASH, cc, 8F * a, since * 0.05F, argb(0.9F * a, WHITE));
            column(pose, buffers, cam, base.add(0, 0.05, 0), 8 + since * 0.8, 2.5 + since * 0.1, argb(0.5F * a, BLUE));
            decal(pose, buffers, cam, CRIT, base.add(0, 0.1, 0), 2 + since * 0.35, since * 0.03, argb(0.7F * a * a, PALE));
        }
        for (int i = 0; i < 4; i++) shock(pose, buffers, cam, base, since - i * 5, 1.2F, i == 0 ? WHITE : BLUE);
        // its rune ring under the ash: flickering, then out
        float ring = ramp(time, w.blast + 6, w.settle) * (1F - ramp(time, w.dark - 10, w.dark));
        if (ring > 0.01F) {
            float flick = Mth.sin(time * 1.9F) > -0.2F ? 1F : 0.3F;
            decal(pose, buffers, cam, RING, base.add(0, 0.05, 0), 4.5, time * 0.004, argb(0.6F * ring * flick, BLUE));
            decal(pose, buffers, cam, RADIAL, base.add(0, 0.04, 0), 5, 0, argb(0.2F * ring * flick, DEEP));
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float smoke = ramp(time, w.blast, w.blast + 12) * (1F - ramp(time, w.settle, w.end));
        return new Fog(0.35F + 0.3F * smoke, 34, 0.08F, 0.08F, 0.09F, 5);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
    }
}
