package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Drowned Father wakes: after the Fledgling's blast the world goes black, and far off and high, two eyes open in the
 * dark and hold on the player. Nothing else is seen; it never speaks. See {@link TremorBeats.Awaken}.
 */
public final class AwakenScript implements CineScript {
    private static final int EYE = 0x3AE8FF, EYE_HOT = 0xE8FFFF, TITLE = 0x7FEFFF, TITLE_EDGE = 0x0A3A5A;
    private final TremorBeats.Awaken a = new TremorBeats.Awaken();

    private static float ramp(float t, float from, float to) {
        float k = Mth.clamp((t - from) / (to - from), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static int argb(float al, int rgb) {
        return Draw.argb(Mth.clamp(al, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** The camera stands well back from the blast, in the dark. */
    private Vec3 base(SceneCtx c) {
        return c.at(-70 + 6 * ramp(c.t(), 0, a.end), 0, 2.2);
    }

    /**
     * Where the eyes are: ahead of the camera and high, one either side. They are drawn near and small (the fog is a closed
     * dark room, and the fog also dims anything drawn in it), which looks the same as far and huge.
     */
    @Override
    public @Nullable Shot shot(SceneCtx c) {
        Vec3 look = c.at(-70 + dist(c.time(0F)), 0, 7.4);
        return new Shot(base(c), look, 62, c.t() <= 0).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        CineFx.vignette(0.9F);
        if (t == 0) {
            CineFx.fade(1F, 0.3F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.4F);
        }
        if (t == a.lit) CineFx.fade(0F, 0.04F);
        if (t >= a.lit && t % 30 == 10) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.4F);
        if (t == a.eye1 || t == a.eye2) {
            CineFx.shake(c.anchor, 400, 0.5F, 20);
            CineSound.flat("minecraft:entity.elder_guardian.curse", 1.0F, 0.3F);
        }
        if (t == a.stare) CineSound.flat("minecraft:ambient.underwater.enter", 1.0F, 0.3F);
        if (t == a.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.tremor.awaken"), Component.translatable("cine.groidcinematics.tremor.awaken.sub"),
                    TITLE, TITLE_EDGE, 30, 60, 30, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.2F);
        }
    }

    /** How far ahead the eyes are: they loom closer as it stares. */
    private float dist(float time) {
        return 14F - 4F * ramp(time, a.eye2, a.end - 20);
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        // the heartbeat in the glow
        float beat = 0.82F + 0.18F * Mth.sin(time * 0.21F);
        // a last blink near the end, then shut
        float blink = 1F - ramp(time, a.end - 22, a.end - 12) * (1F - ramp(time, a.end - 8, a.end - 2) * 0F);
        for (int side = -1; side <= 1; side += 2) {
            float start = side < 0 ? a.eye1 : a.eye2;
            float open = ramp(time, start, start + 26) * blink;
            if (open <= 0.01F) continue;
            float k = 14F / dist(time);
            Vec3 p = c.at(-70 + dist(time), side * 1.3 * (14F / 14F), 8.4 - 0.4 * (k - 1));
            Vec3 across = c.right;
            double w = 1.15 * k, h = (0.04 + 0.38 * open) * k;
            // the lens of the eye: pointed at both ends, hot in the middle
            Vec3 l = p.subtract(across.scale(w)), r = p.add(across.scale(w)), up = p.add(0, h, 0), dn = p.add(0, -h * 0.8, 0);
            Draw.quad(vc, pose, cam, l, dn, p, p, argb(0F, EYE), argb(0.45F * open * beat, EYE), argb(0.95F * open * beat, EYE_HOT), argb(0.95F * open * beat, EYE_HOT));
            Draw.quad(vc, pose, cam, p, p, r, dn, argb(0.95F * open * beat, EYE_HOT), argb(0.95F * open * beat, EYE_HOT), argb(0F, EYE), argb(0.45F * open * beat, EYE));
            Draw.quad(vc, pose, cam, l, p, p, up, argb(0F, EYE), argb(0.95F * open * beat, EYE_HOT), argb(0.95F * open * beat, EYE_HOT), argb(0.5F * open * beat, EYE));
            Draw.quad(vc, pose, cam, p, r, up, p, argb(0.95F * open * beat, EYE_HOT), argb(0F, EYE), argb(0.5F * open * beat, EYE), argb(0.95F * open * beat, EYE_HOT));
            halo(vc, pose, cam, p, across, 2.6 * k * open, 0.22F * open * beat);
            halo(vc, pose, cam, p, across, 0.9 * k * open, 0.35F * open * beat);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A soft round glow facing the viewer: a fan from a lit middle to nothing. */
    private static void halo(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 p, Vec3 across, double rad, float alpha) {
        int n = 14, mid = argb(alpha, EYE), rim = argb(0F, EYE);
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
            Vec3 v0 = p.add(across.scale(Math.cos(a0) * rad)).add(0, Math.sin(a0) * rad, 0);
            Vec3 v1 = p.add(across.scale(Math.cos(a1) * rad)).add(0, Math.sin(a1) * rad, 0);
            Draw.quad(vc, pose, cam, p, v0, v1, p, mid, rim, rim, mid);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        return new Fog(0.97F, 45, 0F, 0.005F, 0.012F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
