package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 1:15.40 - 1:18.40, the second verse coming in quiet: Azazel, in the Nether's dark (nothing of it shows). His own body, the Chariot (Cult
 * of Azazel's model, his own clips): his golden mask comes up out of the black, lit from under in red, close; the jaw drops into its grin.
 * Then black. Nothing without the mod (the dark only).
 */
final class OpeningAzazel extends OpeningReel {
    private static final float START = 1508;
    /** His mask's middle and his mouth, above his feet (the rig's 47 and 41 px). */
    private static final double MASK = 47 / 16.0, MOUTH = 41 / 16.0;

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

    private Vec3 feet() {
        return OpeningKit.onGround(a).add(0, 0.4, 0);
    }

    private Vec3 face() {
        return feet().add(0, (MASK + MOUTH) / 2, 0);
    }

    @Override
    Shot shot(float s) {
        float k = smooth((s - START) / 60F);
        Vec3 f = face();
        return shot(f.add(front.scale(6.2 - 1.6 * k)).add(0, -0.35 + 0.15 * k, 0), f, 38);
    }

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float t = s - START;
        OpeningKit.backdrop(OpeningKit.onGround(a), 60, 0x000000, 0x000000, ps, buffers, cam);
        float up = smooth(ramp(t, 2, 18)), grin = smooth(ramp(t, 22, 46)), out = 1 - smooth(ramp(t, 52, 60));
        Vec3 f = face();
        // the red under him first, then him in it
        HelvarFx.light(ps, buffers, cam, f.add(front.scale(0.9)).add(0, -1.1, 0), 3.2F, HelvarFx.argbA(0x6A000C, 0.55F * up * out), HelvarFx.GLOW, 0);
        buffers.endBatch();
        if (ModList.get().isLoaded("netherman")) Him.draw(feet(), c.yaw, t, up * out, grin, ps, buffers, cam);
    }

    /** The Chariot, through its own mod (loaded only with it). */
    private static final class Him {
        static void draw(Vec3 feet, float yaw, float t, float lit, float grin, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
            var e = com.groid.cinematics.compat.azazel.client.AzazelStage.actor(0);
            if (e == null) return;
            // turned to you ("And you..."), the jaw dropping into the mask's grin
            var frame = com.groid.cinematics.compat.azazel.client.AzazelAnims.Frame.of("tower", 0.6F + t / 40F).mouth(0.55F * grin);
            // barely lit: the dark round him, the mask coming out of it
            int block = Math.round(4 * lit);
            com.groid.cinematics.compat.azazel.client.AzazelStage.drawActor(e, feet, yaw, 1F, frame, ps, buffers, cam,
                    net.minecraft.client.Minecraft.getInstance().getFrameTime(), net.minecraft.client.renderer.LightTexture.pack(block, 0));
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        float t = s - START;
        OpeningKit.wash(g, w, h, 0xFFFFFF, 1 - smooth(ramp(t, 0, 4)));
        OpeningKit.wash(g, w, h, 0x000000, smooth(ramp(t, 56, 60)));
    }

    @Override
    CineScript.Fog fog(float s) {
        return new CineScript.Fog(1, 9, 0, 0, 0);
    }
}
