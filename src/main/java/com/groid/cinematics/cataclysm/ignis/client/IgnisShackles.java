package com.groid.cinematics.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * What keeps the Fire King down, and what he tears through when the ashes are laid: Helvar's seal. A ring of blue candles
 * round the arena (snuffed one by one as the fires die), the blue sigil on the floor under them, and eight spectral chains
 * from the ring to Ignis himself, pulled taut as he stirs and snapped one pair after another until the last goes as he
 * lifts his sword. Fire geysers through the floor with every blow. All of it is the Rekindling's ({@link IgnisIntroScript}).
 */
final class IgnisShackles {
    private static final ResourceLocation FIRE = GroidCinematics.id("textures/fx/fire_column.png");
    /** Where the seal's ring stands from the altar. */
    static final double RING = 12.5;
    static final int CANDLES = 12, CHAINS = 8;

    private IgnisShackles() {}

    /** The tick each chain snaps (pairs), from the beats. */
    static int snap(IgnisBeats.Intro b, int i) {
        int[] at = {b.eyes + 14, b.eyes + 14, b.rise + 2, b.rise + 8, b.rise + 16, b.rise + 22, b.raise - 4, b.raise + 2};
        return at[i];
    }

    private static Vec3 floorPoint(SceneCtx c, double ang, double r) {
        Vec3 p = c.anchor.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
        double y = IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, c.anchor.y);
        return new Vec3(p.x, Double.isNaN(y) ? c.anchor.y : y, p.z);
    }

    // ------------------------------------------------------------------ cues

    static void tick(SceneCtx c, int t, IgnisBeats.Intro b, RandomSource rnd, Ignis_Entity ignis) {
        Vec3 a = c.anchor;
        // the blue candles: lit while the seal holds, snuffed one by one as the fires die
        for (int i = 0; i < CANDLES; i++) {
            int out = b.dark + 4 + i * 5;
            if (t >= out + 40) continue;
            Vec3 p = floorPoint(c, Math.PI * 2 * i / CANDLES, RING).add(0, 0.9, 0);
            if (t < out) {
                if (t % 2 == 0) Ember.drift(p, new Vec3(0, 0.02, 0), "minecraft:soul_fire_flame", 12, 0.28F, 0xFFFFFF, 0.9F);
            } else if (t == out) {
                CineSound.at("minecraft:block.candle.extinguish", p, 4F, 0.7F);
                for (int k = 0; k < 4; k++) {
                    Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.04, 0.06, (rnd.nextFloat() - 0.5) * 0.04), "minecraft:big_smoke_" + rnd.nextInt(12), 40, 0.5F, 0x303840, 0.6F);
                }
            }
        }
        // the Fire King stirs against the chains: the floor shakes, harder as they strain
        if (t > b.forged && t < b.rise + 30 && t % 7 == 0) CineFx.shake(a, 40, 0.1F + 0.2F * ramp(t, b.forged, b.eyes + 14), 6);
        if (t > b.forged && t < b.eyes + 14 && t % 10 == 3) CineSound.at("minecraft:block.chain.hit", a.add(0, 3, 0), 4F, 0.4F + 0.2F * rnd.nextFloat());
        // each chain parting: a crack, blue sparks off the severed link, the floor jolting
        for (int i = 0; i < CHAINS; i++) {
            if (t != snap(b, i)) continue;
            Vec3 end = floorPoint(c, chainAng(i), RING).add(0, 0.5, 0);
            Vec3 heart = ignis != null ? IgnisStage.heartOr(ignis) : a.add(0, 3.5, 0);
            CineSound.at("minecraft:block.chain.break", end, 5F, 0.5F);
            CineSound.at("minecraft:item.shield.break", heart, 4F, 0.5F + 0.1F * i);
            CineSound.at("minecraft:entity.lightning_bolt.impact", end, 2F, 1.4F);
            CineFx.shake(a, 40, 0.5F, 10);
            CineFx.flash(0x8AB8FF, 0.12F, 0.12F);
            for (int k = 0; k < 18; k++) {
                Ember.drift(heart, new Vec3((rnd.nextFloat() - 0.5) * 0.5, (rnd.nextFloat() - 0.2) * 0.35, (rnd.nextFloat() - 0.5) * 0.5), "minecraft:soul_fire_flame", 20, 0.25F, 0xFFFFFF, 1);
                Ember.drift(end, new Vec3((rnd.nextFloat() - 0.5) * 0.4, 0.1 + rnd.nextFloat() * 0.3, (rnd.nextFloat() - 0.5) * 0.4), "minecraft:flame", 20, 0.3F, 0xFFFFFF, 1);
            }
        }
        // a crown of fire as he lifts the sword
        if (ignis != null && t >= b.raise && t < b.title + 50) {
            Vec3 head = IgnisStage.headOr(ignis).add(0, 0.9, 0);
            double base = t * 0.25;
            for (int k = 0; k < 6; k++) {
                double ang = base + Math.PI * 2 * k / 6;
                Ember.drift(head.add(Math.cos(ang) * 1.1, 0, Math.sin(ang) * 1.1), new Vec3(0, 0.07 + rnd.nextFloat() * 0.05, 0), "minecraft:flame", 12, 0.38F, 0xFFFFFF, 1);
            }
        }
        // the blows: the ignition, the raising of the sword and the shield all send fire through the floor
        if (t == b.ignite || t == b.raise || t == b.slam) {
            CineSound.flat("cataclysm:flame_burst", 1.2F, 0.6F);
            CineSound.flat("minecraft:block.lava.extinguish", 1.2F, 0.5F);
        }
    }

    private static double chainAng(int i) {
        return Math.PI * 2 * (i + 0.5) / CHAINS;
    }

    // ------------------------------------------------------------------ the world

    static void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, IgnisBeats.Intro b, Ignis_Entity ignis) {
        sigil(c, ps, buffers, cam, time, b);
        chains(c, ps, buffers, cam, time, b, ignis);
        geysers(c, ps, buffers, cam, time, b);
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    /** Helvar's blue sigil on the floor under the candles; it breaks (white, then red) at the ignition. */
    private static void sigil(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, IgnisBeats.Intro b) {
        float alive = 1F - ramp(time, b.ignite - 4, b.ignite + 18);
        if (alive <= 0.01F) return;
        float fade = (0.5F + 0.2F * Mth.sin(time * 0.3F)) * alive * (1F - 0.6F * ramp(time, b.dark, b.dark + 60));
        float hot = ramp(time, b.ignite - 4, b.ignite + 2);
        float r = Mth.lerp(hot, 0.45F, 1F), g = Mth.lerp(hot, 0.7F, 0.6F), bl = Mth.lerp(hot, 1F, 0.3F);
        int col = Draw.argb(fade, r, g, bl);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 96;
        for (double rad : new double[]{RING, RING - 0.8}) {
            for (int i = 0; i < seg; i++) {
                double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
                Vec3 p0 = c.anchor.add(Math.cos(a0) * rad, 0.07, Math.sin(a0) * rad), p1 = c.anchor.add(Math.cos(a1) * rad, 0.07, Math.sin(a1) * rad);
                Draw.strip(vc, ps, cam, p0, p1, rad == RING ? 0.1 : 0.05, col, col);
            }
        }
        // a spoke to each candle and each chain's anchor
        for (int i = 0; i < CANDLES; i++) {
            double a0 = Math.PI * 2 * i / CANDLES;
            Draw.strip(vc, ps, cam, c.anchor.add(Math.cos(a0) * (RING - 0.8), 0.07, Math.sin(a0) * (RING - 0.8)), c.anchor.add(Math.cos(a0) * (RING + 0.5), 0.07, Math.sin(a0) * (RING + 0.5)), 0.07, col, col);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Eight spectral chains from the ring to the Fire King's heart: slack, taut and trembling, parting one by one. */
    private static void chains(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, IgnisBeats.Intro b, Ignis_Entity ignis) {
        float shown = ramp(time, b.forged - 6, b.forged + 14);
        if (shown <= 0.01F) return;
        Vec3 heart = ignis != null ? IgnisStage.heartOr(ignis) : c.anchor.add(0, 3.5, 0);
        float taut = ramp(time, b.forged, b.eyes + 12);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < CHAINS; i++) {
            float since = time - snap(b, i);
            float alpha = shown * (since < 0 ? 1F : 1F - ramp(since, 0, 22));
            if (alpha <= 0.01F) continue;
            Vec3 from = floorPoint(c, chainAng(i), RING).add(0, 0.4, 0);
            // once cut, the chain whips back to its anchor
            Vec3 to = since < 0 ? heart : heart.lerp(from, ramp(since, 0, 12));
            double sag = since < 0 ? 3.2 * (1 - taut) : 1.0 + 3.0 * ramp(since, 0, 12);
            RandomSource tr = RandomSource.create(i * 101L + (long) (time * 1.5F));
            double tremble = since < 0 ? 0.05 * taut : 0;
            int n = 16;
            Vec3 prev = from;
            for (int j = 1; j <= n; j++) {
                double u = (double) j / n;
                Vec3 p = from.lerp(to, u).add(0, -sag * Math.sin(Math.PI * u), 0);
                p = p.add((tr.nextFloat() - 0.5) * tremble, (tr.nextFloat() - 0.5) * tremble, (tr.nextFloat() - 0.5) * tremble);
                boolean bright = j % 2 == 0;
                int col = Draw.argb(alpha * (bright ? 0.9F : 0.45F), 0.6F, 0.8F, 1F);
                Draw.strip(vc, ps, cam, prev, p, bright ? 0.24 : 0.14, col, col);
                prev = p;
            }
            // the strain in the chain: a bright bead running along it as it takes the load
            if (since < 0 && taut > 0.2F) {
                float u = (time * 0.07F + i * 0.31F) % 1F;
                Vec3 q0 = from.lerp(to, u), q1 = from.lerp(to, Math.min(1F, u + 0.05F));
                int hot = Draw.argb(alpha, 1F, 1F, 1F);
                Draw.strip(vc, ps, cam, q0, q1, 0.34, hot, hot);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Columns of fire through the floor at the ignition, the sword's raising and the shield's blow. */
    private static void geysers(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, IgnisBeats.Intro b) {
        float k = 0;
        int cause = 0;
        for (int at : new int[]{b.ignite, b.raise, b.slam}) {
            float s = time - at;
            float v = s < 0 ? 0 : ramp(s, 0, 5) * (1F - ramp(s, 10, 34));
            if (v > k) {
                k = v;
                cause = at;
            }
        }
        if (k <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        RandomSource r = RandomSource.create(cause * 7L);
        for (int i = 0; i < 12; i++) {
            double ang = Math.PI * 2 * i / 12 + r.nextDouble() * 0.4;
            double rad = 5 + r.nextDouble() * (RING - 6);
            Vec3 p = floorPoint(c, ang, rad);
            double h = (7 + r.nextDouble() * 9) * k;
            int bot = Draw.argb(0.95F * k, 1F, 0.8F, 0.4F), top = Draw.argb(0F, 1F, 0.3F, 0.05F);
            Draw.tube(vc, ps, cam, p, h, 0.9, 0.4, 6, bot, top, 1.5F, 1F, -time * 0.07F, 0.5);
        }
        buffers.endBatch(CineRenderTypes.additive(FIRE));
    }
}
