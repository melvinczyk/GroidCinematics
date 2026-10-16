package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * His two phases in the fight. <b>The First Crack</b> (70% health): a blow takes him in the face, a hand goes to the mask, and the mask is
 * split down the middle; he is delighted. <b>The Spear Unbound</b> (30%): he goes down on a knee, drives the spear in beside him, and comes
 * up with the arms flung wide, the mask gone from his face and the sky of the maze coming down on the spear.
 */
public final class AzazelTruePhaseScript extends AzazelTrueBase {
    private final int phase;
    private final AzazelTrueBeats.Phase B;

    public AzazelTruePhaseScript(int phase) {
        this(phase, new AzazelTrueBeats.Phase(phase));
    }

    private AzazelTruePhaseScript(int phase, AzazelTrueBeats.Phase b) {
        super(new AzazelTalk.Line[]{AzazelTalk.voiced("t_p" + phase + "a", b.a, 20, b.b - 4), AzazelTalk.voiced("t_p" + phase + "b", b.b, 24, b.release)},
                phase == 1
                        ? new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "stagger", 0), new AzazelDescentScript.Act(b.b - 14, "stand", 24), new AzazelDescentScript.Act(b.blow - 10, "exalt", 12)}
                        : new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "unbound", 0), new AzazelDescentScript.Act(b.release, "exalt", 0)},
                b.release);
        this.phase = phase;
        this.B = b;
    }

    @Override
    boolean low(float T) {
        // the mask is gone for good when it has been torn off him
        return phase == 2 && T >= B.rise - 14;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T), base = base(c);
        double up = face.y - base.y;
        if (t < B.a) {
            // the blow, wide from the side, then in
            double k = smooth(prog(T, 0, B.a));
            return new Shot(polar(c, 24 - 9 * k, 40 - 30 * k, up - 3 + 2 * k), face, 62 - 20 * (float) k, (float) (3 * (1 - k)), t == 0);
        }
        if (t < B.b) {
            double k = smooth(prog(T, B.a, B.b));
            if (phase == 1) return new Shot(P(c, 10 - 1.5 * k, -0.8, up - 0.2), face, 38 - 4 * (float) k, (float) (1.4 * k), t == B.a);
            return new Shot(P(c, 17 - 3 * k, 0.6, 2.2 + 1.2 * k), face.add(0, -2 + 1 * k, 0), 60 - 8 * (float) k, (float) (-1.5 * k), t == B.a);
        }
        if (t < B.rise) {
            double k = smooth(prog(T, B.b, B.rise));
            return new Shot(polar(c, 16 + 3 * k, -34 + 8 * k, up - 3.5), face, 52, (float) (-1.2 * k), t == B.b);
        }
        // up he comes: from the floor, all of him
        double k = smooth(prog(T, B.rise, B.release));
        double back = outCubic(prog(T, B.blow, B.blow + 20));
        return new Shot(P(c, 17 + 12 * back, 0.4, 0.5 + 0.8 * k), base.add(0, 6.5 + 2 * k, 0), 76 - 12 * (float) back, (float) (2.2 * (1 - back)), t == B.rise);
    }

    @Override
    void cues(SceneCtx c, int t, RandomSource rnd) {
        Vec3 face = face(c, t), floor = base(c);
        if (t == 0) {
            CineFx.tint(CRIMSON, 0.14F);
            CineFx.vignette(0.55F);
            CineFx.flash(PALE, 0.4F, 0.08F);
            CineFx.shake(face, 50, 0.4F, 18);
            CineSound.at("netherman:azazel_damage" + (1 + rnd.nextInt(2)), face, 4F, 0.6F);
        }
        int crack = phase == 1 ? 8 : 40;
        if (t == crack) {
            CineSound.at("netherman:statue_hurt" + (1 + rnd.nextInt(3)), face, 4F, 0.6F);
            CineSound.at("minecraft:block.glass.break", face, 3F, 0.5F);
            CineFx.flash(phase == 1 ? GOLD : CRIMSON, phase == 1 ? 0.35F : 0.6F, 0.06F);
            int n = phase == 1 ? 60 : 160;
            for (int i = 0; i < n; i++) {
                Vec3 at = face.add(c.front.scale(0.8)).add(c.right.scale((rnd.nextDouble() - 0.5) * 3)).add(0, (rnd.nextDouble() - 0.5) * 3, 0);
                Vec3 v = c.front.scale(0.05 + rnd.nextDouble() * 0.2).add(c.right.scale((rnd.nextDouble() - 0.5) * 0.3)).add(0, rnd.nextDouble() * 0.2, 0);
                Ember.drift(at, v, rnd.nextInt(3) == 0 ? "minecraft:glitter_4" : "minecraft:flame", 30 + rnd.nextInt(30), 0.14F + rnd.nextFloat() * 0.16F, rnd.nextBoolean() ? GOLD : HONEY, 1F);
            }
        }
        if (phase == 1 && t == B.b + 20) CineSound.at("netherman:laugh", face, 3F, 0.55F);
        if (phase == 2 && t == B.a - 8) CineSound.at("netherman:breath_azazel", face, 3F, 0.4F);
        if (phase == 2 && t >= 14 && t < 60 && t % 10 == 0) CineSound.at("netherman:guardian_walk", floor, 4F, 0.5F);
        if (t == B.rise) CineSound.flat("netherman:spinning_wheel", 0.8F, 0.6F);
        if (t == B.blow) {
            CineSound.at("netherman:shock", floor, 5F, 0.5F);
            CineSound.at("netherman:roar", face, 5F, 0.5F);
            CineSound.at("netherman:giant_bell", floor, 4F, 0.45F);
            CineFx.flash(PALE, 0.7F, 0.05F);
            CineFx.shake(floor, 80, 0.7F, 30);
            for (int i = 0; i < 120; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.25 + rnd.nextDouble() * 0.55;
                Ember.drift(floor.add(0, 4, 0), new Vec3(Math.cos(a) * s, (rnd.nextDouble() - 0.3) * 0.3, Math.sin(a) * s), "minecraft:flame", 24 + rnd.nextInt(16), 0.16F + rnd.nextFloat() * 0.16F, rnd.nextBoolean() ? GOLD : PALE, 1F);
            }
            if (phase == 2) CineFx.tint(BLOOD, 0.25F);
        }
        // he burns
        for (int i = 0; i < 2; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 5;
            Ember.drift(floor.add(Math.cos(a) * r, 3 + rnd.nextDouble() * 6, Math.sin(a) * r), new Vec3(0, 0.05, 0), "minecraft:flame", 20 + rnd.nextInt(14), 0.1F, rnd.nextBoolean() ? HONEY : GOLD, 0.85F);
        }
    }

    @Override
    void extras(SceneCtx c, float T, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        shockRing(ps, buffers, cam, base(c), prog(T, B.blow, B.blow + 36), 40, phase == 1 ? 0xFFD070 : 0xFF5030);
        if (phase == 2) {
            // the maze's sky comes down on the spear
            float k = (float) (smooth(prog(T, B.rise - 10, B.blow)) * (1 - smooth(prog(T, B.blow + 6, B.blow + 40))));
            AzazelTrueStage.column(ps, buffers, cam, base(c).add(c.front.scale(-1.5)).add(c.right.scale(-4)), 45, 2.4, 0.7F * k, T * 0.03F, 0xFF6A3A);
        }
    }
}
