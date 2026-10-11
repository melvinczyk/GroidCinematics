package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * <b>The warp.</b> Where Helvar's Standard stands, the land turns into the Nether's: from the Standard outward, the grass, dirt, sand, gravel
 * and stone of the surface are made netherrack, soul soil and soul sand, blackstone, basalt and now and then magma, with soul-fire standing on
 * the soul soil near the heart, a little more each second until it reaches {@link Camps.Camp#warpR}'s limit ({@link #max(int)}, which grows with the
 * camp's strength). Only the surface, only natural ground (never a built block), and every block it changes is recorded so that when the Standard
 * falls the land is given back exactly ({@link #heal}). On the client the sky goes dark blue around a camp (see {@code client/CampSky}).
 */
public final class Warp {
    private static final int PER_SECOND = 130;
    private static final Map<UUID, Long> SKY_SENT = new HashMap<>();

    private Warp() {}

    /** How far from its Standard the ground is warped when the camp is this strong. */
    public static int max(int strength) {
        return 18 + 9 * strength;
    }

    /** Every second for a camp with someone near: the ground turns a little further. */
    public static void tick(ServerLevel level, Camps.Camp k, long now) {
        double limit = max(k.strength);
        if (k.warpR < limit) k.warpR = Math.min(limit, k.warpR + 0.9);
        int done = 0;
        for (int i = 0; i < PER_SECOND; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = Math.sqrt(level.random.nextDouble()) * k.warpR;
            if (turn(level, k, k.pos.getX() + (int) Math.round(Math.cos(a) * r), k.pos.getZ() + (int) Math.round(Math.sin(a) * r), r / Math.max(1, k.warpR))) done++;
        }
        if (done > 0 && now - k.warpSaved > 600) {                    // not every second: the record is big
            k.warpSaved = now;
            Camps.data(level).setDirty();
        }
        // ash on the wind and the valley's murmur, for whoever stands in it
        for (ServerPlayer p : level.players()) {
            double dx = p.getX() - k.pos.getX(), dz = p.getZ() - k.pos.getZ();
            if (dx * dx + dz * dz > (k.warpR + 16) * (k.warpR + 16)) continue;
            level.sendParticles(p, ParticleTypes.WHITE_ASH, false, p.getX(), p.getY() + 3, p.getZ(), 14, 10, 4, 10, 0.02);
            level.sendParticles(p, ParticleTypes.SOUL, false, p.getX(), p.getY() + 0.5, p.getZ(), 14, 10, 4, 10, 0.03);
            if (level.random.nextInt(9) == 0) level.playSound(null, p.blockPosition(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS.get(), SoundSource.AMBIENT, 1.2F, 0.8F);
            if (level.random.nextInt(40) == 0) level.playSound(null, p.blockPosition(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.get(), SoundSource.AMBIENT, 1.4F, 0.9F);
        }
    }

    /** Turns the surface of one column, if it is natural ground not yet turned. {@code f}: 0 at the Standard, 1 at the edge. */
    private static boolean turn(ServerLevel level, Camps.Camp k, int x, int z, double f) {
        if (!level.hasChunk(x >> 4, z >> 4)) return false;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
        if (k.warped.contains(top.asLong()) || Math.abs(top.getY() - k.pos.getY()) > 14) return false;
        BlockState was = level.getBlockState(top);
        if (!natural(was)) return false;
        var r = level.random;
        int roll = r.nextInt(100);
        BlockState to;
        if (f < 0.35) to = roll < 40 ? Blocks.SOUL_SOIL.defaultBlockState() : roll < 55 ? Blocks.SOUL_SAND.defaultBlockState() : roll < 75 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.NETHERRACK.defaultBlockState();
        else to = roll < 62 ? Blocks.NETHERRACK.defaultBlockState() : roll < 72 ? Blocks.BLACKSTONE.defaultBlockState() : roll < 82 ? Blocks.BASALT.defaultBlockState()
                : roll < 95 ? Blocks.SOUL_SOIL.defaultBlockState() : roll < 98 ? Blocks.SOUL_SAND.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState();
        record(k, top, was);
        level.setBlock(top, to, 2);
        // the plants that grew on it wither
        BlockPos above = top.above();
        BlockState up = level.getBlockState(above);
        if (up.is(BlockTags.REPLACEABLE_BY_TREES) || up.is(BlockTags.FLOWERS) || up.is(BlockTags.CROPS) || up.is(Blocks.SNOW)) {
            if (up.getBlock() != Blocks.AIR && !up.is(BlockTags.LEAVES)) {
                record(k, above, up);
                level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        if (to.is(Blocks.SOUL_SOIL) && f < 0.6 && r.nextInt(38) == 0 && level.getBlockState(above).isAir()) {
            record(k, above, level.getBlockState(above));
            level.setBlock(above, Blocks.SOUL_FIRE.defaultBlockState(), 2);
        }
        return true;
    }

    private static void record(Camps.Camp k, BlockPos p, BlockState was) {
        k.warped.add(p.asLong());
        k.changed.add(p.immutable());
        k.before.add(was);
    }

    public static boolean natural(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.GRAVEL)
                || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.CLAY) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.MUD);
    }

    /** The Standard has fallen: every block the warp changed goes back, last first. */
    public static void heal(ServerLevel level, Camps.Camp k) {
        for (int i = k.changed.size() - 1; i >= 0; i--) {
            BlockPos p = k.changed.get(i);
            if (level.hasChunkAt(p)) level.setBlock(p, k.before.get(i), 2);
        }
        k.changed.clear();
        k.before.clear();
        k.warped.clear();
    }

    /** Once in a while, tells each player how near a camp's sky they are (the client darkens the sky to it); {@code r} 0 means none. */
    public static void sky(ServerLevel level) {
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            double bx = 0, bz = 0, br = 0, bd = 1e18;
            for (Camps.Camp k : Camps.data(level).camps) {
                double d = k.pos.distSqr(p.blockPosition());
                if (k.dim == level.dimension() && d < bd) { bd = d; bx = k.pos.getX() + 0.5; bz = k.pos.getZ() + 0.5; br = k.warpR; }
            }
            for (double[] g : HostDirector.grounds(level, now)) {             // ground a host is taking darkens the same way
                double d = (g[0] - p.getX()) * (g[0] - p.getX()) + (g[1] - p.getZ()) * (g[1] - p.getZ());
                if (d < bd) { bd = d; bx = g[0]; bz = g[1]; br = g[2]; }
            }
            boolean in = bd < 320.0 * 320.0;
            Long last = SKY_SENT.get(p.getUUID());
            if (in && (last == null || now - last >= 40)) {
                SKY_SENT.put(p.getUUID(), now);
                CineNetwork.send(p, new CineNetwork.CampSky(bx, bz, (float) br));
            } else if (!in && last != null) {
                SKY_SENT.remove(p.getUUID());
                CineNetwork.send(p, new CineNetwork.CampSky(0, 0, 0));
            }
        }
    }
}
