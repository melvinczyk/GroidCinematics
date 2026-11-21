package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.compat.azazel.AzazelFx;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cinematics.compat.hadean.client.HadeanFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Draws {@link AzazelFx}: his gold, as light. The cutscenes' tools ({@link HadeanFx}: the sigil, the pillar, the shockwave, the chain,
 * the flame; the sigil is Cataclysm's own flame-strike circle where it is installed) in his colour, and flat glowing sectors and lanes
 * for what is about to cut. Every shape is drawn in the entity's own space (its position the origin).
 */
public final class AzazelFxRenderer extends EntityRenderer<AzazelFx> {
    private static final int GOLD = 0xFFC83C, HOT = 0xFFF0B0, RED = 0xD01818;
    private static final ResourceLocation WHITE = new ResourceLocation("textures/misc/white.png");

    public AzazelFxRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(AzazelFx e) {
        return WHITE;
    }

    @Override
    public boolean shouldRender(AzazelFx e, Frustum f, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(AzazelFx e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        float time = e.tickCount + partial;
        float k = e.progress(partial);
        Vec3 origin = e.getPosition(partial);
        Vec3 cam = entityRenderDispatcher.camera.getPosition().subtract(origin);
        Vec3 o = Vec3.ZERO;
        float fadeIn = Mth.clamp(time / 4F, 0, 1), fadeOut = Mth.clamp((e.life() - time) / 6F, 0, 1);
        switch (e.kind()) {
            case AzazelFx.SIGIL -> {
                // closing on what is about to land; the last few ticks flare
                double r = e.radius() * (1.5 - 0.5 * HadeanFx.smooth(k));
                float flare = k > 0.85F ? 1F : 0.75F;
                HadeanFx.sigil(ps, buf, cam, o, r, 1F, fadeIn * flare, GOLD, time);
                inner(buf, ps, cam, o, e.radius() * 0.5, 0.16F * fadeIn * (0.4F + k));
            }
            case AzazelFx.RUNE -> {
                float pulse = 0.65F + 0.25F * Mth.sin(time * 0.3F);
                HadeanFx.sigil(ps, buf, cam, o, e.radius(), 1F, fadeIn * fadeOut * pulse, GOLD, time);
            }
            case AzazelFx.PILLAR -> {
                float h = e.param() > 0 ? e.param() : 12F;
                float rise = HadeanFx.smooth(Math.min(1F, k * 5F));
                float a = (float) Math.pow(1 - k, 1.4);
                HadeanFx.pillar(ps, buf, cam, o, h * rise, e.radius(), a, GOLD, time);
                HadeanFx.beam(ps, buf, cam, o, h * 1.6, e.radius() * 0.8, a * 0.6F, GOLD);
            }
            case AzazelFx.WAVE -> HadeanFx.shockwave(ps, buf, cam, o, time, e.param(), e.life(), GOLD);
            case AzazelFx.FAN -> fan(buf, ps, cam, e, 0.1F + 0.3F * k, fadeIn);
            case AzazelFx.FAN_FLASH -> fan(buf, ps, cam, e, 0.9F * (1 - k), 1F);
            case AzazelFx.LANE -> lane(buf, ps, cam, e, 0.1F + 0.3F * k, fadeIn);
            case AzazelFx.LANE_FLASH -> lane(buf, ps, cam, e, 0.8F * (1 - k), 1F);
            case AzazelFx.CHAIN -> {
                Entity a = e.level().getEntity(e.from()), b = e.level().getEntity(e.to());
                if (a == null || b == null) return;
                Vec3 pa = a.getPosition(partial).add(0, a.getBbHeight() * 0.7, 0).subtract(origin), pb = b.getPosition(partial).add(0, b.getBbHeight() * 0.6, 0).subtract(origin);
                HadeanFx.chain(ps, buf, cam, pa, pb, 0.85F, fadeIn * fadeOut, GOLD, time, e.getId());
            }
            case AzazelFx.BIND -> {
                Entity a = e.level().getEntity(e.from());
                if (a == null) return;
                Vec3 pa = a.getPosition(partial).add(0, a.getBbHeight() * e.param(), 0).subtract(origin);
                HadeanFx.chain(ps, buf, cam, pa, o, 1F, fadeIn, RED, time, e.getId(), 1.3F);     // heavy: a shackle, seen from across the arena
            }
            case AzazelFx.ORB -> orb(buf, ps, cam, e, time, k, fadeIn * fadeOut);
            case AzazelFx.FIRE -> fire(buf, ps, cam, e, time, fadeIn * fadeOut);
            case AzazelFx.MARK -> {
                HadeanFx.beam(ps, buf, cam, o, 34, 0.45F, 0.55F * fadeIn, GOLD);
                HadeanFx.flame(ps, buf, cam, new Vec3(0, e.getBbHeight() + 2.6 + 0.2 * Mth.sin(time * 0.2F), 0), 0.9F, GOLD, fadeIn, time, e.getId());
            }
            default -> {}
        }
    }

    /** A soft fill inside a circle (the warning's body). */
    private static void inner(MultiBufferSource buf, PoseStack ps, Vec3 cam, Vec3 c, double r, float a) {
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.glow());
        int hot = HadeanFx.col(GOLD, a);
        Draw.ring(vc, ps, cam, c.add(0, 0.05, 0), 0, r * 1.7, 40, hot, 0);
    }

    /** A sector on the floor, brighter at its edges, {@code a} how filled. */
    private static void fan(MultiBufferSource buf, PoseStack ps, Vec3 cam, AzazelFx e, float a, float fade) {
        float reach = e.param(), half = e.radius(), aim = e.aim();
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.glow());
        int steps = 18;
        int fill = HadeanFx.col(GOLD, a * fade), rim = HadeanFx.col(HOT, Math.min(1F, (a + 0.3F)) * fade), none = HadeanFx.col(GOLD, 0);
        Vec3 c = new Vec3(0, 0.07, 0);
        for (int i = 0; i < steps; i++) {
            double a0 = aim - half + 2 * half * i / steps, a1 = aim - half + 2 * half * (i + 1) / steps;
            Vec3 p0 = c.add(Math.cos(a0) * reach, 0, Math.sin(a0) * reach), p1 = c.add(Math.cos(a1) * reach, 0, Math.sin(a1) * reach);
            Draw.quad(vc, ps, cam, c, c, p1, p0, none, none, fill, fill);
            // the arc's rim
            Vec3 q0 = c.add(Math.cos(a0) * (reach - 0.5), 0, Math.sin(a0) * (reach - 0.5)), q1 = c.add(Math.cos(a1) * (reach - 0.5), 0, Math.sin(a1) * (reach - 0.5));
            Draw.quad(vc, ps, cam, q0, q1, p1, p0, none, none, rim, rim);
        }
        // the two straight edges
        for (int s = -1; s <= 1; s += 2) {
            double ang = aim + s * half;
            Draw.strip(vc, ps, cam, c, c.add(Math.cos(ang) * reach, 0, Math.sin(ang) * reach), 0.18, rim, rim);
        }
    }

    /** A lane on the floor from the entity along {@code aim}, {@code param} long and {@code radius} either side. */
    private static void lane(MultiBufferSource buf, PoseStack ps, Vec3 cam, AzazelFx e, float a, float fade) {
        float len = e.param(), w = e.radius(), aim = e.aim();
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.glow());
        Vec3 d = new Vec3(Math.cos(aim), 0, Math.sin(aim)), side = new Vec3(-d.z, 0, d.x).scale(w);
        Vec3 c = new Vec3(0, 0.07, 0), z = c.add(d.scale(len));
        int fill = HadeanFx.col(GOLD, a * fade), rim = HadeanFx.col(HOT, Math.min(1F, a + 0.35F) * fade), none = HadeanFx.col(GOLD, 0);
        // the body fades out towards the end; the edges are bright
        Draw.quad(vc, ps, cam, c.subtract(side), c.add(side), z.add(side), z.subtract(side), fill, fill, none, none);
        Draw.strip(vc, ps, cam, c.subtract(side), z.subtract(side), 0.16, rim, none);
        Draw.strip(vc, ps, cam, c.add(side), z.add(side), 0.16, rim, none);
        // chevrons running down it, towards the end
        for (int i = 0; i < 6; i++) {
            double t = ((e.tickCount * 0.12 + i * len / 6.0) % len);
            Vec3 m = c.add(d.scale(t));
            Draw.strip(vc, ps, cam, m.subtract(side).subtract(d.scale(0.5)), m, 0.1, rim, rim);
            Draw.strip(vc, ps, cam, m.add(side).subtract(d.scale(0.5)), m, 0.1, rim, rim);
        }
    }

    /** Power drawn in: bright motes converging from {@code radius} out, a flame growing where they meet, a sigil under it. */
    private void orb(MultiBufferSource buf, PoseStack ps, Vec3 cam, AzazelFx e, float time, float k, float fade) {
        Vec3 centre = new Vec3(0, 2.5, 0);
        double reach = e.radius();
        HadeanFx.sigil(ps, buf, cam, Vec3.ZERO, reach, 1F, fade * 0.6F, GOLD, time);
        for (int i = 0; i < 18; i++) {
            float phase = (time * 0.04F + i / 18F) % 1F;
            double r = reach * (1 - phase) * (1 - 0.5 * k) + 0.6;
            double ang = Math.PI * 2 * i / 18 + time * 0.12 + phase * 5;
            Vec3 p = centre.add(Math.cos(ang) * r, Math.sin(time * 0.05 + i) * 0.8 * (1 - phase), Math.sin(ang) * r);
            Vec3 from = centre.add(Math.cos(ang - 0.25) * (r + 0.7), 0, Math.sin(ang - 0.25) * (r + 0.7));
            HadeanFx.orb(ps, buf, cam, p, from, 0.3F + 0.25F * phase, GOLD, fade * Mth.clamp(phase * 4, 0, 1), time);
        }
        HadeanFx.flame(ps, buf, cam, centre, 0.7F + 2.6F * k, GOLD, fade, time, e.getId());
    }

    /** Gold fire on the floor: a warning closing until {@code param}, then a standing sigil and flames. */
    private void fire(MultiBufferSource buf, PoseStack ps, Vec3 cam, AzazelFx e, float time, float fade) {
        float lit = e.param();
        double r = e.radius();
        if (time < lit) {
            float k = time / lit;
            HadeanFx.sigil(ps, buf, cam, Vec3.ZERO, r * (1.5 - 0.5 * k), 1F, Math.min(1F, time / 4F), GOLD, time);
            return;
        }
        HadeanFx.sigil(ps, buf, cam, Vec3.ZERO, r, 1F, fade * 0.7F, GOLD, time);
        int n = (int) Math.ceil(r * 3.5);
        for (int i = 0; i < n; i++) {
            double ang = i * 2.399963, rr = Math.sqrt((i + 0.5) / n) * r * 0.9;
            float wob = 0.75F + 0.25F * Mth.sin(time * 0.25F + i * 1.3F);
            HadeanFx.flame(ps, buf, cam, new Vec3(Math.cos(ang) * rr, 0.35 + 0.25 * wob, Math.sin(ang) * rr), 0.55F + 0.35F * wob, GOLD, fade * 0.9F, time, i);
        }
    }
}
