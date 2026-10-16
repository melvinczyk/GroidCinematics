package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.compat.azazel.AzazelBeats;
import com.groid.cinematics.cinema.client.CineCamera;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * <b>The Mask Cracks</b> (phase 1, half health) and <b>The Mask Falls</b> (phase 2, a quarter), as {@link AzazelBeats.Phase} lays them
 * out. The mod swaps his look at these thresholds (a cracked mask, then no mask at all: the small face deep inside the wheel); the
 * scene is the moment it happens. Phase 1: struck, the mask cracks, and he is not afraid ("You strike at the mind that chained gods").
 * Phase 2: the mask is torn off him, and the face behind it tells you this is only his mind; his body sleeps beneath your world.
 */
public final class AzazelPhaseScript implements CineScript {
    private static final float SCALE = 1.1F;

    private final int phase;
    private final AzazelBeats.Phase B;
    private final AzazelTalk.Line[] lines;
    private final AzazelDescentScript.Act[] acts;
    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;

    public AzazelPhaseScript(int phase) {
        this.phase = phase;
        B = new AzazelBeats.Phase(phase);
        lines = new AzazelTalk.Line[]{AzazelTalk.voiced("phase" + phase + "_a", B.a, 20, B.b - 4),
                AzazelTalk.voiced("phase" + phase + "_b", B.b, 30, B.release)};
        acts = phase == 1
                ? new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "recoil", 0), new AzazelDescentScript.Act(26, "loom", 10),
                new AzazelDescentScript.Act(B.b, "tower", 20), new AzazelDescentScript.Act(B.blow - 12, "rage", 5), new AzazelDescentScript.Act(B.blow + 26, "loom", 12)}
                : new AzazelDescentScript.Act[]{new AzazelDescentScript.Act(0, "recoil", 0), new AzazelDescentScript.Act(B.crack + 10, "recoil", 2),
                new AzazelDescentScript.Act(B.crack + 36, "mantle", 16), new AzazelDescentScript.Act(B.b + 20, "mantle", 0),
                new AzazelDescentScript.Act(B.blow - 12, "rage", 5), new AzazelDescentScript.Act(B.blow + 26, "loom", 12)};
    }

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        // as he was a moment ago: the mask whole (phase 1) or cracked (phase 2) until the blow lands on it
        actor = AzazelStage.actor(phase - 1);
    }

    private Vec3 base(SceneCtx c, double T) {
        double hover = 0.2 * Math.sin(T * 0.08);
        return c.anchor.add(0, hover, 0);
    }

    private Vec3 face(SceneCtx c, double T) {
        return AzazelStage.face(base(c, T), SCALE);
    }

    /** When the mask breaks (phase 1) or comes away (phase 2). */
    private int breakAt() {
        return phase == 1 ? B.crack + 8 : B.crack + 14;
    }

    private AzazelAnims.Frame frame(float T) {
        AzazelAnims.Frame f = AzazelDescentScript.perform(acts, T);
        if (phase == 1) {
            // he is not hurt: he looks at you, head tilted, while he says so
            float tilt = (float) (smooth(prog(T, B.a, B.a + 30)) * (1 - smooth(prog(T, B.b, B.b + 20))));
            f.turn("mask", 0, 0, -18 * tilt);
        }
        f.mouth(AzazelTalk.mouth(lines, T));
        return f;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T);
        double up = face.y - c.anchor.y;
        if (t < B.crack) {
            // the blow, wide from the side
            double k = smooth(prog(T, 0, B.crack));
            return new Shot(polar(c, 13 - 1.5 * k, 22 - 6 * k, up - 1.4), face.add(0, 0.5, 0), 70 - 4 * (float) k, (float) (3 - 3 * k), t == 0);
        }
        if (t < B.a) {
            // close on the mask as it breaks
            double k = smooth(prog(T, B.crack, B.a));
            return new Shot(P(c, 10.0 - 1.2 * k, 0.3, up - 0.3), face, 44 - 6 * (float) k, (float) (-1.5 * k), t == B.crack);
        }
        if (t < B.b) {
            double k = smooth(prog(T, B.a, B.b));
            if (phase == 1) return new Shot(P(c, 7.4 - 1.2 * k, -1.3, up - 1.1), face.add(0, 0.3, 0), 56 - 6 * (float) k, (float) (1.5 * k), t == B.a);
            // the face inside the wheel, from below: what was behind the mask
            return new Shot(P(c, 12.0 - 1.6 * k, 0.8, up - 2.0 + 0.4 * k), face, 50 - 8 * (float) k, 0, t == B.a);
        }
        if (t < B.rage) {
            double k = smooth(prog(T, B.b, B.rage));
            if (phase == 1) return new Shot(polar(c, 11 + 1.5 * k, -12 - 6 * k, up - 2.2), face.add(0, 1.6, 0), 66, (float) (-1.5 * k), t == B.b);
            // "...and it hears you": in to the face, as close as it will let you
            return new Shot(P(c, 10.0 - 1.5 * k, 0, up - 0.1), face, 30 - 6 * (float) k, (float) (0.6 * Math.sin(T * 0.07)), t == B.b);
        }
        // the wings come down: low in front, then thrown back
        double k = smooth(prog(T, B.rage, B.blow));
        double back = outCubic(prog(T, B.blow, B.blow + 16));
        return new Shot(P(c, 9.0 - 1.2 * k + 5 * back, 0.3, up - 2.4 + 0.3 * back), face.add(0, 0.5, 0), 62 - 4 * (float) k + 12 * (float) back, (float) (-3 * back * (1 - prog(T, B.blow + 16, B.release))), t == B.rage);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        double T = t;
        Vec3 face = face(c, T);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        if (actor != null) actor.tickCount++;
        AzazelTalk.cues(c, lines, t);
        if (t == 0) {
            CineFx.tint(CRIMSON, 0.14F);
            CineFx.vignette(0.65F);
            CineFx.flash(PALE, 0.4F, 0.08F);
            CineFx.shake(face, 40, 0.3F, 16);
            CineSound.at("netherman:azazel_damage" + (1 + rnd.nextInt(2)), face, 4F, 0.7F);
            CineSound.at("netherman:azazel_phase", face, 3F, 0.6F);
        }
        if (t == breakAt()) {
            if (actor != null) actor.getEntityData().set(AzazelEntity.PHASE_STATE, phase);
            CineSound.at("netherman:statue_hurt" + (1 + rnd.nextInt(3)), face, 4F, phase == 1 ? 0.7F : 0.5F);
            CineSound.at("minecraft:block.glass.break", face, 3F, 0.5F);
            CineFx.flash(phase == 1 ? GOLD : CRIMSON, phase == 1 ? 0.35F : 0.6F, 0.06F);
            CineFx.shake(face, 30, phase == 1 ? 0.2F : 0.45F, 18);
            // gold off the mask: a few flakes (it cracks) or all of it in pieces (it comes away)
            int n = phase == 1 ? 40 : 140;
            for (int i = 0; i < n; i++) {
                Vec3 at = face.add(c.front.scale(0.8)).add(c.right.scale((rnd.nextDouble() - 0.5) * 1.4)).add(0, (rnd.nextDouble() - 0.5) * 1.4, 0);
                Vec3 v = c.front.scale(0.06 + rnd.nextDouble() * (phase == 1 ? 0.08 : 0.25)).add(c.right.scale((rnd.nextDouble() - 0.5) * 0.2)).add(0, rnd.nextDouble() * 0.15, 0);
                Ember.drift(at, v, rnd.nextInt(3) == 0 ? "minecraft:glitter_4" : "minecraft:flame", 30 + rnd.nextInt(30), 0.12F + rnd.nextFloat() * 0.14F, rnd.nextBoolean() ? GOLD : HONEY, 1F);
            }
            if (phase == 2) CineFx.tint(BLOOD, 0.25F);
        }
        if (phase == 2 && t == B.a - 6) CineSound.at("netherman:breath_azazel", face, 3F, 0.4F);
        if (phase == 2 && t == B.b + 30) CineSound.at("netherman:whisper", face, 3F, 0.45F);
        if (phase == 1 && t == B.rage - 4) CineSound.at("netherman:laugh", face, 3F, 0.55F);
        if (t == B.rage + 6) CineSound.at("netherman:spinning_wheel", face, 3F, 0.6F);
        if (t == B.blow) {
            CineSound.at("netherman:shock", floor, 4F, 0.55F);
            CineSound.at("netherman:roar", face, 4F, 0.55F);
            CineSound.at("netherman:giant_bell", floor, 3F, 0.5F);
            CineFx.flash(PALE, 0.65F, 0.05F);
            CineFx.shake(floor, 50, 0.5F, 24);
            for (int i = 0; i < 90; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.25 + rnd.nextDouble() * 0.5;
                Ember.drift(face, new Vec3(Math.cos(a) * s, (rnd.nextDouble() - 0.4) * 0.3, Math.sin(a) * s), "minecraft:flame", 24 + rnd.nextInt(16), 0.14F + rnd.nextFloat() * 0.16F, rnd.nextBoolean() ? GOLD : PALE, 1F);
            }
        }
        // he burns
        for (int i = 0; i < 2; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 6;
            Ember.drift(base(c, T).add(Math.cos(a) * r, 2 + rnd.nextDouble() * 2.4, Math.sin(a) * r), new Vec3(0, 0.04, 0), "minecraft:flame", 20 + rnd.nextInt(14), 0.1F, rnd.nextBoolean() ? HONEY : GOLD, 0.85F);
        }
        if (t == B.release - 10) {
            CineFx.tint(0, 0F);
            CineFx.vignette(0F);
        }
    }

    // ------------------------------------------------------------------ world effects

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        if (T < B.release) drawActor(actor, base(c, T), c.yaw, SCALE, frame(T), ps, buffers, cam, partial);
        Vec3 face = face(c, T);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.3F);
        float rage = (float) (prog(T, B.rage, B.blow) * (1 - prog(T, B.blow, B.blow + 30)));
        Draw.billboard(gv, ps, cam, face.subtract(c.front.scale(0.6)), 9F + 6F * rage, T * 0.003F, Draw.argb((0.2F + 0.3F * rage) * pulse, 1F, 0.62F, 0.25F));
        float talk = AzazelTalk.mouth(lines, T);
        if (phase == 2 && T >= breakAt()) {
            // the face inside the wheel: a red light behind it that swells as it speaks
            float bare = (float) smooth(prog(T, breakAt(), breakAt() + 20));
            Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.3)), 1.6F + 1.4F * talk, 0F, Draw.argb((0.25F + 0.45F * talk) * bare, 1F, 0.15F, 0.12F));
        } else if (talk > 0) {
            Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.8)).add(0, -0.45, 0), 1.2F + talk, 0F, Draw.argb(0.16F * talk, 1F, 0.35F, 0.2F));
        }
        buffers.endBatch(gt);
        // the ring of light the blow sends out
        float k = (float) prog(T, B.blow, B.blow + 30);
        if (k > 0 && k < 1) {
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            double r = 1.5 + 32 * outCubic(k);
            int core = Draw.argb(0.7F * (1 - k), 1F, 0.84F, 0.45F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
            Vec3 ctr = new Vec3(c.anchor.x, floorY + 0.06, c.anchor.z);
            Draw.ring(g, ps, cam, ctr, r - 1.4, r, 120, edge, core);
            Draw.ring(g, ps, cam, ctr, r, r + 0.25, 120, core, edge);
        }
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float T = c.time(partial);
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
    }
}
