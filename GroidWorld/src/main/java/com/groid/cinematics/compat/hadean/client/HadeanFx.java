package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.CineSound;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cine.fx.Ember;
import com.groid.cine.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * The Enforcer's effects, drawn by hand in his two fires: his own (the red of the King's flame, the embers of a burned legion) and the
 * clerk's (the pale blue of Helvar's candles and the chains of blue fire he was kept with). Client side only.
 */
public final class HadeanFx {
    /** The King's fire (red), its hot core, gold; the clerk's blue and its pale heart. */
    public static final int RED = 0xE8321A, EMBER = 0xFF7424, GOLD = 0xFFC060, HOT = 0xFFEBC0, BLUE = 0x4FB4FF, PALE = 0xC4EBFF;
    static final int NAME_COLOR = 0xE8541C;
    static final Component NAME = Component.translatable("cine.groidcinematics.hadean.name");

    public static final ResourceLocation FIRE = GroidCinematics.id("textures/fx/fire_column.png");
    static final ResourceLocation FLAME_STRIKE = new ResourceLocation("cataclysm", "textures/entity/flame_strike_sigil.png");
    static final ResourceLocation SOUL_STRIKE = new ResourceLocation("cataclysm", "textures/entity/soul_flame_strike_sigil.png");
    public static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    public static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    public static final ResourceLocation WHITE = GroidCinematics.id("textures/fx/white.png");

    private HadeanFx() {}

    public static float smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return (float) (k * k * (3 - 2 * k));
    }

    public static float ramp(float t, float a, float z) {
        return smooth((t - a) / (z - a));
    }

    public static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    public static int mix(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return (r << 16) | (g << 8) | bl;
    }

    // ------------------------------------------------------------------ sound: effects sit under his voice

    private static final float BED = 0.6F, UNDER = 0.28F;
    private static long speaksUntil;

    /** His voice is stacked this many times: one sound tops out at full volume (it was hard to hear at 1). */
    private static final int VOICE_COPIES = 3;

    /** One of his lines, at full voice volume, with the effects under it ducked for its length. */
    static void line(String line) {
        CineSound.line("hadean", line, Vec3.ZERO, NAME, NAME_COLOR, VOICE_COPIES);
        speaksUntil = System.currentTimeMillis() + (VoiceBank.ticks("hadean", line, 60) + 4) * 50L;
    }

    private static float mix() {
        return System.currentTimeMillis() < speaksUntil ? UNDER : BED;
    }

    static void at(String id, Vec3 p, float volume, float pitch) {
        CineSound.at(id, p, volume * mix(), pitch);
    }

    static void flat(String id, float volume, float pitch) {
        CineSound.flat(id, volume * mix(), pitch);
    }

    // ------------------------------------------------------------------ light

    /** A flame of light at {@code p}: a hot flare in a halo, flickering. */
    public static void flame(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 p, float size, int rgb, float a, float time, int seed) {
        if (a <= 0.01F) return;
        float f = 0.82F + 0.18F * Mth.sin(time * 0.9F + seed * 1.7F) * Mth.sin(time * 0.37F + seed);
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(glow, ps, cam, p, size * 3.2F * f, 0, col(rgb, a * 0.38F));
        VertexConsumer flare = buffers.getBuffer(CineRenderTypes.additive(FLARE));
        Draw.billboard(flare, ps, cam, p, size * f, time * 0.02F + seed, col(mix(rgb, 0xFFFFFF, 0.55F), a));
    }

    /** A chain (Minecraft's own links, as blue light) from {@code a} to {@code b}, sagging; {@code taut} 0..1 how straight it is pulled. */
    public static void chain(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, float taut, float alpha, int rgb, float time, int seed) {
        chain(ps, buffers, cam, a, b, taut, alpha, rgb, time, seed, 0.5F);
    }

    /** As {@link #chain(PoseStack, MultiBufferSource, Vec3, Vec3, Vec3, float, float, int, float, int)}, its links {@code thick} wide. */
    public static void chain(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, float taut, float alpha, int rgb, float time, int seed, float thick) {
        HadeanChains.draw(ps, buffers, cam, HadeanChains.sag(a, b, taut), thick, alpha, rgb, time, -1F, a);
    }

    /** A sigil on the floor: rings, spokes and a ring of marks, turning. {@code k} 0..1 draws it in. */
    public static void sigil(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 at, double r, float k, float a, int rgb, float time) {
        if (k <= 0.01F || a <= 0.01F) return;
        if (net.minecraftforge.fml.ModList.get().isLoaded("cataclysm")) {
            // Ignis's own circle, the one under his flame strikes (the soul-fire one for the clerk's blue), turning slowly
            ResourceLocation tex = rgb == BLUE ? SOUL_STRIKE : FLAME_STRIKE;
            VertexConsumer tv = buffers.getBuffer(CineRenderTypes.additive(tex));
            Vec3 c0 = at.add(0, 0.05, 0);
            double rr = r * 1.15 * (0.4 + 0.6 * k);
            double ang = time * 0.012;
            Vec3 ex = new Vec3(Math.cos(ang) * rr, 0, Math.sin(ang) * rr), ez = new Vec3(-Math.sin(ang) * rr, 0, Math.cos(ang) * rr);
            Draw.quadUv(tv, ps, cam, c0.subtract(ex).subtract(ez), c0.add(ex).subtract(ez), c0.add(ex).add(ez), c0.subtract(ex).add(ez), col(0xFFFFFF, a * k), 0, 0, 1, 1);
            return;
        }
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 c = at.add(0, 0.04, 0);
        int hot = col(mix(rgb, HOT, 0.4F), a), edge = col(rgb, 0);
        double rr = r * k;
        Draw.ring(vc, ps, cam, c, rr * 0.96, rr, 72, hot, hot);
        Draw.ring(vc, ps, cam, c, rr, rr * 1.07, 72, hot, edge);
        Draw.ring(vc, ps, cam, c, rr * 0.9, rr * 0.96, 72, edge, hot);
        Draw.ring(vc, ps, cam, c, rr * 0.55, rr * 0.58, 56, col(rgb, a * 0.8F), col(rgb, a * 0.8F));
        // eight spokes and eight marks, turning against each other
        for (int i = 0; i < 8; i++) {
            double ang = Math.PI * i / 4 + time * 0.006;
            Vec3 d = new Vec3(Math.cos(ang), 0, Math.sin(ang));
            Draw.strip(vc, ps, cam, c.add(d.scale(rr * 0.2)), c.add(d.scale(rr * 0.55)), 0.09 + 0.05 * r * 0.1, hot, edge);
            double ang2 = Math.PI * (i + 0.5) / 4 - time * 0.009;
            Vec3 e = new Vec3(Math.cos(ang2), 0, Math.sin(ang2));
            Vec3 t = new Vec3(-e.z, 0, e.x);
            Vec3 m0 = c.add(e.scale(rr * 0.74)), m1 = c.add(e.scale(rr * 0.86));
            Draw.strip(vc, ps, cam, m0, m1, 0.12, hot, edge);
            Draw.strip(vc, ps, cam, m0.add(t.scale(0.22)), m0.subtract(t.scale(0.22)), 0.08, hot, edge);
        }
    }

    /** A column of fire up from {@code base}. */
    public static void pillar(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 base, double height, double r, float a, int rgb, float time) {
        if (a <= 0.01F || height <= 0.05) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        int outer = col(rgb, a * 0.85F), outerTop = col(rgb, a * 0.12F), inner = col(mix(rgb, HOT, 0.7F), a), innerTop = col(mix(rgb, HOT, 0.5F), a * 0.25F);
        float rep = (float) (height / 8.0);
        Draw.tube(vc, ps, cam, base, height, r, r * 1.25, 28, outer, outerTop, 3, rep, -time * 0.045F, 0.3);
        Draw.tube(vc, ps, cam, base, height, r * 0.92, r * 1.1, 28, outer, outerTop, 2, rep * 0.7F, -time * 0.06F + 0.37F, -0.4);
        Draw.tube(vc, ps, cam, base, height * 0.9, r * 0.45, r * 0.6, 20, inner, innerTop, 2, rep * 1.3F, -time * 0.09F, 0.2);
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(glow, ps, cam, base.add(0, 0.05, 0), r * 0.6, r * 2.2, 40, col(mix(rgb, HOT, 0.5F), a * 0.9F), 0);
    }

    /** A shockwave across the floor from {@code at}, {@code age} ticks old, out to {@code reach}. */
    public static void shockwave(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 at, float age, double reach, int life, int rgb) {
        if (age < 0 || age > life) return;
        float k = age / life;
        double e = 1 - Math.pow(1 - k, 3);
        double r = 0.8 + reach * e;
        float a = (1 - k) * (1 - k);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        int hot = col(mix(rgb, HOT, 0.5F), a);
        Draw.ring(vc, ps, cam, at.add(0, 0.06, 0), r * 0.82, r, 64, col(rgb, a * 0.25F), hot);
        Draw.ring(vc, ps, cam, at.add(0, 0.06, 0), r, r + 0.9, 64, hot, 0);
        VertexConsumer fire = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        Draw.tube(fire, ps, cam, at, 2.2 * (1 - k) + 0.3, r, r + 0.4, 64, col(rgb, a), 0, 12, 0.6F, age * 0.05F, 0);
    }

    /** A vertical shaft of light (a beam from the dark above), {@code a} 0..1. */
    public static void beam(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 base, double height, double r, float a, int rgb) {
        if (a <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        int c0 = col(rgb, a * 0.55F), c1 = col(rgb, 0);
        for (int i = 0; i < 24; i++) {
            double a0 = Math.PI * 2 * i / 24, a1 = Math.PI * 2 * (i + 1) / 24;
            Vec3 b0 = base.add(Math.cos(a0) * r, 0, Math.sin(a0) * r), b1 = base.add(Math.cos(a1) * r, 0, Math.sin(a1) * r);
            Vec3 t0 = base.add(Math.cos(a0) * r * 1.6, height, Math.sin(a0) * r * 1.6), t1 = base.add(Math.cos(a1) * r * 1.6, height, Math.sin(a1) * r * 1.6);
            Draw.quad(vc, ps, cam, b0, b1, t1, t0, c0, c0, c1, c1);
        }
    }

    /** A soul: a glowing orb with a tail of light behind it ({@code from} is where it was a moment ago). */
    public static void orb(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 p, Vec3 from, float size, int rgb, float a, float time) {
        if (a <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        VertexConsumer flare = buffers.getBuffer(CineRenderTypes.additive(FLARE));
        for (int i = 7; i >= 1; i--) {
            float k = i / 7F;
            Vec3 q = p.lerp(from, k);
            Draw.billboard(glow, ps, cam, q, size * (1.5F - 0.9F * k), 0, col(rgb, a * 0.35F * (1F - k)));
        }
        Draw.billboard(glow, ps, cam, p, size * 2.6F, 0, col(rgb, a * 0.4F));
        Draw.billboard(flare, ps, cam, p, size, time * 0.03F, col(mix(rgb, 0xFFFFFF, 0.6F), a));
    }

    // ------------------------------------------------------------------ particles

    /** A gout of fire/soul-fire up from a point, {@code n} embers. */
    static void burst(Vec3 p, int n, float spread, float up, RandomSource rnd, boolean blue) {
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3((rnd.nextFloat() - 0.5) * spread, up * (0.6 + rnd.nextFloat() * 0.8), (rnd.nextFloat() - 0.5) * spread);
            Ember.drift(p.add((rnd.nextFloat() - 0.5) * 1.0, rnd.nextFloat() * 0.5, (rnd.nextFloat() - 0.5) * 1.0), v,
                    blue ? "minecraft:soul_fire_flame" : "minecraft:flame", 18 + rnd.nextInt(16), 0.07F + rnd.nextFloat() * 0.1F, 0xFFFFFF, 1F);
        }
        for (int i = 0; i < n / 3; i++) {
            Vec3 v = new Vec3((rnd.nextFloat() - 0.5) * spread * 0.6, up * (0.4 + rnd.nextFloat() * 0.5), (rnd.nextFloat() - 0.5) * spread * 0.6);
            Ember.drift(p, v, blue ? "minecraft:soul_fire_flame" : "minecraft:lava", 30 + rnd.nextInt(20), 0.05F + rnd.nextFloat() * 0.05F, 0xFFFFFF, 1F);
        }
    }

    /** Sparks flung out sideways from a point (a chain snapping, a blade struck). */
    static void sparks(Vec3 p, int n, double speed, RandomSource rnd, int rgb) {
        for (int i = 0; i < n; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, el = rnd.nextDouble() * 1.0 - 0.2;
            Vec3 v = new Vec3(Math.cos(ang) * Math.cos(el), Math.sin(el) + 0.2, Math.sin(ang) * Math.cos(el)).scale(speed * (0.4 + rnd.nextDouble() * 0.9));
            Ember.drift(p, v, "minecraft:flame", 10 + rnd.nextInt(14), 0.035F + rnd.nextFloat() * 0.05F, rgb, 1F);
        }
    }
}
