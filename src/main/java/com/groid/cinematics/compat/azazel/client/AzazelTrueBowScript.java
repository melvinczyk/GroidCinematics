package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * <b>The Bow</b>: you are on your knees, and he leans over you with the spear arm laid out above your head. The film is from where you
 * are: low, looking up. The chant of the believers swells, crimson honey falls, and the world goes white. (The mod's own ending of it
 * follows: you wake at home, in his wreath, with a quota.)
 */
public final class AzazelTrueBowScript extends AzazelTrueBase {
    private static final AzazelTrueBeats.Bow B = new AzazelTrueBeats.Bow();

    public AzazelTrueBowScript() {
        super(new AzazelTalk.Line[]{AzazelTalk.voiced("t_bow1", B.b1, 20, B.b2 - 4), AzazelTalk.voiced("t_bow2", B.b2, 20, B.b3 - 4), AzazelTalk.voiced("t_bow3", B.b3, 20, B.fade)},
                new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "offer", 0), new AzazelDescentScript.Act(B.b1 + 20, "bless", 36), new AzazelDescentScript.Act(B.b3 + 30, "guard", 40)},
                B.release);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return false;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T), base = base(c), you = you(c);
        // your eyes, on your knees
        double lower = 0.55 * smooth(prog(T, 0, 30));
        Vec3 eye = you.add(0, 1.62 - lower - 0.25 * smooth(prog(T, B.b2, B.fade)), 0);
        if (t < B.b2) {
            double k = smooth(prog(T, 0, B.b2));
            return new Shot(eye, face.add(0, -3.5 * k, 0).add(c.front.scale(-0.4 * k)), 74 - 10 * (float) k, (float) (1.5 * (1 - k)), t == 0);
        }
        if (t < B.fade) {
            // the hand comes down over you: the camera bows with you
            double k = smooth(prog(T, B.b2, B.fade));
            Vec3 hand = base.add(c.front.scale(2.5)).add(0, 7.5 - 2.5 * k, 0);
            return new Shot(eye, hand.add(c.right.scale(-2 * (1 - k))), 66 - 8 * (float) k, (float) (-2 * k), t == B.b2);
        }
        double k = smooth(prog(T, B.fade, B.release));
        return new Shot(P(c, 33 + 4 * k, 0.4, 1.2), base.add(0, 8.4, 0), 66, 0, t == B.fade);
    }

    @Override
    void cues(SceneCtx c, int t, RandomSource rnd) {
        Vec3 face = face(c, t), floor = base(c), you = you(c);
        if (t == 0) {
            CineFx.vignette(0.45F);
            CineSound.flat("netherman:azazel_pray", 0.9F, 0.55F);
        }
        if (t == B.b1 + 20) CineSound.at("netherman:breath_azazel", face, 3F, 0.5F);
        // crimson honey, falling through the light between you and him
        if (t >= B.b2 && t < B.fade) {
            for (int i = 0; i < 3; i++) {
                Vec3 at = you.add((rnd.nextDouble() - 0.5) * 3, 5 + rnd.nextDouble() * 3, (rnd.nextDouble() - 0.5) * 3);
                Ember.drift(at, new Vec3(0, -0.12, 0), "minecraft:flame", 30, 0.12F, rnd.nextInt(3) == 0 ? HONEY : CRIMSON, 0.95F);
            }
            if (t % 30 == 0) CineSound.flat("netherman:azazel_pray", 0.9F, 0.5F + 0.1F * (t % 3));
        }
        if (t == B.fade - 6) CineSound.at("netherman:giant_bell", floor, 4F, 0.45F);
        if (t == B.fade) {
            CineFx.flash(PALE, 1F, 0.012F);
            CineFx.fade(1F, 0.03F);
            CineSound.flat("netherman:bell_beast_laugh", 0.8F, 0.6F);
        }
        if (t == B.title) AzazelTrueStage.title("bow_sub", GOLD);
    }
}
