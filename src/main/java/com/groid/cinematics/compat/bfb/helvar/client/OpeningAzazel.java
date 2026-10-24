package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 1:15.40 - 1:18.40, the second verse coming in quiet: Azazel, in the Nether's dark (nothing of it shows). Two red eyes open; a smile, wide,
 * under them; nothing else of him. Then black.
 */
final class OpeningAzazel extends OpeningReel {
    private static final float START = 1508;

    OpeningAzazel(SceneCtx c) {
        super(c);
    }

    @Override
    float from() {
        return HelvarOpening.Part.AZAZEL.from;
    }

    @Override
    float to() {
        return HelvarOpening.Part.AZAZEL.to;
    }

    private Vec3 face() {
        return OpeningKit.onGround(a).add(0, 2.2, 0);
    }

    @Override
    Shot shot(float s) {
        float k = smooth((s - START) / 60F);
        Vec3 f = face();
        return shot(f.add(front.scale(3.4 - 0.7 * k)), f, 34);
    }

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float t = s - START;
        OpeningKit.backdrop(OpeningKit.onGround(a), 60, 0x000000, 0x000000, ps, buffers, cam);
        Vec3 f = face();
        float open = smooth(ramp(t, 4, 14)), smile = smooth(ramp(t, 16, 40)), out = 1 - smooth(ramp(t, 52, 60));
        HelvarFx.light(ps, buffers, cam, f.add(0, -0.15, 0), 2.6F, HelvarFx.argbA(0x400008, 0.5F * open * out), HelvarFx.GLOW, 0);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eye = f.add(right.scale(0.21 * side)).add(0, 0.05, 0);
            HelvarFx.light(ps, buffers, cam, eye, 0.18F + 0.08F * open, HelvarFx.argbA(0xFF2436, 0.95F * open * out), HelvarFx.FLARE, 0);
            HelvarFx.light(ps, buffers, cam, eye, 0.6F, HelvarFx.argbA(0xC0101C, 0.35F * open * out), HelvarFx.GLOW, 0);
        }
        buffers.endBatch();
        if (smile <= 0.01F) return;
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
        HelvarFx.light(ps, buffers, cam, f.add(0, -0.3, 0).add(front.scale(0.03)), 0.9F * smile, HelvarFx.argbA(0xFF2436, 0.35F * smile * out), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        float t = s - START;
        OpeningKit.wash(g, w, h, 0xFFFFFF, 1 - smooth(ramp(t, 0, 4)));
        OpeningKit.wash(g, w, h, 0x000000, smooth(ramp(t, 56, 60)));
    }

    @Override
    CineScript.Fog fog(float s) {
        return new CineScript.Fog(1, 6, 0, 0, 0);
    }
}
