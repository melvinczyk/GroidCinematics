package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The memory bosses' arenas, kept standing in the memory realm (docs/proposals/MEMORY_ARENAS.md, the owner's call 2026-11-14): each boss with an arena has one
 * site, built once per world in the background when the server starts (a chunk at a time, never a stall), and rebuilt the same way after every fight. A
 * fight starts at once on a standing arena; a second player who wants the same boss waits their turn, first come first served. What was built, and
 * whether a fight left it unrestored (a crash), is saved with the world, so a restart builds only what changed.
 * <p>
 * Sites stand in a row far from the run plots and the hall: z {@value #ROW_Z}, every {@value #SPACING} blocks from x {@value #ROW_X} by the altar's
 * index in hall.json (altars are only ever appended there, so a site never moves). The Minotaur keeps its one arena at the realm's origin
 * (delve/MinotaurBout), shared with the delve.
 */
final class Sites {
    static final int ROW_X = -9000, ROW_Z = -9000, SPACING = 640, Y = 64;
    /** Raise to rebuild every site (a change to how sites are built, not to an arena: those are noticed by themselves). */
    private static final int VERSION = 1;
    private static final long BUDGET_NS = 12_000_000;                   // building gets about 12 ms of each tick

    enum State { BUILDING, READY, BUSY, RESETTING }

    static final class Site {
        final String key;
        final Hall.Shrine shrine;
        final BlockPos origin;
        final String signature;
        State state = State.BUILDING;
        BoundingBox box;
        BlockPos center;                                                 // the spot the arena's player/boss offsets count from
        @Nullable UUID holder;
        final Deque<UUID> line = new ArrayDeque<>();
        final Map<UUID, Long> asked = new HashMap<>();                   // when each waiting player last asked (stepped on the altar)

        Site(String key, Hall.Shrine shrine, BlockPos origin, String signature) {
            this.key = key;
            this.shrine = shrine;
            this.origin = origin;
            this.signature = signature;
        }

        boolean ready() {
            return state == State.READY;
        }
    }

    private static final Map<String, Site> SITES = new LinkedHashMap<>();
    private static final Deque<Runnable> JOBS = new ArrayDeque<>();
    private static boolean started;

    private Sites() {}

    // ---- the sites ----

    /** The shrine's site, or null when it fights elsewhere (the plain disc, its own terrain, the Minotaur's origin arena). */
    @Nullable
    static Site of(Hall.Shrine s) {
        return s.boss() == null ? null : SITES.get(s.boss().toString());
    }

    /** Lays out every site and starts building what is missing or changed (once, when the memory realm is first ticked). */
    private static void start(ServerLevel mem, List<Hall.Shrine> shrines, Map<Hall.Shrine, String> signatures) {
        started = true;
        Data data = Data.get(mem.getServer());
        for (int i = 0; i < shrines.size(); i++) {
            Hall.Shrine s = shrines.get(i);
            String sig = signatures.get(s);
            if (sig == null || s.boss() == null) continue;
            BlockPos origin = new BlockPos(ROW_X + i * SPACING, Y, ROW_Z);
            Site site = new Site(s.boss().toString(), s, origin, VERSION + "|" + sig);
            SITES.put(site.key, site);
            CompoundTag was = data.sites.getCompound(site.key);
            BoundingBox old = was.contains("box") ? box(was.getIntArray("box")) : null;
            boolean fresh = site.signature.equals(was.getString("sig")) && !was.getBoolean("dirty") && was.contains("center");
            if (fresh) {
                site.box = old;
                site.center = BlockPos.of(was.getLong("center"));
                site.state = State.READY;
            } else {
                GroidCinematics.LOG.info("[sites] {} is {}: building it at {}", s.name(), was.isEmpty() ? "new" : "out of date", origin);
                if (old != null) clear(mem, old, null);
                build(mem, site);
            }
        }
    }

    /** A fight wants {@code site} for {@code p}: true (and it is theirs) when it stands free and they are first in line; else they join the line. */
    static boolean claim(Site site, ServerPlayer p, long now) {
        UUID id = p.getUUID();
        site.asked.put(id, now);
        site.line.removeIf(u -> u.equals(site.holder) || p.server.getPlayerList().getPlayer(u) == null || now - site.asked.getOrDefault(u, 0L) > 40);
        if (!site.line.contains(id)) site.line.add(id);
        if (!site.ready() || !id.equals(site.line.peek())) return false;
        site.line.poll();
        site.asked.remove(id);
        site.holder = id;
        site.state = State.BUSY;
        mark(p.server, site, true);
        return true;
    }

    /** Whether {@code p} is waiting in {@code site}'s line. */
    static boolean waiting(Site site, ServerPlayer p) {
        return site.line.contains(p.getUUID());
    }

    /** The fight at {@code site} is over: everything in it but players goes, and it is rebuilt behind the fighter. */
    static void release(ServerLevel mem, Site site) {
        if (site.state != State.BUSY) return;
        site.holder = null;
        site.state = State.RESETTING;
        AABB box = AABB.of(site.box).inflate(site.shrine.world() ? 160 : 16);
        for (Entity e : mem.getEntities((Entity) null, box, e -> !(e instanceof ServerPlayer))) e.discard();
        build(mem, site);
    }

    // ---- building ----

    /** Queues {@code site}'s build: each chunk of its box cleared and filled, then it stands ready. */
    private static void build(ServerLevel mem, Site site) {
        if (site.state != State.RESETTING) site.state = State.BUILDING;
        Hall.Shrine s = site.shrine;
        if (s.ground() != null) ground(mem, site, s.ground());
        else if (s.legend() != null) legend(mem, site);
        else if (s.own() != null && s.own().kind().equals("overworld")) overworld(mem, site);
        else if (s.own() != null && s.own().kind().equals("tree")) tree(mem, site);
        else if (s.own() != null && s.own().kind().equals("structure")) structure(mem, site, s.own());
        JOBS.add(() -> {
            site.state = State.READY;
            Data d = Data.get(mem.getServer());
            CompoundTag t = new CompoundTag();
            t.putString("sig", site.signature);
            t.put("box", new IntArrayTag(new int[]{site.box.minX(), site.box.minY(), site.box.minZ(), site.box.maxX(), site.box.maxY(), site.box.maxZ()}));
            t.putLong("center", site.center.asLong());
            d.sites.put(site.key, t);
            d.setDirty();
        });
    }

    /** A hall.json "pieces" arena: its templates laid out from the box's corner (the corner is its centre for the offsets). */
    private static void ground(ServerLevel mem, Site site, Hall.Ground g) {
        BlockPos c = site.origin.offset(-g.size().getX() / 2, 0, -g.size().getZ() / 2);
        site.box = new BoundingBox(c.getX(), c.getY(), c.getZ(), c.getX() + g.size().getX() - 1, c.getY() + g.size().getY() - 1, c.getZ() + g.size().getZ() - 1);
        site.center = c;
        for (ChunkPos cp : chunks(site.box, site.origin))
            JOBS.add(() -> {
                BoundingBox clip = clip(site.box, cp);
                wipe(mem, clip);
                Hall.placeGround(mem, c, g, clip);
            });
    }

    /** A legend's Monument, its floor at the origin, its six statues once it stands. */
    private static void legend(ServerLevel mem, Site site) {
        BlockPos o = site.origin;
        int half = com.groid.cinematics.added.legend.arena.LegendArena.HALF;
        site.box = new BoundingBox(o.getX() - half - 2, o.getY() - com.groid.cinematics.added.legend.arena.LegendArena.DOWN, o.getZ() - half - 2,
                o.getX() + half + 2, o.getY() + com.groid.cinematics.added.legend.arena.LegendArena.UP + 8, o.getZ() + half + 2);
        site.center = o;
        for (ChunkPos cp : chunks(site.box, o))
            JOBS.add(() -> {
                BoundingBox clip = clip(site.box, cp);
                wipe(mem, clip);
                com.groid.cinematics.added.legend.arena.LegendArena.buildColumns(mem, o, clip);
            });
        JOBS.add(() -> com.groid.cinematics.added.legend.arena.LegendArena.buildStatues(mem, o));
    }

    /** The Devourer's sixteen chunks of overworld (WorldArena), its middle at the origin. */
    private static void overworld(ServerLevel mem, Site site) {
        site.box = WorldArena.box(site.origin);
        site.center = site.origin;
        for (ChunkPos cp : chunks(site.box, site.origin))
            JOBS.add(() -> {
                wipe(mem, clip(site.box, cp));
                WorldArena.chunk(mem, site.origin, cp);
            });
    }

    /** The Tree of Light's crown, its first piece's corner at the origin. */
    private static void tree(ServerLevel mem, Site site) {
        site.box = com.groid.cinematics.added.soulslike.SoulsLikeArenas.treeBox(mem, site.origin);
        if (site.box == null) {
            GroidCinematics.LOG.warn("[sites] the Tree of Light's pieces are missing");
            site.box = new BoundingBox(site.origin);
        }
        site.center = site.box.getCenter();
        for (ChunkPos cp : chunks(site.box, site.origin))
            JOBS.add(() -> {
                BoundingBox clip = clip(site.box, cp);
                wipe(mem, clip);
                com.groid.cinematics.added.soulslike.SoulsLikeArenas.placeTree(mem, site.origin, clip);
            });
        JOBS.add(() -> com.groid.cinematics.added.soulslike.SoulsLikeArenas.registerTree(mem, site.box));
    }

    /** A jigsaw structure of the boss's own mod (Melkor's Keep, the Cinder arenas), started in the origin's chunk; its centre its marker or a point in its first piece. */
    private static void structure(ServerLevel mem, Site site, Hall.Own a) {
        var st = mem.registryAccess().registryOrThrow(Registries.STRUCTURE).get(a.id());
        var gen = mem.getChunkSource().getGenerator();
        StructureStart start = st == null ? null : st.generate(mem.registryAccess(), gen, gen.getBiomeSource(), mem.getChunkSource().randomState(), mem.getStructureManager(),
                mem.getSeed(), new ChunkPos(site.origin), 0, mem, b -> true);
        if (start == null || !start.isValid()) {
            GroidCinematics.LOG.warn("[sites] {}'s arena {} cannot be generated", site.shrine.name(), a.id());
            site.box = new BoundingBox(site.origin);
            site.center = site.origin;
            return;
        }
        site.box = start.getBoundingBox();
        site.center = site.box.getCenter();
        for (ChunkPos cp : chunks(site.box, site.origin))
            JOBS.add(() -> {
                BoundingBox clip = clip(site.box, cp);
                wipe(mem, clip);
                mem.getChunk(cp.x, cp.z);
                start.placeInChunk(mem, mem.structureManager(), gen, mem.getRandom(),
                        new BoundingBox(cp.getMinBlockX(), mem.getMinBuildHeight(), cp.getMinBlockZ(), cp.getMaxBlockX(), mem.getMaxBuildHeight(), cp.getMaxBlockZ()), cp);
            });
        JOBS.add(() -> {
            BlockPos center = null;
            if (a.marker() != null)
                for (Marker m : mem.getEntitiesOfClass(Marker.class, AABB.of(site.box).inflate(2), m -> m.getTags().contains(a.marker()))) center = m.blockPosition();
            if (center == null && a.local() != null && !start.getPieces().isEmpty() && start.getPieces().get(0) instanceof PoolElementStructurePiece piece)
                center = StructureTemplate.transform(a.local(), Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
            site.center = center == null ? site.box.getCenter() : center;
        });
    }

    /** Queues the clearing of {@code box} (an old site's footprint), then {@code after}. */
    private static void clear(ServerLevel mem, BoundingBox box, @Nullable Runnable after) {
        for (ChunkPos cp : chunks(box, new BlockPos(box.getCenter())))
            JOBS.add(() -> wipe(mem, clip(box, cp)));
        if (after != null) JOBS.add(after);
    }

    /** Everything in {@code clip} gone (block entities' blocks first, so nothing drops). */
    private static void wipe(ServerLevel mem, BoundingBox clip) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int x = clip.minX(); x <= clip.maxX(); x++)
            for (int z = clip.minZ(); z <= clip.maxZ(); z++)
                for (int y = clip.minY(); y <= clip.maxY(); y++)
                    if (!mem.getBlockState(q.set(x, y, z)).isAir()) mem.setBlock(q, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
    }

    /** {@code box}'s chunks, nearest {@code mid} first. */
    static List<ChunkPos> chunks(BoundingBox box, BlockPos mid) {
        List<ChunkPos> out = new ArrayList<>();
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++)
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) out.add(new ChunkPos(cx, cz));
        ChunkPos m = new ChunkPos(mid);
        out.sort(Comparator.comparingInt(c -> Math.max(Math.abs(c.x - m.x), Math.abs(c.z - m.z)) * 64 + Math.abs(c.x - m.x) + Math.abs(c.z - m.z)));
        return out;
    }

    private static BoundingBox clip(BoundingBox box, ChunkPos cp) {
        return new BoundingBox(Math.max(box.minX(), cp.getMinBlockX()), box.minY(), Math.max(box.minZ(), cp.getMinBlockZ()),
                Math.min(box.maxX(), cp.getMaxBlockX()), box.maxY(), Math.min(box.maxZ(), cp.getMaxBlockZ()));
    }

    private static BoundingBox box(int[] a) {
        return new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]);
    }

    // ---- every tick ----

    /** Starts the sites once the memory realm is there, then spends this tick's budget on queued building. */
    static void tick(MinecraftServer server, List<Hall.Shrine> shrines, Map<Hall.Shrine, String> signatures) {
        ServerLevel mem = server.getLevel(MemoryRealm.DIM);
        if (mem == null) return;
        if (!started) start(mem, shrines, signatures);
        long until = System.nanoTime() + BUDGET_NS;
        while (!JOBS.isEmpty() && System.nanoTime() < until) {
            try {
                JOBS.poll().run();
            } catch (RuntimeException ex) {
                GroidCinematics.LOG.error("[sites] a building step failed", ex);
            }
        }
    }

    /** True while anything is still being built or rebuilt. */
    static boolean busy() {
        return !JOBS.isEmpty();
    }

    /** Server stopped: the sites are laid out again on the next start. */
    static void stopped() {
        SITES.clear();
        JOBS.clear();
        started = false;
    }

    /** A site claimed for a fight is dirty until it is rebuilt: a restart mid-fight rebuilds it. */
    private static void mark(MinecraftServer server, Site site, boolean dirty) {
        Data d = Data.get(server);
        CompoundTag t = d.sites.getCompound(site.key);
        t.putBoolean("dirty", dirty);
        d.sites.put(site.key, t);
        d.setDirty();
    }

    /** What has been built where, kept with the world. */
    static final class Data extends SavedData {
        final CompoundTag sites;

        Data(CompoundTag sites) {
            this.sites = sites;
        }

        static Data get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(t -> new Data(t.getCompound("sites")), () -> new Data(new CompoundTag()), "groidcinematics_memory_sites");
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.put("sites", sites);
            return t;
        }
    }
}
