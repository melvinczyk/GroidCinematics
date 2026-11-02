package com.groid.cinematics.added.asterion.worldgen;

import com.groid.cinematics.added.asterion.Asterion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Asterion drew the arena's falling rubble with its own client renderer (a payload of fragments); here it is vanilla block-dust particles, sent from the server.
 */
public final class ArenaDebris {
    private ArenaDebris() {}

    public static void queue(ServerLevel level, Vec3 position, Vec3 velocity) {
        queue(level, position, velocity, 0.55f + level.getRandom().nextFloat() * 0.4f);
    }

    public static void queue(ServerLevel level, Vec3 position, Vec3 velocity, float scale) {
        BlockParticleOption chips = new BlockParticleOption(ParticleTypes.BLOCK, Asterion.ANCIENT_STONE.defaultBlockState());
        level.sendParticles(chips, position.x, position.y, position.z, 6 + (int) (scale * 10), 0.3 * scale, 0.2, 0.3 * scale, 0.05);
    }

    public static void entranceBurst(ServerLevel level, BlockPos door, Vec3 inward, double height) {
        Vec3 front = Vec3.atBottomCenterOf((Vec3i) door).add(inward.scale(1.8));
        level.sendParticles((ParticleOptions) Asterion.DOOR_SMOKE, front.x, front.y + height * 0.45, front.z, 140, 2.4, height * 0.4, 2.4, 0.13);
        BlockParticleOption chips = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState());
        level.sendParticles(chips, front.x, front.y + 2.0, front.z, 100, 2.8, 1.8, 2.8, 0.22);
    }
}
