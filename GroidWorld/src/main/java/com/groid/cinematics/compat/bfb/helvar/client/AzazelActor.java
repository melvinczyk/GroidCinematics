package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.compat.azazel.client.AzazelAnims;
import com.groid.cinematics.compat.azazel.client.AzazelStage;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cine.client.SceneCtx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

/**
 * Azazel himself in Helvar's Entered scene: the Chariot (Nether Mansion), animated with his own cutscene clips. Kept in its own class so
 * nothing of that mod is touched unless it is there (call only when {@code netherman} is loaded).
 * <pre>
 *  cocoon  a knot of red light high over the place      unfurl  he opens out of it
 *  loom    over his dead student, telling it             mantle  "He held my gate..."
 *  tower   turned to you: "And you..."                    rage    "Kneel... or give it back."
 * </pre>
 */
final class AzazelActor {
    private record Act(int at, String clip, int fade) {}

    private AzazelActor() {}

    static void draw(SceneCtx c, Vec3 at, float yaw, float scale, float since, HelvarBeats.Death b, PoseStack pose,
                     MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, int light) {
        var e = AzazelStage.actor(0);
        if (e == null) return;
        int a = b.azazel;
        Act[] acts = {new Act(0, "cocoon", 0), new Act(18, "unfurl", 3), new Act(b.fool - a - 6, "loom", 12), new Act(b.gate - a, "mantle", 18),
                new Act(b.craft - a + 10, "loom", 20), new Act(b.you - a - 10, "tower", 16), new Act(b.come - a + 30, "rage", 6),
                new Act(b.gone - a - 24, "tower", 10)};
        // lit low (his own glowing parts still glow): a shape in the dark, not a lit statue (the user, 2026-10-26: "not mysterious enough")
        AzazelStage.drawActor(e, at, yaw, scale, perform(acts, since), pose, buffers, cam, partial, net.minecraft.client.renderer.LightTexture.pack(light, 0));
    }

    private static AzazelAnims.Frame perform(Act[] acts, float t) {
        int i = 0;
        while (i + 1 < acts.length && acts[i + 1].at <= t) i++;
        Act a = acts[i];
        float since = (t - a.at) / 20F;
        if (i > 0 && a.fade > 0 && t - a.at < a.fade) {
            Act p = acts[i - 1];
            return AzazelAnims.Frame.of(p.clip, (t - p.at) / 20F).mix(a.clip, since, (t - a.at) / a.fade);
        }
        return AzazelAnims.Frame.of(a.clip, since);
    }
}
