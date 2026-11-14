/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.client.fx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class Shapes {
    private Shapes() {
    }

    public static List<Seg> lichtenberg(long seed, float radius, int arms) {
        RandomSource r = RandomSource.create((long)seed);
        ArrayList<float[]> raw = new ArrayList<float[]>();
        float a0 = r.nextFloat() * ((float)Math.PI * 2);
        for (int i = 0; i < arms; ++i) {
            Shapes.grow(raw, r, 0.0f, 0.0f, a0 + (float)i * ((float)Math.PI * 2) / (float)arms + (r.nextFloat() - 0.5f) * 0.7f, 0, 0.0f, radius);
        }
        float max = 0.001f;
        for (float[] s : raw) {
            max = Math.max(max, s[6]);
        }
        ArrayList<Seg> out = new ArrayList<Seg>(raw.size());
        for (float[] s : raw) {
            out.add(new Seg(new Vec3((double)s[0], 0.0, (double)s[1]), new Vec3((double)s[2], 0.0, (double)s[3]), (int)s[4], s[5] / max, s[6] / max));
        }
        return out;
    }

    private static void grow(List<float[]> out, RandomSource r, float x, float z, float heading, int depth, float dist, float radius) {
        float step;
        float limit = depth == 0 ? radius * (0.75f + 0.3f * r.nextFloat()) : radius * (0.2f + 0.35f * r.nextFloat()) / (float)depth;
        for (float len = 0.0f; len < limit && out.size() < 700; len += step) {
            float nz;
            float nx;
            step = 0.16f + 0.12f * r.nextFloat();
            heading += (r.nextFloat() - 0.5f) * 1.1f;
            float radial = (float)Math.atan2(z, x);
            if (x * x + z * z > 0.04f) {
                heading += Mth.wrapDegrees((float)((radial - heading) * 57.295776f)) * ((float)Math.PI / 180) * 0.18f;
            }
            if ((nx = x + Mth.cos((float)heading) * step) * nx + (nz = z + Mth.sin((float)heading) * step) * nz > radius * radius) break;
            out.add(new float[]{x, z, nx, nz, depth, dist, dist + step});
            x = nx;
            z = nz;
            dist += step;
            if (depth >= 4) continue;
            float f = r.nextFloat();
            float f2 = depth == 0 ? 0.22f : 0.14f;
            if (!(f < f2)) continue;
            Shapes.grow(out, r, x, z, heading + (float)(r.nextBoolean() ? 1 : -1) * (0.45f + 0.7f * r.nextFloat()), depth + 1, dist, radius);
        }
    }

    public static List<Seg> bolt(Vec3 a, Vec3 b, long seed, float rough) {
        RandomSource r = RandomSource.create((long)seed);
        ArrayList<Seg> out = new ArrayList<Seg>();
        List<Vec3> main = Shapes.jag(a, b, 6, rough, r);
        Shapes.add(out, main, 0);
        int branches = 2 + r.nextInt(4);
        for (int i = 0; i < branches; ++i) {
            int at = 1 + r.nextInt(Math.max(1, main.size() * 3 / 4));
            Vec3 s = main.get(Math.min(at, main.size() - 2));
            Vec3 d = b.subtract(a);
            double rest = d.length() * (1.0 - (double)at / (double)main.size());
            Vec3 dir = d.normalize().add(r.nextGaussian() * 0.7, r.nextGaussian() * 0.4, r.nextGaussian() * 0.7).normalize();
            List<Vec3> br = Shapes.jag(s, s.add(dir.scale(rest * (0.2 + 0.3 * r.nextDouble()))), 4, rough * 1.2f, r);
            Shapes.add(out, br, 1);
            if (!(r.nextFloat() < 0.5f) || br.size() <= 4) continue;
            Vec3 s2 = br.get(br.size() / 2);
            Vec3 dir2 = dir.add(r.nextGaussian() * 0.8, r.nextGaussian() * 0.5, r.nextGaussian() * 0.8).normalize();
            Shapes.add(out, Shapes.jag(s2, s2.add(dir2.scale(rest * 0.12)), 3, rough * 1.3f, r), 2);
        }
        return out;
    }

    public static List<Seg> crack(Vec3 a, Vec3 b, long seed) {
        RandomSource r = RandomSource.create((long)seed);
        ArrayList<Seg> out = new ArrayList<Seg>();
        Vec3 d = b.subtract(a).multiply(1.0, 0.0, 1.0);
        double len = d.length();
        Vec3 f = d.normalize();
        Vec3 side = new Vec3(-f.z, 0.0, f.x);
        Vec3 prev = a;
        double off = 0.0;
        double dist = 0.0;
        int n = (int)(len / 0.35);
        for (int i = 1; i <= n; ++i) {
            off = Mth.clamp((double)(off + r.nextGaussian() * 0.22), (double)-0.6, (double)0.6);
            Vec3 p = a.add(f.scale(len * (double)i / (double)n)).add(side.scale(i == n ? off * 0.5 : off));
            double step = p.distanceTo(prev);
            out.add(new Seg(prev, p, 0, (float)dist, (float)(dist + step)));
            if (r.nextFloat() < 0.35f) {
                float heading = (float)Math.atan2(f.z, f.x) + (float)(r.nextBoolean() ? 1 : -1) * (0.6f + 0.8f * r.nextFloat());
                Shapes.twig(out, r, p, heading, (float)dist, 1, 0.5f + r.nextFloat());
            }
            prev = p;
            dist += step;
        }
        return out;
    }

    private static void twig(List<Seg> out, RandomSource r, Vec3 p, float heading, float dist, int depth, float limit) {
        float step;
        for (float len = 0.0f; len < limit; len += step) {
            step = 0.15f + 0.1f * r.nextFloat();
            Vec3 q = p.add((double)(Mth.cos((float)(heading += (r.nextFloat() - 0.5f) * 1.0f)) * step), 0.0, (double)(Mth.sin((float)heading) * step));
            out.add(new Seg(p, q, depth, dist, dist + step));
            p = q;
            dist += step;
            if (depth >= 3 || !(r.nextFloat() < 0.15f)) continue;
            Shapes.twig(out, r, p, heading + (float)(r.nextBoolean() ? 1 : -1) * 0.8f, dist, depth + 1, limit * 0.5f);
        }
    }

    private static void add(List<Seg> out, List<Vec3> pts, int depth) {
        for (int i = 0; i < pts.size() - 1; ++i) {
            out.add(new Seg(pts.get(i), pts.get(i + 1), depth, (float)i / (float)pts.size(), (float)(i + 1) / (float)pts.size()));
        }
    }

    private static List<Vec3> jag(Vec3 a, Vec3 b, int depth, float rough, RandomSource r) {
        Vec3 d = b.subtract(a);
        Vec3 u = d.cross(Math.abs(d.normalize().y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 w = d.cross(u).normalize();
        ArrayList<Vec3> pts = new ArrayList<Vec3>(List.of(a, b));
        double amp = d.length() * (double)rough;
        for (int k = 0; k < depth; ++k) {
            ArrayList<Vec3> next = new ArrayList<Vec3>(pts.size() * 2);
            for (int i = 0; i < pts.size() - 1; ++i) {
                Vec3 p = (Vec3)pts.get(i);
                Vec3 q = (Vec3)pts.get(i + 1);
                next.add(p);
                next.add(p.add(q).scale(0.5).add(u.scale(r.nextGaussian() * amp)).add(w.scale(r.nextGaussian() * amp)));
            }
            next.add((Vec3)pts.get(pts.size() - 1));
            pts = next;
            amp *= 0.52;
        }
        return pts;
    }

    public record Seg(Vec3 a, Vec3 b, int depth, float t0, float t1) {
    }
}

