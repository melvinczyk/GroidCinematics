package com.groid.cinematics.compat.eeeab.realm.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * The pack's art for the Realm Warden's power out of the ground, shared by its scenes and its fight effects: Cataclysm's strike
 * sigils, Block Factory's Bosses' soul shockwave, Alex's Caves' Tremorzilla beams, Legendary Monsters' soul sigil and soul
 * explosions, Hadean Breathe's cracks, Travel Optics' coral bolts (copied into ours by {@code tools/gen_realm_fx.py}). A missing
 * mod falls back to EEEAB's own rings and glows. Blue is its waking; red is its overload.
 */
public final class RealmArt {
    private static final String E = "eeeabsmobs";
    public static final ResourceLocation E_RING = rl(E, "textures/particle/big_ring.png"), E_GLOW = rl(E, "textures/particle/glow.png"),
            E_STAR = rl(E, "textures/particle/cross_flash.png"), E_THUMP = rl(E, "textures/particle/thump_ring.png"),
            E_RADIAL = rl(E, "textures/particle/radial_opacity_ring.png"), E_CRACK = rl(E, "textures/entity/effect/crimson_crack.png");
    public static final ResourceLocation SIGIL_BLUE = rl("cataclysm", "textures/entity/soul_flame_strike_sigil.png"),
            SIGIL_FIRE = rl("cataclysm", "textures/entity/flame_strike_sigil.png"), RUNES = rl("legendary_monsters", "textures/particle/soul_sigil.png"),
            DOME = rl("block_factorys_bosses", "textures/particle/soul_shockwave.png"), PULSE = rl("cataclysm", "textures/particle/em_pulse.png"),
            CRACK = rl("hadean_breathe", "textures/particle/large_crack_1.png"), BFB_STAR = rl("block_factorys_bosses", "textures/particle/star.png"),
            BFB_LIGHT = rl("block_factorys_bosses", "textures/particle/light.png"), IMPACT = rl("block_factorys_bosses", "textures/particle/impact.png"),
            BEAM_PALE = rl("alexscaves", "textures/entity/tremorzilla/tremorzilla_retro_beam_inner.png"),
            BEAM_RED = rl("alexscaves", "textures/entity/tremorzilla/tremorzilla_tectonic_beam_inner.png"),
            BEAM_RED_OUT = rl("alexscaves", "textures/entity/tremorzilla/tremorzilla_tectonic_beam_outer.png"),
            BOLT_BLUE = rl("groidcinematics", "textures/entity/realm/coral_bolt_blue.png"), BOLT_RED = rl("groidcinematics", "textures/entity/realm/coral_bolt_red.png");
    public static final ResourceLocation[] SOUL_RED = frames("legendary_monsters", "textures/particle/soul_explosion_red_", 0, 7),
            PILLAR_RED = frames("legendary_monsters", "textures/particle/soul_pillar_explosion_", 0, 7),
            STORM = frames("cataclysm", "textures/particle/lightning_storm_", 0, 7);
    public static final int CYAN = 0x7FE8FF, PALE = 0xE6FCFF, DEEP = 0x2E9CFF, RED = 0xFF3424, ROSE = 0xFFD2C8, BLOOD = 0xB00E10, EMBER = 0xFF7A3A;

    private static final Map<ResourceLocation, Boolean> HAVE = new HashMap<>();

    private RealmArt() {}

    static ResourceLocation rl(String ns, String path) {
        return new ResourceLocation(ns, path);
    }

    static ResourceLocation[] frames(String ns, String prefix, int from, int to) {
        ResourceLocation[] r = new ResourceLocation[to - from + 1];
        for (int i = from; i <= to; i++) r[i - from] = rl(ns, prefix + i + ".png");
        return r;
    }

    /** {@code want} if its mod is installed, else {@code instead}. */
    public static ResourceLocation have(ResourceLocation want, ResourceLocation instead) {
        return HAVE.computeIfAbsent(want, w -> Minecraft.getInstance().getResourceManager().getResource(w).isPresent()) ? want : instead;
    }

    /** Frame {@code k} (0..1) of an animation. */
    public static ResourceLocation frame(ResourceLocation[] frames, float k) {
        return frames[Mth.clamp((int) (k * frames.length), 0, frames.length - 1)];
    }

    public static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    public static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** 0 right at the camera, 1 from {@code far} blocks out: what is at your eyes is not drawn over them. */
    public static float away(Vec3 cam, Vec3 at, double far) {
        return (float) Mth.clamp((cam.distanceTo(at) - 0.8) / far, 0, 1);
    }

    /** A texture laid flat on the floor, radius {@code r}, turned {@code rot}. */
    public static void decal(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
        if (((col >>> 24) & 255) < 2 || r <= 0.01) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = rot + Math.PI / 4 + i * Math.PI / 2;
            p[i] = c.add(Math.cos(a) * r * 1.41421, 0, Math.sin(a) * r * 1.41421);
        }
        Draw.quadUv(vc, pose, cam, p[0], p[1], p[2], p[3], col, 0, 0, 1, 1);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /** A long flat strip of texture on the floor from a to b (a crack, a lane), {@code width} across. */
    public static void floorStrip(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 a, Vec3 b, double width, int col, float reveal) {
        Vec3 d = b.subtract(a);
        if (d.horizontalDistanceSqr() < 1e-4 || reveal <= 0.01F || ((col >>> 24) & 255) < 2) return;
        Vec3 end = a.add(d.scale(reveal));
        Vec3 s = new Vec3(-d.z, 0, d.x).normalize().scale(width / 2);
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.quadUv(vc, pose, cam, a.add(s), end.add(s), end.subtract(s), a.subtract(s), col, 0, 0, reveal, 1);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /** A camera-facing square. */
    public static void flare(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        col = Draw.scale(col, away(cam, at, r * 1.5 + 1));
        if (((col >>> 24) & 255) < 2 || r <= 0.01F) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /** A texture standing up off the floor at {@code base}, turned round its upright to face the camera: {@code w} wide, {@code h} tall. */
    public static void standing(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 base, double w, double h, int col) {
        if (((col >>> 24) & 255) < 2 || h <= 0.01) return;
        Vec3 to = cam.subtract(base);
        Vec3 s = new Vec3(-to.z, 0, to.x);
        if (s.lengthSqr() < 1e-6) s = new Vec3(1, 0, 0);
        s = s.normalize().scale(w / 2);
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.quadUv(vc, pose, cam, base.add(0, h, 0).subtract(s), base.add(0, h, 0).add(s), base.add(s), base.subtract(s), col, 0, 0, 1, 1);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /**
     * Power erupting out of the floor: Travel Optics' coral bolt standing up, flickering taller and shorter, two crossed sheets of it
     * so it has body from any side, a soul-shockwave dome at its foot.
     */
    public static void geyser(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 base, double h, float a, float time, long seed, boolean red) {
        if (a <= 0.01F || h <= 0.05) return;
        float flick = 0.85F + 0.15F * Mth.sin(time * 1.7F + seed) + 0.08F * Mth.sin(time * 4.3F + seed * 3);
        double hh = h * flick, w = 1.1 + h * 0.18;
        ResourceLocation tex = red ? BOLT_RED : BOLT_BLUE;
        int col = argb(a, 0xFFFFFF);
        standing(pose, buf, cam, tex, base, w * 1.4, hh, col);
        double turn = (seed % 7) * 0.45;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        for (int i = 0; i < 2; i++) {
            double ang = turn + i * Math.PI / 2;
            Vec3 s = new Vec3(Math.cos(ang), 0, Math.sin(ang)).scale(w * 0.6);
            Draw.quadUv(vc, pose, cam, base.add(0, hh * 0.9, 0).subtract(s), base.add(0, hh * 0.9, 0).add(s), base.add(s), base.subtract(s), argb(0.6F * a, 0xFFFFFF), 0, 0, 1, 1);
        }
        buf.endBatch(CineRenderTypes.additive(tex));
        int tint = red ? RED : CYAN;
        dome(pose, buf, cam, base, 0.7 + h * 0.1, argb(0.28F * a, red ? ROSE : PALE));
        flare(pose, buf, cam, E_GLOW, base.add(0, 0.4, 0), (float) (1.2 + h * 0.25), 0F, argb(0.45F * a, tint));
    }

    /** Block Factory's Bosses' soul shockwave: a dome of light standing on the floor, radius {@code r}. */
    public static void dome(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 base, double r, int col) {
        ResourceLocation tex = have(DOME, E_GLOW);
        standing(pose, buf, cam, tex, base.add(0, -r * 0.08, 0), r * 2, r * 1.5, col);
    }

    /** A column of power straight up from the floor: Alex's Caves' Tremorzilla beam wrapped round, scrolling up. */
    public static void column(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 base, double h, double r0, double r1,
                              int bottom, int top, float scroll) {
        if (h <= 0.05 || ((bottom >>> 24) & 255) < 2 && ((top >>> 24) & 255) < 2) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.tube(vc, pose, cam, base, h, r0, r1, 16, bottom, top, 2F, (float) (h / (r0 * 2 + 0.5)), scroll, 0);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /** A strike sigil turning on the floor (Cataclysm's: blue soul fire, or its fire one turned red). */
    public static void sigil(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 c, double r, double rot, float a, boolean red) {
        ResourceLocation tex = have(red ? SIGIL_FIRE : SIGIL_BLUE, E_RING);
        decal(pose, buf, cam, tex, c, r, rot, argb(a, red ? 0xFF4030 : 0xFFFFFF));
        if (red) decal(pose, buf, cam, tex, c.add(0, 0.005, 0), r, rot, argb(0.5F * a, 0xFF1A10));
    }
}
