package com.groid.cinematics.added.asterion.worldgen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.AsterionConfig;
import com.groid.cinematics.added.asterion.AsterionWorldState;
import com.groid.cinematics.added.asterion.GreekRune;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlock;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.PillarBlock;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.event.DeadSunEventSystem;
import com.groid.cinematics.added.asterion.game.MinotaurSounds;
import com.groid.cinematics.added.asterion.game.PlayerNotices;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollServerNetworking;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import com.groid.cinematics.added.asterion.worldgen.ArenaDebris;
import com.groid.cinematics.added.asterion.worldgen.AuthoredCatacombs;
import com.groid.cinematics.added.asterion.worldgen.BossArenaEncounter;
import com.groid.cinematics.added.asterion.worldgen.CatacombArena;
import com.groid.cinematics.added.asterion.worldgen.MazeNbtStructures;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * GROID: the Minotaur arena's half of Asterion's {@code WorldGenerator} (about 500 of its 3,800 lines): the arena's centre and bounds, its roof, its boss pillars, the
 * rubble and the finale. The arena sits where it did in Asterion, at the level's origin (x and z within 61, y 49 to 97); {@link ArenaBuilder} places it. The maze hunter's world
 * queries are stubbed at the bottom.
 */
public final class WorldGenerator {

    private static SummonedPortal summonedPortal;

    private static final Map<UUID, Integer> ABOVE_WALL_TICKS;

    private static final Map<UUID, Integer> WARD_FALL_PROTECTION;

    private static final Map<UUID, ElectrifiedState> ELECTRIFIED;

    private static final Map<UUID, Long> ROAMER_REVEAL_TICKS;

    private static final Set<UUID> BOSS_ENTRANTS;

    private static final Map<UUID, Long> BOSS_START_REQUESTS;

    private static final Map<UUID, Vec3> ARENA_PREVIOUS_POSITIONS;

    private static final Set<ServerPlayer> RESET_DEATHS;

    private static BossArenaBuild bossArenaBuild;

    private static final BlockPos ARENA_EXIT_PORTAL;

    private static final PriorityQueue<RestoringBlock> RESTORING_BLOCKS;

    private static final Map<BlockKey, Block> PLAYER_PLACED_BLOCKS;

    private static final Map<BlockKey, Long> CATACOMB_PLACEMENT_EXPIRY;

    private static long prewarmSeed;

    private static long sharedPortalArrivalUntil;

    private WorldGenerator() {
    }

    public static boolean isActivePortalProtected(ServerLevel level, BlockPos pos) {
        SummonedPortal portal = summonedPortal;
        if (portal == null || !portal.dimension.equals((Object)level.dimension())) {
            return false;
        }
        int dx = Math.abs(pos.getX() - portal.center.getX());
        int dz = Math.abs(pos.getZ() - portal.center.getZ());
        return dx <= 5 && dz <= 5 && pos.getY() >= portal.surfaceY - 3 && pos.getY() <= portal.surfaceY + 8 + 3;
    }

    public static int breakPlayerBlocksAround(ServerLevel level, AABB bounds) {
        int broken = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor((double)bounds.minX); x <= Mth.floor((double)bounds.maxX); ++x) {
            for (int y = Mth.floor((double)bounds.minY); y <= Mth.floor((double)bounds.maxY); ++y) {
                for (int z = Mth.floor((double)bounds.minZ); z <= Mth.floor((double)bounds.maxZ); ++z) {
                    cursor.set(x, y, z);
                    BlockKey key = new BlockKey((ResourceKey<Level>)level.dimension(), cursor.immutable());
                    Block expected = PLAYER_PLACED_BLOCKS.get(key);
                    if (expected == null || !level.getBlockState((BlockPos)cursor).is(expected) || !level.destroyBlock((BlockPos)cursor, false, null, 512)) continue;
                    PLAYER_PLACED_BLOCKS.remove(key);
                    ++broken;
                }
            }
        }
        return broken;
    }

    public static boolean isBreakableBossPath(ServerLevel level, AABB bounds) {
        boolean foundCollision = false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor((double)bounds.minX); x <= Mth.floor((double)bounds.maxX); ++x) {
            for (int y = Math.max(55, Mth.floor((double)bounds.minY)); y <= Mth.floor((double)bounds.maxY); ++y) {
                for (int z = Mth.floor((double)bounds.minZ); z <= Mth.floor((double)bounds.maxZ); ++z) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState((BlockPos)cursor);
                    if (state.getCollisionShape((BlockGetter)level, (BlockPos)cursor).isEmpty()) continue;
                    foundCollision = true;
                    if (WorldGenerator.canBossBreakPathBlock(level, (BlockPos)cursor, state)) continue;
                    return false;
                }
            }
        }
        return foundCollision;
    }

    private static boolean canBossBreakPathBlock(ServerLevel level, BlockPos pos, BlockState state) {
        double protectedRadius;
        if (state.is((Block)Asterion.MAZESTEEL_GATE) && MinotaurArenaEntrances.isGate(pos)) {
            return false;
        }
        if (CatacombArena.protectedBlock(pos, state)) {
            return false;
        }
        if (state.isAir() || state.hasBlockEntity() || WorldGenerator.isActivePortalProtected(level, pos) || state.getDestroySpeed((BlockGetter)level, pos) < 0.0f) {
            return false;
        }
        double radiusSquared = ((double)pos.getX() + 0.5) * ((double)pos.getX() + 0.5) + ((double)pos.getZ() + 0.5) * ((double)pos.getZ() + 0.5);
        if (radiusSquared >= (protectedRadius = 40.5) * protectedRadius) {
            return false;
        }
        BossArenaBuild build = bossArenaBuild;
        if (build != null) {
            for (BossPillar pillar : build.pillars) {
                if (pillar.broken || Math.abs(pos.getX() - pillar.x) > 2 || Math.abs(pos.getZ() - pillar.z) > 2 || pos.getY() > 72) continue;
                return false;
            }
        }
        return true;
    }

    /** GROID: Asterion's finale gave the Omega key and treasure and opened a portal; the ported fight just ends (the Memory pays the rewards). */
    public static void beginBossFinale(ServerLevel level, MinotaurEntity boss) {
        BossArenaEncounter.finishDefeated(level);
        AsterionWorldState.get(level).markMinotaurDefeated();
        for (ServerPlayer player : level.players()) {
            PlayerNotices.show((Player) player, (Component) Component.translatable("message.asterion.omega_treasure"));
        }
    }

    private static void discoverAuthoredBossPillars(ServerLevel level, BossArenaBuild build) {
        build.pillars.clear();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -61; x <= 61; ++x) {
            block1: for (int z = -61; z <= 61; ++z) {
                if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) continue;
                for (int y = 49; y <= 56; ++y) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState((BlockPos)cursor);
                    if (!state.is(Asterion.PILLAR) || !PillarBlock.isRoot(state)) continue;
                    build.pillars.add(new BossPillar(x, y, z));
                    continue block1;
                }
            }
        }
        build.pillars.sort(Comparator.<BossPillar>comparingInt(p -> p.x).thenComparingInt(p -> p.z));
    }

    private static void ensureAuthoredBossPillars(ServerLevel level) {
        if (bossArenaBuild != null && WorldGenerator.bossArenaBuild.ready && WorldGenerator.bossArenaBuild.pillars.isEmpty()) {
            WorldGenerator.discoverAuthoredBossPillars(level, bossArenaBuild);
        }
    }

    private static int bossPillarHeight(int x, int z) {
        if (AuthoredCatacombs.enabled()) {
            return 27;
        }
        int ceiling = Integer.MAX_VALUE;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                int px = x + dx;
                int pz = z + dz;
                int radius = Mth.floor((double)Math.sqrt(px * px + pz * pz));
                boolean rib = Math.abs(px) <= 1 || Math.abs(pz) <= 1 || Math.floorMod(radius, 7) == 0;
                ceiling = Math.min(ceiling, WorldGenerator.bossRoofY(px, pz) - (rib ? 1 : 0));
            }
        }
        return Mth.clamp((int)(ceiling - 54 - 1), (int)1, (int)27);
    }

    private static int bossRoofY(int x, int z) {
        int distance = Mth.floor((double)Math.sqrt(x * x + z * z));
        return 72 + Math.max(0, (42 - distance) / 4);
    }

    public static boolean isBossArenaReady() {
        return bossArenaBuild != null && WorldGenerator.bossArenaBuild.ready;
    }

    public static int bossPillarsRemaining() {
        if (bossArenaBuild == null) {
            return AsterionConfig.INSTANCE.minotaurBossPillarCount;
        }
        if (AuthoredCatacombs.enabled() && WorldGenerator.bossArenaBuild.pillars.isEmpty()) {
            return 12;
        }
        return (int)WorldGenerator.bossArenaBuild.pillars.stream().filter(pillar -> !pillar.broken).count();
    }

    public static int activeBossBraziers(ServerLevel level) {
        return CatacombArena.litBraziers(level).size();
    }

    public static boolean breakBossPillar(ServerLevel level, AABB impact) {
        BossArenaBuild build = bossArenaBuild;
        if (build == null || !build.ready) {
            return false;
        }
        WorldGenerator.ensureAuthoredBossPillars(level);
        for (BossPillar pillar : build.pillars) {
            BlockPos root;
            BlockState anchor;
            int height;
            AABB bounds;
            if (pillar.broken || !impact.intersects(bounds = new AABB((double)(pillar.x - 1), (double)pillar.y, (double)(pillar.z - 1), (double)(pillar.x + 2), (double)(pillar.y + (height = (anchor = level.getBlockState(root = new BlockPos(pillar.x, pillar.y, pillar.z))).is(Asterion.PILLAR) ? (Integer)anchor.getValue((Property)PillarBlock.HEIGHT) : WorldGenerator.bossPillarHeight(pillar.x, pillar.z))), (double)(pillar.z + 2)))) continue;
            WorldGenerator.destroyBossPillar(level, pillar, root, height);
            return true;
        }
        return false;
    }

    private static void destroyBossPillar(ServerLevel level, BossPillar pillar, BlockPos root, int height) {
        pillar.broken = true;
        PillarBlock.removeStructure((Level)level, root, height);
        for (int fragment = 0; fragment < 28; ++fragment) {
            double angle = (double)fragment * 2.399963229728653;
            double speed = 0.22 + level.getRandom().nextDouble() * 0.32;
            Vec3 origin = Vec3.atBottomCenterOf((Vec3i)root).add(Math.cos(angle), ((double)fragment + 0.5) * (double)height / 28.0, Math.sin(angle));
            ArenaDebris.queue(level, origin, new Vec3(Math.cos(angle) * speed, 0.28 + level.getRandom().nextDouble() * 0.36, Math.sin(angle) * speed));
        }
        level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, (double)pillar.x + 0.5, 61.0, (double)pillar.z + 0.5, 12, 1.2, 5.0, 1.2, 0.04);
        double roofY = 95.0;
        for (int fragment = 0; fragment < 22; ++fragment) {
            Vec3 origin = new Vec3((double)pillar.x + 0.5 + (level.getRandom().nextDouble() - 0.5) * 8.0, roofY - level.getRandom().nextDouble() * 2.0, (double)pillar.z + 0.5 + (level.getRandom().nextDouble() - 0.5) * 8.0);
            ArenaDebris.queue(level, origin, new Vec3((level.getRandom().nextDouble() - 0.5) * 0.18, -0.46 - level.getRandom().nextDouble() * 0.42, (level.getRandom().nextDouble() - 0.5) * 0.18), 0.7f + level.getRandom().nextFloat() * 1.15f);
        }
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, (double)pillar.x + 0.5, roofY, (double)pillar.z + 0.5, 48, 4.2, 0.7, 4.2, 0.055);
        level.playSound(null, root, Asterion.ARENA_PILLAR_BREAK, SoundSource.BLOCKS, 0.8f, 0.65f);
    }

    public static Vec3 bossPillarChargeTarget(Vec3 boss, Vec3 player) {
        BossArenaBuild build = bossArenaBuild;
        if (build == null) {
            return null;
        }
        Vec3 best = null;
        double bestScore = Double.MAX_VALUE;
        for (BossPillar pillar : build.pillars) {
            double score;
            Vec3 towardPlayer;
            Vec3 target;
            Vec3 line;
            double length;
            if (pillar.broken || (length = (line = (target = new Vec3((double)pillar.x + 0.5, 55.0, (double)pillar.z + 0.5)).subtract(boss)).horizontalDistance()) < 4.0) continue;
            Vec3 direction = new Vec3(line.x, 0.0, line.z).normalize();
            Vec3 toPlayer = player.subtract(boss);
            double along = new Vec3(toPlayer.x, 0.0, toPlayer.z).dot(direction);
            Vec3 nearest = boss.add(direction.scale(Mth.clamp((double)along, (double)0.0, (double)length)));
            double laneDistance = new Vec3(player.x - nearest.x, 0.0, player.z - nearest.z).length();
            if (along <= 2.5 || along >= length - 2.5 || laneDistance > 2.15 || (towardPlayer = new Vec3(toPlayer.x, 0.0, toPlayer.z).normalize()).dot(direction) < 0.975 || !((score = laneDistance * 8.0 + length) < bestScore)) continue;
            bestScore = score;
            best = target;
        }
        return best;
    }

    public static Vec3 bossArenaTacticalWaypoint(Vec3 from, Vec3 target) {
        Vec3 desired = new Vec3(target.x - from.x, 0.0, target.z - from.z);
        if (desired.lengthSqr() < 0.01) {
            return target;
        }
        desired = desired.normalize();
        BossArenaBuild build = bossArenaBuild;
        if (build != null) {
            for (BossPillar pillar : build.pillars) {
                Vec3 away;
                double distance;
                if (pillar.broken || !((distance = (away = new Vec3(from.x - ((double)pillar.x + 0.5), 0.0, from.z - ((double)pillar.z + 0.5))).length()) < 9.0) || !(distance > 0.01)) continue;
                desired = desired.add(away.normalize().scale((9.0 - distance) * 0.22));
            }
        }
        if (desired.lengthSqr() < 0.01) {
            desired = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 waypoint = from.add(desired.normalize().scale(6.0));
        return WorldGenerator.clampBossArena(waypoint);
    }

    public static Vec3 clampBossArena(Vec3 point) {
        double limit;
        double radius = Math.sqrt(point.x * point.x + point.z * point.z);
        if (radius <= (limit = 37.5)) {
            return new Vec3(point.x, 55.0, point.z);
        }
        return new Vec3(point.x / radius * limit, 55.0, point.z / radius * limit);
    }

    public static void collapseBossRoofRing(ServerLevel level, Vec3 origin, int step) {
        BossArenaBuild build = bossArenaBuild;
        if (!AuthoredCatacombs.enabled() && build == null || step < 0 || step > 42) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        ArrayList<Vec3> launches = new ArrayList<Vec3>();
        int roofY = 96;
        double distance = Math.min(61.0, (double)step * 1.78);
        WorldGenerator.fractureCentralRoof(level, cursor, launches, origin, step, roofY);
        for (int fault = 0; fault < 9; ++fault) {
            long faultSeed = WorldGenerator.mix(level.getSeed() ^ (long)fault * -7046029254386353131L);
            double baseAngle = (double)((float)Math.PI * 2 * (float)fault) / 9.0 + ((double)(faultSeed >>> 11) * (double)1.110223E-16f - 0.5) * 0.42;
            double bend = Math.sin((double)step * 0.41 + (double)fault * 1.73) * 0.16;
            WorldGenerator.fractureRoofAt(level, cursor, launches, origin, distance, baseAngle + bend, roofY, fault % 3 == 0 ? 2 : 1);
            if (step <= 9 || (fault & 1) != 0) continue;
            double branchDistance = Math.max(0.0, distance - (double)(step - 9) * 0.58);
            double split = (fault & 2) == 0 ? 0.43 : -0.47;
            WorldGenerator.fractureRoofAt(level, cursor, launches, origin, branchDistance, baseAngle + bend + split, roofY, 1);
        }
        int count = Math.min(42, launches.size());
        for (int i = 0; i < count; ++i) {
            Vec3 pos = (Vec3)launches.get(i);
            float scale = 1.25f + level.getRandom().nextFloat() * 1.15f;
            ArenaDebris.queue(level, pos, new Vec3((level.getRandom().nextDouble() - 0.5) * 0.12, -0.48 - level.getRandom().nextDouble() * 0.34, (level.getRandom().nextDouble() - 0.5) * 0.12), scale);
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, pos.x, pos.y, pos.z, 5, 1.1, 0.65, 1.1, 0.03);
            if ((i & 1) != 0) continue;
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, pos.x, 54.5, pos.z, 3, 1.4, 0.35, 1.4, 0.04);
        }
        if (step >= 34) {
            WorldGenerator.cleanupUnsupportedRoofFixtures(level, 61, -1, roofY);
        }
    }

    private static void fractureCentralRoof(ServerLevel level, BlockPos.MutableBlockPos cursor, List<Vec3> launches, Vec3 center, int step, int roofY) {
        int radius = Math.min(12, 2 + step / 2);
        int centerX = Mth.floor((double)center.x);
        int centerZ = Mth.floor((double)center.z);
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > (double)radius) continue;
                long edgeSeed = WorldGenerator.mix(level.getSeed() ^ (long)(centerX + dx) * -7046029254386353131L ^ (long)(centerZ + dz) * -4417276706812531889L);
                if (distance > (double)radius - 1.35 && (edgeSeed & 3L) == 0L) continue;
                WorldGenerator.removeRoofColumn(level, cursor, launches, centerX + dx, centerZ + dz, roofY);
            }
        }
    }

    private static void fractureRoofAt(ServerLevel level, BlockPos.MutableBlockPos cursor, List<Vec3> launches, Vec3 center, double distance, double angle, int roofY, int width) {
        int centerX = Mth.floor((double)(center.x + Math.cos(angle) * distance));
        int centerZ = Mth.floor((double)(center.z + Math.sin(angle) * distance));
        for (int dx = -width; dx <= width; ++dx) {
            for (int dz = -width; dz <= width; ++dz) {
                if (dx * dx + dz * dz > width * width + 1) continue;
                WorldGenerator.removeRoofColumn(level, cursor, launches, centerX + dx, centerZ + dz, roofY);
            }
        }
    }

    private static void removeRoofColumn(ServerLevel level, BlockPos.MutableBlockPos cursor, List<Vec3> launches, int x, int z, int roofY) {
        int underside = WorldGenerator.findArenaRoofUnderside(level, cursor, x, z, roofY);
        if (underside < 0) {
            return;
        }
        boolean removed = false;
        for (int y = underside; y <= roofY; ++y) {
            cursor.set(x, y, z);
            if (level.getBlockState((BlockPos)cursor).isAir()) continue;
            level.setBlock((BlockPos)cursor, Blocks.AIR.defaultBlockState(), 3);
            removed = true;
        }
        if (removed) {
            launches.add(new Vec3((double)x + 0.5, (double)underside - 0.15, (double)z + 0.5));
        }
    }

    private static int findArenaRoofUnderside(ServerLevel level, BlockPos.MutableBlockPos cursor, int x, int z, int roofY) {
        int firstY;
        for (int y = firstY = 62; y <= roofY; ++y) {
            cursor.set(x, y, z);
            if (level.getBlockState((BlockPos)cursor).isAir()) continue;
            int clearBelow = 0;
            for (int below = 1; below <= 4; ++below) {
                cursor.set(x, y - below, z);
                if (!level.getBlockState((BlockPos)cursor).isAir()) continue;
                ++clearBelow;
            }
            if (clearBelow < 3) continue;
            return y;
        }
        return -1;
    }

    private static void cleanupUnsupportedRoofFixtures(ServerLevel level, int outerRadius, int innerRadius, int roofY) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        ArrayList<BlockPos> remove = new ArrayList<BlockPos>();
        for (int x = -outerRadius; x <= outerRadius; ++x) {
            for (int z = -outerRadius; z <= outerRadius; ++z) {
                if (Math.max(Math.abs(x), Math.abs(z)) <= innerRadius) continue;
                for (int y = 54; y <= roofY; ++y) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState((BlockPos)cursor);
                    if (state.is((Block)Asterion.MAZESTEEL_CHAIN)) {
                        BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos(x, y + 1, z);
                        while (above.getY() <= roofY && level.getBlockState((BlockPos)above).is((Block)Asterion.MAZESTEEL_CHAIN)) {
                            above.move(Direction.UP);
                        }
                        BlockState anchor = level.getBlockState((BlockPos)above);
                        if (Block.canSupportCenter((LevelReader)level, (BlockPos)above, (Direction)Direction.DOWN)) continue;
                        remove.add(cursor.immutable());
                        continue;
                    }
                    if (WorldGenerator.isArenaTorch(state) && !WorldGenerator.arenaTorchSupported(level, (BlockPos)cursor, state)) {
                        remove.add(cursor.immutable());
                        continue;
                    }
                    if (!state.is(Blocks.SPRUCE_TRAPDOOR) || WorldGenerator.hasFixtureSupport(level, (BlockPos)cursor)) continue;
                    remove.add(cursor.immutable());
                }
            }
        }
        for (BlockPos pos : remove) {
            if (!level.getBlockState(pos).is((Block)Asterion.MAZESTEEL_CHAIN) && !WorldGenerator.isArenaTorch(level.getBlockState(pos)) && !level.getBlockState(pos).is(Blocks.SPRUCE_TRAPDOOR)) continue;
            level.destroyBlock(pos, false);
        }
    }

    private static boolean arenaTorchSupported(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof GreekFireTorchBlock) {
            GreekFireTorchBlock torch = (GreekFireTorchBlock)block;
            if (!torch.wall) {
                BlockPos.MutableBlockPos bottom = pos.mutable();
                while (level.getBlockState(bottom.below()).getBlock() == state.getBlock()) {
                    bottom.move(Direction.DOWN);
                }
                return level.getBlockState((BlockPos)bottom).canSurvive((LevelReader)level, (BlockPos)bottom);
            }
        }
        return state.canSurvive((LevelReader)level, pos);
    }

    private static boolean hasFixtureSupport(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos support = pos.relative(direction);
            if (!level.getBlockState(support).isFaceSturdy((BlockGetter)level, support, direction.getOpposite())) continue;
            return true;
        }
        return false;
    }

    private static boolean isArenaTorch(BlockState state) {
        Block block = state.getBlock();
        return block instanceof GreekFireTorchBlock || block instanceof TorchBlock || block instanceof WallTorchBlock;
    }

    public static boolean buryBossInRubble(ServerLevel level, Vec3 origin) {
        if (bossArenaBuild == null) {
            return false;
        }
        WorldGenerator.bossArenaBuild.buriedUntil = level.getGameTime() + 80L;
        WorldGenerator.bossArenaBuild.buriedPosition = origin;
        for (int i = 0; i < 80; ++i) {
            double angle = level.getRandom().nextDouble() * 6.2831854820251465;
            double radius = 1.5 + level.getRandom().nextDouble() * 3.5;
            Vec3 pos = origin.add(Math.cos(angle) * radius, 4.0 + level.getRandom().nextDouble() * 5.0, Math.sin(angle) * radius);
            ArenaDebris.queue(level, pos, new Vec3(0.0, -0.35, 0.0));
        }
        level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, origin.x, 56.0, origin.z, 100, 3.8, 1.8, 3.8, 0.07);
        return true;
    }

    public static void explodeBossRubble(ServerLevel level, Vec3 origin) {
        if (bossArenaBuild != null) {
            WorldGenerator.bossArenaBuild.buriedUntil = 0L;
        }
        for (int i = 0; i < 56; ++i) {
            Vec3 away = new Vec3(level.getRandom().nextDouble() - 0.5, 0.2 + level.getRandom().nextDouble() * 0.3, level.getRandom().nextDouble() - 0.5).normalize();
            ArenaDebris.queue(level, origin.add(away.scale(2.5)).add(0.0, 1.0, 0.0), away.scale(0.65 + level.getRandom().nextDouble() * 0.65));
        }
        for (ServerPlayer player : level.players()) {
        }
    }

    public static boolean isApproachingCenter(Vec3 position) {
        double trigger = (double)AsterionConfig.INSTANCE.cellSize * 7.0;
        return Math.max(Math.abs(position.x), Math.abs(position.z)) <= trigger;
    }

    public static boolean isInsideBossArena(Vec3 position) {
        double radius = 42.5;
        return position.x * position.x + position.z * position.z <= radius * radius && position.y >= 52.0 && position.y <= 94.0;
    }

    public static Vec3 bossArenaCenter() {
        return new Vec3(0.5, 55.0, 0.5);
    }

    public static Vec3 bossArenaApproach(Vec3 from) {
        double ax = Math.abs(from.x);
        double az = Math.abs(from.z);
        double rim = 50.5;
        if (ax > az) {
            return new Vec3(Math.copySign(rim, from.x == 0.0 ? 1.0 : from.x), 97.0, 0.5);
        }
        return new Vec3(0.5, 97.0, Math.copySign(rim, from.z == 0.0 ? 1.0 : from.z));
    }

    private static long mix(long z) {
        z = (z ^ z >>> 30) * -4658895280553007687L;
        z = (z ^ z >>> 27) * -7723592293110705685L;
        return z ^ z >>> 31;
    }

    static {
        ABOVE_WALL_TICKS = new HashMap<UUID, Integer>();
        WARD_FALL_PROTECTION = new HashMap<UUID, Integer>();
        ELECTRIFIED = new HashMap<UUID, ElectrifiedState>();
        ROAMER_REVEAL_TICKS = new HashMap<UUID, Long>();
        BOSS_ENTRANTS = new HashSet<UUID>();
        BOSS_START_REQUESTS = new HashMap<UUID, Long>();
        ARENA_PREVIOUS_POSITIONS = new HashMap<UUID, Vec3>();
        RESET_DEATHS = Collections.newSetFromMap(new WeakHashMap());
        ARENA_EXIT_PORTAL = new BlockPos(0, 56, -60);
        RESTORING_BLOCKS = new PriorityQueue<RestoringBlock>(Comparator.comparingLong(RestoringBlock::dueTick).thenComparingInt(entry -> entry.pos.getY()));
        PLAYER_PLACED_BLOCKS = new HashMap<BlockKey, Block>();
        CATACOMB_PLACEMENT_EXPIRY = new HashMap<BlockKey, Long>();
        prewarmSeed = Long.MIN_VALUE;
        sharedPortalArrivalUntil = Long.MIN_VALUE;
    }

    private record BlockKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private record SummonedPortal(ResourceKey<Level> dimension, BlockPos center, int surfaceY, long visualSeed) {
    }

    private record RestoringBlock(ResourceKey<Level> dimension, BlockPos pos, BlockState state, long dueTick) {
    }

    private static final class BossArenaBuild {
        long buriedUntil;
        Vec3 buriedPosition;
        private final List<BossPillar> pillars = new ArrayList<BossPillar>();
        private boolean ready;

        private BossArenaBuild() {
        }
    }

    private static final class BossPillar {
        private final int x;
        private final int y;
        private final int z;
        private boolean broken;

        private BossPillar(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class ElectrifiedState {
        private int remainingTicks;
        private final boolean wasNoAi;

        private ElectrifiedState(int remainingTicks, boolean wasNoAi) {
            this.remainingTicks = remainingTicks;
            this.wasNoAi = wasNoAi;
        }
    }

    public static void requestBossArenaStart(ServerPlayer player) {}

    /** GROID: called once the arena is placed ({@link ArenaBuilder}): the fight may begin and its boss pillars are found. */
    public static void armBossArena(ServerLevel level) {
        bossArenaBuild = new BossArenaBuild();
        bossArenaBuild.ready = true;
        discoverAuthoredBossPillars(level, bossArenaBuild);
    }

    public static void disarmBossArena() {
        bossArenaBuild = null;
    }

    // --- GROID: the maze hunter's world queries, which need Asterion's infinite labyrinth, do nothing here: the Minotaur is fought in the arena. ---
    public static boolean isNearSafeRune(ServerLevel level, BlockPos pos) { return false; }
    public static int breakMazeWallAround(ServerLevel level, Vec3 at, Entity breaker) { return 0; }
    public static int breakMazeWallAround(ServerLevel level, AABB box, Entity breaker) { return 0; }
    public static int breakLowMazeSnags(ServerLevel level, AABB box, Entity breaker) { return 0; }
    public static List<Vec3> mazeRoute(ServerLevel level, Vec3 from, Vec3 to, float width, float height, int budget) { return new ArrayList<>(); }
    public static Vec3 nearestMazeCorridor(double x, double z) { return new Vec3(x, 55.0, z); }
    public static Vec3 nextMazeWaypoint(ServerLevel level, Vec3 from, Vec3 to, float width, float height, int budget) { return to; }
    public static double volumetricDustDensity(Vec3 at, long time) { return 0.0; }
}
