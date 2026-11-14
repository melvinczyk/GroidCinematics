/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.Wounded;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

final class WoundMarks<T extends LivingEntity>
extends RenderLayer<T, BeastModel<T>> {
    private final String name;
    private static final Map<Integer, Marks> ALL = new HashMap<Integer, Marks>();
    private static long lastSweep;

    WoundMarks(RenderLayerParent<T, BeastModel<T>> parent, String name) {
        super(parent);
        this.name = name;
    }

    public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible()) {
            return;
        }
        CompoundTag t = ((Wounded)e).wounds();
        int n = t.getInt("n");
        Marks m = ALL.get(e.getId());
        if (n == 0 && m == null) {
            return;
        }
        long now = System.currentTimeMillis();
        WoundMarks.sweep(now);
        if (m == null || n < m.painted) {
            if (m != null) {
                WoundMarks.free(e.getId(), m);
            }
            m = new Marks();
            int[] size = BeastModel.skin(this.name);
            m.tex = new DynamicTexture(size[0], size[1], true);
            m.loc = new ResourceLocation("bestiary", "wounds/" + e.getId() + "_" + now);
            Minecraft.getInstance().getTextureManager().register(m.loc, (AbstractTexture)m.tex);
            ListTag l = t.getList("w", 10);
            m.painted = n - l.size();
            ALL.put(e.getId(), m);
        }
        m.seen = now;
        if (n > m.painted) {
            ListTag l = t.getList("w", 10);
            NativeImage img = m.tex.getPixels();
            if (img != null) {
                for (int i = Math.max(0, l.size() - (n - m.painted)); i < l.size(); ++i) {
                    this.paint(img, l.getCompound(i), ((Wounded)e).woundStyle());
                }
                m.tex.upload();
            }
            m.painted = n;
        }
        Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)m.loc)), light, LivingEntityRenderer.getOverlayCoords(e, (float)0.0f), -1);
        if (((Wounded)e).woundStyle() == 2) {
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)m.loc)), 0xF00000, OverlayTexture.NO_OVERLAY, -1);
        }
    }

    private static void sweep(long now) {
        if (now - lastSweep < 10000L) {
            return;
        }
        lastSweep = now;
        ALL.entrySet().removeIf(en -> {
            if (now - ((Marks)en.getValue()).seen < 60000L) {
                return false;
            }
            WoundMarks.release((Marks)en.getValue());
            return true;
        });
    }

    private static void free(int id, Marks m) {
        ALL.remove(id);
        WoundMarks.release(m);
    }

    private static void release(Marks m) {
        Minecraft.getInstance().getTextureManager().release(m.loc);
    }

    private void paint(NativeImage img, CompoundTag w, int style) {
        BeastModel model = (BeastModel)this.getParentModel();
        double r = Math.toRadians(180.0f - w.getFloat("yaw"));
        double c = Math.cos(r);
        double s = Math.sin(r);
        double wx = w.getFloat("x");
        double wy = w.getFloat("y");
        double wz = w.getFloat("z");
        double x = c * wx - s * wz;
        double z = s * wx + c * wz;
        Vector4f at = new Vector4f((float)(-x), (float)(-(wy - 1.501)), (float)z, 1.0f);
        BeastModel.Box best = null;
        float[] bestQ = null;
        double bestScore = Double.MAX_VALUE;
        for (BeastModel.Box b : BeastModel.boxes(this.name)) {
            ModelPart bone = model.bone(b.bone());
            if (bone == null || !bone.hasChild(b.child())) continue;
            PoseStack ps = new PoseStack();
            model.root().translateAndRotate(ps);
            for (ModelPart p : (java.util.List<ModelPart>) model.chain(b.bone())) {
                p.translateAndRotate(ps);
            }
            bone.getChild(b.child()).translateAndRotate(ps);
            Vector4f q = new Vector4f((Vector4fc)at).mul((Matrix4fc)new Matrix4f((Matrix4fc)ps.last().pose()).invert());
            float px = q.x * 16.0f;
            float py = q.y * 16.0f;
            float pz = q.z * 16.0f;
            float x0 = b.ox();
            float y0 = b.oy();
            float z0 = b.oz();
            float x1 = x0 + (float)b.sx();
            float y1 = y0 + (float)b.sy();
            float z1 = z0 + (float)b.sz();
            double ox = Math.max(0.0f, Math.max(x0 - px, px - x1));
            double oy = Math.max(0.0f, Math.max(y0 - py, py - y1));
            double oz = Math.max(0.0f, Math.max(z0 - pz, pz - z1));
            double out = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double in = Math.min(Math.min(Math.min(px - x0, x1 - px), Math.min(py - y0, y1 - py)), Math.min(pz - z0, z1 - pz));
            double d = out > 0.0 ? out : -in * 0.001;
            double score = d;
            if (!(score < bestScore) || b.sx() * b.sy() * b.sz() <= 1) continue;
            bestScore = score;
            best = b;
            bestQ = new float[]{px, py, pz};
        }
        if (best == null || bestScore > 12.0) {
            return;
        }
        float ax = WoundMarks.clamp((float)(bestQ[0] - best.ox()), 0.0f, best.sx());
        float ay = WoundMarks.clamp((float)(bestQ[1] - best.oy()), 0.0f, best.sy());
        float az = WoundMarks.clamp((float)(bestQ[2] - best.oz()), 0.0f, best.sz());
        int dx = best.sx();
        int dy = best.sy();
        int dz = best.sz();
        int u = best.u();
        int v = best.v();
        float[][] faces = new float[][]{{u + dz, v + dz, dx, dy, ax, ay, az}, {u + dz + dx + dz, v + dz, dx, dy, (float)dx - ax, ay, (float)dz - az}, {u, v + dz, dz, dy, az, ay, ax}, {u + dz + dx, v + dz, dz, dy, (float)dz - az, ay, (float)dx - ax}, {u + dz, v, dx, dz, ax, az, ay}, {u + dz + dx, v, dx, dz, ax, az, (float)dy - ay}};
        int f = 0;
        float near = Float.MAX_VALUE;
        for (int i = 0; i < faces.length; ++i) {
            if (!(faces[i][6] < near)) continue;
            near = faces[i][6];
            f = i;
        }
        float[] F = faces[f];
        Random rnd = new Random(w.getInt("seed"));
        float size = w.getFloat("s");
        WoundMarks.splat(img, (int)F[0], (int)F[1], (int)F[2], (int)F[3], F[0] + F[4], F[1] + F[5], size, style, rnd);
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static void splat(NativeImage img, int fx, int fy, int fw, int fh, float cx, float cy, float size, int style, Random rnd) {
        int rim;
        int core;
        int hi = switch (style) {
            case 1 -> {
                core = -15848918;
                rim = -14001584;
                yield -11892102;
            }
            case 2 -> {
                core = -20416;
                rim = -14016996;
                yield -6000;
            }
            case 3 -> {
                core = -984321;
                rim = -9791296;
                yield -1;
            }
            default -> {
                core = -11923958;
                rim = -8771042;
                yield -6272454;
            }
        };
        double a = rnd.nextDouble() * Math.PI;
        int len = Math.round(3.0f + size * 3.0f + (float)rnd.nextInt(3));
        ArrayList<int[]> line = new ArrayList<int[]>();
        for (int k = -len / 2; k <= len / 2; ++k) {
            line.add(new int[]{Math.round(cx + (float)Math.cos(a) * (float)k), Math.round(cy + (float)Math.sin(a) * (float)k)});
        }
        if (style == 3) {
            for (int b = 0; b < 2; ++b) {
                int[] from = (int[])line.get(rnd.nextInt(line.size()));
                double ab = a + (double)(rnd.nextBoolean() ? 1 : -1) * (0.6 + rnd.nextDouble() * 0.6);
                int k = 1;
                while ((float)k <= 1.0f + size) {
                    line.add(new int[]{Math.round((float)from[0] + (float)Math.cos(ab) * (float)k), Math.round((float)from[1] + (float)Math.sin(ab) * (float)k)});
                    ++k;
                }
            }
        }
        for (int[] p : line) {
            for (int ox = -1; ox <= 1; ++ox) {
                for (int oy = -1; oy <= 1; ++oy) {
                    WoundMarks.put(img, fx, fy, fw, fh, p[0] + ox, p[1] + oy, rim, false);
                }
            }
        }
        for (int i = 0; i < line.size(); ++i) {
            int[] p;
            p = (int[])line.get(i);
            WoundMarks.put(img, fx, fy, fw, fh, p[0], p[1], i == line.size() / 2 && style != 3 ? hi : core, true);
        }
        if (style == 0 || style == 1) {
            int[] p = (int[])line.get(line.size() / 2);
            for (int k = 1; k <= 1 + rnd.nextInt(3); ++k) {
                WoundMarks.put(img, fx, fy, fw, fh, p[0], p[1] + k, core, true);
            }
        }
    }

    private static void put(NativeImage img, int fx, int fy, int fw, int fh, int x, int y, int argb, boolean over) {
        if (x < fx || y < fy || x >= fx + fw || y >= fy + fh || x >= img.getWidth() || y >= img.getHeight()) {
            return;
        }
        if (!over && img.getPixelRGBA(x, y) >>> 24 != 0) {
            return;
        }
        int abgr = argb & 0xFF00FF00 | (argb & 0xFF) << 16 | argb >> 16 & 0xFF;
        img.setPixelRGBA(x, y, abgr);
    }

    private static final class Marks {
        DynamicTexture tex;
        ResourceLocation loc;
        int painted;
        long seen;

        private Marks() {
        }
    }
}

