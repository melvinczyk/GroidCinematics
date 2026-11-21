/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.NativeGeometry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class NativeMeshData {
    public static final int STRIDE = 8;

    public static float[] quads(List<NativeGeometry.Face> faces) {
        int triangles = 0;
        for (NativeGeometry.Face face : faces) {
            triangles += face.points().length - 2;
        }
        float[] result = new float[triangles * 4 * 8];
        int offset = 0;
        for (NativeGeometry.Face face : faces) {
            Vector3f[] points = face.points();
            Vector3f normal = NativeMeshData.normal(face);
            for (int i = 1; i < points.length - 1; ++i) {
                offset = NativeMeshData.vertex(result, offset, NativeMeshData.vertex(face, 0, normal));
                offset = NativeMeshData.vertex(result, offset, NativeMeshData.vertex(face, i, normal));
                offset = NativeMeshData.vertex(result, offset, NativeMeshData.vertex(face, i + 1, normal));
                offset = NativeMeshData.vertex(result, offset, NativeMeshData.vertex(face, i + 1, normal));
            }
        }
        return result;
    }

    public static Optimized optimize(List<NativeGeometry.Face> faces) {
        ArrayList<Triangle> triangles = new ArrayList<Triangle>();
        int source = 0;
        int degenerate = 0;
        for (NativeGeometry.Face face : faces) {
            Vector3f normal = NativeMeshData.normal(face);
            Vertex a = NativeMeshData.vertex(face, 0, normal);
            for (int i = 1; i < face.points().length - 1; ++i) {
                ++source;
                Triangle t = new Triangle(a, NativeMeshData.vertex(face, i, normal), NativeMeshData.vertex(face, i + 1, normal), face.bone(), face.texture(), face.element());
                if (NativeMeshData.zeroArea(t)) {
                    ++degenerate;
                    continue;
                }
                triangles.add(t);
            }
        }
        HashMap<Edge, List> edges = new HashMap<Edge, List>();
        for (int i = 0; i < triangles.size(); ++i) {
            for (int e = 0; e < 3; ++e) {
                edges.computeIfAbsent(((Triangle)triangles.get(i)).edge(e, false), k -> new ArrayList()).add(i);
            }
        }
        boolean[] used = new boolean[triangles.size()];
        float[] data = new float[triangles.size() * 4 * 8];
        int at = 0;
        int merged = 0;
        for (int i = 0; i < triangles.size(); ++i) {
            if (used[i]) continue;
            Triangle t = (Triangle)triangles.get(i);
            boolean paired = false;
            block5: for (int edge = 0; edge < 3 && !paired; ++edge) {
                List candidates = (List)edges.get(t.edge(edge, true));
                if (candidates == null) continue;
                Iterator iterator = candidates.iterator();
                while (iterator.hasNext()) {
                    int j = (Integer)iterator.next();
                    if (i == j || used[j]) continue;
                    Triangle other = (Triangle)triangles.get(j);
                    Vertex a = t.vertex(edge + 1);
                    Vertex b = t.vertex(edge + 2);
                    Vertex c = t.vertex(edge);
                    Vertex d = null;
                    for (int k2 = 0; k2 < 3; ++k2) {
                        if (!other.vertex(k2).equals(a) || !other.vertex(k2 + 1).equals(c)) continue;
                        d = other.vertex(k2 + 2);
                        break;
                    }
                    if (d == null || !NativeMeshData.mergeable(a, b, c, d)) continue;
                    at = NativeMeshData.vertex(data, at, a);
                    at = NativeMeshData.vertex(data, at, b);
                    at = NativeMeshData.vertex(data, at, c);
                    at = NativeMeshData.vertex(data, at, d);
                    used[j] = true;
                    ++merged;
                    paired = true;
                    continue block5;
                }
            }
            if (!paired) {
                at = NativeMeshData.vertex(data, at, t.a);
                at = NativeMeshData.vertex(data, at, t.b);
                at = NativeMeshData.vertex(data, at, t.c);
                at = NativeMeshData.vertex(data, at, t.c);
            }
            used[i] = true;
        }
        return new Optimized(Arrays.copyOf(data, at), source, degenerate, merged);
    }

    private static boolean zeroArea(Triangle t) {
        double ax = (double)t.b.x - (double)t.a.x;
        double ay = (double)t.b.y - (double)t.a.y;
        double az = (double)t.b.z - (double)t.a.z;
        double bx = (double)t.c.x - (double)t.a.x;
        double bz = (double)t.c.z - (double)t.a.z;
        double by = (double)t.c.y - (double)t.a.y;
        return ay * bz - az * by == 0.0 && az * bx - ax * bz == 0.0 && ax * by - ay * bx == 0.0;
    }

    private static boolean mergeable(Vertex a, Vertex b, Vertex c, Vertex d) {
        Vertex[] v;
        for (Vertex p : v = new Vertex[]{a, b, c, d}) {
            if (p.nx == a.nx && p.ny == a.ny && p.nz == a.nz) continue;
            return false;
        }
        for (int i = 0; i < 4; ++i) {
            Vertex p = v[i];
            Vertex q = v[(i + 1) % 4];
            Vertex r = v[(i + 2) % 4];
            double y = (double)q.y - (double)p.y;
            double t = (double)r.z - (double)q.z;
            double z = (double)q.z - (double)p.z;
            double w = (double)r.y - (double)q.y;
            double u = (double)r.x - (double)q.x;
            double x = (double)q.x - (double)p.x;
            if (!((y * t - z * w) * (double)a.nx + (z * u - x * t) * (double)a.ny + (x * w - y * u) * (double)a.nz <= 0.0)) continue;
            return false;
        }
        double x = (double)b.x - (double)a.x;
        double y = (double)b.y - (double)a.y;
        double z = (double)b.z - (double)a.z;
        double u = (double)c.x - (double)a.x;
        double vv = (double)c.y - (double)a.y;
        double w = (double)c.z - (double)a.z;
        double dx = (double)d.x - (double)a.x;
        double dy = (double)d.y - (double)a.y;
        double dz = (double)d.z - (double)a.z;
        double xx = x * x + y * y + z * z;
        double vv2 = u * u + vv * vv + w * w;
        double uv = x * u + y * vv + z * w;
        double den = xx * vv2 - uv * uv;
        if (den <= 0.0) {
            return false;
        }
        double p = ((dx * x + dy * y + dz * z) * vv2 - (dx * u + dy * vv + dz * w) * uv) / den;
        double q = ((dx * u + dy * vv + dz * w) * xx - (dx * x + dy * y + dz * z) * uv) / den;
        double scale = Math.max(1.0, Math.sqrt(Math.max(xx, vv2)));
        if (Math.abs(dx - p * x - q * u) > scale * 1.0E-6 || Math.abs(dy - p * y - q * vv) > scale * 1.0E-6 || Math.abs(dz - p * z - q * w) > scale * 1.0E-6) {
            return false;
        }
        return Math.abs((double)(d.u - a.u) - p * (double)(b.u - a.u) - q * (double)(c.u - a.u)) <= 1.0E-6 && Math.abs((double)(d.v - a.v) - p * (double)(b.v - a.v) - q * (double)(c.v - a.v)) <= 1.0E-6;
    }

    private static Vector3f normal(NativeGeometry.Face face) {
        Vector3f[] p = face.points();
        Vector3f n = new Vector3f((Vector3fc)p[1]).sub((Vector3fc)p[0]).cross((Vector3fc)new Vector3f((Vector3fc)p[2]).sub((Vector3fc)p[0]));
        if (n.lengthSquared() < 1.0E-16f) {
            n.set(0.0f, 1.0f, 0.0f);
        } else {
            n.normalize();
        }
        return n;
    }

    private static Vertex vertex(NativeGeometry.Face face, int index, Vector3f normal) {
        Vector3f p = face.points()[index];
        float[] uv = face.uv()[index];
        return new Vertex(p.x, p.y, p.z, uv[0], uv[1], normal.x, normal.y, normal.z);
    }

    private static int vertex(float[] out, int at, Vertex p) {
        out[at++] = p.x;
        out[at++] = p.y;
        out[at++] = p.z;
        out[at++] = p.u;
        out[at++] = p.v;
        out[at++] = p.nx;
        out[at++] = p.ny;
        out[at++] = p.nz;
        return at;
    }

    private NativeMeshData() {
    }

    private record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
    }

    private record Triangle(Vertex a, Vertex b, Vertex c, int bone, int texture, String element) {
        Vertex vertex(int i) {
            return switch (i % 3) {
                case 0 -> this.a;
                case 1 -> this.b;
                default -> this.c;
            };
        }

        Edge edge(int i, boolean reverse) {
            return new Edge(this.vertex(i + (reverse ? 1 : 0)), this.vertex(i + (reverse ? 0 : 1)), this.bone, this.texture, this.element);
        }
    }

    private record Edge(Vertex a, Vertex b, int bone, int texture, String element) {
    }

    public record Optimized(float[] quads, int sourceTriangles, int degenerateTriangles, int mergedPairs) {
    }
}

