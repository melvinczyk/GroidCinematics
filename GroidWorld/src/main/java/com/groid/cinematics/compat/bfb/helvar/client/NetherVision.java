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
 * A soul sand valley, drawn as a vision's own land (Entered: his army's last march). Small (the user, 2026-10-26: the old wide Nether of
 * lava, spires, cliffs and a fortress was too much): soul sand and soul soil underfoot, the great ribs of fossils standing out of it,
 * a few basalt pillars, patches of blue soul fire, low soul-soil walls closing it in, all of it lit cold blue. The game's own block
 * textures, solid and depth-writing. Laid round {@code mid} (the army's middle, on its floor), along the scene's {@code front}.
 */
final class NetherVision {
    private static final ResourceLocation SOUL_SAND = tex("soul_sand"), SOUL_SOIL = tex("soul_soil"), BONE = tex("bone_block_side"),
            BONE_TOP = tex("bone_block_top"), BASALT = tex("basalt_side"), BASALT_TOP = tex("basalt_top");
    /** How far the ground runs out from the middle (blocks, each way). */
    private static final int REACH = 24;

    private NetherVision() {}

    private static ResourceLocation tex(String block) {
        return new ResourceLocation("minecraft", "textures/block/" + block + ".png");
    }

    /** What lies at cell (x, z): 0 soul sand, 1 soul soil. */
    private static int cell(int x, int z) {
        double n = Math.sin(x * 0.23 + Math.cos(z * 0.17) * 1.7) + Math.cos(z * 0.21 - Math.sin(x * 0.13) * 2.1);
        return n > 0.6 ? 1 : 0;
    }

    /** Draws it. {@code vis} 0..1 fades it with the vision; {@code front}/{@code right} the scene's axes (the march runs along front). */
    static void draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 mid, Vec3 front, Vec3 right, float time, float vis) {
        // the cells snap to the block grid, so the land does not slide as the army (and the middle) moves
        int cx = Mth.floor(mid.x), cz = Mth.floor(mid.z);
        double y = mid.y + 0.002;
        int shade = shade(vis, 0.95F);
        VertexConsumer sand = buffers.getBuffer(CineRenderTypes.solid(SOUL_SAND)), soil = buffers.getBuffer(CineRenderTypes.solid(SOUL_SOIL));
        for (int dx = -REACH; dx <= REACH; dx++) {
            for (int dz = -REACH; dz <= REACH; dz++) {
                if (dx * dx + dz * dz > REACH * REACH) continue;
                int x = cx + dx, z = cz + dz;
                float far = 1 - 0.45F * Mth.clamp((float) Math.sqrt(dx * dx + dz * dz) / REACH, 0, 1);
                Vec3 a = new Vec3(x, y, z), b = new Vec3(x + 1, y, z), c = new Vec3(x + 1, y, z + 1), d = new Vec3(x, y, z + 1);
                Draw.quadUv(cell(x, z) == 1 ? soil : sand, pose, cam, a, b, c, d, scale(shade, far), 0, 0, 1, 1);
            }
        }
        buffers.endBatch();
        RandomSource r = RandomSource.create(1337);
        // two great fossils half buried beside the march, as in the real valley: a spine along the ground, ribs arching over it
        for (int f = 0; f < 2; f++) {
            double side = f == 0 ? 11 : -12;
            Vec3 spine = new Vec3(cx, y, cz).add(right.scale(side)).add(front.scale(f == 0 ? -6 : 7));
            for (int k = -6; k <= 6; k++) {
                Vec3 sp = spine.add(front.scale(k));
                bone(buffers, pose, cam, sp.add(0, 0, 0), vis);
                if (k % 2 != 0 || Math.abs(k) > 5) continue;
                // a rib: half a ring of bone blocks either side, up over the spine and down into the sand
                double rr = 4.2 - Math.abs(k) * 0.35;
                for (int a2 = 0; a2 <= 12; a2++) {
                    double an = Math.PI * a2 / 12;
                    bone(buffers, pose, cam, sp.add(right.scale(Math.cos(an) * rr)).add(0, Math.sin(an) * rr * 1.1, 0), vis);
                }
            }
        }
        // a few basalt pillars, and low soul-soil walls round it all
        for (int i = 0; i < 8; i++) {
            double an = r.nextDouble() * Math.PI * 2, dist = 11 + r.nextDouble() * 9;
            Vec3 p = new Vec3(cx + Math.cos(an) * dist, y, cz + Math.sin(an) * dist);
            double lane = p.subtract(mid).dot(right);
            if (Math.abs(lane) < 6) continue;
            box(buffers, pose, cam, new Vec3(Mth.floor(p.x), y, Mth.floor(p.z)), 1 + r.nextInt(2), 3 + r.nextInt(7), 1 + r.nextInt(2), BASALT, BASALT_TOP, shade(vis, 0.8F));
        }
        for (int i = 0; i < 24; i++) {
            double an = i * Math.PI * 2 / 24, dist = REACH - 2 + r.nextDouble() * 2;
            Vec3 p = new Vec3(Mth.floor(cx + Math.cos(an) * dist), y, Mth.floor(cz + Math.sin(an) * dist));
            box(buffers, pose, cam, p.add(-3, 0, -3), 7, 6 + r.nextInt(10), 7, SOUL_SOIL, SOUL_SOIL, shade(vis, 0.65F));
        }
        buffers.endBatch();
        // soul fire burning in patches over the sand: a cold glow on the ground under each
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource f = RandomSource.create(4242);
        for (int i = 0; i < 14; i++) {
            double an = f.nextDouble() * Math.PI * 2, dist = 5 + f.nextDouble() * 16;
            Vec3 p = new Vec3(cx + Math.cos(an) * dist, y + 0.05, cz + Math.sin(an) * dist);
            if (Math.abs(p.subtract(mid).dot(right)) < 6) continue;
            float flick = 0.75F + 0.25F * Mth.sin(time * 0.3F + i * 1.7F);
            Draw.ring(g, pose, cam, p, 0.1, 2.6, 12, Draw.argb(0.4F * vis * flick, 0.35F, 0.85F, 1F), Draw.argb(0, 0.1F, 0.4F, 0.6F));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Where the soul fires burn (the same patches as {@link #draw}), for their flames. */
    static Vec3 fire(Vec3 mid, Vec3 right, int i) {
        RandomSource f = RandomSource.create(4242);
        Vec3 p = mid;
        for (int k = 0; k <= i % 14; k++) {
            double an = f.nextDouble() * Math.PI * 2, dist = 5 + f.nextDouble() * 16;
            p = new Vec3(Mth.floor(mid.x) + Math.cos(an) * dist, mid.y + 0.1, Mth.floor(mid.z) + Math.sin(an) * dist);
        }
        return Math.abs(p.subtract(mid).dot(right)) < 6 ? null : p;
    }

    /** One bone block at {@code p}, snapped to the grid. */
    private static void bone(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Vec3 p, float vis) {
        box(buffers, pose, cam, new Vec3(Mth.floor(p.x), Math.floor(p.y - 0.002) + 0.002, Mth.floor(p.z)), 1, 1, 1, BONE, BONE_TOP, shade(vis, 0.85F));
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

    /** The land's colour: a cold blue-lit grey, at {@code k} of full, faded in with the vision. */
    private static int shade(float vis, float k) {
        float v = Mth.clamp(vis, 0, 1) * k;
        return Draw.argb(1F, v * 0.8F, v * 0.92F, Math.min(1F, v * 1.0F));
    }

    private static int scale(int argb, float k) {
        int r = Math.min(255, (int) (((argb >> 16) & 255) * k)), g = Math.min(255, (int) (((argb >> 8) & 255) * k)), b = Math.min(255, (int) ((argb & 255) * k));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
