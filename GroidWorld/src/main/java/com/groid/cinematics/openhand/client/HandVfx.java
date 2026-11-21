package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.HandCast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * The Open Hand's effects ({@link HandCast}: every telegraph of the cult's bodies and altars), drawn as geometry in the world: engraved sigils on the ground, warning lines, crimson beams, crescents of cuts, obsidian blades
 * that fall and stand, impact rings with thrown shards, a black sun, columns of light. Never particles.
 * <p>
 * Cheap by construction: every shape is a handful of quads written straight into vanilla's batched buffers (two render types, so all of a frame's effects are two draw
 * calls), nothing is allocated per frame beyond the list walk, casts are culled by the frustum and dropped beyond {@link #RANGE}, far ones use fewer segments, a cast is
 * one packet for its whole life (the client animates it), and at most {@link #MAX} live at once (the oldest go first).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, value = Dist.CLIENT)
public final class HandVfx {
    private static final ResourceLocation GLOW = tex("fx_glow"), BEAM = tex("fx_beam"), SIGIL = tex("fx_sigil"), OBSIDIAN = tex("fx_obsidian");
    private static final int MAX = 96;
    private static final double RANGE = 128;
    private static final float CRIMSON_R = 1F, CRIMSON_G = 0.06F, CRIMSON_B = 0.09F, GOLD_R = 1F, GOLD_G = 0.55F, GOLD_B = 0.12F;

    private record Live(HandCast c, long born, AABB box) {}

    private static final List<Live> LIVE = new ArrayList<>();

    private HandVfx() {}

    private static ResourceLocation tex(String name) {
        return GroidCinematics.id("textures/entity/hand/vfx/" + name + ".png");
    }

    public static void add(HandCast c) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        // the same shape in the same place again (a telegraph redrawn each tick) refreshes the one already there instead of stacking a copy
        for (int i = LIVE.size() - 1; i >= 0; i--) {
            Live l = LIVE.get(i);
            if (l.c().kind() == c.kind() && l.c().a().distanceToSqr(c.a()) < 0.09 && l.c().b().distanceToSqr(c.b()) < 0.09 && Math.abs(l.c().size() - c.size()) < 0.2F) {
                long age = level.getGameTime() - l.born();
                if (age > 2) LIVE.set(i, new Live(l.c(), level.getGameTime() - Math.min(age, Math.max(2, l.c().life() / 2)), l.box()));
                return;
            }
        }
        if (LIVE.size() >= MAX) LIVE.remove(0);
        double grow = c.size() + 3 + (c.kind() == HandCast.PILLAR ? 24 : c.kind() == HandCast.BLADE ? c.size() : 0);
        LIVE.add(new Live(c, level.getGameTime(), new AABB(c.a(), c.b()).inflate(grow)));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload e) {
        if (e.getLevel().isClientSide()) LIVE.clear();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || LIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        float pt = e.getPartialTick();
        Camera cam = e.getCamera();
        Vec3 cp = cam.getPosition();
        Frustum frustum = e.getFrustum();
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        pose.translate(-cp.x, -cp.y, -cp.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Ctx x = new Ctx(pose.last().pose(), pose.last().normal(), cam);
        for (int i = LIVE.size() - 1; i >= 0; i--) {
            Live l = LIVE.get(i);
            float age = now - l.born + pt;
            if (age >= l.c.life()) {
                LIVE.remove(i);
                continue;
            }
            if (l.box.getCenter().distanceToSqr(cp) > RANGE * RANGE || frustum != null && !frustum.isVisible(l.box)) continue;
            x.near = l.box.getCenter().distanceToSqr(cp) < 40 * 40;
            draw(x, buffers, l.c, age, age / l.c.life());
        }
        buffers.endBatch(RenderType.eyes(GLOW));
        buffers.endBatch(RenderType.eyes(BEAM));
        buffers.endBatch(RenderType.eyes(SIGIL));
        buffers.endBatch(RenderType.entityCutoutNoCull(OBSIDIAN));
        buffers.endBatch(RenderType.entityCutoutNoCull(GLOW));
        pose.popPose();
    }

    // ------------------------------------------------------------------ the shapes

    private static void draw(Ctx x, MultiBufferSource buf, HandCast c, float age, float p) {
        Vec3 a = c.a(), b = c.b();
        float r = c.size();
        switch (c.kind()) {
            case HandCast.SIGIL -> {
                // the engraved ring turns and brightens; an inner ring closes on the centre to show when it lands
                float in = smooth(p / 0.15F), out = 1 - smooth((p - 0.9F) / 0.1F), k = in * out;
                VertexConsumer v = buf.getBuffer(RenderType.eyes(SIGIL));
                flat(x, v, a.add(0, 0.06, 0), r, age * 0.04F, mix(GOLD_R, CRIMSON_R, p) * k, mix(GOLD_G, CRIMSON_G, p) * k, mix(GOLD_B, CRIMSON_B, p) * k);
                flat(x, v, a.add(0, 0.07, 0), r * Math.max(0.08F, 1 - p), -age * 0.07F, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k);
            }
            case HandCast.LINE -> {
                float k = smooth(p / 0.2F) * (0.55F + 0.45F * p) * (1 - smooth((p - 0.92F) / 0.08F));
                strip(x, buf.getBuffer(RenderType.eyes(BEAM)), a.add(0, 0.07, 0), b.add(0, 0.07, 0), r, true, GOLD_R * k, GOLD_G * k, GOLD_B * k, age * 0.05F);
            }
            case HandCast.BEAM -> {
                float k = 1 - smooth(p);
                float w = r * (1 + 0.6F * (1 - p));
                VertexConsumer v = buf.getBuffer(RenderType.eyes(BEAM));
                strip(x, v, a, b, w, false, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, age * 0.2F);
                strip(x, v, a, b, w, true, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, age * 0.2F);
                strip(x, v, a, b, w * 0.3F, false, k, 0.85F * k, 0.7F * k, age * 0.2F);
            }
            case HandCast.SLASH -> slash(x, buf, c, age, p);
            case HandCast.HORIZON -> horizon(x, buf, c, p);
            case HandCast.BLADE -> {
                float fall = smooth(p / 0.35F);
                Vec3 tip = a.lerp(b, fall * fall);
                float k = 1 - smooth((p - 0.8F) / 0.2F);
                blade(x, buf, tip, r, c.seed() * 0.37F, k);
                if (fall >= 1) flat(x, buf.getBuffer(RenderType.eyes(GLOW)), b.add(0, 0.05, 0), r * 0.5F * (1 + (p - 0.35F)), 0, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k);
            }
            case HandCast.IMPACT -> impact(x, buf, c, age, p);
            case HandCast.SUN -> {
                float grow = smooth(p / 0.6F) * (1 - smooth((p - 0.9F) / 0.1F));
                VertexConsumer glow = buf.getBuffer(RenderType.eyes(GLOW));
                billboard(x, glow, a, r * 2.6F * grow, CRIMSON_R, CRIMSON_G * 1.5F, CRIMSON_B, 0.9F * grow);
                billboard(x, glow, a, r * 1.4F * grow, GOLD_R, GOLD_G, GOLD_B, 0.6F * grow);
                // the black core: drawn solid, so it hides what is behind it
                billboardSolid(x, buf.getBuffer(RenderType.entityCutoutNoCull(GLOW)), a, r * 0.95F * grow);     // the glow's round alpha cuts it to a disc
            }
            case HandCast.PILLAR -> {
                float rise = 1 - (float) Math.pow(1 - Math.min(1, p / 0.12F), 3), k = 1 - smooth((p - 0.55F) / 0.45F);
                double h = 4 + 26 * rise;
                VertexConsumer v = buf.getBuffer(RenderType.eyes(BEAM));
                for (int i = 0; i < 3; i++) {
                    double ang = i * Math.PI / 3 + age * 0.02;
                    Vec3 side = new Vec3(Math.cos(ang), 0, Math.sin(ang)).scale(r);
                    wall(x, v, a.subtract(side), a.add(side), h, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, age * 0.08F);
                }
                flat(x, buf.getBuffer(RenderType.eyes(SIGIL)), a.add(0, 0.06, 0), r * (1.4F + p), age * 0.05F, GOLD_R * k, GOLD_G * k, GOLD_B * k);
            }
            case HandCast.DOME -> dome(x, buf, c, age, p);
            default -> {}
        }
    }

    /** The veil: faint crimson panels and gold ribs (meridians and rings) that turn slowly; it fades in and out over the ends of its life. */
    private static void dome(Ctx x, MultiBufferSource buf, HandCast c, float age, float p) {
        float k = smooth(p / 0.1F) * (1 - smooth((p - 0.9F) / 0.1F));
        boolean sphere = (c.seed() & 1) != 0;
        int seg = x.near ? 24 : 12, rings = x.near ? 8 : 4;
        double r = c.size(), spin = age * 0.004;
        VertexConsumer v = buf.getBuffer(RenderType.eyes(BEAM));
        double lo = sphere ? -Math.PI / 2 : 0;
        for (int j = 0; j < rings; j++) {
            double t0 = lo + (Math.PI / 2 - lo) * j / rings, t1 = lo + (Math.PI / 2 - lo) * (j + 1) / rings;
            for (int i = 0; i < seg; i++) {
                double a0 = spin + Math.PI * 2 * i / seg, a1 = spin + Math.PI * 2 * (i + 1) / seg;
                Vec3 p00 = onDome(c.a(), r, a0, t0), p10 = onDome(c.a(), r, a1, t0), p11 = onDome(c.a(), r, a1, t1), p01 = onDome(c.a(), r, a0, t1);
                float pulse = 0.16F + 0.06F * (float) Math.sin(age * 0.15 + i * 0.7 + j);
                quad2(x, v, p00, p10, p11, p01, CRIMSON_R * k * pulse, CRIMSON_G * k * pulse, CRIMSON_B * k * pulse, 0, 1, 0, 1);
                if (i % 3 == 0) quad2(x, v, p00, p00.add(p10.subtract(p00).scale(0.08)), p01.add(p11.subtract(p01).scale(0.08)), p01,
                        GOLD_R * k * 0.7F, GOLD_G * k * 0.7F, GOLD_B * k * 0.7F, 0, 1, 0, 1);              // a meridian
                if (j % 2 == 0) quad2(x, v, p00, p10, p10.add(p11.subtract(p10).scale(0.08)), p00.add(p01.subtract(p00).scale(0.08)),
                        GOLD_R * k * 0.5F, GOLD_G * k * 0.5F, GOLD_B * k * 0.5F, 0, 1, 0, 1);              // a ring
            }
        }
        flat(x, buf.getBuffer(RenderType.eyes(SIGIL)), c.a().add(0, 0.08, 0), (float) r * (sphere ? 0.5F : 1.02F), (float) -spin * 3, GOLD_R * k * 0.5F, GOLD_G * k * 0.5F, GOLD_B * k * 0.5F);
    }

    private static Vec3 onDome(Vec3 c, double r, double ang, double lat) {
        double h = Math.cos(lat) * r;
        return c.add(Math.cos(ang) * h, Math.sin(lat) * r, Math.sin(ang) * h);
    }

    /** A cut: a crescent of light swept round the centre (a ribbon at chest height), revealed over the first fifth of its life, then gone. */
    private static void slash(Ctx x, MultiBufferSource buf, HandCast c, float age, float p) {
        Vec3 d = c.b().subtract(c.a()).multiply(1, 0, 1);
        double base = Math.atan2(d.z, d.x);
        boolean full = (c.seed() & 2) != 0, back = (c.seed() & 1) != 0;
        double half = full ? Math.PI : Math.toRadians(70);
        float reveal = smooth(p / 0.25F), k = 1 - smooth((p - 0.35F) / 0.65F);
        int seg = x.near ? 20 : 8;
        VertexConsumer v = buf.getBuffer(RenderType.eyes(BEAM));
        double r = c.size(), y = c.a().y + 1.1 + ((c.seed() >> 2) & 3) * 0.15, tilt = (((c.seed() >> 4) & 3) - 1.5) * 0.12;
        for (int i = 0; i < seg; i++) {
            double t0 = (double) i / seg, t1 = (double) (i + 1) / seg;
            if (t1 > reveal) break;
            double a0 = base + (back ? 1 : -1) * (-half + 2 * half * t0), a1 = base + (back ? 1 : -1) * (-half + 2 * half * t1);
            float w0 = (float) (Math.sin(t0 * Math.PI) * 0.55 + 0.1), w1 = (float) (Math.sin(t1 * Math.PI) * 0.55 + 0.1);
            Vec3 o0 = new Vec3(c.a().x + Math.cos(a0) * r, y + Math.cos(a0 - base) * tilt * r, c.a().z + Math.sin(a0) * r);
            Vec3 o1 = new Vec3(c.a().x + Math.cos(a1) * r, y + Math.cos(a1 - base) * tilt * r, c.a().z + Math.sin(a1) * r);
            Vec3 i0 = new Vec3(c.a().x + Math.cos(a0) * (r - w0 * 1.6), o0.y, c.a().z + Math.sin(a0) * (r - w0 * 1.6));
            Vec3 i1 = new Vec3(c.a().x + Math.cos(a1) * (r - w1 * 1.6), o1.y, c.a().z + Math.sin(a1) * (r - w1 * 1.6));
            float edge = (float) (1 - Math.abs(t0 - reveal) * 0.5);
            quad2(x, v, i0, o0, o1, i1, mix(CRIMSON_R, 1, edge * 0.5F) * k, mix(CRIMSON_G, 0.8F, edge * 0.4F) * k, mix(CRIMSON_B, 0.6F, edge * 0.3F) * k, 0, 1, (float) t0, (float) t1);
        }
    }

    /** The Horizon: a wide crescent at the ground while it is drawn, and a wall of light standing up along its rim when it cuts. */
    private static void horizon(Ctx x, MultiBufferSource buf, HandCast c, float p) {
        Vec3 d = c.b().subtract(c.a()).multiply(1, 0, 1);
        double base = Math.atan2(d.z, d.x), half = Math.PI / 2, r = c.size();
        int seg = x.near ? 24 : 10;
        boolean cut = (c.seed() & 1) != 0;
        float k = cut ? 1 - smooth(p) : smooth(p / 0.3F) * (1 - smooth((p - 0.95F) / 0.05F));
        VertexConsumer v = buf.getBuffer(RenderType.eyes(BEAM));
        for (int i = 0; i < seg; i++) {
            double a0 = base - half + 2 * half * i / seg, a1 = base - half + 2 * half * (i + 1) / seg;
            Vec3 o0 = c.a().add(Math.cos(a0) * r, 0.08, Math.sin(a0) * r), o1 = c.a().add(Math.cos(a1) * r, 0.08, Math.sin(a1) * r);
            if (cut) wall(x, v, o0, o1, 2.2 * (1 - p * 0.5), CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, 0);
            else {
                Vec3 i0 = c.a().add(Math.cos(a0) * r * 0.25, 0.08, Math.sin(a0) * r * 0.25), i1 = c.a().add(Math.cos(a1) * r * 0.25, 0.08, Math.sin(a1) * r * 0.25);
                quad2(x, v, i0, o0, o1, i1, GOLD_R * k * 0.6F, GOLD_G * k * 0.6F, GOLD_B * k * 0.6F, 0.2F, 1, 0, 1);
            }
        }
    }

    /** An impact: a crater ring opens and fades, a flash stands up, and obsidian shards are thrown out and fall. */
    private static void impact(Ctx x, MultiBufferSource buf, HandCast c, float age, float p) {
        float r = c.size(), k = 1 - smooth(p);
        flat(x, buf.getBuffer(RenderType.eyes(SIGIL)), c.a().add(0, 0.06, 0), r * (0.3F + 1.0F * smooth(p / 0.5F)), age * 0.03F, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k);
        if (age < 6) billboard(x, buf.getBuffer(RenderType.eyes(GLOW)), c.a().add(0, 0.8, 0), r * (0.6F + age * 0.25F), 1, 0.4F, 0.3F, 1 - age / 6);
        int n = x.near ? 10 : 5;
        double t = age / 20.0;
        VertexConsumer ob = buf.getBuffer(RenderType.entityCutoutNoCull(OBSIDIAN));
        for (int i = 0; i < n; i++) {
            double ang = i * 2.39996 + c.seed() * 0.01, sp = r * (0.5 + (i * 13 % 7) * 0.08);
            Vec3 at = c.a().add(Math.cos(ang) * sp * t, 0.4 + (3.2 + i % 3) * t - 9.8 * t * t, Math.sin(ang) * sp * t);
            if (at.y < c.a().y) at = new Vec3(at.x, c.a().y + 0.05, at.z);
            shard(x, ob, at, 0.12F + r * 0.02F, (float) (ang + age * 0.3));
        }
    }

    // ------------------------------------------------------------------ primitives (all write quads; glow quads are written both ways round, so nothing is culled)

    private static final class Ctx {
        final Matrix4f m;
        final Matrix3f n;
        final Camera cam;
        boolean near;

        Ctx(Matrix4f m, Matrix3f n, Camera cam) {
            this.m = m;
            this.n = n;
            this.cam = cam;
        }
    }

    private static void vtx(Ctx x, VertexConsumer v, double px, double py, double pz, float r, float g, float b, float a, float u, float w, int light) {
        v.vertex(x.m, (float) px, (float) py, (float) pz).color(clamp(r), clamp(g), clamp(b), clamp(a)).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(x.n, 0, 1, 0).endVertex();
    }

    /** A glowing quad (additive), written both ways round. */
    private static void quad2(Ctx x, VertexConsumer v, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, float r, float g, float b, float u0, float u1, float v0, float v1) {
        if (r + g + b < 0.004F) return;
        int L = LightTexture_FULL;
        vtx(x, v, p0.x, p0.y, p0.z, r, g, b, 1, u0, v0, L);
        vtx(x, v, p1.x, p1.y, p1.z, r, g, b, 1, u1, v0, L);
        vtx(x, v, p2.x, p2.y, p2.z, r, g, b, 1, u1, v1, L);
        vtx(x, v, p3.x, p3.y, p3.z, r, g, b, 1, u0, v1, L);
        vtx(x, v, p3.x, p3.y, p3.z, r, g, b, 1, u0, v1, L);
        vtx(x, v, p2.x, p2.y, p2.z, r, g, b, 1, u1, v1, L);
        vtx(x, v, p1.x, p1.y, p1.z, r, g, b, 1, u1, v0, L);
        vtx(x, v, p0.x, p0.y, p0.z, r, g, b, 1, u0, v0, L);
    }

    private static final int LightTexture_FULL = 0xF000F0;

    /** A flat textured square on the ground (centre, half-size, turned by {@code spin}). */
    private static void flat(Ctx x, VertexConsumer v, Vec3 c, float half, float spin, float r, float g, float b) {
        double cs = Math.cos(spin) * half, sn = Math.sin(spin) * half;
        quad2(x, v, c.add(-cs + sn, 0, -sn - cs), c.add(cs + sn, 0, sn - cs), c.add(cs - sn, 0, sn + cs), c.add(-cs - sn, 0, -sn + cs), r, g, b, 0, 1, 0, 1);
    }

    /** A band from a to b, {@code w} wide: flat on the ground, or standing up. The texture runs along it, scrolling with {@code scroll}. */
    private static void strip(Ctx x, VertexConsumer v, Vec3 a, Vec3 b, float w, boolean flat, float r, float g, float bl, float scroll) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6) return;
        Vec3 side = flat ? new Vec3(-d.z, 0, d.x).normalize().scale(w / 2) : new Vec3(0, w / 2, 0);
        float len = (float) d.length() / Math.max(0.5F, w);
        quad2(x, v, a.subtract(side), a.add(side), b.add(side), b.subtract(side), r, g, bl, 0, 1, scroll, scroll + len);
    }

    /** A wall of light standing on the segment a-b, {@code h} tall. */
    private static void wall(Ctx x, VertexConsumer v, Vec3 a, Vec3 b, double h, float r, float g, float bl, float scroll) {
        quad2(x, v, a, b, b.add(0, h, 0), a.add(0, h, 0), r, g, bl, 0, 1, scroll, scroll + 1);
    }

    /** A camera-facing glow. */
    private static void billboard(Ctx x, VertexConsumer v, Vec3 c, float half, float r, float g, float b, float k) {
        var up = x.cam.getUpVector();
        var left = x.cam.getLeftVector();
        Vec3 U = new Vec3(up.x(), up.y(), up.z()).scale(half), L = new Vec3(left.x(), left.y(), left.z()).scale(half);
        quad2(x, v, c.add(L).subtract(U), c.subtract(L).subtract(U), c.subtract(L).add(U), c.add(L).add(U), r * k, g * k, b * k, 0, 1, 0, 1);
    }

    /** A camera-facing dark disc (the sun's core), solid. */
    private static void billboardSolid(Ctx x, VertexConsumer v, Vec3 c, float half) {
        var up = x.cam.getUpVector();
        var left = x.cam.getLeftVector();
        Vec3 U = new Vec3(up.x(), up.y(), up.z()).scale(half), L = new Vec3(left.x(), left.y(), left.z()).scale(half);
        int light = LightTexture_FULL;
        Vec3 p0 = c.add(L).subtract(U), p1 = c.subtract(L).subtract(U), p2 = c.subtract(L).add(U), p3 = c.add(L).add(U);
        vtx(x, v, p0.x, p0.y, p0.z, 0.04F, 0.0F, 0.02F, 1, 0, 0, light);
        vtx(x, v, p1.x, p1.y, p1.z, 0.04F, 0.0F, 0.02F, 1, 1, 0, light);
        vtx(x, v, p2.x, p2.y, p2.z, 0.04F, 0.0F, 0.02F, 1, 1, 1, light);
        vtx(x, v, p3.x, p3.y, p3.z, 0.04F, 0.0F, 0.02F, 1, 0, 1, light);
    }

    /** An obsidian blade standing point-down at {@code tip}: a diamond in section, tapering to the point, with a glowing edge. */
    private static void blade(Ctx x, MultiBufferSource buf, Vec3 tip, float len, float turn, float k) {
        if (k <= 0.01F) return;
        Vec3 top = tip.add(0, len, 0);
        double w = len * 0.11, t = len * 0.035;
        Vec3 sx = new Vec3(Math.cos(turn) * w, 0, Math.sin(turn) * w), sz = new Vec3(-Math.sin(turn) * t, 0, Math.cos(turn) * t);
        Vec3 shoulder = tip.add(0, len * 0.18, 0);
        Vec3[] ring = {top.add(sx), top.add(sz), top.subtract(sx), top.subtract(sz)};
        Vec3[] mid = {shoulder.add(sx), shoulder.add(sz), shoulder.subtract(sx), shoulder.subtract(sz)};
        VertexConsumer ob = buf.getBuffer(RenderType.entityCutoutNoCull(OBSIDIAN));
        int light = LevelRenderer.getLightColor(Minecraft.getInstance().level, BlockPos.containing(shoulder));
        for (int i = 0; i < 4; i++) {
            Vec3 a0 = ring[i], a1 = ring[(i + 1) % 4], b0 = mid[i], b1 = mid[(i + 1) % 4];
            float sh = 0.55F + 0.45F * (i % 2);
            vtx(x, ob, a0.x, a0.y, a0.z, sh, sh, sh, 1, 0, 0, light);
            vtx(x, ob, a1.x, a1.y, a1.z, sh, sh, sh, 1, 1, 0, light);
            vtx(x, ob, b1.x, b1.y, b1.z, sh, sh, sh, 1, 1, 1, light);
            vtx(x, ob, b0.x, b0.y, b0.z, sh, sh, sh, 1, 0, 1, light);
            vtx(x, ob, b0.x, b0.y, b0.z, sh, sh, sh, 1, 0, 0, light);
            vtx(x, ob, b1.x, b1.y, b1.z, sh, sh, sh, 1, 1, 0, light);
            vtx(x, ob, tip.x, tip.y, tip.z, sh, sh, sh, 1, 0.5F, 1, light);
            vtx(x, ob, tip.x, tip.y, tip.z, sh, sh, sh, 1, 0.5F, 1, light);
        }
        // the edge glows crimson
        VertexConsumer g = buf.getBuffer(RenderType.eyes(BEAM));
        strip(x, g, top.add(sx.scale(1.15)), shoulder.add(sx.scale(1.15)), (float) (w * 0.5), false, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, 0);
        strip(x, g, top.subtract(sx.scale(1.15)), shoulder.subtract(sx.scale(1.15)), (float) (w * 0.5), false, CRIMSON_R * k, CRIMSON_G * k, CRIMSON_B * k, 0);
    }

    /** A small obsidian shard (a flat diamond, seen from both sides). */
    private static void shard(Ctx x, VertexConsumer v, Vec3 c, float s, float turn) {
        Vec3 a = new Vec3(Math.cos(turn) * s, 0, Math.sin(turn) * s);
        Vec3 up = new Vec3(0, s * 2.2, 0);
        int light = LightTexture_FULL;
        Vec3 p0 = c.subtract(up), p1 = c.add(a), p2 = c.add(up), p3 = c.subtract(a);
        for (int side = 0; side < 2; side++) {
            Vec3 q1 = side == 0 ? p1 : p3, q3 = side == 0 ? p3 : p1;
            vtx(x, v, p0.x, p0.y, p0.z, 0.9F, 0.3F, 0.35F, 1, 0.5F, 1, light);
            vtx(x, v, q1.x, q1.y, q1.z, 0.6F, 0.6F, 0.6F, 1, 1, 0.5F, light);
            vtx(x, v, p2.x, p2.y, p2.z, 0.6F, 0.6F, 0.6F, 1, 0.5F, 0, light);
            vtx(x, v, q3.x, q3.y, q3.z, 0.6F, 0.6F, 0.6F, 1, 0, 0.5F, light);
        }
    }

    // ------------------------------------------------------------------ maths

    private static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * Math.max(0, Math.min(1, t));
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }
}
