package com.groid.cinematics.openhand.calling;

import com.groid.cinematics.helvar.army.Warp;
import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * The shrine the cult raises for a Calling, laid out about the site's centre and built during the Gathering a piece a second. Every block goes through
 * {@link Calling#put}, so the land is given back exactly when the Calling ends.
 * <pre>
 *  the court (r 12)    levelled ground in rings: a gilded ring round the dais, spokes of red brick to the seals, gilded paths to the four gates, a band of
 *                      chiselled stone, a low wall with a gap at each gate, and a ragged fringe of crimson and netherrack where the cult's ground meets the world
 *  the dais            three round tiers (stairs on every edge) under a pillar of gold with the eye on it: the Hierophant steps out of the pillar
 *  braziers            four, on the first tier's corners
 *  the seals (4)       on slab plinths at the diagonals, joined to the pillar by threads of gold
 *  the bell plinth     at the north gate, where the Bell-Ringer stands through the rite
 *  the Believers (6)   kneel in a ring between the dais and the seals
 *  eye columns (8)     round the outside of the wall, gate posts with lanterns either side of each gate
 * </pre>
 */
final class Shrine {
    static final double R = 12, TIER1 = 4.6, TIER2 = 3.3, TIER3 = 1.9, BELIEVER_R = 6.6;
    static final int SEAL_D = 5, BELL_DZ = -7, BELIEVERS = 6;
    private static final int[] SEAL_X = {1, -1, -1, 1}, SEAL_Z = {1, 1, -1, -1};

    private Shrine() {}

    // ------------------------------------------------------------------ where things are

    /** The court's floor level (the surface block's y at the centre). */
    static int y0(Calling.Site s) {
        return s.pos.getY() - 1;
    }

    static BlockPos at(Calling.Site s, int dx, int dy, int dz) {
        return new BlockPos(s.pos.getX() + dx, y0(s) + dy, s.pos.getZ() + dz);
    }

    /** A seal's lowest block (crying obsidian), on its plinth at a diagonal. */
    static BlockPos seal(Calling.Site s, int i) {
        return at(s, SEAL_X[i] * SEAL_D, 1, SEAL_Z[i] * SEAL_D);
    }

    /** Where the Bell-Ringer stands (on its plinth). */
    static BlockPos plinth(Calling.Site s) {
        return at(s, 0, 2, BELL_DZ);
    }

    /** Where the k-th Believer kneels (standing on the court's floor). */
    static BlockPos believer(Calling.Site s, int k) {
        double a = Math.PI / 3 * k;                                       // 0, 60 ... 300 degrees: never the north gate (270), where the bell stands
        return at(s, (int) Math.round(Math.cos(a) * BELIEVER_R), 1, (int) Math.round(Math.sin(a) * BELIEVER_R));
    }

    /** Where the Hierophant steps out: the top of the dais, where the pillar stood. */
    static Vec3 top(Calling.Site s) {
        return Vec3.atBottomCenterOf(at(s, 0, 4, 0));
    }

    /** The eye on the pillar, where the seals' threads meet. */
    static Vec3 crown(Calling.Site s) {
        return Vec3.atCenterOf(at(s, 0, 6, 0));
    }

    // ------------------------------------------------------------------ building, a second at a time

    /** One second of the Gathering ({@code secs} since the altar was planted): the court is drawn outward, the dais and the rest rise on their seconds. */
    static void build(ServerLevel ow, Calling.Site s, long secs) {
        double r = secs * 0.9;
        if (r - 0.9 <= R) court(ow, s, r - 0.9, r);
        switch ((int) secs) {
            case 6 -> tier(ow, s, 1);                                   // each piece once the court has been levelled under it
            case 8 -> tier(ow, s, 2);
            case 10 -> tier(ow, s, 3);
            case 12 -> pillar(ow, s);
            case 14 -> braziers(ow, s);
            case 16 -> bellPlinth(ow, s);
            case 25 -> wall(ow, s);
            case 28 -> columns(ow, s);
            default -> {}
        }
    }

    /** The ring of the court between {@code from} and {@code to} blocks out: levelled and paved. */
    private static void court(ServerLevel ow, Calling.Site s, double from, double to) {
        int rr = (int) Math.ceil(to) + 1;
        for (int dx = -rr; dx <= rr; dx++)
            for (int dz = -rr; dz <= rr; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > to || d <= from || d > R) continue;
                BlockState f = floor(s, dx, dz, d);
                if (f != null) level(ow, s, dx, dz, f);
                else fringe(ow, s, dx, dz, d);
            }
    }

    /** The paving at a cell of the court; null in the fringe (it is not levelled there). */
    private static BlockState floor(Calling.Site s, int dx, int dz, double d) {
        int ax = Math.abs(dx), az = Math.abs(dz), h = hash(s, dx, dz);
        boolean gate = Math.min(ax, az) <= 1;
        if (d <= TIER1) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();                              // under the dais
        if (d <= 5.6) return Blocks.GILDED_BLACKSTONE.defaultBlockState();                                   // the gilded ring
        if (gate && d <= 10.4) return (Math.min(ax, az) == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState();   // the paths to the gates
        if (ax == az && d <= 8.6) return Blocks.RED_NETHER_BRICKS.defaultBlockState();                      // the spokes to the seals
        if (d <= 8.6) {
            if (h % 29 == 0) return Palette.honey();
            if (((int) d) % 2 == 0) return (h % 6 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState();
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (d <= 9.6) return (h % 4 == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
        if (d <= 10.4) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();                        // under the wall
        return null;
    }

    /** The ragged edge: some of the natural ground turned, thinning out with distance; not levelled. */
    private static void fringe(ServerLevel ow, Calling.Site s, int dx, int dz, double d) {
        int h = hash(s, dx, dz);
        double p = (d - 10.4) / (R - 10.4);
        if (h % 100 >= 75 - 60 * p) return;
        BlockPos top = surface(ow, s, dx, dz);
        if (top == null || Math.abs(top.getY() - y0(s)) > 2 || !Warp.natural(ow.getBlockState(top))) return;
        Calling.put(ow, s, top, (h % 3 == 0 ? Blocks.CRIMSON_NYLIUM : h % 3 == 1 ? Blocks.NETHERRACK : Blocks.BLACKSTONE).defaultBlockState());
        Calling.clearAbove(ow, s, top, 3);
    }

    /** Levels one column to the court's floor and paves it: natural ground above is cut away, a dip is filled with blackstone. A hill, a hole or anything built is left. */
    private static void level(ServerLevel ow, Calling.Site s, int dx, int dz, BlockState paving) {
        BlockPos top = surface(ow, s, dx, dz);
        if (top == null) return;
        int y0 = y0(s), ty = top.getY();
        if (ty - y0 > 5 || y0 - ty > 5) return;
        for (int y = ty; y > y0; y--) if (!clearable(ow.getBlockState(top.atY(y)))) return;               // something of a player's: leave the column alone
        for (int y = ty; y > y0; y--) Calling.put(ow, s, top.atY(y), Blocks.AIR.defaultBlockState());
        for (int y = ty + 1; y < y0; y++) Calling.put(ow, s, top.atY(y), Blocks.BLACKSTONE.defaultBlockState());
        BlockPos f = top.atY(y0);
        Calling.put(ow, s, f, paving);
        Calling.clearAbove(ow, s, f, 7);
    }

    private static boolean clearable(BlockState st) {
        return st.isAir() || Warp.natural(st) || st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES) || st.is(BlockTags.FLOWERS) || st.is(BlockTags.REPLACEABLE_BY_TREES)
                || st.is(Blocks.SNOW);
    }

    private static BlockPos surface(ServerLevel ow, Calling.Site s, int dx, int dz) {
        int x = s.pos.getX() + dx, z = s.pos.getZ() + dz;
        if (!ow.hasChunk(x >> 4, z >> 4)) return null;
        return ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
    }

    /** One tier of the dais: round, its edge in stairs climbing to the centre (the top tier gold-cornered with crying obsidian at its heart). */
    private static void tier(ServerLevel ow, Calling.Site s, int t) {
        double r = t == 1 ? TIER1 : t == 2 ? TIER2 : TIER3;
        int rr = (int) Math.ceil(r);
        for (int dx = -rr; dx <= rr; dx++)
            for (int dz = -rr; dz <= rr; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r) continue;
                int ax = Math.abs(dx), az = Math.abs(dz);
                BlockState st;
                if (t == 3) st = (dx == 0 && dz == 0 ? Blocks.CRYING_OBSIDIAN : ax == 1 && az == 1 ? Blocks.GOLD_BLOCK : Blocks.GILDED_BLACKSTONE).defaultBlockState();
                else if (t == 1 && ax == 3 && az == 3) st = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();          // under a brazier
                else if (d > r - 1.05) {
                    Direction toward = ax >= az ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
                    st = (t == 1 ? Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS : Blocks.POLISHED_BLACKSTONE_STAIRS).defaultBlockState().setValue(StairBlock.FACING, toward);
                } else st = (t == 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
                BlockPos p = at(s, dx, t, dz);
                Calling.clearAbove(ow, s, p.below(), 6);
                place(ow, s, p, st);
            }
        HandFx.column(ow, Vec3.atBottomCenterOf(at(s, 0, t, 0)), r * 0.7, 1.5);
        ow.playSound(null, at(s, 0, t, 0), SoundEvents.DEEPSLATE_BRICKS_PLACE, SoundSource.HOSTILE, 2.5F, 0.5F);
    }

    /** The pillar the Hierophant will step out of: gilded stone, a gold block and the eye. */
    private static void pillar(ServerLevel ow, Calling.Site s) {
        Calling.put(ow, s, at(s, 0, 4, 0), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        Calling.put(ow, s, at(s, 0, 5, 0), Blocks.GOLD_BLOCK.defaultBlockState());
        Calling.put(ow, s, at(s, 0, 6, 0), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        statue(ow, s, Vec3.atBottomCenterOf(at(s, 0, 7, 0)), 1.7F);          // Azazel himself over the dais, where the threads meet
        HandFx.column(ow, top(s), 1.2, 5);
        HandFx.bell(ow, at(s, 0, 5, 0), 3F, 0.6F);
    }

    /** Opens the pillar (the rite is complete): the Hierophant comes out where it stood. */
    static void openPillar(ServerLevel ow, Calling.Site s) {
        for (int h = 4; h <= 6; h++) Calling.put(ow, s, at(s, 0, h, 0), Blocks.AIR.defaultBlockState());
        // the great statue goes with the pillar (the small ones on the columns stay until the altar is gone)
        for (var it = s.statues.iterator(); it.hasNext(); ) {
            var e = ow.getEntity(it.next());
            if (e instanceof AltarStatue st && st.scale() > 1F) {
                HandFx.column(ow, st.position(), 1.4, 6);
                st.discard();
                it.remove();
            }
        }
    }

    /** A statue of Azazel standing at {@code at}, recorded with the altar. Without its GeckoLib body (no GeckoLib) nothing stands there. */
    static void statue(ServerLevel ow, Calling.Site s, Vec3 at, float scale) {
        if (com.groid.cinematics.openhand.HandMobs.STATUE == null) return;
        AltarStatue st = com.groid.cinematics.openhand.HandMobs.STATUE.get().create(ow);
        if (st == null) return;
        st.moveTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-(at.x - (s.pos.getX() + 0.5)), at.z - (s.pos.getZ() + 0.5))) + 180F, 0);
        st.setScale(scale);
        ow.addFreshEntity(st);
        s.statues.add(st.getUUID());
    }

    static void removeStatues(ServerLevel ow, Calling.Site s) {
        for (var u : s.statues) {
            var e = ow.getEntity(u);
            if (e != null) e.discard();
        }
        s.statues.clear();
    }

    private static void braziers(ServerLevel ow, Calling.Site s) {
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2) {
                Calling.put(ow, s, at(s, 3 * sx, 2, 3 * sz), Blocks.NETHERRACK.defaultBlockState());       // an eternal flame: no campfire smoke
                Calling.put(ow, s, at(s, 3 * sx, 3, 3 * sz), Blocks.FIRE.defaultBlockState());
            }
        ow.playSound(null, s.pos, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2F, 0.6F);
    }

    private static void bellPlinth(ServerLevel ow, Calling.Site s) {
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) {
                BlockState st = dx == 0 && dz == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
                        : Math.abs(dx) == 1 && Math.abs(dz) == 1 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                BlockPos p = at(s, dx, 1, BELL_DZ + dz);
                Calling.clearAbove(ow, s, p.below(), 6);
                Calling.put(ow, s, p, st);
            }
        HandFx.column(ow, Vec3.atBottomCenterOf(plinth(s)), 1.4, 3);
    }

    /** A seal's plinth: a ring of slabs at the seal's foot. */
    static void sealPlinth(ServerLevel ow, Calling.Site s, int i) {
        BlockPos g = seal(s, i);
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) if (dx != 0 || dz != 0) {
                BlockPos p = g.offset(dx, 0, dz);
                if (ow.getBlockState(p).isAir() || ow.getBlockState(p).canBeReplaced()) Calling.put(ow, s, p, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
            }
    }

    /** The low wall round the court, with a gap at each gate and a gate post with a lantern either side of it. */
    private static void wall(ServerLevel ow, Calling.Site s) {
        int rr = (int) Math.ceil(10.4);
        for (int dx = -rr; dx <= rr; dx++)
            for (int dz = -rr; dz <= rr; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= 9.6 || d > 10.4 || Math.min(Math.abs(dx), Math.abs(dz)) <= 1) continue;
                BlockPos p = at(s, dx, 1, dz);
                if (!ow.getBlockState(p.below()).isSolidRender(ow, p.below())) continue;                     // only on the levelled court
                Calling.clearAbove(ow, s, p.below(), 3);
                place(ow, s, p, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            }
        int[][] posts = {{2, 10}, {-2, 10}, {2, -10}, {-2, -10}, {10, 2}, {10, -2}, {-10, 2}, {-10, -2}};
        for (int[] q : posts) {
            BlockPos p = at(s, q[0], 1, q[1]);
            if (!ow.getBlockState(p.below()).isSolidRender(ow, p.below())) continue;
            Calling.put(ow, s, p, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            Calling.put(ow, s, p.above(), Blocks.GILDED_BLACKSTONE.defaultBlockState());
            Calling.put(ow, s, p.above(2), Blocks.LANTERN.defaultBlockState());
        }
        ow.playSound(null, s.pos, SoundEvents.DEEPSLATE_BRICKS_PLACE, SoundSource.HOSTILE, 3F, 0.45F);
    }

    /** Eight eye columns outside the wall, between the gates. */
    private static void columns(ServerLevel ow, Calling.Site s) {
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i + Math.PI / 8;
            int dx = (int) Math.round(Math.cos(a) * 11.2), dz = (int) Math.round(Math.sin(a) * 11.2);
            level(ow, s, dx, dz, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
            BlockPos p = at(s, dx, 1, dz);
            if (!ow.getBlockState(p.below()).isSolidRender(ow, p.below())) continue;
            Calling.put(ow, s, p, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            Calling.put(ow, s, p.above(), Palette.column());
            Calling.put(ow, s, p.above(2), Palette.column());
            statue(ow, s, Vec3.atBottomCenterOf(p.above(3)), 0.55F);    // a small Azazel on each column, facing out
            HandFx.column(ow, Vec3.atBottomCenterOf(p), 0.6, 4);
        }
        HandFx.bell(ow, s.pos, 3F, 0.5F);
    }

    /** Places a block shaped to its neighbours (walls join, stairs turn their corners). */
    private static void place(ServerLevel ow, Calling.Site s, BlockPos p, BlockState st) {
        Calling.put(ow, s, p, Block.updateFromNeighbourShapes(st, ow, p));
    }

    private static int hash(Calling.Site s, int dx, int dz) {
        int h = dx * 73856093 ^ dz * 19349663 ^ (int) s.id.getLeastSignificantBits();
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return h & 0x7fffffff;
    }
}
