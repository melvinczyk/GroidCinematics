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
import net.minecraft.world.level.block.Mirror;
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
        /** The foe's form (docs/delve/ENCOUNTERS.md, "Forms"), or null: it fights as it is. */
        @Nullable String form;
        /** How long the end fight of this floor runs against the run's pace (Delve.fightLength): 1 is a final of Descent 1. */
        double lenMult = 1;
        boolean cleared, visited, visitedHazards;
        /** Left calm on purpose (FloorLife): nothing but the room, a breather. */
        boolean calm;
        /** A grand room's scattered finds are laid (Delve.hunt), once. */
        boolean hunted;

        /** A room of Raldbthar's footprint or more: a grand room (Flow.GRAND_AREA). */
        boolean grand() {
            return (at.box.maxX() - at.box.minX() + 1) * (at.box.maxZ() - at.box.minZ() + 1) >= Flow.GRAND_AREA;
        }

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
    final List<Layout.Stitch> stitches = new ArrayList<>();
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
     * in its plot (memory/Plots.SPACING 768, so 48 blocks between two runs' floors: a floor is a long walk now) and inside the Memory dimension's height (0-256, plots at y 64: 4 to 244).
     */
    static final int REACH = 360, BELOW = 60, ABOVE = 180;

    @Nullable
    static Floor build(ServerLevel level, Theme theme, BlockPos origin, Flow.Script script, boolean last, boolean keeper, RandomSource r) {
        Floor best = null;
        for (int tries = 0; tries < 4; tries++) {                                                   // a floor must be walkable from end to end: docs/delve/FLOW.md
            Floor f = place(level, theme, origin, script, last, keeper, r);
            if (f == null) return best;
            int lost = f.unreached();
            if (lost == 0) return f;
            GroidCinematics.LOG.warn("[delve] floor of {} has {} rooms that cannot be walked to; building another (try {})", theme.id(), lost, tries + 1);
            f.clear();
            best = null;
        }
        GroidCinematics.LOG.error("[delve] no floor of {} could be walked after four tries: the last is used", theme.id());
        return place(level, theme, origin, script, last, keeper, r);
    }

    /** How many rooms a walk from the entrance through the real blocks does not come to. */
    private int unreached() {
        java.util.Map<BlockPos, Integer> dist = walk();
        boolean[] seen = new boolean[rooms.size()];
        int[] nearest = new int[rooms.size()];
        java.util.Arrays.fill(nearest, -1);
        for (BlockPos p : dist.keySet())
            for (Chamber c : rooms) if (c.box().isInside(p)) {
                seen[c.idx] = true;
                nearest[c.idx] = 0;
            }
        int lost = 0;
        for (int i = 0; i < seen.length; i++)
            if (!seen[i]) {
                lost++;
                GroidCinematics.LOG.warn("[delve]   not reached: {}", rooms.get(i).piece == null ? "?" : rooms.get(i).piece.id());
            }
        if (lost > 0) GroidCinematics.LOG.warn("[delve] {}", cuts(dist, nearest));
        return lost;
    }

    /**
     * No hole may show the outside: air (or anything that can be seen through) is followed from every room's doorways and its corridors, and wherever it comes out past the floor's own
     * boxes the cell there is walled with the set's seal. Runs after the rooms and corridors are placed, so it also closes what two rooms of different shapes leave at a joined door.
     */
    private void sealLeaks(BlockState seal) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        for (Chamber c : rooms)
            for (int d = 0; d < c.at.shape.conns().size(); d++) {
                BlockPos s = c.at.door(d).above();
                if (seen.add(s)) q.add(s);
            }
        for (Layout.Stitch s : stitches)
            for (BlockPos p : s.path()) if (seen.add(p.above())) q.add(p.above());
        int sealed = 0;
        while (!q.isEmpty() && seen.size() < 3_000_000) {
            BlockPos at = q.poll();
            if (level.getBlockState(at).canOcclude()) continue;
            for (Direction d : Direction.values()) {
                BlockPos n = at.relative(d);
                if (seen.contains(n)) continue;
                if (!insideFloor(n)) {
                    level.setBlock(n, seal, 2);
                    sealed++;
                    seen.add(n);
                    continue;
                }
                seen.add(n);
                q.add(n);
            }
        }
        if (sealed > 0) GroidCinematics.LOG.info("[delve] {} cells walled where the floor showed the outside", sealed);
    }

    private boolean insideFloor(BlockPos p) {
        if (inRoom(p)) return true;
        for (Layout.Stitch s : stitches) for (BoundingBox b : s.boxes()) if (b.isInside(p)) return true;
        return false;
    }

    @Nullable
    private static Floor place(ServerLevel level, Theme theme, BlockPos origin, Flow.Script script, boolean last, boolean keeper, RandomSource r) {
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
            shapes.put(p.id(), new Layout.Shape(p.id(), t.getSize(), conns, p.weight(), p.max(), p.kinds().equals(java.util.List.of(RoomKind.PASSAGE)),
                    p.kinds().isEmpty() ? Set.of() : java.util.EnumSet.copyOf(p.kinds()), p.space().clear()));
            finals.put(p.id(), fin);
        }
        String keep = keeper ? Theme.keeperRoom(theme.id()) : null;                             // the Dungeon Guardian fights in its own arena (docs/delve/KEEPERS.md), the set's boss room when it has none
        String end = keep != null && shapes.containsKey(keep) ? keep : last && theme.bossRoom() != null && shapes.containsKey(theme.bossRoom()) ? theme.bossRoom() : theme.guardian();
        Layout.Shape start = shapes.get(theme.start()), guardian = shapes.get(end);
        if (start == null || guardian == null) return null;
        List<Layout.Shape> pool = new ArrayList<>();
        for (Theme.Piece p : theme.pieces())
            if (shapes.containsKey(p.id()) && !p.id().equals(theme.start()) && !p.id().equals(theme.guardian()) && !p.id().equals(theme.bossRoom())) pool.add(shapes.get(p.id()));
        BoundingBox bounds = new BoundingBox(origin.getX() - REACH, origin.getY() - BELOW, origin.getZ() - REACH, origin.getX() + REACH, origin.getY() + ABOVE, origin.getZ() + REACH);
        Layout l = Layout.flow(start, guardian, pool, Flow.withGrand(script, pool), origin, bounds, r);
        if (l == null) return null;
        f.stitches.addAll(l.stitches);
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
        f.stitch();
        f.sealLeaks(seal);
        for (Chamber c : f.rooms) {
            f.survey(c);
            if (c.grand() && c.kind != RoomKind.BOSS) f.lightGrand(c);
            if (c.low.isEmpty() && c.high.isEmpty() && c.entries.isEmpty()) GroidCinematics.LOG.warn("[delve] room {} ({}) has nowhere to stand", c.idx, c.piece == null ? "?" : c.piece.id());
        }
        f.checkDoors();
        return f;
    }

    /**
     * A grand room is never dark (2026-11-14, the owner): a lit candle cluster on the floor at every eighth cell of a grid over the room, snapped to the
     * nearest cell a body can stand on, never in the same place twice, so the light does not depend on what the room's own builders left.
     */
    private void lightGrand(Chamber c) {
        BlockState candle = Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 4).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true);
        BoundingBox b = c.box();
        int n = 0;
        for (int gx = b.minX() + 4; gx <= b.maxX(); gx += 8)
            for (int gz = b.minZ() + 4; gz <= b.maxZ(); gz += 8) {
                BlockPos best = null;
                double bd = 5 * 5;
                for (BlockPos q : c.low) {
                    double d = (q.getX() - gx) * (double) (q.getX() - gx) + (q.getZ() - gz) * (double) (q.getZ() - gz);
                    if (d < bd) { bd = d; best = q; }
                }
                if (best == null || !level.getBlockState(best).isAir() || !level.getBlockState(best.below()).isFaceSturdy(level, best.below(), net.minecraft.core.Direction.UP)) continue;
                level.setBlock(best, candle, 2);
                n++;
            }
        GroidCinematics.LOG.info("[delve] grand room {} ({}): {} candle lights", c.idx, c.piece == null ? "?" : c.piece.id(), n);
    }

    /**
     * The corridors that close loops (docs/delve/FLOW.md), cut in the set's own stone: five wide and four high, a post each side every seventh cell with a light hung
     * between, a flight where the height changes. They never touch a room's own blocks: the room's doorway is the way in.
     */
    private void stitch() {
        Theme.Corridor k = theme.corridor();
        BlockState wall = state(k.wall()), floorB = state(k.floor()), post = state(k.post()), light = state(k.light()), step = state(k.stairs());
        for (Layout.Stitch s : stitches) {
            List<BlockPos> path = s.path();
            int W = Layout.STITCH_WALL, H = Layout.STITCH_HALF, H2 = Layout.STITCH_HEAD;
            for (BlockPos c : path)                                                                 // the shell first, so one run's walkway is not walled up by the next
                for (int a = -W; a <= W; a++)
                    for (int b = -W; b <= W; b++)
                        for (int y = -1; y <= H2 + 1; y++) {
                            BlockPos q = c.offset(a, y, b);
                            if (!inRoom(q)) level.setBlock(q, wall, 2);
                        }
            for (int i = 0; i < path.size(); i++) {
                BlockPos c = path.get(i);
                for (int a = -H; a <= H; a++)
                    for (int b = -H; b <= H; b++) {
                        BlockPos q = c.offset(a, 0, b);
                        if (inRoom(q)) continue;
                        level.setBlock(q, floorB, 2);
                        for (int y = 1; y <= H2; y++) level.setBlock(q.above(y), Blocks.AIR.defaultBlockState(), 2);
                    }
            }
            for (int i = 1; i < path.size(); i++) {                                                 // the steps: on the higher cell, facing up the flight
                BlockPos a = path.get(i - 1), b = path.get(i);
                if (a.getY() == b.getY()) continue;
                BlockPos hi = a.getY() > b.getY() ? a : b, lo = a.getY() > b.getY() ? b : a;
                Direction up = Direction.getNearest(hi.getX() - lo.getX(), 0, hi.getZ() - lo.getZ());
                Direction across = up.getClockWise();
                BlockState st = step.hasProperty(net.minecraft.world.level.block.StairBlock.FACING) ? step.setValue(net.minecraft.world.level.block.StairBlock.FACING, up) : step;
                for (int w = -H; w <= H; w++) {
                    BlockPos q = hi.relative(across, w);
                    if (!inRoom(q)) level.setBlock(q, st, 2);
                }
            }
            if (k.cave() != null) {
                caveDress(path, k.cave(), wall, floorB);
                continue;
            }
            for (int i = 3; i < path.size() - 2; i += 7) {
                BlockPos c = path.get(i);
                Direction go = Direction.getNearest(path.get(i + 1).getX() - c.getX(), 0, path.get(i + 1).getZ() - c.getZ());
                if (path.get(i + 1).getY() != c.getY() || path.get(i - 1).getY() != c.getY() || go.getAxis().isVertical()) continue;
                Direction across = go.getClockWise();
                for (int side : new int[]{-H, H})
                    for (int y = 1; y <= H2; y++) if (!inRoom(c.relative(across, side).above(y))) level.setBlock(c.relative(across, side).above(y), post, 2);
                if (!inRoom(c.above(H2))) level.setBlock(c.above(H2), light.hasProperty(net.minecraft.world.level.block.LanternBlock.HANGING) ? light.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true) : light, 2);
            }
        }
    }

    /**
     * A loop through rock, not a hall (Theme.Cave): the walkway keeps three cells clear, but its edges bulge in and out, its roof drops in places, the floor
     * is patched rough; the set's lamp is set in the rock, its growths cling to the walls and its pipe runs along the roof on the straights.
     */
    private void caveDress(List<BlockPos> path, Theme.Cave v, BlockState wall, BlockState floorB) {
        int H = Layout.STITCH_HALF, H2 = Layout.STITCH_HEAD;
        BlockState rough = state(v.rough()), lamp = state(v.lamp());
        BlockState growth = v.growth() == null ? null : state(v.growth()), pipe = v.pipe() == null ? null : state(v.pipe());
        java.util.Set<BlockPos> walk = new java.util.HashSet<>();
        for (BlockPos c : path) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) walk.add(c.offset(a, 0, b));
        for (int i = 1; i < path.size() - 1; i++) {
            BlockPos c = path.get(i);
            BlockPos n = path.get(i + 1);
            Direction go = Direction.getNearest(n.getX() - c.getX(), 0, n.getZ() - c.getZ());
            if (go.getAxis().isVertical()) continue;
            Direction across = go.getClockWise();
            boolean flat = n.getY() == c.getY() && path.get(i - 1).getY() == c.getY();
            long h = c.asLong() * 0x9E3779B97F4A7C15L;
            for (int side : new int[]{-H, H}) {
                BlockPos edge = c.relative(across, side);
                if (inRoom(edge) || walk.contains(edge)) continue;
                int bump = (int) ((h >>> (side > 0 ? 7 : 13)) & 7);
                if (flat && bump < 3) for (int y = 1; y <= (bump == 0 ? 2 : 1); y++) put(edge.above(y), wall);       // the wall bulges in
                if (bump >= 3) for (int y = 1; y <= 1 + (bump & 1); y++) put(edge.above(H2 - y + 1), wall);              // a lower roof at the edge
                long g = (h >>> 21) & 15;
                if (growth != null && g < 2 && level.getBlockState(edge.above(2)).isAir() && growth.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING))
                    put(edge.above(2), growth.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, across.getOpposite().getAxisDirection().getStep() * side < 0 ? across : across.getOpposite()));
            }
            if (((h >>> 30) & 3) == 0 && !inRoom(c)) put(c, rough);                                       // rough floor in patches
            if (((h >>> 33) & 3) == 0) for (int s2 = -1; s2 <= 1; s2 += 2) { BlockPos q = c.relative(across, s2); if (!inRoom(q)) put(q, rough); }
            if (i % 6 == 3) {                                                                                    // light: the set's lamp in the rock face
                BlockPos q = c.relative(across, (i / 6) % 2 == 0 ? H + 1 : -H - 1).above(2);
                if (!inRoom(q)) put(q, lamp);
            }
            if (pipe != null && flat && !inRoom(c.relative(across, -H + 1).above(H2))) {                       // a pipe along the roof's corner
                BlockPos q = c.relative(across, -H + 1).above(H2);
                if (level.getBlockState(q).isAir()) {
                    BlockState ps = pipe.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)
                            ? pipe.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, go) : pipe;
                    put(q, ps);
                }
            }
            if (((h >>> 40) & 7) == 0 && level.getBlockState(c.above(H2)).isAir()) put(c.above(H2), wall);     // a hanging knob of rock
        }
    }

    private void put(BlockPos q, BlockState s) {
        level.setBlock(q, s, 2);
    }

    private boolean inRoom(BlockPos q) {
        for (Chamber c : rooms) if (c.at.box.isInside(q)) return true;
        return false;
    }

    private static BlockState state(ResourceLocation id) {
        Block b = ForgeRegistries.BLOCKS.getValue(id);
        return (b == null || b == Blocks.AIR ? Blocks.STONE_BRICKS : b).defaultBlockState();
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
                    if (!b.isInside(up) || solid(up) && !level.getBlockState(up).is(BlockTags.CLIMBABLE)) break;   // scaffolding has a shape, and a player climbs through it
                    if (stand(up) && seen.add(up)) q.add(up);
                }
            for (int dy = 1; dy <= 24 && level.getBlockState(at.below(dy)).is(BlockTags.CLIMBABLE); dy++) {           // and down the same ladder
                if (stand(at.below(dy)) && seen.add(at.below(dy))) q.add(at.below(dy));
                if (stand(at.below(dy + 1)) && seen.add(at.below(dy + 1))) q.add(at.below(dy + 1));
            }
        }
        int minY = Integer.MAX_VALUE;
        for (BlockPos p : seen) minY = Math.min(minY, p.getY());
        double cx = (b.minX() + b.maxX()) / 2.0, cz = (b.minZ() + b.maxZ()) / 2.0, best = Double.MAX_VALUE, anyBest = Double.MAX_VALUE;
        BlockPos anyCell = null;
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
            if (dist < best && openGround(p)) {                                                 // a player set down here stands in the open, never in a pot or a prop
                best = dist;
                c.center = p;
            }
            if (dist < anyBest) {
                anyBest = dist;
                anyCell = p;
            }
        }
        if (c.center == null) c.center = anyCell;
        if (c.center == null) c.center = BlockPos.containing((b.minX() + b.maxX()) / 2.0, b.minY() + 1, (b.minZ() + b.maxZ()) / 2.0);
        if (c.low.isEmpty()) c.low.addAll(c.high);
    }

    /** Empty air at feet and head on a cell and the eight round it: nothing there, not even what has no collision. */
    private boolean openGround(BlockPos p) {
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++) {
                BlockPos q = p.offset(a, 0, b);
                if (!level.getBlockState(q).isAir() || !level.getBlockState(q.above()).isAir() || !stand(q)) return false;
            }
        return true;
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

    /**
     * Where a big foe of {@code type} is brought into {@code c}: the middle of the room's measured open floor, or the cell nearest it its body fits at; {@code fallback} when
     * the room was never measured.
     */
    BlockPos arenaSpot(Chamber c, BlockPos fallback, ResourceLocation type) {
        Arena.Space sp = c.piece == null ? Arena.Space.UNKNOWN : c.piece.space();
        if (sp.clear() == 0) return fallback;
        BlockPos mid = c.at.origin.offset(StructureTemplate.transform(sp.spot(), Mirror.NONE, c.at.rot, BlockPos.ZERO));
        net.minecraft.world.entity.EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(type);
        for (int ring = 0; ring <= sp.clear() / 2; ring++)
            for (int a = -ring; a <= ring; a++)
                for (int b = -ring; b <= ring; b++) {
                    if (Math.max(Math.abs(a), Math.abs(b)) != ring) continue;
                    BlockPos q = mid.offset(a, 0, b);
                    if (!stand(q)) continue;
                    if (t == null || level.noCollision(t.getAABB(q.getX() + 0.5, q.getY(), q.getZ() + 0.5))) return q;
                }
        GroidCinematics.LOG.warn("[delve] no room for {} at the middle of {}: it comes in where it can", type, c.piece.id());
        return fallback;
    }

    /**
     * Dev (docs/delve/FLOW.md): walks the floor as a player does, through the real blocks from the entrance (a step or a jump of one up, any drop to 12 down, ladders), and
     * says what it found: how far each room is on foot, the distance from the entrance to the end room and between fights, rooms that cannot be reached, and a plan.
     */
    String flowReport(int floorNo) {
        java.util.Map<BlockPos, Integer> dist = walk();
        StringBuilder s = new StringBuilder();
        return report(floorNo, dist, s);
    }

    /** The floor walked from the entrance through its real blocks: a step or a jump of one up, any drop to 12, ladders and water. Every cell come to, and how far. */
    private java.util.Map<BlockPos, Integer> walk() {
        java.util.Map<BlockPos, Integer> dist = new HashMap<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        Chamber start = rooms.get(0);
        dist.put(start.center, 0);
        q.add(start.center);
        while (!q.isEmpty() && dist.size() < 1_500_000) {
            BlockPos at = q.poll();
            int d0 = dist.get(at);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = at.relative(d);
                BlockPos to = null;
                if (feet(n) || climbs(n)) to = n;
                else if (open(at.above(2)) && feet(n.above())) to = n.above();
                else if (open(n) && open(n.above()))
                    for (int dy = 1; dy <= 12 && to == null; dy++) {
                        if (feet(n.below(dy))) to = n.below(dy);
                        else if (!open(n.below(dy))) break;
                    }
                if (to != null && !dist.containsKey(to)) {
                    dist.put(to, d0 + 1);
                    q.add(to);
                }
            }
            if (climbs(at) || climbs(at.above()) || climbs(at.below()) || swims(at))
                for (BlockPos n : new BlockPos[]{at.above(), at.below()})
                    if ((open(n) || climbs(n)) && !dist.containsKey(n)) {
                        dist.put(n, d0 + 1);
                        q.add(n);
                    }
        }
        return dist;
    }

    /** A player's body passes this cell: nothing in it, or a thing too thin to bar the way (a chain, a hung lantern), or water. Not lava. */
    private boolean open(BlockPos p) {
        if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA)) return false;
        net.minecraft.world.phys.shapes.VoxelShape shape = level.getBlockState(p).getCollisionShape(level, p);
        if (shape.isEmpty()) return true;
        return shape.bounds().getXsize() <= 0.4 && shape.bounds().getZsize() <= 0.4;
    }

    private boolean swims(BlockPos p) {
        return !level.getFluidState(p).isEmpty() && !level.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA);
    }

    private boolean climbs(BlockPos p) {
        return level.getBlockState(p).is(BlockTags.CLIMBABLE);
    }

    /** A player can be here: room for the body, and something to stand on, swim in or climb. */
    private boolean feet(BlockPos p) {
        if (!open(p) || !open(p.above())) return false;
        BlockState below = level.getBlockState(p.below());
        if (below.is(Blocks.MAGMA_BLOCK) || level.getFluidState(p.below()).is(net.minecraft.tags.FluidTags.LAVA)) return false;
        return swims(p) || swims(p.below()) || climbs(p) || !below.getCollisionShape(level, p.below()).isEmpty();
    }

    /** Where a walk stopped: the doors from a reached room to one it did not reach, what stands in them, and which of those cells were walked (*). */
    private String cuts(java.util.Map<BlockPos, Integer> dist, int[] nearest) {
        StringBuilder s = new StringBuilder();
        for (Chamber c : rooms)
            if (nearest[c.idx] >= 0)
                for (int d = 0; d < c.at.link.length; d++) {
                    if (c.at.link[d] < 0 || nearest[c.at.link[d]] >= 0) continue;
                    BlockPos door = c.at.door(d);
                    s.append(String.format("  CUT from %s to %s at %s:", c.piece == null ? "?" : c.piece.id(), rooms.get(c.at.link[d]).piece == null ? "?" : rooms.get(c.at.link[d]).piece.id(), door));
                    Direction in = c.at.facing(d).getOpposite();
                    for (int k = -3; k <= 3; k++) {
                        BlockPos q = door.relative(in, k);
                        boolean walked = false;
                        for (int dy = -2; dy <= 3; dy++) walked |= dist.containsKey(q.above(dy));
                        s.append(String.format(" [%d%s %s/%s/%s]", k, walked ? "*" : "", name(q), name(q.above()), name(q.above(2))));
                    }
                    s.append(String.format("%n"));
                }
        return s.toString();
    }

    private String name(BlockPos p) {
        return ForgeRegistries.BLOCKS.getKey(level.getBlockState(p).getBlock()).getPath();
    }

    private String report(int floorNo, java.util.Map<BlockPos, Integer> dist, StringBuilder s) {
        int[] nearest = new int[rooms.size()];
        java.util.Arrays.fill(nearest, -1);
        for (java.util.Map.Entry<BlockPos, Integer> e : dist.entrySet())
            for (Chamber c : rooms)
                if (c.box().isInside(e.getKey()) && (nearest[c.idx] < 0 || e.getValue() < nearest[c.idx])) nearest[c.idx] = e.getValue();
        List<Chamber> way = new ArrayList<>();
        for (Chamber c : rooms) if (c.at.order >= 0) way.add(c);
        way.sort(java.util.Comparator.comparingInt(c -> c.at.order));
        int fightsRunning = 0, worstRun = 0, lastFight = -1, leastGap = Integer.MAX_VALUE, fights = 0, passages = 0, side = 0, unreached = 0;
        s.append("floor ").append(floorNo + 1).append(" of ").append(theme.id()).append(": ").append(rooms.size()).append(" rooms, ").append(stitches.size()).append(" loops\n");
        for (Chamber c : way) {
            s.append(String.format("  way %2d %-10s %-34s %dx%dx%d clear %d head %d doors %d, %s blocks walked%s%n", c.at.order, c.kind, c.piece == null ? "?" : c.piece.id(), c.box().getXSpan(), c.box().getYSpan(), c.box().getZSpan(),
                    c.piece == null ? 0 : c.piece.space().clear(), c.piece == null ? 0 : c.piece.space().head(), c.at.link.length, nearest[c.idx] < 0 ? "UNREACHED" : "" + nearest[c.idx], c.foe == null ? "" : " foe " + c.foe));
            if (c.kind.fights) {
                fights++;
                fightsRunning++;
                worstRun = Math.max(worstRun, fightsRunning);
                if (lastFight >= 0 && nearest[c.idx] >= 0) leastGap = Math.min(leastGap, nearest[c.idx] - lastFight);
                if (nearest[c.idx] >= 0) lastFight = nearest[c.idx];
            } else if (c.kind != RoomKind.PASSAGE) fightsRunning = 0;
            if (c.kind == RoomKind.PASSAGE) passages++;
        }
        for (Chamber c : rooms)
            if (c.at.order < 0) {
                side++;
                if (c.kind == RoomKind.PASSAGE) passages++;
                if (c.kind.fights) fights++;
                s.append(String.format("  side   %-10s %-34s %dx%dx%d clear %d head %d, %s blocks walked%s%n", c.kind, c.piece == null ? "?" : c.piece.id(), c.box().getXSpan(), c.box().getYSpan(), c.box().getZSpan(),
                        c.piece == null ? 0 : c.piece.space().clear(), c.piece == null ? 0 : c.piece.space().head(), nearest[c.idx] < 0 ? "UNREACHED" : "" + nearest[c.idx], c.foe == null ? "" : " foe " + c.foe));
            }
        for (int n : nearest) if (n < 0) unreached++;
        s.append(cuts(dist, nearest));
        int joins = 0, jumps = 0;                                                                   // each joined door, as a player crosses it: the floor either side
        for (Chamber c : rooms)
            for (int d = 0; d < c.at.link.length; d++) {
                if (c.at.link[d] < 0 || c.at.facing(d).getAxis().isVertical()) continue;
                joins++;
                BlockPos door = c.at.door(d);
                BlockPos inner = door.relative(c.at.facing(d).getOpposite());
                int top = inner.getY() + 2;                                                         // from head height: a low lintel over the threshold is not a floor
                while (top > inner.getY() - 6 && !solid(new BlockPos(inner.getX(), top, inner.getZ()))) top--;
                BlockPos under = new BlockPos(inner.getX(), top, inner.getZ());
                if (top - door.getY() >= 1 && level.getBlockState(under).getCollisionShape(level, under).max(Direction.Axis.Y) >= 1 || top - door.getY() <= -1) {
                    jumps++;
                    s.append(String.format("  DOOR STEP %+d into %s at %s%n", top - door.getY(), c.piece == null ? "?" : c.piece.id(), door));
                }
            }
        s.append(String.format("  doors joined %d, with a step at the door %d%n", joins, jumps));
        s.append(String.format("  walk to the end room %d blocks; %d fights of %d rooms (%d connectors, %d off the way); most fights running %d; least walk between fights on the way %d; unreached rooms %d; %d cells walked%n",
                nearest[1], fights, rooms.size(), passages, side, worstRun, leastGap == Integer.MAX_VALUE ? -1 : leastGap, unreached, dist.size()));
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (Chamber c : rooms) {
            minX = Math.min(minX, c.box().minX());
            minZ = Math.min(minZ, c.box().minZ());
            maxX = Math.max(maxX, c.box().maxX());
            maxZ = Math.max(maxZ, c.box().maxZ());
        }
        int cell = 4, w = (maxX - minX) / cell + 1, h = (maxZ - minZ) / cell + 1;
        char[][] map = new char[h][w];
        for (char[] row : map) java.util.Arrays.fill(row, ' ');
        for (BlockPos p : dist.keySet()) if (p.getX() >= minX && p.getX() <= maxX && p.getZ() >= minZ && p.getZ() <= maxZ) map[(p.getZ() - minZ) / cell][(p.getX() - minX) / cell] = '.';
        for (Chamber c : rooms) {
            char m = c.idx == 0 ? 'S' : c.idx == 1 ? 'E' : c.kind == RoomKind.MINIBOSS ? 'M' : c.kind == RoomKind.NEMESIS ? 'N' : c.kind == RoomKind.PASSAGE ? '+' : c.kind == RoomKind.HALL ? 'H' : c.kind.fights ? 'f' : 'q';
            map[(c.box().minZ() + c.box().maxZ()) / 2 / cell - minZ / cell < 0 ? 0 : Math.min(h - 1, ((c.box().minZ() + c.box().maxZ()) / 2 - minZ) / cell)][Math.min(w - 1, ((c.box().minX() + c.box().maxX()) / 2 - minX) / cell)] = m;
        }
        for (char[] row : map) s.append("  ").append(row).append('\n');
        String out = s.toString();
        GroidCinematics.LOG.info("[delve-flow] {}", out);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("delve_flow_" + theme.id() + "_" + floorNo + ".txt"), out);
        } catch (java.io.IOException e) {
            GroidCinematics.LOG.warn("[delve-flow] could not write the report", e);
        }
        return out;
    }

    /** Bars every doorway of {@code c} (the way to the end room stays barred until enough of the floor is cleared). */
    void lock(Chamber c) {
        for (int d = 0; d < c.openings.size(); d++) if (c.at.link[d] >= 0) bar(c, d, true);
    }

    void unlock(Chamber c) {
        for (int d = 0; d < c.openings.size(); d++) if (c.at.link[d] >= 0 && !(c.at.link[d] == 1 && !gateOpen)) bar(c, d, false);
    }

    private boolean gateOpen;

    /** The way into the end room, on the room before it: barred until the quota of fights is cleared. */
    void gate(boolean open) {
        gateOpen = open;
        for (Chamber s : rooms)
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
        for (Layout.Stitch s : stitches)
            for (BoundingBox b : s.boxes())
                for (int x = b.minX(); x <= b.maxX(); x++)
                    for (int z = b.minZ(); z <= b.maxZ(); z++)
                        for (int y = b.minY(); y <= b.maxY(); y++) {
                            q.set(x, y, z);
                            if (!level.getBlockState(q).isAir()) level.setBlock(q, air, 2 | 16);
                        }
    }
}
