package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * The Devourer of Gods' arena (docs/proposals/MEMORY_ARENAS.md, the owner's call 2026-11-14): sixteen chunks square of overworld, the same every time
 * (a fixed seed): rolling grass hills, a hill range to the north-east, a river winding across the south, oak and birch woods that thin to a wide meadow
 * at the centre where the fight starts. Too big to place as one structure without stalling the server, so it is built here a chunk a tick, the middle
 * first (the player lands on it), and cleared the same way. Jobs run in order, so a plot's clearing always finishes before it is built again.
 */
final class WorldArena {
    static final int CHUNKS = 16, HALF = CHUNKS * 8, BELOW = 14, ABOVE = 56;
    private static final long SEED = 0x47726F6964L;
    private static final int WATER = 6;                         // the river's surface, over the plot's base
    private static final Deque<Runnable> JOBS = new ArrayDeque<>();
    private static PerlinSimplexNoise hills, detail, woods;

    private WorldArena() {}

    /** Whether {@code box} is one of these arenas (Hall.clear hands it back here). */
    static boolean owns(BoundingBox box) {
        return box.getXSpan() == CHUNKS * 16 && box.getZSpan() == CHUNKS * 16;
    }

    /** Lays out the arena round {@code o} (its base height {@code o.y}): the middle nine chunks now, the rest a chunk a tick. */
    static OwnArenas.Placed begin(ServerLevel mem, BlockPos o) {
        noise();
        BoundingBox box = box(o);
        List<ChunkPos> order = chunks(box, o);
        for (int i = 0; i < order.size(); i++) {
            ChunkPos cp = order.get(i);
            if (i < 9) chunk(mem, o, cp);
            else JOBS.add(() -> chunk(mem, o, cp));
        }
        return new OwnArenas.Placed(box, o, false);
    }

    /** Clears an arena's box, a chunk a tick. */
    static void clear(ServerLevel mem, BoundingBox box) {
        BlockPos o = new BlockPos(box.minX() + HALF, box.minY() + BELOW, box.minZ() + HALF);
        for (ChunkPos cp : chunks(box, o))
            JOBS.add(() -> {
                BlockState air = Blocks.AIR.defaultBlockState();
                BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
                for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++)
                    for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++)
                        for (int y = box.minY(); y <= box.maxY(); y++)
                            if (!mem.getBlockState(q.set(x, y, z)).isAir()) mem.setBlock(q, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            });
    }

    /** One job a tick (from Hall.tick). */
    static void tick() {
        Runnable r = JOBS.poll();
        if (r != null) r.run();
    }

    static boolean busy() {
        return !JOBS.isEmpty();
    }

    private static BoundingBox box(BlockPos o) {
        return new BoundingBox(o.getX() - HALF, o.getY() - BELOW, o.getZ() - HALF, o.getX() + HALF - 1, o.getY() + ABOVE, o.getZ() + HALF - 1);
    }

    /** The box's chunks, nearest the middle first. */
    private static List<ChunkPos> chunks(BoundingBox box, BlockPos o) {
        List<ChunkPos> out = new ArrayList<>();
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++)
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) out.add(new ChunkPos(cx, cz));
        ChunkPos mid = new ChunkPos(o);
        out.sort(Comparator.comparingInt(c -> Math.max(Math.abs(c.x - mid.x), Math.abs(c.z - mid.z)) * 64 + Math.abs(c.x - mid.x) + Math.abs(c.z - mid.z)));
        return out;
    }

    private static void noise() {
        if (hills != null) return;
        hills = new PerlinSimplexNoise(RandomSource.create(SEED), List.of(0, 1, 2));
        detail = new PerlinSimplexNoise(RandomSource.create(SEED + 1), List.of(0, 1));
        woods = new PerlinSimplexNoise(RandomSource.create(SEED + 2), List.of(0, 1));
    }

    /** Where the river runs: its centre line's z offset at x (both from the middle). */
    private static double river(int dx) {
        return 58 + 16 * Math.sin(dx / 37.0) + 6 * Math.sin(dx / 13.0 + 1.3);
    }

    /** The ground's height over the base at (dx, dz) from the middle, and whether it is river. */
    private static int height(int dx, int dz) {
        double h = 8 + hills.getValue(dx / 96.0, dz / 96.0, false) * 6 + detail.getValue(dx / 22.0, dz / 22.0, false) * 1.5;
        double r = Math.hypot(dx - 70, dz + 72) / 52.0;                                     // the hill range, north-east
        if (r < 1) h += 20 * (1 - r) * (1 - r) * (0.75 + 0.25 * detail.getValue(dx / 15.0, dz / 15.0, false));
        double mid = Math.hypot(dx, dz) / 30.0;                                              // the meadow at the middle lies flatter
        if (mid < 1) h = Mth.lerp(mid * mid, 8, h);
        double d = Math.abs(dz - river(dx));
        if (d < 14) h = Mth.lerp(Mth.clamp((d - 5) / 9, 0, 1), WATER - 3 + d * .45, h);   // banks falling to the water, the bed under it
        return (int) Math.round(h);
    }

    private static void chunk(ServerLevel mem, BlockPos o, ChunkPos cp) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int base = o.getY();
        List<BlockPos> trees = new ArrayList<>();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++)
            for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
                int dx = x - o.getX(), dz = z - o.getZ();
                if (Math.abs(dx + 0.5) > HALF || Math.abs(dz + 0.5) > HALF) continue;
                int h = height(dx, dz);
                if ((Math.abs(dx) >= HALF - 2 || Math.abs(dz) >= HALF - 2) && h <= WATER) h = WATER + 1;   // the rim holds the river in
                RandomSource rnd = RandomSource.create(SEED ^ (x * 341873128712L + z * 132897987541L));
                boolean wet = h < WATER;
                boolean shore = !wet && h <= WATER + 1 && Math.abs(dz - river(dx)) < 9;
                for (int y = -BELOW; y <= h; y++) {
                    BlockState st;
                    if (y == h) st = wet ? (rnd.nextFloat() < .3f ? Blocks.CLAY : rnd.nextFloat() < .5f ? Blocks.GRAVEL : Blocks.SAND).defaultBlockState()
                            : shore ? Blocks.SAND.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
                    else if (y >= h - 3) st = (wet || shore ? Blocks.SAND : Blocks.DIRT).defaultBlockState();
                    else if (y < -BELOW + 3) st = Blocks.DEEPSLATE.defaultBlockState();
                    else st = rnd.nextFloat() < .015f ? Blocks.COAL_ORE.defaultBlockState() : rnd.nextFloat() < .08f ? Blocks.ANDESITE.defaultBlockState() : Blocks.STONE.defaultBlockState();
                    mem.setBlock(q.set(x, base + y, z), st, Block.UPDATE_CLIENTS);
                }
                for (int y = h + 1; y <= WATER; y++) mem.setBlock(q.set(x, base + y, z), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
                if (wet || shore) {
                    if (wet && h < WATER - 1 && rnd.nextFloat() < .1f) mem.setBlock(q.set(x, base + h + 1, z), Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_CLIENTS);
                    continue;
                }
                double wood = woods.getValue(dx / 40.0, dz / 40.0, false);
                double clearing = Math.hypot(dx, dz);
                float tree = clearing < 34 ? 0f : (float) Mth.clamp((wood + .1) * .09, 0, .06) * (clearing < 50 ? (float) ((clearing - 34) / 16) : 1f);
                boolean edge = Math.abs(dx) > HALF - 4 || Math.abs(dz) > HALF - 4;            // no tree hangs over the rim
                if (!edge && rnd.nextFloat() < tree) trees.add(new BlockPos(x, base + h + 1, z));
                else {
                    float f = rnd.nextFloat();
                    BlockState top = f < .16f ? Blocks.GRASS.defaultBlockState() : f < .19f ? Blocks.FERN.defaultBlockState()
                            : f < .2f ? Blocks.DANDELION.defaultBlockState() : f < .21f ? Blocks.POPPY.defaultBlockState()
                            : f < .215f ? Blocks.CORNFLOWER.defaultBlockState() : f < .22f ? Blocks.OXEYE_DAISY.defaultBlockState() : null;
                    if (top != null) mem.setBlock(q.set(x, base + h + 1, z), top, Block.UPDATE_CLIENTS);
                    else if (f > .9985f && clearing > 20) {                                   // a mossy boulder now and then
                        for (int a = 0; a < 2; a++)
                            for (int b = 0; b < 2; b++) mem.setBlock(q.set(x + a, base + h + 1, z + b), (a + b == 1 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState(), Block.UPDATE_CLIENTS);
                        mem.setBlock(q.set(x, base + h + 2, z), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        var features = mem.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        for (BlockPos t : trees) {
            RandomSource rnd = RandomSource.create(SEED ^ t.asLong());
            int dx = t.getX() - o.getX(), dz = t.getZ() - o.getZ();
            boolean birchy = woods.getValue(dx / 70.0 + 9, dz / 70.0, false) > .15;
            ResourceKey<ConfiguredFeature<?, ?>> kind = birchy ? (rnd.nextFloat() < .85f ? TreeFeatures.BIRCH : TreeFeatures.OAK)
                    : rnd.nextFloat() < .12f ? TreeFeatures.FANCY_OAK : TreeFeatures.OAK;
            var f = features.get(kind);
            if (f != null) f.place(mem, mem.getChunkSource().getGenerator(), rnd, t);
        }
    }
}
