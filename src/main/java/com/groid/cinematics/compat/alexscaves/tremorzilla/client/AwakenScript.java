package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

/**
 * The Drowned Father wakes, after the Fledgling falls: nothing but the dark, deep under the rock; a rumble; then Dagonzilla's own eyes
 * (Ben's Titans' model, its own glow and its own blink) crack open in it, flicker, open, and hold on the viewer, its head only just
 * there around them. It never speaks. See {@link TremorBeats.Awaken}. The world is not drawn at all: the frame is cleared to black
 * before it is drawn in. Without Ben's Titans two plain eyes stand in.
 */
public final class AwakenScript implements CineScript {
    private static final int EYE = 0x3AE8FF, EYE_HOT = 0xE8FFFF;
    private final TremorBeats.Awaken a = new TremorBeats.Awaken();
    private final boolean titans = ModList.get().isLoaded("benstitans");
    @Nullable private net.minecraft.client.CloudStatus cloudsWere;

    private static float ramp(float t, float from, float to) {
        float k = Mth.clamp((t - from) / (to - from), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static int argb(float al, int rgb) {
        return Draw.argb(Mth.clamp(al, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** The camera: high over where it fell (the world is not drawn, so where does not matter), looking along the scene's front. */
    private static Vec3 eye(SceneCtx c) {
        return c.anchor.add(0, 90, 0);
    }

    /** How far in front of the camera the eyes are: close, creeping closer as it stares, and a lurch in as it roars. */
    private float dist(float time) {
        return 1.3F - 0.45F * ramp(time, a.eye2, a.narrow) - 0.25F * ramp(time, a.narrow, a.narrow + 12);
    }

    /** The lids: shut, a crack (the first light), open, then narrowing on the viewer. */
    private float open(float time) {
        float crack = 0.25F * ramp(time, a.eye1, a.eye1 + 8);
        float wide = 0.75F * ramp(time, a.eye2, a.open);
        return crack + wide - 0.45F * ramp(time, a.narrow, a.narrow + 20);
    }

    /** The glow: fading up out of nothing as they crack and open, then steady, breathing a little. */
    private float glow(float time) {
        if (time < a.eye1) return 0F;
        float g = 0.45F * ramp(time, a.eye1, a.eye2) + 0.55F * ramp(time, a.eye2, a.open);
        float beat = 0.92F + 0.08F * Mth.sin(time * 0.21F);
        return Mth.clamp(g * beat * (1F - ramp(time, a.end - 14, a.end - 2)), 0F, 1F);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        float time = c.time(c.mc().getFrameTime());
        Vec3 eye = eye(c);
        // the faintest drift, as if held by a hand
        Vec3 drift = new Vec3(Math.sin(time * 0.03) * 0.04, Math.sin(time * 0.025 + 1) * 0.03, 0);
        return new Shot(eye.add(drift), eye.add(c.front.scale(dist(time))), 44, c.t() <= 0).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        CineFx.vignette(0.9F);
        if (t == 0) {
            // no clouds over the dark (they are drawn after us)
            var clouds = c.mc().options.cloudStatus();
            if (clouds.get() != net.minecraft.client.CloudStatus.OFF) {
                cloudsWere = clouds.get();
                clouds.set(net.minecraft.client.CloudStatus.OFF);
            }
            CineFx.fade(1F, 1F);
            CineSound.flat("alexscaves:nuclear_explosion_rumble", 0.7F, 0.5F);
        }
        if (t == 4) CineFx.fade(0F, 0.08F);
        if (t == a.rumble) {
            CineSound.flat(titans ? "benstitans:dagonzilla_stomp" : "alexscaves:tremorzilla_stomp", 1F, 0.45F);
            CineFx.shake(c.anchor, 400, 0.25F, 40);
        }
        // its footfalls, far under the sea floor
        if (t >= a.rumble && t % 30 == 10) CineSound.flat(titans ? "benstitans:dagonzilla_stomp" : "alexscaves:tremorzilla_stomp", 0.8F, 0.35F);
        if (t == a.eye1) CineSound.flat(titans ? "benstitans:dagonzilla_charge_normal" : "alexscaves:tremorzilla_charge_normal", 0.7F, 0.5F);
        if (t == a.eye2) {
            CineFx.shake(c.anchor, 400, 0.6F, 24);
            CineSound.flat(titans ? "benstitans:dagonzilla_charge_almost_complete" : "alexscaves:tremorzilla_charge_complete", 0.8F, 0.5F);
            CineSound.flat(titans ? "benstitans:dagonzilla_idle" : "alexscaves:tremorzilla_idle", 1F, titans ? 0.7F : 0.45F);
        }
        if (t == a.narrow) {
            // its own roar, Ben's Titans' (without it, a Tremorzilla's, deeper)
            CineSound.flat(titans ? "benstitans:dagonzilla_roar" : "alexscaves:tremorzilla_roar", 1F, titans ? 0.85F : 0.5F);
            CineFx.shake(c.anchor, 400, 1.0F, 50);
        }
        // no name over it: what woke is kept a secret
        if (t == a.end - 16) CineFx.fade(1F, 0.08F);
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        // nothing of the world: the dark under the rock
        buffers.endBatch();
        RenderSystem.clearColor(0F, 0F, 0F, 1F);
        Minecraft mc = Minecraft.getInstance();
        // Fabulous draws particles (and us) into a target of its own, composited over the main one later: clear both, end on that one
        var particles = mc.levelRenderer.getParticlesTarget();
        if (particles != null) {
            mc.getMainRenderTarget().bindWrite(false);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            particles.bindWrite(false);
            RenderSystem.clearColor(0F, 0F, 0F, 0F);
        }
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        float time = c.time(partial);
        float glow = glow(time);
        if (glow <= 0.002F) return;
        float open = open(time), yaw = c.yaw + 180F;
        // its head tips up a little as it wakes
        float lift = -6F * ramp(time, a.eye2, a.open);
        Vec3 eyes = eye(c).add(c.front.scale(dist(time)));
        if (titans) {
            Vec3 fromRoot = com.groid.cinematics.compat.benstitans.client.DagonEyes.eyesFromRoot(yaw, 1F, open, lift);
            if (fromRoot != null) {
                Vec3 root = eyes.subtract(fromRoot).subtract(cam);
                if (com.groid.cinematics.compat.benstitans.client.DagonEyes.draw(pose, buffers, root, yaw, 1F, open, lift, 0.12F + 0.3F * glow, glow)) return;
            }
        }
        plainEyes(c, pose, buffers, cam, eyes, open, glow);
    }

    /** Without Ben's Titans: two narrow lights. */
    private static void plainEyes(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float open, float glow) {
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int side = -1; side <= 1; side += 2) {
            Vec3 p = at.add(c.right.scale(side * 0.45));
            double w = 0.3, h = 0.02 + 0.09 * open;
            Vec3 l = p.subtract(c.right.scale(w)), r = p.add(c.right.scale(w)), up = p.add(0, h, 0), dn = p.add(0, -h, 0);
            Draw.quad(vc, pose, cam, l, dn, p, up, argb(0F, EYE), argb(0.5F * glow, EYE), argb(glow, EYE_HOT), argb(0.5F * glow, EYE));
            Draw.quad(vc, pose, cam, p, dn, r, up, argb(glow, EYE_HOT), argb(0.5F * glow, EYE), argb(0F, EYE), argb(0.5F * glow, EYE));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public void end(SceneCtx c) {
        if (cloudsWere != null) c.mc().options.cloudStatus().set(cloudsWere);
        cloudsWere = null;
        CineFx.vignette(0);
        CineFx.fade(0F, 0.05F);
    }
}
