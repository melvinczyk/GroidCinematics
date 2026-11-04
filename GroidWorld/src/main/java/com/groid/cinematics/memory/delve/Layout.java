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
import java.util.List;

/**
 * Lays out a floor the way the Ancient Keep grows (docs/proposals/MEMORY_DUNGEONS.md §13): authored rooms joined doorway to doorway, never overlapping, inside
 * the run's plot. The start room goes down first, the guardian room on its main doorway, then rooms grow from every open doorway until the floor has its size;
 * the doorways left over are sealed, and passages that lead nowhere are taken off. Up and down doorways join rooms on different levels. Pure: no world, tested by LayoutTest.
 */
final class Layout {
    /** A doorway in a shape's own frame: the jigsaw's cell and the way out. {@code main}: the start room's way to the guardian. */
    record Conn(BlockPos pos, Direction facing, boolean main) {}

    /** A room as the layout sees it: its size and its doorways. */
    record Shape(String id, Vec3i size, List<Conn> conns, int weight, int max, boolean passage) {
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

    final List<Placed> rooms = new ArrayList<>();

    private Layout() {}

    /**
     * A floor: {@code rooms.get(0)} is the start, {@code rooms.get(1)} the guardian room, then about {@code size} more (fewer when the plot is full). Null when
     * the start and guardian could not be joined.
     */
    static Layout grow(Shape start, Shape guardian, List<Shape> pool, int size, BlockPos origin, BoundingBox bounds, RandomSource r) {
        Layout best = null;
        for (int tries = 0; tries < 24; tries++) {
            Layout l = new Layout();
            if (!l.attempt(start, guardian, pool, size, origin, bounds, r)) continue;
            l.pruneDeadPassages();
            if (!l.startHasAWayOn()) continue;
            if (best == null || l.rooms.size() > best.rooms.size()) best = l;
            if (l.rooms.size() >= size + 2) break;
        }
        return best;
    }

    private boolean attempt(Shape start, Shape guardian, List<Shape> pool, int size, BlockPos origin, BoundingBox bounds, RandomSource r) {
        Rotation r0 = Rotation.values()[r.nextInt(4)];
        Placed s = new Placed(start, r0, BlockPos.ZERO);
        BlockPos mid = new BlockPos((s.box.minX() + s.box.maxX()) / 2, s.box.minY(), (s.box.minZ() + s.box.maxZ()) / 2);
        s = new Placed(start, r0, origin.subtract(mid));
        rooms.add(s);
        int main = -1;
        for (int i = 0; i < start.conns().size(); i++) if (start.conns().get(i).main()) main = i;
        if (main < 0 || !join(0, main, List.of(guardian), new int[1], bounds, r, true)) return false;
        List<int[]> open = new ArrayList<>();
        for (int i = 0; i < start.conns().size(); i++) if (s.link[i] < 0) open.add(new int[]{0, i});
        int[] used = new int[pool.size()];
        List<int[]> next = new ArrayList<>();                                                  // a passage's far ends: grown from first, so no corridor is left a dead end
        while ((realRooms() < size + 2 || !next.isEmpty()) && !(open.isEmpty() && next.isEmpty())) {      // a passage left open still gets its room
            if (next.isEmpty() && realRooms() >= size + 2) break;
            int[] d = !next.isEmpty() ? next.remove(next.size() - 1) : open.remove(r.nextInt(open.size()));
            boolean fromPassage = rooms.get(d[0]).shape.passage();
            int before = rooms.size();
            if (!join(d[0], d[1], fromPassage ? roomsOnly(pool) : pool, used, bounds, r, false)) continue;
            Placed n = rooms.get(before);
            for (int i = 0; i < n.shape.conns().size(); i++) if (n.link[i] < 0) (n.shape.passage() ? next : open).add(new int[]{before, i});
        }
        return true;
    }

    /** The start's main doorway is barred until the floor is cleared: it needs another, or the player is shut in the first room. */
    private boolean startHasAWayOn() {
        Placed s = rooms.get(0);
        for (int i = 0; i < s.link.length; i++) if (s.link[i] >= 0 && !s.shape.conns().get(i).main()) return true;
        return false;
    }

    /** A passage that leads nowhere (no room fitted past it) is taken off: its doorway is sealed where it left the room behind it. */
    private void pruneDeadPassages() {
        for (boolean again = true; again; ) {
            again = false;
            for (int i = rooms.size() - 1; i >= 2; i--) {
                Placed p = rooms.get(i);
                int links = 0;
                for (int to : p.link) if (to >= 0) links++;
                if (!p.shape.passage() || links > 1) continue;
                rooms.remove(i);
                for (Placed q : rooms)
                    for (int d = 0; d < q.link.length; d++) {
                        if (q.link[d] == i) q.link[d] = -1;
                        else if (q.link[d] > i) q.link[d]--;
                    }
                again = true;
            }
        }
    }

    /** Rooms placed so far that are rooms (passages are not counted in a floor's size). */
    private int realRooms() {
        int n = 0;
        for (Placed p : rooms) if (!p.shape.passage()) n++;
        return n;
    }

    /** What a passage may lead to: rooms, never another passage straight after it. */
    private static List<Shape> roomsOnly(List<Shape> pool) {
        List<Shape> out = new ArrayList<>();
        for (Shape s : pool) out.add(s.passage() ? new Shape(s.id(), s.size(), s.conns(), 0, s.max(), true) : s);
        return out;
    }

    /** Fits a room from {@code from} onto open doorway {@code door} of room {@code at}; false when none fits (the doorway will be sealed). */
    private boolean join(int at, int door, List<Shape> from, int[] used, BoundingBox bounds, RandomSource r, boolean main) {
        Placed a = rooms.get(at);
        BlockPos pa = a.door(door);
        Direction fa = a.facing(door);
        BlockPos pb = pa.relative(fa);
        List<Object[]> fits = new ArrayList<>();                                             // {Placed, conn index, shape index, weight}
        int left = Math.max(0, used.length);
        for (int k = 0; k < from.size(); k++) {
            Shape sh = from.get(k);
            if (!main && (sh.weight() <= 0 || used[k] >= sh.max())) continue;
            for (Rotation rot : Rotation.values())
                for (int c = 0; c < sh.conns().size(); c++) {
                    Conn cn = sh.conns().get(c);
                    if (cn.main() != main || turn(cn.facing(), rot) != fa.getOpposite()) continue;
                    BlockPos o = pb.subtract(StructureTemplate.transform(cn.pos(), Mirror.NONE, rot, BlockPos.ZERO));
                    Placed p = new Placed(sh, rot, o);
                    if (!inside(bounds, p.box) || hits(p.box)) continue;
                    int w = Math.max(1, sh.weight());
                    if (!main && sh.conns().size() == 1 && rooms.size() < 4) w = Math.max(1, w / 4);           // no dead end right by the entrance
                    fits.add(new Object[]{p, c, k, w});
                }
        }
        if (fits.isEmpty()) return false;
        int total = 0;
        for (Object[] f : fits) total += (int) f[3];
        int x = r.nextInt(total);
        Object[] pick = fits.get(fits.size() - 1);
        for (Object[] f : fits) if ((x -= (int) f[3]) < 0) {
            pick = f;
            break;
        }
        Placed p = (Placed) pick[0];
        rooms.add(p);
        a.link[door] = rooms.size() - 1;
        p.link[(int) pick[1]] = at;
        if (!main) used[(int) pick[2]]++;
        return true;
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
