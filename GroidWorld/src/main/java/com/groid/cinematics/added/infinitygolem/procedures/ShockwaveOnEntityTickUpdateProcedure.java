package com.groid.cinematics.added.infinitygolem.procedures;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShockwaveOnEntityTickUpdateProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        Entity owner = null;
        if (!world.isClientSide()) {
            entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.2, (double)(world.getBlockState(BlockPos.containing((double)x, (double)y, (double)z)).getBlock() instanceof LiquidBlock ? 3 : -3), entity.getLookAngle().z * 0.2));
            entity.setInvulnerable(true);
            if (entity.tickCount % 5 == 0) {
                entity.getPersistentData().putDouble("lifetime", entity.getPersistentData().getDouble("lifetime") + 1.0);
                if ((entity.onGround() || world.getBlockState(BlockPos.containing((double)x, (double)y, (double)z)).getBlock() instanceof LiquidBlock) && entity.getPersistentData().getDouble("lifetime") < entity.getPersistentData().getDouble("maxLifetime")) {
                    world.levelEvent(2001, BlockPos.containing((double)x, (double)y, (double)z), Block.getId((BlockState)world.getBlockState(BlockPos.containing((double)x, (double)(y - 0.2), (double)z))));
                    owner = new BiFunction<LevelAccessor, String, Entity>(){

                        @Override
                        public Entity apply(LevelAccessor levelAccessor, String uuid) {
                            if (levelAccessor instanceof ServerLevel) {
                                ServerLevel serverLevel = (ServerLevel)levelAccessor;
                                try {
                                    return serverLevel.getEntity(UUID.fromString(uuid));
                                }
                                catch (Exception exception) {
                                    // empty catch block
                                }
                            }
                            return null;
                        }
                    }.apply(world, entity.getPersistentData().getString("owneruuid"));
                    Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(0.5), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (entityiterator == entity) continue;
                        if (owner != null) {
                            if (entityiterator == owner) continue;
                            entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), owner), (float)entity.getPersistentData().getDouble("attackDamage"));
                        } else {
                            entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float)entity.getPersistentData().getDouble("attackDamage"));
                        }
                        entityiterator.setDeltaMovement(new Vec3(entityiterator.getDeltaMovement().x(), 0.5, entityiterator.getDeltaMovement().z()));
                    }
                } else if (!entity.level().isClientSide()) {
                    entity.discard();
                }
            }
        }
    }
}

