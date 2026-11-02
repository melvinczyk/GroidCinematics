package com.groid.cinematics.added.asterion.worldgen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.GreekBrazierBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

public final class CatacombArena {
    private static final Map<UUID, Motion> MOTION = new HashMap<UUID, Motion>();
    private static final Map<ServerLevel, BrazierScan> BRAZIER_SCANS = new WeakHashMap<ServerLevel, BrazierScan>();
    private static final int FLOOR = 54;
    private static final int[][] POOLS = new int[][]{{7, 7}, {-7, 7}, {7, -7}, {-7, -7}, {20, 10}, {-20, 10}, {20, -10}, {-20, -10}, {10, 20}, {-10, 20}, {10, -20}, {-10, -20}};

    private CatacombArena() {
    }

    public static boolean puddle(int x, int z) {
        for (int[] center : POOLS) {
            int dx = x - center[0];
            int dz = z - center[1];
            if (dx * dx * 4 + dz * dz * 7 > 72) continue;
            return true;
        }
        return false;
    }

    public static BlockPos brazier(Direction direction) {
        return new BlockPos(direction.getStepX() * 25, 55, direction.getStepZ() * 25).relative(direction.getClockWise(), 6);
    }

    public static BlockPos lamenter(Direction direction) {
        return CatacombArena.brazier(direction).above(2).relative(direction);
    }

    public static List<BlockPos> braziers(ServerLevel level) {
        long now = level.getGameTime();
        BrazierScan cached = BRAZIER_SCANS.get(level);
        if (cached != null && now - cached.tick < 20L) {
            return cached.positions;
        }
        ArrayList<BlockPos> found = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int radius = 61;
        for (int cx = -radius >> 4; cx <= radius >> 4; ++cx) {
            for (int cz = -radius >> 4; cz <= radius >> 4; ++cz) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                int firstSection = chunk.getSectionIndex(54);
                int lastSection = chunk.getSectionIndex(60);
                boolean[] candidates = new boolean[lastSection - firstSection + 1];
                boolean any = false;
                for (int section = firstSection; section <= lastSection; ++section) {
                    candidates[section - firstSection] = chunk.getSection(section).maybeHas(state -> state.is(Asterion.GREEK_BRAZIER) && GreekBrazierBlock.isRoot(state));
                    any |= candidates[section - firstSection];
                }
                if (!any) continue;
                for (int x = Math.max(-radius, cx << 4); x <= Math.min(radius, (cx << 4) + 15); ++x) {
                    block4: for (int z = Math.max(-radius, cz << 4); z <= Math.min(radius, (cz << 4) + 15); ++z) {
                        for (int y = 54; y <= 60; ++y) {
                            if (!candidates[chunk.getSectionIndex(y) - firstSection]) continue;
                            cursor.set(x, y, z);
                            BlockState state2 = chunk.getBlockState((BlockPos)cursor);
                            if (!state2.is(Asterion.GREEK_BRAZIER) || !GreekBrazierBlock.isRoot(state2)) continue;
                            found.add(cursor.immutable());
                            continue block4;
                        }
                    }
                }
            }
        }
        found.sort(Comparator.<BlockPos>comparingInt(pos -> pos.getX()).thenComparingInt(pos -> pos.getZ()));
        List<BlockPos> stable = List.copyOf(found);
        BRAZIER_SCANS.put(level, new BrazierScan(now, stable));
        return stable;
    }

    public static List<BlockPos> litBraziers(ServerLevel level) {
        return CatacombArena.braziers(level).stream().filter(pos -> {
            BlockState state = level.getBlockState(pos);
            return state.is(Asterion.GREEK_BRAZIER) && (Boolean)state.getValue((Property)BlockStateProperties.LIT) != false;
        }).toList();
    }

    public static void invalidateBrazierScan(ServerLevel level) {
        BRAZIER_SCANS.remove(level);
    }

    public static void powerBurst(ServerLevel level, Vec3 target) {
        for (BlockPos source : CatacombArena.litBraziers(level)) {
            Vec3 start = Vec3.atCenterOf((Vec3i)source).add(0.0, 0.65, 0.0);
            Vec3 velocity = target.subtract(start).normalize().scale(0.65);
            for (int i = 0; i < 5; ++i) {
                level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, start.x + level.getRandom().nextGaussian() * 0.12, start.y, start.z + level.getRandom().nextGaussian() * 0.12, 0, velocity.x, velocity.y, velocity.z, 1.0);
            }
        }
    }

    public static boolean protectedBlock(BlockPos pos, BlockState state) {
        return pos.getY() >= 54 && pos.getY() <= 65 && Math.abs(pos.getX()) <= 30 && Math.abs(pos.getZ()) <= 30 && (state.is(Asterion.MAZESTEEL_BLOCK) || state.is((Block)Asterion.MAZESTEEL_CHAIN) || state.is(Asterion.GREEK_BRAZIER) || state.is(Asterion.LAMENTER) || state.is(Asterion.SLICK_CATACOMB_STONE));
    }

    public static void tick(ServerLevel level) {
        MOTION.keySet().removeIf(id -> level.getPlayerByUUID(id) == null);
        for (ServerPlayer player : level.players()) {
            Vec3 movement;
            if (!player.isAlive() || player.isSpectator() || player.getAbilities().flying || !player.onGround() || !player.isInWater() || player.isShiftKeyDown() || !level.getBlockState(player.blockPosition().below()).is(Asterion.SLICK_CATACOMB_STONE)) {
                MOTION.remove(player.getUUID());
                continue;
            }
            Motion previous = MOTION.get(player.getUUID());
            Vec3 vec3 = movement = previous == null ? Vec3.ZERO : player.position().subtract(previous.position).multiply(1.0, 0.0, 1.0);
            if (movement.lengthSqr() > 1.0) {
                MOTION.remove(player.getUUID());
                continue;
            }
            if (previous != null && previous.drift.lengthSqr() > 0.004 && (level.getGameTime() & 1L) == 0L) {
                Vec3 slip = previous.drift.scale(0.72).add(movement.scale(0.28));
                if (slip.lengthSqr() > 0.16) {
                    slip = slip.normalize().scale(0.4);
                }
                if (slip.subtract(movement).lengthSqr() > 0.0016) {
                    player.setDeltaMovement(slip.x, player.getDeltaMovement().y, slip.z);
                    player.hurtMarked = true;
                }
            }
            Vec3 drift = previous == null ? movement : previous.drift.scale(0.35).add(movement.scale(0.65));
            MOTION.put(player.getUUID(), new Motion(player.position(), drift));
        }
    }

    public static void clear() {
        MOTION.clear();
        BRAZIER_SCANS.clear();
    }

    private record BrazierScan(long tick, List<BlockPos> positions) {
    }

    private record Motion(Vec3 position, Vec3 drift) {
    }
}

