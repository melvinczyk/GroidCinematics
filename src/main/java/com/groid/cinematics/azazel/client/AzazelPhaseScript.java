package com.groid.cinematics.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.azazel.AzazelBeats;
import com.groid.cinematics.client.CineCamera;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.azazel.client.AzazelStage.*;

/**
 * <b>The Mask Cracks</b> (phase 1, half health) and <b>Only a Hand</b> (phase 2, a quarter), as {@link AzazelBeats.Phase} lays them out.
 * The mod swaps his look at these thresholds (a damaged texture, then a broken model); the scene is the moment it happens: the
 * blow, the mask breaking, two short things said, and his wings spread over a ring of gold that goes out through the hall.
 */
public final class AzazelPhaseScript implements CineScript {
    private static final AzazelBeats.Phase B = new AzazelBeats.Phase();
    private static final String K = "cine.groidcinematics.azazel.";

    private final int phase;
    private final AzazelTalk.Line[] lines;
    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;

    public AzazelPhaseScript(int phase) {
        this.phase = phase;
        lines = new AzazelTalk.Line[]{new AzazelTalk.Line(K + "phase" + phase + ".a", B.a, B.aEnd, B.aUntil),
                new AzazelTalk.Line(K + "phase" + phase + ".b", B.b, B.bEnd, B.bUntil)};
    }

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        var e = Ghost.actor("netherman:azazel", "azazel_cine");
        actor = e instanceof AzazelEntity a ? a : null;
        if (actor != null) {
            var d = actor.getEntityData();
            d.set(AzazelEntity.IS_AGGRO, true);
            d.set(AzazelEntity.ATTACK_STATE, 2);
            // as he was a moment ago: the mask unbroken until it breaks
            d.set(AzazelEntity.PHASE_STATE, phase - 1);
        }
    }

    private Vec3 chest(SceneCtx c) {
        return c.anchor.add(0, 2.3, 0);
    }

    private Vec3 head(SceneCtx c) {
        return c.anchor.add(0, 3.5, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 head = head(c), chest = chest(c);
        if (t < B.crack) {
            // the blow, from the side, wide
            double k = smooth(prog(T, 0, B.crack));
            return new Shot(polar(c, 13 - 1.5 * k, 28 - 6 * k, 2.0), chest, 68, (float) (-2 + 2 * k), t == 0);
        }
        if (t < B.a) {
            // in on the mask as it breaks
            double k = smooth(prog(T, B.crack, B.a));
            return new Shot(P(c, 9.0 - 2.2 * k, 0.4, 3.9), head.add(0, 0.05, 0), 40 - 8 * (float) k, (float) (1.2 * Math.sin(k * 4)), t == B.crack);
        }
        if (t < B.wings) {
            // while he speaks: medium, drifting round
            double k = smooth(prog(T, B.a, B.wings));
            return new Shot(polar(c, 9.5 - 1.0 * k, 4 + 22 * k, 2.4), chest.add(0, 0.9, 0), 58, (float) (-1.5 * k), t == B.a);
        }
        // the wings: pulled back and low as they open
        double k = smooth(prog(T, B.wings, B.release));
        return new Shot(polar(c, 10 + 4 * k, 12 - 8 * k, 1.2 + 0.4 * k), chest.add(0, 0.9, 0), 78 - 6 * (float) k, (float) (2 * k), t == B.wings);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        if (actor != null) {
            actor.tickCount++;
            if (t == 0) actor.tickCount = 0;
            var d = actor.getEntityData();
            if (t == B.crack) d.set(AzazelEntity.PHASE_STATE, phase);
            if (t == B.a - 6) d.set(AzazelEntity.ATTACK_STATE, 0);
            if (t == B.wings) d.set(AzazelEntity.ATTACK_STATE, 1);
            if (t == B.wings + 70) d.set(AzazelEntity.ATTACK_STATE, 0);
        }
        AzazelTalk.cues(c, lines, t);
        if (t == 0) {
            CineFx.flash(0xFFE0B0, 0.4F, 0.08F);
            CineFx.vignette(0.55F);
            CineFx.shake(floor, 40, 0.3F, 20);
            CineSound.at("netherman:azazel_damage" + (1 + rnd.nextInt(2)), chest(c), 4F, 0.7F);
        }
        if (t == B.crack) {
            CineSound.at("netherman:azazel_phase", head(c), 4F, 0.8F);
            CineSound.at("minecraft:entity.glass.break", head(c), 3F, 0.7F);
            CineFx.shake(floor, 30, 0.25F, 16);
            for (int i = 0; i < 40; i++) {
                Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.3, 0.05 + rnd.nextDouble() * 0.12, (rnd.nextDouble() - 0.5) * 0.3);
                Ember.drift(head(c).add(c.front.scale(0.5)), v.scale(-1).add(0, 0.2, 0), "minecraft:flame", 40 + rnd.nextInt(30), 0.14F + rnd.nextFloat() * 0.14F, rnd.nextBoolean() ? GOLD : PALE, 1F);
            }
        }
        if (t >= B.crack && t < B.a && t % 3 == 0) {
            Ember.drift(head(c).add(c.front.scale(0.5)).add((rnd.nextDouble() - 0.5) * 1.2, (rnd.nextDouble() - 0.5) * 1.2, 0), new Vec3(0, -0.06, 0), "minecraft:flame", 30, 0.12F, GOLD, 0.9F);
        }
        if (t == B.a) CineSound.at("netherman:giant_bell", floor, 2.4F, 0.5F);
        if (t == B.b) CineSound.at("netherman:giant_bell", floor, 2.4F, 0.42F);
        if (t == B.wings) {
            CineSound.at("netherman:wing1", chest(c), 4F, 0.6F);
            CineSound.at("netherman:azazel_idle4", chest(c), 4F, 0.8F);
        }
        if (t == B.shock) {
            CineSound.at("netherman:shock", floor, 4F, 0.6F);
            CineSound.at("netherman:flash", floor, 3F, 0.8F);
            CineFx.flash(PALE, 0.4F, 0.06F);
            CineFx.shake(floor, 40, 0.3F, 24);
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        drawCracks(c, ps, buffers, cam, T);
        drawShock(c, ps, buffers, cam, T);
        drawActor(c, ps, buffers, cam, partial);
    }

    private void drawActor(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (actor == null) return;
        var e = actor;
        Vec3 p = c.anchor;
        e.setPos(p.x, p.y, p.z);
        e.xo = e.xOld = p.x;
        e.yo = e.yOld = p.y;
        e.zo = e.zOld = p.z;
        e.setYRot(c.yaw);
        e.yRotO = c.yaw;
        e.yBodyRot = c.yaw;
        e.yBodyRotO = c.yaw;
        e.yHeadRot = c.yaw;
        e.yHeadRotO = c.yaw;
        buffers.endBatch();
        ps.pushPose();
        ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, c.yaw, partial, ps, buffers, LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] azazel actor failed to draw", ex);
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** Cracks of light across the mask, growing as it breaks. */
    private void drawCracks(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float k = (float) smooth(prog(T, B.crack, B.crack + 24));
        float fade = 1F - (float) smooth(prog(T, B.a + 20, B.b));
        if (k <= 0.01F || fade <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
        Vec3 h = head(c).add(c.front.scale(0.55));
        for (int i = 0; i < 7 + phase * 3; i++) {
            RandomSource r = c.random(60 + i);
            double a = r.nextDouble() * Math.PI * 2;
            double len = 0.4 + 1.5 * k * (0.6 + r.nextDouble() * 0.6);
            Vec3 d = c.right.scale(Math.cos(a)).add(0, Math.sin(a), 0).scale(len);
            Vec3 side = c.front.scale(0.03);
            int core = Draw.argb(0.8F * k * fade, 1F, 0.9F, 0.55F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
            Draw.quad(g, ps, cam, h.add(side), h.subtract(side), h.add(d).subtract(side), h.add(d).add(side), core, core, edge, edge);
        }
        buffers.endBatch(CineRenderTypes.glowThrough());
    }

    /** The ring of gold through the hall as the wings open. */
    private void drawShock(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float k = (float) prog(T, B.shock, B.shock + 36);
        if (k <= 0 || k >= 1) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double r = 1.5 + 26 * outCubic(k);
        int core = Draw.argb(0.65F * (1 - k), 1F, 0.84F, 0.45F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
        Vec3 ctr = new Vec3(c.anchor.x, floorY + 0.06, c.anchor.z);
        Draw.ring(g, ps, cam, ctr, r - 1.2, r, 120, edge, core);
        Draw.ring(g, ps, cam, ctr, r, r + 0.22, 120, core, edge);
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
        AzazelTalk.draw(g, w, h, lines, c.time(partial), bar);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0F);
    }
}
