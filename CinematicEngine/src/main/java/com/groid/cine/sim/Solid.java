package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The set's solid parts, for the camera (never inside them) and the sight lines (what hides whom): axis-aligned boxes (blocks, the
 * set's pieces) bucketed by 4-block cells so a sight line only meets the boxes near it, and bodies (people, cars) as boxes turned about
 * their feet, which the scene gives at each time.
 */
public final class Solid {
    /** A box. {@code clear}: glass, which stops the camera but not the view. */
    public record Box(String what, double x0, double y0, double z0, double x1, double y1, double z1, boolean clear) {
        public static Box block(String what, int x, int y, int z) { return new Box(what, x, y, z, x + 1, y + 1, z + 1, false); }

        /** How far {@code p} is from the box (0 inside). */
        public double dist(Vec3 p) {
            double dx = Math.max(Math.max(x0 - p.x, 0), p.x - x1), dy = Math.max(Math.max(y0 - p.y, 0), p.y - y1), dz = Math.max(Math.max(z0 - p.z, 0), p.z - z1);
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        /** Does the segment a..b pass through the box (shrunk by {@code shrink} on each side)? */
        public boolean cuts(Vec3 a, Vec3 b, double shrink) { return slab(a, b, x0 + shrink, y0 + shrink, z0 + shrink, x1 - shrink, y1 - shrink, z1 - shrink) >= 0; }
    }

    /** A body: a box {@code hx} across and {@code hz} front to back, turned to {@code yaw} about its feet, from y0 to y1 over them. */
    public record Body(String who, Vec3 at, float yaw, double hx, double hz, double y0, double y1) {
        Vec3 local(Vec3 p) {
            double ry = Math.toRadians(yaw), c = Math.cos(ry), s = Math.sin(ry);
            Vec3 d = p.subtract(at);
            // its right (-cos, 0, -sin)... its front (-sin, 0, cos)
            return new Vec3(-d.x * c - d.z * s, d.y, -d.x * s + d.z * c);
        }

        public boolean inside(Vec3 p, double pad) {
            Vec3 l = local(p);
            return Math.abs(l.x) <= hx / 2 + pad && Math.abs(l.z) <= hz / 2 + pad && l.y >= y0 - pad && l.y <= y1 + pad;
        }

        public boolean cuts(Vec3 a, Vec3 b, double shrink) {
            Vec3 la = local(a), lb = local(b);
            return slab(la, lb, -hx / 2 + shrink, y0 + shrink, -hz / 2 + shrink, hx / 2 - shrink, y1 - shrink, hz / 2 - shrink) >= 0;
        }
    }

    private final List<Box> boxes = new ArrayList<>();
    private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<List<Box>> cells = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
    private static final int CELL = 4;

    public Solid add(Box b) {
        boxes.add(b);
        for (int x = Math.floorDiv((int) Math.floor(b.x0), CELL); x <= Math.floorDiv((int) Math.floor(b.x1 - 1e-6), CELL); x++)
            for (int y = Math.floorDiv((int) Math.floor(b.y0), CELL); y <= Math.floorDiv((int) Math.floor(b.y1 - 1e-6), CELL); y++)
                for (int z = Math.floorDiv((int) Math.floor(b.z0), CELL); z <= Math.floorDiv((int) Math.floor(b.z1 - 1e-6), CELL); z++)
                    cells.computeIfAbsent(key(x, y, z), k -> new ArrayList<>()).add(b);
        return this;
    }

    public List<Box> boxes() { return boxes; }

    private static long key(int x, int y, int z) { return ((long) (x + 0x8000) << 40) | ((long) (y + 0x8000) << 20) | (z + 0x8000); }

    /** The boxes in the cells a segment (padded by a cell) passes. */
    public Set<Box> near(Vec3 a, Vec3 b) {
        Set<Box> out = new LinkedHashSet<>();
        first(a, b, x -> {
            out.add(x);
            return false;
        });
        return out;
    }

    /** The first box {@code hit} takes, of those {@link #near} the segment in its order (a box in several cells is asked about in each), or null. */
    @Nullable
    private Box first(Vec3 a, Vec3 b, java.util.function.Predicate<Box> hit) {
        int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / (CELL / 2.0))), px = 0, py = 0, pz = 0;
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n);
            int cx = Math.floorDiv((int) Math.floor(p.x), CELL), cy = Math.floorDiv((int) Math.floor(p.y), CELL), cz = Math.floorDiv((int) Math.floor(p.z), CELL);
            if (i > 0 && cx == px && cy == py && cz == pz) continue;
            for (int x = cx - 1; x <= cx + 1; x++) for (int y = cy - 1; y <= cy + 1; y++) for (int z = cz - 1; z <= cz + 1; z++) {
                // asked about at the sample before (the line runs one way, so a cell it has left it never comes back to)
                if (i > 0 && Math.abs(x - px) <= 1 && Math.abs(y - py) <= 1 && Math.abs(z - pz) <= 1) continue;
                List<Box> l = cells.get(key(x, y, z));
                if (l != null) for (int k = 0, m = l.size(); k < m; k++) if (hit.test(l.get(k))) return l.get(k);
            }
            px = cx;
            py = cy;
            pz = cz;
        }
        return null;
    }

    /** What the camera at {@code p} is inside or within {@code pad} of, or null. */
    @Nullable
    public String camera(Vec3 p, double pad, List<Body> bodies, Set<String> see) {
        Box in = first(p, p, b -> b.dist(p) < pad);
        if (in != null) return in.what();
        for (Body b : bodies) if (!see.contains(b.who()) && b.inside(p, pad * 0.75)) return b.who();
        return null;
    }

    /** What hides {@code to} from {@code from} (never {@code self}'s own body, nor glass, nor a body in {@code see}), or null. */
    @Nullable
    public String between(Vec3 from, Vec3 to, String self, List<Body> bodies, Set<String> see) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.3) return null;
        // stop short of the subject itself (its eyes sit inside its own head)
        Vec3 end = from.add(d.scale((len - 0.25) / len));
        Box in = first(from, end, b -> !b.clear() && b.cuts(from, end, 0.04) && !b.what().equals(self));
        if (in != null) return in.what();
        for (Body b : bodies) {
            // its own parts too (ghost:wings for ghost)
            if (!b.cuts(from, end, 0.05)) continue;
            int part = b.who().indexOf(':');
            if (b.who().equals(self) || b.who().startsWith(self) && part == self.length() || see.contains(b.who()) || part >= 0 && see.contains(b.who().substring(0, part))) continue;
            return b.who();
        }
        return null;
    }

    /** Entry fraction of the segment a..b into the box, or -1 if it misses. */
    static double slab(Vec3 a, Vec3 b, double x0, double y0, double z0, double x1, double y1, double z1) {
        double t0 = 0, t1 = 1;
        double[] o = {a.x, a.y, a.z}, d = {b.x - a.x, b.y - a.y, b.z - a.z}, lo = {x0, y0, z0}, hi = {x1, y1, z1};
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1e-12) {
                if (o[i] < lo[i] || o[i] > hi[i]) return -1;
            } else {
                double u = (lo[i] - o[i]) / d[i], v = (hi[i] - o[i]) / d[i];
                if (u > v) { double w = u; u = v; v = w; }
                t0 = Math.max(t0, u);
                t1 = Math.min(t1, v);
                if (t0 > t1) return -1;
            }
        }
        return t0;
    }
}
