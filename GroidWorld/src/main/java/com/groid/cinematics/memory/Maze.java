package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * The Labyrinth's walls: an {@code N x N} grid of cells, each a 3-wide corridor ({@link #PITCH} blocks with one for the wall), {@link #H} high under a closed ceiling. A passage
 * between two neighbouring cells is an <em>edge</em>; the maze is a spanning tree plus some loops, so a wall can be closed again without cutting any cell off ({@link #shift}).
 * Coordinates: cell {@code (x, y)} is x east, y south; directions 0 east, 1 south, 2 west, 3 north.
 */
public final class Maze {
    public static final int N = 17, PITCH = 4, H = 4, TALL = H + 3;
    private static final int[] DX = {1, 0, -1, 0}, DZ = {0, 1, 0, -1};

    private final boolean[][] east = new boolean[N][N], south = new boolean[N][N];
    private final int[][] ceil = new int[N][N];                    // each cell's ceiling height: H in the halls, taller in the rooms
    private final boolean[][] room = new boolean[N][N];
    private final BlockPos corner;                                  // the north-west corner of the grid (block of grid line 0,0), at floor height

    public Maze(BlockPos origin) {
        this.corner = new BlockPos(origin.getX() - N * PITCH / 2, origin.getY(), origin.getZ() - N * PITCH / 2);
    }

    // ---- the graph ----

    public boolean open(int x, int y, int d) {
        int nx = x + DX[d], ny = y + DZ[d];
        if (nx < 0 || ny < 0 || nx >= N || ny >= N) return false;
        return switch (d) {
            case 0 -> east[x][y];
            case 1 -> south[x][y];
            case 2 -> east[nx][ny];
            default -> south[nx][ny];
        };
    }

    private void set(int x, int y, int d, boolean v) {
        switch (d) {
            case 0 -> east[x][y] = v;
            case 1 -> south[x][y] = v;
            case 2 -> east[x + DX[d]][y] = v;
            default -> south[x][y + DZ[d]] = v;
        }
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < N && y < N;
    }

    /** A random spanning tree (depth first) with about a sixth of the remaining walls opened as loops. */
    public void generate(RandomSource rnd) {
        boolean[][] seen = new boolean[N][N];
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{0, 0});
        seen[0][0] = true;
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            List<Integer> dirs = new ArrayList<>(List.of(0, 1, 2, 3));
            Collections.shuffle(dirs, new java.util.Random(rnd.nextLong()));
            boolean moved = false;
            for (int d : dirs) {
                int nx = c[0] + DX[d], ny = c[1] + DZ[d];
                if (!inside(nx, ny) || seen[nx][ny]) continue;
                set(c[0], c[1], d, true);
                seen[nx][ny] = true;
                stack.push(new int[]{nx, ny});
                moved = true;
                break;
            }
            if (!moved) stack.pop();
        }
        int loops = N * N / 16;
        for (int i = 0; i < loops * 4 && loops > 0; i++) {
            int x = rnd.nextInt(N), y = rnd.nextInt(N), d = rnd.nextInt(4);
            if (inside(x + DX[d], y + DZ[d]) && !open(x, y, d)) {
                set(x, y, d, true);
                loops--;
            }
        }
        for (int[] r : ceil) java.util.Arrays.fill(r, H);
        carveRooms(rnd);
    }

    /** Opens a few blocks of cells into rooms: every wall inside them goes, leaving a pillar at each corner, and the ceiling rises. A big hall sits in the middle. */
    private void carveRooms(RandomSource rnd) {
        List<int[]> done = new ArrayList<>();
        for (int i = 0; i < 80 && done.size() < 7; i++) {
            boolean hall = done.isEmpty();
            int w = hall ? 4 : 2 + rnd.nextInt(2), h = hall ? 3 : 2 + rnd.nextInt(2);
            int x = hall ? N / 2 - 2 : rnd.nextInt(N - w + 1), y = hall ? N / 2 - 1 : rnd.nextInt(N - h + 1);
            if (x < 2 && y < 3 || x + w > N - 2 && Math.abs(y + h / 2 - exitRow()) <= 2) continue;            // not the start nor the exit's doorstep
            boolean clash = false;
            for (int[] o : done) clash |= x < o[0] + o[2] + 1 && o[0] < x + w + 1 && y < o[1] + o[3] + 1 && o[1] < y + h + 1;
            if (clash) continue;
            done.add(new int[]{x, y, w, h});
            int height = hall ? TALL : rnd.nextBoolean() ? H + 1 : TALL;
            for (int cx = x; cx < x + w; cx++)
                for (int cy = y; cy < y + h; cy++) {
                    room[cx][cy] = true;
                    ceil[cx][cy] = height;
                    if (cx + 1 < x + w) east[cx][cy] = true;
                    if (cy + 1 < y + h) south[cx][cy] = true;
                }
        }
    }

    public boolean isRoom(int x, int y) {
        return room[x][y];
    }

    public int height(int x, int y) {
        return ceil[x][y];
    }

    /** Steps from {@code (sx, sy)} to every cell along open passages; -1 where unreachable. */
    public int[][] distances(int sx, int sy) {
        return distances(sx, sy, -1, -1);
    }

    /** {@link #distances} that never passes through cell {@code (bx, by)} (unless it is where they start). */
    public int[][] distances(int sx, int sy, int bx, int by) {
        int[][] dist = new int[N][N];
        for (int[] r : dist) java.util.Arrays.fill(r, -1);
        ArrayDeque<int[]> q = new ArrayDeque<>();
        dist[sx][sy] = 0;
        q.add(new int[]{sx, sy});
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int nx = c[0] + DX[d], ny = c[1] + DZ[d];
                if (inside(nx, ny) && dist[nx][ny] < 0 && !(nx == bx && ny == by) && open(c[0], c[1], d)) {
                    dist[nx][ny] = dist[c[0]][c[1]] + 1;
                    q.add(new int[]{nx, ny});
                }
            }
        }
        return dist;
    }

    public boolean connected() {
        int[][] d = distances(0, 0);
        for (int[] r : d) for (int v : r) if (v < 0) return false;
        return true;
    }

    /** Steps from {@code (sx, sy)} without passing through cell {@code (bx, by)}: what is left reachable when one hunter stands there. */
    private boolean[][] reachAvoiding(int sx, int sy, int bx, int by) {
        boolean[][] seen = new boolean[N][N];
        ArrayDeque<int[]> q = new ArrayDeque<>();
        seen[sx][sy] = true;
        q.add(new int[]{sx, sy});
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int nx = c[0] + DX[d], ny = c[1] + DZ[d];
                if (inside(nx, ny) && !seen[nx][ny] && !(nx == bx && ny == by) && open(c[0], c[1], d)) {
                    seen[nx][ny] = true;
                    q.add(new int[]{nx, ny});
                }
            }
        }
        return seen;
    }

    /**
     * Opens walls until no single cell stands between {@code (ax, ay)} and {@code (bx, by)}: there are always two ways that share no cell, so one hunter standing anywhere can
     * never shut the player in or out. Call before {@link #build}.
     */
    public void twoWays(int ax, int ay, int bx, int by, RandomSource rnd) {
        for (int round = 0; round < 200; round++) {
            int[] cut = cut(ax, ay, bx, by);
            if (cut == null) return;
            int cutX = cut[0], cutY = cut[1];
            boolean[][] side = reachAvoiding(ax, ay, cutX, cutY);
            // a closed wall from the cut-off side to anywhere else but the cut cell: a second way round it
            List<int[]> walls = new ArrayList<>();
            for (int x = 0; x < N; x++)
                for (int y = 0; y < N; y++) {
                    if (!side[x][y]) continue;
                    for (int d = 0; d < 4; d++) {
                        int nx = x + DX[d], ny = y + DZ[d];
                        if (inside(nx, ny) && !side[nx][ny] && !(nx == cutX && ny == cutY) && !open(x, y, d)) walls.add(new int[]{x, y, d});
                    }
                }
            if (walls.isEmpty()) return;
            int[] w = walls.get(rnd.nextInt(walls.size()));
            set(w[0], w[1], w[2], true);
        }
    }

    /** A cell whose loss cuts {@code (ax, ay)} off from {@code (bx, by)}, or null when there is none. */
    public int[] cut(int ax, int ay, int bx, int by) {
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++) {
                if (x == ax && y == ay || x == bx && y == by) continue;
                if (!reachAvoiding(ax, ay, x, y)[bx][by]) return new int[]{x, y};
            }
        return null;
    }

    /** Open passages out of a cell. */
    public int doors(int x, int y) {
        int n = 0;
        for (int d = 0; d < 4; d++) if (open(x, y, d)) n++;
        return n;
    }

    /** The first step ({@code {x, y}} of the next cell) of a shortest way from {@code from} to {@code to}, or null when there is none or they are the same cell. */
    public int[] nextStep(int fx, int fy, int tx, int ty) {
        if (fx == tx && fy == ty) return null;
        int[][] fromTarget = distances(tx, ty);                     // walking back from the target: the neighbour that is one step nearer
        if (fromTarget[fx][fy] < 0) return null;
        for (int d = 0; d < 4; d++) {
            int nx = fx + DX[d], ny = fy + DZ[d];
            if (inside(nx, ny) && open(fx, fy, d) && fromTarget[nx][ny] == fromTarget[fx][fy] - 1) return new int[]{nx, ny};
        }
        return null;
    }

    // ---- the blocks ----

    public double cx(int x) {
        return corner.getX() + x * PITCH + 2 + 0.5;
    }

    public double cz(int y) {
        return corner.getZ() + y * PITCH + 2 + 0.5;
    }

    public int cellX(double wx) {
        return Math.max(0, Math.min(N - 1, (int) Math.floor((wx - corner.getX()) / PITCH)));
    }

    public int cellZ(double wz) {
        return Math.max(0, Math.min(N - 1, (int) Math.floor((wz - corner.getZ()) / PITCH)));
    }

    public int floorY() {
        return corner.getY();
    }

    /** The grid line past the east edge: the exit's wall. */
    public int exitWallX() {
        return corner.getX() + N * PITCH;
    }

    public int exitRow() {
        return N / 2;
    }

    public AABB bounds() {
        return new AABB(corner.getX() - 6, corner.getY() - 3, corner.getZ() - 6, corner.getX() + N * PITCH + 12, corner.getY() + TALL + 6, corner.getZ() + N * PITCH + 6);
    }

    private static BlockState wallAt(int x, int y, int z) {
        int h = (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
        int r = Math.floorMod(h >> 3, 100);
        return (r < 70 ? Blocks.DEEPSLATE_BRICKS : r < 90 ? Blocks.COBBLED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE).defaultBlockState();
    }

    private static BlockState floorAt(int x, int z) {
        int h = Math.floorMod((x * 31) ^ (z * 17), 7);
        return (h <= 3 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE).defaultBlockState();
    }

    private static void put(ServerLevel l, int x, int y, int z, BlockState s) {
        l.setBlock(new BlockPos(x, y, z), s, 2 | 16);
    }

    /** Builds the whole maze, the ceiling and the exit room (its door closed with bars). Each column rises to the tallest cell it touches; a passage's top is the lower of its two cells. */
    public void build(ServerLevel l) {
        int x0 = corner.getX(), z0 = corner.getZ(), y0 = corner.getY(), size = N * PITCH;
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int lx = 0; lx <= size; lx++)
            for (int lz = 0; lz <= size; lz++) {
                int x = x0 + lx, z = z0 + lz;
                boolean vx = lx % PITCH == 0, vz = lz % PITCH == 0;
                int gx = lx / PITCH, gz = lz / PITCH, hi = 0, lo = 99;
                boolean inRoom = false;
                for (int cx = vx ? gx - 1 : gx; cx <= gx; cx++)
                    for (int cz = vz ? gz - 1 : gz; cz <= gz; cz++) {
                        if (!inside(cx, cz)) continue;
                        hi = Math.max(hi, ceil[cx][cz]);
                        lo = Math.min(lo, ceil[cx][cz]);
                        inRoom |= room[cx][cz];
                    }
                if (hi == 0) { hi = H; lo = H; }
                put(l, x, y0, z, inRoom ? roomFloorAt(x, z) : floorAt(x, z));
                put(l, x, y0 + hi + 1, z, Blocks.DEEPSLATE_TILES.defaultBlockState());
                boolean open = vx && !vz && wallSegmentOpen(gx, gz, true) || vz && !vx && wallSegmentOpen(gx, gz, false);
                for (int dy = 1; dy <= hi; dy++) {
                    boolean solid = vx && vz || (vx || vz) && (!open || dy > lo);
                    put(l, x, y0 + dy, z, solid ? wallAt(x, y0 + dy, z) : air);
                }
            }
        for (int lx = -PLATFORM; lx <= size + PLATFORM; lx++)
            for (int lz = -PLATFORM; lz <= size + PLATFORM; lz++)
                put(l, x0 + lx, y0 + TALL + 4, z0 + lz, Blocks.DEEPSLATE_TILES.defaultBlockState());   // a flat lid far over the maze: maps read this, not the halls
        buildExitRoom(l);
        closeExit(l, true);
    }

    private static BlockState roomFloorAt(int x, int z) {
        return (Math.floorMod((x * 31) ^ (z * 17), 5) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState();
    }

    private static final int PLATFORM = 24;

    /** Is the wall segment on grid line {@code gx} (vertical wall) or {@code gz} (horizontal wall), beside cell row/column {@code g}, a passage? */
    private boolean wallSegmentOpen(int gx, int gz, boolean vertical) {
        if (vertical) {                                              // the wall between cells (gx-1, gz) and (gx, gz)
            if (gx <= 0 || gx >= N || gz >= N) return false;
            return east[gx - 1][gz];
        }
        if (gz <= 0 || gz >= N || gx >= N) return false;              // the wall between cells (gx, gz-1) and (gx, gz)
        return south[gx][gz - 1];
    }

    // ---- the exit ----

    private void buildExitRoom(ServerLevel l) {
        int bx = exitWallX(), cz = (int) Math.floor(cz(exitRow())), y0 = corner.getY();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = bx; x <= bx + 5; x++)
            for (int z = cz - 2; z <= cz + 2; z++)
                for (int dy = 0; dy <= H + 1; dy++) {
                    boolean shell = dy == 0 || dy == H + 1 || z == cz - 2 || z == cz + 2 || x == bx + 5;
                    if (x == bx && dy >= 1 && dy <= H && Math.abs(z - cz) <= 1) continue;                 // the door: closeExit
                    put(l, x, y0 + dy, z, shell ? wallAt(x, y0 + dy, z) : air);
                }
        put(l, bx + 3, y0 + H, cz, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 13));   // the one bright place: a glow to walk toward
        BlockState glow = Blocks.GLOWSTONE.defaultBlockState();
        for (int dz = -2; dz <= 2; dz++) put(l, bx, y0 + H + 1, cz + dz, glow);                      // a glowstone lintel across the doorway
        for (int dy = 1; dy <= H; dy++) { put(l, bx, y0 + dy, cz - 2, glow); put(l, bx, y0 + dy, cz + 2, glow); }   // and its two posts
        put(l, bx - 1, y0 + H, cz, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 8));
    }

    /** The exit door: iron bars while the payload is still in the maze, open once it is taken. */
    public void closeExit(ServerLevel l, boolean closed) {
        int bx = exitWallX(), cz = (int) Math.floor(cz(exitRow())), y0 = corner.getY();
        for (int dz = -1; dz <= 1; dz++)
            for (int dy = 1; dy <= H; dy++) put(l, bx, y0 + dy, cz + dz, (closed ? Blocks.IRON_BARS : Blocks.AIR).defaultBlockState());
    }

    public boolean inExit(double wx) {
        return wx >= exitWallX() + 2;
    }

    public static Block lightBlock() {
        return Blocks.LIGHT;
    }
}
