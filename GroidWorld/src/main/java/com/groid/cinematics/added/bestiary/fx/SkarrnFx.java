/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.fx;

import com.groid.cinematics.added.bestiary.fx.FxPayload;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.PacketDistributor;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class SkarrnFx {
    private static final double RANGE = 96.0;

    private SkarrnFx() {
    }

    private static void post(ServerLevel sl, FxPayload p) {
        PacketDistributor.sendToPlayersNear(sl, null, p.a().x, p.a().y, p.a().z, 96.0, p, new CustomPacketPayload[0]);
    }

    public static void bolt(ServerLevel sl, Vec3 a, Vec3 b, RandomSource rnd, Entity owner) {
        SkarrnFx.bolt(sl, a, b, rnd, owner, 1.0f);
    }

    public static void bolt(ServerLevel sl, Vec3 a, Vec3 b, RandomSource rnd, Entity owner, float scale) {
        SkarrnFx.bolt(sl, a, b, rnd, owner, scale, false);
    }

    public static void bolt(ServerLevel sl, Vec3 a, Vec3 b, RandomSource rnd, Entity owner, float scale, boolean fromStump) {
        SkarrnFx.post(sl, new FxPayload((byte)0, a, b, scale, fromStump ? 1.0f : 0.0f, rnd.nextInt(), owner == null ? -1 : owner.getId()));
    }

    public static void warn(ServerLevel sl, Vec3 c, float radius, int ticks, RandomSource rnd) {
        SkarrnFx.warn(sl, c, radius, ticks, rnd.nextInt());
    }

    public static void warn(ServerLevel sl, Vec3 c, float radius, int ticks, int seed) {
        SkarrnFx.post(sl, new FxPayload((byte)1, c, c, radius, ticks, seed, -1));
    }

    public static void burst(ServerLevel sl, Vec3 p, float radius, RandomSource rnd) {
        SkarrnFx.post(sl, new FxPayload((byte)7, p, p, radius, 0.0f, rnd.nextInt(), -1));
    }

    public static void impact(ServerLevel sl, Vec3 p, float radius, RandomSource rnd) {
        SkarrnFx.post(sl, new FxPayload((byte)3, p, p, radius, 0.0f, rnd.nextInt(), -1));
        SkarrnFx.post(sl, new FxPayload((byte)2, p, p, radius * 1.3f, 0.0f, rnd.nextInt(), -1));
        SkarrnFx.debris(sl, p, 24, (double)radius * 0.35, 0.3);
    }

    public static void crack(ServerLevel sl, Vec3 a, Vec3 b, float speed, RandomSource rnd) {
        SkarrnFx.post(sl, new FxPayload((byte)4, a, b, speed, 0.0f, rnd.nextInt(), -1));
    }

    public static void wave(ServerLevel sl, Vec3 c, float maxRadius, float speed, RandomSource rnd) {
        SkarrnFx.post(sl, new FxPayload((byte)5, c, c, maxRadius, speed, rnd.nextInt(), -1));
    }

    public static void flash(ServerLevel sl, Vec3 p, float size, RandomSource rnd) {
        SkarrnFx.post(sl, new FxPayload((byte)3, p, p, size, 0.0f, rnd.nextInt(), -1));
    }

    public static void debris(ServerLevel sl, Vec3 p, int n, double spread, double speed) {
        SkarrnFx.send(sl, (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, SkarrnFx.ground(sl, p)), p.x, p.y + 0.1, p.z, n, spread, 0.05, spread, speed);
    }

    public static void send(ServerLevel sl, ParticleOptions p, double x, double y, double z, int n, double dx, double dy, double dz, double speed) {
        for (ServerPlayer pl : sl.players()) {
            if (!(pl.distanceToSqr(x, y, z) < 9216.0)) continue;
            sl.sendParticles(pl, p, true, x, y, z, n, dx, dy, dz, speed);
        }
    }

    public static BlockState ground(ServerLevel sl, Vec3 p) {
        BlockState g = sl.getBlockState(BlockPos.containing((Position)p).below());
        return g.isAir() ? Blocks.DIRT.defaultBlockState() : g;
    }

    public static Vec3 surfaceBelow(ServerLevel sl, Vec3 p) {
        BlockPos.MutableBlockPos m = BlockPos.containing((Position)p).mutable();
        for (int i = 0; i < 12 && sl.getBlockState(m.below()).getCollisionShape((BlockGetter)sl, m.below()).isEmpty(); ++i) {
            m.move(0, -1, 0);
        }
        return new Vec3(p.x, (double)m.getY(), p.z);
    }
}

