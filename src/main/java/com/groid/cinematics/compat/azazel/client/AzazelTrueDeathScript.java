package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * <b>The Hand Opens</b>, his death. The knees go and the spear falls; he is left kneeling, small for the first time, and says what he is:
 * a hand that taught the world to grasp. Every believer in the maze goes down at once. The gems he held roll out of his open hand and
 * across the floor, and under the stone the roots of the world light, as if they had been waiting. He goes forward onto his face.
 * (The mod's own ending follows: his loot, the barrel, his removal.)
 */
public final class AzazelTrueDeathScript extends AzazelTrueBase {
    private static final AzazelTrueBeats.Death B = new AzazelTrueBeats.Death();
    private static final String[] GEMS = {"solar", "lunar", "inferno", "lightning", "forest", "earth", "splendor", "warlord", "guardian", "queen", "blood_lord", "slipstream"};

    public AzazelTrueDeathScript() {
        super(new AzazelTalk.Line[]{AzazelTalk.voiced("t_d1", B.d1, 24, B.d2 - 4), AzazelTalk.voiced("t_d2", B.d2, 24, B.d3 - 4), AzazelTalk.voiced("t_d3", B.d3, 24, B.d4 - 4),
                        AzazelTalk.voiced("t_d4", B.d4, 30, B.fall + 20)},
                new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "die", 0), new AzazelDescentScript.Act(B.fall, "fall", 0)},
                B.release);
    }

    @Override
    boolean low(float T) {
        return T >= 4;
    }

    @Override
    float fall(float T) {
        return (float) smooth(prog(T, B.fall, B.fall + 14));
    }

    @Override
    Vec3 face(SceneCtx c, double T) {
        // the head goes down with him
        Vec3 stand = AzazelTrueStage.face(base(c), c.front, false);
        double down = 0.28 * smooth(prog(T, 20, 72)) + 0.58 * smooth(prog(T, B.fall + 10, B.fall + 48));
        return stand.add(c.front.scale(3.0 * down)).add(0, -stand.subtract(base(c)).y * down, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T), base = base(c);
        double up = face.y - base.y;
        if (t < B.d1) {
            // struck: wide, from the side, and he is going down
            double k = smooth(prog(T, 0, B.d1));
            return new Shot(polar(c, 30 - 12 * k, 40 - 20 * k, 1.6 + 2 * k), base.add(0, 8 - 3 * k, 0), 66 - 10 * (float) k, (float) (2.5 * (1 - k)), t == 0);
        }
        if (t < B.d2) {
            double k = smooth(prog(T, B.d1, B.d2));
            return new Shot(P(c, 11 - 1.5 * k, 0.6, up + 0.4), face.add(0, 1.2, 0), 44 - 4 * (float) k, (float) (-1 + 2 * k), t == B.d1);
        }
        if (t < B.d3) {
            double k = smooth(prog(T, B.d2, B.d3));
            return new Shot(polar(c, 19 - 2 * k, 80 - 24 * k, up + 1.6), face.add(0, -0.4, 0), 52, (float) (1.2 * k), t == B.d2);
        }
        if (t < B.d4) {
            // "...it will not let go of you either": the open hand, on the floor, from low
            double k = smooth(prog(T, B.d3, B.d4));
            return new Shot(at(c, floorY, 10 - 2 * k, -3.5, 0.9), base.add(c.right.scale(-1.5)).add(c.front.scale(2.5)).add(0, 3.8 - 1.4 * k, 0), 58, (float) (-1.5 * k), t == B.d3);
        }
        if (t < B.title) {
            double k = smooth(prog(T, B.d4, B.title));
            if (t < B.fall) return new Shot(P(c, 13 - 2 * k, -1.2, up - 0.3), face, 44, (float) (1.4 * k), t == B.d4);
            // he goes down: from the floor, the roots lighting under it
            double j = smooth(prog(T, B.fall, B.title));
            return new Shot(at(c, floorY, 18 - 3 * j, 4 - 7 * j, 0.7 + 7 * j), base.add(c.front.scale(2.5 * j)).add(0, 3.5 - 2 * j, 0), 66 - 8 * (float) j, (float) (-2 + 3 * j), t == B.fall);
        }
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 22 + 6 * k, 0.4, 14 + 2 * k), base.add(c.front.scale(2)).add(0, 0.5, 0), 62, (float) (-0.6 + 1.2 * k), t == B.title);
    }

    @Override
    void cues(SceneCtx c, int t, RandomSource rnd) {
        Vec3 face = face(c, t), floor = base(c);
        if (t == 0) {
            CineFx.vignette(0.5F);
            CineFx.tint(BLOOD, 0.18F);
            CineFx.flash(PALE, 0.7F, 0.06F);
            CineFx.shake(floor, 80, 0.7F, 30);
            CineSound.at("netherman:azazel_damage2", face, 4F, 0.5F);
            CineSound.at("netherman:roar", face, 5F, 0.45F);
        }
        if (t == 14) CineSound.at("netherman:giant_bell", floor, 4F, 0.4F);
        if (t == 50) {
            CineSound.at("netherman:guardian_walk", floor, 5F, 0.4F);
            CineFx.shake(floor, 60, 0.35F, 20);
        }
        if (t == B.d3 - 10) CineSound.at("netherman:whisper", face, 3F, 0.4F);
        if (t == B.fall) {
            CineSound.at("netherman:shock", floor, 5F, 0.4F);
            CineSound.at("minecraft:entity.generic.explode", floor, 4F, 0.4F);
            CineFx.shake(floor, 90, 0.9F, 40);
            CineFx.flash(PALE, 0.5F, 0.04F);
            // every believer at once
            CineSound.flat("netherman:bell_beast_laugh", 0.5F, 0.4F);
        }
        if (t >= B.fall + 10 && t < B.fall + 60) {
            for (int i = 0; i < 3; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 2 + rnd.nextDouble() * 18;
                Ember.drift(floor.add(Math.cos(a) * r, 0.2, Math.sin(a) * r), new Vec3(0, 0.12, 0), "minecraft:flame", 40, 0.14F, rnd.nextBoolean() ? GOLD : SOUL, 1F);
            }
        }
        // the open hand, and what rolls out of it
        if (t == B.d3 + 6) CineSound.at("minecraft:block.amethyst_block.chime", floor, 3F, 0.6F);
        if (t == B.title) {
            AzazelTrueStage.title("death_sub", GOLD);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.4F);
        }
    }

    @Override
    void extras(SceneCtx c, float T, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Vec3 floor = base(c);
        // the gems he held, tumbling from his open hand across the floor
        float released = (float) smooth(prog(T, B.d3, B.d3 + 14));
        if (released > 0) {
            for (int i = 0; i < GEMS.length; i++) {
                double u = Math.max(0, T - (B.d3 + 4 + i * 5)) / 40.0;
                if (u <= 0) continue;
                double reach = 2.5 + 0.55 * i, ang = Math.toRadians(-70 + i * 21);
                double s = Math.min(1, u);
                double h = 3.4 * (1 - s) * (1 - s) + Math.abs(Math.sin(u * 6)) * 0.4 * (1 - s);
                Vec3 p = floor.add(c.front.scale(3 + Math.cos(ang) * reach * s)).add(c.right.scale(-2 + Math.sin(ang) * reach * s)).add(0, 0.5 + h, 0);
                gem(ps, buffers, cam, GEMS[i], p, 0.9F, (float) (u * 5 + i), (float) (1 - smooth(prog(T, B.title, B.release))));
            }
        }
        // the roots of the world, lit under the floor: lines out from him, gold then the blue of the Night
        float roots = (float) (smooth(prog(T, B.d4 - 20, B.fall + 40)) * (1 - smooth(prog(T, B.title + 40, B.release))));
        if (roots > 0.02F) {
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14 + 0.3 * Math.sin(i * 2.3), len = (10 + 14 * ((i * 5) % 7) / 6.0) * smooth(prog(T, B.d4 - 20, B.fall + 50));
                Vec3 mid = floor.add(Math.cos(a) * len * 0.5 + Math.sin(a * 3) * 1.5, 0.08, Math.sin(a) * len * 0.5), end = floor.add(Math.cos(a) * len, 0.08, Math.sin(a) * len);
                int core = i % 3 == 0 ? Draw.argb(0.8F * roots, 0.3F, 0.5F, 1F) : Draw.argb(0.8F * roots, 1F, 0.8F, 0.35F);
                int edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
                Draw.strip(g, ps, cam, floor.add(0, 0.08, 0), mid, 0.7, core, edge);
                Draw.strip(g, ps, cam, mid, end, 0.45, core, edge);
            }
        }
        shockRing(ps, buffers, cam, floor, prog(T, B.fall, B.fall + 50), 40, 0xFFB050);
    }
}
