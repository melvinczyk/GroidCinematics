package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.compat.hadean.client.HadeanFx.PALE;

/**
 * The clerk's chains: Minecraft's own chain block, link after link, drawn as spectral blue light (additive, so the iron reads as soul-fire)
 * along any path: slung between a staple and a wrist, or wound round a body. Client side only.
 */
final class HadeanChains {
    private HadeanChains() {}

    /** A path of chain: its points, in order. */
    static List<Vec3> sag(Vec3 a, Vec3 b, float taut) {
        double len = a.distanceTo(b);
        int n = Math.max(2, (int) Math.ceil(len / 0.8));
        List<Vec3> pts = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            pts.add(a.lerp(b, k).add(0, -Math.sin(k * Math.PI) * 0.4 * (1 - taut) * Math.min(1, len), 0));
        }
        return pts;
    }

    /**
     * A chain wound {@code turns} times round a body, rising from {@code base} by {@code rise} along {@code up}; an ellipse of radius {@code rf} along
     * {@code front} and {@code rr} along {@code right}. {@code lean}: how far the axis leans along front by the top. Only the first {@code frac} of it.
     */
    static List<Vec3> wind(SceneCtx c, Vec3 base, double rise, double lean, double rf, double rr, double turns, double phase, float frac) {
        int n = (int) Math.ceil(turns * 6);
        int m = Math.max(0, Math.min(n, Math.round(n * frac)));
        List<Vec3> pts = new ArrayList<>(m + 1);
        for (int i = 0; i <= m; i++) {
            double u = i / (double) n, th = phase + Math.PI * 2 * turns * u;
            Vec3 p = base.add(0, rise * u, 0).add(c.front.scale(lean * u + rf * Math.cos(th))).add(c.right.scale(rr * Math.sin(th)));
            pts.add(p);
        }
        return pts;
    }

    /** A ring of chain {@code r} wide round the axis {@code axis} at {@code at}. */
    static List<Vec3> ring(Vec3 at, Vec3 axis, double r, double turns, double phase) {
        Vec3 ax = axis.normalize();
        Vec3 u = Math.abs(ax.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 e1 = ax.cross(u).normalize(), e2 = ax.cross(e1).normalize();
        int n = (int) Math.ceil(turns * 6);
        List<Vec3> pts = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            double th = phase + Math.PI * 2 * turns * i / n;
            pts.add(at.add(e1.scale(Math.cos(th) * r)).add(e2.scale(Math.sin(th) * r)));
        }
        return pts;
    }

    /**
     * Draws a path of chain. {@code thick}: how wide a link is (1 is a block's chain). {@code alpha}: its light. {@code burst}: ticks since the path was
     * broken (links fly off the centre and fall, and fade), or a negative number if whole. {@code center}: where the break throws them from.
     */
    static void draw(PoseStack ps, MultiBufferSource buffers, Vec3 cam, List<Vec3> pts, float thick, float alpha, int rgb, float time, float burst, Vec3 center) {
        if (alpha <= 0.01F || pts.size() < 2) return;
        BlockState state = Blocks.CHAIN.defaultBlockState();
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        var renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        RenderType blocks = CineRenderTypes.additive(TextureAtlas.LOCATION_BLOCKS);
        for (int pass = 0; pass < 2; pass++) {
            // the iron itself, then a fatter, fainter pass round it for the light it gives off
            Tint t = new Tint(pass == 0 ? rgb : HadeanFx.mix(rgb, PALE, 0.4F), pass == 0 ? alpha : alpha * 0.4F);
            float th = pass == 0 ? thick : thick * 1.7F;
            for (int i = 0; i + 1 < pts.size(); i++) {
                Vec3 a = pts.get(i), b = pts.get(i + 1);
                float a2 = 1F;
                if (burst >= 0) {
                    // thrown from the centre, each link its own way
                    float h = hash(i);
                    Vec3 mid = a.add(b).scale(0.5);
                    Vec3 away = mid.subtract(center);
                    away = away.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : away.normalize();
                    Vec3 off = away.scale(burst * (0.07 + 0.06 * h)).add(0, 0.2 * Math.sin(Math.min(burst, 10F) * 0.3) - burst * burst * 0.0042, 0);
                    a = a.add(off);
                    b = b.add(off);
                    a2 = 1F - HadeanFx.ramp(burst, 5F, 20F);
                    if (a2 <= 0.01F) continue;
                }
                // the buffer is asked for fresh each time: asking for another type flushes the last one
                t.out = buffers.getBuffer(blocks);
                t.alpha = (pass == 0 ? alpha : alpha * 0.4F) * a2;
                link(ps, renderer, model, state, t, cam, a, b, th, (i & 1) == 0 ? 0F : 90F);
            }
        }
        // a spark of light at every few links
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.additive(HadeanFx.GLOW));
        for (int i = 0; i < pts.size(); i += 4) {
            float a2 = 1F;
            Vec3 p = pts.get(i);
            if (burst >= 0) {
                a2 = 1F - HadeanFx.ramp(burst, 2F, 10F);
                if (a2 <= 0.01F) continue;
            }
            float tw = 0.65F + 0.35F * Mth.sin(time * 0.7F + i * 1.9F);
            Draw.billboard(glow, ps, cam, p, 0.16F * thick + 0.05F, 0, HadeanFx.col(rgb, alpha * 0.22F * tw * a2));
        }
    }

    private static float hash(int i) {
        float s = Mth.sin(i * 12.9898F) * 43758.547F;
        return s - (float) Math.floor(s);
    }

    /** One link: the chain block stretched from {@code a} to {@code b}. */
    private static void link(PoseStack ps, net.minecraft.client.renderer.block.ModelBlockRenderer renderer, net.minecraft.client.resources.model.BakedModel model,
                             BlockState state, VertexConsumer vc, Vec3 cam, Vec3 a, Vec3 b, float thick, float roll) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 1.0E-3) return;
        ps.pushPose();
        ps.translate(a.x - cam.x, a.y - cam.y, a.z - cam.z);
        ps.mulPose(new Quaternionf().rotationTo(0F, 1F, 0F, (float) (d.x / len), (float) (d.y / len), (float) (d.z / len)));
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(roll));
        ps.scale(thick, (float) len * 1.06F, thick);
        ps.translate(-0.5, -0.03, -0.5);
        try {
            renderer.renderModel(ps.last(), vc, state, model, 1F, 1F, 1F, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        } finally {
            ps.popPose();
        }
    }

    /** Takes only a model's positions, colours and uvs, multiplying the colour by a tint and alpha: the block's iron, as light. */
    private static final class Tint implements VertexConsumer {
        VertexConsumer out;
        private final int r, g, b;
        float alpha;

        Tint(int rgb, float alpha) {
            this.r = rgb >> 16 & 255;
            this.g = rgb >> 8 & 255;
            this.b = rgb & 255;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            out.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int a) {
            out.color(r, g, b, Mth.clamp((int) (alpha * 255F), 0, 255));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            out.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
            out.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {}

        @Override
        public void unsetDefaultColor() {}
    }
}
