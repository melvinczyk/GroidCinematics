package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Lays out a floor as a place to walk through (docs/delve/FLOW.md): a {@link Flow.Script} says what comes in what order, and this finds rooms for it. A spine runs
 * from the entrance to the end room, its main rooms joined by chains of connectors, searched with backtracking so the end arena always fits. Then side branches
 * grow from the spine's spare doorways (a detour, a shrine, an optional boss's dead end), and a few long corridors of the set's own stone close loops between
 * spare doorways. What is left is sealed. Rooms never overlap and stay inside the plot. Pure: no world, tested by LayoutTest and DelveFloorsTest.
 */
final class Layout {
    /** A doorway in a shape's own frame: the jigsaw's cell and the way out. {@code main}: the end room's way in. */
    record Conn(BlockPos pos, Direction facing, boolean main) {}

    /**
     * A room as the layout sees it: its size, doorways, what it may be used for and what it can hold ({@code clear}: the side of its largest open square of floor).
     */
    record Shape(String id, Vec3i size, List<Conn> conns, int weight, int max, boolean passage, Set<RoomKind> kinds, int clear) {
        Shape(String id, Vec3i size, List<Conn> conns, int weight, int max, boolean passage) {
            this(id, size, conns, weight, max, passage, Set.of(RoomKind.COMBAT), 0);
        }

        Shape(String id, Vec3i size, List<Conn> conns, int weight, int max) {
            this(id, size, conns, weight, max, false);
        }
    }

    /** A room on the floor. Door {@code i} is {@code shape.conns().get(i)} in the world; {@code link[i]} is the room behind it, or -1 when it is sealed. */
    static final class Placed {
        final Shape shape;
        final Rotation rot;
        final BlockPos origin;
        final BoundingBox box;
        final int[] link;
        /** Its place along the spine (0 the entrance), or -1 on a branch. */
        int order = -1;

        Placed(Shape shape, Rotation rot, BlockPos origin) {
            this.shape = shape;
            this.rot = rot;
            this.origin = origin;
            this.box = box(shape.size(), rot, origin);
            this.link = new int[shape.conns().size()];
            java.util.Arrays.fill(link, -1);
        }

        BlockPos door(int i) {
            return origin.offset(StructureTemplate.transform(shape.conns().get(i).pos(), Mirror.NONE, rot, BlockPos.ZERO));
        }

        Direction facing(int i) {
            return turn(shape.conns().get(i).facing(), rot);
        }
    }

    /** A loop's corridor: the floor cells walked from one doorway to another, in order (a change of height is a stair), and the boxes it takes up. */
    record Stitch(List<BlockPos> path, List<BoundingBox> boxes) {}

    /** A loop joins rooms at most this many stops apart: another way round, never a short cut past most of the floor. */
    static final int LOOP_REACH = 6;

    /** How wide a stitched corridor is, each side of its middle: walkway then wall. */
    static final int STITCH_HALF = 2, STITCH_WALL = 3, STITCH_HEAD = 4;
    /** How many tries the spine's search may spend before the script is shortened. */
    private static final int BUDGET = 1500;

    final List<Placed> rooms = new ArrayList<>();
    final List<Stitch> stitches = new ArrayList<>();
    private final BoundingBox bounds;
    private final RandomSource r;
    private int spent;

    private Layout(BoundingBox bounds, RandomSource r) {
        this.bounds = bounds;
        this.r = r;
    }

    /**
     * A floor: {@code rooms.get(0)} is the entrance, {@code rooms.get(1)} the end room, the spine between them in {@link Placed#order}, then the branches. A script
     * that cannot be fitted is shortened beat by beat, never its end room; null when not even the end room could be joined.
     */
    static Layout flow(Shape start, Shape end, List<Shape> pool, Flow.Script script, BlockPos origin, BoundingBox bounds, RandomSource r) {
        List<Flow.Beat> beats = new ArrayList<>(script.beats());
        int shortened = 0;
        while (true) {
            for (int tries = 0; tries < 2; tries++) {
                Layout l = new Layout(bounds, r);
                if (!l.spine(start, end, pool, beats, script, origin)) continue;
                l.branches(pool, script);
                l.loops(script.loops());
                l.endToSecond();
                return l;
            }
            if (beats.isEmpty()) return null;
            List<Integer> plain = new ArrayList<>();                                                 // a huge room is the last thing a floor gives up:
            for (int i = 0; i < beats.size(); i++) if (beats.get(i) != Flow.Beat.GRAND) plain.add(i); // plain beats go first, then a grand beat
            if (++shortened > 3 && plain.size() < beats.size()) beats.set(beats.indexOf(Flow.Beat.GRAND), Flow.Beat.HALL);   // becomes a mere hall
            else if (!plain.isEmpty()) beats.remove((int) plain.get(r.nextInt(plain.size())));
            else beats.remove(r.nextInt(beats.size()));
        }
    }

    // ---- the spine ----

    private record Step(Flow.Beat beat, boolean link, boolean isEnd, boolean optional) {}

    private boolean spine(Shape start, Shape end, List<Shape> pool, List<Flow.Beat> beats, Flow.Script script, BlockPos origin) {
        Rotation r0 = Rotation.values()[r.nextInt(4)];
        Placed s = new Placed(start, r0, BlockPos.ZERO);
        BlockPos mid = new BlockPos((s.box.minX() + s.box.maxX()) / 2, s.box.minY(), (s.box.minZ() + s.box.maxZ()) / 2);
        s = new Placed(start, r0, origin.subtract(mid));
        s.order = 0;
        rooms.add(s);
        List<Step> steps = new ArrayList<>();
        for (Flow.Beat b : beats) {
            links(steps, script);
            steps.add(new Step(b, false, false, false));
        }
        links(steps, script);
        steps.add(new Step(null, false, true, false));
        int[] used = new int[pool.size()];
        spent = 0;
        for (int door : exits(0, -1)) if (walk(steps, 0, 0, door, end, pool, used, 1)) return true;
        return false;
    }

    private void links(List<Step> steps, Flow.Script script) {
        int n = script.linkMin() + (script.linkMax() > script.linkMin() ? r.nextInt(script.linkMax() - script.linkMin() + 1) : 0);
        for (int i = 0; i < n; i++) steps.add(new Step(null, true, false, true));
    }

    /** Places {@code steps[i]} on {@code door} of room {@code at}, then the rest; undoes it all and answers false when the rest cannot be fitted. */
    private boolean walk(List<Step> steps, int i, int at, int door, Shape end, List<Shape> pool, int[] used, int order) {
        Step s = steps.get(i);
        List<Shape> from = s.isEnd() ? List.of(end) : pool;
        List<Fit> fits = fits(at, door, from, used, s);
        Collections.shuffle(fits, new java.util.Random(r.nextLong()));
        fits.sort((a, b) -> Integer.compare(b.rank(r), a.rank(r)));
        int tried = 0;
        for (Fit f : fits) {
            if (++spent > BUDGET || ++tried > 4) break;
            int idx = place(at, door, f, used, from == pool);
            f.p.order = order;
            if (s.isEnd()) return true;
            for (int next : exits(idx, f.conn)) {
                if (walk(steps, i + 1, idx, next, end, pool, used, order + 1)) return true;
                if (spent > BUDGET) break;
            }
            unplace(at, door, f, used, from == pool);
        }
        return s.optional() && spent <= BUDGET && walk(steps, i + 1, at, door, end, pool, used, order);       // no connector fits here: the next room meets the door
    }

    /** A placement that may be made, and what it weighs. */
    private static final class Fit {
        final Placed p;
        final int conn, shape, weight;

        Fit(Placed p, int conn, int shape, int weight) {
            this.p = p;
            this.conn = conn;
            this.shape = shape;
            this.weight = weight;
        }

        /** A weighted draw (the larger the luckier), drawn once per sort call. */
        int rank(RandomSource r) {
            return order == Integer.MIN_VALUE ? order = r.nextInt(1 + weight * 16) : order;
        }

        private int order = Integer.MIN_VALUE;
    }

    private List<Fit> fits(int at, int door, List<Shape> from, int[] used, Step s) {
        Placed a = rooms.get(at);
        Predicate<Shape> ok = s.isEnd() ? x -> true : s.link() ? Shape::passage : Flow.accepts(s.beat());
        return fits(a, door, from, used, ok, s.isEnd(), !s.isEnd());
    }

    /** {@code needExit}: a room on the way on needs a second doorway. */
    private List<Fit> fits(Placed a, int door, List<Shape> from, int[] used, Predicate<Shape> ok, boolean end, boolean needExit) {
        BlockPos pb = a.door(door).relative(a.facing(door));
        Direction into = a.facing(door).getOpposite();
        String last = a.shape.id();
        List<Fit> out = new ArrayList<>();
        for (int k = 0; k < from.size(); k++) {
            Shape sh = from.get(k);
            if (!ok.test(sh) || !end && (sh.weight() <= 0 || used[k] >= sh.max() || sh.id().equals(last))) continue;
            if (needExit && sh.conns().size() < 2) continue;
            boolean hasMain = end && sh.conns().stream().anyMatch(Conn::main);
            for (Rotation rot : Rotation.values())
                for (int c = 0; c < sh.conns().size(); c++) {
                    Conn cn = sh.conns().get(c);
                    if (hasMain && !cn.main() || turn(cn.facing(), rot) != into) continue;
                    Placed p = new Placed(sh, rot, pb.subtract(StructureTemplate.transform(cn.pos(), Mirror.NONE, rot, BlockPos.ZERO)));
                    if (!inside(bounds, p.box) || hits(p.box)) continue;
                    out.add(new Fit(p, c, k, Math.max(1, sh.weight())));
                }
        }
        return out;
    }

    private int place(int at, int door, Fit f, int[] used, boolean counted) {
        rooms.add(f.p);
        int idx = rooms.size() - 1;
        rooms.get(at).link[door] = idx;
        f.p.link[f.conn] = at;
        if (counted) used[f.shape]++;
        return idx;
    }

    private void unplace(int at, int door, Fit f, int[] used, boolean counted) {
        int idx = rooms.indexOf(f.p);
        while (rooms.size() > idx) rooms.remove(rooms.size() - 1);
        rooms.get(at).link[door] = -1;
        if (counted) used[f.shape]--;
    }

    /** A room's doorways to go on by, the ones with open ground ahead first. */
    private List<Integer> exits(int idx, int skip) {
        Placed p = rooms.get(idx);
        List<Integer> out = new ArrayList<>();
        for (int d = 0; d < p.link.length; d++) if (d != skip && p.link[d] < 0) out.add(d);
        Collections.shuffle(out, new java.util.Random(r.nextLong()));
        out.sort((a, b) -> Integer.compare(room(p, b), room(p, a)));
        return out;
    }

    /** How far the ground ahead of a doorway is free, to a limit: it steers the spine out of corners. */
    private int room(Placed p, int d) {
        BlockPos at = p.door(d);
        Direction f = p.facing(d);
        for (int far = 16; far <= 64; far += 16) {
            BlockPos c = at.relative(f, far);
            BoundingBox b = new BoundingBox(c.getX() - 8, c.getY() - 2, c.getZ() - 8, c.getX() + 8, c.getY() + 6, c.getZ() + 8);
            if (!inside(bounds, b) || hits(b)) return far;
        }
        return 80;
    }

    // ---- branches ----

    private void branches(List<Shape> pool, Flow.Script script) {
        int[] used = new int[pool.size()];
        for (Placed p : rooms)
            for (int k = 0; k < pool.size(); k++) if (pool.get(k).id().equals(p.shape.id())) used[k]++;
        List<int[]> open = new ArrayList<>();
        int endIdx = rooms.size() - 1;
        for (int i = 0; i < rooms.size(); i++) {
            if (i == endIdx) continue;
            Placed p = rooms.get(i);
            for (int d = 0; d < p.link.length; d++) if (p.link[d] < 0) open.add(new int[]{i, d});
        }
        Collections.shuffle(open, new java.util.Random(r.nextLong()));
        if (pool.stream().anyMatch(s -> s.kinds().contains(RoomKind.SMITH))) {                      // the blacksmith's shop: a side path of its own, found by whoever looks (docs/delve/ROGUELIKE.md)
            List<int[]> trySmith = new ArrayList<>(open);
            if (branch(trySmith, pool, used, script, s -> s.kinds().contains(RoomKind.SMITH))) open = trySmith;
        }
        if (script.nemesis()) {                                                                     // a door that cannot take the arena may still take a side room
            List<int[]> tryArena = new ArrayList<>(open);
            if (branch(tryArena, pool, used, script, s -> s.kinds().contains(RoomKind.NEMESIS))) open = tryArena;
        }
        for (int n = 0; n < script.branches() && !open.isEmpty(); ) {
            if (branch(open, pool, used, script, Flow::side)) n++;
        }
    }

    /** One side path from the next open doorway that can take it: maybe a connector or two, then a room that {@code end} accepts. */
    private boolean branch(List<int[]> open, List<Shape> pool, int[] used, Flow.Script script, Predicate<Shape> end) {
        for (int i = 0; i < open.size(); i++) {
            int[] d = open.get(i);
            int before = rooms.size();
            int at = d[0], door = d[1];
            int chain = r.nextInt(script.branchLink() + 1);
            boolean ok = true;
            for (int k = 0; k < chain && ok; k++) {
                Fit f = pick(fits(rooms.get(at), door, pool, used, Shape::passage, false, true));
                if (f == null) break;
                int idx = place(at, door, f, used, true);
                int exit = -1;
                for (int e : exits(idx, f.conn)) {
                    exit = e;
                    break;
                }
                if (exit < 0) ok = false;
                at = idx;
                door = exit;
            }
            Fit f = ok ? pick(fits(rooms.get(at), door, pool, used, end, false, false)) : null;
            if (f == null) {
                while (rooms.size() > before) {                                                     // the connectors with no room past them come off
                    Placed gone = rooms.remove(rooms.size() - 1);
                    for (int k = 0; k < pool.size(); k++) if (pool.get(k).id().equals(gone.shape.id())) used[k]--;
                }
                rooms.get(d[0]).link[d[1]] = -1;
                open.remove(i--);
                continue;
            }
            int idx = place(at, door, f, used, true);
            open.remove(i);
            for (int e = 0; e < f.p.link.length; e++) if (f.p.link[e] < 0 && r.nextInt(3) == 0) open.add(new int[]{idx, e});     // sometimes a branch goes on
            return true;
        }
        return false;
    }

    private Fit pick(List<Fit> fits) {
        if (fits.isEmpty()) return null;
        int total = 0;
        for (Fit f : fits) total += f.weight;
        int x = r.nextInt(total);
        for (Fit f : fits) if ((x -= f.weight) < 0) return f;
        return fits.get(fits.size() - 1);
    }

    // ---- loops ----

    /** Joins spare doorways of two different rooms with a corridor, when one can run between them through open ground: another way round. */
    private void loops(int want) {
        if (want <= 0) return;
        int[] along = along();
        List<int[]> open = new ArrayList<>();
        int endIdx = spineEnd();
        for (int i = 0; i < rooms.size(); i++) {
            Placed p = rooms.get(i);
            if (i == endIdx || p.order < 0 && !p.shape.passage() && p.shape.conns().size() < 2) continue;
            for (int d = 0; d < p.link.length; d++) if (p.link[d] < 0 && p.facing(d).getAxis().isHorizontal()) open.add(new int[]{i, d});
        }
        Collections.shuffle(open, new java.util.Random(r.nextLong()));
        int made = 0;
        for (int a = 0; a < open.size() && made < want; a++)
            for (int b = a + 1; b < open.size(); b++) {
                int[] x = open.get(a), y = open.get(b);
                if (x[0] == y[0] || rooms.get(x[0]).link[x[1]] >= 0 || rooms.get(y[0]).link[y[1]] >= 0 || linked(x[0], y[0]) || Math.abs(along[x[0]] - along[y[0]]) > LOOP_REACH) continue;
                Stitch st = route(rooms.get(x[0]), x[1], rooms.get(y[0]), y[1]);
                if (st == null) continue;
                stitches.add(st);
                rooms.get(x[0]).link[x[1]] = y[0];
                rooms.get(y[0]).link[y[1]] = x[0];
                made++;
                break;
            }
    }

    /** How far along the way each room comes: a spine room's own stop, a branch room's the stop it grows from. */
    private int[] along() {
        int[] at = new int[rooms.size()];
        java.util.Arrays.fill(at, -1);
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>();
        for (int i = 0; i < rooms.size(); i++)
            if (rooms.get(i).order >= 0) {
                at[i] = rooms.get(i).order;
                q.add(i);
            }
        while (!q.isEmpty()) {
            int i = q.poll();
            for (int to : rooms.get(i).link)
                if (to >= 0 && at[to] < 0) {
                    at[to] = at[i];
                    q.add(to);
                }
        }
        return at;
    }

    private boolean linked(int a, int b) {
        for (int to : rooms.get(a).link) if (to == b) return true;
        return false;
    }

    private int spineEnd() {
        int best = 0;
        for (int i = 0; i < rooms.size(); i++) if (rooms.get(i).order > rooms.get(best).order) best = i;
        return best;
    }

    /** A corridor from one doorway to another: straight on, with a jog, or round one corner; level or with a flight in its longest run. Null when none runs clear. */
    private Stitch route(Placed pa, int da, Placed pb, int db) {
        Direction fa = pa.facing(da), fb = pb.facing(db);
        BlockPos sa = pa.door(da).relative(fa), sb = pb.door(db).relative(fb);
        List<int[]> runs = new ArrayList<>();                                                       // {direction 2D index, length}
        int dx = sb.getX() - sa.getX(), dz = sb.getZ() - sa.getZ();
        int along = dx * fa.getStepX() + dz * fa.getStepZ();
        Direction side = fa.getClockWise();
        int across = dx * side.getStepX() + dz * side.getStepZ();
        List<Direction> dirs = new ArrayList<>();
        List<Integer> lens = new ArrayList<>();
        if (fb == fa.getOpposite()) {
            if (along < 2) return null;
            if (across == 0) {
                dirs.add(fa);
                lens.add(along);
            } else {
                int m = Math.max(4, along / 2);
                if (along - m < 4) return null;
                dirs.add(fa);
                lens.add(m);
                dirs.add(across > 0 ? side : side.getOpposite());
                lens.add(Math.abs(across));
                dirs.add(fa);
                lens.add(along - m);
            }
        } else if (fb.getAxis() != fa.getAxis()) {
            if (along < 4 || across == 0) return null;
            Direction turn = across > 0 ? side : side.getOpposite();
            if (turn != fb.getOpposite()) return null;
            dirs.add(fa);
            lens.add(along);
            dirs.add(turn);
            lens.add(Math.abs(across));
        } else {
            return null;
        }
        int total = lens.stream().mapToInt(Integer::intValue).sum();
        if (total < 8 || total > 90) return null;
        int rise = sb.getY() - sa.getY();
        int longest = 0;
        for (int i = 0; i < lens.size(); i++) if (lens.get(i) > lens.get(longest)) longest = i;
        if (Math.abs(rise) > lens.get(longest) - 2) return null;
        // walk it: the height changes one a cell, halfway along the longest run
        List<BlockPos> path = new ArrayList<>();
        BlockPos c = sa;
        path.add(c);
        int left = rise;
        for (int i = 0; i < dirs.size(); i++) {
            int lead = i == longest ? (lens.get(i) - Math.abs(rise)) / 2 : Integer.MAX_VALUE;
            for (int k = 0; k < lens.get(i); k++) {
                c = c.relative(dirs.get(i));
                if (k >= lead && left != 0) {
                    c = c.above(Integer.signum(left));
                    left -= Integer.signum(left);
                }
                path.add(c);
            }
        }
        if (!c.equals(sb)) return null;
        List<BoundingBox> boxes = new ArrayList<>();
        int w = STITCH_WALL;
        for (int i = 0, at = 0; i < dirs.size(); i++) {
            BlockPos a = path.get(at), b = path.get(at + lens.get(i));
            at += lens.get(i);
            boolean alongX = dirs.get(i).getAxis() == Direction.Axis.X;
            boolean first = i == 0, last = i == dirs.size() - 1;
            int ax = Math.min(a.getX(), b.getX()) - (alongX ? 0 : w), bx = Math.max(a.getX(), b.getX()) + (alongX ? 0 : w);
            int az = Math.min(a.getZ(), b.getZ()) - (alongX ? w : 0), bz = Math.max(a.getZ(), b.getZ()) + (alongX ? w : 0);
            if (!first || !last) {                                                                  // a corner's outer wall
                if (alongX) {
                    if (!first) {
                        if (dirs.get(i).getStepX() > 0) ax -= w;
                        else bx += w;
                    }
                    if (!last) {
                        if (dirs.get(i).getStepX() > 0) bx += w;
                        else ax -= w;
                    }
                } else {
                    if (!first) {
                        if (dirs.get(i).getStepZ() > 0) az -= w;
                        else bz += w;
                    }
                    if (!last) {
                        if (dirs.get(i).getStepZ() > 0) bz += w;
                        else az -= w;
                    }
                }
            }
            BoundingBox box = new BoundingBox(ax, Math.min(a.getY(), b.getY()) - 1, az, bx, Math.max(a.getY(), b.getY()) + STITCH_HEAD + 1, bz);
            if (!inside(bounds, box) || hits(box)) return null;
            for (Stitch s : stitches) for (BoundingBox o : s.boxes()) if (o.intersects(box)) return null;
            boxes.add(box);
        }
        return new Stitch(path, boxes);
    }

    /** The end room to index 1, as the run expects. */
    private void endToSecond() {
        int e = spineEnd();
        if (e == 1) return;
        Placed end = rooms.remove(e);
        rooms.add(1, end);
        for (Placed p : rooms)
            for (int d = 0; d < p.link.length; d++) {
                int t = p.link[d];
                if (t < 0) continue;
                p.link[d] = t == e ? 1 : t >= 1 && t < e ? t + 1 : t;
            }
    }

    private boolean hits(BoundingBox b) {
        for (Placed p : rooms) if (p.box.intersects(b)) return true;
        return false;
    }

    private static boolean inside(BoundingBox outer, BoundingBox b) {
        return b.minX() >= outer.minX() && b.maxX() <= outer.maxX() && b.minY() >= outer.minY() && b.maxY() <= outer.maxY() && b.minZ() >= outer.minZ() && b.maxZ() <= outer.maxZ();
    }

    static Direction turn(Direction d, Rotation r) {
        return d.getAxis().isVertical() ? d : r.rotate(d);
    }

    static BoundingBox box(Vec3i size, Rotation rot, BlockPos origin) {
        BlockPos a = StructureTemplate.transform(BlockPos.ZERO, Mirror.NONE, rot, BlockPos.ZERO), b = StructureTemplate.transform(
                new BlockPos(size.getX() - 1, size.getY() - 1, size.getZ() - 1), Mirror.NONE, rot, BlockPos.ZERO);
        return BoundingBox.fromCorners(origin.offset(a), origin.offset(b));
    }
}
