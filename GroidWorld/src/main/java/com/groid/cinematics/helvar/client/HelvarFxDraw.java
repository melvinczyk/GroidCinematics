package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cinematics.compat.hadean.client.HadeanFx;
import com.groid.cinematics.helvar.army.SoulFx;
import com.groid.cinematics.helvar.army.TreacherousCandle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

/**
 * Helvar's fight, drawn: not particles but light and his own art. The Underworld Knight's sprites out of Block Factory's Bosses (his soul
 * faces and swooping souls, his flame, his impulse, the rift, the ring), the cutscenes' tools ({@link HadeanFx}: flame, chain, pillar,
 * shockwave, orb) and three textures of ours: his seal (a closed eye over a key, in rings of tally marks), a burning crack, a soul blade.
 * One {@link SoulFx} each; every one is drawn round the entity, in world coordinates with the entity's own position as the origin.
 */
public final class HelvarFxDraw {
    private static final boolean BFB = ModList.get().isLoaded("block_factorys_bosses");
    public static final int BLUE = HadeanFx.BLUE, PALE = HadeanFx.PALE, HOT = 0xE8F8FF, DEEP = 0x1E46B4, VOID = 0x05081A;
    public static final ResourceLocation SEAL = GroidCinematics.id("textures/fx/helvar_seal.png"), CRACK = GroidCinematics.id("textures/fx/crack.png"),
            BLADE = GroidCinematics.id("textures/fx/soul_blade.png"), FIRE = HadeanFx.FIRE, GLOW = HadeanFx.GLOW, FLARE = HadeanFx.FLARE,
            WHITE = HadeanFx.WHITE;
    public static final ResourceLocation LIGHT = bfb("light"), IMPACT = bfb("impact"), SOUL_WAVE = bfb("soul_shockwave"), SHOCK = bfb("shockwave"),
            SHOCK_L = bfb("shockwave_large");
    /** His own sword for the blades and the lance (needs his model: Block Factory's Bosses, and GeckoLib to read it). */
    private static final boolean SWORD = BFB && ModList.get().isLoaded("geckolib");
    public static final ResourceLocation[] FACES = seq("knight/souls_%d", 1, 9), SWOOP = seq("knight/spin_soul_%02d", 1, 32), FLAMES = seq("knight/flame_%02d", 0, 29),
            RINGS = seq("ring_%d", 1, 8), RIFTS = seq("rift_%d", 1, 20), IMPULSE = seq("knight/impulse_%d", 0, 9), SMOKE = seq("fancy_smoke_%d", 1, 16),
            GUST = seq("knight/gust_%02d", 1, 12);

    private HelvarFxDraw() {}

    private static ResourceLocation bfb(String path) {
        return BFB ? new ResourceLocation("block_factorys_bosses", "textures/particle/" + path + ".png") : FLARE;
    }

    private static ResourceLocation[] seq(String fmt, int from, int to) {
        ResourceLocation[] r = new ResourceLocation[to - from + 1];
        for (int i = from; i <= to; i++) r[i - from] = bfb(String.format(fmt, i));
        return r;
    }

    /** A one-shot sequence at {@code k} 0..1. */
    public static ResourceLocation at(ResourceLocation[] s, float k) {
        return s[Mth.clamp((int) (k * s.length), 0, s.length - 1)];
    }

    /** A looping sequence. */
    public static ResourceLocation loop(ResourceLocation[] s, float t, float speed, int seed) {
        return s[Math.floorMod((int) (t * speed) + seed * 7, s.length)];
    }

    public static int col(int rgb, float a) {
        return HadeanFx.col(rgb, Mth.clamp(a, 0, 1));
    }

    public static float ease(float k) {
        k = Mth.clamp(k, 0, 1);
        return 1 - (1 - k) * (1 - k) * (1 - k);
    }

    private static float fade(float t, float life, float in, float out) {
        return Mth.clamp(Math.min(t / in, (life - t) / out), 0, 1);
    }

    private static VertexConsumer add(MultiBufferSource b, ResourceLocation tex) {
        return b.getBuffer(CineRenderTypes.additive(tex));
    }

    private static VertexConsumer glow(MultiBufferSource b) {
        return b.getBuffer(CineRenderTypes.glow());
    }

    /** A texture laid flat on the floor, {@code r} its half-size, turned {@code rot}. */
    public static void flat(MultiBufferSource b, ResourceLocation tex, PoseStack ps, Vec3 o, Vec3 c, double r, double rot, int col) {
        Vec3 ex = new Vec3(Math.cos(rot) * r, 0, Math.sin(rot) * r), ez = new Vec3(-Math.sin(rot) * r, 0, Math.cos(rot) * r);
        Draw.quadUv(add(b, tex), ps, o, c.subtract(ex).subtract(ez), c.add(ex).subtract(ez), c.add(ex).add(ez), c.subtract(ex).add(ez), col, 0, 0, 1, 1);
    }

    /** A textured quad a b c d with a colour per corner (the top fading out, say). */
    private static void quadCol(VertexConsumer vc, PoseStack ps, Vec3 o, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd,
                                float u0, float v0, float u1, float v1) {
        org.joml.Matrix4f m = ps.last().pose();
        vtx(vc, m, a, o, ca, u0, v0);
        vtx(vc, m, b, o, cb, u1, v0);
        vtx(vc, m, c, o, cc, u1, v1);
        vtx(vc, m, d, o, cd, u0, v1);
    }

    private static void vtx(VertexConsumer vc, org.joml.Matrix4f m, Vec3 p, Vec3 o, int c, float u, float v) {
        vc.vertex(m, (float) (p.x - o.x), (float) (p.y - o.y), (float) (p.z - o.z)).color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).uv(u, v).endVertex();
    }

    public static void sprite(MultiBufferSource b, ResourceLocation tex, PoseStack ps, Vec3 o, Vec3 p, float size, float spin, int col) {
        if (((col >>> 24) & 255) < 3) return;
        Draw.billboard(add(b, tex), ps, o, p, size, spin, col);
    }

    /** Standing up from {@code base}, turned to face the camera round the vertical only: a rift, a flame, a soul climbing. */
    public static void upright(MultiBufferSource b, ResourceLocation tex, PoseStack ps, Vec3 o, Vec3 base, double w, double h, int col) {
        if (((col >>> 24) & 255) < 3) return;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 to = cam.subtract(base).multiply(1, 0, 1);
        to = to.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : to.normalize();
        Vec3 side = new Vec3(-to.z, 0, to.x).scale(w / 2), up = new Vec3(0, h, 0);
        Draw.quadUv(add(b, tex), ps, o, base.subtract(side).add(up), base.add(side).add(up), base.add(side), base.subtract(side), col, 0, 0, 1, 1);
    }

    // ------------------------------------------------------------------ for his scenes (world coordinates; {@code cam} the camera)

    /** Souls running from {@code from} to {@code to} along a bowed, swaying path: faces and swooping souls, {@code n} of them, a trail of light under them. */
    public static void soulStream(MultiBufferSource b, PoseStack ps, Vec3 cam, Vec3 from, Vec3 to, float t, int n, float a, int seed) {
        if (a <= 0.01F) return;
        Vec3 span = to.subtract(from), side = span.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
        double bow = 0.6 + span.length() * 0.12;
        Vec3 prev = null;
        for (int i = 0; i < n; i++) {
            float k = (t * 0.035F + i / (float) n + seed * 0.137F) % 1F;
            double sway = Math.sin(t * 0.17 + k * 7 + seed) * 0.35 * Math.sin(k * Math.PI);
            Vec3 p = from.lerp(to, k).add(0, Math.sin(k * Math.PI) * bow, 0).add(side.scale(sway));
            float fa = a * Mth.sin(k * Mth.PI);
            sprite(b, i % 3 == 0 ? FACES[(seed + i) % FACES.length] : loop(SWOOP, t, 0.9F, i + seed), ps, cam, p, i % 3 == 0 ? 0.42F : 0.55F, k * 5, col(PALE, fa));
            sprite(b, GLOW, ps, cam, p, 0.6F, 0, col(BLUE, 0.4F * fa));
        }
    }

    /** A jagged bolt of light from {@code a} to {@code z}, re-struck every couple of ticks. */
    public static void lightning(MultiBufferSource b, PoseStack ps, Vec3 cam, Vec3 a, Vec3 z, float t, int seed, float width, int rgb, float alpha) {
        if (alpha <= 0.01F) return;
        java.util.Random r = new java.util.Random(seed * 7919L + (long) (t / 2));
        VertexConsumer g = glow(b);
        Vec3 d = z.subtract(a);
        double len = d.length();
        int segs = Math.max(4, (int) (len * 1.5));
        Vec3 prev = a;
        for (int i = 1; i <= segs; i++) {
            Vec3 p = a.add(d.scale(i / (double) segs));
            if (i < segs) p = p.add((r.nextDouble() - 0.5) * len * 0.12, (r.nextDouble() - 0.5) * len * 0.12, (r.nextDouble() - 0.5) * len * 0.12);
            Vec3 view = cam.subtract(prev);
            Vec3 sd = p.subtract(prev).cross(view);
            if (sd.lengthSqr() > 1e-8) {
                sd = sd.normalize().scale(width);
                Draw.quad(g, ps, cam, prev.add(sd), p.add(sd), p.subtract(sd), prev.subtract(sd), col(HOT, alpha), col(HOT, alpha), col(HOT, alpha), col(HOT, alpha));
                Vec3 sd2 = sd.scale(3);
                Draw.quad(g, ps, cam, prev.add(sd2), p.add(sd2), p, prev, col(rgb, 0), col(rgb, 0), col(rgb, alpha * 0.6F), col(rgb, alpha * 0.6F));
                Draw.quad(g, ps, cam, prev, p, p.subtract(sd2), prev.subtract(sd2), col(rgb, alpha * 0.6F), col(rgb, alpha * 0.6F), col(rgb, 0), col(rgb, 0));
            }
            prev = p;
        }
    }

    /** Soul faces turning round {@code c} in a ring of radius {@code r}, tilted {@code tilt} radians. */
    public static void orbitFaces(MultiBufferSource b, PoseStack ps, Vec3 cam, Vec3 c, double r, float t, int n, double tilt, double speed, float a, int seed) {
        if (a <= 0.01F) return;
        for (int i = 0; i < n; i++) {
            double an = t * speed + i * Math.PI * 2 / n;
            Vec3 p = c.add(Math.cos(an) * r, Math.sin(an) * Math.sin(tilt) * r, Math.sin(an) * Math.cos(tilt) * r);
            sprite(b, i % 2 == 0 ? FACES[(i + seed) % FACES.length] : loop(SWOOP, t, 1F, i + seed), ps, cam, p, 0.5F, (float) an, col(PALE, a));
        }
    }

    /** His seal on the floor at {@code c}. */
    public static void seal(MultiBufferSource b, PoseStack ps, Vec3 cam, Vec3 c, double r, double rot, int rgb, float a) {
        if (a <= 0.01F) return;
        flat(b, GLOW, ps, cam, c, r * 1.4, 0, col(DEEP, 0.45F * a));
        flat(b, SEAL, ps, cam, c.add(0, 0.01, 0), r, rot, col(rgb, a));
    }

    /** A sprite sequence played once over {@code life} ticks, camera-facing. */
    public static void burstSprite(MultiBufferSource b, PoseStack ps, Vec3 cam, ResourceLocation[] seq, Vec3 p, float size, float age, float life, int rgb) {
        if (age < 0 || age > life) return;
        sprite(b, at(seq, age / life), ps, cam, p, size, 0, col(rgb, 1F - age / life));
    }

    public static ResourceLocation[] rings() {
        return RINGS;
    }

    public static ResourceLocation[] impulse() {
        return IMPULSE;
    }

    public static ResourceLocation[] flames() {
        return FLAMES;
    }

        private static Vec3 chest(Entity e, float partial) {
        return e.getPosition(partial).add(0, e.getBbHeight() * 0.62, 0);
    }

    public static void render(SoulFx e, float partial, PoseStack ps, MultiBufferSource b) {
        Vec3 o = e.getPosition(partial);
        float t = e.tickCount + partial;
        switch (e.kind()) {
            case SoulFx.SEAL -> seal(e, b, ps, o, t);
            case SoulFx.PILLAR -> pillar(e, b, ps, o, t);
            case SoulFx.WAVE -> wave(e, b, ps, o, t);
            case SoulFx.FISSURE -> fissure(e, b, ps, o, t);
            case SoulFx.METEOR -> meteor(e, b, ps, o, t);
            case SoulFx.BLADE -> blade(e, b, ps, o, t, partial);
            case SoulFx.LANCE -> lance(e, b, ps, o, t);
            case SoulFx.NOVA -> nova(e, b, ps, o, t);
            case SoulFx.CHAIN -> chain(e, b, ps, o, t, partial);
            case SoulFx.ORBIT -> orbit(e, b, ps, o, t, partial);
            case SoulFx.WARD -> ward(e, b, ps, o, t, partial);
            case SoulFx.VORTEX -> vortex(e, b, ps, o, t, partial);
            case SoulFx.RIFT -> rift(e, b, ps, o, t);
            case SoulFx.BURST -> burst(e, b, ps, o, t);
            case SoulFx.RISE -> rise(e, b, ps, o, t);
            default -> {}
        }
    }

    // ------------------------------------------------------------------ his seal: what is about to land

    /** His seal burning in on the floor, its inner ring closing; at the end it flares (that is the moment). */
    private static void seal(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), r = e.radius(), k = Mth.clamp(t / life, 0, 1);
        float in = ease(t / 6F), a = fade(t, life, 4, 2);
        Vec3 c = o.add(0, 0.06, 0);
        float flare = Mth.clamp((t - (life - 5)) / 5F, 0, 1);
        // the dark it burns into, then the seal itself, drawn in turning
        flat(b, GLOW, ps, o, c, r * 1.5, 0, col(DEEP, 0.5F * a));
        flat(b, SEAL, ps, o, c.add(0, 0.01, 0), r * (0.75 + 0.25 * in), t * 0.015 + e.getId(), col(HadeanFx.mix(BLUE, HOT, flare), (0.85F + 0.6F * flare) * a * in));
        // the ring closing on its centre: when it arrives, it lands
        VertexConsumer g = glow(b);
        double rr = Math.max(0.15, r * (1 - k));
        Draw.ring(g, ps, o, c.add(0, 0.02, 0), rr - 0.08, rr + 0.08, 48, col(HOT, 0.9F * a), col(BLUE, 0.2F * a));
        // his flame standing round the edge, rising as it closes
        int n = Math.max(6, (int) (r * 5));
        for (int i = 0; i < n; i++) {
            double ang = i * Math.PI * 2 / n + t * 0.02;
            Vec3 p = c.add(Math.cos(ang) * r * 0.97, 0, Math.sin(ang) * r * 0.97);
            float hgt = (0.25F + 0.55F * k + 0.4F * flare) * (0.8F + 0.2F * Mth.sin(t * 0.4F + i));
            upright(b, loop(FLAMES, t, 0.8F, i), ps, o, p, 0.35 * hgt + 0.2, hgt, col(BLUE, 0.9F * a * in));
        }
    }

    // ------------------------------------------------------------------ what erupts, rolls, splits and falls

    /**
     * Soul fire standing up out of the floor: his own flame (the Underworld Knight's sprites) in rings of crossed sheets turning about
     * {@code base}, wide at the foot and guttering thin at the top, a soft core of light down the middle. Never a drawn tube.
     */
    public static void flameColumn(MultiBufferSource b, PoseStack ps, Vec3 o, Vec3 base, double h, double r, float a, float t, int seed) {
        if (a <= 0.01F || h <= 0.05) return;
        double w = Math.max(0.5, r * 1.9);
        int layers = Math.max(1, (int) Math.ceil(h / (w * 0.55)));
        for (int l = 0; l < layers; l++) {
            double y = l * h / layers, k = l / (double) layers;
            double lw = w * (1.05 - 0.55 * k), lh = Math.min(h - y + lw * 0.2, lw * 1.35);
            int around = l == 0 ? 4 : 3;
            for (int i = 0; i < around; i++) {
                double ang = i * Math.PI * 2 / around + t * 0.06 + l * 0.9 + seed;
                Vec3 p = base.add(Math.cos(ang) * r * 0.32, y, Math.sin(ang) * r * 0.32);
                float fa = a * (float) (1 - 0.45 * k);
                upright(b, loop(FLAMES, t, 0.9F, i + l * 3 + seed), ps, o, p, lw, lh, col(l == 0 ? HadeanFx.mix(BLUE, HOT, 0.25F) : BLUE, fa));
            }
        }
        upright(b, GLOW, ps, o, base.add(0, -h * 0.1, 0), w * 0.45, h * 1.2, col(BLUE, a * 0.3F));
    }

    /** Block Factory's soul shockwave (a dome of soul-light, as his own landings throw): standing on {@code c}, {@code r} out. */
    public static void dome(MultiBufferSource b, PoseStack ps, Vec3 o, Vec3 c, double r, float a) {
        if (a <= 0.01F || r <= 0.05) return;
        upright(b, SOUL_WAVE, ps, o, c.add(0, -0.05, 0), r * 2, r * 0.8, col(HadeanFx.mix(BLUE, PALE, 0.4F), 0.6F * a));
    }

    /** A wall of soul-light standing round {@code c} at {@code r}, {@code h} high (the bright foot of his soul shockwave, round the ring). */
    public static void crest(MultiBufferSource b, PoseStack ps, Vec3 o, Vec3 c, double r, double h, float a, float t) {
        if (a <= 0.01F || h <= 0.02) return;
        VertexConsumer vc = add(b, SOUL_WAVE);
        int n = Math.max(12, Math.min(72, (int) (r * 5)));
        int top = col(BLUE, 0), foot = col(HadeanFx.mix(BLUE, HOT, 0.3F), a);
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
            Vec3 p0 = c.add(Math.cos(a0) * r, 0, Math.sin(a0) * r), p1 = c.add(Math.cos(a1) * r, 0, Math.sin(a1) * r);
            float u0 = (float) ((i % 3) / 3.0 + t * 0.01), u1 = u0 + 1F / 3;
            quadCol(vc, ps, o, p0.add(0, h, 0), p1.add(0, h, 0), p1, p0, top, top, foot, foot, u0, 0.42F, u1, 1F);
        }
    }

    /** Soul fire left burning on the floor ({@link SoulFx#FLAME}): his flame in tufts over its {@code radius}, the floor dark under it. */
    public static void patch(SoulFx e, float partial, PoseStack ps, MultiBufferSource b) {
        Vec3 o = e.getPosition(partial);
        float t = e.tickCount + partial, r = e.radius(), a = fade(t, e.life(), 6, 12);
        if (a <= 0.01F) return;
        flat(b, GLOW, ps, o, o.add(0, 0.05, 0), r * 1.4, 0, col(DEEP, 0.5F * a));
        java.util.Random rng = new java.util.Random(e.getId() * 7919L);
        int tufts = Math.max(4, (int) (r * r * 2.2F));
        for (int i = 0; i < tufts; i++) {
            double ang = rng.nextDouble() * Math.PI * 2, d = Math.sqrt(rng.nextDouble()) * r;
            float w = 0.5F + rng.nextFloat() * 0.3F, h = (0.55F + rng.nextFloat() * 0.5F) * (0.85F + 0.15F * Mth.sin(t * 0.3F + i));
            upright(b, loop(FLAMES, t, 0.8F, i), ps, o, o.add(Math.cos(ang) * d, 0, Math.sin(ang) * d), w, h * a, col(BLUE, 0.85F * a));
        }
    }

    /** Soul fire erupting out of the floor: a column of his flame that bursts up and thins, souls climbing it, the shockwave thrown out at its foot. */
    private static void pillar(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), r = e.radius(), H = e.param() > 0 ? e.param() : 4.5F, k = t / life;
        float up = ease(t / 3F), a = 1F - Mth.clamp((t - life * 0.45F) / (life * 0.55F), 0, 1);
        double h = H * up * (1 + 0.15 * k);
        flameColumn(b, ps, o, o, h, r * 0.62 * (1 - 0.35 * k), a, t, e.getId());
        // the blast at its foot: his dome, the ring of the Knight's shockwave rolling out, a low flash (not white: stood on, it would blind)
        float blast = 1F - Mth.clamp(t / 9F, 0, 1);
        dome(b, ps, o, o, r * (0.7 + 1.4 * ease(t / 6F)), 0.9F * blast);
        flat(b, SHOCK, ps, o, o.add(0, 0.08, 0), r * (1.0 + 2.6 * ease(k * 1.6F)), e.getId(), col(PALE, a * (1 - k)));
        sprite(b, LIGHT, ps, o, o.add(0, 0.4, 0), (float) (r * 1.3 * (1 - k)), 0, col(BLUE, 0.5F * a));
        // the souls it carries up, swooping round it
        for (int i = 0; i < 5; i++) {
            float y = (float) ((t * 0.32 + i * 0.9) % Math.max(1, h));
            double ang = t * 0.35 + i * 1.257;
            Vec3 p = o.add(Math.cos(ang) * r * 0.55, y, Math.sin(ang) * r * 0.55);
            sprite(b, i % 2 == 0 ? FACES[(e.getId() + i) % FACES.length] : loop(SWOOP, t, 0.9F, i), ps, o, p, 0.42F, (float) ang, col(PALE, a * 0.95F));
        }
    }

    /** A ring of soul fire rolling out along the floor, at the speed the blow behind it strikes (1.5 + 0.9 a tick): a wall of soul-light to jump. */
    private static void wave(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float reach = e.param();
        if (t > reach + 2) return;
        double r = 1.5 + 0.9 * t;
        float k = t / reach, a = 1F - k * k;
        VertexConsumer g = glow(b);
        Draw.ring(g, ps, o, o.add(0, 0.05, 0), Math.max(0.1, r - 1.6), r, 72, 0, col(BLUE, 0.5F * a));
        Draw.ring(g, ps, o, o.add(0, 0.06, 0), r - 0.12, r + 0.3, 72, col(HOT, a), 0);
        // the Knight's own shockwave ring laid on the floor at its front, and the wall standing on it: low and hot, the height of a jump
        flat(b, SHOCK, ps, o, o.add(0, 0.07, 0), r * 1.12, e.getId() * 0.7, col(PALE, 0.8F * a));
        crest(b, ps, o, o.add(0, 0.02, 0), r, 0.55 + 0.75 * (1 - k), a, t);
        // his flames riding the crest
        int n = (int) Math.min(48, r * 1.8);
        for (int i = 0; i < n; i++) {
            double ang = i * Math.PI * 2 / n + e.getId();
            upright(b, loop(FLAMES, t, 0.9F, i), ps, o, o.add(Math.cos(ang) * r, 0, Math.sin(ang) * r), 0.75, 0.9 * a + 0.25, col(PALE, 0.85F * a));
        }
    }

    /** The floor split forward from where his sword went in: a burning crack running out, and soul fire erupting along it as it goes. */
    private static void fissure(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), len = e.param();
        Vec3 fwd = Vec3.directionFromRotation(0, e.aim());
        Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
        double run = Math.min(len, 2.5 + 0.9 * t);
        float a = 1F - Mth.clamp((t - (life - 14)) / 14F, 0, 1);
        Vec3 a0 = o.add(0, 0.07, 0), a1 = a0.add(fwd.scale(run));
        // the crack: glow beneath, the jagged seam over it
        Draw.strip(glow(b), ps, o, a0, a1, 1.6, col(BLUE, 0.55F * a), 0);
        double w = 0.55;
        Draw.quadUv(add(b, CRACK), ps, o, a0.add(side.scale(w)), a1.add(side.scale(w)), a1.subtract(side.scale(w)), a0.subtract(side.scale(w)), col(HOT, a), 0, 0, (float) (run / 4), 1);
        Draw.quadUv(add(b, CRACK), ps, o, a0.add(side.scale(w * 1.6)), a1.add(side.scale(w * 1.6)), a1.subtract(side.scale(w * 1.6)), a0.subtract(side.scale(w * 1.6)), col(BLUE, 0.6F * a), 0.37F, 0, 0.37F + (float) (run / 5), 1);
        // eruptions where the server strikes: the k-th at 2 + 2k ticks, 2.5 + 1.8k out (each 1.6 round, as its hit)
        for (int k = 0; k < 9; k++) {
            float age = t - (2 + 2 * k);
            double d = 2.5 + 1.8 * k;
            if (age < 0 || d > len + 0.1 || age > 14) continue;
            Vec3 p = o.add(fwd.scale(d));
            float ka = 1F - age / 14F;
            flameColumn(b, ps, o, p, 3.0 * ease(age / 2F) * ka + 0.3, 0.55, ka, t, k * 5 + e.getId());
            dome(b, ps, o, p, 0.6 + 1.0 * ease(age / 5F), 0.85F * (1 - Mth.clamp(age / 7F, 0, 1)));
            upright(b, at(RIFTS, age / 14F), ps, o, p.add(0, -0.1, 0), 1.4, 2.0, col(PALE, ka * 0.8F));
        }
    }

    /** Blue candle-fire falling out of the dark onto its seal ({@code param}: when it lands), and what it does when it does. */
    private static void meteor(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float land = e.param(), r = e.radius();
        if (t < land) {
            float fall = (land - t) / 12F;
            if (fall > 1) return;
            Vec3 head = o.add(0, fall * 20, 0), prev = o.add(0, Math.min(1.2, fall + 0.3) * 20, 0);
            HadeanFx.orb(ps, b, o, head, prev, 0.6F, BLUE, 1F, t);
            // its tail: his flame streaming up off it
            for (int i = 0; i < 5; i++)
                upright(b, loop(FLAMES, t, 1.1F, i), ps, o, head.add(0, -0.3 + i * 0.55, 0), 0.9 - i * 0.12, 1.1, col(i == 0 ? PALE : BLUE, 0.9F - i * 0.14F));
            // its light on the floor, growing as it comes
            Draw.ring(glow(b), ps, o, o.add(0, 0.05, 0), 0.1, r * 1.2, 32, col(BLUE, 0.5F * (1 - fall)), 0);
            return;
        }
        float age = t - land, k = age / 14F;
        if (k > 1) return;
        float a = 1F - k;
        dome(b, ps, o, o, r * (0.8 + 1.2 * ease(k * 2)), a);
        flat(b, SHOCK, ps, o, o.add(0, 0.08, 0), r * (0.9 + 2.0 * ease(k)), e.getId(), col(PALE, a));
        sprite(b, IMPACT, ps, o, o.add(0, 0.8, 0), r * 1.4F * ease(k * 2), e.getId(), col(BLUE, a * 0.8F));
        flameColumn(b, ps, o, o, 1.6 * a + 0.2, r * 0.5, a, t, e.getId());
    }

    /**
     * A soul blade: a ghost of his own sword (his model's, in soul-light), hanging turned to its mark ({@code param} ticks), then flying, a
     * wake behind it. {@code radius} sizes it (1: a thrown blade; the Echo's phantom blades drop bigger).
     */
    private static void blade(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t, float partial) {
        Vec3 v = e.getDeltaMovement();
        if (v.lengthSqr() < 1e-6) return;
        Vec3 dir = v.normalize();
        float hover = e.param(), in = ease(t / 6F), size = e.radius();
        Vec3 c = t < hover ? o.add(0, 0.12 * Mth.sin(t * 0.5F), 0) : o;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (SWORD) {
            float s = 0.5F * size;
            double len = PhantomSword.length() * s;
            Vec3 guard = c.subtract(dir.scale(len * 0.55));
            PhantomSword.draw(b, ps, o, guard, dir, cam.subtract(c), s, col(HadeanFx.mix(BLUE, HOT, 0.45F), in));
            PhantomSword.draw(b, ps, o, guard.subtract(dir.scale(0.05)), dir, cam.subtract(c), s * 1.08F, col(BLUE, 0.35F * in));
            sprite(b, GLOW, ps, o, c, (float) (len * 0.55), 0, col(BLUE, 0.35F * in));
            if (t >= hover) {
                Vec3 tail = guard.subtract(dir.scale(Math.min(6, (t - hover) * 1.4)));
                Vec3 side = dir.cross(cam.subtract(c));
                side = side.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : side.normalize();
                Draw.quad(glow(b), ps, o, guard.add(side.scale(0.3 * size)), tail, tail, guard.subtract(side.scale(0.3 * size)), col(BLUE, 0.6F), 0, 0, col(BLUE, 0.6F));
                sprite(b, loop(GUST, t, 1F, e.getId()), ps, o, guard, 0.7F * size, t * 0.3F, col(PALE, 0.5F));
            }
            return;
        }
        Vec3 side = dir.cross(cam.subtract(c));
        side = side.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : side.normalize();
        double len = 2.4 * size, w = 0.34 * size;
        Vec3 tip = c.add(dir.scale(len * 0.6)), hilt = c.subtract(dir.scale(len * 0.4));
        int col = col(HadeanFx.mix(BLUE, HOT, 0.4F), in);
        // the blade, point first (the texture's top is its point)
        Draw.quadUv(add(b, BLADE), ps, o, tip.add(side.scale(w)), tip.subtract(side.scale(w)), hilt.subtract(side.scale(w)), hilt.add(side.scale(w)), col, 0, 0, 1, 1);
        Vec3 side2 = dir.cross(side).normalize();
        Draw.quadUv(add(b, BLADE), ps, o, tip.add(side2.scale(w)), tip.subtract(side2.scale(w)), hilt.subtract(side2.scale(w)), hilt.add(side2.scale(w)), col(BLUE, in * 0.7F), 0, 0, 1, 1);
        sprite(b, GLOW, ps, o, c, 1.1F, 0, col(BLUE, 0.5F * in));
        if (t >= hover) {
            Vec3 tail = hilt.subtract(dir.scale(Math.min(5, (t - hover) * 1.4)));
            Draw.quad(glow(b), ps, o, hilt.add(side.scale(0.22)), tail, tail, hilt.subtract(side.scale(0.22)), col(BLUE, 0.7F), 0, 0, col(BLUE, 0.7F));
            sprite(b, loop(GUST, t, 1F, e.getId()), ps, o, hilt, 0.6F, t * 0.3F, col(PALE, 0.6F));
        }
    }

    /**
     * His thrust run on as a lance: the line it will take burnt along the floor and dashed in the air for its wind ({@code radius} ticks), then a
     * ghost of his sword, huge, driven through it, rings shed along it.
     */
    private static void lance(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float len = e.param(), life = e.life();
        Vec3 fwd = Vec3.directionFromRotation(0, e.aim());
        Vec3 end = o.add(fwd.scale(len));
        Vec3 floor0 = o.add(0, -1.52, 0), floor1 = end.add(0, -1.52, 0);
        int wind = Math.max(1, Math.round(e.radius()));
        if (t < wind) {
            float a = 0.35F + 0.35F * Mth.sin(t * 1.5F), in = ease(t / 5F);
            Draw.strip(glow(b), ps, o, floor0, floor0.lerp(floor1, in), 1.9, col(BLUE, 0.45F), 0);
            Draw.strip(glow(b), ps, o, floor0, floor0.lerp(floor1, in), 0.5, col(HOT, 0.6F), 0);
            for (int i = 0; i < 12; i++) {
                if ((i + (int) (t * 0.8F)) % 3 == 0) continue;
                Vec3 p0 = o.lerp(end, i / 12.0), p1 = o.lerp(end, (i + 0.6) / 12.0);
                Draw.strip(glow(b), ps, o, p0, p1, 0.25, col(BLUE, a), 0);
            }
            sprite(b, GLOW, ps, o, o, 0.8F + t * 0.1F, 0, col(BLUE, 0.6F));
            return;
        }
        float age = t - wind, k = age / Math.max(1, life - wind), a = 1F - k;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 side = fwd.cross(cam.subtract(o.lerp(end, 0.5)));
        side = side.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : side.normalize();
        if (SWORD) {
            // driven out along the line in three ticks, its point at the end of it
            float s = (float) Math.min(2.4, Math.max(0.8, len / PhantomSword.length() * 0.8));
            double blade = PhantomSword.length() * s;
            Vec3 guard = end.subtract(fwd.scale(blade)).lerp(o.subtract(fwd.scale(blade * 0.6)), 1 - ease(age / 3F));
            PhantomSword.draw(b, ps, o, guard, fwd, new Vec3(0, 1, 0), s, col(HadeanFx.mix(BLUE, HOT, 0.5F), a));
            PhantomSword.draw(b, ps, o, guard, fwd, new Vec3(0, 1, 0), s * 1.06F, col(BLUE, 0.4F * a));
        }
        Draw.quad(glow(b), ps, o, o.add(side.scale(0.3 * a)), end.add(side.scale(0.06)), end.subtract(side.scale(0.06)), o.subtract(side.scale(0.3 * a)), col(HOT, a * 0.8F), col(PALE, a * 0.5F), col(PALE, a * 0.5F), col(HOT, a * 0.8F));
        Draw.strip(glow(b), ps, o, floor0, floor1, 1.4 * a, col(BLUE, 0.4F * a), 0);
        // rings shed along it, standing across its line
        Vec3 up = new Vec3(0, 1, 0), across = new Vec3(-fwd.z, 0, fwd.x);
        for (int i = 1; i <= 5; i++) {
            Vec3 c = o.lerp(end, i / 6.0);
            double rr = 0.5 + 1.4 * ease(k * 1.4F) * (1 - i * 0.08);
            Draw.quadUv(add(b, SHOCK), ps, o, c.add(across.scale(rr)).add(up.scale(rr)), c.subtract(across.scale(rr)).add(up.scale(rr)),
                    c.subtract(across.scale(rr)).subtract(up.scale(rr)), c.add(across.scale(rr)).subtract(up.scale(rr)), col(PALE, a), 0, 0, 1, 1);
        }
        sprite(b, LIGHT, ps, o, end, 1.6F * a, 0, col(HOT, a));
        sprite(b, at(IMPULSE, k), ps, o, end, 2.2F, 0, col(BLUE, a));
    }

    /** The nova: his seal across the whole blast, the hall's souls spiralling into him, his light swelling; then it breaks. {@code param}: the wind-up. */
    private static void nova(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float wind = e.param(), reach = e.radius();
        // a wearer of his armor casting it (aim 1): they stand in its heart, so its light is kept small enough to see through
        boolean worn = e.aim() != 0;
        float glare = worn ? 0.45F : 1F;
        Vec3 core = o.add(0, 2.4, 0);
        if (t < wind) {
            float k = t / wind, a = ease(t / 10F);
            flat(b, GLOW, ps, o, o.add(0, 0.05, 0), reach * 1.3, 0, col(DEEP, 0.55F * a));
            flat(b, SEAL, ps, o, o.add(0, 0.07, 0), reach, -t * 0.01, col(BLUE, (0.6F + 0.4F * k) * a));
            // the edge of the blast: a ring of his flame standing on it, closing in (be out of it, or out of his sight, when it ends)
            double rr = Math.max(0.5, reach * (1 - k));
            Draw.ring(glow(b), ps, o, o.add(0, 0.09, 0), rr - 0.15, rr + 0.15, 96, col(HOT, a), col(BLUE, 0.2F * a));
            Draw.ring(glow(b), ps, o, o.add(0, 0.08, 0), reach - 0.1, reach + 0.25, 96, col(BLUE, 0.7F * a), 0);
            int n = (int) (reach * 2.5);
            for (int i = 0; i < n; i++) {
                double ang = i * Math.PI * 2 / n + t * 0.01;
                upright(b, loop(FLAMES, t, 0.8F, i), ps, o, o.add(Math.cos(ang) * reach, 0, Math.sin(ang) * reach), 0.7, 0.5 + 0.6 * k, col(BLUE, 0.8F * a));
            }
            // the souls of the hall, spiralling into him
            for (int i = 0; i < 18; i++) {
                float s = ((t * 0.018F + i / 18F) % 1F);
                double d = (reach + 2) * (1 - s), ang = i * 2.4 + s * 6;
                Vec3 p = core.add(Math.cos(ang) * d, (1 - s) * (Math.sin(i) * 2.5), Math.sin(ang) * d);
                sprite(b, i % 2 == 0 ? FACES[i % FACES.length] : loop(SWOOP, t, 0.9F, i), ps, o, p, 0.55F, (float) ang, col(PALE, a * Mth.sin(s * Mth.PI)));
            }
            // his light swelling, beating faster
            float beat = 0.8F + 0.2F * Mth.sin(t * (0.3F + k * 0.9F));
            sprite(b, GLOW, ps, o, core, (1.2F + 3.2F * k) * beat * glare, 0, col(BLUE, 0.8F * a));
            sprite(b, FLARE, ps, o, core, (0.8F + 2.0F * k) * beat * glare, t * 0.05F, col(HOT, a));
            return;
        }
        float age = t - wind, k = age / 30F;
        if (k > 1) return;
        float a = 1F - k * k;
        double r = 0.8 + (reach + 3) * ease(k * 1.3F);
        VertexConsumer g = glow(b);
        Draw.ring(g, ps, o, o.add(0, 0.06, 0), r * 0.82, r, 96, col(BLUE, a * 0.25F), col(HOT, a));
        Draw.ring(g, ps, o, o.add(0, 0.06, 0), r, r + 0.9, 96, col(HOT, a), 0);
        flat(b, SHOCK_L, ps, o, o.add(0, 0.08, 0), r * 1.15, 0, col(PALE, a));
        crest(b, ps, o, o.add(0, 0.02, 0), r, 3.2 * a + 0.3, a, age);
        dome(b, ps, o, o, (worn ? 3 : reach * 0.9) * ease(k * 3), a * glare);
        sprite(b, LIGHT, ps, o, core, (worn ? 2.5F : reach * 1.4F) * (1 - 0.6F * k), 0, col(HOT, a * glare));
        sprite(b, IMPACT, ps, o, core, (worn ? 3.5F : reach * 1.2F) * ease(k * 2), 0, col(BLUE, a * glare));
        for (int i = 0; i < 16; i++) {
            double ang = i * Math.PI / 8;
            double d = reach * 1.1 * ease(k);
            sprite(b, FACES[i % FACES.length], ps, o, core.add(Math.cos(ang) * d, Math.sin(i) * 1.2 * k, Math.sin(ang) * d), 0.7F, (float) ang, col(PALE, a));
        }
    }

    // ------------------------------------------------------------------ what holds you, and what holds him

    /** A candle's chain: blue light in links from its flame to the one it holds, a shackle of light round them. */
    private static void chain(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t, float partial) {
        Entity from = e.level().getEntity(e.from()), to = e.level().getEntity(e.to());
        if (from == null || to == null) return;
        float in = ease(t / 10F);
        Vec3 a = from.getPosition(partial).add(0, from instanceof TreacherousCandle ? 1.45 : from.getBbHeight() * 0.8, 0), c = chest(to, partial).add(0, -0.25, 0);
        HadeanFx.chain(ps, b, o, a, c, 0.55F, 0.95F * in, BLUE, t, e.getId());
        Vec3 waist = to.getPosition(partial).add(0, to.getBbHeight() * 0.45, 0);
        Draw.ring(glow(b), ps, o, waist, 0.42, 0.55, 24, col(BLUE, 0.7F * in), col(BLUE, 0.1F * in));
        sprite(b, GLOW, ps, o, c, 0.5F, 0, col(BLUE, 0.6F * in));
    }

    /** The souls he has stolen, circling his head, trailing light: {@code radius} of them. */
    private static void orbit(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t, float partial) {
        Entity h = e.level().getEntity(e.from());
        int n = Math.round(e.radius());
        if (h == null || n <= 0) return;
        Vec3 c = h.getPosition(partial).add(0, h.getBbHeight() * 0.95, 0);
        for (int i = 0; i < n; i++) {
            double ang = t * 0.11 + i * Math.PI * 2 / n, ang0 = ang - 0.35;
            double bob = Math.sin(t * 0.13 + i) * 0.25;
            Vec3 p = c.add(Math.cos(ang) * 1.9, bob, Math.sin(ang) * 1.9), p0 = c.add(Math.cos(ang0) * 1.9, bob, Math.sin(ang0) * 1.9);
            HadeanFx.orb(ps, b, o, p, p0, 0.3F, BLUE, 0.9F, t + i);
            sprite(b, FACES[(i + e.getId()) % FACES.length], ps, o, p, 0.36F, 0, col(PALE, 0.95F));
        }
    }

    /** His ward, under his feet: his seal turning ({@code param} 0 candles, 1 a banner, 2 his dead), {@code radius} how strong. */
    private static void ward(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t, float partial) {
        Entity h = e.level().getEntity(e.from());
        float s = e.radius();
        if (h == null || s <= 0.01F) return;
        Vec3 c = h.getPosition(partial).add(0, 0.06, 0);
        float in = ease(t / 10F) * s;
        int kind = Math.round(e.param());
        flat(b, SEAL, ps, o, c, kind == 2 ? 2.2 : 2.8, t * (kind == 1 ? -0.02 : 0.012), col(BLUE, 0.75F * in));
        if (kind != 2) {
            // a ring of his flame standing round him, low, and a faint wall of soul-light on it
            crest(b, ps, o, c, 2.2, 0.9, 0.35F * in, t);
            for (int i = 0; i < 10; i++) {
                double ang = i * Math.PI / 5 + t * 0.015;
                upright(b, loop(FLAMES, t, 0.7F, i), ps, o, c.add(Math.cos(ang) * 2.2, 0, Math.sin(ang) * 2.2), 0.5, 0.55 + 0.15 * Mth.sin(t * 0.2F + i), col(BLUE, 0.6F * in));
            }
        }
        for (int i = 0; i < 3; i++) {
            float y = (float) ((t * 0.04 + i / 3.0) % 1.0);
            Draw.ring(glow(b), ps, o, c.add(0, y * h.getBbHeight(), 0), 2.0 - y * 0.4, 2.1 - y * 0.4, 40, col(BLUE, 0.4F * in * (1 - y)), 0);
        }
    }

    /** "Hold still.": a maw of souls turning round him, closing as he draws. */
    private static void vortex(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t, float partial) {
        Entity h = e.level().getEntity(e.from());
        if (h == null) return;
        float life = e.life(), k = Mth.clamp(t / life, 0, 1), a = fade(t, life, 6, 3);
        Vec3 c = chest(h, partial);
        for (int ring = 0; ring < 2; ring++) {
            double r = (6.5 - 4.5 * k) * (1 - ring * 0.3);
            int n = 14 - ring * 4;
            for (int i = 0; i < n; i++) {
                double ang = (ring == 0 ? 1 : -1) * t * (0.12 + 0.25 * k) + i * Math.PI * 2 / n;
                Vec3 p = c.add(Math.cos(ang) * r, Math.sin(ang * 2 + ring) * 0.6 - ring * 0.8, Math.sin(ang) * r);
                sprite(b, i % 2 == 0 ? FACES[(i + ring) % FACES.length] : loop(SWOOP, t, 1F, i), ps, o, p, 0.5F, (float) ang, col(PALE, a * 0.9F));
            }
        }
        sprite(b, GLOW, ps, o, c, 1.5F + 2.5F * k, 0, col(DEEP, 0.9F * a));
        sprite(b, loop(GUST, t, 0.7F, 0), ps, o, c, 2.5F - k, t * 0.2F, col(BLUE, 0.7F * a));
    }

    // ------------------------------------------------------------------ the floor opening

    /** The rift he sinks into ({@code param} 0) or stands up out of (1): a pool of dark, the rift tearing open in it, souls going down or up. */
    private static void rift(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), k = t / life, a = fade(t, life, 4, 8), r = e.radius();
        boolean up = e.param() > 0.5F;
        Vec3 c = o.add(0, 0.05, 0);
        Draw.quadUv(b.getBuffer(CineRenderTypes.plain(GLOW)), ps, o, c.add(-r * 1.4, 0, -r * 1.4), c.add(r * 1.4, 0, -r * 1.4), c.add(r * 1.4, 0, r * 1.4), c.add(-r * 1.4, 0, r * 1.4), col(VOID, 0.95F * a), 0, 0, 1, 1);
        Draw.ring(glow(b), ps, o, c, r * 0.9, r * 1.1, 40, col(BLUE, 0.8F * a), 0);
        upright(b, at(RIFTS, k), ps, o, c.add(0, -0.2, 0), r * 1.3, r * 2.6, col(PALE, a));
        for (int i = 0; i < 6; i++) {
            float s = (t * 0.06F + i / 6F) % 1F;
            double ang = i * 1.05 + t * 0.1;
            Vec3 p = c.add(Math.cos(ang) * r * 0.6, (up ? s : 1 - s) * 2.6, Math.sin(ang) * r * 0.6);
            sprite(b, FACES[i % FACES.length], ps, o, p, 0.38F, 0, col(PALE, a * Mth.sin(s * Mth.PI)));
        }
    }

    /** A burst: a candle snuffed, a banner fallen, his hold broken. Light, a ring, souls flung out. */
    private static void burst(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), k = t / life, a = 1F - k, r = e.radius();
        sprite(b, LIGHT, ps, o, o, r * 2F * (1 - 0.5F * k), 0, col(HOT, a));
        sprite(b, at(RINGS, k), ps, o, o, r * (0.6F + 1.4F * ease(k)), 0, col(BLUE, a));
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4 + e.getId();
            Vec3 p = o.add(Math.cos(ang) * r * 1.6 * ease(k), Math.sin(i * 1.3) * 0.6 * k + 0.4 * k, Math.sin(ang) * r * 1.6 * ease(k));
            sprite(b, FACES[i % FACES.length], ps, o, p, 0.4F, (float) ang, col(PALE, a));
        }
    }

    /**
     * One of his dead climbing out (it rises through the floor itself: army/Rising; {@code param} the climb's length, 0 a moment's burst):
     * the floor cracking open in a star under it, his soul shockwave thrown up off it, flame licking round the rim, the Knight's ring rolling out.
     */
    private static void rise(SoulFx e, MultiBufferSource b, PoseStack ps, Vec3 o, float t) {
        float life = e.life(), r = Math.max(0.8F, e.radius()), climb = Math.max(6, e.param());
        float a = 1F - Mth.clamp((t - climb) / Math.max(1, life - climb), 0, 1), open = ease(t / 4F);
        Vec3 c = o.add(0, 0.06, 0);
        // the dark of the hole it comes out of, and the crack running out from it
        flat(b, GLOW, ps, o, c, r * 1.6, 0, col(DEEP, 0.6F * a));
        int arms = 6;
        for (int i = 0; i < arms; i++) {
            double ang = i * Math.PI * 2 / arms + e.getId() * 0.7 + (i % 2) * 0.3;
            Vec3 d = new Vec3(Math.cos(ang), 0, Math.sin(ang)), s = new Vec3(-d.z, 0, d.x);
            double len = r * (1.2 + 0.5 * ((i * 7 + e.getId()) % 3)) * open, w = 0.32;
            Vec3 p0 = c.add(d.scale(0.2)), p1 = c.add(d.scale(len));
            Draw.quadUv(add(b, CRACK), ps, o, p0.add(s.scale(w)), p1.add(s.scale(w * 0.3)), p1.subtract(s.scale(w * 0.3)), p0.subtract(s.scale(w)), col(HOT, 0.9F * a),
                    (i % 4) * 0.25F, 0, (i % 4) * 0.25F + (float) (len / 4), 1);
        }
        // the burst as it breaks the floor, and the ring rolling away
        float blast = 1F - Mth.clamp(t / (climb * 0.6F), 0, 1);
        dome(b, ps, o, o, r * (0.6 + 0.9 * ease(t / 5F)), 0.9F * blast);
        flat(b, SHOCK, ps, o, c.add(0, 0.01, 0), r * (0.6 + 1.8 * ease(t / (climb + 6))), e.getId(), col(PALE, a * (1 - Mth.clamp(t / (climb + 6), 0, 1))));
        // his flame licking up round the rim while it climbs
        int n = 7;
        for (int i = 0; i < n; i++) {
            double ang = i * Math.PI * 2 / n + e.getId();
            float hgt = (0.5F + 0.7F * blast) * (0.8F + 0.2F * Mth.sin(t * 0.5F + i));
            upright(b, loop(FLAMES, t, 0.9F, i), ps, o, c.add(Math.cos(ang) * r * 0.75, 0, Math.sin(ang) * r * 0.75), 0.6, hgt * a, col(BLUE, 0.9F * a));
        }
    }
}
