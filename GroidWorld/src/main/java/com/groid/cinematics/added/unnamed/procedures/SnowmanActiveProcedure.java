package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;

public class SnowmanActiveProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (!(world.getBlockState(BlockPos.containing(x, y, z)).getBlock() instanceof LiquidBlock)) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y + 1.8D, z, 6, 0.5D, 0.0D, 0.5D, 0.0D);
            }
         } else if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() instanceof LiquidBlock && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            _entity.removeEffect((MobEffect)UmMobEffects.SNOWMAN.get());
         }

      }
   }
}
