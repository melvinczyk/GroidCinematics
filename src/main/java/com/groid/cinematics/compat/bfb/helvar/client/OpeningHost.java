package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.beat;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.in;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.out;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 0:15.75 - 0:31.10, the riff: his host on the march, a cut on every beat or two. The host is a column of his units (legionaries, archers,
 * bearers, drummers, cavaliers on the flanks, charred knights, a few mutant knights; wither skeletons and soul knights in the Nether, soul
 * zombies in the Overworld) marching down the stage toward its front, each one's feet on the ground where it is. The Nether and Overworld
 * cuts fall on the same beats, mirrored, so the edit can take either, or alternate them.
 * <pre>
 *  b0  the spiral dive out of the sky into the ranks      b16 archers draw, and loose on b17
 *  b2  along their marching feet, tilting up              b18 straight down, the formation turning like a clock
 *  b4  a drummer beating the march                        b20 a cavalier's face (dutch)   b21 a legionary's (the other way)
 *  b6  the flyover, high and fast                         b22 on the ground as they march over the camera
 *  b8  a charred knight turns his head to you             b24 the crane: up from the ranks to the whole host
 *  b9  a standard bearer from the ground                  b28 a whip pan across the column
 *  b10 round a mutant knight                              b30 in on the lead legionary
 *  b12 the vertigo down the aisle (a bar)                 b32 they halt and stamp: b32, b33, b34; the verse at 0:31.10
 * </pre>
 */
final class OpeningHost extends OpeningReel {
    static final int NETHER = 0, OVERWORLD = 1, BOTH = 2;
    private static final float START = HelvarOpening.DRUMS, END = HelvarOpening.VERSE;
    /** Marching pace, blocks a tick; when they halt for the stamp. */
    private static final float PACE = 0.085F;
    private static final float HALT = beat(31.6F);
    private static final float[] EDGES = {beat(0), beat(2), beat(4), beat(6), beat(8), beat(9), beat(10), beat(12), beat(16), beat(18), beat(20), beat(21),
            beat(22), beat(24), beat(28), beat(30), beat(32)};
    private static final float[] STAMPS = {beat(32), beat(33), beat(34)};

    private final int variant;
    private final List<Unit> units = new ArrayList<>();

    /** One of the host: its kind, its place in the column at the start (forward, right), its own step and seed. */
    private record Unit(String type, double f0, double r0, float phase, int seed) {}

    OpeningHost(SceneCtx c, int variant) {
        super(c);
        this.variant = variant;
        RandomSource rnd = RandomSource.create(0x5EC0DEL + variant);
        int row = 0;
        for (double f = 6; f > -78; f -= 2.8, row++) {
            for (int lane = -5; lane <= 5; lane++) {
                double r = lane * 2.6 + (row % 2 == 1 ? 0.65 : 0) + (rnd.nextDouble() - 0.5) * 0.4;
                String type;
                boolean flank = Math.abs(lane) == 5;
                if (flank) type = row % 3 == 0 ? OpeningKit.CAVALIER : OpeningKit.LEGIONARY;
                else if (row % 7 == 3 && Math.abs(lane) == 3) type = OpeningKit.DRUMMER;
                else if (row % 6 == 1 && lane == 0) type = OpeningKit.STANDARD;
                else if (row % 9 == 5 && Math.abs(lane) == 1) type = OpeningKit.MUTANT;
                else if (row >= 10 && row <= 12) type = OpeningKit.ARCHER;
                else {
                    float p = rnd.nextFloat();
                    if (p < 0.55F) type = OpeningKit.LEGIONARY;
                    else if (p < 0.72F) type = OpeningKit.CHARRED;
                    else if (p < 0.86F) type = variant == OVERWORLD ? OpeningKit.ZOMBIE : OpeningKit.WITHER;
                    else type = variant == OVERWORLD ? OpeningKit.ZOMBIE : OpeningKit.SOUL_KNIGHT;
                }
                units.add(new Unit(type, f + (rnd.nextDouble() - 0.5) * 0.5, r, rnd.nextFloat() * 4, rnd.nextInt(1 << 20)));
            }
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

    /** Mirror for this cut: the Overworld cuts are the Nether's turned left for right (in the full run, every other cut). */
    private int mirror(float s) {
        int i = OpeningKit.cut(s, EDGES);
        boolean over = variant == OVERWORLD || (variant == BOTH && Math.floorMod(i, 2) == 1);
        return over ? -1 : 1;
    }

    private boolean overworld(float s) {
        return mirror(s) < 0;
    }

    /** How far the column has marched by song time {@code s}. */
    private static double marched(float s) {
        return PACE * (Math.min(s, HALT) - START);
    }

    private Vec3 pos(Unit u, float s) {
        Vec3 p = at(u.f0 + marched(s), u.r0, 0);
        return OpeningKit.onGround(p);
    }

    /** The first unit of {@code type} nearest the column's place ({@code f0}, {@code r0}). */
    private Unit pick(String type, double f0, double r0) {
        Unit best = units.get(0);
        double bd = Double.MAX_VALUE;
        for (Unit u : units) {
            if (!u.type.equals(type)) continue;
            double d = (u.f0 - f0) * (u.f0 - f0) + (u.r0 - r0) * (u.r0 - r0);
            if (d < bd) {
                bd = d;
                best = u;
            }
        }
        return best;
    }

    private Vec3 center(float s) {
        return OpeningKit.onGround(at(-30 + marched(s), 0, 0));
    }

    /** The front rank's middle. */
    private Vec3 lead(float s) {
        return pos(pick(OpeningKit.LEGIONARY, 6, 0), s);
    }

    @Override
    Shot shot(float s) {
        int m = mirror(s);
        Vec3 up = new Vec3(0, 1, 0);
        int i = OpeningKit.cut(s, EDGES);
        float a0 = i < 0 ? START : EDGES[i], a1 = i + 1 < EDGES.length ? EDGES[i + 1] : END;
        float k = Mth.clamp((s - a0) / Math.max(1, a1 - a0), 0, 1);
        Vec3 ctr = center(s);
        switch (Math.max(0, i)) {
            case 0 -> {
                // the dive: out of the sky in a corkscrew, down between the ranks
                float d = out(k);
                double h = Mth.lerp(d, 40, 2.3), rad = Mth.lerp(d, 11, 1.3);
                double th = m * (Math.PI * 1.6 * d);
                Vec3 base = ctr.add(front.scale(4));
                Vec3 eye = base.add(front.scale(Math.cos(th) * rad)).add(right.scale(Math.sin(th) * rad + 1.3)).add(0, h, 0);
                Vec3 look = base.add(front.scale(-6 * d)).add(0, Mth.lerp(d, 0, 1.8), 0);
                return shot(eye, look, Mth.lerp(d, 72, 58), m * 220 * (1 - d));
            }
            case 1 -> {
                // along their feet, the camera keeping pace beside a rank, tilting up as it goes
                Unit u = pick(OpeningKit.LEGIONARY, -14, 2.6 * m);
                Vec3 p = pos(u, s);
                Vec3 eye = p.add(right.scale(-m * 1.4)).add(front.scale(-3 + 4 * k)).add(0, 0.45, 0);
                Vec3 look = p.add(right.scale(m * 3)).add(front.scale(-1 + 4 * k)).add(0, Mth.lerp(smooth(ramp(k, 0.45F, 1)), 0.5, 2.6), 0);
                return shot(eye, look, 50);
            }
            case 2 -> {
                // a drummer beating the march, close
                Unit u = pick(OpeningKit.DRUMMER, -14, 7.8 * m);
                Vec3 p = pos(u, s);
                return shot(p.add(front.scale(3.0 - 0.6 * k)).add(right.scale(m * 1.4)).add(0, 1.9, 0), p.add(0, 1.9, 0), 42, -m * 4);
            }
            case 3 -> {
                // the flyover: high, fast, over the whole column
                Vec3 eye = ctr.add(front.scale(-26 + 40 * k)).add(right.scale(m * 7)).add(0, 19, 0);
                Vec3 look = ctr.add(front.scale(-4 + 40 * k)).add(right.scale(-m * 2));
                return shot(eye, look, 62, m * 8);
            }
            case 4 -> {
                // a charred knight turning his head to the camera
                Unit u = pick(OpeningKit.CHARRED, -6, -4 * m);
                Vec3 p = pos(u, s).add(0, 2.0, 0);
                return shot(p.add(front.scale(1.7)).add(right.scale(m * 0.5)).add(0, 0.05, 0), p, 30, m * 12);
            }
            case 5 -> {
                // a standard bearer from the ground, the banner over him
                Unit u = pick(OpeningKit.STANDARD, -6, 0);
                Vec3 p = pos(u, s);
                return shot(p.add(front.scale(2.6)).add(right.scale(-m * 0.8)).add(0, 0.3, 0), p.add(0, 3.6, 0), 58, -m * 9);
            }
            case 6 -> {
                // round a mutant knight, half a turn
                Unit u = pick(OpeningKit.MUTANT, -20, 2.6 * m);
                Vec3 p = pos(u, s);
                double deg = m * Mth.lerp(smooth(k), -100, 80);
                return shot(round(p, deg, 6.2, 2.3), p.add(0, 2.4, 0), 50);
            }
            case 7 -> {
                // the vertigo: down the aisle, the lens opening as the camera closes, the bearer at the far end held the same size
                Unit u = pick(OpeningKit.STANDARD, -50, 0);
                Vec3 p = pos(u, s);
                float fov = Mth.lerp(in(k), 16, 84);
                double d = 6.6 / Math.tan(Math.toRadians(fov * 0.5));
                return shot(p.add(front.scale(d)).add(right.scale(1.3 - u.r0)).add(0, 2.0, 0), p.add(0, 2.4, 0), fov);
            }
            case 8 -> {
                // the archers from the side: they draw, and loose
                Unit u = pick(OpeningKit.ARCHER, -24, 0);
                Vec3 p = pos(u, s);
                return shot(p.add(right.scale(-m * 13)).add(front.scale(2 - k)).add(0, 1.4, 0), p.add(right.scale(-m * 2)).add(0, 2.2 + 1.4 * k, 0), 46);
            }
            case 9 -> {
                // straight down, the formation turning under the camera like a clock
                Vec3 off = front.scale(0.5);
                return shot(ctr.add(off).add(0, 32 - 4 * k, 0), ctr, 50 - 6 * k, m * 70 * k);
            }
            case 10 -> {
                Unit u = pick(OpeningKit.CAVALIER, -10, 13 * m);
                Vec3 p = pos(u, s).add(0, 2.5, 0);
                return shot(p.add(front.scale(2.4 - 0.5 * k)).add(right.scale(-m * 0.7)).add(0, 0.1, 0), p, 34, 16 * m);
            }
            case 11 -> {
                Unit u = pick(OpeningKit.LEGIONARY, -3, -2.6 * m);
                Vec3 p = pos(u, s).add(0, 2.05, 0);
                return shot(p.add(front.scale(1.9 - 0.4 * k)).add(right.scale(m * 0.4)), p, 32, -16 * m);
            }
            case 12 -> {
                // on the ground, in an aisle: they march over and past the camera
                Vec3 eye = OpeningKit.onGround(at(-2 + marched(beat(22)), 1.3 * m, 0)).add(0, 0.15, 0);
                return shot(eye, eye.add(front.scale(-6)).add(0, 3.2, 0), 84, m * 4);
            }
            case 13 -> {
                // the crane: up out of the ranks to the whole host
                float e = smooth(k);
                Vec3 eye = ctr.add(front.scale(Mth.lerp(e, 8, 34))).add(right.scale(m * Mth.lerp(e, 2, 12))).add(0, Mth.lerp(e, 1.6, 27), 0);
                Vec3 look = ctr.add(front.scale(Mth.lerp(e, 2, -8))).add(0, Mth.lerp(e, 2, 0), 0);
                return shot(eye, look, Mth.lerp(e, 48, 66), -m * 6 * e);
            }
            case 14 -> {
                // the whip: across the column from its flank, gone in a blur
                Vec3 eye = ctr.add(right.scale(m * 17)).add(0, 3, 0);
                float w = smooth(smooth(k));
                Vec3 look = ctr.add(front.scale(Mth.lerp(w, -26, 26)));
                return shot(eye, look, 52);
            }
            case 15 -> {
                // in on the lead legionary
                Vec3 p = lead(s).add(0, 2.2, 0);
                float e = smooth(k);
                return shot(p.add(front.scale(Mth.lerp(e, 7.5, 2.0))).add(right.scale(m * 0.6)).add(0, 0.1, 0), p, Mth.lerp(e, 46, 34));
            }
            default -> {
                // the halt: low and wide in front; each stamp jolts the frame
                Vec3 p = lead(s);
                float jolt = 0;
                for (float st : STAMPS) {
                    float u = s - st;
                    if (u > 0) jolt += (float) (Math.exp(-u * 0.45) * Math.sin(u * 2.2)) * 0.12F;
                }
                Vec3 eye = p.add(front.scale(9.5)).add(right.scale(m * 3)).add(0, 0.6 + jolt, 0);
                return shot(eye, p.add(front.scale(-4)).add(0, 2.4, 0), 70, jolt * 20 * m);
            }
        }
    }

    // ------------------------------------------------------------------ the host

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Shot sh = shot(s);
        Vec3 look = sh.lookAt().subtract(sh.eye()).normalize();
        float stamp = 0;
        for (float st : STAMPS) {
            float u = s - st;
            if (u > -3 && u < 6) stamp = Math.max(stamp, u < 0 ? (u + 3) / 3F : 1 - u / 6F);
        }
        int drawn = 0;
        for (Unit u : units) {
            Vec3 p = pos(u, s);
            Vec3 to = p.subtract(cam);
            double d = to.length();
            if (d > 46 || (d > 5 && to.scale(1 / d).dot(look) < 0.35)) continue;
            if (drawn++ > 170) break;
            float time = s + u.phase;
            boolean marching = s < HALT;
            float walked = (float) (PACE * (Math.min(s, HALT) - START) * 2.2) + u.phase;
            float stride = marching ? 0.75F : 0F;
            // the stamp: each one rises and comes down on the beat
            double hop = stamp > 0 ? 0.18 * Math.sin(Math.PI * Math.min(1F, stamp)) : 0;
            float swing = !marching && stamp > 0.2F ? 1F - stamp : -1F;
            OpeningKit.unit(u.type, "host" + variant + "_" + u.seed, p.add(0, hop, 0), c.yaw, time, walked, stride, swing, 0, ps, buffers, cam);
        }
        // arrows: soul-lit streaks up out of the archers' rank on b17
        float age = s - beat(17);
        if (age > 0 && age < 18) {
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            for (Unit u : units) {
                if (!u.type.equals(OpeningKit.ARCHER)) continue;
                Vec3 p = pos(u, s).add(0, 2.0, 0);
                Vec3 v = front.scale(0.9).add(0, 0.85, 0);
                Vec3 head = p.add(v.scale(age * 1.6));
                Vec3 tail = p.add(v.scale(Math.max(0, age - 3) * 1.6));
                Draw.strip(g, ps, cam, tail, head, 0.07, Draw.argb(0.9F, 0.6F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.6F, 1F));
            }
            buffers.endBatch(CineRenderTypes.glow());
        }
        // the stamps: a ring of dust and soul-light out from the front rank
        for (float st : STAMPS) {
            float u = s - st;
            if (u < 0 || u > 16) continue;
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            Vec3 o = center(s).add(0, 0.12, 0);
            double r = 3 + u * 2.6;
            Draw.ring(g, ps, cam, o.add(front.scale(26)), r, r + 1.6, 64, Draw.argb(0.4F * (1 - u / 16F), 0.5F, 0.85F, 1F), Draw.argb(0, 0.3F, 0.6F, 1F));
            buffers.endBatch(CineRenderTypes.glow());
        }
        // the soul-fire of the host: torches on the bearers' poles, a glow over the column
        for (Unit u : units) {
            if (!u.type.equals(OpeningKit.STANDARD)) continue;
            Vec3 p = pos(u, s);
            if (p.distanceToSqr(cam) > 50 * 50) continue;
            HelvarFx.light(ps, buffers, cam, p.add(0, 4.4, 0), 1.8F, HelvarFx.argbA(0x7FE8FF, 0.55F), HelvarFx.GLOW, 0);
        }
        buffers.endBatch();
    }

    @Override
    void tick(int s) {
        RandomSource rnd = c.random(s);
        // the air of the march: soul-light and ash drifting over the column
        Vec3 ctr = center(s);
        for (int i = 0; i < 2; i++) {
            Vec3 p = ctr.add(front.scale((rnd.nextDouble() - 0.5) * 70)).add(right.scale((rnd.nextDouble() - 0.5) * 36)).add(0, rnd.nextDouble() * 9, 0);
            boolean over = overworld(s);
            Ember.drift(p, new Vec3(0, 0.02 + rnd.nextDouble() * 0.03, 0), over ? "minecraft:soul_fire_flame" : (rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:flame"),
                    80, 0.16F, 0xFFFFFF, 0.6F);
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        // in from the throne's white
        OpeningKit.wash(g, w, h, 0xFFFFFF, 1 - smooth(ramp(s, START, START + 7)));
        // a white hit on every cut of a bar, a stamp's flash, lightning over the Overworld column
        for (float e : new float[]{beat(8), beat(12), beat(16), beat(24)}) {
            float u = s - e;
            if (u >= 0 && u < 5) OpeningKit.wash(g, w, h, overworld(s) ? 0xD8E8FF : 0xBFF6FF, 0.5F * (1 - u / 5F));
        }
        for (float st : STAMPS) {
            float u = s - st;
            if (u >= 0 && u < 4) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.3F * (1 - u / 4F));
        }
        // speed lines through the dive and the whip
        OpeningKit.speedLines(g, w, h, 0.8F * (1 - ramp(s, beat(0), beat(1.6F))), 0xDFF6FF, (long) s);
        float whip = ramp(s, beat(28), beat(29)) * (1 - ramp(s, beat(29), beat(30)));
        OpeningKit.speedLines(g, w, h, whip, 0xFFFFFF, (long) s * 7);
        // out on the verse: black
        OpeningKit.wash(g, w, h, 0x000000, ramp(s, END - 2, END));
    }

    @Override
    CineScript.Fog fog(float s) {
        if (overworld(s)) return new CineScript.Fog(1, 70, 0.012F, 0.016F, 0.03F);
        return new CineScript.Fog(1, 62, 0.07F, 0.018F, 0.015F);
    }
}
