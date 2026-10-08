package com.groid.cinematics.roaring.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.roaring.RoaringBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>Aura</b>, as {@link RoaringBeats.Aura} lays it out: the Knight in its own {@code aura_farm} pose, filmed like it knows it.
 * <pre>
 *  feet    black; the camera low at its feet, a red ring of its power drawn on the floor, dark rising off the stone
 *  orbit   a slow orbit at the waist; the dark pours up and spirals; the ring widens, a second ring turns the other way
 *  face    in on the face: the eye, the pulse, the shake climbing, the world drawn in
 *  burst   the white flash; a shockwave through the floor; its roar; the camera pulled wide; title
 * </pre>
 */
public final class RoaringAuraScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final float SFX = 0.8F;
    private static final int RED = 0xE0243C, WHITE = 0xFFFFFF, DARK = 0x1A0C14;

    private final RoaringBeats.Aura b = new RoaringBeats.Aura();

    // ------------------------------------------------------------------ where things are

    private static Vec3 base(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? e.position() : c.anchor;
    }

    private static double h(SceneCtx c) {
        Entity e = c.subject();
        return Math.max(e != null ? e.getBbHeight() : 3, 2.4);
    }

    /** The scene front is from it towards whoever came; it faces them. */
    private static Vec3 at(SceneCtx c, double f, double r, double u) {
        return base(c).add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static double prog(int t, int a, int z) {
        return Mth.clamp((t - a) / (double) (z - a), 0, 1);
    }

    private Vec3 head(SceneCtx c) {
        return at(c, 0.15, 0, 0.82 * h(c));
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        double H = h(c);
        Vec3 chest = at(c, 0, 0, 0.55 * H);
        if (t < b.orbit) {
            // low at its feet, looking up the length of it
            double k = smooth(prog(t, 0, b.orbit));
            return new Shot(at(c, 3.2 - 0.6 * k, -1.2 + 0.4 * k, 0.25 + 0.3 * k), at(c, 0, 0, (0.35 + 0.25 * k) * H), 62 - 8 * (float) k, (float) (3 - 3 * k), t == 0).asFree();
        }
        if (t < b.face) {
            // the orbit: half a turn at the waist, closing a little
            double k = prog(t, b.orbit, b.face);
            double a = Math.toRadians(-50 + 130 * smooth(k));
            double rad = 4.6 - 1.0 * smooth(k);
            Vec3 eye = chest.add(c.front.yRot((float) -a).scale(rad)).add(0, 0.05 * H - 0.4 + 0.5 * k, 0);
            return new Shot(eye, chest.add(0, 0.12 * H, 0), 58 - 6 * (float) k, (float) (Math.sin(k * Math.PI) * -2.5), t == b.orbit).asFree();
        }
        if (t < b.burst) {
            // in on the face, slow and shaking
            double k = smooth(prog(t, b.face, b.burst));
            Vec3 hd = head(c);
            Vec3 eye = hd.add(c.front.scale(2.4 - 1.35 * k)).add(c.right.scale(0.25 * (1 - k))).add(0, 0.1, 0);
            return new Shot(eye, hd, 50 - 18 * (float) k, 0, t == b.face).asFree();
        }
        // the burst: yanked back wide, then drifting
        double k = prog(t, b.burst, b.end);
        Vec3 eye = at(c, 7.5 + 2.5 * k, 3.2 - 2.0 * k, 1.1 + 0.5 * k);
        return new Shot(eye, at(c, 0, 0, 0.5 * H), 66 - 6 * (float) k, 0, t == b.burst).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        RandomSource rnd = c.random(t);
        Vec3 floor = base(c);
        double H = h(c);
        if (t == 0) {
            CineFx.fade(0F, 0.08F);
            CineFx.tint(DARK, 0.35F);
            CineFx.vignette(0.7F);
            CineSound.at("roaring:entity.knight.draw_power", floor, 1.6F * SFX, 0.8F);
        }
        // the dark pouring up off the stone
        if (t < b.burst) {
            double k = t / (double) b.burst;
            int n = 1 + (int) (4 * k);
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 0.5 + rnd.nextDouble() * (1.2 + 1.5 * k);
                Vec3 p = floor.add(Math.cos(a) * r, 0.05, Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, 0.05 + 0.07 * rnd.nextDouble(), 0), "minecraft:generic_" + rnd.nextInt(8), 30 + rnd.nextInt(20), 0.16F + 0.12F * (float) k, rnd.nextInt(4) == 0 ? RED : DARK, 0.85F);
            }
            if (t % 3 == 0) Ember.spiral(floor.add(Math.cos(t) * 2.6, 0.1, Math.sin(t) * 2.6), floor.add(0, 0.6 * H, 0), 1.2, 0.8 * H, "minecraft:generic_" + rnd.nextInt(8), 34, 0.1F, RED, 0.9F);
        }
        if (t == b.orbit) CineSound.at("roaring:entity.knight.charge", floor, 1.4F * SFX, 0.7F);
        if (t >= b.face && t < b.burst) {
            double k = prog(t, b.face, b.burst);
            if (t % 3 == 0) CineFx.shake(floor, 40, (float) (0.1 + 0.55 * k), 5);
            if (t % 12 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", (float) (0.6 + 0.6 * k), (float) (0.8 + 0.5 * k));
            // the world drawn in towards its head
            Vec3 hd = head(c);
            Ember.converge(hd.add((rnd.nextDouble() - 0.5) * 7, (rnd.nextDouble() - 0.3) * 4, (rnd.nextDouble() - 0.5) * 7), hd, "minecraft:generic_" + rnd.nextInt(8), 22, 0.14F, k > 0.6 ? WHITE : RED, 0.9F);
        }
        if (t == b.burst - 18) CineSound.at("roaring:entity.knight.draw_strong_power", floor, 1.8F * SFX, 1F);
        if (t == b.burst) {
            CineFx.flash(WHITE, 1F, 0.12F);
            CineFx.shake(floor, 60, 1.6F, 36);
            CineSound.at("roaring:entity.knight.roar", floor, 2.4F * SFX, 0.9F);
            CineSound.flat("minecraft:entity.generic.explode", 0.6F, 0.5F);
            for (int i = 0; i < 70; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.25 + rnd.nextDouble() * 0.5;
                Ember.drift(floor.add(0, 0.3, 0), new Vec3(Math.cos(a) * s, 0.05 + rnd.nextDouble() * 0.2, Math.sin(a) * s), "minecraft:generic_" + rnd.nextInt(8), 36, 0.16F, rnd.nextBoolean() ? RED : WHITE, 0.9F);
            }
        }
        if (t > b.burst && t < b.release && t % 2 == 0) {
            Ember.drift(floor.add((rnd.nextDouble() - 0.5) * 3, 0, (rnd.nextDouble() - 0.5) * 3), new Vec3(0, 0.1, 0), "minecraft:generic_" + rnd.nextInt(8), 30, 0.16F, rnd.nextInt(3) == 0 ? RED : DARK, 0.8F);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.roaring.title"),
                    Component.translatable("cine.groidcinematics.roaring.sub"), 0xFFFFFF, 0xE0243C, 10, 50, 20, 4F));
        }
    }

    // ------------------------------------------------------------------ the world: its power

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 floor = base(c).add(0, 0.04, 0);
        double H = h(c);
        float fadeIn = Mth.clamp(time / 24F, 0F, 1F);
        float out = 1F - Mth.clamp((time - b.release) / 30F, 0F, 1F);
        VertexConsumer f = buffers.getBuffer(CineRenderTypes.glow());
        // the rings of its power on the floor: one turning out as the scene goes on, a second under it
        float grow = Mth.clamp(time / b.burst, 0F, 1F);
        double r1 = 1.6 + 2.2 * grow;
        int a1 = Draw.argb(0.75F * fadeIn * out, 0.88F, 0.14F, 0.24F);
        Draw.ring(f, ps, cam, floor, r1 - 0.12, r1, 48, a1, a1);
        double r2 = 0.8 + 1.2 * grow;
        int a2 = Draw.argb(0.5F * fadeIn * out, 1F, 1F, 1F);
        Draw.ring(f, ps, cam, floor, r2 - 0.05, r2, 36, a2, a2);
        buffers.endBatch(CineRenderTypes.glow());
        var glowType = CineRenderTypes.additive(GLOW);
        VertexConsumer g = buffers.getBuffer(glowType);
        for (int i = 0; i < 6; i++) {
            double a = time * 0.03 * (i % 2 == 0 ? 1 : -1) + i * Math.PI / 3;
            Vec3 p = floor.add(Math.cos(a) * r1, 0.02, Math.sin(a) * r1);
            Draw.billboard(g, ps, cam, p, 0.35F, time * 0.1F, Draw.argb(0.8F * fadeIn * out, 0.9F, 0.2F, 0.3F));
        }
        // the aura: a pillar of glow behind it, brightening to the burst
        Vec3 chest = base(c).add(0, 0.55 * H, 0);
        Draw.billboard(g, ps, cam, chest, (float) (H * (0.9 + 1.6 * grow)), time * 0.01F, Draw.argb((0.12F + 0.25F * grow) * out, 0.85F, 0.1F, 0.2F));
        if (time >= b.face) {
            // the eye
            float k = Mth.clamp((time - b.face) / (float) (b.burst - b.face), 0F, 1F);
            Vec3 eye = head(c).add(c.front.scale(0.5));
            float pulse = 0.6F + 0.4F * Mth.sin(time * 0.7F);
            Draw.billboard(g, ps, cam, eye, (0.25F + 0.6F * k) * pulse, 0F, Draw.argb(0.9F * out, 1F, 0.35F, 0.4F));
            Draw.billboard(g, ps, cam, eye, 0.12F + 0.18F * k, 0F, Draw.argb(1F * out, 1F, 1F, 1F));
        }
        if (time >= b.burst) {
            // the shockwave: a ring out along the floor
            float sk = (time - b.burst) / 26F;
            if (sk < 1F) {
                double r = 1.5 + 20 * smooth(sk);
                int cr = Draw.argb(0.9F * (1F - sk), 1F, 0.9F, 0.9F);
                VertexConsumer w = buffers.getBuffer(CineRenderTypes.glow());
                Draw.ring(w, ps, cam, floor, r - 0.7, r, 64, Draw.argb(0F, 1F, 0.2F, 0.3F), cr);
                buffers.endBatch(CineRenderTypes.glow());
            }
        }
        buffers.endBatch(glowType);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = Mth.clamp(time / 30F, 0F, 1F) * (1F - Mth.clamp((time - b.burst) / 20F, 0F, 1F) * 0.6F);
        return new Fog(0.8F * k, 28F, 0.04F, 0.015F, 0.03F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(DARK, 0F);
        CineFx.vignette(0F);
    }
}
