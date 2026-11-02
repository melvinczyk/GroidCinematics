package com.groid.cinematics.memory.delve;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The shape of one room as a heightmap over a square of {@code 2*half+1} cells: each cell has a floor height (or {@link #HOLE}), an obstacle above it and a
 * material. Pure data, no world: layouts are generated here, checked for connectivity (entry to doors, every spawn reachable) and only then drawn by {@link Room}.
 * Up, down, over a chasm, around cover: every layout is a different way to move, not a different skin.
 */
final class Blueprint {
    enum Layout { HALL, COLONNADE, COLOSSEUM, CHASM, NAVE, YARD, ZIGGURAT, GAUNTLET, ARCHIPELAGO, RINK }

    enum Mat { FLOOR, ACCENT, BRIDGE, CRUMBLE, SLICK, TRAP }

    static final int HOLE = -99, FULL = 99;

    final int half;
    final Layout layout;
    final int[][] floor, top;
    final Mat[][] mat;
    /** Cells a sweeper can stand on (the middle of an open area), and cells traps may take. */
    final List<int[]> anchors = new ArrayList<>(), trapSpots = new ArrayList<>();
    boolean holes;
    private final Random r;

    private Blueprint(Layout layout, int half, Random r) {
        this.layout = layout;
        this.half = half;
        this.r = r;
        int n = 2 * half + 1;
        floor = new int[n][n];
        top = new int[n][n];
        mat = new Mat[n][n];
        for (int i = 0; i < n; i++) java.util.Arrays.fill(mat[i], Mat.FLOOR);
    }

    /** A checked blueprint: the layout asked for, or the plain hall if it would not come out connected. */
    static Blueprint make(Layout layout, int half, Random seed) {
        for (int tries = 0; tries < 10; tries++) {
            Blueprint b = new Blueprint(layout, half, new Random(seed.nextLong()));
            b.generate();
            b.reserve();
            if (b.valid()) return b;
        }
        Blueprint b = new Blueprint(Layout.HALL, half, new Random(seed.nextLong()));
        b.generate();
        b.reserve();
        return b;
    }

    // ---- access ----

    int f(int dx, int dz) {
        return floor[dx + half][dz + half];
    }

    int t(int dx, int dz) {
        return top[dx + half][dz + half];
    }

    Mat m(int dx, int dz) {
        return mat[dx + half][dz + half];
    }

    boolean in(int dx, int dz) {
        return Math.abs(dx) <= half && Math.abs(dz) <= half;
    }

    boolean walkable(int dx, int dz) {
        return in(dx, dz) && f(dx, dz) != HOLE && t(dx, dz) == 0;
    }

    void mark(int dx, int dz, Mat m) {
        mat[dx + half][dz + half] = m;
    }

    /** The crumbling planks. */
    List<int[]> crumbleCells() {
        List<int[]> out = new ArrayList<>();
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) if (m(x, z) == Mat.CRUMBLE && f(x, z) != HOLE) out.add(new int[]{x, z});
        return out;
    }

    /** A column (a sweeper's post) on a cell. */
    void column(int dx, int dz, int h) {
        top[dx + half][dz + half] = h;
    }

    private void set(int dx, int dz, int fl, int tp, Mat mt) {
        if (!in(dx, dz)) return;
        floor[dx + half][dz + half] = fl;
        top[dx + half][dz + half] = tp;
        mat[dx + half][dz + half] = mt;
    }

    private void fill(int fl, int tp, Mat mt) {
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) set(x, z, fl, tp, mt);
    }

    int minFloor() {
        int m = 0;
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) if (f(x, z) != HOLE) m = Math.min(m, f(x, z));
        return m;
    }

    int maxFloor() {
        int m = 0;
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) if (f(x, z) != HOLE) m = Math.max(m, f(x, z));
        return m;
    }

    // ---- the pads every room keeps flat: where you arrive and where the doors and pedestals go ----

    boolean entryPad(int dx, int dz) {
        return Math.abs(dx) <= 3 && dz >= half - 3;
    }

    boolean doorBand(int dx, int dz) {
        return Math.abs(dx) <= 9 && Math.abs(dx) <= half - 1 && dz <= -half + 5;
    }

    private void reserve() {
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++)
                if (entryPad(x, z) || doorBand(x, z)) set(x, z, 0, 0, Mat.FLOOR);
        anchors.removeIf(a -> !walkableOrColumn(a[0], a[1]));
        for (int x = -half + 1; x < half; x++)
            for (int z = -half + 1; z < half; z++)
                if (walkable(x, z) && m(x, z) == Mat.FLOOR || walkable(x, z) && m(x, z) == Mat.ACCENT) {
                    if (entryPad(x, z) || doorBand(x, z) || Math.abs(x) + Math.abs(z) < 3 || nearHole(x, z)) continue;
                    trapSpots.add(new int[]{x, z});
                }
    }

    private boolean walkableOrColumn(int x, int z) {
        return in(x, z) && f(x, z) != HOLE;
    }

    private boolean nearHole(int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (in(x + dx, z + dz) && f(x + dx, z + dz) == HOLE) return true;
        return false;
    }

    // ---- checks ----

    /** Cells reachable on foot (a step of one up or down) from the entry. */
    boolean[][] reach() {
        int n = 2 * half + 1;
        boolean[][] seen = new boolean[n][n];
        ArrayDeque<int[]> q = new ArrayDeque<>();
        int sx = 0, sz = half - 2;
        if (!walkable(sx, sz)) return seen;
        seen[sx + half][sz + half] = true;
        q.add(new int[]{sx, sz});
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int[] k : d) {
                int x = c[0] + k[0], z = c[1] + k[1];
                if (!walkable(x, z) || seen[x + half][z + half] || Math.abs(f(x, z) - f(c[0], c[1])) > 1) continue;
                seen[x + half][z + half] = true;
                q.add(new int[]{x, z});
            }
        }
        return seen;
    }

    private boolean valid() {
        boolean[][] seen = reach();
        for (int x = -8; x <= 8; x += 4) if (in(x, -half + 5) && !seen[x + half][-half + 5 + half]) return false;
        if (!seen[half][-half + 5 + half]) return false;
        int walk = 0, got = 0;
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++)
                if (walkable(x, z)) {
                    walk++;
                    if (seen[x + half][z + half]) got++;
                }
        return got >= 70 && got * 10 >= walk * 8;
    }

    /** Where mobs may stand: reachable, off the pads, away from the entry. {@code high}: well above the lowest ground, for shooters. */
    void spawns(List<int[]> low, List<int[]> high) {
        boolean[][] seen = reach();
        int base = minFloor(), maxF = maxFloor();
        for (int x = -half + 1; x < half; x++)
            for (int z = -half + 1; z < half; z++) {
                if (!seen[x + half][z + half] || m(x, z) == Mat.CRUMBLE || m(x, z) == Mat.BRIDGE || doorBand(x, z) || Math.abs(x) + Math.abs(z - (half - 2)) < 8) continue;
                (maxF - base >= 2 && f(x, z) >= maxF - 1 && f(x, z) > base ? high : low).add(new int[]{x, z});
            }
        if (low.isEmpty()) low.addAll(high);
    }

    // ---- layouts ----

    private void generate() {
        fill(0, 0, Mat.FLOOR);
        switch (layout) {
            case HALL -> hall();
            case COLONNADE -> colonnade();
            case COLOSSEUM -> colosseum();
            case CHASM -> chasm();
            case NAVE -> nave();
            case YARD -> yard();
            case ZIGGURAT -> ziggurat();
            case GAUNTLET -> gauntlet();
            case ARCHIPELAGO -> archipelago();
            case RINK -> rink();
        }
    }

    private void pillar(int x, int z, int w) {
        for (int i = 0; i < w; i++) for (int j = 0; j < w; j++) set(x + i, z + j, f(x + i, z + j), FULL, Mat.FLOOR);
    }

    private void hall() {
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) pillar(sx * (half - 4) - (sx < 0 ? 1 : 0), sz * 4 - (sz < 0 ? 1 : 0), 2);
        anchors.add(new int[]{0, 0});
    }

    /** Rows of 2x2 pillars: lines of sight broken, a ring of open floor in the middle. */
    private void colonnade() {
        for (int gx = -half + 3; gx <= half - 4; gx += 5)
            for (int gz = -half + 3; gz <= half - 4; gz += 5) {
                if (Math.abs(gx) <= 3 && Math.abs(gz) <= 3) continue;
                pillar(gx, gz, 2);
            }
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) if ((Math.abs(x) + Math.abs(z)) % 6 == 0 && t(x, z) == 0) mat[x + half][z + half] = Mat.ACCENT;
        anchors.add(new int[]{0, 0});
    }

    /** A sunken pit ringed by a wall, four ramps down, raised perches in the corners for shooters. */
    private void colosseum() {
        double r1 = half * 0.55;
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++) {
                double d = Math.sqrt(x * x + z * z);
                boolean ramp = Math.abs(x) <= 2 || Math.abs(z) <= 2;
                if (d <= r1) set(x, z, -3, 0, d > r1 - 1.2 ? Mat.ACCENT : Mat.FLOOR);
                else if (d <= r1 + 3) {
                    if (ramp) set(x, z, d <= r1 + 1 ? -2 : d <= r1 + 2 ? -1 : 0, 0, Mat.FLOOR);
                    else set(x, z, 0, 2, Mat.FLOOR);
                } else if (Math.abs(x) >= half - 3 && Math.abs(z) >= half - 3) set(x, z, 2, 0, Mat.ACCENT);
                else if (Math.abs(x) >= half - 4 && Math.abs(z) >= half - 4) set(x, z, 1, 0, Mat.FLOOR);
            }
        anchors.add(new int[]{0, 0});
    }

    /** A ring of ground, an island in the middle, four bridges between them over a chasm. */
    private void chasm() {
        holes = true;
        boolean crumble = r.nextBoolean();
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++) {
                int c = Math.max(Math.abs(x), Math.abs(z));
                if (c >= half - 3) set(x, z, 0, 0, Mat.FLOOR);
                else if (c <= 3) set(x, z, 0, 0, Mat.ACCENT);
                else if (Math.abs(x) <= 1 || Math.abs(z) <= 1) set(x, z, 0, 0, crumble && c % 4 == 2 ? Mat.CRUMBLE : Mat.BRIDGE);
                else set(x, z, HOLE, 0, Mat.FLOOR);
            }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) set(sx * 3, sz * 3, 0, 3, Mat.FLOOR);
        anchors.add(new int[]{0, 0});
    }

    /** A cross of nave and transepts; the four corners are galleries, three steps up, with cover. */
    private void nave() {
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++) {
                int ax = Math.abs(x), az = Math.abs(z);
                if (ax <= 3 || az <= 3) {
                    if (ax <= 1 || az <= 1) mat[x + half][z + half] = Mat.ACCENT;
                    continue;
                }
                int mn = Math.min(ax, az);
                set(x, z, Math.min(3, mn - 3), 0, Mat.FLOOR);
                if (mn >= 6 && (ax + az) % 4 == 0) set(x, z, 3, 1, Mat.FLOOR);                // pews and sarcophagi: cover to vault
            }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) set(sx * 3, sz * 3, 0, FULL, Mat.FLOOR);
        anchors.add(new int[]{0, 0});
    }

    /** Low walls and tall pillars scattered in rows: movement is a series of corners. */
    private void yard() {
        for (int i = 0; i < half - 1; i++) {
            boolean horiz = r.nextBoolean();
            int len = 4 + r.nextInt(3), x = r.nextInt(2 * half - 6) - half + 3, z = r.nextInt(2 * half - 10) - half + 6;
            if (Math.abs(x) + Math.abs(z) < 4) continue;
            for (int k = 0; k < len; k++) {
                int px = horiz ? x + k : x, pz = horiz ? z : z + k;
                if (in(px, pz)) set(px, pz, 0, 2, Mat.FLOOR);
            }
        }
        for (int i = 0; i < 6; i++) {
            int x = r.nextInt(2 * half - 4) - half + 2, z = r.nextInt(2 * half - 8) - half + 5;
            if (Math.abs(x) + Math.abs(z) >= 4) set(x, z, 0, FULL, Mat.FLOOR);
        }
    }

    /** Stepped terraces rising to a plateau: every fight is uphill for someone. */
    private void ziggurat() {
        for (int x = -half; x <= half; x++)
            for (int z = -half; z <= half; z++) {
                int c = Math.max(Math.abs(x), Math.abs(z));
                set(x, z, Math.max(0, Math.min(4, (half - 2 - c) / 2)), 0, (half - 2 - c) % 2 == 0 ? Mat.ACCENT : Mat.FLOOR);
            }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            int x = sx * (half / 2), z = sz * (half / 2);
            set(x, z, f(x, z), FULL, Mat.FLOOR);
        }
        anchors.add(new int[]{0, 0});
    }

    /** A long narrow hall: slalom pillars, rows of traps, sweepers: the only way is forward. */
    private void gauntlet() {
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) set(x, z, 0, Math.abs(x) <= 4 ? 0 : FULL, Mat.FLOOR);
        int k = 0;
        for (int z = -half + 8; z <= half - 6; z += 5, k++) pillar(k % 2 == 0 ? -3 : 2, z, 2);
        for (int z = -half + 9; z <= half - 8; z += 8) anchors.add(new int[]{0, z});
    }

    /** Floating islands at different heights joined by narrow bridges over a chasm. */
    private void archipelago() {
        holes = true;
        fill(HOLE, 0, Mat.FLOOR);
        List<int[]> isl = new ArrayList<>();                                                      // {x, z, radius, height}
        isl.add(new int[]{0, 0, 3, 0});
        for (int tries = 0; tries < 60 && isl.size() < 6; tries++) {
            int x = r.nextInt(2 * half - 6) - half + 3, z = r.nextInt(2 * half - 14) - half + 8, rad = 2 + r.nextInt(2), h = r.nextInt(4) - 1;
            boolean ok = Math.abs(z) < half - 5 && Math.abs(z - (half - 2)) > rad + 6 && Math.abs(z + half - 2) > rad + 6;
            for (int[] o : isl) if (Math.hypot(x - o[0], z - o[1]) < rad + o[2] + 4) ok = false;
            if (ok) isl.add(new int[]{x, z, rad, h});
        }
        isl.add(new int[]{0, half - 2, 3, 0});
        isl.add(new int[]{0, -half + 3, 0, 0});                                                   // the door band, drawn by reserve()
        for (int[] i : isl) disc(i[0], i[1], i[2], i[3]);
        List<int[]> joined = new ArrayList<>();
        joined.add(isl.get(0));
        List<int[]> rest = new ArrayList<>(isl.subList(1, isl.size()));
        while (!rest.isEmpty()) {
            int[] bestA = null, bestB = null;
            double best = 1e9;
            for (int[] a : joined) for (int[] b : rest) {
                double d = Math.hypot(a[0] - b[0], a[1] - b[1]);
                if (d < best) {
                    best = d;
                    bestA = a;
                    bestB = b;
                }
            }
            bridge(bestA, bestB);
            joined.add(bestB);
            rest.remove(bestB);
        }
        anchors.add(new int[]{0, 0});
    }

    private void disc(int cx, int cz, int rad, int h) {
        for (int x = cx - rad; x <= cx + rad; x++) for (int z = cz - rad; z <= cz + rad; z++) if (Math.hypot(x - cx, z - cz) <= rad + 0.3) set(x, z, h, 0, Mat.FLOOR);
    }

    /** A one-block bridge from island {@code a} to {@code b}, its height stepping between theirs, every third plank crumbling. */
    private void bridge(int[] a, int[] b) {
        int x = a[0], z = a[1], n = 0, steps = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]);
        while (x != b[0] || z != b[1]) {
            if (x != b[0]) x += Integer.signum(b[0] - x);
            else z += Integer.signum(b[1] - z);
            n++;
            if (in(x, z) && f(x, z) == HOLE) set(x, z, Math.round(a[3] + (b[3] - a[3]) * (n / (float) Math.max(1, steps))), 0, n % 3 == 2 ? Mat.CRUMBLE : Mat.BRIDGE);
        }
    }

    /** Open ice with pillars to bounce off: nothing stops when you want it to. */
    private void rink() {
        fill(0, 0, Mat.SLICK);
        for (int i = 0; i < 14; i++) {
            int x = r.nextInt(2 * half - 2) - half + 1, z = r.nextInt(2 * half - 8) - half + 4;
            if (Math.abs(x) + Math.abs(z) >= 3) set(x, z, 0, FULL, Mat.SLICK);
        }
        anchors.add(new int[]{0, 0});
    }
}
