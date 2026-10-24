package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.perform.Warp;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.beat;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.in;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.out;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 0:51.35 - 1:18.40, the chorus and the break: the two he took. The Possessed Paladin (Orion, who held the Collapsed Kingdom's gate) and the
 * Hadean Enforcer (who held Ignis's gate nine nights) cut through his host, cut by cut; then how he took them (the soul chain, the candle);
 * then the two standing at his throne as his; the four come; the two die on the break's stabs; Azazel smiles in the dark.
 * <pre>
 *  c0  Paladin: the jump slash lands among them      c18 Helvar's chain on the kneeling Paladin     c30 the four, walking in, slowed
 *  c2  Enforcer: a slash                             c20 the Enforcer chained under the candle      c32 the Paladin raises his sword  c33 the Enforcer his
 *  c4  Paladin: the triple combo                     c22 the Paladin stands, cursed                 c34 a Groid's blade locked on the Paladin's
 *  c6  Enforcer: a sweep                             c24 the Enforcer's eyes catch fire             c36 the Enforcer and a Groid
 *  c8  Paladin: a sweep, slowed                      c26 Helvar enthroned, the two at his sides     1:08.50 the Paladin's end   1:12.05 the Enforcer's
 *  c10 Enforcer: the uppercut                                                                       1:14.50 Helvar's visor blazes
 *  c12 Enforcer: the leap and the slam (a bar)                                                      1:15.40 Azazel, in the dark, smiling
 *  c16 Paladin: a double combo
 * </pre>
 * ({@code cN}: the chorus's beat N, from 0:51.35.) Without Legendary Monsters or Hadean Breathe their cuts are empty of them; the rest plays.
 */
final class OpeningTaken extends OpeningReel {
    private static float cb(float n) {
        return beat(80 + n);
    }

    private static final float START = HelvarOpening.CHORUS, END = HelvarOpening.END;
    private static final float B1 = HelvarOpening.BREAK1, B2 = HelvarOpening.BREAK2, B3 = HelvarOpening.BREAK3, AZ = 1508;
    private static final float[] EDGES = {START, cb(2), cb(4), cb(6), cb(8), cb(10), cb(12), cb(16), cb(18), cb(20), cb(22), cb(24), cb(26), cb(30), cb(32),
            cb(33), cb(34), cb(36), B1, B2, B3, AZ};
    private static final int P_JUMP = 0, E_SLASH = 1, P_TRIPLE = 2, E_SWEEP = 3, P_SWEEP = 4, E_UPPER = 5, E_SLAM = 6, P_DOUBLE = 7, CHAIN = 8, CANDLE = 9,
            CURSED = 10, EYES = 11, THRONE = 12, FOUR = 13, P_RAISE = 14, E_DRAW = 15, P_CLASH = 16, E_CLASH = 17, P_END = 18, E_END = 19, BLAZE = 20, AZAZEL = 21;
    private static final int GOLD = 0xFFD27A, SOUL = 0x7FE8FF, EMBER = 0xFF6A2A;
    private static final Warp P_SWEEP_WARP = Warp.of(0).key(4, 1).key(7, 0.1F).key(14, 0.1F).key(17, 1);
    private static final Warp P_END_WARP = Warp.of(0).key(3, 1).key(5.5F, 0.06F).key(52, 0.06F).key(60, 0.6F);
    private static final Warp E_END_WARP = Warp.of(0).key(2, 1).key(4.5F, 0.08F).key(32, 0.08F).key(38, 0.7F);
    private static final Warp FOUR_WARP = Warp.of(0).key(0, 0.5F);

    private final OpeningMelee[] melee = new OpeningMelee[8];

    OpeningTaken(SceneCtx c) {
        super(c);
        String[] mix = {OpeningKit.LEGIONARY, OpeningKit.CHARRED, OpeningKit.ZOMBIE, OpeningKit.LEGIONARY, OpeningKit.SOUL_KNIGHT, OpeningKit.LEGIONARY};
        // each fight cut: its foes, struck on its hits (actor ticks from the cut's start)
        melee[P_JUMP] = ring("pj", 7, 3.0, -6, 1.5F, OpeningMelee.BLAST, mix);
        melee[E_SLASH] = new OpeningMelee("es").foe(mix[0], -20, 2.2, -10, 6, OpeningMelee.FLY).foe(mix[1], 15, 2.4, -10, 6.4F, OpeningMelee.FLY).foe(mix[3], 45, 2.6, -8, 7, OpeningMelee.FLY)
                .blow(5.4F, 70, -60, EMBER);
        melee[P_TRIPLE] = new OpeningMelee("pt").foe(mix[1], -30, 2.8, -10, 6, OpeningMelee.FLY).foe(mix[0], 0, 3.0, -10, 6.5F, OpeningMelee.FLY)
                .foe(mix[3], 35, 2.8, -10, 13, OpeningMelee.FLY).foe(mix[2], 65, 3.0, -10, 13.4F, OpeningMelee.LAUNCH).blow(5, -80, 60, SOUL).blow(12.4F, 70, -70, SOUL);
        melee[E_SWEEP] = new OpeningMelee("ew").foe(mix[0], -60, 2.3, -10, 4.4F, OpeningMelee.FLY).foe(mix[4], -25, 2.4, -10, 4.8F, OpeningMelee.FLY)
                .foe(mix[1], 20, 2.3, -10, 11.4F, OpeningMelee.FLY).foe(mix[3], 55, 2.6, -10, 11.8F, OpeningMelee.FLY).blow(4, -100, 20, EMBER).blow(11, 100, -20, EMBER);
        melee[P_SWEEP] = ring("ps", 6, 3.1, -6, 6.3F, OpeningMelee.BLAST, mix).blow(5.6F, -120, 120, SOUL);
        melee[E_UPPER] = new OpeningMelee("eu").foe(mix[1], 0, 2.2, -10, 7, OpeningMelee.LAUNCH).foe(mix[0], -40, 2.6, -10, 7.4F, OpeningMelee.FLY).foe(mix[3], 40, 2.6, -10, 7.4F, OpeningMelee.FLY)
                .blow(6.6F, 20, -10, EMBER);
        melee[E_SLAM] = ring("el", 12, 3.0, -4, 28.2F, OpeningMelee.BLAST, mix);
        melee[P_DOUBLE] = new OpeningMelee("pd").foe(mix[0], -25, 2.8, -10, 6, OpeningMelee.FLY).foe(mix[4], 25, 2.8, -10, 13, OpeningMelee.FLY)
                .foe(mix[2], 60, 3.1, -10, 13.3F, OpeningMelee.FLY).blow(5.5F, -70, 50, SOUL).blow(12.6F, 70, -50, SOUL);
    }

    /** {@code n} foes round in a ring {@code dist} out, all struck at {@code die}. */
    private static OpeningMelee ring(String key, int n, double dist, float arrive, float die, int style, String[] mix) {
        OpeningMelee m = new OpeningMelee(key);
        for (int i = 0; i < n; i++) m.foe(mix[i % mix.length], -180 + 360.0 * (i + 0.5) / n, dist + 0.3 * (i % 2), arrive, die + 0.12F * (i % 3), style);
        return m;
    }

    @Override
    float from() {
        return START;
    }

    @Override
    float to() {
        return END;
    }

    private int cutAt(float s) {
        return Math.max(0, OpeningKit.cut(s, EDGES));
    }

    private float since(float s) {
        int i = cutAt(s);
        return s - EDGES[i];
    }

    private float length(int i) {
        return (i + 1 < EDGES.length ? EDGES[i + 1] : END) - EDGES[i];
    }

    // ------------------------------------------------------------------ the stage

    /** Where the Paladin fights, the Enforcer fights, Helvar sits. */
    private Vec3 pal() {
        return OpeningKit.onGround(at(0, -10, 0));
    }

    private Vec3 enf() {
        return OpeningKit.onGround(at(0, 10, 0));
    }

    private Vec3 seat() {
        return OpeningKit.onGround(at(-18, 0, 0));
    }

    private static final float PAL_EYES = 2.75F, ENF_EYES = 1.78F;

    // ------------------------------------------------------------------ the camera

    @Override
    Shot shot(float s) {
        int i = cutAt(s);
        float t = since(s), len = length(i), k = Mth.clamp(t / len, 0, 1);
        Vec3 p = pal(), e = enf();
        switch (i) {
            case P_JUMP -> {
                // low and wide as he lands among them
                return shot(p.add(front.scale(7.5 - 1.5 * k)).add(right.scale(3.2)).add(0, 0.5, 0), p.add(0, 1.6, 0), 74 - 8 * k, -4);
            }
            case E_SLASH -> {
                return shot(e.add(front.scale(5.4)).add(right.scale(-3.8 + 1.2 * k)).add(0, 1.3, 0), e.add(front.scale(1.4)).add(0, 1.3, 0), 50, 3);
            }
            case P_TRIPLE -> {
                double deg = Mth.lerp(smooth(k), 40, -50);
                return shot(round(p, deg, 7.2, 2.0), p.add(0, 1.8, 0), 54);
            }
            case E_SWEEP -> {
                return shot(e.add(front.scale(4.8)).add(right.scale(2.0)).add(0, 0.35, 0), e.add(0, 1.6, 0), 70, 6);
            }
            case P_SWEEP -> {
                // the sweep slowed: a half turn round him while it hangs
                double deg = Mth.lerp(smooth(k), -120, 60);
                return shot(round(p, deg, 6.0, 1.5 + Math.sin(Math.PI * k)), p.add(0, 1.7, 0), 56, (float) (6 * Math.sin(Math.PI * k)));
            }
            case E_UPPER -> {
                // the thrown man up through the frame: the camera tilts after him
                float up = smooth(ramp(t, 7, len));
                return shot(e.add(front.scale(6.2)).add(right.scale(-1.5)).add(0, 0.6, 0), e.add(front.scale(2.2)).add(0, 1.5 + 4.5 * up, 0), 62);
            }
            case E_SLAM -> {
                // low and wide as he leaves the ground; high over the blast when he comes down
                if (t < 27) {
                    float kk = t / 27F;
                    return shot(e.add(front.scale(9)).add(right.scale(-6 + 2 * kk)).add(0, 0.8, 0),
                            e.add(0, 1.6 + 2.0 * Math.sin(Math.PI * Math.min(1, kk * 1.1)), 0), 66);
                }
                float kk = (t - 27) / (len - 27);
                return shot(e.add(front.scale(3 - 2 * kk)).add(right.scale(-4)).add(0, 9 - 2 * kk, 0), e, 66 + 6 * kk, 8);
            }
            case P_DOUBLE -> {
                return shot(p.add(front.scale(5.6)).add(right.scale(-3.4 + 2 * k)).add(0, 1.4, 0), p.add(0, 1.6, 0), 48, -5);
            }
            case CHAIN -> {
                // low behind the kneeling Paladin: Helvar over him, the chain between
                Vec3 h = p.add(front.scale(6));
                return shot(p.add(front.scale(-2.6)).add(right.scale(1.6)).add(0, 0.7, 0), h.add(0, 5.5 - 1 * k, 0), 60, -6);
            }
            case CANDLE -> {
                return shot(e.add(front.scale(5.2 - 1.4 * smooth(k))).add(right.scale(0.8)).add(0, 0.9, 0), e.add(front.scale(0.6)).add(0, 1.2, 0), 46);
            }
            case CURSED -> {
                Vec3 eyes = p.add(0, PAL_EYES, 0);
                return shot(p.add(front.scale(4.2 - 1.2 * smooth(k))).add(0, 0.5, 0), eyes.add(0, -0.8 + 0.8 * smooth(k), 0), 50 - 8 * k);
            }
            case EYES -> {
                Vec3 eyes = e.add(0, ENF_EYES, 0);
                return shot(eyes.add(front.scale(1.6 - 0.4 * smooth(k))).add(0, 0.02, 0), eyes, 32);
            }
            case THRONE -> {
                // a crane down onto his throne, the two at his sides, his host down the aisle
                Vec3 st = seat();
                float d = smooth(k);
                Vec3 eye = st.add(front.scale(Mth.lerp(d, 34, 22))).add(0, Mth.lerp(d, 24, 2.4), 0);
                return shot(eye, st.add(0, Mth.lerp(d, 2, 6.5), 0), Mth.lerp(d, 56, 46));
            }
            case FOUR -> {
                // low in front of them, falling back as they come on
                Vec3 m = fourAt(FOUR_WARP.at(t), 0);
                return shot(m.add(front.scale(-5.5 - 0.6 * k)).add(0, 0.7, 0), m.add(0, 1.5, 0), 62, 2);
            }
            case P_RAISE -> {
                return shot(p.add(front.scale(3.0)).add(right.scale(0.8)).add(0, 0.4, 0), p.add(0, 2.4, 0), 52, -8);
            }
            case E_DRAW -> {
                return shot(e.add(front.scale(2.6)).add(right.scale(-0.7)).add(0, 0.9, 0), e.add(0, 1.6, 0), 48, 8);
            }
            case P_CLASH -> {
                // side on to the blades locked between them, creeping in
                Vec3 mid = p.add(front.scale(1.3));
                return shot(mid.add(right.scale(4.6 - 1.4 * smooth(k))).add(0, 1.9, 0), mid.add(0, 2.0, 0), 44);
            }
            case E_CLASH -> {
                double deg = Mth.lerp(smooth(k), 55, -10);
                return shot(round(e, deg, 5.0, 1.4), e.add(front.scale(1.2)).add(0, 1.4, 0), 52);
            }
            case P_END -> {
                // the killing blow in bullet time: three quarters round him, ending on his visor as his soul goes up
                float u = P_END_WARP.at(t);
                if (t < 56) {
                    float kk = smooth(t / 56F);
                    double deg = Mth.lerp(kk, -200, 70);
                    return shot(round(p, deg, 6.0 - 1.6 * kk, 2.2), p.add(0, 1.9 + 0.4 * kk, 0), 54);
                }
                float kk = smooth((t - 56) / (len - 56));
                Vec3 eyes = p.add(0, PAL_EYES - 0.8 * Math.min(1, u / 60F), 0);
                return shot(eyes.add(front.scale(2.4 - 0.9 * kk)).add(0, 0.6, 0), eyes.add(0, 1.4 * kk, 0), 40);
            }
            case E_END -> {
                // from his side, clear of the two who strike him, creeping in as he goes down
                float kk = smooth(k);
                return shot(round(e, 100, 5.6 - 1.4 * kk, 0.7 + 0.4 * kk), e.add(0, 1.1 + 0.3 * kk, 0), 56 - 8 * kk);
            }
            case BLAZE -> {
                // his visor: thrown in at it
                Vec3 st = seat();
                Vec3 eyes = OpeningKit.eyes("taken", st, front);
                float kk = in(k);
                return shot(eyes.add(front.scale(Mth.lerp(kk, 7, 0.8))).add(0, -0.4 * (1 - kk), 0), eyes, Mth.lerp(kk, 40, 18));
            }
            default -> {
                // Azazel: dead still, a slow drift in
                Vec3 face = azazel();
                return shot(face.add(front.scale(3.4 - 0.7 * smooth(k))), face, 34);
            }
        }
    }

    private Vec3 azazel() {
        return OpeningKit.onGround(a).add(0, 2.2, 0);
    }

    /** One of the four walking in, {@code t} actor ticks in; {@code lane} -1.5..1.5 across (0: their middle). */
    private Vec3 fourAt(float t, double lane) {
        return OpeningKit.onGround(at(14 - 0.11 * t, lane * 2.8, 0));
    }

    // ------------------------------------------------------------------ the bodies

    /** The Paladin's fight cuts: his clip, where in it the cut begins (seconds), how fast it plays. */
    private static final int[][] P_CUTS = {{P_JUMP, 0}, {P_TRIPLE, 1}, {P_SWEEP, 2}, {P_DOUBLE, 3}};
    private static final float[][] P_PLAY = {{1.2F, 1.0F}, {0.45F, 1.3F}, {0.55F, 1.0F}, {0.3F, 1.2F}};
    private static final int[][] E_CUTS = {{E_SLASH, 1}, {E_SWEEP, 2}, {E_UPPER, 4}, {E_SLAM, 6}};
    private static final float[][] E_PLAY = {{0.75F, 1.6F}, {0.2F, 1.5F}, {0.75F, 1.25F}, {0F, 0.9F}};

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        int i = cutAt(s);
        float t = since(s);
        Vec3 p = pal(), e = enf();
        float yaw = c.yaw, back = c.yaw + 180;
        switch (i) {
            case P_JUMP, P_TRIPLE, P_SWEEP, P_DOUBLE -> {
                int n = i == P_JUMP ? 0 : i == P_TRIPLE ? 1 : i == P_SWEEP ? 2 : 3;
                float u = i == P_SWEEP ? P_SWEEP_WARP.at(t) : t;
                Pal.draw("fight", p, yaw, P_CUTS[n][1] + 1, P_PLAY[n][0] + u / 20F * P_PLAY[n][1], 1, 0, s, OpeningKit.light(p, 9), ps, buffers, cam);
                melee[i].draw(p, front, u, ps, buffers, cam);
                if (i == P_JUMP) HadeanFxBridge.shockwave(ps, buffers, cam, p, t - 1.5F, 9, 22, SOUL);
            }
            case E_SLASH, E_SWEEP, E_UPPER, E_SLAM -> {
                int n = i == E_SLASH ? 0 : i == E_SWEEP ? 1 : i == E_UPPER ? 2 : 3;
                Enf.draw("fight", e, yaw, E_CUTS[n][1], E_PLAY[n][0] + t / 20F * E_PLAY[n][1], 1, 0, s, OpeningKit.light(e, 11), ps, buffers, cam);
                melee[i].draw(e, front, t, ps, buffers, cam);
                if (i == E_SLAM) {
                    HadeanFxBridge.shockwave(ps, buffers, cam, e, t - 28.2F, 14, 30, EMBER);
                    HadeanFxBridge.shockwave(ps, buffers, cam, e, t - 32F, 10, 26, 0xE8321A);
                }
            }
            case CHAIN -> {
                Pal.draw("chain", p, yaw, Pal.SLEEP, 0.5F, 0, smooth(ramp(t, 0, 8)), s, OpeningKit.light(p, 6), ps, buffers, cam);
                Vec3 h = p.add(front.scale(6));
                HelvarAnims.Frame f = HelvarAnims.Frame.of("animation.idle1", (s / 20F) % Math.max(0.1F, HelvarAnims.length("animation.idle1")));
                f.add("g_harvest", 0, smooth(ramp(t, 0, 6)));
                OpeningKit.helvar("taken_stand", h, back, f, s, OpeningKit.light(h, 6), ps, buffers, cam);
                Vec3 hand = h.add(front.scale(-1.6)).add(right.scale(-1.2)).add(0, 4.4, 0);
                HelvarFx.chain(ps, buffers, cam, hand, p.add(0, 1.6, 0), HelvarFx.argbA(SOUL, 0.9F * ramp(t, 2, 6)), s);
                buffers.endBatch();
            }
            case CANDLE -> {
                Enf.draw("candle", e, yaw, Enf.GUARD, 0, 0, 1, s, OpeningKit.light(e, 4), ps, buffers, cam);
                Vec3 candle = e.add(front.scale(1.7)).add(0, 1.1, 0);
                HadeanFxBridge.flame(ps, buffers, cam, candle, 0.3F, SOUL, 0.95F, s, 3);
                HelvarFx.light(ps, buffers, cam, candle, 3.5F, HelvarFx.argbA(0x38B8FF, 0.35F), HelvarFx.GLOW, 0);
                for (int j = 0; j < 4; j++) {
                    Vec3 post = OpeningKit.onGround(round(e, 45 + 90 * j, 3.2, 0));
                    HadeanFxBridge.chain(ps, buffers, cam, post.add(0, 0.1, 0), e.add(0, 1.3, 0), 0.8F, 0.9F, SOUL, s, j);
                }
                buffers.endBatch();
            }
            case CURSED -> {
                Pal.draw("cursed", p, yaw, Pal.AWAKEN, 8.6F + t / 20F, 1, 0, s, OpeningKit.light(p, 6), ps, buffers, cam);
                float lit = smooth(ramp(t, 4, 10));
                eyes(ps, buffers, cam, p.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.16, SOUL, lit, 0.35F);
            }
            case EYES -> {
                Enf.draw("eyes", e, yaw, Enf.GUARD, 0, 0, 0, s, OpeningKit.light(e, 1), ps, buffers, cam);
                float lit = smooth(ramp(t, 3, 9));
                Vec3 eyes = e.add(0, ENF_EYES, 0).add(front.scale(0.27));
                for (int side = -1; side <= 1; side += 2)
                    HadeanFxBridge.flame(ps, buffers, cam, eyes.add(right.scale(0.11 * side)), 0.08F + 0.05F * lit, EMBER, lit, s, 60 + side);
                buffers.endBatch();
            }
            case THRONE, BLAZE -> {
                Vec3 st = seat();
                HelvarFx.throne(ps, buffers, cam, OpeningKit.throneAt(st, front), front, OpeningKit.THRONE_SCALE, 1, 4);
                HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
                f.add("g_toward", 0, i == BLAZE ? smooth(ramp(t, 0, 8)) : 0);
                f.breathe(s, 0.9F);
                OpeningKit.helvar("taken", OpeningKit.seatedFeet(st, front), c.yaw, f, s, OpeningKit.light(st.add(0, 4, 0), 5), ps, buffers, cam);
                if (i == THRONE) {
                    Vec3 lp = OpeningKit.onGround(st.add(front.scale(7)).subtract(right.scale(6.5)));
                    Vec3 le = OpeningKit.onGround(st.add(front.scale(7)).add(right.scale(6.5)));
                    Pal.draw("guard", lp, yaw, Pal.IDLE, s / 20F, 0, 0, s, OpeningKit.light(lp, 7), ps, buffers, cam);
                    Enf.draw("guard", le, yaw, Enf.GUARD, 0, 0, 0, s, OpeningKit.light(le, 7), ps, buffers, cam);
                    eyes(ps, buffers, cam, lp.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.12, SOUL, 1, 0.35F);
                    for (int row = 0; row < 6; row++) {
                        for (int side = -1; side <= 1; side += 2) {
                            Vec3 q = OpeningKit.onGround(st.add(front.scale(11 + row * 2.6)).add(right.scale(side * 4.2)));
                            OpeningKit.unit(row % 3 == 2 ? OpeningKit.STANDARD : OpeningKit.LEGIONARY, "aisle" + row + side, q, c.yaw - 90 * side, s + row, 0, 0, -1, 0, ps, buffers, cam);
                        }
                    }
                }
                buffers.endBatch();
            }
            case FOUR -> {
                float u = FOUR_WARP.at(t);
                for (int j = 0; j < 4; j++) {
                    Vec3 q = fourAt(u, j - 1.5);
                    OpeningKit.player(OpeningKit.CAST[j], q, back, u, u * 0.5F, 0.9F, -1, null, 0, 0, 0, OpeningKit.light(q, 8), ps, buffers, cam);
                }
                // soul-fire burning behind them
                for (int j = 0; j < 7; j++) {
                    Vec3 f = OpeningKit.onGround(at(20 - 0.11 * u + (j % 2) * 1.5, (j - 3) * 2.2, 0)).add(0, 0.3, 0);
                    HadeanFxBridge.flame(ps, buffers, cam, f, 0.9F, SOUL, 0.8F, s, j);
                }
                buffers.endBatch();
            }
            case P_RAISE, P_CLASH -> {
                Pal.draw("raise", p, yaw, Pal.PARRY, Math.min(0.75F, t / 20F * 1.4F), 1, 0, s, OpeningKit.light(p, 9), ps, buffers, cam);
                eyes(ps, buffers, cam, p.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.12, SOUL, 1, 0.35F);
                if (i == P_CLASH) {
                    Vec3 q = OpeningKit.onGround(p.add(front.scale(2.4)));
                    float press = (float) Math.sin(t * 0.9) * 0.04F;
                    OpeningKit.player(OpeningKit.CAST[3], q.add(front.scale(press)), back, s, 0, 0, -1, OpeningKit.STRIKE, 0, -12, 0, OpeningKit.light(q, 9), ps, buffers, cam);
                    sparks(ps, buffers, cam, p.add(front.scale(1.25)).add(0, 2.05, 0), t, SOUL);
                }
            }
            case E_DRAW, E_CLASH -> {
                if (i == E_DRAW) Enf.draw("draw", e, yaw, Enf.GUARD, 0, 0, 0, s, OpeningKit.light(e, 9), ps, buffers, cam);
                else {
                    Enf.draw("clash", e, yaw, Enf.SWEEP, 0.2F + t / 20F * 1.5F, 1, 0, s, OpeningKit.light(e, 9), ps, buffers, cam);
                    Vec3 q = OpeningKit.onGround(e.add(front.scale(2.3)).add(right.scale(0.4)));
                    ActorPose pose = OpeningKit.poseAt(t, new float[]{0, 6, 10, 20}, new ActorPose[]{OpeningKit.GUARD, OpeningKit.WIND, OpeningKit.THRUST, OpeningKit.THRUST});
                    OpeningKit.player(OpeningKit.CAST[0], q, back, s, 0, 0, -1, pose, 0, 0, 0, OpeningKit.light(q, 9), ps, buffers, cam);
                    sparks(ps, buffers, cam, e.add(front.scale(1.2)).add(0, 1.4, 0), t - 9, EMBER);
                }
            }
            case P_END -> {
                float u = P_END_WARP.at(t);
                // the death begins as the blades go in (actor tick 4.5)
                float death = Math.max(0, u - 4.5F);
                Pal.draw("end", p, yaw, death > 0 ? Pal.DEATH : Pal.PARRY, death > 0 ? death / 20F * 1.25F : 0.75F, 1, 0, s, OpeningKit.light(p, 9), ps, buffers, cam);
                ActorPose pose = OpeningKit.poseAt(u, new float[]{0, 2.5F, 4.5F, 8}, new ActorPose[]{OpeningKit.GUARD, OpeningKit.WIND, OpeningKit.THRUST, OpeningKit.THRUST});
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 q = OpeningKit.onGround(round(p, 32 * side, 2.6, 0));
                    float y = yawTo(q, p);
                    OpeningKit.player(OpeningKit.CAST[side < 0 ? 1 : 2], q, y, u, 0, 0, -1, pose, 0, -8, 0, OpeningKit.light(q, 9), ps, buffers, cam);
                }
                // his soul, freed: gold light leaving him and rising
                float free = smooth(ramp(u, 5, 9));
                eyes(ps, buffers, cam, p.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.12, SOUL, 1 - free, 0.35F);
                if (free > 0) {
                    for (int j = 0; j < 7; j++) {
                        double rise = (u - 5) * 0.9 + j * 0.6;
                        Vec3 q = p.add(0, 1.6 + rise, 0).add(right.scale(0.25 * Math.sin(j * 1.7 + u)));
                        HelvarFx.light(ps, buffers, cam, q, 0.45F, HelvarFx.argbA(GOLD, 0.7F * free * (1 - j / 8F)), HelvarFx.GLOW, 0);
                    }
                    HelvarFx.light(ps, buffers, cam, p.add(0, 1.8, 0), 2.2F, HelvarFx.argbA(GOLD, 0.18F * free), HelvarFx.GLOW, 0);
                    buffers.endBatch();
                }
                sparks(ps, buffers, cam, p.add(0, 1.6, 0), u - 4.5F, GOLD);
            }
            case E_END -> {
                float u = E_END_WARP.at(t);
                float death = Math.max(0, u - 3.5F);
                Enf.draw("end", e, yaw, death > 0 ? Enf.DEAD : Enf.GUARD, death / 20F, death > 0 ? 1 : 0, 0, s, OpeningKit.light(e, 11), ps, buffers, cam);
                ActorPose pose = OpeningKit.poseAt(u, new float[]{0, 1.5F, 3.2F, 8}, new ActorPose[]{OpeningKit.GUARD, OpeningKit.WIND, OpeningKit.STRIKE, OpeningKit.STRIKE});
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 q = OpeningKit.onGround(round(e, 28 * side, 2.4, 0));
                    OpeningKit.player(OpeningKit.CAST[side < 0 ? 0 : 3], q, yawTo(q, e), u, 0, 0, -1, pose, 0, -6, 0, OpeningKit.light(q, 9), ps, buffers, cam);
                }
                sparks(ps, buffers, cam, e.add(0, 1.4, 0), u - 3.2F, EMBER);
                float fire = 1 - smooth(ramp(u, 4, 12));
                Vec3 eyes = e.add(0, ENF_EYES, 0).add(front.scale(0.27));
                for (int side = -1; side <= 1; side += 2)
                    HadeanFxBridge.flame(ps, buffers, cam, eyes.add(right.scale(0.11 * side)), 0.1F, EMBER, fire, s, 70 + side);
                buffers.endBatch();
            }
            default -> {
                // Azazel: nothing but the dark, and the part of him that shows
                OpeningKit.backdrop(OpeningKit.onGround(a), 60, 0x000000, 0x000000, ps, buffers, cam);
                face(ps, buffers, cam, t);
            }
        }
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** Two points of light, eyes, {@code gap} apart across the frame. */
    private void eyes(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, double gap, int rgb, float k, float size) {
        if (k <= 0.01F) return;
        for (int side = -1; side <= 1; side += 2)
            HelvarFx.light(ps, buffers, cam, at.add(right.scale(gap * side)), size, HelvarFx.argbA(rgb, 0.95F * k), HelvarFx.FLARE, 0);
        HelvarFx.light(ps, buffers, cam, at, size * 4, HelvarFx.argbA(rgb, 0.2F * k), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    /** Steel on steel: a burst of light where the blades meet, {@code age} ticks after. */
    private void sparks(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float age, int rgb) {
        if (age < -1 || age > 8) return;
        float k = 1 - Mth.clamp(age / 8F, 0, 1);
        HelvarFx.light(ps, buffers, cam, at, 0.8F + 1.6F * k, HelvarFx.argbA(0xFFFFFF, 0.9F * k), HelvarFx.FLARE, age * 0.4F);
        HelvarFx.light(ps, buffers, cam, at, 2.6F * k, HelvarFx.argbA(rgb, 0.5F * k), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    /** Azazel's face in the dark: two red eyes open, then a smile, wide, under them. Nothing else of him. */
    private void face(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float t) {
        Vec3 f = azazel();
        float open = smooth(ramp(t, 4, 14));
        float smile = smooth(ramp(t, 16, 40));
        float out = 1 - smooth(ramp(t, 52, 60));
        // the faintest red on the dark where his face is, so it reads as a face and not two lights
        HelvarFx.light(ps, buffers, cam, f.add(0, -0.15, 0), 2.6F, HelvarFx.argbA(0x400008, 0.5F * open * out), HelvarFx.GLOW, 0);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eye = f.add(right.scale(0.21 * side)).add(0, 0.05, 0);
            HelvarFx.light(ps, buffers, cam, eye, 0.18F + 0.08F * open, HelvarFx.argbA(0xFF2436, 0.95F * open * out), HelvarFx.FLARE, 0);
            HelvarFx.light(ps, buffers, cam, eye, 0.6F, HelvarFx.argbA(0xC0101C, 0.35F * open * out), HelvarFx.GLOW, 0);
        }
        buffers.endBatch();
        if (smile <= 0.01F) return;
        // the smile: a thin crescent of light, growing out from its middle
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int n = 24;
        double half = 0.34 * smile;
        for (int j = 0; j < n; j++) {
            double x0 = -half + 2 * half * j / n, x1 = -half + 2 * half * (j + 1) / n;
            Vec3 p0 = f.add(right.scale(x0)).add(0, -0.34 + 2.2 * x0 * x0, 0).add(front.scale(0.02));
            Vec3 p1 = f.add(right.scale(x1)).add(0, -0.34 + 2.2 * x1 * x1, 0).add(front.scale(0.02));
            float mid = 1 - (float) Math.abs((x0 + x1) * 0.5 / Math.max(0.01, half));
            Draw.strip(g, ps, cam, p0, p1, 0.025 + 0.05 * mid * smile, Draw.argb(out, 1F, 0.25F, 0.3F), Draw.argb(0.25F * out, 0.7F, 0F, 0.05F));
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the smile's own faint glow, so it reads at a distance
        HelvarFx.light(ps, buffers, cam, f.add(0, -0.3, 0).add(front.scale(0.03)), 0.9F * smile, HelvarFx.argbA(0xFF2436, 0.35F * smile * out), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    @Override
    void tick(int s) {
        int i = cutAt(s);
        float t = since(s);
        RandomSource rnd = c.random(s);
        if (i == E_SLAM && Math.abs(t - 28.2F) < 0.6F) {
            for (int j = 0; j < 40; j++) {
                Vec3 v = new Vec3(rnd.nextDouble() - 0.5, rnd.nextDouble() * 0.5, rnd.nextDouble() - 0.5).scale(0.5);
                Ember.drift(enf().add(0, 0.3, 0), v, rnd.nextFloat() < 0.4F ? "minecraft:lava" : "minecraft:flame", 30, 0.18F, 0xFFFFFF, 1F);
            }
        }
        if (i == E_END && Math.abs(E_END_WARP.at(t) - 3.6F) < 0.2F) {
            for (int j = 0; j < 30; j++) {
                Vec3 v = new Vec3(rnd.nextDouble() - 0.5, rnd.nextDouble() * 0.3, rnd.nextDouble() - 0.5).scale(0.08);
                Ember.drift(enf().add(0, 1.2, 0), v, "minecraft:flame", 80, 0.14F, 0xFFFFFF, 1F);
            }
        }
        if ((i == CHAIN || i == CURSED || i == THRONE) && s % 2 == 0) {
            Vec3 p = (i == THRONE ? seat() : pal()).add((rnd.nextDouble() - 0.5) * 10, rnd.nextDouble() * 5, (rnd.nextDouble() - 0.5) * 10);
            Ember.drift(p, new Vec3(0, 0.03, 0), "minecraft:soul_fire_flame", 60, 0.14F, 0xFFFFFF, 0.6F);
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        int i = cutAt(s);
        float t = since(s);
        // in from the verse's white
        OpeningKit.wash(g, w, h, 0xFFFFFF, 1 - smooth(ramp(s, START, START + 6)));
        // a white hit on the first beat of each fight cut
        if (i <= P_DOUBLE && t < 3) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.3F * (1 - t / 3F));
        // speed lines through the fights' blows and the slowed sweep
        if (i == P_SWEEP) OpeningKit.speedLines(g, w, h, 0.5F * ramp(t, 5, 8) * (1 - ramp(t, 14, 17)), 0xBFF6FF, (long) (s * 0.3F));
        if (i == E_SLAM && t > 27 && t < 34) OpeningKit.speedLines(g, w, h, 0.9F * (1 - (t - 27) / 7F), 0xFFD0A0, (long) s);
        // the break's stabs: an impact frame, then the slowed blow in speed lines
        for (float b : new float[]{B1, B2, B3}) {
            float d = s - b;
            if (d >= 0 && d < 2.5F) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.85F * (1 - d / 2.5F));
        }
        if (i == P_END) OpeningKit.speedLines(g, w, h, 0.6F * ramp(t, 3, 6) * (1 - ramp(t, 50, 58)), 0xFFE0A0, (long) (s * 0.25F));
        if (i == E_END) OpeningKit.speedLines(g, w, h, 0.6F * ramp(t, 2, 5) * (1 - ramp(t, 30, 36)), 0xFFB070, (long) (s * 0.25F));
        if (i == BLAZE) {
            OpeningKit.speedLines(g, w, h, in(ramp(t, 0, length(i))), 0xDFF6FF, (long) s);
            OpeningKit.wash(g, w, h, 0xFFFFFF, in(ramp(t, length(i) - 5, length(i))));
        }
        // Azazel: out of the white into black; at the end, black
        if (i == AZAZEL) {
            OpeningKit.wash(g, w, h, 0xFFFFFF, 1 - smooth(ramp(t, 0, 4)));
            OpeningKit.wash(g, w, h, 0x000000, smooth(ramp(t, 56, 60)));
        }
    }

    @Override
    CineScript.Fog fog(float s) {
        int i = cutAt(s);
        if (i == AZAZEL) return new CineScript.Fog(1, 6, 0, 0, 0);
        if (i == CANDLE || i == EYES || i == CHAIN || i == CURSED) return new CineScript.Fog(1, 18, 0.004F, 0.006F, 0.012F);
        return new CineScript.Fog(1, 52, 0.05F, 0.016F, 0.014F);
    }

    // ------------------------------------------------------------------ the two, through their own mods (each class loads only with its mod)

    /** The Possessed Paladin's moves, by number, so this class names nothing of Legendary Monsters. */
    private static final class Pal {
        static final int IDLE = 0, SLEEP = 7, AWAKEN = 8, DEATH = 9, PARRY = 6;

        /** {@code move}: 0 idle, 1 jump slash, 2 triple, 3 sweep, 4 double, 6 parry, 7 sleep, 8 awaken, 9 death. */
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            if (!OpeningKit.paladin()) return;
            PalImpl.draw(key, at, yaw, move, sec, w, kneel, time, light, ps, buffers, cam);
        }
    }

    private static final class PalImpl {
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            var m = switch (move) {
                case 1 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.JUMP_SLASH;
                case 2 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.TRIPLE;
                case 3 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.SWEEP;
                case 4 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.DOUBLE;
                case 6 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.PARRY;
                case 7 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.SLEEP;
                case 8 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.AWAKEN;
                case 9 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.DEATH;
                default -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.IDLE;
            };
            com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.draw(key, at, yaw, m, sec, w, kneel, time, light, 0, ps, buffers, cam);
        }
    }

    /** The Hadean Enforcer's moves, by number. */
    private static final class Enf {
        static final int GUARD = 0, SWEEP = 2, DEAD = 8;

        /** {@code move}: 0 guard, 1 slash, 2 sweep, 3 double sweep, 4 uppercut, 5 kick, 6 jump, 8 dead. */
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            if (!OpeningKit.enforcer()) return;
            EnfImpl.draw(key, at, yaw, move, sec, w, kneel, time, light, ps, buffers, cam);
        }
    }

    private static final class EnfImpl {
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            var m = switch (move) {
                case 1 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.SLASH;
                case 2 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.SWEEP;
                case 3 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.DOUBLE_SWEEP;
                case 4 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.UPPERCUT;
                case 5 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.KICK;
                case 6 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.JUMP;
                case 8 -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.DEAD;
                default -> com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.GUARD;
            };
            com.groid.cinematics.compat.hadean.client.HadeanOpening.draw(key, at, yaw, m, sec, w, kneel, time, light, 0, ps, buffers, cam);
        }
    }

    /** The Enforcer's fire drawing (Hadean Breathe's own textures are not needed: our fx), used for flames, chains and shockwaves here. */
    private static final class HadeanFxBridge {
        static void flame(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 p, float size, int rgb, float a, float time, int seed) {
            com.groid.cinematics.compat.hadean.client.HadeanFx.flame(ps, buffers, cam, p, size, rgb, a, time, seed);
        }

        static void chain(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, float taut, float alpha, int rgb, float time, int seed) {
            com.groid.cinematics.compat.hadean.client.HadeanFx.chain(ps, buffers, cam, a, b, taut, alpha, rgb, time, seed);
        }

        static void shockwave(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 at, float age, double reach, int life, int rgb) {
            if (age < 0 || age > life) return;
            com.groid.cinematics.compat.hadean.client.HadeanFx.shockwave(ps, buffers, cam, at, age, reach, life, rgb);
        }
    }
}
