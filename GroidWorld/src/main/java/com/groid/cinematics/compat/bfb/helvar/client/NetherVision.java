package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * The Nether, drawn as a vision's own land (Entered: his army's last march): the game's own block textures laid as solid, depth-writing
 * ground and rock, so it reads as the Nether and not a red void. Netherrack plain with soul sand, crimson nylium and magma in it, pools
 * of lava, basalt spires, a ring of netherrack cliffs with lava falling down them, and a nether-brick fortress bridge far off.
 * Laid round {@code mid} (the army's middle, on its floor), along the scene's {@code front}.
 */
final class NetherVision {
    private static final ResourceLocation NETHERRACK = tex("netherrack"), SOUL_SAND = tex("soul_sand"), NYLIUM = tex("crimson_nylium"),
            MAGMA = tex("magma"), LAVA = tex("lava_still"), LAVA_FLOW = tex("lava_flow"), BASALT = tex("basalt_side"), BASALT_TOP = tex("basalt_top"),
            BRICKS = tex("nether_bricks"), GLOWSTONE = tex("glowstone"), BLACKSTONE = tex("blackstone");
    /** How far the ground runs out from the middle (blocks, each way). */
    private static final int REACH = 44;

    private NetherVision() {}

    private static ResourceLocation tex(String block) {
        return new ResourceLocation("minecraft", "textures/block/" + block + ".png");
    }

    /** What lies at cell (x, z): 0 netherrack, 1 soul sand, 2 nylium, 3 magma, 4 lava. The march's lane stays plain rock. */
    private static int cell(int x, int z, double lane) {
        double n = Math.sin(x * 0.21 + Math.cos(z * 0.13) * 1.7) + Math.cos(z * 0.19 - Math.sin(x * 0.11) * 2.1) + 0.5 * Math.sin((x + z) * 0.37);
        double m = Math.sin(x * 0.07 + 1.3) * Math.cos(z * 0.09 - 0.4);
        // their road: soul sand, and no fire near it (the user, 2026-10-26: "make them go over soul sand and not walk on lava")
        if (Math.abs(lane) < 8.5) return 1;
        if (Math.abs(lane) < 14) return m < -0.5 ? 2 : n > 1.2 ? 1 : 0;
        if (n < -1.55) return 4;
        if (n < -1.25) return 3;
        if (m > 0.45) return 1;
        if (m < -0.5) return 2;
        return 0;
    }

    /** Frame {@code f} of an animated 16-wide strip texture of {@code frames} frames: its v range. */
    private static float[] frame(float time, int frames, float speed) {
        int f = (int) (time * speed) % frames;
        return new float[]{f / (float) frames, (f + 1) / (float) frames};
    }

    /**
     * Draws it. {@code vis} 0..1 fades it with the vision; {@code front}/{@code right} the scene's axes (the march runs along front).
     */
    static void draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 mid, Vec3 front, Vec3 right, float time, float vis) {
        // the cells snap to the block grid, so the land does not slide as the army (and the middle) moves
        int cx = Mth.floor(mid.x), cz = Mth.floor(mid.z);
        double y = mid.y + 0.002;
        int shade = shade(vis, 0.5F);
        VertexConsumer rock = buffers.getBuffer(CineRenderTypes.solid(NETHERRACK)), sand = buffers.getBuffer(CineRenderTypes.solid(SOUL_SAND)),
                nyl = buffers.getBuffer(CineRenderTypes.solid(NYLIUM)), mag = buffers.getBuffer(CineRenderTypes.solid(MAGMA)),
                lava = buffers.getBuffer(CineRenderTypes.solid(LAVA));
        float[] mf = frame(time, 3, 0.12F), lf = frame(time, 20, 0.25F);
        for (int dx = -REACH; dx <= REACH; dx++) {
            for (int dz = -REACH; dz <= REACH; dz++) {
                if (dx * dx + dz * dz > REACH * REACH) continue;
                int x = cx + dx, z = cz + dz;
                double lane = (x + 0.5 - mid.x) * right.x + (z + 0.5 - mid.z) * right.z;
                int kind = cell(x, z, lane);
                double h = kind == 4 ? y - 0.12 : y;
                // the land darkens away from the middle, into the haze
                float far = 1 - 0.55F * Mth.clamp((float) Math.sqrt(dx * dx + dz * dz) / REACH, 0, 1);
                int col = kind >= 3 ? shade(vis, 1F) : scale(shade, far);
                Vec3 a = new Vec3(x, h, z), b = new Vec3(x + 1, h, z), c = new Vec3(x + 1, h, z + 1), d = new Vec3(x, h, z + 1);
                switch (kind) {
                    case 1 -> Draw.quadUv(sand, pose, cam, a, b, c, d, col, 0, 0, 1, 1);
                    case 2 -> Draw.quadUv(nyl, pose, cam, a, b, c, d, col, 0, 0, 1, 1);
                    case 3 -> Draw.quadUv(mag, pose, cam, a, b, c, d, col, 0, mf[0], 1, mf[1]);
                    case 4 -> Draw.quadUv(lava, pose, cam, a, b, c, d, col, 0, lf[0], 1, lf[1]);
                    default -> Draw.quadUv(rock, pose, cam, a, b, c, d, col, 0, 0, 1, 1);
                }
            }
        }
        buffers.endBatch();
        RandomSource r = RandomSource.create(1337);
        // basalt spires and blackstone stacks out across the plain (never in the march's lane)
        for (int i = 0; i < 26; i++) {
            double an = r.nextDouble() * Math.PI * 2, dist = 14 + r.nextDouble() * 26;
            Vec3 p = new Vec3(cx + Math.cos(an) * dist, y, cz + Math.sin(an) * dist);
            double lane = p.subtract(mid).dot(right);
            if (Math.abs(lane) < 10) p = p.add(right.scale(Math.signum(lane == 0 ? 1 : lane) * 12));
            p = new Vec3(Mth.floor(p.x), y, Mth.floor(p.z));
            int w = 1 + r.nextInt(3), hgt = 4 + r.nextInt(14);
            boolean basalt = r.nextFloat() < 0.65F;
            box(buffers, pose, cam, p, w, hgt, w, basalt ? BASALT : BLACKSTONE, basalt ? BASALT_TOP : BLACKSTONE, shade(vis, 0.7F));
            // a cap of glowstone on a few
            if (r.nextFloat() < 0.3F) box(buffers, pose, cam, p.add(0, hgt, 0), w, 1, w, GLOWSTONE, GLOWSTONE, shade(vis, 1F));
        }
        // the cliffs round it all, lava pouring down them
        for (int i = 0; i < 36; i++) {
            double an = i * Math.PI * 2 / 36 + r.nextDouble() * 0.05, dist = REACH - 2 + r.nextDouble() * 4;
            Vec3 p = new Vec3(Mth.floor(cx + Math.cos(an) * dist), y, Mth.floor(cz + Math.sin(an) * dist));
            int hgt = 18 + r.nextInt(26);
            box(buffers, pose, cam, p.add(-4, 0, -4), 9, hgt, 9, NETHERRACK, NETHERRACK, shade(vis, 0.5F));
            if (i % 5 == 2) {
                // a fall of lava down the inner face, its flow scrolling down
                Vec3 in = new Vec3(cx - p.x, 0, cz - p.z).normalize();
                Vec3 face = p.add(in.scale(4.6)), side = new Vec3(-in.z, 0, in.x).scale(1.5);
                float scroll = -time * 0.05F;
                Draw.quadUv(buffers.getBuffer(CineRenderTypes.solid(LAVA_FLOW)), pose, cam, face.add(side).add(0, hgt, 0), face.subtract(side).add(0, hgt, 0),
                        face.subtract(side), face.add(side), shade(vis, 1F), 0, scroll, 1, scroll + hgt / 3F);
            }
        }
        buffers.endBatch();
        // a fortress bridge across the far end of the march, on its piers
        Vec3 bridge = new Vec3(cx, y, cz).add(front.scale(-34));
        for (int i = -20; i <= 20; i++) {
            Vec3 p = bridge.add(right.scale(i));
            p = new Vec3(Mth.floor(p.x), y + 9, Mth.floor(p.z));
            box(buffers, pose, cam, p, 1, 1, 1, BRICKS, BRICKS, shade(vis, 0.55F));
            if (i % 6 == 0) box(buffers, pose, cam, new Vec3(p.x, y, p.z), 1, 9, 1, BRICKS, BRICKS, shade(vis, 0.5F));
            if (i % 2 == 0) box(buffers, pose, cam, p.add(0, 1, 0), 1, 1, 1, BRICKS, BRICKS, shade(vis, 0.55F));
        }
        buffers.endBatch();
        // the lava's light: a hot glow over each pool, and the heat-haze red low over everything
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int dx = -REACH; dx <= REACH; dx += 3) {
            for (int dz = -REACH; dz <= REACH; dz += 3) {
                int x = cx + dx, z = cz + dz;
                double lane = (x + 0.5 - mid.x) * right.x + (z + 0.5 - mid.z) * right.z;
                if (cell(x, z, lane) != 4) continue;
                float flick = 0.75F + 0.25F * Mth.sin(time * 0.15F + x * 0.7F + z);
                Draw.ring(g, pose, cam, new Vec3(x + 0.5, y + 0.05, z + 0.5), 0.1, 3.5, 12, Draw.argb(0.35F * vis * flick, 1F, 0.45F, 0.1F), Draw.argb(0, 0.6F, 0.1F, 0));
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A solid block-textured box, {@code w} x {@code h} x {@code d} from its corner {@code p}, each face tiled a block a repeat. */
    private static void box(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Vec3 p, int w, int h, int d, ResourceLocation sideTex, ResourceLocation topTex, int col) {
        VertexConsumer s = buffers.getBuffer(CineRenderTypes.solid(sideTex));
        Vec3 a = p, b = p.add(w, 0, 0), c = p.add(w, 0, d), e = p.add(0, 0, d), up = new Vec3(0, h, 0);
        int dark = scale(col, 0.75F);
        Draw.quadUv(s, pose, cam, a.add(up), b.add(up), b, a, col, 0, 0, w, h);
        Draw.quadUv(s, pose, cam, b.add(up), c.add(up), c, b, dark, 0, 0, d, h);
        Draw.quadUv(s, pose, cam, c.add(up), e.add(up), e, c, col, 0, 0, w, h);
        Draw.quadUv(s, pose, cam, e.add(up), a.add(up), a, e, dark, 0, 0, d, h);
        VertexConsumer t = buffers.getBuffer(CineRenderTypes.solid(topTex));
        Draw.quadUv(t, pose, cam, a.add(up), b.add(up), c.add(up), e.add(up), scale(col, 1.1F), 0, 0, w, d);
    }

    /** The land's colour: a warm red-lit grey, at {@code k} of full, faded in with the vision. */
    private static int shade(float vis, float k) {
        float v = Mth.clamp(vis, 0, 1) * k;
        return Draw.argb(1F, Math.min(1F, v * 1.0F), v * 0.82F, v * 0.78F);
    }

    private static int scale(int argb, float k) {
        int r = Math.min(255, (int) (((argb >> 16) & 255) * k)), g = Math.min(255, (int) (((argb >> 8) & 255) * k)), b = Math.min(255, (int) ((argb & 255) * k));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
