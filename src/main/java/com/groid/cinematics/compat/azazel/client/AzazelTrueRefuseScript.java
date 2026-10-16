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
 * <b>The Refusal</b>: you will not bow. He is not angry; he is amused, and a little sad, as at a child. Then he drives the spear down and the
 * maze answers. (Then the mod's own fight begins, as if the player had pressed its button.)
 */
public final class AzazelTrueRefuseScript extends AzazelTrueBase {
    private static final AzazelTrueBeats.Refuse B = new AzazelTrueBeats.Refuse();

    public AzazelTrueRefuseScript() {
        super(new AzazelTalk.Line[]{AzazelTalk.voiced("t_refuse1", B.r1, 20, B.r2 - 4), AzazelTalk.voiced("t_refuse2", B.r2, 20, B.slam + 10)},
                new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "offer", 0), new AzazelDescentScript.Act(B.r1 - 30, "lean_in", 14),
                        new AzazelDescentScript.Act(B.r1 + 6, "lean", 8), new AzazelDescentScript.Act(B.r2 + 20, "lean_out", 10),
                        new AzazelDescentScript.Act(B.slam - 18 - 20, "slam", 14), new AzazelDescentScript.Act(B.title + 20, "guard", 30)},
                B.release);
    }

    /** Bent down over you while he says the first of it. */
    private static double leanK(double T) {
        return smooth(prog(T, B.r1 - 24, B.r1 + 14)) * (1 - smooth(prog(T, B.r2 + 20, B.r2 + 50)));
    }

    @Override
    Vec3 face(SceneCtx c, double T) {
        double k = leanK(T);
        return super.face(c, T).add(c.front.scale(4.6 * k)).add(0, -3.8 * k, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T), base = base(c);
        double up = face.y - base.y;
        if (t < B.r1) {
            double k = smooth(prog(T, 0, B.r1));
            return new Shot(polar(c, 30 - 5 * k, 20, 1.2), base.add(0, 8, 0), 64 - 6 * (float) k, (float) (1 - 2 * k), t == 0);
        }
        if (t < B.r2) {
            // bent over you, the face filling the frame
            double k = smooth(prog(T, B.r1, B.r2));
            return new Shot(face.add(c.front.scale(11 - 3 * k)).add(c.right.scale(1.4)).add(0, 0.5, 0), face.add(0, 1.4, 0), 44 - 6 * (float) k, (float) (-1 + 2 * k), t == B.r1);
        }
        if (t < B.r2 + 36) {
            double k = smooth(prog(T, B.r2, B.r2 + 36));
            return new Shot(face.add(c.front.scale(8.5 - 2 * k)).add(c.right.scale(-1.8)).add(0, -0.2, 0), face.add(0, 1.4, 0), 40 - 6 * (float) k, (float) (1.2 * k), t == B.r2);
        }
        if (t < B.slam - 22) {
            double k = smooth(prog(T, B.r2 + 36, B.slam - 22));
            return new Shot(polar(c, 19 - 3 * k, 76 - 20 * k, 2.4 + 2 * k), face.add(0, -1.5, 0), 56, (float) (0.8 * k), t == B.r2);
        }
        if (t < B.title) {
            // the spear goes down: low, at the floor, looking up the length of him
            double k = smooth(prog(T, B.slam - 22, B.title));
            double shake = t > B.slam ? 0.12 * Math.sin(T * 2.2) * (1 - prog(T, B.slam, B.slam + 24)) : 0;
            return new Shot(at(c, floorY, 14 - 3 * k, -3.5, 0.5 + shake), base.add(0, 5.5 + 3 * k, 0), 76 - 10 * (float) k, (float) (3 * (1 - k)), t == B.slam - 22);
        }
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 35 + 5 * k, 0.4, 1.2), base.add(0, 8.4 + 0.6 * k, 0), 66, (float) (-0.6 + 1.2 * k), t == B.title);
    }

    @Override
    void cues(SceneCtx c, int t, RandomSource rnd) {
        Vec3 face = face(c, t), floor = base(c);
        if (t == 0) {
            CineFx.vignette(0.35F);
            CineSound.at("netherman:breath_azazel", face, 3F, 0.5F);
        }
        if (t == B.r1 + 16) CineSound.at("netherman:laugh", face, 3F, 0.6F);
        if (t == B.slam - 18) CineSound.flat("netherman:spinning_wheel", 0.7F, 0.7F);
        if (t == B.slam) {
            CineSound.at("netherman:shock", floor, 5F, 0.5F);
            CineSound.at("netherman:giant_bell", floor, 4F, 0.45F);
            CineSound.at("minecraft:entity.generic.explode", floor, 3F, 0.5F);
            CineFx.flash(PALE, 0.7F, 0.05F);
            CineFx.shake(floor, 80, 0.75F, 36);
            for (int i = 0; i < 140; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.15 + rnd.nextDouble() * 0.55;
                Ember.drift(floor.add(c.front.scale(-2.5)).add(c.right.scale(-3.5)), new Vec3(Math.cos(a) * s, 0.2 + rnd.nextDouble() * 0.5, Math.sin(a) * s), "minecraft:flame", 28 + rnd.nextInt(20),
                        0.16F + rnd.nextFloat() * 0.18F, rnd.nextBoolean() ? GOLD : CRIMSON, 1F);
            }
        }
        if (t == B.title) {
            AzazelTrueStage.title("refuse_sub", CRIMSON);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.4F);
        }
    }

    @Override
    void extras(SceneCtx c, float T, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        shockRing(ps, buffers, cam, base(c), prog(T, B.slam, B.slam + 34), 36, 0xFFD070);
        AzazelTrueStage.column(ps, buffers, cam, base(c).add(c.front.scale(-2.5)).add(c.right.scale(-3.5)), 30, 1.6, (float) (0.6 * smooth(prog(T, B.slam, B.slam + 6)) * (1 - smooth(prog(T, B.slam + 6, B.slam + 40)))), T * 0.02F, 0xFFB050);
    }
}
