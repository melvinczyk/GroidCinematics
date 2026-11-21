package com.groid.cinematics.vfx.client;

import com.groid.cinematics.vfx.VfxDef;
import com.groid.cinematics.vfx.VfxDef.Layer;
import com.groid.cinematics.vfx.VfxGradient;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * GROID: writes a layer's quads (positions relative to the camera, colour, texture). Sprites face the camera, lie flat, stand square to the effect or
 * stretch along their velocity; meshes are built from the layer's curves each frame: rings, beams (jittered into lightning), arcs, columns, spheres.
 */
final class VfxDraw {
    private VfxDraw() {}

    /** The camera relative to the effect's base, and its left and up (for facing quads). Set once a frame. */
    static float camX, camY, camZ, lx, ly, lz, upx, upy, upz;
    static Matrix4f mat;
    static VertexConsumer vc;
    private static final float[] A = new float[3];
    private static final float[] PATH = new float[3 * 97];

    private static void v(float x, float y, float z, int rgb, float a, float u, float w) {
        vc.vertex(mat, x - camX, y - camY, z - camZ).color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (int) (Mth.clamp(a, 0, 1) * 255)).uv(u, w).endVertex();
    }

    private static int lit(int rgb, float k) {
        return k >= 0.999F ? rgb : VfxGradient.mul(rgb, k);
    }

    private static int bright(int rgb, float b) {
        return b == 1 ? rgb : VfxGradient.mul(rgb, b);
    }

    /** Frames of the layer's texture and which one particle {@code o} shows. */
    private static float[] frameUv(Layer l, int frames, VfxEmitter e, int o, float tn, float age) {
        int n = Math.max(1, frames), f;
        if (n == 1) f = 0;
        else if (l.anim == 1) f = (int) (e.p[o + VfxEmitter.FRAME] * n);
        else if (l.anim == 2) f = (int) (age * l.fps / 20F) % n;
        else f = (int) (tn * n);
        f = Math.min(n - 1, Math.max(0, f));
        A[0] = f / (float) n;
        A[1] = (f + 1) / (float) n;
        return A;
    }

    // ---- sprites ----------------------------------------------------------------------------------------------------------------------

    static void sprites(VfxInstance in, VfxEmitter e, int frames, float pt) {
        Layer l = e.layer;
        int[] col = in.colors[e.index];
        float s = in.scale, lightK = l.blend == VfxDef.Blend.ALPHA ? in.light : 1F;
        float ox = 0, oy = 0, oz = 0;
        if (l.local) {
            ox = in.pcx + (in.cx - in.pcx) * pt;
            oy = in.pcy + (in.cy - in.pcy) * pt;
            oz = in.pcz + (in.cz - in.pcz) * pt;
        }
        float[] p = e.p;
        for (int i = 0; i < e.count; i++) {
            int o = i * VfxEmitter.STRIDE;
            float age = p[o + VfxEmitter.AGE] + pt, tn = Math.min(1F, age / p[o + VfxEmitter.LIFE]);
            float rnd = p[o + VfxEmitter.RND];
            float a = l.alpha.at(tn, rnd);
            if (a <= 0.004F) continue;
            float x = ox + p[o + VfxEmitter.PX] + (p[o + VfxEmitter.X] - p[o + VfxEmitter.PX]) * pt;
            float y = oy + p[o + VfxEmitter.PY] + (p[o + VfxEmitter.Y] - p[o + VfxEmitter.PY]) * pt;
            float z = oz + p[o + VfxEmitter.PZ] + (p[o + VfxEmitter.Z] - p[o + VfxEmitter.PZ]) * pt;
            float size = p[o + VfxEmitter.SIZE] * l.sizeLife.at(tn, rnd) * s;
            if (size <= 0.001F) continue;
            float dx = x - camX, dy = y - camY, dz = z - camZ, dist = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            a *= Mth.clamp((dist - 0.3F) / (size * 1.5F + 0.4F), 0F, 1F);   // never a wall of light over the eyes
            if (a <= 0.004F) continue;
            int rgb = lit(bright(col[Math.min(VfxGradient.N - 1, (int) (tn * (VfxGradient.N - 1) + 0.5F))], l.bright), lightK);
            float[] uv = frameUv(l, frames, e, o, tn, age);
            float u0 = uv[0], u1 = uv[1];
            float h = size * 0.5F;
            if (l.orient == VfxDef.Orient.VEL) {
                float vx = p[o + VfxEmitter.X] - p[o + VfxEmitter.PX], vy = p[o + VfxEmitter.Y] - p[o + VfxEmitter.PY], vz = p[o + VfxEmitter.Z] - p[o + VfxEmitter.PZ];
                float sp = Mth.sqrt(vx * vx + vy * vy + vz * vz);
                if (sp < 1e-4F) {
                    vx = 0;
                    vy = 1;
                    vz = 0;
                    sp = 1;
                    // at rest, a short stub
                }
                float len = h + sp * l.stretch;
                vx /= sp;
                vy /= sp;
                vz /= sp;
                // the side: across the streak, square to the eye
                float sx = vy * dz - vz * dy, sy = vz * dx - vx * dz, sz = vx * dy - vy * dx, sn = Mth.sqrt(sx * sx + sy * sy + sz * sz);
                if (sn < 1e-5F) continue;
                sx = sx / sn * h;
                sy = sy / sn * h;
                sz = sz / sn * h;
                float hx = x + vx * h * 0.5F, hy = y + vy * h * 0.5F, hz = z + vz * h * 0.5F, tx = x - vx * len, ty = y - vy * len, tz = z - vz * len;
                v(tx - sx, ty - sy, tz - sz, rgb, a, u0, 1);
                v(tx + sx, ty + sy, tz + sz, rgb, a, u0, 0);
                v(hx + sx, hy + sy, hz + sz, rgb, a, u1, 0);
                v(hx - sx, hy - sy, hz - sz, rgb, a, u1, 1);
            } else {
                float rot = (p[o + VfxEmitter.PROT] + (p[o + VfxEmitter.ROT] - p[o + VfxEmitter.PROT]) * pt) * Mth.DEG_TO_RAD;
                float c = Mth.cos(rot) * h, sn = Mth.sin(rot) * h;
                float ax, ay, az, bx, by, bz;
                switch (l.orient) {
                    case FLAT -> {
                        ax = c;
                        ay = 0;
                        az = sn;
                        bx = -sn;
                        by = 0;
                        bz = c;
                    }
                    case DIR -> {
                        ax = in.rx * c + in.ux * sn;
                        ay = in.ry * c + in.uy * sn;
                        az = in.rz * c + in.uz * sn;
                        bx = -in.rx * sn + in.ux * c;
                        by = -in.ry * sn + in.uy * c;
                        bz = -in.rz * sn + in.uz * c;
                    }
                    default -> {
                        ax = lx * c + upx * sn;
                        ay = ly * c + upy * sn;
                        az = lz * c + upz * sn;
                        bx = -lx * sn + upx * c;
                        by = -ly * sn + upy * c;
                        bz = -lz * sn + upz * c;
                    }
                }
                v(x - ax - bx, y - ay - by, z - az - bz, rgb, a, u1, 1);
                v(x - ax + bx, y - ay + by, z - az + bz, rgb, a, u1, 0);
                v(x + ax + bx, y + ay + by, z + az + bz, rgb, a, u0, 0);
                v(x + ax - bx, y + ay - by, z + az - bz, rgb, a, u0, 1);
            }
        }
    }

    /** Each particle's trail: a ribbon through its last positions, thinning and fading toward the tail. */
    static void trails(VfxInstance in, VfxEmitter e, float pt) {
        Layer l = e.layer;
        int n = l.trail;
        int[] col = in.colors[e.index];
        float s = in.scale, lightK = l.blend == VfxDef.Blend.ALPHA ? in.light : 1F;
        float[] p = e.p, tr = e.trail;
        float ox = 0, oy = 0, oz = 0;
        if (l.local) {
            ox = in.cx;
            oy = in.cy;
            oz = in.cz;
        }
        for (int i = 0; i < e.count; i++) {
            int o = i * VfxEmitter.STRIDE;
            float age = p[o + VfxEmitter.AGE] + pt, tn = Math.min(1F, age / p[o + VfxEmitter.LIFE]);
            float a0 = l.alpha.at(tn, p[o + VfxEmitter.RND]);
            if (a0 <= 0.004F) continue;
            int rgb = lit(bright(col[Math.min(VfxGradient.N - 1, (int) (tn * (VfxGradient.N - 1) + 0.5F))], l.bright), lightK);
            float w = p[o + VfxEmitter.SIZE] * l.sizeLife.at(tn, p[o + VfxEmitter.RND]) * s * l.trailWidth * 0.5F;
            int head = (int) p[o + VfxEmitter.HEAD];
            // newest first: the live position, then the ring backwards
            float px = ox + p[o + VfxEmitter.PX] + (p[o + VfxEmitter.X] - p[o + VfxEmitter.PX]) * pt;
            float py = oy + p[o + VfxEmitter.PY] + (p[o + VfxEmitter.Y] - p[o + VfxEmitter.PY]) * pt;
            float pz = oz + p[o + VfxEmitter.PZ] + (p[o + VfxEmitter.Z] - p[o + VfxEmitter.PZ]) * pt;
            for (int k = 1; k < n; k++) {
                int idx = ((head - k) % n + n) % n, tb = (i * n + idx) * 3;
                float qx = ox + tr[tb], qy = oy + tr[tb + 1], qz = oz + tr[tb + 2];
                float f0 = 1F - (k - 1) / (float) (n - 1), f1 = 1F - k / (float) (n - 1);
                ribbon(px, py, pz, qx, qy, qz, w * f0, w * f1, rgb, a0 * f0, a0 * f1, f0, f1);
                px = qx;
                py = qy;
                pz = qz;
            }
        }
    }

    /** A camera-facing strip a to b, widths and alphas at each end, u along it. */
    private static void ribbon(float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int rgb, float aa, float ab, float ua, float ub) {
        float dx = bx - ax, dy = by - ay, dz = bz - az;
        float cx = (ax + bx) * 0.5F - camX, cy = (ay + by) * 0.5F - camY, cz = (az + bz) * 0.5F - camZ;
        float sx = dy * cz - dz * cy, sy = dz * cx - dx * cz, sz = dx * cy - dy * cx, sn = Mth.sqrt(sx * sx + sy * sy + sz * sz);
        if (sn < 1e-6F) return;
        sx /= sn;
        sy /= sn;
        sz /= sn;
        v(ax - sx * wa, ay - sy * wa, az - sz * wa, rgb, aa, ua, 1);
        v(ax + sx * wa, ay + sy * wa, az + sz * wa, rgb, aa, ua, 0);
        v(bx + sx * wb, by + sy * wb, bz + sz * wb, rgb, ab, ub, 0);
        v(bx - sx * wb, by - sy * wb, bz - sz * wb, rgb, ab, ub, 1);
    }

    // ---- meshes -----------------------------------------------------------------------------------------------------------------------

    /** Draws a mesh layer at its own time {@code tl} (0..1 of its duration). */
    static void mesh(VfxInstance in, int index, float tl, float age, float pt) {
        Layer l = in.def.layers[index];
        float a = l.alpha.at(tl) * in.fade(pt);
        if (a <= 0.004F) return;
        int rgb = in.colors[index][Math.min(VfxGradient.N - 1, (int) (tl * (VfxGradient.N - 1) + 0.5F))];
        rgb = lit(bright(rgb, l.bright), l.blend == VfxDef.Blend.ALPHA ? in.light : 1F);
        in.anchor(l, pt, A);
        float cx = A[0], cy = A[1], cz = A[2];
        switch (l.type) {
            case RING -> ring(in, l, cx, cy, cz, tl, age, rgb, a);
            case COLUMN -> column(in, l, cx, cy, cz, tl, age, rgb, a);
            case SPHERE -> sphere(in, l, cx, cy, cz, tl, age, rgb, a);
            case BEAM -> beam(in, l, cx, cy, cz, tl, age, rgb, a, pt);
            case ARC -> arc(in, l, cx, cy, cz, tl, rgb, a);
            default -> {}
        }
    }

    /** The plane a ring or an arc lies in: (ax, ay, az) and (bx, by, bz) span it; level unless {@code axisDir}, then tilted by {@code tilt}. */
    private static final float[] P = new float[6];

    private static float[] plane(VfxInstance in, Layer l) {
        float ax, ay, az, bx, by, bz;
        if (l.axisDir) {
            ax = in.rx;
            ay = in.ry;
            az = in.rz;
            bx = in.ux;
            by = in.uy;
            bz = in.uz;
        } else {
            ax = in.rx;
            ay = 0;
            az = in.rz;
            float n = Mth.sqrt(ax * ax + az * az);
            if (n < 1e-4F) {
                ax = 1;
                az = 0;
                n = 1;
            }
            ax /= n;
            az /= n;
            bx = -az;
            by = 0;
            bz = ax;
        }
        if (l.tilt != 0) {       // tip the second axis about the first
            float t = l.tilt * Mth.DEG_TO_RAD, c = Mth.cos(t), s = Mth.sin(t);
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;   // the plane's normal
            bx = bx * c + nx * s;
            by = by * c + ny * s;
            bz = bz * c + nz * s;
        }
        P[0] = ax;
        P[1] = ay;
        P[2] = az;
        P[3] = bx;
        P[4] = by;
        P[5] = bz;
        return P;
    }

    private static void ring(VfxInstance in, Layer l, float cx, float cy, float cz, float tl, float age, int rgb, float a) {
        float s = in.scale, r = l.radius.at(tl) * s, w = l.width.at(tl) * s, h = l.height.at(tl) * s;
        float[] pl = plane(in, l);
        int n = l.segments;
        float nx = pl[1] * pl[5] - pl[2] * pl[4], ny = pl[2] * pl[3] - pl[0] * pl[5], nz = pl[0] * pl[4] - pl[1] * pl[3];
        float scroll = l.scroll * age;
        for (int i = 0; i < n; i++) {
            float a0 = i / (float) n * Mth.TWO_PI, a1 = (i + 1) / (float) n * Mth.TWO_PI;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float d0x = pl[0] * c0 + pl[3] * s0, d0y = pl[1] * c0 + pl[4] * s0, d0z = pl[2] * c0 + pl[5] * s0;
            float d1x = pl[0] * c1 + pl[3] * s1, d1y = pl[1] * c1 + pl[4] * s1, d1z = pl[2] * c1 + pl[5] * s1;
            float u0 = i / (float) n * l.repeat + scroll, u1 = (i + 1) / (float) n * l.repeat + scroll;
            if (h > 0.001F) {
                // a wall: from the ring up its normal, leaning out by the width
                float rt = r + w;
                v(cx + d0x * r, cy + d0y * r, cz + d0z * r, rgb, a, u0, 1);
                v(cx + d1x * r, cy + d1y * r, cz + d1z * r, rgb, a, u1, 1);
                v(cx + d1x * rt + nx * h, cy + d1y * rt + ny * h, cz + d1z * rt + nz * h, rgb, a, u1, 0);
                v(cx + d0x * rt + nx * h, cy + d0y * rt + ny * h, cz + d0z * rt + nz * h, rgb, a, u0, 0);
            } else {
                float ri = Math.max(0, r - w * 0.5F), ro = r + w * 0.5F;
                v(cx + d0x * ri, cy + d0y * ri, cz + d0z * ri, rgb, a, u0, 0);
                v(cx + d1x * ri, cy + d1y * ri, cz + d1z * ri, rgb, a, u1, 0);
                v(cx + d1x * ro, cy + d1y * ro, cz + d1z * ro, rgb, a, u1, 1);
                v(cx + d0x * ro, cy + d0y * ro, cz + d0z * ro, rgb, a, u0, 1);
            }
        }
    }

    private static void column(VfxInstance in, Layer l, float cx, float cy, float cz, float tl, float age, int rgb, float a) {
        float s = in.scale, r0 = l.radius.at(tl) * s, r1 = (l.radiusTop != null ? l.radiusTop.at(tl) : l.radius.at(tl)) * s, h = l.height.at(tl) * s;
        if (h <= 0.001F) return;
        float ax, ay, az, bx, by, bz, nx, ny, nz;
        if (l.axisDir) {
            nx = in.fx;
            ny = in.fy;
            nz = in.fz;
            ax = in.rx;
            ay = in.ry;
            az = in.rz;
            bx = in.ux;
            by = in.uy;
            bz = in.uz;
        } else {
            nx = 0;
            ny = 1;
            nz = 0;
            ax = 1;
            ay = 0;
            az = 0;
            bx = 0;
            by = 0;
            bz = 1;
        }
        int n = l.segments, rings = l.twist != 0 ? 6 : 1;
        float v0 = -l.scroll * age;
        for (int k = 0; k < rings; k++) {
            float h0 = k / (float) rings, h1 = (k + 1) / (float) rings;
            float ra = r0 + (r1 - r0) * h0, rb = r0 + (r1 - r0) * h1;
            float ta = l.twist * h0 * Mth.DEG_TO_RAD, tb = l.twist * h1 * Mth.DEG_TO_RAD;
            for (int i = 0; i < n; i++) {
                float a0 = i / (float) n * Mth.TWO_PI, a1 = (i + 1) / (float) n * Mth.TWO_PI;
                float u0 = i / (float) n * l.repeat, u1 = (i + 1) / (float) n * l.repeat;
                float p0a = a0 + ta, p1a = a1 + ta, p0b = a0 + tb, p1b = a1 + tb;
                float x0 = Mth.cos(p0a), y0 = Mth.sin(p0a), x1 = Mth.cos(p1a), y1 = Mth.sin(p1a);
                float x2 = Mth.cos(p1b), y2 = Mth.sin(p1b), x3 = Mth.cos(p0b), y3 = Mth.sin(p0b);
                float ya = h0 * h, yb = h1 * h;
                v(cx + (ax * x0 + bx * y0) * ra + nx * ya, cy + (ay * x0 + by * y0) * ra + ny * ya, cz + (az * x0 + bz * y0) * ra + nz * ya, rgb, a, u0, v0 + 1 - h0);
                v(cx + (ax * x1 + bx * y1) * ra + nx * ya, cy + (ay * x1 + by * y1) * ra + ny * ya, cz + (az * x1 + bz * y1) * ra + nz * ya, rgb, a, u1, v0 + 1 - h0);
                v(cx + (ax * x2 + bx * y2) * rb + nx * yb, cy + (ay * x2 + by * y2) * rb + ny * yb, cz + (az * x2 + bz * y2) * rb + nz * yb, rgb, a, u1, v0 + 1 - h1);
                v(cx + (ax * x3 + bx * y3) * rb + nx * yb, cy + (ay * x3 + by * y3) * rb + ny * yb, cz + (az * x3 + bz * y3) * rb + nz * yb, rgb, a, u0, v0 + 1 - h1);
            }
        }
    }

    private static void sphere(VfxInstance in, Layer l, float cx, float cy, float cz, float tl, float age, int rgb, float a) {
        float r = l.radius.at(tl) * in.scale;
        if (r <= 0.001F) return;
        int seg = l.segments, rings = Math.max(4, seg / 2);
        float scroll = l.scroll * age;
        for (int j = 0; j < rings; j++) {
            float t0 = j / (float) rings * Mth.PI, t1 = (j + 1) / (float) rings * Mth.PI;
            float y0 = Mth.cos(t0), y1 = Mth.cos(t1), q0 = Mth.sin(t0), q1 = Mth.sin(t1);
            for (int i = 0; i < seg; i++) {
                float a0 = i / (float) seg * Mth.TWO_PI, a1 = (i + 1) / (float) seg * Mth.TWO_PI;
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                float u0 = i / (float) seg * l.repeat + scroll, u1 = (i + 1) / (float) seg * l.repeat + scroll, w0 = j / (float) rings, w1 = (j + 1) / (float) rings;
                v(cx + c0 * q0 * r, cy + y0 * r, cz + s0 * q0 * r, rgb, a, u0, w0);
                v(cx + c1 * q0 * r, cy + y0 * r, cz + s1 * q0 * r, rgb, a, u1, w0);
                v(cx + c1 * q1 * r, cy + y1 * r, cz + s1 * q1 * r, rgb, a, u1, w1);
                v(cx + c0 * q1 * r, cy + y1 * r, cz + s0 * q1 * r, rgb, a, u0, w1);
            }
        }
    }

    /** A beam: origin to target (or along the direction for its length), grown by {@code grow}; jittered into lightning, with forks. */
    private static void beam(VfxInstance in, Layer l, float sx, float sy, float sz, float tl, float age, int rgb, float a, float pt) {
        float s = in.scale, ex, ey, ez;
        if (in.hasTarget) {
            ex = in.ptx + (in.tx - in.ptx) * pt;
            ey = in.pty + (in.ty - in.pty) * pt;
            ez = in.ptz + (in.tz - in.ptz) * pt;
        } else {
            ex = sx + in.fx * l.beamLen * s;
            ey = sy + in.fy * l.beamLen * s;
            ez = sz + in.fz * l.beamLen * s;
        }
        float g = Mth.clamp(l.grow.at(tl), 0, 1);
        ex = sx + (ex - sx) * g;
        ey = sy + (ey - sy) * g;
        ez = sz + (ez - sz) * g;
        float w = l.width.at(tl) * s * 0.5F;
        if (w <= 0.001F) return;
        int seed = (int) (age / l.rejitter) * 7919 + in.handle * 31;
        bolt(l, sx, sy, sz, ex, ey, ez, w, l.jitter * s, l.segments, seed, rgb, a, age);
        for (int b = 0; b < l.branches; b++) {
            int bs = seed * 13 + b * 101;
            float at = 0.2F + 0.6F * hash(bs), len = 0.25F + 0.3F * hash(bs + 1);
            float bx = sx + (ex - sx) * at, by = sy + (ey - sy) * at, bz = sz + (ez - sz) * at;
            float L = Mth.sqrt((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy) + (ez - sz) * (ez - sz)) * len;
            float dx = (ex - sx), dy = (ey - sy), dz = (ez - sz), dn = Mth.sqrt(dx * dx + dy * dy + dz * dz) + 1e-4F;
            dx = dx / dn + (hash(bs + 2) - 0.5F) * 1.6F;
            dy = dy / dn + (hash(bs + 3) - 0.5F) * 1.6F;
            dz = dz / dn + (hash(bs + 4) - 0.5F) * 1.6F;
            dn = Mth.sqrt(dx * dx + dy * dy + dz * dz) + 1e-4F;
            bolt(l, bx, by, bz, bx + dx / dn * L, by + dy / dn * L, bz + dz / dn * L, w * 0.5F, l.jitter * s * 0.6F, Math.max(3, l.segments / 2), bs, rgb, a * 0.8F, age);
        }
    }

    private static float hash(int x) {
        x ^= x >>> 16;
        x *= 0x7feb352d;
        x ^= x >>> 15;
        x *= 0x846ca68b;
        x ^= x >>> 16;
        return (x >>> 8) / (float) (1 << 24);
    }

    private static void bolt(Layer l, float sx, float sy, float sz, float ex, float ey, float ez, float w, float jitter, int segs, int seed, int rgb, float a, float age) {
        int n = Math.min(96, Math.max(1, segs));
        float dx = ex - sx, dy = ey - sy, dz = ez - sz, len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-3F) return;
        // two axes across the beam for the jitter
        float fx = dx / len, fy = dy / len, fz = dz / len;
        float px = -fz, py = 0, pz = fx, pn = Mth.sqrt(px * px + pz * pz);
        if (pn < 1e-3F) {
            px = 1;
            pz = 0;
            pn = 1;
        }
        px /= pn;
        pz /= pn;
        float qx = fy * pz - fz * py, qy = fz * px - fx * pz, qz = fx * py - fy * px;
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n, taper = Mth.sin(k * Mth.PI);
            float j1 = jitter > 0 ? (hash(seed + i * 2) - 0.5F) * 2 * jitter * taper : 0, j2 = jitter > 0 ? (hash(seed + i * 2 + 1) - 0.5F) * 2 * jitter * taper : 0;
            PATH[i * 3] = sx + dx * k + px * j1 + qx * j2;
            PATH[i * 3 + 1] = sy + dy * k + py * j1 + qy * j2;
            PATH[i * 3 + 2] = sz + dz * k + pz * j1 + qz * j2;
        }
        float rep = Math.max(0.05F, l.repeat), scroll = -l.scroll * age;
        for (int i = 0; i < n; i++) {
            float k0 = i / (float) n, k1 = (i + 1) / (float) n;
            // ends pinched a little so a beam has a tip, not a cut edge
            float w0 = w * (0.55F + 0.45F * Math.min(1, Math.min(k0, 1 - k0) * 6)), w1 = w * (0.55F + 0.45F * Math.min(1, Math.min(k1, 1 - k1) * 6));
            ribbon(PATH[i * 3], PATH[i * 3 + 1], PATH[i * 3 + 2], PATH[i * 3 + 3], PATH[i * 3 + 4], PATH[i * 3 + 5], w0, w1, rgb, a, a,
                    k0 * len / rep + scroll, k1 * len / rep + scroll);
        }
    }

    /** A crescent: the swept band of a blade, its head at {@code sweep}, its tail {@code tail} degrees behind; u runs tail (0) to head (1). */
    private static void arc(VfxInstance in, Layer l, float cx, float cy, float cz, float tl, int rgb, float a) {
        float s = in.scale, r = l.radius.at(tl) * s, w = l.width.at(tl) * s * 0.5F;
        if (w <= 0.001F || r <= 0.001F) return;
        // the plane holds forward and the side; tilt turns it about forward (0 a level sweep, 90 an overhead chop)
        float t = l.tilt * Mth.DEG_TO_RAD, ct = Mth.cos(t), st = Mth.sin(t);
        float sdx = in.rx * ct + in.ux * st, sdy = in.ry * ct + in.uy * st, sdz = in.rz * ct + in.uz * st;
        float sw = l.sweep != null ? l.sweep.at(tl) : VfxCurveEase.out(Math.min(1, tl * 1.6F));
        float half = l.span * 0.5F;
        float head = -half + l.span * sw, tail = Math.max(-half, head - l.tailDeg);
        if (head - tail < 0.5F) return;
        int n = Math.max(4, (int) ((head - tail) / 6F));
        for (int i = 0; i < n; i++) {
            float k0 = i / (float) n, k1 = (i + 1) / (float) n;
            float a0 = (tail + (head - tail) * k0) * Mth.DEG_TO_RAD, a1 = (tail + (head - tail) * k1) * Mth.DEG_TO_RAD;
            // angles run from the right side (+) across the front to the left (-): a right-to-left swing for a positive span
            float d0x = in.fx * Mth.cos(a0) - sdx * Mth.sin(a0), d0y = in.fy * Mth.cos(a0) - sdy * Mth.sin(a0), d0z = in.fz * Mth.cos(a0) - sdz * Mth.sin(a0);
            float d1x = in.fx * Mth.cos(a1) - sdx * Mth.sin(a1), d1y = in.fy * Mth.cos(a1) - sdy * Mth.sin(a1), d1z = in.fz * Mth.cos(a1) - sdz * Mth.sin(a1);
            // thickest at the head
            float w0 = w * (0.25F + 0.75F * k0), w1 = w * (0.25F + 0.75F * k1);
            float a0a = a * k0 * k0, a1a = a * k1 * k1;
            v(cx + d0x * (r - w0), cy + d0y * (r - w0), cz + d0z * (r - w0), rgb, a0a, k0, 0);
            v(cx + d1x * (r - w1), cy + d1y * (r - w1), cz + d1z * (r - w1), rgb, a1a, k1, 0);
            v(cx + d1x * (r + w1), cy + d1y * (r + w1), cz + d1z * (r + w1), rgb, a1a, k1, 1);
            v(cx + d0x * (r + w0), cy + d0y * (r + w0), cz + d0z * (r + w0), rgb, a0a, k0, 1);
        }
    }

    /** The default sweep of an arc: fast then slowing, like a blade through its swing. */
    private static final class VfxCurveEase {
        static float out(float u) {
            float v = 1 - u;
            return 1 - v * v * v;
        }
    }
}
