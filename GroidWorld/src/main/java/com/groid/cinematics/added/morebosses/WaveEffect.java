package com.groid.cinematics.added.morebosses;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * GROID: the Copper Monstrosity's shockwave, rewritten by hand from the decompiled original (its loop did not compile). One ring per radius, a tick-delay of
 * four per ring: a sweep particle on the ring, a hurt and a hop for every living thing within the ring's reach (the shock damage type), and the ground block
 * thrown up as a falling block. The original spared a player wearing its Monstrous Footwear, holding its Copper Glove or carrying its Wave Generator;
 * those items are not ported. The entity tag {@code lmb:immunetoshockwave} still spares.
 */
public class WaveEffect {
    private static final ResourceLocation SHOCK_DAMAGE_TYPE = new ResourceLocation("groidcinematics", "mb_shock");

    public static void createShockwave(Level world, BlockPos center, int maxRadius, int baseDamage) {
        for (int radius = 2; radius <= maxRadius; ++radius) {
            for (BlockPos pos : getRing(center, radius)) {
                MbBoot.queueServerWork(radius * 4, () -> ring(world, pos, center, maxRadius, baseDamage));
            }
        }
    }

    private static void ring(Level world, BlockPos pos, BlockPos center, int maxRadius, int baseDamage) {
        if (!(world instanceof ServerLevel level)) return;
        run(level, pos, 1.1D, "/particle sweep_attack ~ ~ ~ 0 0 0 1 0 normal");
        for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0D, 1.5D, 3.0D))) {
            if (entity.getTags().contains("lmb:immunetoshockwave")) continue;
            double dx = entity.getX() - (double) center.getX();
            double dz = entity.getZ() - (double) center.getZ();
            double distanceFactor = Math.max(0.25D, 1.0D - Math.sqrt(dx * dx + dz * dz) / (double) maxRadius);
            entity.hurt(createShockDamageSource(world), (float) ((int) ((double) baseDamage * distanceFactor)));
            entity.setDeltaMovement(entity.getDeltaMovement().x(), 1.1D * distanceFactor, entity.getDeltaMovement().z());
        }
        if (!world.isEmptyBlock(pos) && world.getBlockState(pos).getBlock() != Blocks.WATER) {
            String blockName = ForgeRegistries.BLOCKS.getKey(world.getBlockState(pos).getBlock()).toString();
            run(level, pos, 0.0D, "/summon falling_block ~ ~1 ~ {BlockState:{Name:\"" + blockName + "\"},Time:1,Motion:[0.0,0.2,0.0]}");
            run(level, pos, 0.0D, "/fill ~ ~ ~ ~ ~ ~ air replace");
        }
    }

    private static void run(ServerLevel level, BlockPos pos, double up, String command) {
        level.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, new Vec3((double) pos.getX() + 0.5D, (double) pos.getY() + up, (double) pos.getZ() + 0.5D),
                Vec2.ZERO, level, 4, "", Component.literal(""), level.getServer(), (Entity) null).withSuppressedOutput(), command);
    }

    private static DamageSource createShockDamageSource(Level world) {
        Registry<DamageType> registry = world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        Holder<DamageType> holder = registry.getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, SHOCK_DAMAGE_TYPE)).orElseGet(() -> registry.getHolderOrThrow(DamageTypes.EXPLOSION));
        return new DamageSource(holder);
    }

    private static List<BlockPos> getRing(BlockPos center, int radius) {
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                double dist = Math.sqrt((double) (dx * dx + dz * dz));
                if (dist >= (double) radius - 0.5D && dist <= (double) radius + 0.5D) positions.add(center.offset(dx, 0, dz));
            }
        }
        return positions;
    }
}
