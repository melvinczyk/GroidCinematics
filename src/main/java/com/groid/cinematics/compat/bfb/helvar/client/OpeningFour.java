package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.perform.Warp;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.out;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 0:31.10 - 0:51.35, the verse: the four, one after another (about five seconds, eleven beats, each), in the manner of an anime's cast
 * introductions. Each one:
 * <pre>
 *   0  their gear on a flat field of their colour: the camera climbs them from their boots to their helm as they turn
 *  18  the blade, held up before the face, the camera sliding along it
 *  27  the face, close
 *  36  in the world, against his host: they run in, and the moment the blow lands time all but stops; the camera goes round the blow
 *      (bullet time) while the dead hang in the air, then time comes back and they are thrown
 *  80  the hero shot: low, slow, the dead round their feet; the frame washes their colour and holds for the cut
 * </pre>
 * The stage: the card on a box of colour round the anchor, the fight on the ground there (the host's legionaries, charred knights, soul zombies).
 */
final class OpeningFour extends OpeningReel {
    private static final float START = HelvarOpening.VERSE, END = HelvarOpening.CHORUS;
    private static final float SLOT = (END - START) / 4F;
    private static final float CARD = 18, BLADE = 27, FACE = 36, FIGHT = 80;
    /** In the fight: the run reaches its foes at actor tick RUN; the blow is wound up from WIND and lands at HIT. */
    private static final float RUN = 45, WIND = 44.5F, HIT = 49.4F;
    private static final Warp WARP = Warp.of(0).key(44, 1).key(48.5F, 0.07F).key(70, 0.07F).key(74.5F, 1).key(82, 1).key(86, 0.4F);
    private final OpeningMelee[] melee = new OpeningMelee[4];

    OpeningFour(SceneCtx c) {
        super(c);
        String[][] mix = {{OpeningKit.LEGIONARY, OpeningKit.CHARRED, OpeningKit.LEGIONARY, OpeningKit.ZOMBIE},
                {OpeningKit.ZOMBIE, OpeningKit.LEGIONARY, OpeningKit.CHARRED, OpeningKit.LEGIONARY},
                {OpeningKit.CHARRED, OpeningKit.LEGIONARY, OpeningKit.ZOMBIE, OpeningKit.CHARRED},
                {OpeningKit.LEGIONARY, OpeningKit.ZOMBIE, OpeningKit.LEGIONARY, OpeningKit.CHARRED}};
        for (int i = 0; i < 4; i++) {
            OpeningMelee m = new OpeningMelee("four" + i);
            double[] deg = {-52, -16, 18, 50};
            int[] style = {OpeningMelee.FLY, OpeningMelee.BLAST, OpeningMelee.LAUNCH, OpeningMelee.FLY};
            for (int j = 0; j < 4; j++) m.foe(mix[i][j], deg[j] + (i % 2 == 0 ? 0 : 8), 2.3 + 0.25 * (j % 2), 30 + j * 2, HIT + 0.15F * j, i == 2 && j == 1 ? OpeningMelee.LAUNCH : style[j]);
            m.blow(HIT - 1.2F, 90, -80, OpeningKit.COLOR[i]);
            melee[i] = m;
        }
    }

    @Override
    float from() {
        return START;
    }

    @Override
    float to() {
        return END + 6;
    }

    private int who(float s) {
        return Mth.clamp((int) ((s - START) / SLOT), 0, 3);
    }

    private float local(float s) {
        return s - START - who(s) * SLOT;
    }

    /** Where they stand on the card, and where they fight: the anchor. */
    private Vec3 spot() {
        return OpeningKit.onGround(a);
    }

    /** Where the runner is at actor time {@code t}: in from behind, to the spot at RUN, then still. */
    private Vec3 runner(float t) {
        float k = Mth.clamp((RUN - t) / 10F, 0, 1);
        return OpeningKit.onGround(spot().subtract(front.scale(7.5 * k)));
    }

    @Override
    Shot shot(float s) {
        float u = local(s);
        Vec3 p = spot();
        Vec3 head = p.add(0, 1.62, 0);
        if (u < CARD) {
            // climbing them as they turn
            float k = smooth(u / CARD);
            Vec3 eye = p.add(front.scale(2.3 - 0.3 * k)).add(right.scale(0.55 - 0.9 * k)).add(0, Mth.lerp(k, 0.25, 1.75), 0);
            return shot(eye, p.add(0, Mth.lerp(k, 0.35, 1.7), 0), 42, Mth.lerp(k, 6, -3));
        }
        if (u < BLADE) {
            // along the blade
            float k = (u - CARD) / (BLADE - CARD);
            Vec3 hand = p.add(front.scale(0.62)).add(right.scale(0.36)).add(0, 1.4, 0);
            return shot(hand.add(front.scale(1.15)).add(right.scale(0.55)).add(0, Mth.lerp(k, -0.15, 1.05), 0), hand.add(0, Mth.lerp(k, 0.15, 1.15), 0), 30, -12);
        }
        if (u < FACE) {
            float k = smooth((u - BLADE) / (FACE - BLADE));
            return shot(head.add(front.scale(1.35 - 0.45 * k)).add(right.scale(0.18)).add(0, 0.02, 0), head.add(0, -0.02, 0), 30, 2);
        }
        if (u < FIGHT) {
            float t = WARP.at(u);
            Vec3 r = runner(t);
            if (u < 46) {
                // the chase: low behind the runner
                return shot(r.add(front.scale(-4.8)).add(right.scale(1.6)).add(0, 1.7, 0), r.add(front.scale(4)).add(0, 1.2, 0), 60, -3);
            }
            if (u < 74) {
                // bullet time: round the blow as it hangs
                float k = smooth((u - 46) / 28F);
                double deg = Mth.lerp(k, -150, 70);
                // outside the ring of foes (they stand 2.3-2.6 out), a little above them
                return shot(round(p, deg, 6.2 - 0.5 * Math.sin(Math.PI * k), 2.2 + 0.6 * Math.sin(Math.PI * k)), p.add(front.scale(0.6)).add(0, 1.1, 0), 50, (float) (8 * Math.sin(Math.PI * k)));
            }
            // time comes back: low in front as they are thrown
            float k = (u - 74) / (FIGHT - 74);
            return shot(p.add(front.scale(3.6 + 0.8 * k)).add(right.scale(-0.4)).add(0, 0.45, 0), p.add(0, 1.25, 0), Mth.lerp(out(k), 76, 60));
        }
        // the hero shot
        float k = smooth((u - FIGHT) / (SLOT - FIGHT));
        return shot(p.add(front.scale(4.6 - 1.7 * k)).add(right.scale(-1.1 + 0.3 * k)).add(0, 0.32 + 0.2 * k, 0), p.add(0, 1.6, 0), 56 - 9 * k, 3);
    }

    /** Their body at actor time {@code t} in the fight. */
    private ActorPose fightPose(float t) {
        return OpeningKit.poseAt(t, new float[]{WIND, WIND + 2.5F, HIT - 0.4F, HIT + 1.5F, HIT + 8, HIT + 14},
                new ActorPose[]{ActorPose.of().weight(0), OpeningKit.WIND, OpeningKit.WIND, OpeningKit.STRIKE, OpeningKit.STRIKE, OpeningKit.HERO});
    }

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        int i = who(s);
        float u = local(s);
        String name = OpeningKit.CAST[i];
        int col = OpeningKit.COLOR[i];
        Vec3 p = spot();
        if (u < FACE) {
            // the card: a field of their colour, them lit full and turning
            OpeningKit.backdrop(p, 40, OpeningKit.shade(col, 0.62F), OpeningKit.shade(col, 0.16F), ps, buffers, cam);
            float yaw = c.yaw + (u < CARD ? Mth.lerp(smooth(u / CARD), -38, 12) : u < BLADE ? 12 : 0);
            ActorPose pose = u < CARD ? null : u < BLADE ? OpeningKit.BLADE_UP : null;
            float headYaw = u >= BLADE ? 0 : -8;
            OpeningKit.player(name, p, yaw, s, 0, 0, -1, pose, headYaw, u >= BLADE ? -2 : 4, 0, 0xF000F0, ps, buffers, cam);
            // a rim of their colour behind them
            HelvarFx.light(ps, buffers, cam, p.add(front.scale(-1.2)).add(0, 1.3, 0), 4.5F, HelvarFx.argbA(OpeningKit.shade(col, 1.4F), 0.45F), HelvarFx.GLOW, 0);
            buffers.endBatch();
            return;
        }
        float t = WARP.at(u);
        OpeningMelee m = melee[i];
        m.draw(p, front, t, ps, buffers, cam);
        if (u < FIGHT) {
            boolean running = t < RUN;
            Vec3 r = runner(t);
            ActorPose pose = running ? null : fightPose(t);
            OpeningKit.player(name, r, c.yaw, t, t * 0.62F, running ? 1.5F : 0, -1, pose, 0, 4, 0, OpeningKit.light(r, 9), ps, buffers, cam);
        } else {
            OpeningKit.player(name, p, c.yaw, t, 0, 0, -1, OpeningKit.HERO, 0, -6, 0, OpeningKit.light(p, 9), ps, buffers, cam);
        }
        // the blow's light where it lands
        float age = t - HIT;
        if (age > -1 && age < 6) {
            for (Vec3 hit : m.struck(p, front, HIT - 1, HIT + 1)) {
                HelvarFx.light(ps, buffers, cam, hit, 1.4F * (1 - age / 6F), HelvarFx.argbA(OpeningKit.shade(col, 1.6F), 0.8F * (1 - age / 6F)), HelvarFx.FLARE, age * 0.3F);
            }
            buffers.endBatch();
        }
    }

    @Override
    void tick(int s) {
        float u = local(s);
        if (u < FACE || u >= FIGHT) return;
        int i = who(s);
        RandomSource rnd = c.random(s);
        float t = WARP.at(u);
        // sparks off the blow, hanging in the slowed air
        if (Math.abs(t - HIT) < 0.6F) {
            for (Vec3 hit : melee[i].struck(spot(), front, HIT - 1, HIT + 1)) {
                for (int j = 0; j < 6; j++) {
                    Vec3 v = new Vec3(rnd.nextDouble() - 0.5, rnd.nextDouble() * 0.6, rnd.nextDouble() - 0.5).scale(0.05);
                    Ember.drift(hit, v, "minecraft:soul_fire_flame", 60, 0.12F, 0xFFFFFF, 0.9F);
                }
            }
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        int i = who(s);
        float u = local(s);
        int col = OpeningKit.COLOR[i];
        // a hit of white on each of their cuts
        for (float e : new float[]{0, CARD, BLADE, FACE}) {
            float d = u - e;
            if (d >= 0 && d < 3) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.45F * (1 - d / 3F));
        }
        // the blow: speed lines in their colour while time stands still, an impact frame as it lands
        float still = ramp(u, 47, 50) * (1 - ramp(u, 72, 75));
        OpeningKit.speedLines(g, w, h, 0.55F * still, OpeningKit.shade(col, 1.3F), (long) (s * 0.25F));
        float imp = u - 48;
        if (imp >= 0 && imp < 2) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.6F);
        // the hold at the end: their colour over the frame
        OpeningKit.wash(g, w, h, col, 0.35F * ramp(u, SLOT - 6, SLOT - 1));
        // the chorus comes in white
        OpeningKit.wash(g, w, h, 0xFFFFFF, ramp(s, END - 3, END));
    }

    @Override
    CineScript.Fog fog(float s) {
        float u = local(s);
        if (u < FACE) return null;
        return new CineScript.Fog(0.85F, 56, 0.02F, 0.02F, 0.03F);
    }
}
