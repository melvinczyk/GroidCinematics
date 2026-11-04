package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A floor of a delve in the world: the rooms {@link Layout} joined, placed from their templates, the spare doorways sealed, and for every room what the run needs
 * to fight in it: where mobs may stand (the set's own markers first, Archaion's coloured concrete, then any cell reachable from its doorways), its centre, and the
 * openings of its doorways so they can be barred while it is fought.
 */
final class Floor {
    /** Archaion marks where an Archaic stands with a coloured concrete block. */
    static final Set<Block> MARKERS = Set.of(Blocks.WHITE_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.BLACK_CONCRETE, Blocks.YELLOW_CONCRETE,
            Blocks.CYAN_CONCRETE);

    /** One room of the floor. */
    static final class Chamber {
        final int idx;
        final Layout.Placed at;
        final Theme.Piece piece;
        final List<BlockPos> markers = new ArrayList<>(), low = new ArrayList<>(), high = new ArrayList<>();
        final List<List<BlockPos>> openings = new ArrayList<>();
        /** Per doorway: the floor three to six blocks inside it, where foes come in through that door ({@link Fight}). */
        final Map<Integer, List<BlockPos>> entries = new HashMap<>();
        /** The room's data markers: what it does while it is fought ({@link RoomEvents}). */
        final List<RoomEvents.Mark> events = new ArrayList<>();
        BlockPos center;
        RoomKind kind = RoomKind.COMBAT;
        Goal goal = Goal.PURGE;
        Reward reward = Reward.NONE;
        @Nullable Mutator mutator;
        /** A bonus for how the fight is won, on the door (docs/delve/OVERHAUL.md section 4). */
        Bounty bounty = Bounty.NONE;
        /** The named foe of a miniboss, guardian, optional boss or boss room: an {@link Encounters} variant id, or null (the set has none). */
        @Nullable String foe;
        boolean cleared, visited;

        Chamber(int idx, Layout.Placed at, Theme.Piece piece) {
            this.idx = idx;
            this.at = at;
            this.piece = piece;
        }

        BoundingBox box() {
            return at.box;
        }

        /** Well inside the room: past its doorways. */
        boolean holds(BlockPos feet) {
            BoundingBox b = at.box;
            return feet.getX() > b.minX() + 1 && feet.getX() < b.maxX() - 1 && feet.getZ() > b.minZ() + 1 && feet.getZ() < b.maxZ() - 1 && feet.getY() >= b.minY() && feet.getY() <= b.maxY();
        }
    }

    final Theme theme;
    final List<Chamber> rooms = new ArrayList<>();
    private final ServerLevel level;
    private final BlockState bars;

    private Floor(ServerLevel level, Theme theme) {
        this.level = level;
        this.theme = theme;
        Block b = ForgeRegistries.BLOCKS.getValue(theme.bars());
        this.bars = (b == null || b == Blocks.AIR ? Blocks.IRON_BARS : b).defaultBlockState();
    }

    /**
     * Lays out and places a floor of {@code theme} around {@code origin} (the plot's centre), or null when its rooms cannot be read. The {@code last} floor ends
     * in the set's boss room, when it has one. Each room is placed from one of its variants, drawn here.
     */
    /**
     * How far a floor may spread from its plot's centre: no room size is assumed (a boss arena is 105 across, halls 48 cubed), only that the whole floor stays
     * in its plot (memory/Plots.SPACING 384, so 40 blocks between two runs' floors) and inside the Memory dimension's height (0-256, plots at y 64: 4 to 244).
     */
    static final int REACH = 172, BELOW = 60, ABOVE = 180;

    @Nullable
    static Floor build(ServerLevel level, Theme theme, BlockPos origin, int size, boolean last, RandomSource r) {
        Floor f = new Floor(level, theme);
        Map<String, List<StructureTemplate>> tmpl = new HashMap<>();
        Map<String, Layout.Shape> shapes = new HashMap<>();
        Map<String, List<BlockState>> finals = new HashMap<>();
        for (Theme.Piece p : theme.pieces()) {
            StructureTemplate t = level.getStructureManager().get(p.template()).orElse(null);
            if (t == null) {
                GroidCinematics.LOG.warn("[delve] room {} has no template {}", p.id(), p.template());
                continue;
            }
            List<Layout.Conn> conns = new ArrayList<>();
            List<BlockState> fin = new ArrayList<>();
            for (StructureTemplate.StructureBlockInfo j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
                String pool = j.nbt() == null ? "" : j.nbt().getString("pool");
                conns.add(new Layout.Conn(j.pos(), JigsawBlock.getFrontFacing(j.state()), pool.contains("main_path")));
                fin.add(parse(j.nbt() == null ? "minecraft:air" : j.nbt().getString("final_state")));
            }
            tmpl.put(p.id(), variants(level, p, t));
            shapes.put(p.id(), new Layout.Shape(p.id(), t.getSize(), conns, p.weight(), p.max(), p.kinds().equals(java.util.List.of(RoomKind.PASSAGE))));
            finals.put(p.id(), fin);
        }
        String end = last && theme.bossRoom() != null && shapes.containsKey(theme.bossRoom()) ? theme.bossRoom() : theme.guardian();
        Layout.Shape start = shapes.get(theme.start()), guardian = shapes.get(end);
        if (start == null || guardian == null) return null;
        List<Layout.Shape> pool = new ArrayList<>();
        for (Theme.Piece p : theme.pieces())
            if (shapes.containsKey(p.id()) && !p.id().equals(theme.start()) && !p.id().equals(theme.guardian()) && !p.id().equals(theme.bossRoom())) pool.add(shapes.get(p.id()));
        BoundingBox bounds = new BoundingBox(origin.getX() - REACH, origin.getY() - BELOW, origin.getZ() - REACH, origin.getX() + REACH, origin.getY() + ABOVE, origin.getZ() + REACH);
        Layout l = Layout.grow(start, guardian, pool, size, origin, bounds, r);
        if (l == null) return null;
        for (int i = 0; i < l.rooms.size(); i++) {
            Layout.Placed p = l.rooms.get(i);
            f.rooms.add(new Chamber(i, p, theme.piece(p.shape.id())));
            StructurePlaceSettings set = new StructurePlaceSettings().setRotation(p.rot).setRotationPivot(BlockPos.ZERO).setIgnoreEntities(true);
            List<StructureTemplate> vs = tmpl.get(p.shape.id());
            StructureTemplate t = vs.get(r.nextInt(vs.size()));
            t.placeInWorld(level, p.origin, p.origin, set, r, 2);
            f.marks(f.rooms.get(i), t, p.origin, set);
            List<BlockState> fin = finals.get(p.shape.id());
            for (int d = 0; d < fin.size(); d++) level.setBlock(p.door(d), fin.get(d), 2);
        }
        BlockState seal = parse(theme.seal().toString());
        if (seal.isAir()) {                                                                     // a set's seal from a mod that is not here must not leave its doorways open on the void
            GroidCinematics.LOG.warn("[delve] set {}: seal {} is not a block here, using stone bricks", theme.id(), theme.seal());
            seal = Blocks.STONE_BRICKS.defaultBlockState();
        }
        for (Chamber c : f.rooms) {
            for (int d = 0; d < c.at.shape.conns().size(); d++) {
                List<BlockPos> open = f.opening(c.at.door(d), c.at.facing(d), c.box());
                c.openings.add(open);
                if (c.at.link[d] < 0) for (BlockPos q : open) level.setBlock(q, seal, 2);
            }
        }
        for (Chamber c : f.rooms) {
            f.survey(c);
            if (c.low.isEmpty()) GroidCinematics.LOG.warn("[delve] room {} ({}) has nowhere to stand", c.idx, c.piece == null ? "?" : c.piece.id());
        }
        f.checkDoors();
        return f;
    }

    /** Dev: one room of the set alone at {@code origin}, unrotated, every doorway open; {@code id#n} places its variant n (0 is the room's own template). */
    @Nullable
    static Floor single(ServerLevel level, Theme theme, String id, BlockPos origin, RandomSource r) {
        int v = id.contains("#") ? Integer.parseInt(id.substring(id.indexOf('#') + 1)) : 0;
        if (id.contains("#")) id = id.substring(0, id.indexOf('#'));
        Theme.Piece p = theme.piece(id);
        StructureTemplate t = p == null ? null : level.getStructureManager().get(p.template()).orElse(null);
        if (t == null) return null;
        List<StructureTemplate> vs = variants(level, p, t);
        t = vs.get(Math.min(v, vs.size() - 1));
        Floor f = new Floor(level, theme);
        List<Layout.Conn> conns = new ArrayList<>();
        for (StructureTemplate.StructureBlockInfo j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW))
            conns.add(new Layout.Conn(j.pos(), JigsawBlock.getFrontFacing(j.state()), false));
        Layout.Placed at = new Layout.Placed(new Layout.Shape(id, t.getSize(), conns, 1, 1), net.minecraft.world.level.block.Rotation.NONE, origin);
        Chamber c = new Chamber(0, at, p);
        f.rooms.add(c);
        StructurePlaceSettings set = new StructurePlaceSettings().setIgnoreEntities(true);
        t.placeInWorld(level, origin, origin, set, r, 2);
        f.marks(c, t, origin, set);
        for (int d = 0; d < conns.size(); d++) level.setBlock(at.door(d), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
        return f;
    }

    /** Takes a placed room's markers out of the world: where its mobs stand (coloured concrete) and its events (data structure blocks, their {@code base} put back). */
    private void marks(Chamber c, StructureTemplate t, BlockPos origin, StructurePlaceSettings set) {
        for (Block m : MARKERS)
            for (StructureTemplate.StructureBlockInfo info : t.filterBlocks(origin, set, m)) {
                c.markers.add(info.pos());
                level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), 2);
            }
        for (StructureTemplate.StructureBlockInfo info : t.filterBlocks(origin, set, Blocks.STRUCTURE_BLOCK)) {
            RoomEvents.Mark m = info.nbt() == null ? null : RoomEvents.parse(info.nbt().getString("metadata"), info.pos());
            level.setBlock(info.pos(), m == null ? Blocks.AIR.defaultBlockState() : RoomEvents.state(m.s("base", "minecraft:air")), 2);
            if (m != null) c.events.add(m);
        }
    }

    /** A room's template and its variants that match it (same size, same doorways); a variant that does not is left out, with a warning. */
    private static List<StructureTemplate> variants(ServerLevel level, Theme.Piece p, StructureTemplate t) {
        List<StructureTemplate> out = new ArrayList<>(List.of(t));
        List<BlockPos> doors = new ArrayList<>();
        for (StructureTemplate.StructureBlockInfo j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) doors.add(j.pos());
        for (ResourceLocation id : p.variants()) {
            StructureTemplate v = level.getStructureManager().get(id).orElse(null);
            List<BlockPos> vd = new ArrayList<>();
            if (v != null) for (StructureTemplate.StructureBlockInfo j : v.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) vd.add(j.pos());
            if (v == null || !v.getSize().equals(t.getSize()) || !vd.equals(doors)) GroidCinematics.LOG.warn("[delve] room {}: variant {} is missing or does not match it", p.id(), id);
            else out.add(v);
        }
        return out;
    }

    private static BlockState parse(String spec) {
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), spec, false).blockState();
        } catch (Exception e) {
            return Blocks.AIR.defaultBlockState();
        }
    }

    /** The largest hole a doorway may be: past this it is an open wall ({@code tools/door_audit.py} fails such a room), and only the doorway proper is closed. */
    private static final int MAX_HOLE = 64;

    /** The open cells of a doorway: the whole hole in the room's face above the jigsaw, however big its builder made it, or the hole in its floor or roof. */
    private List<BlockPos> opening(BlockPos jig, Direction facing, BoundingBox box) {
        List<BlockPos> out = new ArrayList<>();
        if (facing.getAxis().isHorizontal()) {
            Direction side = facing.getClockWise();
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> q = new ArrayDeque<>();
            q.add(jig.above());
            while (!q.isEmpty() && out.size() <= MAX_HOLE) {
                BlockPos c = q.poll();
                if (c.getY() <= jig.getY() || !box.isInside(c) || !seen.add(c) || solid(c)) continue;
                out.add(c);
                q.add(c.above());
                q.add(c.below());
                q.add(c.relative(side));
                q.add(c.relative(side.getOpposite()));
            }
            if (out.size() > MAX_HOLE) {
                out.clear();
                for (int up = 1; up <= 4; up++)
                    for (int s = -2; s <= 2; s++) {
                        BlockPos c = jig.above(up).relative(side, s);
                        if (!solid(c)) out.add(c);
                    }
            }
        } else {
            for (int a = -3; a <= 3; a++)
                for (int b = -3; b <= 3; b++) {
                    BlockPos q = jig.offset(a, 0, b);
                    if (!solid(q)) out.add(q);
                }
        }
        return out;
    }

    /** The placed floor, read back: every joined doorway has a sill and head room on both sides, every spare one is closed. Names what is wrong in the log. */
    private void checkDoors() {
        int joined = 0, sealed = 0, bad = 0;
        for (Chamber c : rooms)
            for (int d = 0; d < c.openings.size(); d++) {
                if (c.at.facing(d).getAxis().isVertical()) continue;
                BlockPos at = c.at.door(d);
                boolean ok;
                if (c.at.link[d] >= 0) {
                    joined++;
                    ok = solid(at) && !solid(at.above()) && !solid(at.above(2));
                } else {
                    sealed++;
                    ok = true;
                    for (BlockPos q : c.openings.get(d)) if (!solid(q)) ok = false;
                }
                if (!ok) {
                    bad++;
                    GroidCinematics.LOG.warn("[delve] door {} of room {} ({}) at {} is wrong ({})", d, c.idx, c.piece == null ? "?" : c.piece.id(), at, c.at.link[d] >= 0 ? "no way through" : "not sealed");
                }
            }
        GroidCinematics.LOG.info("[delve] floor of {} rooms ({}): {} doors joined, {} sealed, {} wrong", rooms.size(), theme.id(), joined, sealed, bad);
    }

    /** Where mobs can stand: every cell walked to from the room's doorways (steps, drops, ladders), split into ground and high ground. */
    private void survey(Chamber c) {
        BoundingBox b = c.box();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        for (int d = 0; d < c.at.shape.conns().size(); d++) {
            if (c.at.link[d] < 0 || c.at.facing(d).getAxis().isVertical()) continue;
            BlockPos s = c.at.door(d).above();                                                  // the doorway itself: its floor is the jigsaw's final block
            if (seen.add(s)) q.add(s);
        }
        if (q.isEmpty())
            for (BlockPos m : c.markers) if (stand(m) && seen.add(m.immutable())) q.add(m.immutable());
        while (!q.isEmpty() && seen.size() < 160000) {                                         // a 105-wide arena's floor alone is over 8000 cells
            BlockPos at = q.poll();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = at.relative(d);
                if (!b.isInside(n)) continue;
                BlockPos to = null;
                if (!solid(at.above(2)) && stand(n.above())) to = n.above();
                else if (stand(n)) to = n;
                else if (!solid(n) && !solid(n.above()))
                    for (int dy = 1; dy <= 12 && to == null; dy++) {
                        if (stand(n.below(dy))) to = n.below(dy);
                        else if (solid(n.below(dy))) break;
                    }
                if (to != null && seen.add(to)) q.add(to);
            }
            if (level.getBlockState(at).is(BlockTags.CLIMBABLE) || level.getBlockState(at.above()).is(BlockTags.CLIMBABLE))
                for (int dy = 1; dy <= 24; dy++) {
                    BlockPos up = at.above(dy);
                    if (!b.isInside(up) || solid(up)) break;
                    if (stand(up) && seen.add(up)) q.add(up);
                }
            for (int dy = 1; dy <= 24 && level.getBlockState(at.below(dy)).is(BlockTags.CLIMBABLE); dy++) {           // and down the same ladder
                if (stand(at.below(dy)) && seen.add(at.below(dy))) q.add(at.below(dy));
                if (stand(at.below(dy + 1)) && seen.add(at.below(dy + 1))) q.add(at.below(dy + 1));
            }
        }
        int minY = Integer.MAX_VALUE;
        for (BlockPos p : seen) minY = Math.min(minY, p.getY());
        double cx = (b.minX() + b.maxX()) / 2.0, cz = (b.minZ() + b.maxZ()) / 2.0, best = Double.MAX_VALUE;
        for (BlockPos p : seen) {
            boolean nearDoor = false;
            for (int d = 0; d < c.at.shape.conns().size(); d++) {
                double dd = p.distSqr(c.at.door(d));
                if (dd < 36) nearDoor = true;
                if (dd >= 9 && dd < 36 && c.at.link[d] >= 0 && c.at.facing(d).getAxis().isHorizontal() && Math.abs(p.getY() - c.at.door(d).getY() - 1) <= 2)
                    c.entries.computeIfAbsent(d, k -> new ArrayList<>()).add(p);
            }
            if (!nearDoor) (p.getY() >= minY + 4 ? c.high : c.low).add(p);
            double dist = (p.getX() - cx) * (p.getX() - cx) + (p.getZ() - cz) * (p.getZ() - cz) + (p.getY() - minY) * 6.0;
            if (dist < best) {
                best = dist;
                c.center = p;
            }
        }
        if (c.center == null) c.center = BlockPos.containing((b.minX() + b.maxX()) / 2.0, b.minY() + 1, (b.minZ() + b.maxZ()) / 2.0);
        if (c.low.isEmpty()) c.low.addAll(c.high);
    }

    private boolean solid(BlockPos p) {
        return !level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getFluidState(p).isEmpty();
    }

    private boolean stand(BlockPos p) {
        BlockState below = level.getBlockState(p.below());
        return !solid(p) && !solid(p.above()) && level.getFluidState(p.below()).isEmpty() && !below.getCollisionShape(level, p.below()).isEmpty()
                && !below.is(Blocks.LAVA) && !below.is(Blocks.MAGMA_BLOCK);
    }

    // ---- the run's hooks ----

    @Nullable
    Chamber at(BlockPos feet) {
        for (Chamber c : rooms) if (c.holds(feet)) return c;
        return null;
    }

    /** Bars every doorway of {@code c} (the start room's main doorway stays barred until the floor is cleared). */
    void lock(Chamber c) {
        for (int d = 0; d < c.openings.size(); d++) if (c.at.link[d] >= 0) bar(c, d, true);
    }

    void unlock(Chamber c) {
        for (int d = 0; d < c.openings.size(); d++) if (c.at.link[d] >= 0 && !(c.idx == 0 && c.at.link[d] == 1 && !gateOpen)) bar(c, d, false);
    }

    private boolean gateOpen;

    /** The start room's way to the guardian: barred until every fight room is cleared. */
    void gate(boolean open) {
        gateOpen = open;
        Chamber s = rooms.get(0);
        for (int d = 0; d < s.openings.size(); d++) if (s.at.link[d] == 1) bar(s, d, !open);
    }

    private void bar(Chamber c, int d, boolean shut) {
        for (BlockPos q : c.openings.get(d)) level.setBlock(q, shut ? bars : Blocks.AIR.defaultBlockState(), 3);
    }

    /** The doorway of {@code from} that leads to {@code to}: where to put its sign. */
    @Nullable
    BlockPos sign(Chamber from, Chamber to) {
        for (int d = 0; d < from.openings.size(); d++)
            if (from.at.link[d] == to.idx) return from.at.door(d).above(4).relative(from.at.facing(d).getOpposite(), 1);
        return null;
    }

    int minY() {
        int m = Integer.MAX_VALUE;
        for (Chamber c : rooms) m = Math.min(m, c.box().minY());
        return m;
    }

    /** Every block and non-player entity of the floor, gone. */
    void clear() {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (Chamber c : rooms) {
            BoundingBox b = c.box();
            for (int x = b.minX(); x <= b.maxX(); x++)
                for (int z = b.minZ(); z <= b.maxZ(); z++)
                    for (int y = b.minY(); y <= b.maxY(); y++) {
                        q.set(x, y, z);
                        if (!level.getBlockState(q).isAir()) level.setBlock(q, air, 2 | 16);
                    }
            AABB box = AABB.of(b).inflate(2);
            for (Entity e : level.getEntities((Entity) null, box, x -> !(x instanceof Player))) e.discard();
        }
    }
}
