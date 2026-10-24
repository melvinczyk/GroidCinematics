package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.ActorSwing;
import com.groid.cinematics.cinema.fx.PlayerActor;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.out;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * One player's five seconds of the verse, filmed on the surface where they belong (zero: a sanctum of Jaden's Nether Expansion; mex: open
 * Overworld ground; blind: the Nether's ground; melvin: an Overworld ridge), in the manner of an anime's cast introductions:
 * <pre>
 *   0  their gear on a flat field of their colour: the camera climbs them from their boots to their helm as they turn
 *  18  the blade, held up before the face           27  the face, close
 *  36  the fight, against four of his host (real, HelvarOpeningStage, closing in and swinging): they sprint in and leap, coming down in a
 *      slam that throws two of them into the air (49); a spinning cut through the other two; the finishing slash fells them (61). Each move
 *      is Better Combat's own animation
 *  80  the hero shot: low, slow, the last of the dead going down round them; the frame washes their colour and holds for the cut
 * </pre>
 */
final class OpeningFour extends OpeningReel {
    private static final float CARD = 18, BLADE = 27, FACE = HelvarOpening.INTRO_FIGHT, HERO = HelvarOpening.INTRO_HERO;
    private static final float S1 = HelvarOpening.INTRO_STRIKE1, S2 = HelvarOpening.INTRO_STRIKE2;
    /** The sprint ends and the leap starts (it lands on the first blow); the spin; the finishing slash is started this many ticks before it lands. */
    private static final float RUN = 44, SPIN = 50, LEAD = 5;
    private final HelvarOpening.Part part;
    private final int who;

    OpeningFour(SceneCtx c, HelvarOpening.Part part) {
        super(c);
        this.part = part;
        this.who = Math.max(0, part.player());
    }

    @Override
    float from() {
        return part.from;
    }

    @Override
    float to() {
        return part.to;
    }

    private float local(float s) {
        return s - part.from;
    }

    private Vec3 spot() {
        return OpeningKit.onGround(a);
    }

    /** Where they are at slot tick {@code u}: sprinting in from behind, then the leap, coming down on the spot. */
    private Vec3 runner(float u) {
        if (u < RUN) {
            float k = Mth.clamp((RUN - u) / 8F, 0, 1);
            return OpeningKit.onGround(spot().subtract(front.scale(2.5 + 6.5 * k)));
        }
        float k = Mth.clamp((u - RUN) / (S1 - RUN), 0, 1);
        Vec3 g = OpeningKit.onGround(spot().subtract(front.scale(2.5 * (1 - k))));
        return g.add(0, 2.2 * Math.sin(Math.PI * k), 0);
    }

    /** Their weapon decides the swing: a great blade two-handed, anything else one-handed. */
    private boolean twoHanded() {
        PlayerActor p = PlayerActor.get(OpeningKit.CAST[who]);
        if (p == null) return true;
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(p.getMainHandItem().getItem());
        String id = key == null ? "" : key.getPath();
        return id.contains("great") || id.contains("tempest") || id.contains("claymore") || id.contains("lichblade");
    }

    @Override
    Shot shot(float s) {
        float u = local(s);
        Vec3 p = spot();
        Vec3 head = p.add(0, 1.62, 0);
        if (u < CARD) {
            float k = smooth(u / CARD);
            Vec3 eye = p.add(front.scale(2.3 - 0.3 * k)).add(right.scale(0.55 - 0.9 * k)).add(0, Mth.lerp(k, 0.25, 1.75), 0);
            return shot(eye, p.add(0, Mth.lerp(k, 0.35, 1.7), 0), 42, Mth.lerp(k, 6, -3));
        }
        if (u < BLADE) {
            float k = (u - CARD) / (BLADE - CARD);
            Vec3 hand = p.add(front.scale(0.62)).add(right.scale(0.36)).add(0, 1.4, 0);
            return shot(hand.add(front.scale(1.3)).add(right.scale(0.5)).add(0, Mth.lerp(k, 0.0, 1.0), 0), hand.add(0, Mth.lerp(k, 0.3, 1.2), 0), 34, -12);
        }
        if (u < FACE) {
            float k = smooth((u - BLADE) / (FACE - BLADE));
            return shot(head.add(front.scale(1.35 - 0.45 * k)).add(right.scale(0.18)).add(0, 0.02, 0), head.add(0, -0.02, 0), 30, 2);
        }
        if (u < RUN) {
            // the sprint: low behind them, keeping pace
            Vec3 r = runner(u);
            return inside(r.add(front.scale(-4.4)).add(right.scale(1.6)).add(0, 1.4, 0), r.add(front.scale(5)).add(0, 1.0, 0), 64, -3);
        }
        if (u < SPIN) {
            // the leap and the slam, from low at the side: up over the frame and down among them
            Vec3 r = runner(u);
            return inside(p.add(right.scale(6.2)).add(front.scale(-1.0)).add(0, 0.5, 0), r.add(0, 1.2, 0), 66, 4);
        }
        if (u < S2 - 2) {
            // the spin: round them the other way, close
            float k = smooth((u - SPIN) / (S2 - 2 - SPIN));
            return inside(round(p, Mth.lerp(k, 120, -60), 4.8, 1.6), p.add(0, 1.1, 0), 58, -6);
        }
        if (u < S2 + 6) {
            // the finishing slash, from in front and over the foes' heads
            return inside(p.add(front.scale(4.2)).add(right.scale(-1.6)).add(0, 2.4, 0), p.add(0, 1.2, 0), 58, 0);
        }
        if (u < HERO) {
            float k = (u - (S2 + 8)) / (HERO - S2 - 8);
            return inside(p.add(front.scale(3.6 + 0.8 * k)).add(right.scale(-0.4)).add(0, 0.45, 0), p.add(0, 1.25, 0), Mth.lerp(out(k), 76, 60), 0);
        }
        float k = smooth((u - HERO) / (part.to - part.from - HERO));
        return inside(p.add(front.scale(4.6 - 1.7 * k)).add(right.scale(-1.1 + 0.3 * k)).add(0, 0.32 + 0.2 * k, 0), p.add(0, 1.6, 0), 56 - 9 * k, 3);
    }

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float u = local(s);
        String name = OpeningKit.CAST[who];
        int col = OpeningKit.COLOR[who];
        Vec3 p = spot();
        PlayerActor actor = PlayerActor.get(name);
        if (u < FACE) {
            // the card: a field of their colour, them lit full and turning
            OpeningKit.backdrop(p, 40, OpeningKit.shade(col, 0.62F), OpeningKit.shade(col, 0.16F), ps, buffers, cam);
            float yaw = c.yaw + (u < CARD ? Mth.lerp(smooth(u / CARD), -38, 12) : u < BLADE ? 12 : 0);
            ActorPose pose = u >= CARD && u < BLADE ? OpeningKit.BLADE_UP : null;
            if (actor != null) ActorSwing.set(actor, null, 0);
            OpeningKit.player(name, p, yaw, s, 0, 0, -1, pose, u >= BLADE ? 0 : -8, u >= BLADE ? -2 : 4, 0, 0xF000F0, ps, buffers, cam);
            HelvarFx.light(ps, buffers, cam, p.add(front.scale(-1.2)).add(0, 1.3, 0), 4.5F, HelvarFx.argbA(OpeningKit.shade(col, 1.4F), 0.45F), HelvarFx.GLOW, 0);
            buffers.endBatch();
            return;
        }
        boolean two = twoHanded();
        // their moves: Better Combat's own animations, each held from its start
        String anim = null;
        float into = 0;
        if (u >= RUN && u < SPIN) {
            anim = two ? "bettercombat:two_handed_slam_heavy" : "bettercombat:one_handed_slam";
            into = (u - RUN) * 0.9F;
        } else if (u >= SPIN && u < S2 - LEAD) {
            anim = "bettercombat:two_handed_spin";
            into = u - SPIN;
        } else if (u >= S2 - LEAD && u < HERO) {
            anim = two ? "bettercombat:two_handed_slash_horizontal_left" : "bettercombat:one_handed_slash_horizontal_left";
            into = u - (S2 - LEAD);
        } else if (u >= HERO && two) {
            anim = "bettercombat:pose_two_handed_sword";
            into = u - HERO;
        }
        if (actor != null) ActorSwing.set(actor, anim, into);
        boolean running = u < RUN;
        Vec3 r = runner(u);
        OpeningKit.player(name, r, c.yaw, s, s * 0.7F, running ? 1.7F : 0, -1, null, 0, 4, 0, OpeningKit.light(r, 9), ps, buffers, cam);
        // the slam's ring along the ground
        float ring = u - S1;
        if (ring >= 0 && ring < 12) {
            var g = buffers.getBuffer(com.groid.cinematics.cinema.fx.CineRenderTypes.glow());
            double rad = 0.6 + ring * 0.6;
            com.groid.cinematics.cinema.fx.Draw.ring(g, ps, cam, p.add(0, 0.08, 0), rad, rad + 0.8, 48,
                    com.groid.cinematics.cinema.fx.Draw.argb(0.6F * (1 - ring / 12F), ((col >> 16) & 255) / 255F, ((col >> 8) & 255) / 255F, (col & 255) / 255F), 0);
            buffers.endBatch(com.groid.cinematics.cinema.fx.CineRenderTypes.glow());
        }
        if (actor != null) ActorSwing.set(actor, null, 0);
        // the light of each blow where it lands
        for (float hit : new float[]{S1, S2}) {
            float age = u - hit;
            if (age < -1 || age > 6) continue;
            Vec3 at = p.add(front.scale(1.6)).add(0, 1.2, 0);
            HelvarFx.light(ps, buffers, cam, at, 1.6F * (1 - age / 6F), HelvarFx.argbA(OpeningKit.shade(col, 1.6F), 0.8F * (1 - age / 6F)), HelvarFx.FLARE, age * 0.3F);
            buffers.endBatch();
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        float u = local(s);
        int col = OpeningKit.COLOR[who];
        for (float e : new float[]{0, CARD, BLADE, FACE}) {
            float d = u - e;
            if (d >= 0 && d < 3) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.45F * (1 - d / 3F));
        }
        // each blow: an impact frame and speed lines in their colour
        for (float hit : new float[]{S1, S2}) {
            float d = u - hit;
            if (d >= 0 && d < 2) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.55F);
            if (d >= -2 && d < 8) OpeningKit.speedLines(g, w, h, 0.55F * (1 - Math.max(0, d) / 8F), OpeningKit.shade(col, 1.3F), (long) s);
        }
        OpeningKit.wash(g, w, h, col, 0.35F * ramp(u, part.to - part.from - 7, part.to - part.from - 2));
    }

    @Override
    CineScript.Fog fog(float s) {
        return null;
    }
}
