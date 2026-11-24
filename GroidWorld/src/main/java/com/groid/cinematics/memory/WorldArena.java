package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * The world memories' ground (the Devourer of Gods, the Exo Mechs): a pseudo superflat world, sixteen chunks square, dead flat under open sky, so the
 * player takes it for a superflat overworld (the owner, 2026-11-20; the Devourer's hills and river were dropped). {@code style} "grass": bedrock, stone, two dirt,
 * grass; "steel": a concrete plain gridded in panels with a hazard ring at the middle (the Exo Mechs). An invisible wall rings the rim; the client's haze
 * (HallClient, daylight amplifier 2) hides the edge. Built a chunk a tick, the middle first, and cleared the same way.
 */
final class WorldArena {
    static final int CHUNKS = 16, HALF = CHUNKS * 8, BELOW = 14, ABOVE = 90;
    private static final Deque<Runnable> JOBS = new ArrayDeque<>();

    private WorldArena() {}

    /** Whether {@code box} is one of these arenas (Hall.clear hands it back here). */
    static boolean owns(BoundingBox box) {
        return box.getXSpan() == CHUNKS * 16 && box.getZSpan() == CHUNKS * 16;
    }

    /** Lays out the arena round {@code o} (its floor is {@code o.y}): the middle 81 chunks now, the rest a chunk a tick. */
    static OwnArenas.Placed begin(ServerLevel mem, BlockPos o, String style) {
        BoundingBox box = box(o);
        List<ChunkPos> order = chunks(box, o);
        for (int i = 0; i < order.size(); i++) {
            ChunkPos cp = order.get(i);
            if (i < 81) chunk(mem, o, cp, style);
            else JOBS.add(() -> chunk(mem, o, cp, style));
        }
        if (style.equals("steel")) assembly(mem, o);
        return new OwnArenas.Placed(box, o, false);
    }

    /** The Exo Mechs' hand-built pieces (tools/hand_builds/memory_exo_assembly.py): four cradles and the relay pylon, outside the yellow ring. Its middle is the arena's. */
    private static void assembly(ServerLevel mem, BlockPos o) {
        var t = mem.getStructureManager().get(new net.minecraft.resources.ResourceLocation("groidcinematics", "memory/arena/exo_assembly"));
        if (t.isEmpty()) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[hall] the Exo assembly pieces are missing");
            return;
        }
        BlockPos at = o.offset(-t.get().getSize().getX() / 2, 0, -t.get().getSize().getZ() / 2);
        t.get().placeInWorld(mem, at, at, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), mem.random, 2);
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
        for (int i = 0; i < 6; i++) {                             // flat chunks are cheap: six a tick, the whole plain stands in about a second and a half
            Runnable r = JOBS.poll();
            if (r == null) return;
            r.run();
        }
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

    private static void chunk(ServerLevel mem, BlockPos o, ChunkPos cp, String style) {
        boolean steel = style.equals("steel");
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState(), barrier = Blocks.BARRIER.defaultBlockState();
        BlockState mid = (steel ? Blocks.DEEPSLATE_TILES : Blocks.DIRT).defaultBlockState();
        BlockState stone = (steel ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE).defaultBlockState();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int base = o.getY();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++)
            for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
                int dx = x - o.getX(), dz = z - o.getZ();
                if (Math.abs(dx + 0.5) > HALF || Math.abs(dz + 0.5) > HALF) continue;
                mem.setBlock(q.set(x, base - 3, z), bedrock, Block.UPDATE_CLIENTS);
                mem.setBlock(q.set(x, base - 2, z), stone, Block.UPDATE_CLIENTS);
                mem.setBlock(q.set(x, base - 1, z), mid, Block.UPDATE_CLIENTS);
                mem.setBlock(q.set(x, base, z), steel ? steelTop(dx, dz) : Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                if (Math.abs(dx) >= HALF - 1 || Math.abs(dz) >= HALF - 1)                           // the rim: an invisible wall, so nothing flies or walks off
                    for (int y = base + 1; y <= base + ABOVE; y++) mem.setBlock(q.set(x, y, z), barrier, Block.UPDATE_CLIENTS);
            }
    }

    /** The steel plain: light panels, a dark seam every sixteen blocks, a yellow ring at the middle where the mechs form up. */
    private static BlockState steelTop(int dx, int dz) {
        double r = Math.hypot(dx, dz);
        if (r >= 38 && r < 40) return Blocks.YELLOW_CONCRETE.defaultBlockState();
        if (r >= 40 && r < 41) return Blocks.BLACK_CONCRETE.defaultBlockState();
        if (Math.floorMod(dx, 16) == 0 || Math.floorMod(dz, 16) == 0) return Blocks.GRAY_CONCRETE.defaultBlockState();
        return Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
    }
}
