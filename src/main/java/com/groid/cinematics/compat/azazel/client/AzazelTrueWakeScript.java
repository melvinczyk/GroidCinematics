package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelHumanEntity;
import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;
import static com.groid.cinematics.compat.azazel.client.AzazelTrueStage.*;

/**
 * <b>The Sleeper Wakes</b>, as {@link AzazelTrueBeats.Wake} lays it out: the True Azazel's mask used on the headless body on its throne.
 * Dark; the believers' hands scraping at the stone; the throne, and him, enormous and still; the last of what the Chariot was comes down
 * through the roof and sinks into his chest; the mask leaves the player's hand and takes its place; and he rises, whole, to a height no
 * door was built for, and says the ten things the Cult of Azazel gave him, with what he is between them.
 */
public final class AzazelTrueWakeScript implements CineScript {
    private final AzazelTrueBeats.Wake B = new AzazelTrueBeats.Wake();
    private final AzazelTalk.Line[] lines;
    private final AzazelDescentScript.Act[] acts;
    /** The stretches (scene ticks) he is bent down over you. */
    private final int[][] lean;
    private double floorY;
    private boolean ready;
    @Nullable private AzazelHumanEntity actor;
    @Nullable private AzazelTrueStage.Circle flock;

    public AzazelTrueWakeScript() {
        lines = new AzazelTalk.Line[B.at.length + 1];
        lines[0] = AzazelTalk.voiced("t_whole", B.whole, 20, B.rise + 30);
        for (int i = 0; i < B.at.length; i++) lines[i + 1] = AzazelTalk.voiced(AzazelTrueBeats.WAKE_LINES[i], B.at[i], 24, i + 1 < B.at.length ? B.at[i + 1] - 6 : B.title - 6);
        // he bends down over you for three stretches: the first words, the threat, and the last of it
        lean = new int[][]{{B.at[0] - 24, B.at[2] - 6}, {B.at[4] - 18, B.at[5] - 4}, {B.at[11] - 24, B.title - 10}};
        var list = new java.util.ArrayList<AzazelDescentScript.Act>();
        list.add(new AzazelDescentScript.Act(0, "sit", 0));
        list.add(new AzazelDescentScript.Act(B.flash - 6, "mask_on", 0));
        list.add(new AzazelDescentScript.Act(B.rise, "rise", 14));
        list.add(new AzazelDescentScript.Act(B.rise + 64, "stand", 20));
        String[] gesture = {"guard", "stand", "exalt", "guard", "guard", "stand", "exalt", "offer", "stand", "offer", "offer", "exalt", "offer", "offer"};
        for (int i = 0; i < B.at.length; i++) {
            if (leaning(B.at[i] + 1)) continue;
            list.add(new AzazelDescentScript.Act(B.at[i] - 8, gesture[i], 16));
        }
        for (int[] w : lean) {
            list.add(new AzazelDescentScript.Act(w[0], "lean_in", 14));
            list.add(new AzazelDescentScript.Act(w[0] + 36, "lean", 8));
            list.add(new AzazelDescentScript.Act(w[1], "lean_out", 10));
            list.add(new AzazelDescentScript.Act(w[1] + 32, "stand", 12));
        }
        list.add(new AzazelDescentScript.Act(B.title, "exalt", 30));
        list.sort(java.util.Comparator.comparingInt(AzazelDescentScript.Act::at));
        acts = list.toArray(new AzazelDescentScript.Act[0]);
    }

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        com.groid.cinematics.cinema.fx.Ghost.forget();
        actor = AzazelTrueStage.actor(false);
        flock = new AzazelTrueStage.Circle(c.anchor, floorY, 12, 17);
    }

    private Vec3 base(SceneCtx c) {
        return new Vec3(c.anchor.x, floorY, c.anchor.z);
    }

    private boolean leaning(float T) {
        for (int[] w : lean) if (T >= w[0] && T < w[1] + 32) return true;
        return false;
    }

    /** How far bent down over you he is at {@code T} (0 upright, 1 level with your eyes). */
    private double leanK(double T) {
        double k = 0;
        for (int[] w : lean) k = Math.max(k, smooth(prog(T, w[0] + 6, w[0] + 44)) * (1 - smooth(prog(T, w[1], w[1] + 30))));
        return k;
    }

    private Vec3 face(SceneCtx c, double T) {
        double up = smooth(prog(T, B.rise, B.rise + 56));
        Vec3 seated = AzazelTrueStage.face(base(c), c.front, true), tall = AzazelTrueStage.face(base(c), c.front, false);
        Vec3 f = seated.add(tall.subtract(seated).scale(up));
        // bent over: the mask comes forward and down to the height of your eyes
        double k = leanK(T);
        return f.add(c.front.scale(4.6 * k)).add(0, -3.8 * k, 0);
    }

    private AzazelAnims.Frame frame(float T) {
        AzazelAnims.Frame f = AzazelDescentScript.perform(acts, T);
        float talk = AzazelTalk.mouth(lines, T);
        if (T >= B.rise + 40 && talk > 0) {
            // he talks with his whole body: the arms move with the words, the head nods on the stresses
            f.turn("arm_right1", 0, 0, 7 * talk * Mth.sin(T * 0.21F));
            f.turn("arm_left", 0, 0, -7 * talk * Mth.sin(T * 0.17F + 1F));
            f.turn("up_p", 3.5F * talk * Mth.sin(T * 0.33F), 2F * talk * Mth.sin(T * 0.11F), 0);
            f.turn("head", 4F * talk * Mth.sin(T * 0.41F + 0.5F), 0, 0);
        }
        return f;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public boolean showSelf(SceneCtx c) {
        return false;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T), seat = base(c).add(0, 6.5, 0), you = you(c);
        if (t < B.throne) {
            // the floor of the maze, from the believers' side: a hand scraping at the stone
            double k = smooth(prog(T, 0, B.throne));
            Vec3 hand = flock != null && !flock.at.isEmpty() ? flock.at.get(0) : P(c, 14, 4, 0);
            return new Shot(hand.add(2.2 - 0.6 * k, 0.7, 1.2), hand.add(0, 0.25, 0), 60, (float) (1.2 * Math.sin(T * 0.05)), t == 0);
        }
        if (t < B.light) {
            // creeping in along the floor: the throne, and the headless body on it, enormous
            double k = smooth(prog(T, B.throne, B.light));
            return new Shot(polar(c, 34 - 9 * k, 14 + 6 * k, 0.9 + 1.4 * k), seat.add(0, 2.2 + 1.2 * k, 0), 70 - 12 * (float) k, (float) (-1.5 * k), t == B.throne);
        }
        if (t < B.mask) {
            // what the Chariot was comes down: from his feet, up the shaft of light to the roof and back to his chest
            double k = smooth(prog(T, B.light, B.mask));
            double look = Math.sin(k * Math.PI);
            return new Shot(polar(c, 14 - 3 * k, 30, 0.6), seat.add(0, 2.5 + 15 * look, 0), 74 - 8 * (float) k, (float) (1.5 * look), t == B.light);
        }
        if (t < B.flash) {
            // from behind you, as the mask goes up out of your hand
            double k = smooth(prog(T, B.mask, B.flash));
            Vec3 eye = you.add(c.front.scale(-0.4)).add(0, 1.7, 0);
            Vec3 aim = eye.add(face.subtract(eye).scale(0.5 + 0.5 * k));
            return new Shot(eye, aim, 66 - 14 * (float) k, 0, t == B.mask);
        }
        if (t < B.rise) {
            // the head snaps up: close on the mask
            double k = smooth(prog(T, B.flash, B.rise));
            return new Shot(P(c, 11 - 2.5 * k, 1.4, face.y - c.anchor.y - 0.4), face, 38 - 6 * (float) k, (float) (-1.4 * k), t == B.flash);
        }
        if (t < B.at[0]) {
            // he rises: low, looking up all of him
            double k = smooth(prog(T, B.rise, B.at[0]));
            return new Shot(P(c, 21 - 5 * k, -3 + 5 * k, 0.6), base(c).add(0, 3.5 + 6.5 * k, 0), 76 - 8 * (float) k, (float) (2.4 * (1 - k)), t == B.rise);
        }
        if (t >= B.title) {
            double k = smooth(prog(T, B.title, B.release));
            return new Shot(P(c, 37 + 4 * k, 0.6, 1.4), base(c).add(0, 8.5 + 0.8 * k, 0), 66, (float) (-0.6 + 1.2 * k), t == B.title);
        }
        if (leanK(T) > 0.35 || leaning(t) && t < B.title) {
            // bent down over you: his face, close, speaking; the camera creeping in on it
            int idx = 0;
            while (idx + 1 < B.at.length && B.at[idx + 1] <= t) idx++;
            double kk = smooth(prog(T, B.at[idx], idx + 1 < B.at.length ? B.at[idx + 1] : B.title));
            boolean cut = t == B.at[idx];
            double lk = leanK(T);
            // (the mask rides a little above where the pose is worked out: the camera looks a little high, and stands back enough to hold all of it)
            Vec3 eye = face.add(c.front.scale(11.5 - 3.5 * kk)).add(c.right.scale(idx % 2 == 0 ? 1.6 : -2.4)).add(0, 0.6 - 0.8 * kk, 0);
            if (idx == 13) eye = face.add(c.front.scale(9 - 3.5 * kk)).add(0, -0.2, 0);
            return new Shot(eye, face.add(0, 1.4, 0), (float) (44 - 10 * kk * (idx == 13 ? 1 : 0.5)), (float) ((idx % 2 == 0 ? 1 : -1) * 1.2 * (1 - lk)), cut);
        }
        // the lines: a new framing every few of them, drifting slowly, so that he is never looked at the same way twice
        int idx = 0;
        while (idx + 1 < B.at.length && B.at[idx + 1] <= t) idx++;
        int from = B.at[idx], to = idx + 1 < B.at.length ? B.at[idx + 1] : B.title;
        double k = smooth(prog(T, from, to));
        boolean cut = t == from;
        return switch (idx % 6) {
            case 0 -> new Shot(P(c, 12.5 - 1.8 * k, 0.9, face.y - c.anchor.y - 0.3), face, 40 - 4 * (float) k, (float) (-1 + 2 * k), cut);
            case 1 -> new Shot(polar(c, 26 - 3 * k, 52 - 14 * k, 1.8), base(c).add(0, 7.5, 0), 62, 0, cut);
            case 2 -> new Shot(you.add(0, 1.6, 0).add(c.front.scale(-0.5)), face.add(0, -0.5 * k, 0), 52 - 6 * (float) k, 0, cut);
            case 3 -> new Shot(polar(c, 15.5, 96 - 10 * k, face.y - c.anchor.y - 0.5), face, 44, (float) (0.8 * k), cut);
            case 4 -> new Shot(P(c, 13 - 2 * k, -1.8, 0.4), face.add(0, 0.2, 0), 60 - 6 * (float) k, (float) (1.4 - 2.2 * k), cut);
            default -> new Shot(polar(c, 22 + 3 * k, -40 + 10 * k, 3.5), face.add(0, -2.5, 0), 56, 0, cut);
        };
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        double T = t;
        Vec3 face = face(c, T), seat = base(c).add(0, 6.5, 0), floor = base(c);
        if (actor != null) actor.tickCount++;
        if (flock != null) flock.tick();
        AzazelTalk.cues(c, lines, t);
        AzazelTrueStage.subtitle(lines, t);
        if (t == 0) {
            CineFx.fade(1F, 1F);
            CineFx.vignette(0.55F);
        }
        if (t == B.throne - 24) CineFx.fade(0F, 0.04F);
        // the dark: a heartbeat under the believers' scraping, slow
        if (t < B.mask && t % 40 == 4) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.55F);
        if (t < B.flash && t % 24 == 0) CineSound.at("minecraft:block.gravel.break", floor.add(rnd.nextInt(17) - 8, 0, rnd.nextInt(17) - 8), 1.1F, 0.6F + rnd.nextFloat() * 0.3F);
        if (t == B.throne) CineSound.flat("netherman:azazel_pray", 0.7F, 0.6F);
        // a drift of ash and gold dust in the dark
        if (t < B.release) {
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 2 + rnd.nextDouble() * 20;
                Ember.drift(floor.add(Math.cos(a) * r, 2 + rnd.nextDouble() * 12, Math.sin(a) * r), new Vec3(0, 0.02, 0), "minecraft:flame", 30 + rnd.nextInt(20), 0.08F,
                        rnd.nextBoolean() ? GOLD : HONEY, 0.7F);
            }
        }
        // the Chariot's last light: an ember down the roof into his chest
        if (t >= B.light && t < B.mask) {
            double k = smooth(prog(T, B.light + 10, B.mask - 20));
            Vec3 at = seat.add(0, 3.5 + 20 * (1 - k), 0);
            for (int i = 0; i < 3; i++) Ember.drift(at.add((rnd.nextDouble() - 0.5) * 0.8, 0, (rnd.nextDouble() - 0.5) * 0.8), new Vec3(0, -0.03, 0), "minecraft:flame", 22, 0.18F, rnd.nextBoolean() ? GOLD : CRIMSON, 1F);
            if (t == B.light) CineSound.at("netherman:whisper", seat, 3F, 0.5F);
            if (t == B.mask - 18) {
                CineSound.at("netherman:azazel_phase", seat, 3F, 0.5F);
                CineFx.shake(seat, 40, 0.18F, 24);
            }
        }
        // the mask: a thread of gold from the player's hand to his neck
        if (t >= B.mask && t < B.flash) {
            double k = smooth(prog(T, B.mask, B.flash));
            Vec3 from = you(c).add(0, 1.3, 0);
            Vec3 at = from.add(face.subtract(from).scale(k)).add(0, 2.5 * Math.sin(k * Math.PI), 0);
            for (int i = 0; i < 4; i++) Ember.drift(at.add((rnd.nextDouble() - 0.5) * 0.3, (rnd.nextDouble() - 0.5) * 0.3, (rnd.nextDouble() - 0.5) * 0.3), new Vec3(0, 0.01, 0), "minecraft:glitter_4", 20, 0.22F, GOLD, 1F);
            if (t == B.mask) CineSound.flat("netherman:spinning_wheel", 0.8F, 0.7F);
        }
        if (t == B.flash) {
            CineFx.flash(PALE, 0.9F, 0.05F);
            CineFx.shake(floor, 60, 0.5F, 30);
            CineSound.at("netherman:roar", face, 5F, 0.5F);
            CineSound.at("netherman:giant_bell", floor, 4F, 0.5F);
            CineSound.at("netherman:shock", floor, 4F, 0.6F);
            for (int i = 0; i < 120; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.2 + rnd.nextDouble() * 0.5;
                Ember.drift(face, new Vec3(Math.cos(a) * s, (rnd.nextDouble() - 0.4) * 0.35, Math.sin(a) * s), "minecraft:flame", 26 + rnd.nextInt(16), 0.16F + rnd.nextFloat() * 0.16F, rnd.nextBoolean() ? GOLD : PALE, 1F);
            }
        }
        if (t == B.rise) {
            CineSound.at("netherman:guardian_walk", floor, 5F, 0.5F);
            CineFx.shake(floor, 60, 0.35F, 60);
        }
        if (t >= B.rise && t < B.rise + 60 && t % 12 == 0) CineSound.at("netherman:guardian_walk", floor, 4F, 0.55F);
        if (t == B.rise + 50) {
            CineSound.at("netherman:giant_bell", floor, 4F, 0.5F);
            CineFx.flash(GOLD, 0.35F, 0.06F);
            CineFx.shake(floor, 60, 0.6F, 20);
            CineFx.vignette(0.3F);
        }
        // "...to become of my league": the believers' chant swells a moment
        if (t == B.at[10] || t == B.at[13]) CineSound.flat("netherman:azazel_pray", 0.8F, 0.55F);
        if (t == B.at[6]) CineSound.at("netherman:laugh", face, 3F, 0.5F);
        // each time he bends down: the weight of it, and a breath on you
        for (int[] w : lean) {
            if (t == w[0] + 10) {
                CineSound.at("netherman:guardian_walk", floor, 5F, 0.45F);
                CineFx.shake(floor, 60, 0.5F, 26);
            }
            if (t == w[0] + 36) CineSound.at("netherman:breath_azazel", face, 4F, 0.4F);
        }
        if (t == B.title) {
            AzazelTrueStage.title("wake_sub", GOLD);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.45F);
            CineFx.shake(floor, 60, 0.4F, 30);
        }
        if (t == B.release - 10) {
            CineFx.vignette(0F);
            CineFx.tint(0, 0F);
        }
    }

    // ------------------------------------------------------------------ world effects

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        Vec3 floor = base(c);
        if (flock != null) flock.draw(ps, buffers, cam, partial, 1F, 0F);
        if (T < B.release) AzazelTrueStage.draw(actor, floor, c.yaw, frame(T), ps, buffers, cam, partial);
        // the shaft of light the last of the Chariot comes down
        float shaft = (float) (smooth(prog(T, B.light, B.light + 20)) * (1 - smooth(prog(T, B.mask - 14, B.mask))));
        column(ps, buffers, cam, floor.add(0, 6, 0), 40, 3.2, 0.5F * shaft, T * 0.01F, GOLD);
        Vec3 face = face(c, T);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.3F);
        float talk = AzazelTalk.mouth(lines, T);
        // the mask in flight: a thread of gold from your hand to his neck
        if (T >= B.mask && T < B.flash) {
            float k = (float) smooth(prog(T, B.mask, B.flash));
            Vec3 from = you(c).add(0, 1.3, 0);
            Vec3 at = from.add(face.subtract(from).scale(k)).add(0, 2.5 * Math.sin(k * Math.PI), 0);
            Draw.billboard(gv, ps, cam, at, 1.1F, T * 0.2F, Draw.argb(0.9F, 1F, 0.8F, 0.35F));
        }
        // his breath, a light behind the mask that swells as he speaks
        float awake = (float) smooth(prog(T, B.flash, B.flash + 20));
        Draw.billboard(gv, ps, cam, face.subtract(c.front.scale(0.7)), 4.5F + 4F * talk, T * 0.003F, Draw.argb((0.12F + 0.3F * talk) * awake * pulse, 1F, 0.62F, 0.25F));
        // the seat of his chest, before: a coal in the dark that brightens as the light comes down it
        float coal = (float) (smooth(prog(T, B.mask - 40, B.mask)) * (1 - awake));
        Draw.billboard(gv, ps, cam, floor.add(0, 7.6, 0).add(c.front.scale(0.5)), 2.2F, 0F, Draw.argb(0.55F * coal, 1F, 0.45F, 0.15F));
        buffers.endBatch(gt);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        // black at first, the maze's dark thinning as he wakes
        float k = (float) (smooth(prog(T, 0, 16)) * (1 - 0.15 * smooth(prog(T, B.flash, B.rise))) * (1 - smooth(prog(T, B.release - 8, B.release + 8)))) * 0.95F;
        float far = (float) (28 + 36 * smooth(prog(T, B.throne, B.flash)) + 20 * smooth(prog(T, B.rise, B.at[0])));
        return new Fog(k, far, 0.05F, 0.009F, 0.012F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
        CineFx.fade(0F, 1F);
        AzazelTrueChoice.offerFor(c.subject());
    }
}
