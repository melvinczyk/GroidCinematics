package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Actor;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.in;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * Helvar's hall, dark (run it there: the stage is his own throne of bones, as for the throne part):
 * <pre>
 *  1257  a crane down onto him enthroned, his guard before him: the Enforcer he keeps and a mutant soul knight (real, standing), his host
 *        down the aisle
 *  1490  the break's third stab: his visor, thrown in at it, to white
 * </pre>
 * Between them black. Nothing of the hall shows past him: the dark closes in just behind his throne, a veil of black over all of it.
 */
final class OpeningHall extends OpeningReel {
    private static final float TABLEAU = 1257, TABLEAU_END = 1293, BLAZE = HelvarOpening.BREAK3, BLAZE_END = 1508;
    private static final String KEY = "hall";

    OpeningHall(SceneCtx c) {
        super(c);
    }

    @Override
    float from() {
        return HelvarOpening.Part.HALL.from;
    }

    @Override
    float to() {
        return HelvarOpening.Part.HALL.to;
    }

    private boolean tableau(float s) {
        return s >= TABLEAU && s < TABLEAU_END;
    }

    private boolean blaze(float s) {
        return s >= BLAZE && s < BLAZE_END;
    }

    private Vec3 eyes() {
        return OpeningKit.eyes(KEY, a, front);
    }

    @Override
    Shot shot(float s) {
        Vec3 e = eyes();
        if (blaze(s)) {
            float kk = in((s - BLAZE) / (BLAZE_END - BLAZE));
            return shot(e.add(front.scale(Mth.lerp(kk, 7, 0.8))).add(0, -0.4 * (1 - kk), 0), e, Mth.lerp(kk, 40, 18));
        }
        float k = smooth(Mth.clamp((s - TABLEAU) / (TABLEAU_END - TABLEAU), 0, 1));
        Vec3 eye = a.add(front.scale(Mth.lerp(k, 30, 20))).add(0, Mth.lerp(k, 16, 1.6), 0);
        return shot(eye, a.add(0, Mth.lerp(k, 2, 5.5), 0), Mth.lerp(k, 56, 46));
    }

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        if (!tableau(s) && !blaze(s)) return;
        OpeningKit.pile(KEY, a, c.yaw, s, ps, buffers, cam);
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        f.add("g_toward", 0, blaze(s) ? smooth(ramp(s, BLAZE, BLAZE + 8)) : 0);
        f.breathe(s, 0.9F);
        OpeningKit.helvar(KEY, OpeningKit.seatedFeet(a, front), c.yaw, f, s, Actor.light(a.add(0, 2, 0)), ps, buffers, cam);
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        if (!tableau(s) && !blaze(s)) {
            OpeningKit.wash(g, w, h, 0x000000, 1);
            return;
        }
        OpeningKit.wash(g, w, h, 0x000000, 0.5F);
        if (blaze(s)) {
            float t = s - BLAZE;
            if (t < 2.5F) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.85F * (1 - t / 2.5F));
            OpeningKit.speedLines(g, w, h, in(ramp(s, BLAZE, BLAZE_END)), 0xDFF6FF, (long) s);
            OpeningKit.wash(g, w, h, 0xFFFFFF, in(ramp(s, BLAZE_END - 5, BLAZE_END)));
        }
    }

    @Override
    CineScript.Fog fog(float s) {
        // the dark from just past the front of his guard to a few blocks behind his throne, wherever the camera is
        float d = (float) shot(s).eye().distanceTo(a);
        return new CineScript.Fog(1, d + 9, 0, 0, 0, Math.max(0.5F, d - 4));
    }
}
