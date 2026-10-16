package com.groid.cinematics.compat.cataclysm.ignis.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Burning Arena's fire, drawn for Ignis's scenes: lava veins racing in along the four roads to the altar, the ember
 * vortex, the pillar of fire, shockwave rings across the floor. The Burning Arena is a round bowl about 75 across with the
 * Altar of Fire at its centre and four roads (a cross of blackstone) out to four gates; the veins follow those roads (they
 * run along the world's axes whichever way the arena was rotated), and every effect sits on the floor as it really is, so
 * an altar outside an arena still gets them.
 */
public final class IgnisFx {
    static final ResourceLocation FIRE = GroidCinematics.id("textures/fx/fire_column.png");
    static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** Where the veins start: the arena's gates, this far from the altar. */
    public static final double GATE = 35.5;
    /** Ignis's orange, and his soul fire's blue. */
    public static final int FIRE_RGB = 0xFF8A2A, SOUL_RGB = 0x3FE0F0;

    /** His voice is stacked this many times: one sound tops out at full volume (he was hard to hear at 1). */
    public static final int VOICE_COPIES = 3;

    /** One of his lines, at full voice volume. */
    public static void line(String line, Vec3 p, Component who, int color) {
        CineSound.line(com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.BANK, line, p, who, color, VOICE_COPIES);
    }

    private IgnisFx() {}

    // ------------------------------------------------------------------ the floor

    /** The top of the floor under (x, z), searched from a little above {@code y} down; NaN where there is none near. */
    public static double floor(Level level, double x, double z, double y) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int bx = Mth.floor(x), bz = Mth.floor(z);
        for (int by = Mth.floor(y) + 2; by >= Mth.floor(y) - 6; by--) {
            p.set(bx, by, bz);
            var st = level.getBlockState(p);
            if (!st.getCollisionShape(level, p).isEmpty()) {
                double top = st.getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
                return by + top;
            }
        }
        return Double.NaN;
    }

    // ------------------------------------------------------------------ the veins

    /** One road's vein: points from the gate in to the altar, and the cracks branching off it. */
    public record Vein(Vec3 dir, List<Vec3> points, List<List<Vec3>> branches) {}

    /** The four veins, laid on the real floor (worked out once a scene). */
    public static List<Vein> veins(SceneCtx c) {
        Level level = Minecraft.getInstance().level;
        RandomSource rnd = c.random(77);
        List<Vein> out = new ArrayList<>();
        Vec3 a = c.anchor;
        // the four roads, the one towards the summoner first and then round
        Vec3[] dirs = {axis(c.front), axis(c.front.yRot((float) Math.PI / 2)), axis(c.front.scale(-1)), axis(c.front.yRot((float) -Math.PI / 2))};
        for (Vec3 d : dirs) {
            Vec3 side = new Vec3(-d.z, 0, d.x);
            List<Vec3> pts = new ArrayList<>();
            double jitter = 0;
            for (double r = GATE; r >= 1.4; r -= 1.25) {
                jitter = Mth.clamp(jitter + (rnd.nextDouble() - 0.5) * 0.7, -1.1, 1.1);
                double x = a.x + d.x * r + side.x * jitter, z = a.z + d.z * r + side.z * jitter;
                double y = floor(level, x, z, a.y);
                pts.add(Double.isNaN(y) ? null : new Vec3(x, y + 0.03, z));
            }
            List<List<Vec3>> branches = new ArrayList<>();
            for (int i = 3; i < pts.size() - 3; i += 3 + rnd.nextInt(3)) {
                Vec3 from = pts.get(i);
                if (from == null) continue;
                double s = rnd.nextBoolean() ? 1 : -1;
                List<Vec3> br = new ArrayList<>();
                br.add(from);
                Vec3 p = from;
                int n = 2 + rnd.nextInt(3);
                for (int k = 0; k < n; k++) {
                    double px = p.x + side.x * s * (0.8 + rnd.nextDouble() * 0.8) - d.x * (rnd.nextDouble() * 0.9);
                    double pz = p.z + side.z * s * (0.8 + rnd.nextDouble() * 0.8) - d.z * (rnd.nextDouble() * 0.9);
                    double y = floor(level, px, pz, a.y);
                    if (Double.isNaN(y)) break;
                    p = new Vec3(px, y + 0.03, pz);
                    br.add(p);
                }
                if (br.size() > 1) branches.add(br);
            }
            out.add(new Vein(d, pts, branches));
        }
        return out;
    }

    private static Vec3 axis(Vec3 v) {
        return Math.abs(v.x) > Math.abs(v.z) ? new Vec3(Math.signum(v.x), 0, 0) : new Vec3(0, 0, Math.signum(v.z));
    }

    /**
     * The veins drawn: {@code run[i]} 0..1 how far vein i's fire has come in from its gate; {@code glow} their brightness;
     * {@code soul} 0..1 towards blue.
     */
    public static void drawVeins(List<Vein> veins, float[] run, float glow, float soul, float time, PoseStack ps, MultiBufferSource buffers, Vec3 cam) {
        if (glow <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < veins.size(); i++) {
            Vein v = veins.get(i);
            float k = run[i];
            if (k <= 0) continue;
            int n = v.points.size();
            float front = k * (n - 1);
            for (int j = 0; j < n - 1; j++) {
                if (j > front) break;
                Vec3 a = v.points.get(j), b = v.points.get(j + 1);
                if (a == null || b == null) continue;
                float part = Math.min(1F, front - j);
                Vec3 bb = a.lerp(b, part);
                // flicker running along the vein; hottest at its running front
                float flick = 0.75F + 0.25F * Mth.sin(time * 0.6F + j * 1.3F + i * 2F);
                float head = j > front - 3 ? 1.6F : 1F;
                float br = glow * flick * head;
                int core = color(br, soul, 0.95F);
                int edge = color(br * 0.35F, soul, 0F);
                Draw.strip(vc, ps, cam, a, bb, 0.55, core, edge & 0x00FFFFFF);
                Draw.strip(vc, ps, cam, a.add(0, 0.01, 0), bb.add(0, 0.01, 0), 1.6, color(br * 0.3F, soul, 0.6F), 0);
            }
            for (List<Vec3> br : v.branches) {
                // a branch lights once the front has passed its root
                int root = v.points.indexOf(br.get(0));
                float bk = Mth.clamp((front - root) / 4F, 0, 1);
                if (bk <= 0) continue;
                float len = bk * (br.size() - 1);
                for (int j = 0; j < br.size() - 1 && j < len; j++) {
                    Vec3 a = br.get(j), b = a.lerp(br.get(j + 1), Math.min(1F, len - j));
                    float bright = glow * 0.75F * (1F - j / (float) br.size());
                    Draw.strip(vc, ps, cam, a, b, 0.32, color(bright, soul, 0.9F), 0);
                }
            }
        }
    }

    /** Fire colour at brightness {@code k} (orange to white-hot by {@code hot}), towards soul blue by {@code soul}; alpha = k. */
    static int color(float k, float soul, float hot) {
        float r = Mth.lerp(soul, 1.0F, 0.25F), g = Mth.lerp(soul, 0.45F + 0.35F * hot, 0.85F + 0.1F * hot), b = Mth.lerp(soul, 0.1F + 0.3F * hot, 1.0F);
        return Draw.argb(Math.min(1F, k), r, g, b);
    }

    // ------------------------------------------------------------------ the pillar, the vortex

    /**
     * A column of fire up from {@code base}: {@code height} tall, radius {@code r}; two layers turning against each other,
     * scrolling up; {@code a} 0..1 its strength; {@code soul} towards blue.
     */
    public static void drawPillar(Vec3 base, double height, double r, float a, float soul, float time, PoseStack ps, MultiBufferSource buffers, Vec3 cam) {
        if (a <= 0.01F || height <= 0.05) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        int outer = color(a * 0.85F, soul, 0.3F), outerTop = color(a * 0.15F, soul, 0.1F);
        int inner = color(a, soul, 1F), innerTop = color(a * 0.3F, soul, 0.8F);
        float rep = (float) (height / 8.0);
        Draw.tube(vc, ps, cam, base, height, r, r * 1.25, 28, outer, outerTop, 3, rep, -time * 0.045F, 0.3);
        Draw.tube(vc, ps, cam, base, height, r * 0.92, r * 1.1, 28, outer, outerTop, 2, rep * 0.7F, -time * 0.06F + 0.37F, -0.4);
        Draw.tube(vc, ps, cam, base, height * 0.9, r * 0.45, r * 0.6, 20, inner, innerTop, 2, rep * 1.3F, -time * 0.09F, 0.2);
        // the ring of fire where it meets the floor
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(glow, ps, cam, base.add(0, 0.05, 0), r * 0.6, r * 2.2, 40, color(a * 0.9F, soul, 0.8F), 0);
    }

    /** The vortex: a funnel of fire turning in on the altar, {@code k} 0..1 how far it has wound in. */
    public static void drawVortex(Vec3 base, float k, float a, float time, PoseStack ps, MultiBufferSource buffers, Vec3 cam) {
        if (a <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        double r0 = Mth.lerp(k, 9.0, 1.6), r1 = Mth.lerp(k, 13.0, 4.5);
        double h = Mth.lerp(k, 3.0, 9.0);
        int bottom = color(a * 0.7F, 0, 0.5F), top = color(0, 0, 0);
        Draw.tube(vc, ps, cam, base, h, r0, r1, 36, bottom, top, 4, 1.2F, -time * 0.03F, 1.6 + k * 2);
        Draw.tube(vc, ps, cam, base, h * 0.7, r0 * 0.7, r1 * 0.6, 36, color(a * 0.5F, 0, 0.9F), top, 3, 1F, -time * 0.05F + 0.5F, 2.4 + k * 2);
    }

    /** A shockwave across the floor from {@code at}: {@code age} ticks old, out to {@code reach}. */
    public static void drawShockwave(Vec3 at, float age, double reach, int life, float soul, PoseStack ps, MultiBufferSource buffers, Vec3 cam) {
        if (age < 0 || age > life) return;
        float k = age / life;
        double e = 1 - Math.pow(1 - k, 3);
        double r = 0.8 + reach * e;
        float a = (1 - k) * (1 - k);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(vc, ps, cam, at.add(0, 0.06, 0), r * 0.82, r, 64, color(a * 0.25F, soul, 0.5F), color(a, soul, 1F));
        Draw.ring(vc, ps, cam, at.add(0, 0.06, 0), r, r + 0.9, 64, color(a, soul, 1F), 0);
        // a wall of heat standing up off the ring
        VertexConsumer fire = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        Draw.tube(fire, ps, cam, at, 2.2 * (1 - k) + 0.3, r, r + 0.4, 64, color(a, soul, 0.7F), 0, 12, 0.6F, age * 0.05F, 0);
    }

    // ------------------------------------------------------------------ shots

    /** Behind the local player, looking past them at {@code target} (them in shot); a far player is filmed from nearer in. */
    public static com.groid.cinematics.cinema.client.Shot overShoulder(SceneCtx c, Vec3 target, double back, float fov, boolean cut) {
        var me = Minecraft.getInstance().player;
        Vec3 p = me.position();
        Vec3 to = target.subtract(p).multiply(1, 0, 1);
        double dist = to.length();
        to = dist < 1e-3 ? c.front.scale(-1) : to.normalize();
        if (dist > 18) p = target.subtract(to.scale(14)).multiply(1, 0, 1).add(0, p.y, 0);
        Vec3 side = new Vec3(-to.z, 0, to.x);
        Vec3 eye = p.subtract(to.scale(back)).add(side.scale(-0.95)).add(0, 2.15, 0);
        return new com.groid.cinematics.cinema.client.Shot(eye, target, fov, 0, cut);
    }

    /** The way he faces (the scene's front if he is not there). */
    public static Vec3 facing(@org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity e, SceneCtx c) {
        return e == null ? c.front : Vec3.directionFromRotation(0, e.getYRot());
    }

    public static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    // ------------------------------------------------------------------ particles

    /** A gout of flame up from a point (a gate catching), {@code n} embers. */
    public static void burst(Vec3 p, int n, float spread, float up, RandomSource rnd, boolean soul) {
        for (int i = 0; i < n; i++) {
            Vec3 v = new Vec3((rnd.nextFloat() - 0.5) * spread, up * (0.6 + rnd.nextFloat() * 0.8), (rnd.nextFloat() - 0.5) * spread);
            Ember.drift(p.add((rnd.nextFloat() - 0.5) * 1.2, rnd.nextFloat() * 0.6, (rnd.nextFloat() - 0.5) * 1.2), v,
                    soul ? "minecraft:soul_fire_flame" : "minecraft:flame", 18 + rnd.nextInt(16), 0.25F + rnd.nextFloat() * 0.35F, 0xFFFFFF, 1F);
        }
        for (int i = 0; i < n / 3; i++) {
            Vec3 v = new Vec3((rnd.nextFloat() - 0.5) * spread * 0.6, up * (0.4 + rnd.nextFloat() * 0.5), (rnd.nextFloat() - 0.5) * spread * 0.6);
            Ember.drift(p, v, "minecraft:lava", 30 + rnd.nextInt(20), 0.15F + rnd.nextFloat() * 0.1F, 0xFFFFFF, 1F);
        }
    }
}
