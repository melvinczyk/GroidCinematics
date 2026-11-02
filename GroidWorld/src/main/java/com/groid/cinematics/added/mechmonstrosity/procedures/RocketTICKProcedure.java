package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class RocketTICKProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double rh = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         entity.noCulling = true;
         if (!entity.level().isClientSide) {
            entity.setDeltaMovement(new Vec3(0.0, entity.getPersistentData().getDouble("ROCKETy"), 0.0));
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), entity.getX(), entity.getY() + (double)(entity.getBbHeight() * 5.0F), entity.getZ(), 1, 0.02, 0.02, 0.02, 0.02);
            }

            if (entity.onGround() || world.getBlockState(BlockPos.containing(entity.getX(), entity.getY() - 0.5, entity.getZ())).getBlock() != Blocks.AIR || world.getFluidState(BlockPos.containing(entity.getX(), entity.getY() - 0.5, entity.getZ())).createLegacyBlock().getBlock() != Blocks.AIR) {
               RocketHITProcedure.execute(world, entity);
               if (!entity.level().isClientSide()) {
                  entity.discard();
               }
            }

            if (entity.getPersistentData().getDouble("MBA11TICK") >= 120.0) {
               RocketHITProcedure.execute(world, entity);
               if (!entity.level().isClientSide()) {
                  entity.discard();
               }
            }

            entity.getPersistentData().putDouble("MBA11TICK", entity.getPersistentData().getDouble("MBA11TICK") + 1.0);
         }

      }
   }
}
