package com.groid.cinematics.added.kotm.client.fx;

import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: swarm effects: a volume made of hundreds of small upright sprites (each camera-facing about the vertical axis), not a shell or crossed planes, so
 * nothing intersects and nothing z-fights. Each sprite follows its own track (here a widening helix), grows in at its foot and cools as it climbs; the
 * motion is what animates it. Sheet: tools/vfx_art/fire_swarm.py (4 frames x 3 heats).
 */
final class KSwarm {
    static final ResourceLocation FIRE = FxPalette.tex("swarm_fire");
    static final ResourceLocation WATER = FxPalette.tex("swarm_water");
    static final int FLAMES = 460;
    static final int DROPS = 520;
    /** Undertow: the whirlpool grinds for this many ticks, then the geyser heaves (Titanoserpant's g_undertow: slam at 1.0 s, heave at 1.55 s). */
    static final int GRIND = 11;
    private static final double GOLDEN = 2.399963;

    private static final float[] WHITE = {1F, 1F, 1F, 1F};

    private KSwarm() {}

    /** A fire tornado: {@code top} the radius at its rim, {@code h} its height, {@code t} ticks (with the part tick), {@code cam} the camera relative to its foot. */
    static void fire(MultiBufferSource buf, PoseStack pose, Vec3 cam, float t, float top, float h) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(FIRE));
        PoseStack.Pose p = pose.last();
        float spin = t * 0.47F;
        for (int i = 0; i < FLAMES; i++) {
            double ph = (i * 0.6180339887) % 1.0;
            float u = (float) ((ph + t / 40.0) % 1.0);
            if (u < 0.04F || u > 0.95F) continue;
            double grow = Math.min(1, u / 0.12);
            double j1 = (i * 0.5698403) % 1.0, j2 = (i * 0.3247179) % 1.0, j3 = (i * 0.8191725) % 1.0;      // each flame is its own: size, radius, lean
            double r = top * (0.11 + 0.89 * Math.pow(u, 0.8)) * (0.78 + 0.44 * j1);
            double a = ((i * 0.7548776662) % 1.0) * Math.PI * 2 + u * 6.5 + spin;       // not a multiple of the height's 0.618: that put every flame of a height on one line
            double x = Math.cos(a) * r, z = Math.sin(a) * r, y = u * h + (j2 - 0.5) * 1.2;
            double size = 0.65 + 0.9 * j3 * j3;
            double w = top * (5 + 6 * u) / 65.0 * grow * size, hh = top * (8 + 8 * u) / 65.0 * grow * size;
            // upright, facing the camera about Y, the tip leaning along the spin
            double dx = cam.x - x, dz = cam.z - z, len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1e-6) continue;
            double rx = -dz / len * w * 0.5, rz = dx / len * w * 0.5;
            double lean = (0.25 + 0.5 * j1) * hh, lx = -Math.sin(a) * lean, lz = Math.cos(a) * lean;
            int row = ((int) (t / 2) + i) % 4, col = u < 0.5F ? 0 : u < 0.8F ? 1 : 2;
            float u0 = col / 3F, u1 = (col + 1) / 3F, v0 = row / 4F, v1 = (row + 1) / 4F;
            KDraw.quad(vc, p, new Vec3(x - rx + lx, y + hh, z - rz + lz), new Vec3(x - rx, y, z - rz), new Vec3(x + rx, y, z + rz), new Vec3(x + rx + lx, y + hh, z + rz + lz), u0, v0, u1, v1, WHITE);
        }
    }

    /**
     * Undertow's water: upright droplet sprites (tools/vfx_art/water_swarm.py, same sheet layout as the fire). Before {@link #GRIND} ticks a whirlpool: a funnel wide at the
     * top, narrow at the floor, every drop spiralling down it. After, a geyser: a narrow column the drops climb, spreading and falling at its crown.
     */
    static void water(MultiBufferSource buf, PoseStack pose, Vec3 cam, float t, float top, float h) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(WATER));
        PoseStack.Pose p = pose.last();
        boolean geyser = t >= GRIND;
        float rise = geyser ? Math.min(1F, (t - GRIND) / 8F) : 0F;
        for (int i = 0; i < DROPS; i++) {
            double ph = (i * 0.6180339887) % 1.0;
            double j1 = (i * 0.5698403) % 1.0, j2 = (i * 0.3247179) % 1.0, j3 = (i * 0.8191725) % 1.0;
            double a0 = ((i * 0.7548776662) % 1.0) * Math.PI * 2;
            double x, y, z, u;
            if (!geyser) {
                u = (ph + t / 30.0) % 1.0;                                           // 0 at the rim of the pool, 1 at its drain
                double r = top * (1.0 - 0.8 * u) * (0.85 + 0.3 * j1);
                double a = a0 - u * 7 + t * 0.55;
                x = Math.cos(a) * r; z = Math.sin(a) * r; y = (1.0 - u) * h * 0.22 * (0.8 + 0.4 * j2) - 0.1;
            } else {
                u = (ph + t / 16.0) % 1.0;                                           // 0 at the foot, 1 at the crown
                double hh = h * Math.min(1.0, u * 1.4 * (0.4 + 0.6 * rise) + 0.0) * (0.6 + 0.4 * rise);
                double r = top * (0.28 + 0.2 * j1) * (u < 0.8 ? 1 : 1 + (u - 0.8) * 5 * j2) * (0.5 + 0.5 * rise);
                double a = a0 + t * 0.9;
                x = Math.cos(a) * r; z = Math.sin(a) * r; y = hh * (0.5 + 0.5 * j2);
            }
            double size = 0.7 + 0.8 * j3 * j3;
            double w = top * 0.11 * size, hh2 = top * 0.2 * size;
            double dx = cam.x - x, dz = cam.z - z, len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1e-6) continue;
            double rx = -dz / len * w * 0.5, rz = dx / len * w * 0.5;
            int row = ((int) (t / 2) + i) % 4, col = u < 0.3 ? 0 : u < 0.7 ? 1 : 2;
            float u0 = col / 3F, u1 = (col + 1) / 3F, v0 = row / 4F, v1 = (row + 1) / 4F;
            KDraw.quad(vc, p, new Vec3(x - rx, y + hh2, z - rz), new Vec3(x - rx, y, z - rz), new Vec3(x + rx, y, z + rz), new Vec3(x + rx, y + hh2, z + rz), u0, v0, u1, v1, WHITE);
        }
    }
}
